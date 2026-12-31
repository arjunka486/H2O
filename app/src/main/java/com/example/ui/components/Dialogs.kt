package com.example.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.InputValidation
import com.example.ui.theme.DeepForest
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.OutlineSage

/** Dialog to update the daily active minutes goal (positive whole minutes 1..1440). */
@Composable
fun EditGoalDialog(
    currentGoalMinutes: Int,
    onDismiss: () -> Unit,
    onSave: (String) -> Boolean
) {
    var goalInput by rememberSaveable { mutableStateOf(currentGoalMinutes.toString()) }
    var showError by rememberSaveable { mutableStateOf(false) }

    fun submit() {
        val parsed = InputValidation.parseWholeMinutes(goalInput)
        if (parsed == null) {
            showError = true
            return
        }
        if (onSave(goalInput)) {
            onDismiss()
        } else {
            showError = true
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = stringResource(R.string.edit_goal_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            OutlinedTextField(
                value = goalInput,
                onValueChange = { updated ->
                    goalInput = updated
                    if (showError) {
                        showError = InputValidation.parseWholeMinutes(updated) == null
                    }
                },
                label = { Text(stringResource(R.string.edit_goal_label)) },
                isError = showError,
                supportingText = {
                    if (showError) {
                        Text(
                            text = stringResource(R.string.edit_goal_error),
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.testTag("goal_validation_error")
                        )
                    } else {
                        Text(stringResource(R.string.minutes_hint))
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { submit() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DeepForest,
                    unfocusedBorderColor = OutlineSage,
                    cursorColor = DeepForest
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_goal_input")
            )
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("edit_goal_cancel")
            ) {
                Text(stringResource(R.string.cancel))
            }
        },
        confirmButton = {
            Button(
                onClick = { submit() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = LimeAccent,
                    contentColor = DeepForest
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("edit_goal_save")
            ) {
                Text(stringResource(R.string.save_goal))
            }
        }
    )
}

/** Confirmation dialog protecting users before clearing all stored activities and water drinks. */
@Composable
fun ClearAllConfirmationDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = stringResource(R.string.clear_all_dialog_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Text(
                text = stringResource(R.string.clear_all_dialog_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("clear_all_cancel")
            ) {
                Text(stringResource(R.string.cancel))
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("clear_all_confirm")
            ) {
                Text(stringResource(R.string.clear_all_confirm))
            }
        }
    )
}
