package com.example.kidcontrol.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SystemResourceDto(
    val version: String = "",
    @SerialName("board-name") val boardName: String = "",
    val uptime: String = ""
)

@Serializable
data class SystemClockDto(
    val date: String = "",
    val time: String = ""
)

@Serializable
data class KidUserDto(
    @SerialName(".id") val id: String,
    val name: String = "",
    val sun: String? = null,
    val mon: String? = null,
    val tue: String? = null,
    val wed: String? = null,
    val thu: String? = null,
    val fri: String? = null,
    val sat: String? = null,
    @SerialName("rate-limit") val rateLimit: String? = null,
    @SerialName("tur-limit") val turLimit: String? = null,
    val disabled: String = "false",
    val paused: String = "false",
    val blocked: String = "false"
)

@Serializable
data class KidDeviceDto(
    @SerialName(".id") val id: String,
    val name: String = "",
    val user: String = "",
    @SerialName("mac-address") val macAddress: String = "",
    @SerialName("ip-address") val ipAddress: String = "",
    val activity: String = "",
    val blocked: String = "false",
    val dynamic: String = "false",
    val idle: String = "false",
    @SerialName("rate-down") val rateDown: String = "0",
    @SerialName("rate-up") val rateUp: String = "0"
)

@Serializable
data class SchedulerDto(
    @SerialName(".id") val id: String,
    val name: String = "",
    @SerialName("start-date") val startDate: String = "",
    @SerialName("start-time") val startTime: String = "",
    val interval: String = "0s",
    @SerialName("next-run") val nextRun: String? = null,
    @SerialName("on-event") val onEvent: String = "",
    val disabled: String = "false",
    val comment: String? = null
)

@Serializable
data class IdCommandRequest(
    @SerialName(".id") val id: String
)

@Serializable
data class CreateSchedulerRequest(
    val name: String,
    val interval: String,
    @SerialName("on-event") val onEvent: String,
    val comment: String? = null
)

@Serializable
data class PatchKidUserRequest(
    val sun: String? = null,
    val mon: String? = null,
    val tue: String? = null,
    val wed: String? = null,
    val thu: String? = null,
    val fri: String? = null,
    val sat: String? = null,
    val disabled: String? = null
)
