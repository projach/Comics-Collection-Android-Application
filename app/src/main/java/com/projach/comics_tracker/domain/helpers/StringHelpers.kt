package com.projach.comics_tracker.domain.helpers

fun String.toNullIfBlank(): String? = takeIf { it.isNotBlank() }?.trim()