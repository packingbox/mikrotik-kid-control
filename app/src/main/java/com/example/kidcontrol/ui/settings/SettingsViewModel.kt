package com.example.kidcontrol.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.kidcontrol.data.local.RouterConfigStore
import com.example.kidcontrol.data.repository.KidControlRepository
import com.example.kidcontrol.domain.model.RouterConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val baseUrl: String = "https://192.168.88.1",
    val username: String = "kidctrl",
    val password: String = "",
    val trustSelfSigned: Boolean = true,
    val isTesting: Boolean = false,
    val message: String? = null,
    val isError: Boolean = false,
    val savedSuccess: Boolean = false
)

class SettingsViewModel(
    private val configStore: RouterConfigStore,
    private val repository: KidControlRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        configStore.load().let { cfg ->
            SettingsUiState(
                baseUrl = cfg.baseUrl,
                username = cfg.username,
                password = cfg.password,
                trustSelfSigned = cfg.trustSelfSigned
            )
        }
    )
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun onBaseUrlChange(v: String) = _uiState.update { it.copy(baseUrl = v) }
    fun onUsernameChange(v: String) = _uiState.update { it.copy(username = v) }
    fun onPasswordChange(v: String) = _uiState.update { it.copy(password = v) }
    fun onTrustSelfSignedChange(v: Boolean) = _uiState.update { it.copy(trustSelfSigned = v) }

    fun testAndSave() {
        val state = _uiState.value
        val config = RouterConfig(
            baseUrl = state.baseUrl,
            username = state.username,
            password = state.password,
            trustSelfSigned = state.trustSelfSigned
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isTesting = true, message = null, isError = false) }
            runCatching { repository.testConnection(config) }
                .onSuccess { res ->
                    configStore.save(config)
                    _uiState.update {
                        it.copy(
                            isTesting = false,
                            isError = false,
                            message = "连接成功：${res.boardName} (RouterOS ${res.version})",
                            savedSuccess = true
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isTesting = false,
                            isError = true,
                            message = "连接失败：${e.message ?: "请检查地址、账号与 REST API 是否开启"}"
                        )
                    }
                }
        }
    }

    fun saveWithoutTest() {
        val state = _uiState.value
        configStore.save(
            RouterConfig(
                baseUrl = state.baseUrl,
                username = state.username,
                password = state.password,
                trustSelfSigned = state.trustSelfSigned
            )
        )
        _uiState.update { it.copy(savedSuccess = true) }
    }

    companion object {
        fun factory(
            configStore: RouterConfigStore,
            repository: KidControlRepository
        ): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SettingsViewModel(configStore, repository) as T
                }
            }
        }
    }
}
