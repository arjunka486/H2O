package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ActivityType
import com.example.model.InputValidation
import com.example.ui.theme.DeepForest
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.OutlineSage

/**
 * Bottom sheet for logging a manual activity entry.
 * Rejects invalid minute input inline and saves exactly once on valid submit.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LogActivitySheet(
    onDismiss: () -> Unit,
    onSave: (ActivityType, String) -> Boolean
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedType by rememberSaveable { mutableStateOf(ActivityType.WALKING) }
    var minutesInput by rememberSaveable { mutableStateOf("") }
    var errorMessageVisible by rememberSaveable { mutableStateOf(false) }
    var submittedOnce by rememberSaveable { mutableStateOf(false) }

    fun attemptSave() {
        if (submittedOnce) return
        val parsed = InputValidation.parseWholeMinutes(minutesInput)
        if (parsed == null) {
            errorMessageVisible = true
            return
        }
        errorMessageVisible = false
        val saved = onSave(selectedType, minutesInput)
        if (saved) {
            submittedOnce = true
            onDismiss()
        } else {
            errorMessageVisible = true
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.testTag("log_activity_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding()
        ) {
            Text(
                text = stringResource(R.string.log_activity_sheet_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = stringResource(R.string.activity_type_label),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ActivityType.entries.forEach { type ->
                    val isSelected = type == selectedType
                    val containerColor = if (isSelected) LimeAccent else MaterialTheme.colorScheme.surface
                    val borderColor = if (isSelected) DeepForest else OutlineSage
                    val contentColor = DeepForest
                    val label = stringResource(type.labelRes)

                    Surface(
                        onClick = { selectedType = type },
                        shape = MaterialTheme.shapes.small,
                        color = containerColor,
                        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderColor),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .semantics { selected = isSelected }
                            .testTag("activity_chip_${type.storageKey}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = type.icon(),
                                contentDescription = null,
                                tint = contentColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = contentColor
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            OutlinedTextField(
                value = minutesInput,
                onValueChange = { updated ->
                    minutesInput = updated
                    if (errorMessageVisible) {
                        errorMessageVisible = InputValidation.parseWholeMinutes(updated) == null
                    }
                },
                label = { Text(stringResource(R.string.minutes_label)) },
                placeholder = { Text(stringResource(R.string.minutes_hint)) },
                isError = errorMessageVisible,
                supportingText = {
                    if (errorMessageVisible) {
                        Text(
                            text = stringResource(R.string.minutes_error_invalid),
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.testTag("minutes_validation_error")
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
                keyboardActions = KeyboardActions(
                    onDone = { attemptSave() }
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DeepForest,
                    unfocusedBorderColor = OutlineSage,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    cursorColor = DeepForest
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("activity_minutes_input")
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    border = BorderStroke(1.dp, OutlineSage),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .testTag("cancel_activity_button")
                ) {
                    Text(
                        text = stringResource(R.string.cancel),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                Button(
                    onClick = { attemptSave() },
                    enabled = !submittedOnce,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LimeAccent,
                        contentColor = DeepForest
                    ),
                    modifier = Modifier
                        .weight(1.4f)
                        .heightIn(min = 52.dp)
                        .testTag("save_activity_button")
                ) {
                    Text(
                        text = stringResource(R.string.save_activity),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
