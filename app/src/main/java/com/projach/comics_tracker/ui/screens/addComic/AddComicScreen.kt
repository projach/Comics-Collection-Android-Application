package com.projach.comics_tracker.ui.screens.addComic

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.projach.comics_tracker.R
import com.projach.comics_tracker.ui.composables.ComicsScaffold
import com.projach.comics_tracker.ui.composables.ComicsTextField
import com.projach.comics_tracker.ui.composables.DatePicker
import com.projach.comics_tracker.ui.composables.Loader
import com.projach.comics_tracker.ui.composables.models.ComicsTextFieldUiModel
import com.projach.comics_tracker.ui.composables.models.FieldType

@Composable
fun AddComicScreen(viewModel: AddComicViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ComicsScaffold(
        title = {
            Text(
                text = stringResource(R.string.add_comic_title),
                style = MaterialTheme.typography.titleLarge
            )
        },
        navigationIcon = {
            IconButton(
                onClick = { viewModel.onIntent(AddComicIntent.OnGoBack) }
            ) {
                Icon(painterResource(R.drawable.arrow_back_24px), contentDescription = null)
            }
        }
    ) { modifier ->
        Box(modifier = modifier) {
            Content(
                uiState = uiState,
                onIntent = viewModel::onIntent
            )
        }
    }
}

@Composable
fun Content(
    uiState: AddComicUiState,
    onIntent: (AddComicIntent) -> Unit,
) {
    Loader(uiState.isLoading)
    AddComicFormList(
        uiState = uiState,
        onIntent = onIntent
    )
}

@Composable
private fun AddComicFormList(
    uiState: AddComicUiState,
    onIntent: (AddComicIntent) -> Unit
) {
    val focusManager = LocalFocusManager.current
    uiState.showCalendar?.let { type ->
        DatePicker(
            onDatePicked = {
                onIntent(AddComicIntent.OnDatePicked(it, type))
                focusManager.moveFocus(FocusDirection.Next)
            },
            onDismiss = { onIntent(AddComicIntent.OnDismissCalendar) }
        )
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            CoverPicker(
                onClick = { },//TODO(add implementation)
                modifier = Modifier
                    .padding(end = 8.dp)
                    .fillMaxHeight()
            )

            Column(
                modifier = Modifier
                    .weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                ComicsTextField(
                    ComicsTextFieldUiModel(
                        text = uiState.comicName,
                        label = stringResource(R.string.add_comic_comic_name_label),
                        hint = stringResource(R.string.add_comic_comic_name_hint),
                        error = uiState.comicNameError?.let { stringResource(it) },
                        onValueChanged = { onIntent(AddComicIntent.OnComicNameChange(it)) }
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )
                ComicsTextField(
                    ComicsTextFieldUiModel(
                        text = uiState.writer,
                        label = stringResource(R.string.add_comic_writer_label),
                        hint = stringResource(R.string.add_comic_writer_hint),
                        error = uiState.writerError?.let { stringResource(it) },
                        onValueChanged = { onIntent(AddComicIntent.OnWriterChange(it)) }
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ComicsTextField(
                ComicsTextFieldUiModel(
                    text = uiState.issue,
                    label = stringResource(R.string.add_comic_issue_label),
                    hint = stringResource(R.string.add_comic_issue_hint),
                    error = uiState.issueError?.let { stringResource(it) },
                    onValueChanged = { onIntent(AddComicIntent.OnIssueNumberChange(it)) }
                ),
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                )
            )
            ComicsTextField(
                ComicsTextFieldUiModel(
                    text = uiState.price,
                    label = stringResource(R.string.add_comic_price_label),
                    hint = stringResource(R.string.add_comic_price_hint),
                    onValueChanged = { onIntent(AddComicIntent.OnPriceChange(it)) }
                ),
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next
                )
            )
        }
        ComicsTextField(
            ComicsTextFieldUiModel(
                text = uiState.publisher,
                label = stringResource(R.string.add_comic_publisher_label),
                hint = stringResource(R.string.add_comic_publisher_hint),
                onValueChanged = { onIntent(AddComicIntent.OnPublisherChange(it)) }
            ),
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Next
            )
        )
        ComicsTextField(
            ComicsTextFieldUiModel(
                text = uiState.releaseDate,
                label = stringResource(R.string.add_comic_release_date_label),
                hint = stringResource(R.string.add_comic_release_date_hint),
                icon = R.drawable.calendar_month_24px,
                fieldType = FieldType.Calendar,
                onClick = { onIntent(AddComicIntent.OnReleaseDateClick) }
            ),
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Next
            )
        )

        ComicsTextField(
            ComicsTextFieldUiModel(
                text = uiState.acquiredDate,
                label = stringResource(R.string.add_comic_acquired_date_label),
                hint = stringResource(R.string.add_comic_acquired_date_hint),
                icon = R.drawable.calendar_month_24px,
                fieldType = FieldType.Calendar,
                onClick = { onIntent(AddComicIntent.OnAcquiredDateClick) }
            ),
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Next,
            )
        )

        ComicsTextField(
            ComicsTextFieldUiModel(
                text = uiState.cover,
                label = stringResource(R.string.add_comic_cover_label),
                hint = stringResource(R.string.add_comic_cover_hint),
                onValueChanged = { onIntent(AddComicIntent.OnCoverChange(it)) }
            ),
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Next
            )
        )

        ComicsTextField(
            ComicsTextFieldUiModel(
                text = uiState.comicShop,
                label = stringResource(R.string.add_comic_shop_label),
                hint = stringResource(R.string.add_comic_shop_hint),
                onValueChanged = { onIntent(AddComicIntent.OnComicShopChange(it)) }
            ),
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = {
                focusManager.clearFocus()
            })
        )

        Button(
            onClick = {
                onIntent(AddComicIntent.OnSubmit)
                focusManager.clearFocus()
            },
            enabled = uiState.formIsValid,
            modifier = Modifier
                .fillMaxWidth()
        ) {
            Text(stringResource(R.string.add_comic_submit))
        }
    }
}

@Composable
private fun CoverPicker(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)
    val accent = MaterialTheme.colorScheme.primary

    Column(
        modifier = modifier
            .aspectRatio(3f / 4f)
            .clip(shape)
            .background(accent.copy(alpha = 0.08f))
            .border(width = 2.dp, color = accent.copy(alpha = 0.7f), shape = shape)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            painter = painterResource(R.drawable.book_5_24px),
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(64.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.add_comic_select_cover),
            color = accent,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}