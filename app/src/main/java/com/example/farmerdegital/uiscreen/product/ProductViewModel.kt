package com.example.farmerdegital.uiscreen.product

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.farmerdegital.data.models.Product
import com.example.farmerdegital.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import okhttp3.RequestBody

data class ProductUiState(
    val products: List<Product> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val actionMessage: String? = null
) {
    val errorMessage: String? get() = error
}

class ProductViewModel(
    private val repository: ProductRepository = ProductRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductUiState())
    val uiState: StateFlow<ProductUiState> = _uiState.asStateFlow()

    private var isMyProductsMode: Boolean = false

    init {
        loadProducts()
    }

    fun loadProducts() {
        isMyProductsMode = false
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            repository.getProducts().fold(
                onSuccess = { products ->
                    _uiState.update {
                        it.copy(
                            products = products,
                            isLoading = false,
                            error = null
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = error.message ?: "Failed to load products"
                        )
                    }
                }
            )
        }
    }

    fun loadMyProducts() {
        isMyProductsMode = true
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            repository.getMyProduct().fold(
                onSuccess = { myProducts ->
                    _uiState.update {
                        it.copy(
                            products = myProducts,
                            isLoading = false,
                            error = null
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = error.message ?: "មិនអាចទាញទំនិញរបស់អ្នកបានទេ"
                        )
                    }
                }
            )
        }
    }

    private fun refreshCurrentList() {
        if (isMyProductsMode) {
            loadMyProducts()
        } else {
            loadProducts()
        }
    }

    fun addProduct(product: Product) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, actionMessage = null) }

            repository.postProduct(product).fold(
                onSuccess = { response ->
                    if (response.isSuccessful) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                actionMessage = "បន្ថែមផលិតផលបានជោគជ័យ"
                            )
                        }
                        refreshCurrentList()
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = "បន្ថែមបរាជ័យ (${response.code()})"
                            )
                        }
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = error.message ?: "Failed to add product"
                        )
                    }
                }
            )
        }
    }

    fun addProductMultipart(
        productName: RequestBody,
        farmerId: RequestBody,
        category: RequestBody,
        productPrice: RequestBody,
        productDescription: RequestBody,
        location: RequestBody,
        phoneNumber: RequestBody,
        quantity: RequestBody,
        productImage: MultipartBody.Part? = null
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, actionMessage = null) }

            try {
                val response = repository.postProductMultipart(
                    productName = productName,
                    farmerId = farmerId,
                    category = category,
                    productPrice = productPrice,
                    productDescription = productDescription,
                    location = location,
                    phoneNumber = phoneNumber,
                    quantity = quantity,
                    productImage = productImage
                )

                if (response.isSuccessful) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            actionMessage = "បន្ថែមផលិតផលបានជោគជ័យ"
                        )
                    }
                    refreshCurrentList()
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = "បន្ថែមបរាជ័យ (${response.code()})"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to add product"
                    )
                }
            }
        }
    }

    fun updateProduct(id: Int, product: Product) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, actionMessage = null) }

            repository.updateProduct(id, product).fold(
                onSuccess = { response ->
                    if (response.isSuccessful) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                actionMessage = "កែប្រែផលិតផលបានជោគជ័យ"
                            )
                        }
                        refreshCurrentList()
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = "កែប្រែបរាជ័យ (${response.code()})"
                            )
                        }
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = error.message ?: "Failed to update product"
                        )
                    }
                }
            )
        }
    }

    fun deleteProduct(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, actionMessage = null) }

            repository.deleteProduct(id).fold(
                onSuccess = { response ->
                    if (response.isSuccessful) {
                        val msg = response.body()?.message ?: "លុបផលិតផលបានជោគជ័យ"
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                actionMessage = msg
                            )
                        }
                        refreshCurrentList()
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = "លុបបរាជ័យ (${response.code()})"
                            )
                        }
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = error.message ?: "Failed to delete product"
                        )
                    }
                }
            )
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(error = null, actionMessage = null) }
    }
}