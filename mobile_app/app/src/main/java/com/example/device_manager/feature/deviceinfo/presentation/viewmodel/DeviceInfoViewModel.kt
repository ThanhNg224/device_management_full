package com.example.device_manager.feature.deviceinfo.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.device_manager.feature.deviceinfo.domain.DeviceDashboardGateway
import com.example.device_manager.feature.deviceinfo.domain.ObserveDeviceDashboard
import com.example.device_manager.feature.deviceinfo.presentation.model.DeviceInfoUiState
import com.example.device_manager.feature.deviceinfo.presentation.model.applyDashboardUpdate
import com.example.device_manager.feature.heartbeat.domain.entities.RemoteCommand
import com.example.device_manager.feature.heartbeat.domain.usecases.HandleRemoteCommandUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DeviceInfoViewModel @Inject constructor(
    observeDashboard: ObserveDeviceDashboard,
    private val dashboard: DeviceDashboardGateway,
    private val handleRemoteCommandUseCase: HandleRemoteCommandUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(DeviceInfoUiState())
    val uiState: StateFlow<DeviceInfoUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<DeviceInfoUiEvent>()
    val events: SharedFlow<DeviceInfoUiEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            observeDashboard().collect { update ->
                _uiState.update { it.applyDashboardUpdate(update) }
            }
        }
    }

    fun onPhoneStatePermissionGranted() {
        viewModelScope.launch {
            val serial = dashboard.serial()
            _uiState.update { it.copy(serial = serial) }
        }
    }

    fun onPhoneStatePermissionDenied() {
        _uiState.update { it.copy(serial = "Không có quyền truy cập") }
    }

    fun onChangeIpClicked() {
        viewModelScope.launch {
            _events.emit(DeviceInfoUiEvent.NavigateToIpInput)
        }
    }

    fun onRebootClicked() {
        viewModelScope.launch {
            val success = handleRemoteCommandUseCase(RemoteCommand.Reboot, deviceCode = uiState.value.serial)
            if (!success) {
                _events.emit(DeviceInfoUiEvent.ShowToast("Thiết bị chưa root hoặc từ chối quyền root"))
            }
        }
    }
}

sealed interface DeviceInfoUiEvent {
    data object NavigateToIpInput : DeviceInfoUiEvent
    data class ShowToast(val message: String) : DeviceInfoUiEvent
}
