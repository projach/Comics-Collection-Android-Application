package com.projach.comics_tracker.ui.screens.register.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.projach.comics_tracker.ui.screens.register.Content
import com.projach.comics_tracker.ui.screens.register.RegisterUserUiModel

@Preview(showBackground = true)
@Composable
fun RegisterUserScreenPreview(){
    Content(
        uiState = RegisterUserUiModel(
            email = "",
            emailError = null,
            username = "",
            usernameError = null,
            password = "",
            passwordError = null,
            isLoading = false,
        ),
        onIntent = {}
    )
}