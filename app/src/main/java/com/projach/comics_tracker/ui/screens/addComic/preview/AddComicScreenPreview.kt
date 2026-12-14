package com.projach.comics_tracker.ui.screens.addComic.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.projach.comics_tracker.ui.screens.addComic.AddComicUiState
import com.projach.comics_tracker.ui.screens.addComic.Content

@Preview(showBackground = true)
@Composable
fun AddComicScreenPreview() {
    Content(
        uiState = AddComicUiState(),
        onIntent = {}
    )
}