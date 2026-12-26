package com.projach.comics_tracker.domain.dataResult

enum class ConflictField {
    USERNAME,
    EMAIL
}

data class Conflict(val message: String, val field: ConflictField? = null) : RegisterUserDataError,
    VerifyOtpDataError,
    AddComicDataError //TODO(Maybe change later when we fix the field for now we will feed it through the message field)

data class TooManyRequests(val retryAfterRemainingSeconds: Int?) : RefreshOtpCodeDataError

object InvalidOrExpiredCode : VerifyOtpDataError
object NotFound : RefreshOtpCodeDataError
object InvalidUsernameOrPassword : LoginUserDataError