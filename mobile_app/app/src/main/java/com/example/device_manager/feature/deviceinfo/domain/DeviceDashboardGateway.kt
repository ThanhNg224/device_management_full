package com.example.device_manager.feature.deviceinfo.domain

import kotlinx.coroutines.flow.Flow

interface DeviceDashboardGateway {
    fun configuration(): Flow<DashboardConfiguration>
    fun performance(): Flow<DashboardPerformance>
    fun version(): Flow<String>
    suspend fun serial(): String
}

data class DashboardConfiguration(val brightnessPercent: Int, val volumePercent: Int)

data class DashboardPerformance(
    val cpuUsage: Float,
    val ramUsage: Float,
    val temperatureCelsius: Float,
    val romUsage: String,
)
