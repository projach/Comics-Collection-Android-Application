package com.projach.comics_tracker.ui.screens.login.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.projach.comics_tracker.ui.screens.login.Content
import com.projach.comics_tracker.ui.screens.login.LoginUserScreenUiModel

@Preview(showBackground = true)
@Composable
fun LoginUserScreenPreview() {
    Content(
        uiState = LoginUserScreenUiModel(
            username = "",
            usernameError = null,
            password = "",
            passwordError = null,
            isLoading = false,
        ),
        onIntent = {}
    )
}