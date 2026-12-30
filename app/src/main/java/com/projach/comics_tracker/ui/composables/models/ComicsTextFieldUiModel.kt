package com.projach.comics_tracker.ui.composables.models

import androidx.annotation.DrawableRes

enum class FieldType { Text, Password, Email, Calendar }
data class ComicsTextFieldUiModel(
    val text: String = "",
    val label: String? = null,
    val hint: String? = null,
    val error: String? = null,
    @DrawableRes val icon: Int? = null,
    val fieldType: FieldType = FieldType.Text,
    val onValueChanged: (String) -> Unit = {},
    val onClick: (() -> Unit)? = null,
)
