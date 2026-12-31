package com.example.farmerdegital.uiscreen.product

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.farmerdegital.R
import com.example.farmerdegital.data.models.CategoryItem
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
    val categories: List<CategoryItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val actionMessage: String? = null
) {
    val errorMessage: String? get() = error
}



class ProductViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = ProductRepository()

    private val _uiState = MutableStateFlow(ProductUiState())
    val uiState: StateFlow<ProductUiState> = _uiState.asStateFlow()

    private var isMyProductsMode: Boolean = false

    private fun msg(resId: Int, vararg args: Any): String =
        getApplication<Application>().getString(resId, *args)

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
                            error = error.message ?: msg(R.string.product_load_failed)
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
                            error = error.message ?: msg(R.string.product_my_load_failed)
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
                                actionMessage = msg(R.string.product_add_success)
                            )
                        }
                        refreshCurrentList()
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = msg(R.string.product_add_failed_code, response.code())
                            )
                        }
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = error.message ?: msg(R.string.product_add_failed)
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
                            actionMessage = msg(R.string.product_add_success)
                        )
                    }
                    refreshCurrentList()
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = msg(R.string.product_add_failed_code, response.code())
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: msg(R.string.product_add_failed)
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
                                actionMessage = msg(R.string.product_update_success)
                            )
                        }
                        refreshCurrentList()
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = msg(R.string.product_update_failed_code, response.code())
                            )
                        }
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = error.message ?: msg(R.string.product_update_failed)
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
                        val serverMsg = response.body()?.message
                        val successMsg = serverMsg ?: getApplication<Application>().getString(R.string.product_delete_success)
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                actionMessage = successMsg
                            )
                        }
                        refreshCurrentList()
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = msg(R.string.product_delete_failed_code, response.code())
                            )
                        }
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = error.message ?: msg(R.string.product_delete_failed)
                        )
                    }
                }
            )
        }
    }

    init {
        loadProducts()
        fetchCategories() // Load categories ទុកជាស្រេចតាំងពីចូល ViewModel
    }

    fun fetchCategories() {
        viewModelScope.launch {
            repository.getCategories().fold(
                onSuccess = { remoteCategories ->
                    if (remoteCategories.isNotEmpty()) {
                        _uiState.update { it.copy(categories = remoteCategories) }
                    }
                },
                onFailure = { error ->
                    error.printStackTrace()
                    // ទុកឲ្យ UI ប្រើ fallback suggestedCategories ដោយស្វ័យប្រវត្តិ
                }
            )
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(error = null, actionMessage = null) }
    }
}
