package com.projach.comics_tracker.ui.screens.verifyOtp

import androidx.annotation.StringRes

data class VerifyOtpUiModel(
    val code: String = "",
    @StringRes val error: Int? = null,
    val showExitDialog: Boolean = false,
    val isLoading: Boolean = false,
    val canRefreshCode: Boolean = false,
    val showTimer: Boolean = false,
    val isSuccess: Boolean = false
)
