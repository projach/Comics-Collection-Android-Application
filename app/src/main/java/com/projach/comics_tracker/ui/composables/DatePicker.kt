package com.projach.comics_tracker.ui.composables

import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.projach.comics_tracker.R

@Composable
fun DatePicker(
    onDatePicked: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val pickerState = rememberDatePickerState()
    DatePickerDialog(
        onDismissRequest = { onDismiss.invoke() },
        confirmButton = {
            TextButton(onClick = {
                pickerState.selectedDateMillis?.let { millis ->
                    onDatePicked(millis)
                }
                onDismiss.invoke()
            }) { Text(stringResource(R.string.date_picker_ok)) }
        },
        dismissButton = {
            TextButton(onClick = { onDismiss.invoke() }) { Text(stringResource(R.string.date_picker_cancel)) }
        }
    ) {
        DatePicker(state = pickerState)
    }
}