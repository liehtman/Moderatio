package com.moderatio.app.ui.analysis

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.moderatio.app.ui.components.EmptyState
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun AnalysisScreen(
    onSessionTap: (Long) -> Unit,
    onBack: () -> Unit,
    viewModel: AnalysisViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    AnalysisContent(
        uiState = uiState,
        onPeriodChange = viewModel::setPeriod,
        onSessionTap = onSessionTap,
        onBack = onBack,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AnalysisContent(
    uiState: AnalysisUiState,
    onPeriodChange: (AnalysisPeriod) -> Unit,
    onSessionTap: (Long) -> Unit,
    onBack: () -> Unit,
) {
    val dateFormatter = remember {
        DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault())
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Analysis") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        if (uiState.sessionCount == 0 && !uiState.isLoading) {
            EmptyState(
                message = "No data yet.\nLog your first session to see analysis.",
                icon = Icons.Outlined.Info,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
            )
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Period selector
            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    AnalysisPeriod.entries.forEachIndexed { index, period ->
                        SegmentedButton(
                            selected = uiState.selectedPeriod == period,
                            onClick = { onPeriodChange(period) },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = AnalysisPeriod.entries.size,
                            ),
                        ) {
                            Text(period.label)
                        }
                    }
                }
            }

            // Summary cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    SummaryCard(
                        value = "${uiState.totalCalories}",
                        label = "Calories",
                        modifier = Modifier.weight(1f),
                    )
                    SummaryCard(
                        value = String.format(Locale.US, "%.1f", uiState.totalStandardDrinks),
                        label = "Std Drinks",
                        modifier = Modifier.weight(1f),
                    )
                    SummaryCard(
                        value = "${uiState.sessionCount}",
                        label = "Sessions",
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Category breakdown
            if (uiState.categoryBreakdown.isNotEmpty()) {
                item {
                    Text(
                        text = "By Drink",
                        style = MaterialTheme.typography.titleSmall,
                    )
                }
                items(uiState.categoryBreakdown) { stats ->
                    ListItem(
                        headlineContent = { Text(stats.categoryName) },
                        supportingContent = {
                            Text(
                                "${stats.totalCalories} cal · " +
                                    String.format(Locale.US, "%.1f std drinks", stats.totalStandardDrinks) +
                                    " · ${stats.drinkCount} drinks",
                            )
                        },
                    )
                }
            }

            // Session history
            if (uiState.sessions.isNotEmpty()) {
                item {
                    Text(
                        text = "Sessions",
                        style = MaterialTheme.typography.titleSmall,
                    )
                }
                items(uiState.sessions, key = { it.id }) { session ->
                    ListItem(
                        headlineContent = { Text(session.date.format(dateFormatter)) },
                        supportingContent = {
                            Text(
                                "${session.totalCalories} cal · " +
                                    String.format(Locale.US, "%.1f std drinks", session.totalStandardDrinks),
                            )
                        },
                        modifier = Modifier.clickable { onSessionTap(session.id) },
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun SummaryCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    ElevatedCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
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
}
