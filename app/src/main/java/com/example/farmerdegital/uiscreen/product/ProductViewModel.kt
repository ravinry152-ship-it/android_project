
package com.example.farmerdegital.uiscreen.product

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.farmerdegital.data.models.Product
import com.example.farmerdegital.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProductUiState(
    val products: List<Product> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
) {
    val errorMessage: String? get() = error
}

class ProductViewModel(
    private val repository: ProductRepository = ProductRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductUiState())

    val uiState: StateFlow<ProductUiState> = _uiState.asStateFlow()

    init {
        loadProducts()
    }

    fun loadProducts() {
        viewModelScope.launch {
            _uiState.value = ProductUiState(isLoading = true)

            repository.getProducts().fold(
                onSuccess = { products ->
                    _uiState.value = ProductUiState(
                        products = products
                    )
                },
                onFailure = { error ->
                    _uiState.value = ProductUiState(
                        error = error.message ?: "Failed to load products"
                    )
                }
            )
        }
    }
}
