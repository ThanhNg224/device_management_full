package com.example.device_manager.feature.deviceinfo.data

import com.example.device_manager.feature.deviceinfo.domain.DashboardConfiguration
import com.example.device_manager.feature.deviceinfo.domain.DashboardPerformance
import com.example.device_manager.feature.deviceinfo.domain.DeviceDashboardGateway
import com.example.device_manager.feature.heartbeat.domain.usecases.GetDeviceSerialNumberUseCase
import com.example.device_manager.feature.heartbeat.domain.usecases.ObserveDeviceConfigUseCase
import com.example.device_manager.feature.heartbeat.domain.usecases.ObserveDevicePerformanceUseCase
import com.example.device_manager.feature.heartbeat.domain.usecases.ObserveTargetAppVersionUseCase
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/** Maps existing passive telemetry; this adapter cannot send terminal commands. */
class TelemetryDashboardGateway @Inject constructor(
    private val observeConfiguration: ObserveDeviceConfigUseCase,
    private val observePerformance: ObserveDevicePerformanceUseCase,
    private val observeVersion: ObserveTargetAppVersionUseCase,
    private val readSerial: GetDeviceSerialNumberUseCase,
) : DeviceDashboardGateway {
    override fun configuration() = observeConfiguration().map {
        DashboardConfiguration(it.brightnessPercent, it.volumePercent)
    }

    override fun performance() = observePerformance().map {
        DashboardPerformance(it.cpuUsage, it.ramUsage, it.temperatureCelsius, it.romUsage)
    }

    override fun version() = observeVersion()
    override suspend fun serial() = readSerial()
}
