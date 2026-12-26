package com.projach.comics_tracker.ui.screens.register

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.projach.comics_tracker.R
import com.projach.comics_tracker.core.Logger
import com.projach.comics_tracker.domain.dataResult.Conflict
import com.projach.comics_tracker.domain.dataResult.ConflictField
import com.projach.comics_tracker.domain.dataResult.NetworkUserDataError
import com.projach.comics_tracker.domain.dataResult.RegisterUserDataError
import com.projach.comics_tracker.domain.dataResult.ServerUserDataError
import com.projach.comics_tracker.domain.dataResult.onError
import com.projach.comics_tracker.domain.dataResult.onSuccess
import com.projach.comics_tracker.domain.repository.AuthRepository
import com.projach.comics_tracker.domain.validation.EmailValidationError
import com.projach.comics_tracker.domain.validation.UsernameValidationError
import com.projach.comics_tracker.domain.validation.validateEmail
import com.projach.comics_tracker.domain.validation.validatePassword
import com.projach.comics_tracker.domain.validation.validateUsername
import com.projach.comics_tracker.ui.navigation.NavigationAction
import com.projach.comics_tracker.ui.navigation.Screen
import com.projach.comics_tracker.ui.screens.register.RegisterEffect.ShowError
import com.projach.comics_tracker.ui.validation.toStringRes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface RegisterUserIntent {
    data class OnEmailChanged(val value: String) : RegisterUserIntent
    data class OnPasswordChanged(val value: String) : RegisterUserIntent
    data class OnUsernameChanged(val value: String) : RegisterUserIntent
    object OnSubmit : RegisterUserIntent
    object OnNavigateToLogin : RegisterUserIntent
}

sealed interface RegisterEffect {
    data class ShowError(@StringRes val message: Int) : RegisterEffect
    data class Navigate(val navigation: NavigationAction) : RegisterEffect
}

@HiltViewModel
class RegisterUserViewModel @Inject constructor(
    private val repository: AuthRepository
) : ViewModel() {
    private val _effect = Channel<RegisterEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    private val _uiState = MutableStateFlow(RegisterUserUiModel())
    val uiState: StateFlow<RegisterUserUiModel> = _uiState

    fun onIntent(intent: RegisterUserIntent) {
        when (intent) {
            is RegisterUserIntent.OnEmailChanged -> {
                _uiState.update {
                    it.copy(
                        email = intent.value,
                        emailError = validateEmail(intent.value)?.toStringRes()
                    )
                }
            }

            is RegisterUserIntent.OnPasswordChanged -> {
                _uiState.update {
                    it.copy(
                        password = intent.value,
                        passwordError = validatePassword(intent.value)?.toStringRes()
                    )
                }
            }

            is RegisterUserIntent.OnUsernameChanged -> {
                _uiState.update {
                    it.copy(
                        username = intent.value,
                        usernameError = validateUsername(intent.value)?.toStringRes()
                    )
                }
            }

            RegisterUserIntent.OnNavigateToLogin -> {
                viewModelScope.launch {
                    _effect.send(
                        RegisterEffect.Navigate(
                            NavigationAction.NavigateToAndClearBackStack(
                                Screen.LoginUserScreen()
                            )
                        )
                    )
                }
            }

            RegisterUserIntent.OnSubmit -> {
                submitForm()
            }
        }
    }

    private fun submitForm() {
        if (_uiState.value.formIsValid) {
            _uiState.update {
                it.copy(isLoading = true)
            }
            viewModelScope.launch(Dispatchers.IO) {
                repository.register(
                    email = _uiState.value.email,
                    password = _uiState.value.password,
                    username = _uiState.value.username
                ).onSuccess {
                    Logger.d(
                        "RegisterUserViewModel",
                        "Successful register navigating to otp screen"
                    )
                    _effect.send(
                        RegisterEffect.Navigate(
                            NavigationAction.NavigateToAndClearBackStack(
                                Screen.OtpScreen(
                                    email = _uiState.value.email,
                                    username = _uiState.value.username
                                )
                            )
                        )
                    )
                }.onError { error ->
                    Logger.e("RegisterUserViewModel", "Error on register with error $error")
                    _uiState.update { it.copy(isLoading = false) }
                    handleResponseErrors(error)
                }
            }
        }
    }

    private suspend fun handleResponseErrors(error: RegisterUserDataError) {
        when (error) {
            is Conflict -> {
                when (error.field) {
                    ConflictField.EMAIL -> _uiState.update {
                        it.copy(emailError = EmailValidationError.Conflict.toStringRes())
                    }

                    ConflictField.USERNAME -> _uiState.update {
                        it.copy(usernameError = UsernameValidationError.Conflict.toStringRes())
                    }

                    else -> {
                        _effect.send(ShowError(R.string.register_username_or_email_taken))
                    }
                }
            }

            ServerUserDataError.Unavailable, ServerUserDataError.Internal, NetworkUserDataError.Timeout, NetworkUserDataError.NoInternet
                -> _effect.send(
                ShowError(R.string.connection_issue)
            ).also { Logger.e("RegisterUserViewModel", "We have error $error") }

            is ServerUserDataError.Unknown -> {
                Logger.e("RegisterUserViewModel", "Unknown error in register call ${error.code}")
                _effect.send(ShowError(R.string.unknown_error))
            }
        }
    }

}