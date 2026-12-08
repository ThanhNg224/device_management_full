package com.example.device_manager.feature.deviceinfo.presentation.model

import com.example.device_manager.feature.deviceinfo.domain.DashboardSource
import com.example.device_manager.feature.deviceinfo.domain.DashboardUpdate

data class DeviceInfoUiState(
    val serial: String = "Đang kiểm tra...",
    val version: String = "unknown",
    val cpuUsage: Float = 0f,
    val ramUsage: Float = 0f,
    val temperatureCelsius: Float = 0f,
    val romUsage: String = "0/0",
    val volumePercent: Int = 0,
    val brightnessPercent: Int = 0,
    val unavailableSources: Set<DashboardSource> = emptySet(),
)


internal fun DeviceInfoUiState.applyDashboardUpdate(update: DashboardUpdate): DeviceInfoUiState =
    when (update) {
        is DashboardUpdate.Configuration -> copy(
            brightnessPercent = update.value.brightnessPercent,
            volumePercent = update.value.volumePercent,
            unavailableSources = unavailableSources - DashboardSource.Configuration,
        )
        is DashboardUpdate.Performance -> copy(
            cpuUsage = update.value.cpuUsage,
            ramUsage = update.value.ramUsage,
            temperatureCelsius = update.value.temperatureCelsius,
            romUsage = update.value.romUsage,
            unavailableSources = unavailableSources - DashboardSource.Performance,
        )
        is DashboardUpdate.Version -> copy(
            version = update.value,
            unavailableSources = unavailableSources - DashboardSource.Version,
        )
        is DashboardUpdate.Unavailable -> copy(unavailableSources = unavailableSources + update.source)
    }
