package com.example.kidcontrol.ui.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.kidcontrol.data.repository.KidControlRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ScheduleEditUiState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val userName: String = "",
    val schedules: Map<String, String> = emptyMap(),
    val errorMessage: String? = null,
    val saved: Boolean = false
)

class ScheduleEditViewModel(
    private val repository: KidControlRepository,
    private val userId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScheduleEditUiState())
    val uiState: StateFlow<ScheduleEditUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching { repository.fetchDashboard().first { it.id == userId } }
                .onSuccess { user ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            userName = user.name,
                            schedules = user.weeklySchedules
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = e.message ?: "读取计划失败")
                    }
                }
        }
    }

    fun updateDay(dayKey: String, value: String) {
        _uiState.update { state ->
            state.copy(schedules = state.schedules.toMutableMap().apply { put(dayKey, value) })
        }
    }

    fun save() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            runCatching { repository.updateWeeklySchedule(userId, _uiState.value.schedules) }
                .onSuccess {
                    _uiState.update { it.copy(isSaving = false, saved = true) }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isSaving = false, errorMessage = e.message ?: "保存失败")
                    }
                }
        }
    }

    companion object {
        fun factory(
            repository: KidControlRepository,
            userId: String
        ): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ScheduleEditViewModel(repository, userId) as T
                }
            }
        }
    }
}
