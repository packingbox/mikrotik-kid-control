package com.example.kidcontrol.data.remote

import com.example.kidcontrol.data.remote.dto.CreateSchedulerRequest
import com.example.kidcontrol.data.remote.dto.IdCommandRequest
import com.example.kidcontrol.data.remote.dto.KidDeviceDto
import com.example.kidcontrol.data.remote.dto.KidUserDto
import com.example.kidcontrol.data.remote.dto.PatchKidUserRequest
import com.example.kidcontrol.data.remote.dto.SchedulerDto
import com.example.kidcontrol.data.remote.dto.SystemClockDto
import com.example.kidcontrol.data.remote.dto.SystemResourceDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface RouterOsApi {

    @GET("rest/system/resource")
    suspend fun getSystemResource(): SystemResourceDto

    @GET("rest/system/clock")
    suspend fun getSystemClock(): SystemClockDto

    @GET("rest/ip/kid-control")
    suspend fun getKidUsers(): List<KidUserDto>

    @GET("rest/ip/kid-control/device")
    suspend fun getKidDevices(): List<KidDeviceDto>

    @PATCH("rest/ip/kid-control/{id}")
    suspend fun patchKidUser(
        @Path(value = "id", encoded = true) id: String,
        @Body body: PatchKidUserRequest
    ): KidUserDto

    @POST("rest/ip/kid-control/pause")
    suspend fun pauseKidUser(@Body body: IdCommandRequest)

    @POST("rest/ip/kid-control/resume")
    suspend fun resumeKidUser(@Body body: IdCommandRequest)

    @GET("rest/system/scheduler")
    suspend fun getSchedulers(): List<SchedulerDto>

    @PUT("rest/system/scheduler")
    suspend fun createScheduler(@Body body: CreateSchedulerRequest): SchedulerDto

    @DELETE("rest/system/scheduler/{id}")
    suspend fun deleteScheduler(@Path(value = "id", encoded = true) id: String)
}
