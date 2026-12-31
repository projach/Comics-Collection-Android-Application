package com.projach.comics_tracker.ui.screens.comicsList

data class ComicsUiState(
    val isLoading: Boolean = false,
    val searchText: String = "",
    val hasComics: Boolean = false
) {
    fun isSearching() = searchText.trim().length >= 2
}
