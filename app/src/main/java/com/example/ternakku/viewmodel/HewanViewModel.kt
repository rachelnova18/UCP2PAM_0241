package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.repository.TernakRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class HewanUiState(
    val isLoading: Boolean = false,
    val allHewan: List<Hewan> = emptyList(),
    val filteredHewan: List<Hewan> = emptyList(),
    val searchQuery: String = "",
    val errorMessage: String? = null,
    val actionMessage: String? = null
)

class HewanViewModel(private val repository: TernakRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(HewanUiState())
    val uiState: StateFlow<HewanUiState> = _uiState

    fun loadHewan() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            repository.getAllHewan().fold(
                onSuccess = { list ->
                    val query = _uiState.value.searchQuery
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        allHewan = list,
                        filteredHewan = filterList(list, query)
                    )
                },
                onFailure = { err ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = err.message
                    )
                }
            )
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.value = _uiState.value.copy(
            searchQuery = query,
            filteredHewan = filterList(_uiState.value.allHewan, query)
        )
    }

    private fun filterList(list: List<Hewan>, query: String): List<Hewan> {
        if (query.isBlank()) return list
        return list.filter {
            it.nama.contains(query, ignoreCase = true) ||
                    it.jenis.contains(query, ignoreCase = true) ||
                    it.status.contains(query, ignoreCase = true)
        }
    }

    fun createHewan(request: HewanRequest, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            repository.createHewan(request).fold(
                onSuccess = { msg ->
                    _uiState.value = _uiState.value.copy(isLoading = false, actionMessage = msg)
                    loadHewan()
                    onSuccess()
                },
                onFailure = { err ->
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = err.message)
                }
            )
        }
    }

    fun updateHewan(id: Int, request: HewanRequest, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            repository.updateHewan(id, request).fold(
                onSuccess = { msg ->
                    _uiState.value = _uiState.value.copy(isLoading = false, actionMessage = msg)
                    loadHewan()
                    onSuccess()
                },
                onFailure = { err ->
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = err.message)
                }
            )
        }
    }

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            repository.deleteHewan(id).fold(
                onSuccess = { msg ->
                    _uiState.value = _uiState.value.copy(isLoading = false, actionMessage = msg)
                    loadHewan()
                },
                onFailure = { err ->
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = err.message)
                }
            )
        }
    }
}