package com.projach.comics_tracker.ui.screens.register

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.projach.comics_tracker.R
import com.projach.comics_tracker.ui.composables.ComicsScaffold
import com.projach.comics_tracker.ui.composables.Loader
import com.projach.comics_tracker.ui.composables.UserForm
import com.projach.comics_tracker.ui.composables.models.ComicsTextFieldUiModel
import com.projach.comics_tracker.ui.composables.models.FieldType
import com.projach.comics_tracker.ui.theme.Typography

@Composable
fun RegisterUserScreen(viewModel: RegisterUserViewModel) {
    val uiState = viewModel.uiState.collectAsStateWithLifecycle()

    ComicsScaffold(
        title = {
            Text(
                text = stringResource(R.string.register_user_create_account_label),
                style = Typography.titleLarge
            )
        }
    ) { modifier ->
        Box(modifier = modifier) {
            Content(
                uiState.value,
                onIntent = viewModel::onIntent
//                emailText = uiState.value.email,
//                onEmailChanged = { viewModel.onIntent(RegisterUserIntent.EmailChanged(it)) },
//                emailError = uiState.value.emailError,
//                usernameText = uiState.value.username,
//                onUsernameChanged = { viewModel.onIntent(RegisterUserIntent.UsernameChanged(it)) },
//                usernameError = uiState.value.usernameError,
//                passwordText = uiState.value.password,
//                onPasswordChanged = { viewModel.onIntent(RegisterUserIntent.PasswordChanged(it)) },
//                passwordError = uiState.value.passwordError,
//                canSubmit = uiState.value.formIsValid,
//                isLoading = uiState.value.isLoading,
//                onSubmit = { viewModel.onIntent(intent = RegisterUserIntent.Submit) },
//                onGoToLogin = { viewModel.onIntent(intent = RegisterUserIntent.NavigateToLogin) }
            )
        }
    }
}

@Composable
fun Content(
    uiState: RegisterUserUiModel,
    onIntent: (RegisterUserIntent) -> Unit
) {
    val focusManager = LocalFocusManager.current

    Loader(uiState.isLoading)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val minHeight = maxHeight

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 12.dp, vertical = 20.dp)
                .heightIn(min = minHeight - 40.dp)
        ) {
            UserForm(
                listOf(
                    ComicsTextFieldUiModel(
                        text = uiState.username,
                        label = stringResource(R.string.register_user_username),
                        hint = stringResource(R.string.register_user_username_hint),
                        error = uiState.usernameError?.let { stringResource(it) },
                        onValueChanged = { onIntent(RegisterUserIntent.OnUsernameChanged(it)) },
                        fieldType = FieldType.Text
                    ),
                    ComicsTextFieldUiModel(
                        text = uiState.email,
                        label = stringResource(R.string.register_user_email),
                        hint = stringResource(R.string.register_user_email_hint),
                        error = uiState.emailError?.let { stringResource(it) },
                        onValueChanged = { onIntent(RegisterUserIntent.OnEmailChanged(it)) },
                        fieldType = FieldType.Email
                    ),
                    ComicsTextFieldUiModel(
                        text = uiState.password,
                        label = stringResource(R.string.register_user_password),
                        hint = stringResource(R.string.register_user_password_hint),
                        error = uiState.passwordError?.let { stringResource(it) },
                        onValueChanged = { onIntent(RegisterUserIntent.OnPasswordChanged(it)) },
                        fieldType = FieldType.Password
                    )
                ),
                onSubmit = { onIntent(RegisterUserIntent.OnSubmit) }
            )

            Spacer(Modifier.weight(1f))

            Button(
                onClick = {
                    onIntent(RegisterUserIntent.OnSubmit)
                    focusManager.clearFocus()
                },
                enabled = uiState.formIsValid,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.CenterHorizontally)
            ) {
                Text(stringResource(R.string.register_user_submit))
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
                Text(
                    text = stringResource(R.string.register_user_or),
                    modifier = Modifier.padding(horizontal = 16.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.register_user_has_account))
                Spacer(Modifier.width(2.dp))
                TextButton(
                    onClick = { onIntent(RegisterUserIntent.OnNavigateToLogin) },
                ) {
                    Text(stringResource(R.string.register_user_login))
                }
            }
        }
    }
}