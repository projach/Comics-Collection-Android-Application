package com.projach.comics_tracker.ui.screens.register

import androidx.annotation.StringRes
import com.projach.comics_tracker.domain.validation.validateEmail
import com.projach.comics_tracker.domain.validation.validatePassword
import com.projach.comics_tracker.domain.validation.validateUsername

data class RegisterUserUiModel(
    val email: String = "",
    @StringRes val emailError: Int? = null,
    val password: String = "",
    @StringRes val passwordError: Int? = null,
    val username: String = "",
    @StringRes val usernameError: Int? = null,
    val isLoading: Boolean = false,
) {
    val formIsValid: Boolean
        get() = validateUsername(username) == null &&
                validateEmail(email) == null &&
                validatePassword(password) == null
}
