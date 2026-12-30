package com.projach.comics_tracker.ui.screens.verifyOtp

import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.projach.comics_tracker.R
import com.projach.comics_tracker.domain.OTP_TIMER_MS
import com.projach.comics_tracker.domain.dataResult.CommonDataError
import com.projach.comics_tracker.domain.dataResult.Conflict
import com.projach.comics_tracker.domain.dataResult.InvalidOrExpiredCode
import com.projach.comics_tracker.domain.dataResult.NotFound
import com.projach.comics_tracker.domain.dataResult.TooManyRequests
import com.projach.comics_tracker.domain.dataResult.onError
import com.projach.comics_tracker.domain.dataResult.onSuccess
import com.projach.comics_tracker.domain.repository.AuthRepository
import com.projach.comics_tracker.ui.error.toStringRes
import com.projach.comics_tracker.ui.navigation.NavigationAction
import com.projach.comics_tracker.ui.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface VerifyOtpIntent {
    data class OnOtpCodeChanged(val code: String) : VerifyOtpIntent
    object OnRefreshCode : VerifyOtpIntent
    object OnSubmitCode : VerifyOtpIntent
    object OnGoBack : VerifyOtpIntent
    data class OnShowExitDialogue(val show: Boolean) : VerifyOtpIntent
}

sealed interface VerifyOtpEffect {
    data class Navigate(val navigationAction: NavigationAction) : VerifyOtpEffect
    data class ShowError(@StringRes val message: Int) : VerifyOtpEffect
}

@HiltViewModel
class OtpViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val _uiState = MutableStateFlow(VerifyOtpUiModel())
    val uiState: StateFlow<VerifyOtpUiModel> = _uiState

    private val timer = TimerHelper(
        scope = viewModelScope,
        handle = savedStateHandle,
        onFinished = {
            _uiState.update {
                it.copy(canRefreshCode = true, showTimer = false)
            }
        }
    )
    val remainingMs = timer.remainingMs

    private val _effect = Channel<VerifyOtpEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()
    private val routeState = savedStateHandle.toRoute<Screen.OtpScreen>()
    private val email = routeState.email
    private val username = routeState.username

    init {
        startTimer()
    }

    fun onIntent(intent: VerifyOtpIntent) {
        when (intent) {
            is VerifyOtpIntent.OnOtpCodeChanged -> {
                _uiState.update {
                    it.copy(code = intent.code, error = null)
                }
            }

            VerifyOtpIntent.OnRefreshCode -> refreshCode()

            VerifyOtpIntent.OnSubmitCode -> submitCode()
            VerifyOtpIntent.OnGoBack -> {
                viewModelScope.launch {
                    _effect.send(
                        VerifyOtpEffect.Navigate(
                            NavigationAction.NavigateToAndClearBackStack(
                                Screen.RegisterUserScreen
                            )
                        )
                    )
                }
            }

            is VerifyOtpIntent.OnShowExitDialogue -> {
                _uiState.update {
                    it.copy(showExitDialog = intent.show)
                }
            }
        }
    }

    private fun refreshCode() {
        viewModelScope.launch(Dispatchers.IO) {
            authRepository.refreshOtp(email).onSuccess {
                startTimer()
            }.onError { error ->
                when (error) {
                    is CommonDataError -> _effect.send(VerifyOtpEffect.ShowError(error.toStringRes()))

                    NotFound -> {
                        _effect.send(VerifyOtpEffect.ShowError(R.string.otp_expired_error))
                        _effect.send(
                            VerifyOtpEffect.Navigate(
                                NavigationAction.NavigateToAndClearBackStack(
                                    Screen.RegisterUserScreen
                                )
                            )
                        )
                    }

                    is TooManyRequests -> {
                        //should not happen this is in case timer calculator is off by some seconds and the user is so fast to press resend code
                        _effect.send(VerifyOtpEffect.ShowError(R.string.network_error_too_many_requests))
                    }
                }
            }
        }
    }

    private fun submitCode() {
        _uiState.update {
            it.copy(isLoading = true)
        }
        viewModelScope.launch(Dispatchers.IO) {
            authRepository.verify(
                email = email,
                code = _uiState.value.code
            ).onSuccess {
                _uiState.update {
                    VerifyOtpUiModel(isSuccess = true)
                }
            }.onError { error ->
                _uiState.update {
                    it.copy(code = "", isLoading = false)
                }
                when (error) {
                    is CommonDataError -> _effect.send(VerifyOtpEffect.ShowError(error.toStringRes()))

                    is Conflict -> {
                        _effect.send(VerifyOtpEffect.ShowError(R.string.otp_conflict_error))
                        _effect.send(
                            VerifyOtpEffect.Navigate(
                                NavigationAction.NavigateToAndClearBackStack(
                                    Screen.RegisterUserScreen
                                )
                            )
                        )
                    }

                    InvalidOrExpiredCode -> {
                        _uiState.update {
                            it.copy(error = R.string.otp_expired_or_invalid)
                        }
                    }
                }
            }
        }
    }

    fun onFinish() {
        viewModelScope.launch {
            _effect.send(
                VerifyOtpEffect.Navigate(
                    NavigationAction.NavigateToAndClearBackStack(
                        Screen.LoginUserScreen(
                            username = username
                        )
                    )
                )
            )
        }
    }

    private fun startTimer() {
        _uiState.update {
            it.copy(canRefreshCode = false, showTimer = true)
        }
        timer.start(OTP_TIMER_MS)
    }
}