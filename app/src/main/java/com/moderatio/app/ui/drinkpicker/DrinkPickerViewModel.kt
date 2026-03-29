package com.moderatio.app.ui.drinkpicker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moderatio.app.data.remote.DrinkSearchApi
import com.moderatio.app.data.remote.WebDrinkResult
import com.moderatio.app.di.AppModule
import kotlinx.coroutines.delay
import com.moderatio.app.domain.model.DrinkCategory
import com.moderatio.app.domain.model.DrinkOption
import com.moderatio.app.domain.model.DrinkSubcategory
import com.moderatio.app.domain.repository.DrinkCatalogRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class PickerLevel { Category, Subcategory, Option }

data class DrinkPickerUiState(
    val currentLevel: PickerLevel = PickerLevel.Category,
    val categories: List<DrinkCategory> = emptyList(),
    val subcategories: List<DrinkSubcategory> = emptyList(),
    val options: List<DrinkOption> = emptyList(),
    val selectedCategory: DrinkCategory? = null,
    val selectedSubcategory: DrinkSubcategory? = null,
    val isLoading: Boolean = true,
    val searchQuery: String = "",
    val searchResults: List<DrinkOption> = emptyList(),
    val isSearchActive: Boolean = false,
    // Web search
    val isWebSearching: Boolean = false,
    val webSearchResults: List<WebDrinkResult> = emptyList(),
    val showWebResults: Boolean = false,
    val webSearchError: String? = null,
    // Confirm dialog for web result
    val showConfirmDialog: Boolean = false,
    val confirmDrinkData: WebDrinkResult? = null,
    val savedCustomDrinkId: Long? = null,
) {
    val title: String
        get() = when (currentLevel) {
            PickerLevel.Category -> "Select Category"
            PickerLevel.Subcategory -> selectedCategory?.name ?: "Select Type"
            PickerLevel.Option -> selectedSubcategory?.name ?: "Select Drink"
        }

    val breadcrumb: String?
        get() = when (currentLevel) {
            PickerLevel.Category -> null
            PickerLevel.Subcategory -> selectedCategory?.name
            PickerLevel.Option -> "${selectedCategory?.name} > ${selectedSubcategory?.name}"
        }
}

sealed interface DrinkPickerEvent {
    data class SelectCategory(val category: DrinkCategory) : DrinkPickerEvent
    data class SelectSubcategory(val subcategory: DrinkSubcategory) : DrinkPickerEvent
    data object NavigateBack : DrinkPickerEvent
    data class SearchQueryChanged(val query: String) : DrinkPickerEvent
    data object ClearSearch : DrinkPickerEvent
    data object SearchOnline : DrinkPickerEvent
    data object AddManually : DrinkPickerEvent
    data class SelectWebResult(val result: WebDrinkResult) : DrinkPickerEvent
    data class ConfirmCustomDrink(
        val name: String,
        val volumeMl: Double,
        val abvPercent: Double,
        val caloriesPerServing: Double,
    ) : DrinkPickerEvent
    data object DismissConfirmDialog : DrinkPickerEvent
    data object DismissWebResults : DrinkPickerEvent
}

