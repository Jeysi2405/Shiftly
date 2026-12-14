package com.example.shiftly.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.shiftly.data.local.IouEntrySetting
import com.example.shiftly.data.repository.ShiftlyRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ToolsUiState(
    val currencySymbol: String = "₱",
    val iouEntries: List<IouEntrySetting> = emptyList()
)

class ToolsViewModel(
    private val repository: ShiftlyRepository
) : ViewModel() {

    val uiState: StateFlow<ToolsUiState> = combine(
        repository.currencySymbol,
        repository.iouEntries
    ) { currency, ious ->
        ToolsUiState(
            currencySymbol = currency,
            iouEntries = ious
        )
    }
        .flowOn(Dispatchers.IO)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ToolsUiState()
        )

    fun updateIouEntries(items: List<IouEntrySetting>) {
        viewModelScope.launch {
            repository.updateIouEntries(items)
        }
    }

    class Factory(private val repository: ShiftlyRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ToolsViewModel(repository) as T
        }
    }
}
