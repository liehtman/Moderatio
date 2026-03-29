package com.moderatio.app.ui.drinkpicker

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.moderatio.app.data.remote.WebDrinkResult
import com.moderatio.app.domain.model.DrinkCategory
import com.moderatio.app.domain.model.DrinkOption
import com.moderatio.app.domain.model.DrinkSubcategory
import java.util.Locale

@Composable
fun DrinkPickerScreen(
    onDrinkSelected: (Long) -> Unit,
    onBack: () -> Unit,
    viewModel: DrinkPickerViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // When a custom drink is saved, return its ID
    LaunchedEffect(uiState.savedCustomDrinkId) {
        uiState.savedCustomDrinkId?.let { id ->
            onDrinkSelected(id)
        }
    }

    BackHandler(enabled = viewModel.canNavigateBack) {
        viewModel.onEvent(DrinkPickerEvent.NavigateBack)
    }

    DrinkPickerContent(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        onDrinkSelected = onDrinkSelected,
        onBack = {
            if (viewModel.canNavigateBack) {
                viewModel.onEvent(DrinkPickerEvent.NavigateBack)
            } else {
                onBack()
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DrinkPickerContent(
    uiState: DrinkPickerUiState,
    onEvent: (DrinkPickerEvent) -> Unit,
    onDrinkSelected: (Long) -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(uiState.title)
                        uiState.breadcrumb?.let { crumb ->
                            Text(
                                text = crumb,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                },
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
                .padding(padding),
        ) {
            // Search bar
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { onEvent(DrinkPickerEvent.SearchQueryChanged(it)) },
                placeholder = { Text("Search drinks...") },
                singleLine = true,
                leadingIcon = {
                    Icon(Icons.Filled.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onEvent(DrinkPickerEvent.ClearSearch) }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear")
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )

            if (uiState.isSearchActive) {
                if (uiState.showWebResults) {
                    // Web search results
                    WebResultsList(
                        results = uiState.webSearchResults,
                        isSearching = uiState.isWebSearching,
                        error = uiState.webSearchError,
                        onSelect = { onEvent(DrinkPickerEvent.SelectWebResult(it)) },
                        onAddManually = { onEvent(DrinkPickerEvent.AddManually) },
                        onBack = { onEvent(DrinkPickerEvent.DismissWebResults) },
                    )
                } else {
                    // Local search results
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(uiState.searchResults, key = { it.id }) { option ->
                            ListItem(
                                headlineContent = { Text(option.name) },
                                supportingContent = {
                                    Text(
                                        text = "${option.defaultVolumeMl.toInt()}ml · ${option.abvPercent}% · ${option.caloriesPerServing.toInt()} cal",
                                    )
                                },
                                modifier = Modifier
                                    .clickable { onDrinkSelected(option.id) }
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                            )
                        }
                        // "Search online" button
                        item {
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { onEvent(DrinkPickerEvent.SearchOnline) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                enabled = !uiState.isWebSearching,
                            ) {
                                if (uiState.isWebSearching) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.height(20.dp),
                                        strokeWidth = 2.dp,
                                    )
                                } else {
                                    Text("Can't find it? Search online")
                                }
                            }
                        }
                    }
                }
            } else if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            } else {
                AnimatedContent(
                    targetState = uiState.currentLevel,
                    transitionSpec = {
                        if (targetState.ordinal > initialState.ordinal) {
                            slideInHorizontally { it } togetherWith slideOutHorizontally { -it }
                        } else {
                            slideInHorizontally { -it } togetherWith slideOutHorizontally { it }
                        }
                    },
                    label = "picker_level",
                ) { level ->
                    when (level) {
                        PickerLevel.Category -> CategoryList(
                            categories = uiState.categories,
                            onSelect = { onEvent(DrinkPickerEvent.SelectCategory(it)) },
                        )
                        PickerLevel.Subcategory -> SubcategoryList(
                            subcategories = uiState.subcategories,
                            onSelect = { onEvent(DrinkPickerEvent.SelectSubcategory(it)) },
                        )
                        PickerLevel.Option -> OptionList(
                            options = uiState.options,
                            onSelect = { onDrinkSelected(it.id) },
                        )
                    }
                }
            }
        }
    }

    // Confirm custom drink dialog
    if (uiState.showConfirmDialog && uiState.confirmDrinkData != null) {
        ConfirmCustomDrinkDialog(
            initial = uiState.confirmDrinkData,
            onConfirm = { name, vol, abv, cal ->
                onEvent(DrinkPickerEvent.ConfirmCustomDrink(name, vol, abv, cal))
            },
            onDismiss = { onEvent(DrinkPickerEvent.DismissConfirmDialog) },
        )
    }
}

