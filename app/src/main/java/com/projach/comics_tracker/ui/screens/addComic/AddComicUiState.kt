package com.projach.comics_tracker.ui.screens.addComic

import androidx.annotation.StringRes
import com.projach.comics_tracker.domain.validation.validateComicIssue
import com.projach.comics_tracker.domain.validation.validateComicName
import com.projach.comics_tracker.domain.validation.validateComicPrice
import com.projach.comics_tracker.domain.validation.validateComicWriter

data class AddComicUiState(
    val comicName: String = "",
    @StringRes val comicNameError: Int? = null,
    val writer: String = "",
    @StringRes val writerError: Int? = null,
    val issue: String = "",
    @StringRes val issueError: Int? = null,
    val price: String = "",
    @StringRes val priceError: Int? = null,
    val publisher: String = "",
    val releaseDate: String = "",
    val acquiredDate: String = "",
    val cover: String = "",
    val comicShop: String = "",
    val showCalendar: DatePickedType? = null,
    val isLoading: Boolean = false
) {
    val formIsValid: Boolean
        get() = validateComicName(comicName) == null &&
                validateComicWriter(writer) == null &&
                validateComicIssue(issue) == null &&
                validateComicPrice(price) == null
}