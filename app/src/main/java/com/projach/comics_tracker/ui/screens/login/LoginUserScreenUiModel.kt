package com.projach.comics_tracker.ui.screens.login

import androidx.annotation.StringRes
import com.projach.comics_tracker.domain.validation.validatePassword
import com.projach.comics_tracker.domain.validation.validateUsername

data class LoginUserScreenUiModel(
    val username: String = "",
    @StringRes val usernameError: Int? = null,
    val password: String = "",
    @StringRes val passwordError: Int? = null,
    val isLoading: Boolean = false,
    @StringRes val error: Int? = null
) {
    val formIsValid: Boolean
        get() = validateUsername(username) == null &&
                validatePassword(password) == null
}