@Composable
private fun WebResultsList(
    results: List<WebDrinkResult>,
    isSearching: Boolean,
    error: String?,
    onSelect: (WebDrinkResult) -> Unit,
    onAddManually: () -> Unit,
    onBack: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        TextButton(
            onClick = onBack,
            modifier = Modifier.padding(horizontal = 8.dp),
        ) {
            Text("← Back to local results")
        }

        if (isSearching) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        } else if (results.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = error ?: "No results found online",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onAddManually) {
                    Text("Add manually")
                }
            }
        } else {
            Text(
                text = "Online results",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
            LazyColumn {
                items(results, key = { it.name }) { result ->
                    ListItem(
                        headlineContent = { Text(result.name) },
                        supportingContent = {
                            Text(
                                text = "${result.abvPercent}% ABV · ${result.defaultVolumeMl.toInt()}ml · ${result.caloriesPerServing.toInt()} cal",
                            )
                        },
                        modifier = Modifier
                            .clickable { onSelect(result) }
                            .fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun ConfirmCustomDrinkDialog(
    initial: WebDrinkResult,
    onConfirm: (name: String, volumeMl: Double, abvPercent: Double, caloriesPerServing: Double) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember { mutableStateOf(initial.name) }
    var volumeText by remember { mutableStateOf(initial.defaultVolumeMl.toInt().toString()) }
    var abvText by remember { mutableStateOf(String.format(Locale.US, "%.1f", initial.abvPercent)) }
    var caloriesText by remember { mutableStateOf(initial.caloriesPerServing.toInt().toString()) }
    var showErrors by remember { mutableStateOf(false) }

    val nameError = showErrors && name.isBlank()
    val volError = showErrors && (volumeText.toDoubleOrNull()?.let { it <= 0 } ?: true)
    val abvError = showErrors && (abvText.toDoubleOrNull()?.let { it <= 0 } ?: true)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add custom drink") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    singleLine = true,
                    isError = nameError,
                    supportingText = if (nameError) {
                        { Text("Name is required") }
                    } else null,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = volumeText,
                    onValueChange = { volumeText = it.filter { c -> c.isDigit() } },
                    label = { Text("Volume (ml)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    isError = volError,
                    supportingText = if (volError) {
                        { Text("Enter a valid volume") }
                    } else null,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = abvText,
                    onValueChange = { abvText = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("ABV (%)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    isError = abvError,
                    supportingText = if (abvError) {
                        { Text("Enter a valid ABV") }
                    } else null,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = caloriesText,
                    onValueChange = { caloriesText = it.filter { c -> c.isDigit() } },
                    label = { Text("Calories per serving") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    showErrors = true
                    val vol = volumeText.toDoubleOrNull() ?: return@Button
                    val abv = abvText.toDoubleOrNull() ?: return@Button
                    val cal = caloriesText.toDoubleOrNull() ?: 0.0
                    if (name.isNotBlank() && vol > 0 && abv > 0) {
                        onConfirm(name.trim(), vol, abv, cal)
                    }
                },
            ) { Text("Add") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
private fun CategoryList(
    categories: List<DrinkCategory>,
    onSelect: (DrinkCategory) -> Unit,
) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(categories, key = { it.id }) { category ->
            ListItem(
                headlineContent = { Text(category.name) },
                trailingContent = {
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                },
                modifier = Modifier.clickable { onSelect(category) },
            )
        }
    }
}

@Composable
private fun SubcategoryList(
    subcategories: List<DrinkSubcategory>,
    onSelect: (DrinkSubcategory) -> Unit,
) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(subcategories, key = { it.id }) { subcategory ->
            ListItem(
                headlineContent = { Text(subcategory.name) },
                trailingContent = {
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                },
                modifier = Modifier.clickable { onSelect(subcategory) },
            )
        }
    }
}

@Composable
private fun OptionList(
    options: List<DrinkOption>,
    onSelect: (DrinkOption) -> Unit,
) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(options, key = { it.id }) { option ->
            ListItem(
                headlineContent = { Text(option.name) },
                supportingContent = {
                    Text(
                        text = "${option.defaultVolumeMl.toInt()}ml · ${option.abvPercent}% · ${option.caloriesPerServing.toInt()} cal",
                    )
                },
                modifier = Modifier
                    .clickable { onSelect(option) }
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
            )
        }
    }
}
