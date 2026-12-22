package com.example.kidcontrol.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.kidcontrol.data.repository.KidControlRepository
import com.example.kidcontrol.domain.model.KidUserState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = false,
    val busyUserId: String? = null,
    val users: List<KidUserState> = emptyList(),
    val errorMessage: String? = null,
    val statusMessage: String? = null
)

class HomeViewModel(
    private val repository: KidControlRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState(isLoading = true))
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        refresh()
        startLocalCountdownTicker()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching { repository.fetchDashboard() }
                .onSuccess { list ->
                    _uiState.update { it.copy(isLoading = false, users = list) }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = e.message ?: "连接路由器失败"
                        )
                    }
                }
        }
    }

    fun grantTempAllow(user: KidUserState, minutes: Int) {
        runUserAction(user.id, "已为 ${user.name} 放行 $minutes 分钟") {
            repository.grantTempAllow(user.id, user.name, minutes)
        }
    }

    fun blockNow(user: KidUserState) {
        runUserAction(user.id, "已封锁 ${user.name}") {
            repository.blockNow(user.id, user.name)
        }
    }

    fun resumeNow(user: KidUserState) {
        runUserAction(user.id, "已恢复 ${user.name}") {
            repository.resumeNow(user.id, user.name)
        }
    }

    fun setScheduleEnabled(user: KidUserState, enabled: Boolean) {
        runUserAction(user.id, if (enabled) "已启用使用计划" else "已停用使用计划") {
            repository.setScheduleDisabled(user.id, disabled = !enabled)
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(statusMessage = null, errorMessage = null) }
    }

    private fun runUserAction(userId: String, successText: String, block: suspend () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(busyUserId = userId, errorMessage = null) }
            runCatching {
                block()
                repository.fetchDashboard()
            }.onSuccess { updated ->
                _uiState.update {
                    it.copy(
                        busyUserId = null,
                        users = updated,
                        statusMessage = successText
                    )
                }
            }.onFailure { e ->
                _uiState.update {
                    it.copy(
                        busyUserId = null,
                        errorMessage = e.message ?: "操作失败"
                    )
                }
            }
        }
    }

    private fun startLocalCountdownTicker() {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                var needRefresh = false
                _uiState.update { state ->
                    val updated = state.users.map { user ->
                        val temp = user.activeTempAllow ?: return@map user
                        val rem = temp.remainingSeconds ?: return@map user
                        val nextRem = (rem - 1L).coerceAtLeast(0L)
                        if (rem > 0L && nextRem == 0L) {
                            needRefresh = true
                        }
                        user.copy(activeTempAllow = temp.copy(remainingSeconds = nextRem))
                    }
                    state.copy(users = updated)
                }
                if (needRefresh) {
                    delay(2000L)
                    refresh()
                }
            }
        }
    }

    companion object {
        fun factory(repository: KidControlRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return HomeViewModel(repository) as T
                }
            }
        }
    }
}
