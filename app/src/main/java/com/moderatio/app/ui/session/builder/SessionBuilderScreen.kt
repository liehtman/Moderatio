package com.moderatio.app.ui.session.builder

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.moderatio.app.ui.components.EmptyState
import com.moderatio.app.ui.components.QuantityStepper
import com.moderatio.app.ui.components.TotalsBar
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun SessionBuilderScreen(
    onAddDrink: () -> Unit,
    onSaved: (Long) -> Unit,
    onBack: () -> Unit,
    savedStateHandle: SavedStateHandle?,
    viewModel: SessionBuilderViewModel = viewModel { SessionBuilderViewModel(createSavedStateHandle()) },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Observe selected drink from DrinkPicker
    LaunchedEffect(Unit) {
        savedStateHandle?.getStateFlow("selected_drink_id", 0L)?.collect { drinkId ->
            if (drinkId > 0) {
                viewModel.handleSelectedDrink(drinkId)
                savedStateHandle["selected_drink_id"] = 0L
            }
        }
    }

    // Navigate on save
    LaunchedEffect(uiState.savedSessionId) {
        uiState.savedSessionId?.let { onSaved(it) }
    }

    // Back handling
    BackHandler(enabled = uiState.hasUnsavedChanges) {
        viewModel.onEvent(SessionBuilderEvent.ShowDiscardDialog)
    }

    SessionBuilderContent(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        onAddDrink = onAddDrink,
        onBack = {
            if (uiState.hasUnsavedChanges) {
                viewModel.onEvent(SessionBuilderEvent.ShowDiscardDialog)
            } else {
                onBack()
            }
        },
        onConfirmDiscard = onBack,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SessionBuilderContent(
    uiState: SessionBuilderUiState,
    onEvent: (SessionBuilderEvent) -> Unit,
    onAddDrink: () -> Unit,
    onBack: () -> Unit,
    onConfirmDiscard: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val timeFormatter = DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault())
    val dateFormatter = DateTimeFormatter.ofPattern("MMM d", Locale.getDefault())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Session") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddDrink,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Add Drink") },
            )
        },
        bottomBar = {
            Column {
                if (uiState.drinks.isNotEmpty()) {
                    TotalsBar(
                        totalCalories = uiState.totalCalories,
                        totalStandardDrinks = uiState.totalStandardDrinks,
                        totalAlcoholGrams = uiState.totalAlcoholGrams,
                    )
                }
                Button(
                    onClick = { onEvent(SessionBuilderEvent.Save) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    enabled = uiState.canSave,
                ) {
                    if (uiState.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.height(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text("Save Session")
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            // Time range chip
            AssistChip(
                onClick = { },
                label = {
                    Text(
                        "${uiState.date.format(dateFormatter)} · " +
                            "${uiState.startTime.format(timeFormatter)} – ${uiState.endTime.format(timeFormatter)}"
                    )
                },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )

            if (uiState.drinks.isEmpty()) {
                EmptyState(
                    message = "No drinks added yet.\nTap \"Add Drink\" to get started.",
                    icon = Icons.Outlined.Info,
                    modifier = Modifier.weight(1f),
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(uiState.drinks, key = { it.drinkOptionId }) { drink ->
                        DrinkCard(
                            drink = drink,
                            onIncrement = {
                                onEvent(SessionBuilderEvent.IncrementQuantity(drink.drinkOptionId))
                            },
                            onDecrement = {
                                onEvent(SessionBuilderEvent.DecrementQuantity(drink.drinkOptionId))
                            },
                            onVolumeChange = { newVol ->
                                onEvent(SessionBuilderEvent.ChangeVolume(drink.drinkOptionId, newVol))
                            },
                            onRemove = {
                                onEvent(SessionBuilderEvent.RemoveDrink(drink.drinkOptionId))
                                scope.launch {
                                    val result = snackbarHostState.showSnackbar(
                                        message = "${drink.name} removed",
                                        actionLabel = "Undo",
                                        duration = SnackbarDuration.Short,
                                    )
                                    if (result == SnackbarResult.ActionPerformed) {
                                        onEvent(SessionBuilderEvent.AddDrink(drink.drinkOptionId))
                                    }
                                }
                            },
                        )
                    }
                    item { Spacer(modifier = Modifier.height(120.dp)) }
                }
            }
        }
    }

    // Discard confirmation dialog
    if (uiState.showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { onEvent(SessionBuilderEvent.DismissDiscardDialog) },
            title = { Text("Discard session?") },
            text = { Text("You have unsaved changes. Are you sure you want to go back?") },
            confirmButton = {
                TextButton(onClick = {
                    onEvent(SessionBuilderEvent.DismissDiscardDialog)
                    onConfirmDiscard()
                }) { Text("Discard") }
            },
            dismissButton = {
                TextButton(onClick = { onEvent(SessionBuilderEvent.DismissDiscardDialog) }) {
                    Text("Keep editing")
                }
            },
        )
    }
}

@Composable
private fun DrinkCard(
    drink: SessionDrinkItem,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onVolumeChange: (Double) -> Unit,
    onRemove: () -> Unit,
) {
    var showVolumeMenu by remember { mutableStateOf(false) }
    var showCustomVolumeDialog by remember { mutableStateOf(false) }
    var customVolumeText by remember { mutableStateOf("") }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = drink.name,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box {
                            Text(
                                text = "${drink.volumeMl.toInt()}ml",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                textDecoration = TextDecoration.Underline,
                                modifier = Modifier.clickable { showVolumeMenu = true },
                            )
                            DropdownMenu(
                                expanded = showVolumeMenu,
                                onDismissRequest = { showVolumeMenu = false },
                            ) {
                                val presets = VolumePresets.presetsForCategory(drink.categoryId)
                                presets.forEach { preset ->
                                    DropdownMenuItem(
                                        text = { Text("${preset.toInt()}ml") },
                                        onClick = {
                                            onVolumeChange(preset)
                                            showVolumeMenu = false
                                        },
                                    )
                                }
                                if (presets.isNotEmpty()) {
                                    HorizontalDivider()
                                }
                                DropdownMenuItem(
                                    text = { Text("Custom...") },
                                    onClick = {
                                        showVolumeMenu = false
                                        customVolumeText = drink.volumeMl.toInt().toString()
                                        showCustomVolumeDialog = true
                                    },
                                )
                            }
                        }
                        Text(
                            text = " · ${drink.abvPercent}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                IconButton(onClick = onRemove) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "Remove",
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                QuantityStepper(
                    quantity = drink.quantity,
                    onIncrement = onIncrement,
                    onDecrement = onDecrement,
                )
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${drink.totalCalories} cal",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = String.format(Locale.US, "%.1fg alcohol", drink.totalAlcoholGrams),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }

    if (showCustomVolumeDialog) {
        AlertDialog(
            onDismissRequest = { showCustomVolumeDialog = false },
            title = { Text("Custom volume") },
            text = {
                OutlinedTextField(
                    value = customVolumeText,
                    onValueChange = { customVolumeText = it.filter { c -> c.isDigit() } },
                    label = { Text("Volume (ml)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val ml = customVolumeText.toDoubleOrNull()
                    if (ml != null && ml > 0) {
                        onVolumeChange(ml)
                    }
                    showCustomVolumeDialog = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showCustomVolumeDialog = false }) { Text("Cancel") }
            },
        )
    }
}
