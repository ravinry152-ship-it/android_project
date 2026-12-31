package com.example.farmerdegital.uiscreen.store

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.farmerdegital.R
import com.example.farmerdegital.data.models.FarmerShop
import com.example.farmerdegital.data.repository.StoreRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StoreUiState(
    val shops: List<FarmerShop> = emptyList(),
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val submitError: String? = null,
    val message: String? = null
)

class StoreViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = StoreRepositoryImpl()

    private val _uiState = MutableStateFlow(StoreUiState())
    val uiState: StateFlow<StoreUiState> = _uiState.asStateFlow()

    private fun msg(resId: Int, vararg args: Any): String =
        getApplication<Application>().getString(resId, *args)

    init {
        loadStores()
    }

    fun loadStores() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            repository.getStores()
                .onSuccess { shops ->
                    _uiState.update { it.copy(shops = shops, isLoading = false) }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            message = e.message ?: msg(R.string.store_load_failed)
                        )
                    }
                }
        }
    }

    fun createStore(
        farmName: String,
        storeName: String,
        address: String,
        linkContect: String,
        onSuccess: () -> Unit = {}
    ) {
        submitStore(
            successMessage = msg(R.string.store_create_success),
            onSuccess = onSuccess
        ) {
            repository.createStore(farmName, storeName, address, linkContect)
        }
    }

    fun updateStore(
        id: Int,
        farmName: String,
        storeName: String,
        address: String,
        linkContect: String,
        onSuccess: () -> Unit = {}
    ) {
        submitStore(
            successMessage = msg(R.string.store_update_success),
            onSuccess = onSuccess
        ) {
            repository.updateStore(id, farmName, storeName, address, linkContect)
        }
    }

    fun deleteStore(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, submitError = null) }

            repository.deleteStore(id)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            shops = it.shops.filterNot { shop -> shop.id == id },
                            isSubmitting = false,
                            message = msg(R.string.store_delete_success)
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            message = e.message ?: msg(R.string.store_delete_failed)
                        )
                    }
                }
        }
    }

    fun clearSubmitError() {
        _uiState.update { it.copy(submitError = null) }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }

    private fun submitStore(
        successMessage: String,
        onSuccess: () -> Unit,
        request: suspend () -> Result<FarmerShop>
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, submitError = null) }

            request()
                .onSuccess { shop ->
                    _uiState.update { state ->
                        val shops = if (state.shops.any { it.id == shop.id }) {
                            state.shops.map { if (it.id == shop.id) shop else it }
                        } else {
                            listOf(shop) + state.shops
                        }
                        state.copy(
                            shops = shops,
                            isSubmitting = false,
                            message = successMessage
                        )
                    }
                    onSuccess()
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            submitError = e.message ?: msg(R.string.store_save_failed)
                        )
                    }
                }
        }
    }
}
