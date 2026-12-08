package com.example.device_manager.feature.deviceinfo

import com.example.device_manager.feature.deviceinfo.domain.DashboardConfiguration
import com.example.device_manager.feature.deviceinfo.domain.DashboardPerformance
import com.example.device_manager.feature.deviceinfo.domain.DashboardSource
import com.example.device_manager.feature.deviceinfo.domain.DashboardUpdate
import com.example.device_manager.feature.deviceinfo.domain.DeviceDashboardGateway
import com.example.device_manager.feature.deviceinfo.domain.ObserveDeviceDashboard
import com.example.device_manager.feature.deviceinfo.presentation.model.DeviceInfoUiState
import com.example.device_manager.feature.deviceinfo.presentation.model.applyDashboardUpdate
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineDashboardStartupTest {
    @Test
    fun firstSnapshotCombinesFakeSourcesWithoutLookingUpSerial() = runBlocking {
        val initial = DeviceInfoUiState()
        val updates = withTimeout(5_000) { ObserveDeviceDashboard(offlineGateway())().toList() }
        val state = updates.fold(initial) { current, update -> current.applyDashboardUpdate(update) }

        assertEquals(
            initial.copy(
                version = "offline-version",
                cpuUsage = 14f,
                ramUsage = 25f,
                temperatureCelsius = 38f,
                romUsage = "1/4",
                volumePercent = 20,
                brightnessPercent = 60,
            ),
            state,
        )
    }

    @Test
    fun leavingBeforeSlowSourcesRespondCancelsTheirCollectors() = runBlocking {
        val configurationEntered = CompletableDeferred<Unit>()
        var cancelled = false
        val observe = ObserveDeviceDashboard(object : DeviceDashboardGateway {
            override fun configuration() = flow<DashboardConfiguration> {
                try {
                    configurationEntered.complete(Unit)
                    awaitCancellation()
                } finally {
                    cancelled = true
                }
            }

            override fun performance() = flow<DashboardPerformance> { awaitCancellation() }
            override fun version() = flow {
                configurationEntered.await()
                emit("offline-version")
            }
            override suspend fun serial(): String = error("Passive collection must not read serial")
        })

        val first = withTimeout(5_000) { observe().first() }
        assertEquals(DashboardUpdate.Version("offline-version"), first)
        assertTrue("The first() consumer must not leave a collector running", cancelled)
    }

    @Test
    fun offlineVersionReadSurfacesOnlyTheAffectedSource() = runBlocking {
        val gateway = object : DeviceDashboardGateway by offlineGateway() {
            override fun version() = flow<String> { error("synthetic version unavailable") }
        }

        val updates = withTimeout(5_000) { ObserveDeviceDashboard(gateway)().toList() }
        val state = updates.fold(DeviceInfoUiState()) { current, update -> current.applyDashboardUpdate(update) }

        assertEquals(setOf(DashboardSource.Version), state.unavailableSources)
        assertEquals(DeviceInfoUiState().version, state.version)
        assertEquals(60, state.brightnessPercent)
        assertEquals(14f, state.cpuUsage, 0f)
    }

    private fun offlineGateway() = object : DeviceDashboardGateway {
        override fun configuration() = flowOf(DashboardConfiguration(brightnessPercent = 60, volumePercent = 20))
        override fun performance() = flowOf(DashboardPerformance(14f, 25f, 38f, "1/4"))
        override fun version() = flowOf("offline-version")
        override suspend fun serial(): String = error("Passive collection must not read serial")
    }
}
