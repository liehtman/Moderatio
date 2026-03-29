package com.moderatio.app.ui.session.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.moderatio.app.domain.model.AnalysisSummary
import com.moderatio.app.domain.model.DrinkBreakdownItem
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun SessionDetailScreen(
    sessionId: Long,
    onBack: () -> Unit,
    onDeleted: () -> Unit,
    viewModel: SessionDetailViewModel = viewModel { SessionDetailViewModel(sessionId) },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isDeleted) {
        if (uiState.isDeleted) onDeleted()
    }

    SessionDetailContent(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        onBack = onBack,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SessionDetailContent(
    uiState: SessionDetailUiState,
    onEvent: (SessionDetailEvent) -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Session Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (uiState.summary != null) {
                        IconButton(onClick = { onEvent(SessionDetailEvent.RequestDelete) }) {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = "Delete",
                                tint = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                },
            )
        },
    ) { padding ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }
            uiState.error != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(uiState.error, color = MaterialTheme.colorScheme.error)
                }
            }
            uiState.summary != null -> {
                SessionDetailBody(
                    summary = uiState.summary,
                    modifier = Modifier.padding(padding),
                )
            }
        }
    }

    // Delete confirmation
    if (uiState.showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { onEvent(SessionDetailEvent.DismissDelete) },
            title = { Text("Delete session?") },
            text = { Text("This will permanently delete this session and all its drink logs.") },
            confirmButton = {
                TextButton(onClick = { onEvent(SessionDetailEvent.ConfirmDelete) }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { onEvent(SessionDetailEvent.DismissDelete) }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun SessionDetailBody(
    summary: AnalysisSummary,
    modifier: Modifier = Modifier,
) {
    val zone = ZoneId.systemDefault()
    val dateFormatter = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.getDefault())
    val timeFormatter = DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault())

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Summary card
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = summary.session.startTime.atZone(zone).toLocalDate()
                            .format(dateFormatter),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "${summary.session.startTime.atZone(zone).toLocalTime().format(timeFormatter)} – " +
                            summary.session.endTime.atZone(zone).toLocalTime().format(timeFormatter),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        StatItem("Calories", "${summary.totalCalories.toInt()}")
                        StatItem(
                            "Std Drinks",
                            String.format(Locale.US, "%.1f", summary.standardDrinks),
                        )
                        StatItem(
                            "Duration",
                            "${summary.durationMinutes / 60}h ${summary.durationMinutes % 60}m",
                        )
                    }
                }
            }
        }

        // Section header
        item {
            Text(
                text = "Drinks",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(top = 8.dp),
            )
        }

        // Drink breakdown
        items(summary.drinkBreakdown) { item ->
            DrinkBreakdownRow(item)
        }
    }
}

@Composable
private fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun DrinkBreakdownRow(item: DrinkBreakdownItem) {
    ListItem(
        headlineContent = {
            Text("${item.drinkOptionName} × ${item.quantity}")
        },
        supportingContent = {
            Text(
                "${item.totalVolumeMl.toInt()}ml · " +
                    "${item.calories.toInt()} cal · " +
                    String.format(Locale.US, "%.1fg alcohol", item.alcoholGrams),
            )
        },
    )
}
