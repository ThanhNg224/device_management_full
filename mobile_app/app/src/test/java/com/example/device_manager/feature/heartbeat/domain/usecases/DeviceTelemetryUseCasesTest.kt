package com.example.device_manager.feature.heartbeat.domain.usecases

import com.example.device_manager.feature.heartbeat.domain.entities.DeviceConfig
import com.example.device_manager.feature.heartbeat.domain.entities.DevicePerformance
import com.example.device_manager.feature.heartbeat.domain.repositories.DeviceMetricsRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DeviceTelemetryUseCasesTest {
    @Test
    fun configurationEmitsLatestPairedBrightnessAndVolume() = runBlocking {
        val repository = FakeMetrics()
        val emissions = Channel<DeviceConfig>(Channel.UNLIMITED)
        val subscription = launch {
            ObserveDeviceConfigUseCase(repository)().collect { emissions.send(it) }
        }

        try {
            withTimeout(5_000) {
                assertEquals(DeviceConfig(25, 60), emissions.receive())
                repository.brightness.value = 80
                assertEquals(DeviceConfig(80, 60), emissions.receive())
                repository.volume.value = 15
                assertEquals(DeviceConfig(80, 15), emissions.receive())
            }
        } finally {
            subscription.cancel()
            emissions.cancel()
        }
    }

    @Test
    fun performancePreservesEachSampleAndOrder() = runBlocking {
        val first = DevicePerformance(25f, 42f, 37.5f, "1/4")
        val second = DevicePerformance(50f, 54f, 39f, "2/4")
        val repository = FakeMetrics(performance = flowOf(first, second))

        assertEquals(
            listOf(first, second),
            ObserveDevicePerformanceUseCase(repository)().toList(),
        )
    }

    @Test
    fun endingPerformanceCollectionClosesUpstream() = runBlocking {
        val first = DevicePerformance(0f, 0f, 0f, "0/0")
        var released = false
        val repository = FakeMetrics(performance = flow {
            try {
                emit(first)
                error("the consumer should have stopped after the first sample")
            } finally {
                released = true
            }
        })

        assertEquals(first, ObserveDevicePerformanceUseCase(repository)().first())
        assertTrue("ending collection should release the fake metrics stream", released)
    }

    @Test
    fun versionAndSerialComeFromRepositoryWithoutDeviceAccess() = runBlocking {
        val repository = FakeMetrics()

        assertEquals("demo-terminal", GetDeviceSerialNumberUseCase(repository)())
        assertEquals("0.0-test", ObserveTargetAppVersionUseCase(repository)().first())
    }

    private class FakeMetrics(
        private val performance: Flow<DevicePerformance> = flowOf(),
    ) : DeviceMetricsRepository {
        val brightness = MutableStateFlow(25)
        val volume = MutableStateFlow(60)

        override fun observeBrightnessPercent(): Flow<Int> = brightness
        override fun observeVolumePercent(): Flow<Int> = volume
        override fun observePerformance(): Flow<DevicePerformance> = performance
        override suspend fun getSerialNumber(): String = "demo-terminal"
        override suspend fun getIpAddress(): String = error("Network is outside the test scope")
        override fun observeTargetAppVersion(): Flow<String> = flowOf("0.0-test")
        override suspend fun getTargetAppVersion(): String = "0.0-test"
    }
}
