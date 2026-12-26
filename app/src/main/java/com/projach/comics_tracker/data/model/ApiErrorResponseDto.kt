package com.projach.comics_tracker.data.model

import kotlinx.serialization.Serializable

@Serializable
data class RegisterUserConflictErrorResponse(val detail: RegisterUserConflictErrorResponseDetail)

@Serializable
data class RegisterUserConflictErrorResponseDetail(
    val field: String,
    val message: String
)