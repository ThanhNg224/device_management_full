package com.example.device_manager.feature.deviceinfo

import com.example.device_manager.feature.deviceinfo.domain.DashboardConfiguration
import com.example.device_manager.feature.deviceinfo.domain.DashboardPerformance
import com.example.device_manager.feature.deviceinfo.domain.DashboardSource
import com.example.device_manager.feature.deviceinfo.domain.DashboardUpdate
import com.example.device_manager.feature.deviceinfo.domain.DeviceDashboardGateway
import com.example.device_manager.feature.deviceinfo.domain.ObserveDeviceDashboard
import com.example.device_manager.feature.deviceinfo.presentation.model.DeviceInfoUiState
import com.example.device_manager.feature.deviceinfo.presentation.model.applyDashboardUpdate
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DeviceDashboardTest {
    @Test
    fun reportingVersionDoesNotWaitForOtherSources() = runBlocking {
        val openStream: Flow<Nothing> = flow { awaitCancellation() }
        val gateway = FakeDashboard(configuration = openStream, performance = openStream)
        val latest = withTimeout(5_000) { ObserveDeviceDashboard(gateway)().first() }

        assertEquals(DashboardUpdate.Version("sample-version"), latest)
    }

    @Test
    fun failedPerformanceSourceDoesNotDropConfigurationOrVersion() = runBlocking {
        val configuration = DashboardConfiguration(brightnessPercent = 50, volumePercent = 15)
        val gateway = FakeDashboard(
            configuration = flowOf(configuration),
            performance = flow { error("synthetic metrics source unavailable") },
        )
        val updates = withTimeout(5_000) { ObserveDeviceDashboard(gateway)().toList() }
        val result = updates.fold(DeviceInfoUiState()) { state, update ->
            state.applyDashboardUpdate(update)
        }

        assertEquals(50, result.brightnessPercent)
        assertEquals(15, result.volumePercent)
        assertEquals("sample-version", result.version)
        assertEquals(setOf(DashboardSource.Performance), result.unavailableSources)
    }

    @Test
    fun unavailableSourceKeepsItsLastValueUntilItRecovers() {
        val first = DashboardPerformance(12f, 20f, 36f, "1/4")
        val second = DashboardPerformance(18f, 22f, 36.5f, "2/4")
        val missing = DeviceInfoUiState()
            .applyDashboardUpdate(DashboardUpdate.Performance(first))
            .applyDashboardUpdate(DashboardUpdate.Unavailable(DashboardSource.Performance))

        assertEquals(12f, missing.cpuUsage, 0.001f)
        assertEquals("1/4", missing.romUsage)
        assertTrue(DashboardSource.Performance in missing.unavailableSources)

        val recovered = missing.applyDashboardUpdate(DashboardUpdate.Performance(second))
        assertEquals(18f, recovered.cpuUsage, 0.001f)
        assertEquals("2/4", recovered.romUsage)
        assertTrue(recovered.unavailableSources.isEmpty())
    }

    private class FakeDashboard(
        private val configuration: Flow<DashboardConfiguration> = emptyFlow(),
        private val performance: Flow<DashboardPerformance> = emptyFlow(),
    ) : DeviceDashboardGateway {
        override fun configuration() = configuration
        override fun performance() = performance
        override fun version() = flowOf("sample-version")
        override suspend fun serial(): String = error("dashboard streams must not access the serial")
    }
}
