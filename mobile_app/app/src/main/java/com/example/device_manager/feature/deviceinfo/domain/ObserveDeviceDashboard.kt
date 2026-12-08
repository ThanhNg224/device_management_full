package com.example.device_manager.feature.deviceinfo.domain

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.merge
import javax.inject.Inject

enum class DashboardSource { Configuration, Performance, Version }

sealed interface DashboardUpdate {
    data class Configuration(val value: DashboardConfiguration) : DashboardUpdate
    data class Performance(val value: DashboardPerformance) : DashboardUpdate
    data class Version(val value: String) : DashboardUpdate
    data class Unavailable(val source: DashboardSource) : DashboardUpdate
}

class ObserveDeviceDashboard @Inject constructor(private val gateway: DeviceDashboardGateway) {
    operator fun invoke(): Flow<DashboardUpdate> = merge(
        updates(DashboardSource.Configuration, gateway::configuration, { DashboardUpdate.Configuration(it) }),
        updates(DashboardSource.Performance, gateway::performance, { DashboardUpdate.Performance(it) }),
        updates(DashboardSource.Version, gateway::version, { DashboardUpdate.Version(it) }),
    )

    private fun <T> updates(
        source: DashboardSource,
        stream: () -> Flow<T>,
        transform: (T) -> DashboardUpdate,
    ): Flow<DashboardUpdate> = flow {
        stream().collect { emit(transform(it)) }
    }.catch { failure ->
        if (failure is CancellationException) throw failure
        if (failure !is Exception) throw failure
        emit(DashboardUpdate.Unavailable(source))
    }
}
