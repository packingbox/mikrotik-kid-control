package com.example.kidcontrol.data.repository

import com.example.kidcontrol.data.local.RouterConfigStore
import com.example.kidcontrol.data.remote.RouterClockParser
import com.example.kidcontrol.data.remote.RouterOsApi
import com.example.kidcontrol.data.remote.RouterOsClientFactory
import com.example.kidcontrol.data.remote.dto.CreateSchedulerRequest
import com.example.kidcontrol.data.remote.dto.IdCommandRequest
import com.example.kidcontrol.data.remote.dto.PatchKidUserRequest
import com.example.kidcontrol.data.remote.dto.SystemResourceDto
import com.example.kidcontrol.domain.model.KidDevice
import com.example.kidcontrol.domain.model.KidUserState
import com.example.kidcontrol.domain.model.RouterConfig
import com.example.kidcontrol.domain.model.TempAllowInfo
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

class KidControlRepository(
    private val configStore: RouterConfigStore,
    private val clientFactory: RouterOsClientFactory
) {
    private val tempPrefix = "kc_temp_"

    private fun api(): RouterOsApi = clientFactory.create(configStore.load())

    private fun tempTaskName(userName: String): String = "$tempPrefix$userName"

    suspend fun testConnection(config: RouterConfig): SystemResourceDto {
        return clientFactory.create(config).getSystemResource()
    }

    suspend fun fetchDashboard(): List<KidUserState> = coroutineScope {
        val currentApi = api()
        val usersDeferred = async { currentApi.getKidUsers() }
        val devicesDeferred = async { currentApi.getKidDevices() }
        val schedulersDeferred = async { currentApi.getSchedulers() }
        val clockDeferred = async { runCatching { currentApi.getSystemClock() }.getOrNull() }

        val users = usersDeferred.await()
        val devicesByUser = devicesDeferred.await().groupBy { it.user }
        val tempTasksByName = schedulersDeferred.await()
            .filter { it.name.startsWith(tempPrefix) }
            .associateBy { it.name }
        val clock = clockDeferred.await()

        users.map { user ->
            val task = tempTasksByName[tempTaskName(user.name)]
            KidUserState(
                id = user.id,
                name = user.name,
                isDisabled = user.disabled == "true" || user.disabled == "yes",
                isPaused = user.paused == "true" || user.paused == "yes",
                isBlocked = user.blocked == "true" || user.blocked == "yes",
                weeklySchedules = mapOf(
                    "mon" to user.mon.orEmpty(),
                    "tue" to user.tue.orEmpty(),
                    "wed" to user.wed.orEmpty(),
                    "thu" to user.thu.orEmpty(),
                    "fri" to user.fri.orEmpty(),
                    "sat" to user.sat.orEmpty(),
                    "sun" to user.sun.orEmpty()
                ),
                devices = devicesByUser[user.name].orEmpty().map { d ->
                    KidDevice(
                        id = d.id,
                        displayName = d.name.ifBlank { d.ipAddress.ifBlank { d.macAddress } },
                        macAddress = d.macAddress,
                        ipAddress = d.ipAddress,
                        isBlocked = d.blocked == "true" || d.blocked == "yes",
                        isIdle = d.idle == "true" || d.idle == "yes",
                        activity = d.activity,
                        rateDownBps = d.rateDown.toLongOrNull() ?: 0L,
                        rateUpBps = d.rateUp.toLongOrNull() ?: 0L
                    )
                },
                activeTempAllow = task?.let {
                    val remaining = if (clock != null && !it.nextRun.isNullOrBlank()) {
                        RouterClockParser.parseRemainingSeconds(clock, it.nextRun)
                    } else {
                        null
                    }
                    TempAllowInfo(
                        schedulerId = it.id,
                        taskName = it.name,
                        nextRunRaw = it.nextRun.orEmpty(),
                        remainingSeconds = remaining
                    )
                }
            )
        }
    }

    suspend fun grantTempAllow(userId: String, userName: String, minutes: Int) {
        require(minutes in 1..1440) { "放行时长需在 1 到 1440 分钟之间" }
        val currentApi = api()
        val taskName = tempTaskName(userName)

        removeExistingTempTasks(currentApi, taskName)

        // 先解除手动暂停，保证立即恢复联网
        currentApi.resumeKidUser(IdCommandRequest(id = userId))

        val safeUser = userName.replace("\"", "\\\"")
        val safeTask = taskName.replace("\"", "\\\"")
        val script = "/ip/kid-control/pause [find name=\"$safeUser\"]; " +
            "/system/scheduler/remove [find name=\"$safeTask\"];"

        currentApi.createScheduler(
            CreateSchedulerRequest(
                name = taskName,
                interval = "${minutes}m",
                onEvent = script,
                comment = "Created by KidControl Android App"
            )
        )
    }

    suspend fun blockNow(userId: String, userName: String) {
        val currentApi = api()
        removeExistingTempTasks(currentApi, tempTaskName(userName))
        currentApi.pauseKidUser(IdCommandRequest(id = userId))
    }

    suspend fun resumeNow(userId: String, userName: String) {
        val currentApi = api()
        removeExistingTempTasks(currentApi, tempTaskName(userName))
        currentApi.resumeKidUser(IdCommandRequest(id = userId))
    }

    suspend fun setScheduleDisabled(userId: String, disabled: Boolean) {
        api().patchKidUser(
            id = userId,
            body = PatchKidUserRequest(disabled = disabled.toString())
        )
    }

    suspend fun updateWeeklySchedule(userId: String, schedules: Map<String, String>) {
        api().patchKidUser(
            id = userId,
            body = PatchKidUserRequest(
                mon = schedules["mon"]?.trim(),
                tue = schedules["tue"]?.trim(),
                wed = schedules["wed"]?.trim(),
                thu = schedules["thu"]?.trim(),
                fri = schedules["fri"]?.trim(),
                sat = schedules["sat"]?.trim(),
                sun = schedules["sun"]?.trim()
            )
        )
    }

    private suspend fun removeExistingTempTasks(currentApi: RouterOsApi, taskName: String) {
        val existing = currentApi.getSchedulers().filter { it.name == taskName }
        existing.forEach { currentApi.deleteScheduler(it.id) }
    }
}
