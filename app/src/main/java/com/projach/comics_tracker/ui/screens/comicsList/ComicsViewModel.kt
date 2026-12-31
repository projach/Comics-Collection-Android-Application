package com.projach.comics_tracker.ui.screens.comicsList

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.projach.comics_tracker.data.session.SessionManager
import com.projach.comics_tracker.domain.dataResult.onError
import com.projach.comics_tracker.domain.dataResult.onSuccess
import com.projach.comics_tracker.domain.models.ComicModel
import com.projach.comics_tracker.domain.useCases.ComicsUseCase
import com.projach.comics_tracker.ui.navigation.NavigationAction
import com.projach.comics_tracker.ui.navigation.Screen
import com.projach.comics_tracker.ui.screens.comicsList.ComicsEffect.ShowError
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface ComicsIntent {
    object OnLogout : ComicsIntent
    data class OnComicClick(val id: Int) : ComicsIntent
    data class OnDeleteComic(val id: Int, val onDelete: () -> Unit) : ComicsIntent
    object OnAddNewComic : ComicsIntent
    data class OnSearchComicTextChange(val value: String) : ComicsIntent
}

sealed interface ComicsEffect {
    data class ShowError(val message: String) : ComicsEffect
    data class Navigate(val navigationAction: NavigationAction) : ComicsEffect
}

@HiltViewModel
class ComicsViewModel @Inject constructor(
    private val comicsUseCase: ComicsUseCase,
    private val sessionManager: SessionManager
) : ViewModel() {
    private val _uiState = MutableStateFlow(ComicsUiState())
    val uiState: StateFlow<ComicsUiState> = _uiState

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val comics: Flow<PagingData<ComicModel>> = _uiState
        .map { state -> state.searchText.trim().takeIf { it.length >= 2 } }
        .debounce { query -> if (query == null) 0L else 800L }
        .distinctUntilChanged()
        .flatMapLatest { query ->
            comicsUseCase.getComics(
                search = query,
                onHasComics = { hasComics -> _uiState.update { it.copy(hasComics = hasComics) } })
        }
        .cachedIn(viewModelScope)

    private val _effect = Channel<ComicsEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun onIntent(intent: ComicsIntent) {
        when (intent) {
            is ComicsIntent.OnComicClick -> {

            }

            is ComicsIntent.OnDeleteComic -> {
                _uiState.update {
                    it.copy(isLoading = true)
                }
                viewModelScope.launch(Dispatchers.IO) {
                    comicsUseCase.deleteComic(intent.id).onSuccess {
                        intent.onDelete.invoke()
                        _uiState.update {
                            it.copy(isLoading = false)
                        }
                    }.onError {
                        _uiState.update {
                            it.copy(isLoading = false)
                        }
                        _effect.send(ShowError("Could not delete comic please try again"))
                    }
                }
            }

            ComicsIntent.OnLogout -> {
                sessionManager.logout()
            }

            ComicsIntent.OnAddNewComic -> {
                viewModelScope.launch {
                    _effect.send(ComicsEffect.Navigate(NavigationAction.NavigateTo(Screen.AddComicScreen)))
                }
            }

            is ComicsIntent.OnSearchComicTextChange -> {
                _uiState.update {
                    it.copy(searchText = intent.value.take(100))
                }
            }
        }
    }
}