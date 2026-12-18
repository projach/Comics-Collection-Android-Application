package com.projach.comics_tracker.ui.screens.addComic

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.projach.comics_tracker.core.Logger
import com.projach.comics_tracker.data.session.SessionManager
import com.projach.comics_tracker.domain.dataResult.Conflict
import com.projach.comics_tracker.domain.dataResult.NetworkUserDataError
import com.projach.comics_tracker.domain.dataResult.ServerUserDataError
import com.projach.comics_tracker.domain.dataResult.onError
import com.projach.comics_tracker.domain.dataResult.onSuccess
import com.projach.comics_tracker.domain.helpers.toNullIfBlank
import com.projach.comics_tracker.domain.useCases.ComicsUseCase
import com.projach.comics_tracker.domain.validation.validateComicIssue
import com.projach.comics_tracker.domain.validation.validateComicName
import com.projach.comics_tracker.domain.validation.validateComicPrice
import com.projach.comics_tracker.domain.validation.validateComicWriter
import com.projach.comics_tracker.ui.navigation.NavigationAction
import com.projach.comics_tracker.ui.navigation.Screen
import com.projach.comics_tracker.ui.validation.toStringRes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import javax.inject.Inject
import kotlin.time.Instant

enum class DatePickedType {
    RELEASE_DATE,
    ACQUIRED_DATE
}

sealed interface AddComicIntent {
    data class OnComicNameChange(val value: String) : AddComicIntent
    data class OnWriterChange(val value: String) : AddComicIntent
    data class OnIssueNumberChange(val value: String) : AddComicIntent
    data class OnPriceChange(val value: String) : AddComicIntent
    data class OnPublisherChange(val value: String) : AddComicIntent
    data class OnCoverChange(val value: String) : AddComicIntent
    data class OnComicShopChange(val value: String) : AddComicIntent
    object OnReleaseDateClick : AddComicIntent
    object OnAcquiredDateClick : AddComicIntent
    data class OnDatePicked(val value: Long, val type: DatePickedType) : AddComicIntent
    object OnDismissCalendar : AddComicIntent
    object OnGoBack : AddComicIntent
    object Submit : AddComicIntent
}

sealed interface AddComicEffect {
    data class Navigate(val navigationAction: NavigationAction) : AddComicEffect
    data class ShowError(val message: String) : AddComicEffect
}

@HiltViewModel
class AddComicViewModel @Inject constructor(
    private val comicsUseCase: ComicsUseCase,
    private val sessionManager: SessionManager
) : ViewModel() {
    private val _uiState = MutableStateFlow(AddComicUiState())
    val uiState: StateFlow<AddComicUiState> = _uiState

    private val _effect = Channel<AddComicEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun onIntent(intent: AddComicIntent) {
        when (intent) {
            AddComicIntent.Submit -> submit()

            is AddComicIntent.OnComicNameChange -> {
                _uiState.update {
                    it.copy(
                        comicName = intent.value,
                        comicNameError = validateComicName(intent.value)?.toStringRes()
                    )
                }
            }

            is AddComicIntent.OnCoverChange -> {
                _uiState.update {
                    it.copy(cover = intent.value)
                }
            }

            is AddComicIntent.OnIssueNumberChange -> {
                validateComicIssue(intent.value)?.let { error ->
                    _uiState.update {
                        it.copy(issueError = error.toStringRes())
                    }
                } ?: run {
                    _uiState.update {
                        it.copy(
                            issue = intent.value, issueError = null
                        )
                    }
                }
            }

            is AddComicIntent.OnPriceChange -> {
                validateComicPrice(intent.value)?.let { error ->
                    _uiState.update {
                        it.copy(priceError = error.toStringRes())
                    }
                } ?: run {
                    _uiState.update {
                        it.copy(
                            price = intent.value, priceError = null
                        )
                    }
                }
            }

            is AddComicIntent.OnWriterChange -> {
                _uiState.update {
                    it.copy(
                        writer = intent.value,
                        writerError = validateComicWriter(intent.value)?.toStringRes()
                    )
                }
            }

            is AddComicIntent.OnPublisherChange -> {
                _uiState.update {
                    it.copy(publisher = intent.value)
                }
            }

            is AddComicIntent.OnComicShopChange -> {
                _uiState.update {
                    it.copy(comicShop = intent.value)
                }
            }

            AddComicIntent.OnAcquiredDateClick -> {
                _uiState.update {
                    it.copy(showCalendar = DatePickedType.ACQUIRED_DATE)
                }
            }

            AddComicIntent.OnReleaseDateClick -> {
                _uiState.update {
                    it.copy(showCalendar = DatePickedType.RELEASE_DATE)
                }
            }

            is AddComicIntent.OnDatePicked -> {
                when (intent.type) {
                    DatePickedType.RELEASE_DATE -> {
                        val releaseDate = millisToLocalDate(intent.value).toString()
                        _uiState.update {
                            it.copy(
                                releaseDate = releaseDate,
                            )
                        }
                    }

                    DatePickedType.ACQUIRED_DATE -> {
                        val acquiredDate = millisToLocalDate(intent.value).toString()
                        _uiState.update {
                            it.copy(
                                acquiredDate = acquiredDate,
                            )
                        }
                    }
                }
            }

            AddComicIntent.OnDismissCalendar -> _uiState.update {
                it.copy(showCalendar = null)
            }

            AddComicIntent.OnGoBack -> {
                viewModelScope.launch {
                    _effect.send(AddComicEffect.Navigate(NavigationAction.PopBackStack))
                }
            }
        }
    }

    private fun submit() {
        _uiState.update {
            it.copy(isLoading = true)
        }
        viewModelScope.launch(Dispatchers.IO) {
            comicsUseCase.addComic(
                issue = _uiState.value.issue.toIntOrNull() ?: 0,
                name = _uiState.value.comicName.trim(),
                publisher = _uiState.value.publisher.toNullIfBlank(),
                writer = _uiState.value.writer.trim(),
                releaseDate = _uiState.value.releaseDate.toNullIfBlank()
                    ?.let { LocalDate.parse(it) },
                acquiredDate = _uiState.value.acquiredDate.toNullIfBlank()
                    ?.let { LocalDate.parse(it) },
                comicShop = _uiState.value.comicShop.toNullIfBlank(),
                cover = _uiState.value.cover.toNullIfBlank(),
                price = _uiState.value.price.toNullIfBlank()?.toFloatOrNull()
            ).onSuccess {
                Logger.d("ADD_COMICS_VIEWMODEL", "We succesfully added a comic")
                _effect.send(
                    AddComicEffect.Navigate(
                        NavigationAction.NavigateToAndClearBackStack(
                            Screen.ComicsListScreen(sessionManager.getUsername() ?: "")
                        )
                    )
                )
            }.onError { error ->
                Logger.d("ADD_COMICS_VIEWMODEL", "We got error: $error")
                _uiState.update {
                    it.copy(isLoading = false)
                }
                when (error) {
                    NetworkUserDataError.NoInternet,
                    NetworkUserDataError.Timeout,
                    ServerUserDataError.Internal,
                    ServerUserDataError.Unavailable,
                    is ServerUserDataError.Unknown -> {
                        _effect.send(AddComicEffect.ShowError("There was an error please try again"))
                    }

                    is Conflict -> {
                        _effect.send(AddComicEffect.ShowError(error.message))
                    }
                }

            }
        }
    }

    private fun millisToLocalDate(millis: Long): LocalDate = Instant.fromEpochMilliseconds(millis)
        .toLocalDateTime(TimeZone.UTC)
        .date
}