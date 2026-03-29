package com.moderatio.app.ui.session.newsession

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.moderatio.app.ui.components.TimePickerDialog
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun NewSessionScreen(
    onNext: (date: String, startTime: String, endTime: String) -> Unit,
    onBack: () -> Unit,
    viewModel: NewSessionViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    NewSessionContent(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        onNext = {
            onNext(
                uiState.date.toString(),
                uiState.startTime.toString(),
                uiState.endTime.toString(),
            )
        },
        onBack = onBack,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NewSessionContent(
    uiState: NewSessionUiState,
    onEvent: (NewSessionEvent) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit,
) {
    val timeFormatter = DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault())
    val dateFormatter = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.getDefault())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("New Session") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
        ) {
            Text(
                text = "When did you drink?",
                style = MaterialTheme.typography.headlineSmall,
            )
            Spacer(modifier = Modifier.height(24.dp))

            // Date
            OutlinedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onEvent(NewSessionEvent.ToggleDatePicker) },
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Filled.DateRange,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Column(modifier = Modifier.padding(start = 16.dp)) {
                        Text("Date", style = MaterialTheme.typography.labelMedium)
                        Text(
                            text = uiState.date.format(dateFormatter),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Start time
            OutlinedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onEvent(NewSessionEvent.ToggleStartTimePicker) },
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Filled.Edit,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Column(modifier = Modifier.padding(start = 16.dp)) {
                        Text("Start Time", style = MaterialTheme.typography.labelMedium)
                        Text(
                            text = uiState.startTime.format(timeFormatter),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // End time
            OutlinedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onEvent(NewSessionEvent.ToggleEndTimePicker) },
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Filled.Edit,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                    )
                    Column(modifier = Modifier.padding(start = 16.dp)) {
                        Text("End Time", style = MaterialTheme.typography.labelMedium)
                        Text(
                            text = uiState.endTime.format(timeFormatter),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
            }

            uiState.validationError?.let { error ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = onNext,
                modifier = Modifier.fillMaxWidth(),
                enabled = uiState.isValid,
            ) {
                Text("Next")
            }
        }
    }

    // Dialogs
    if (uiState.showStartTimePicker) {
        TimePickerDialog(
            initialTime = uiState.startTime,
            onConfirm = { onEvent(NewSessionEvent.SetStartTime(it)) },
            onDismiss = { onEvent(NewSessionEvent.ToggleStartTimePicker) },
        )
    }

    if (uiState.showEndTimePicker) {
        TimePickerDialog(
            initialTime = uiState.endTime,
            onConfirm = { onEvent(NewSessionEvent.SetEndTime(it)) },
            onDismiss = { onEvent(NewSessionEvent.ToggleEndTimePicker) },
        )
    }

    if (uiState.showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = uiState.date.atStartOfDay(ZoneId.systemDefault())
                .toInstant().toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { onEvent(NewSessionEvent.ToggleDatePicker) },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val date = Instant.ofEpochMilli(millis)
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate()
                        onEvent(NewSessionEvent.SetDate(date))
                    }
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { onEvent(NewSessionEvent.ToggleDatePicker) }) {
                    Text("Cancel")
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
