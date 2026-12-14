package com.projach.comics_tracker.ui.composables

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.projach.comics_tracker.ui.composables.models.ComicsTextFieldUiModel
import com.projach.comics_tracker.ui.composables.models.FieldType

@Composable
fun ComicsTextField(
    comicsTextFieldUiModel: ComicsTextFieldUiModel,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    val isPassword = comicsTextFieldUiModel.fieldType == FieldType.Password
    val isClickable = comicsTextFieldUiModel.fieldType == FieldType.Calendar
    Column(
        modifier = modifier
    ) {
        comicsTextFieldUiModel.label?.let {
            Text(it)
        }
        Spacer(Modifier.height(8.dp))
        Box {
            OutlinedTextField(
                value = comicsTextFieldUiModel.text,
                onValueChange = { comicsTextFieldUiModel.onValueChanged.invoke(it) },
                placeholder = {
                    comicsTextFieldUiModel.hint?.let {
                        Text(
                            it,
                            maxLines = 1,
                            overflow = TextOverflow.Visible
                        )
                    }
                },
                visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
                modifier = Modifier.fillMaxWidth(),
                maxLines = 1,
                isError = comicsTextFieldUiModel.error != null,
                supportingText = {
                    if (comicsTextFieldUiModel.error != null) {
                        Text(comicsTextFieldUiModel.error)
                    }
                },
                leadingIcon = if (isClickable) comicsTextFieldUiModel.icon?.let {
                    { Icon(painter = painterResource(it), contentDescription = null) }
                } else null,
                readOnly = isClickable,
                keyboardOptions = when (comicsTextFieldUiModel.fieldType) {
                    FieldType.Text -> keyboardOptions.copy(capitalization = KeyboardCapitalization.Sentences)
                    else -> keyboardOptions
                },
                keyboardActions = keyboardActions
            )
            if (isClickable) {
                Box(
                    Modifier
                        .matchParentSize()
                        .clickable { comicsTextFieldUiModel.onClick?.invoke() }
                )
            }
        }
    }
}