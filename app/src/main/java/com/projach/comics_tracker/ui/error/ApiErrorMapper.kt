package com.projach.comics_tracker.ui.error

import androidx.annotation.StringRes
import com.projach.comics_tracker.R
import com.projach.comics_tracker.core.Logger
import com.projach.comics_tracker.domain.dataResult.CommonDataError
import com.projach.comics_tracker.domain.dataResult.NetworkUserDataError
import com.projach.comics_tracker.domain.dataResult.ServerUserDataError

@StringRes
fun CommonDataError.toStringRes(): Int = when (this) {
    NetworkUserDataError.NoInternet,
    NetworkUserDataError.Timeout,
    ServerUserDataError.Internal,
    ServerUserDataError.Unavailable -> R.string.network_error

    is ServerUserDataError.Unknown -> R.string.unknown_error.also {
        Logger.d(
            "API_ERROR_MAPPER",
            "We have error code ${this.code}"
        )
    }
}