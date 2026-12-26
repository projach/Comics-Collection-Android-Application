package com.projach.comics_tracker.ui.screens.verifyOtp

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.projach.comics_tracker.R
import com.projach.comics_tracker.ui.composables.ComicsScaffold
import com.projach.comics_tracker.ui.composables.ExitDialog
import com.projach.comics_tracker.ui.composables.Loader
import com.projach.comics_tracker.ui.composables.OtpInput
import com.projach.comics_tracker.ui.composables.SuccessCheckAnimation

@Composable
fun OtpScreen(viewModel: OtpViewModel) {
    val uiState = viewModel.uiState.collectAsStateWithLifecycle()
    val remainingMs = viewModel.remainingMs.collectAsStateWithLifecycle()

    BackHandler(enabled = true) {
        viewModel.onIntent(VerifyOtpIntent.OnShowExitDialogue(show = true))
    }

    ComicsScaffold(
        title = {
            if (!uiState.value.isSuccess) {
                Text(
                    stringResource(R.string.otp_verify_account),
                    style = MaterialTheme.typography.titleLarge
                )
            }
        }
    ) { modifier ->
        Box(
            modifier = modifier
        ) {
            Content(
                uiState = uiState.value,
                onIntent = viewModel::onIntent,
                timer = { (remainingMs.value / 1000L).toString() },
                onFinish = { viewModel.onFinish() }
            )
        }
    }
}

@Composable
fun Content(
    uiState: VerifyOtpUiModel,
    onIntent: (VerifyOtpIntent) -> Unit,
    timer: () -> String,
    onFinish: () -> Unit
) {
    if (uiState.showExitDialog) {
        ExitDialog(
            description = stringResource(R.string.otp_exit_dialog_description),
            exitText = stringResource(R.string.otp_exit_dialog_exit),
            stayText = stringResource(R.string.otp_exit_dialog_stay),
            onExitPress = { onIntent(VerifyOtpIntent.OnGoBack) },
            onStayPress = { onIntent(VerifyOtpIntent.OnShowExitDialogue(false)) }
        )
    }

    Loader(uiState.isLoading)

    if (uiState.isSuccess) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            SuccessCheckAnimation {
                onFinish.invoke()
            }
        }
    } else {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize()
        ) {
            val minHeight = maxHeight

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .padding(horizontal = 12.dp, vertical = 20.dp)
                    .heightIn(min = minHeight - 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    painterResource(R.drawable.arrow_back_24px),
                    contentDescription = "Back arrow",
                    modifier = Modifier
                        .align(Alignment.Start)
                        .clickable(onClick = { onIntent(VerifyOtpIntent.OnGoBack) }),
                    tint = MaterialTheme.colorScheme.onBackground
                )

                Spacer(Modifier.height(30.dp))



                Spacer(Modifier.height(14.dp))

                Text(
                    stringResource(R.string.otp_enter_six_digit_code),
                    style = MaterialTheme.typography.bodyLarge
                )

                Spacer(Modifier.height(18.dp))

                OtpInput(
                    modifier = Modifier.fillMaxWidth(),
                    otpCode = uiState.code,
                    onOtpCodeChange = { onIntent(VerifyOtpIntent.OnOtpCodeChanged(it)) },
                    onOtpComplete = { onIntent(VerifyOtpIntent.OnSubmitCode) },
                    error = uiState.error?.let { stringResource(it) }
                )

                Spacer(Modifier.height(25.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (uiState.showTimer) {
                        Text(
                            "${stringResource(R.string.otp_resend_code_in)} ${timer.invoke()}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else {
                        TextButton(
                            onClick = { onIntent(VerifyOtpIntent.OnRefreshCode) },
                            enabled = uiState.canRefreshCode
                        ) {
                            Text(
                                stringResource(R.string.otp_resend_code),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                Spacer(Modifier.weight(1f))

                Button(
                    onClick = { onIntent(VerifyOtpIntent.OnSubmitCode) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.otp_continue))
                }
            }
        }
    }
}