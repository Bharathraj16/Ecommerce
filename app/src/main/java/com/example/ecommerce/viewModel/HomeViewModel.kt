// viewModel/HomeViewModel.kt
package com.example.ecommerce.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecommerce.model.Product
import com.example.ecommerce.repo.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val productRepository: ProductRepository
) : ViewModel() {

    // Input flows
    private val _searchQuery = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow<String?>(null)

    // Output: Combined UI state
    @OptIn(FlowPreview::class)
    val uiState: StateFlow<HomeUiState> = combine(
        _searchQuery.debounce(300),
        _selectedCategory,
        productRepository.getAllProductsFlow()  // ← Live Firestore Flow
    ) { query, category, allProducts ->

        val filtered = allProducts.filter { product ->
            val matchesQuery = query.isBlank() ||
                    product.name.contains(query, ignoreCase = true) ||
                    (product.description?.contains(query, ignoreCase = true) == true)

            val matchesCategory = category == null || product.category == category

            matchesQuery && matchesCategory
        }

        when {
            filtered.isEmpty() && query.isNotBlank() ->
                HomeUiState.Empty("No results for '$query'")

            filtered.isEmpty() ->
                HomeUiState.Empty("No products available")

            else ->
                HomeUiState.Success(filtered)
        }
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = HomeUiState.Loading
        )

    // Public functions to update filters
    fun setSearchQuery(query: String) {
        _searchQuery.value = query.trim()
    }

    fun setCategory(category: String?) {
        _selectedCategory.value = if (category == "All") null else category
    }
}

// Sealed class for UI states
sealed class HomeUiState {
    object Loading : HomeUiState()
    data class Success(val products: List<Product>) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
    data class Empty(val message: String) : HomeUiState()
}