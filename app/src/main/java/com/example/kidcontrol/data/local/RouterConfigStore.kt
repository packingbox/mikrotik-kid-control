package com.example.kidcontrol.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.example.kidcontrol.domain.model.RouterConfig

class RouterConfigStore(context: Context) {

    private val prefs: SharedPreferences = createPrefs(context)

    private fun createPrefs(context: Context): SharedPreferences {
        return runCatching {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            EncryptedSharedPreferences.create(
                context,
                FILE_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        }.getOrElse {
            context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
        }
    }

    fun load(): RouterConfig {
        return RouterConfig(
            baseUrl = prefs.getString(KEY_BASE_URL, "https://192.168.88.1").orEmpty(),
            username = prefs.getString(KEY_USERNAME, "kidctrl").orEmpty(),
            password = prefs.getString(KEY_PASSWORD, "").orEmpty(),
            trustSelfSigned = prefs.getBoolean(KEY_TRUST_SELF_SIGNED, true)
        )
    }

    fun save(config: RouterConfig) {
        prefs.edit()
            .putString(KEY_BASE_URL, config.normalizedBaseUrl())
            .putString(KEY_USERNAME, config.username.trim())
            .putString(KEY_PASSWORD, config.password)
            .putBoolean(KEY_TRUST_SELF_SIGNED, config.trustSelfSigned)
            .apply()
    }

    fun isConfigured(): Boolean {
        val cfg = load()
        return cfg.baseUrl.isNotBlank() && cfg.username.isNotBlank() && cfg.password.isNotBlank()
    }

    companion object {
        private const val FILE_NAME = "router_config_secure"
        private const val KEY_BASE_URL = "base_url"
        private const val KEY_USERNAME = "username"
        private const val KEY_PASSWORD = "password"
        private const val KEY_TRUST_SELF_SIGNED = "trust_self_signed"
    }
}
