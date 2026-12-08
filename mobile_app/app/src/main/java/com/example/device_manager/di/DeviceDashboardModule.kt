package com.example.device_manager.di

import com.example.device_manager.feature.deviceinfo.data.TelemetryDashboardGateway
import com.example.device_manager.feature.deviceinfo.domain.DeviceDashboardGateway
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class DeviceDashboardModule {
    @Binds
    abstract fun bindDeviceDashboardGateway(implementation: TelemetryDashboardGateway): DeviceDashboardGateway
}
