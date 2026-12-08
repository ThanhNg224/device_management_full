package com.example.device_manager.feature.deviceinfo.presentation.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.device_manager.feature.deviceinfo.presentation.viewmodel.DeviceInfoUiEvent
import com.example.device_manager.feature.deviceinfo.presentation.viewmodel.DeviceInfoViewModel

@Composable
fun DeviceInfoRoute(
    viewModel: DeviceInfoViewModel,
    onNavigateToIpInput: () -> Unit,
    onToast: (String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentNavigate by rememberUpdatedState(onNavigateToIpInput)
    val currentToast by rememberUpdatedState(onToast)

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                DeviceInfoUiEvent.NavigateToIpInput -> currentNavigate()
                is DeviceInfoUiEvent.ShowToast -> currentToast(event.message)
            }
        }
    }

    DeviceInfoScreen(
        uiState = uiState,
        onChangeIpClicked = viewModel::onChangeIpClicked,
        onReboot = viewModel::onRebootClicked,
    )
}

