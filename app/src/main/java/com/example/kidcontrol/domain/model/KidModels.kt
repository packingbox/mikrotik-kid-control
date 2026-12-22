package com.example.kidcontrol.domain.model

data class RouterConfig(
    val baseUrl: String,
    val username: String,
    val password: String,
    val trustSelfSigned: Boolean = true
) {
    fun normalizedBaseUrl(): String {
        val trimmed = baseUrl.trim().ifBlank { "https://192.168.88.1" }
        val withScheme = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "https://$trimmed"
        }
        return if (withScheme.endsWith("/")) withScheme else "$withScheme/"
    }
}

data class KidDevice(
    val id: String,
    val displayName: String,
    val macAddress: String,
    val ipAddress: String,
    val isBlocked: Boolean,
    val isIdle: Boolean,
    val activity: String,
    val rateDownBps: Long,
    val rateUpBps: Long
)

data class TempAllowInfo(
    val schedulerId: String,
    val taskName: String,
    val nextRunRaw: String,
    val remainingSeconds: Long?
)

data class KidUserState(
    val id: String,
    val name: String,
    val isDisabled: Boolean,
    val isPaused: Boolean,
    val isBlocked: Boolean,
    val weeklySchedules: Map<String, String>,
    val devices: List<KidDevice>,
    val activeTempAllow: TempAllowInfo? = null
)

object ScheduleDays {
    val ordered = listOf(
        "mon" to "周一",
        "tue" to "周二",
        "wed" to "周三",
        "thu" to "周四",
        "fri" to "周五",
        "sat" to "周六",
        "sun" to "周日"
    )
}