class DrinkPickerViewModel(
    private val catalogRepository: DrinkCatalogRepository = AppModule.drinkCatalogRepository,
    private val searchApi: DrinkSearchApi = AppModule.drinkSearchApi,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DrinkPickerUiState())
    val uiState: StateFlow<DrinkPickerUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadCategories()
    }

    fun onEvent(event: DrinkPickerEvent) {
        when (event) {
            is DrinkPickerEvent.SelectCategory -> selectCategory(event.category)
            is DrinkPickerEvent.SelectSubcategory -> selectSubcategory(event.subcategory)
            DrinkPickerEvent.NavigateBack -> navigateBack()
            is DrinkPickerEvent.SearchQueryChanged -> onSearchQueryChanged(event.query)
            DrinkPickerEvent.ClearSearch -> clearSearch()
            DrinkPickerEvent.SearchOnline -> searchOnline()
            DrinkPickerEvent.AddManually -> addManually()
            is DrinkPickerEvent.SelectWebResult -> selectWebResult(event.result)
            is DrinkPickerEvent.ConfirmCustomDrink -> confirmCustomDrink(
                event.name, event.volumeMl, event.abvPercent, event.caloriesPerServing,
            )
            DrinkPickerEvent.DismissConfirmDialog -> _uiState.update {
                it.copy(showConfirmDialog = false, confirmDrinkData = null)
            }
            DrinkPickerEvent.DismissWebResults -> _uiState.update {
                it.copy(showWebResults = false, webSearchResults = emptyList())
            }
        }
    }

    private fun onSearchQueryChanged(query: String) {
        _uiState.update {
            it.copy(
                searchQuery = query,
                isSearchActive = query.isNotBlank(),
                showWebResults = false,
                webSearchResults = emptyList(),
            )
        }
        searchJob?.cancel()
        if (query.isBlank()) {
            _uiState.update { it.copy(searchResults = emptyList()) }
            return
        }
        searchJob = viewModelScope.launch {
            delay(300L) // debounce keystrokes
            catalogRepository.searchOptions(query).collect { results ->
                _uiState.update { it.copy(searchResults = results) }
            }
        }
    }

    private fun clearSearch() {
        searchJob?.cancel()
        _uiState.update {
            it.copy(
                searchQuery = "",
                searchResults = emptyList(),
                isSearchActive = false,
                showWebResults = false,
                webSearchResults = emptyList(),
                webSearchError = null,
            )
        }
    }

    private fun searchOnline() {
        val query = _uiState.value.searchQuery
        if (query.isBlank()) return

        _uiState.update { it.copy(isWebSearching = true, webSearchError = null) }
        viewModelScope.launch {
            val results = searchApi.search(query)
            _uiState.update {
                it.copy(
                    isWebSearching = false,
                    webSearchResults = results,
                    showWebResults = true,
                    webSearchError = if (results.isEmpty()) {
                        "No results found. Try a simpler name or add manually."
                    } else null,
                )
            }
        }
    }

    private fun addManually() {
        val query = _uiState.value.searchQuery.trim()
        _uiState.update {
            it.copy(
                showConfirmDialog = true,
                confirmDrinkData = WebDrinkResult(
                    name = query,
                    abvPercent = 40.0,
                    caloriesPer100ml = 220.0,
                ),
            )
        }
    }

    private fun selectWebResult(result: WebDrinkResult) {
        _uiState.update {
            it.copy(showConfirmDialog = true, confirmDrinkData = result)
        }
    }

    private fun confirmCustomDrink(
        name: String,
        volumeMl: Double,
        abvPercent: Double,
        caloriesPerServing: Double,
    ) {
        viewModelScope.launch {
            val id = catalogRepository.saveCustomDrink(
                name = name,
                volumeMl = volumeMl,
                abvPercent = abvPercent,
                caloriesPerServing = caloriesPerServing,
            )
            _uiState.update {
                it.copy(
                    showConfirmDialog = false,
                    confirmDrinkData = null,
                    showWebResults = false,
                    savedCustomDrinkId = id,
                )
            }
        }
    }

    private fun loadCategories() {
        viewModelScope.launch {
            catalogRepository.getCategories().collect { categories ->
                _uiState.update {
                    it.copy(
                        categories = categories.filter { cat -> cat.id != CUSTOM_CATEGORY_ID },
                        isLoading = false,
                    )
                }
            }
        }
    }

    companion object {
        private const val CUSTOM_CATEGORY_ID = 5L
    }

    private fun selectCategory(category: DrinkCategory) {
        _uiState.update {
            it.copy(
                currentLevel = PickerLevel.Subcategory,
                selectedCategory = category,
                isLoading = true,
            )
        }
        viewModelScope.launch {
            catalogRepository.getSubcategories(category.id).collect { subcategories ->
                _uiState.update {
                    it.copy(subcategories = subcategories, isLoading = false)
                }
            }
        }
    }

    private fun selectSubcategory(subcategory: DrinkSubcategory) {
        _uiState.update {
            it.copy(
                currentLevel = PickerLevel.Option,
                selectedSubcategory = subcategory,
                isLoading = true,
            )
        }
        viewModelScope.launch {
            catalogRepository.getOptions(subcategory.id).collect { options ->
                _uiState.update {
                    it.copy(options = options, isLoading = false)
                }
            }
        }
    }

    private fun navigateBack() {
        _uiState.update {
            when (it.currentLevel) {
                PickerLevel.Option -> it.copy(
                    currentLevel = PickerLevel.Subcategory,
                    selectedSubcategory = null,
                    options = emptyList(),
                )
                PickerLevel.Subcategory -> it.copy(
                    currentLevel = PickerLevel.Category,
                    selectedCategory = null,
                    subcategories = emptyList(),
                )
                PickerLevel.Category -> it // already at root
            }
        }
    }

    /** Whether the picker can go back one level internally. */
    val canNavigateBack: Boolean
        get() = _uiState.value.currentLevel != PickerLevel.Category
}
