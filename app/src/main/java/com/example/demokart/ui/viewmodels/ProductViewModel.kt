package com.example.demokart.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.demokart.data.repositories.FakeStoreRepository
import com.example.demokart.model.Product
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductListViewModel @Inject constructor(
    private val repository: FakeStoreRepository
) : ViewModel() {

    var uiState by mutableStateOf(ProductListUiState())
        private set

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    init {
        fetchProducts()
    }

    private fun fetchProducts() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true)
            try {
                val products = repository.getAllProducts()
                uiState = uiState.copy(
                    products = products,
                    filteredProducts = products,
                    isLoading = false
                )
            } catch (e: Exception) {
                uiState = uiState.copy(error = e.message ?: "Something went wrong", isLoading = false)
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        val filtered = if (query.isBlank()) {
            uiState.products
        } else {
            uiState.products.filter {
                it.title.contains(query, ignoreCase = true) ||
                        it.category.contains(query, ignoreCase = true)
            }
        }
        uiState = uiState.copy(filteredProducts = filtered)
    }
}

data class ProductListUiState(
    val isLoading: Boolean = false,
    val products: List<Product> = emptyList(),
    val filteredProducts: List<Product> = emptyList(),
    val error: String? = null
)

