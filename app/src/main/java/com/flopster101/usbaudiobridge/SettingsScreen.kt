package com.flopster101.usbaudiobridge

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: MainUiState,
    onBufferSizeChange: (Float) -> Unit,
    onBufferModeChange: (Int) -> Unit,
    onLatencyPresetChange: (Int) -> Unit,
    onPeriodSizeChange: (Int) -> Unit,
    onEngineTypeChange: (Int) -> Unit,
    onUseOboeChange: (Boolean) -> Unit,
    onSampleRateChange: (Int) -> Unit,
    onUacVersionChange: (Int) -> Unit,
    onKeepAdbChange: (Boolean) -> Unit,
    onAutoRestartChange: (Boolean) -> Unit,
    onActiveDirectionsChange: (Int) -> Unit,
    onMicSourceChange: (Int) -> Unit,
    onRecordingFormatChange: (Int) -> Unit,
    onOutputGainChange: (Float) -> Unit,
    onInputGainChange: (Float) -> Unit,
    onChooseRecordingDirectory: () -> Unit,
    onUseDefaultRecordingDirectory: () -> Unit,
    onNotificationEnabledChange: (Boolean) -> Unit,
    onKeepScreenOnChange: (Boolean) -> Unit,
    onScreensaverEnabledChange: (Boolean) -> Unit,
    onScreensaverTimeoutChange: (Int) -> Unit,
    onScreensaverRepositionIntervalChange: (Int) -> Unit,
    onScreensaverDvdModeChange: (Boolean) -> Unit,
    onScreensaverDvdSpeedChange: (Int) -> Unit,
    onScreensaverFpsLimitChange: (Int) -> Unit,
    onScreensaverFullscreenChange: (Boolean) -> Unit,
    onMuteOnMediaButtonChange: (Boolean) -> Unit,
    onThemeModeChange: (Int) -> Unit,
    onDynamicColorsChange: (Boolean) -> Unit,
    onResetSettings: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 6.dp, end = 16.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        // ==================== AUDIO ====================
        item {
            SectionTitle("Audio")
            Spacer(Modifier.height(8.dp))
        }

        // Target Latency / Manual Buffer Size
        item {
            var showLatencySheet by remember { mutableStateOf(false) }
            val presets = (0..8).toList()
            val labels = listOf(
                "Minimum (10 ms)",
                "Very low (20 ms)",
                "Low (30 ms)",
                "Normal (40 ms)",
                "Balanced (50 ms)",
                "High (60 ms)",
                "Very high (80 ms)",
                "Stable (100 ms)",
                "Maximum (200 ms)"
            )

            GroupedSurfaceCard(
                position = SettingsGroupPosition.Top,
                onClick = if (state.bufferMode == 0) { { showLatencySheet = true } } else null
            ) {
                if (state.bufferMode == 0) {
                    SettingValueRow(
                        title = "Target latency",
                        subtitle = "Increase if audio crackles over USB",
                        value = labels.getOrElse(state.latencyPreset) { "Unknown" }
                    )
                } else {
                    val rate = state.sampleRateOption.toFloat().coerceAtLeast(8000f)
                    val minBuffer = rate * 0.01f
                    val maxBuffer = rate * 0.5f
                    val clamped = state.bufferSize.coerceIn(minBuffer, maxBuffer)
                    val ms = (clamped / (rate / 1000f)).toInt()

                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Buffer size",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            ValuePill("${clamped.toInt()} fr (~${ms} ms)")
                        }
                        Spacer(Modifier.height(8.dp))
                        Slider(
                            value = clamped,
                            onValueChange = onBufferSizeChange,
                            valueRange = minBuffer..maxBuffer,
                            steps = 48
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "10 ms",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "500 ms",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (showLatencySheet) {
                SelectionDialog(
                    title = "Target latency",
                    options = presets,
                    labels = labels,
                    selectedOption = state.latencyPreset,
                    onDismiss = { showLatencySheet = false },
                    onOptionSelected = {
                        onLatencyPresetChange(it)
                        showLatencySheet = false
                    }
                )
            }
        }
        item { Spacer(Modifier.height(2.dp)) }

        // Manual Buffer Toggle
        item {
            GroupedSurfaceCard(
                position = SettingsGroupPosition.Middle,
                onClick = { onBufferModeChange(if (state.bufferMode == 0) 1 else 0) }
            ) {
                SettingSwitchRow(
                    title = "Manual buffer size",
                    subtitle = "Set frame count directly instead of presets",
                    checked = state.bufferMode == 1,
                    onCheckedChange = { onBufferModeChange(if (it) 1 else 0) }
                )
            }
        }
        item { Spacer(Modifier.height(2.dp)) }

        // Bridge Directions
        item {
            GroupedSurfaceCard(position = SettingsGroupPosition.Middle) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Bridge directions",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Choose which USB audio endpoints to expose",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))

                    val isSpeaker = (state.activeDirectionsOption and 1) != 0
                    val isMic = (state.activeDirectionsOption and 2) != 0
                    ExpressiveConnectedButtonGroup(
                        labels = listOf("Speaker (Out)", "Mic (In)"),
                        selectedStates = listOf(isSpeaker, isMic),
                        onToggle = { idx ->
                            val newMask = if (idx == 0) {
                                if (isSpeaker) state.activeDirectionsOption and 1.inv() else state.activeDirectionsOption or 1
                            } else {
                                if (isMic) state.activeDirectionsOption and 2.inv() else state.activeDirectionsOption or 2
                            }
                            onActiveDirectionsChange(newMask)
                        }
                    )
                }
            }
        }
        item { Spacer(Modifier.height(2.dp)) }

        // Microphone Source
        item {
            var showMicSheet by remember { mutableStateOf(false) }
            val options = listOf(6, 1, 5, 7, 9, 10)
            val labels = listOf("Auto (voice rec)", "Mic", "Camcorder", "Voice comm", "Unprocessed", "Performance")
            val index = options.indexOf(state.micSourceOption)
            val label = if (index >= 0) labels[index] else "Unknown"

            GroupedSurfaceCard(
                position = SettingsGroupPosition.Middle,
                onClick = { showMicSheet = true }
            ) {
                SettingValueRow(
                    title = "Microphone source",
                    subtitle = "Input preset for echo & noise processing",
                    value = label
                )
            }

            if (showMicSheet) {
                SelectionDialog(
                    title = "Microphone source",
                    options = options,
                    labels = labels,
                    selectedOption = state.micSourceOption,
                    onDismiss = { showMicSheet = false },
                    onOptionSelected = {
                        onMicSourceChange(it)
                        showMicSheet = false
                    }
                )
            }
        }
        item { Spacer(Modifier.height(2.dp)) }

        // Sample Rate
        item {
            var showRateSheet by remember { mutableStateOf(false) }
            val rates = listOf(22050, 32000, 44100, 48000, 88200, 96000, 192000)
            val labels = rates.map { "$it Hz" }

            GroupedSurfaceCard(
                position = SettingsGroupPosition.Middle,
                onClick = { showRateSheet = true }
            ) {
                SettingValueRow(
                    title = "Sample rate",
                    subtitle = "48 kHz is native on Android; restarts gadget",
                    value = "${state.sampleRateOption} Hz"
                )
            }

            if (showRateSheet) {
                SelectionDialog(
                    title = "Sample rate",
                    options = rates,
                    labels = labels,
                    selectedOption = state.sampleRateOption,
                    onDismiss = { showRateSheet = false },
                    onOptionSelected = {
                        onSampleRateChange(it)
                        showRateSheet = false
                    },
                    headerContent = {
                        Text(
                            text = "Changing sample rate restarts the USB gadget. Higher rates increase CPU load.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                )
            }
        }
        item { Spacer(Modifier.height(2.dp)) }

        // Output Engine / Oboe
        item {
            GroupedSurfaceCard(position = SettingsGroupPosition.Middle) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SettingSwitchRow(
                        title = "Use Oboe backend",
                        subtitle = "Auto-selects lowest-latency API (AAudio / OpenSL)",
                        checked = state.useOboeOption,
                        onCheckedChange = onUseOboeChange,
                        modifier = Modifier.clickable { onUseOboeChange(!state.useOboeOption) }
                    )

                    if (!state.useOboeOption) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                        ) {
                            ExpressiveConnectedButtonGroup(
                                labels = listOf("AAudio", "OpenSL ES", "AudioTrack"),
                                selectedStates = listOf(
                                    state.engineTypeOption == 0,
                                    state.engineTypeOption == 1,
                                    state.engineTypeOption == 2
                                ),
                                onToggle = { onEngineTypeChange(it) }
                            )
                            Spacer(Modifier.height(8.dp))
                            val desc = when (state.engineTypeOption) {
                                0 -> "Low-latency native API for Android 8.1+."
                                1 -> "Native audio fallback if AAudio has glitches."
                                else -> "Legacy Java backend with broadest compatibility."
                            }
                            Text(
                                text = desc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(2.dp)) }

        // Period Size
        item {
            var showPeriodSheet by remember { mutableStateOf(false) }
            val options = listOf(0, 4096, 2048, 1024, 960, 512, 480, 360, 256, 240, 192, 128, 120, 96, 64)
            val labels = options.map { if (it == 0) "Auto" else "$it frames" }
            val currentLabel = if (state.periodSizeOption == 0) "Auto" else "${state.periodSizeOption} fr"

            GroupedSurfaceCard(
                position = SettingsGroupPosition.Bottom,
                onClick = { showPeriodSheet = true }
            ) {
                SettingValueRow(
                    title = "Period size",
                    subtitle = "Capture chunk size in frames",
                    value = currentLabel
                )
            }

            if (showPeriodSheet) {
                SelectionDialog(
                    title = "Period size (frames)",
                    options = options,
                    labels = labels,
                    selectedOption = state.periodSizeOption,
                    onDismiss = { showPeriodSheet = false },
                    onOptionSelected = {
                        onPeriodSizeChange(it)
                        showPeriodSheet = false
                    }
                )
            }
        }
        item { Spacer(Modifier.height(20.dp)) }

        // ==================== GAIN ====================
        item {
            SectionTitle("Gain")
            Spacer(Modifier.height(8.dp))
        }

        item {
            GroupedSurfaceCard(position = SettingsGroupPosition.Top) {
                ExpressiveGainControl(
                    iconRes = R.drawable.ic_volume_up,
                    title = "Output gain",
                    valueDb = state.outputGainDb,
                    enabled = (state.activeDirectionsOption and 1) != 0,
                    onValueChange = onOutputGainChange
                )
            }
        }
        item { Spacer(Modifier.height(2.dp)) }

        item {
            GroupedSurfaceCard(position = SettingsGroupPosition.Bottom) {
                ExpressiveGainControl(
                    iconRes = R.drawable.ic_mic,
                    title = "Input gain",
                    valueDb = state.inputGainDb,
                    enabled = (state.activeDirectionsOption and 2) != 0,
                    onValueChange = onInputGainChange
                )
            }
        }
        item { Spacer(Modifier.height(20.dp)) }

        // ==================== RECORDING ====================
        item {
            SectionTitle("Recording")
            Spacer(Modifier.height(8.dp))
        }

        item {
            val recEditable = !state.isRecordingActive && !state.isRecordingPending
            GroupedSurfaceCard(position = SettingsGroupPosition.Top) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "File format",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Captures 16-bit stereo PCM pre-mute (FLAC uses C2)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    ExpressiveConnectedButtonGroup(
                        labels = listOf("WAV", "FLAC"),
                        selectedStates = listOf(
                            state.recordingFormat == SettingsRepository.RECORDING_FORMAT_WAV,
                            state.recordingFormat == SettingsRepository.RECORDING_FORMAT_FLAC
                        ),
                        enabled = recEditable,
                        onToggle = { idx ->
                            onRecordingFormatChange(
                                if (idx == 1) SettingsRepository.RECORDING_FORMAT_FLAC
                                else SettingsRepository.RECORDING_FORMAT_WAV
                            )
                        }
                    )
                }
            }
        }
        item { Spacer(Modifier.height(2.dp)) }

        item {
            val recEditable = !state.isRecordingActive && !state.isRecordingPending
            val hasCustomDir = state.recordingDirectory != "Music/UsbAudioBridge"
            GroupedSurfaceCard(
                position = if (hasCustomDir) SettingsGroupPosition.Middle else SettingsGroupPosition.Bottom,
                onClick = { onChooseRecordingDirectory() },
                enabled = recEditable
            ) {
                SettingValueRow(
                    title = "Save folder",
                    subtitle = state.recordingDirectory,
                    value = "Change"
                )
            }
            if (hasCustomDir) {
                Spacer(Modifier.height(2.dp))
                GroupedSurfaceCard(
                    position = SettingsGroupPosition.Bottom,
                    onClick = { onUseDefaultRecordingDirectory() },
                    enabled = recEditable
                ) {
                    SettingValueRow(
                        title = "Use default folder",
                        subtitle = "Music/UsbAudioBridge",
                        value = "Reset"
                    )
                }
            }
        }
        item { Spacer(Modifier.height(20.dp)) }

        // ==================== USB GADGET ====================
        item {
            SectionTitle("USB gadget")
            Spacer(Modifier.height(8.dp))
        }

        item {
            GroupedSurfaceCard(position = SettingsGroupPosition.Top) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "USB audio class",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "UAC2 for modern hosts; UAC1 for legacy compatibility",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    ExpressiveConnectedButtonGroup(
                        labels = listOf("UAC2", "UAC1"),
                        selectedStates = listOf(state.uacVersionOption == 2, state.uacVersionOption == 1),
                        onToggle = { idx -> onUacVersionChange(if (idx == 0) 2 else 1) }
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Requires restarting the USB gadget",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
        item { Spacer(Modifier.height(2.dp)) }

        item {
            GroupedSurfaceCard(
                position = SettingsGroupPosition.Bottom,
                onClick = if (state.keepAdbSupported) { { onKeepAdbChange(!state.keepAdbOption) } } else null
            ) {
                val sub = if (state.keepAdbSupported) {
                    val env = state.usbEnvironmentLabel?.let { "$it · " } ?: ""
                    "${env}Composite gadget mode (device-dependent)"
                } else {
                    state.keepAdbReason ?: "Not supported on this device"
                }
                SettingSwitchRow(
                    title = "Keep ADB enabled",
                    subtitle = sub,
                    subtitleColor = if (state.keepAdbSupported) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.error
                    },
                    checked = state.keepAdbOption,
                    enabled = state.keepAdbSupported,
                    onCheckedChange = onKeepAdbChange
                )
            }
        }
        item { Spacer(Modifier.height(20.dp)) }

        // ==================== BEHAVIOR & DISPLAY ====================
        item {
            SectionTitle("Behavior & display")
            Spacer(Modifier.height(8.dp))
        }

        item {
            GroupedSurfaceCard(
                position = SettingsGroupPosition.Top,
                onClick = { onAutoRestartChange(!state.autoRestartOnOutputChange) }
            ) {
                SettingSwitchRow(
                    title = "Continue on output change",
                    subtitle = "Keep streaming if headphones or Bluetooth disconnect",
                    checked = state.autoRestartOnOutputChange,
                    onCheckedChange = onAutoRestartChange
                )
            }
        }
        item { Spacer(Modifier.height(2.dp)) }

        item {
            GroupedSurfaceCard(
                position = SettingsGroupPosition.Middle,
                onClick = { onMuteOnMediaButtonChange(!state.muteOnMediaButton) }
            ) {
                SettingSwitchRow(
                    title = "Headset play/pause mute",
                    subtitle = "Toggle speaker mute via media button",
                    checked = state.muteOnMediaButton,
                    onCheckedChange = onMuteOnMediaButtonChange
                )
            }
        }
        item { Spacer(Modifier.height(2.dp)) }

        item {
            GroupedSurfaceCard(
                position = SettingsGroupPosition.Middle,
                onClick = { onNotificationEnabledChange(!state.notificationEnabled) }
            ) {
                SettingSwitchRow(
                    title = "Interactive notification",
                    subtitle = "Persistent status bar controls while running",
                    checked = state.notificationEnabled,
                    onCheckedChange = onNotificationEnabledChange
                )
            }
        }
        item { Spacer(Modifier.height(2.dp)) }

        item {
            GroupedSurfaceCard(
                position = SettingsGroupPosition.Middle,
                onClick = { onKeepScreenOnChange(!state.keepScreenOnOption) }
            ) {
                SettingSwitchRow(
                    title = "Keep screen on",
                    subtitle = "Prevents sleep-induced audio dropouts",
                    checked = state.keepScreenOnOption,
                    onCheckedChange = onKeepScreenOnChange
                )
            }
        }
        item { Spacer(Modifier.height(2.dp)) }

        // OLED Screensaver + Sub-options
        item {
            var showFpsDialog by remember { mutableStateOf(false) }

            GroupedSurfaceCard(position = SettingsGroupPosition.Bottom) {
                SettingSwitchRow(
                    title = "OLED screensaver",
                    subtitle = if (state.keepScreenOnOption) {
                        "Dims to pure black after inactivity"
                    } else {
                        "Enable 'Keep screen on' to use screensaver"
                    },
                    checked = state.screensaverEnabled,
                    enabled = state.keepScreenOnOption,
                    onCheckedChange = onScreensaverEnabledChange,
                    modifier = Modifier.clickable(enabled = state.keepScreenOnOption) {
                        onScreensaverEnabledChange(!state.screensaverEnabled)
                    }
                )

                if (state.screensaverEnabled && state.keepScreenOnOption) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Timeout slider (clean stacked header + value pill, no cramped wrapping)
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Timeout",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                ValuePill("${state.screensaverTimeout} s")
                            }
                            Slider(
                                value = ((state.screensaverTimeout - 5) / 5).toFloat(),
                                onValueChange = {
                                    val snapped = it.roundToInt()
                                    onScreensaverTimeoutChange(5 + snapped * 5)
                                },
                                valueRange = 0f..11f,
                                steps = 10
                            )
                        }

                        // Motion Mode Connected Button Group
                        ExpressiveConnectedButtonGroup(
                            labels = listOf("DVD bounce", "Jump mode"),
                            selectedStates = listOf(state.screensaverDvdMode, !state.screensaverDvdMode),
                            onToggle = { idx -> onScreensaverDvdModeChange(idx == 0) }
                        )

                        if (state.screensaverDvdMode) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "DVD speed",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    ValuePill("${state.screensaverDvdSpeed} px/s")
                                }
                                Slider(
                                    value = state.screensaverDvdSpeed.toFloat(),
                                    onValueChange = {
                                        val snapped = (it.roundToInt() / 10) * 10
                                        onScreensaverDvdSpeedChange(snapped.coerceIn(40, 320))
                                    },
                                    valueRange = 40f..320f,
                                    steps = 27
                                )
                            }
                        } else {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Reposition interval",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    ValuePill("${state.screensaverRepositionInterval} s")
                                }
                                Slider(
                                    value = ((state.screensaverRepositionInterval - 5) / 5).toFloat(),
                                    onValueChange = {
                                        val snapped = it.roundToInt()
                                        onScreensaverRepositionIntervalChange(5 + snapped * 5)
                                    },
                                    valueRange = 0f..5f,
                                    steps = 4
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onScreensaverFullscreenChange(!state.screensaverFullscreen) },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Fullscreen mode",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Hide system bars while active",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = state.screensaverFullscreen,
                                onCheckedChange = onScreensaverFullscreenChange
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showFpsDialog = true }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Frame rate limit",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Caps redraw rate to save power",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            ValuePill("${state.screensaverFpsLimit} fps")
                        }
                    }
                }
            }

            if (showFpsDialog) {
                FpsLimitDialog(
                    currentValue = state.screensaverFpsLimit,
                    onDismiss = { showFpsDialog = false },
                    onSave = {
                        onScreensaverFpsLimitChange(it)
                        showFpsDialog = false
                    }
                )
            }
        }
        item { Spacer(Modifier.height(20.dp)) }

        // ==================== APPEARANCE ====================
        item {
            SectionTitle("Appearance")
            Spacer(Modifier.height(8.dp))
        }

        item {
            GroupedSurfaceCard(position = SettingsGroupPosition.Top) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Theme",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(10.dp))
                    ExpressiveConnectedButtonGroup(
                        labels = listOf("Auto", "Dark", "Light"),
                        selectedStates = listOf(
                            state.themeMode == 0,
                            state.themeMode == 1,
                            state.themeMode == 2
                        ),
                        onToggle = { onThemeModeChange(it) }
                    )
                }
            }
        }
        item { Spacer(Modifier.height(2.dp)) }

        item {
            val dynamicSupported = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S
            GroupedSurfaceCard(
                position = SettingsGroupPosition.Bottom,
                onClick = if (dynamicSupported) { { onDynamicColorsChange(!state.dynamicColorsEnabled) } } else null
            ) {
                SettingSwitchRow(
                    title = "Dynamic color",
                    subtitle = if (dynamicSupported) {
                        "Match wallpaper palette (Material You)"
                    } else {
                        "Requires Android 12 or later"
                    },
                    checked = state.dynamicColorsEnabled,
                    enabled = dynamicSupported,
                    onCheckedChange = onDynamicColorsChange
                )
            }
        }

        // Reset Button
        item {
            Spacer(Modifier.height(18.dp))
            OutlinedButton(
                onClick = onResetSettings,
                shape = RoundedCornerShape(percent = 50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Reset all settings", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun SettingValueRow(
    title: String,
    subtitle: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        ValuePill(text = value)
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    subtitleColor: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    val alpha = if (enabled) 1f else 0.42f
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = alpha)
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = subtitleColor.copy(alpha = alpha)
            )
        }
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange
        )
    }
}

/**
 * De-slopped Material 3 Expressive Gain Control:
 * - Single interactive dB pill (highlights with reset icon only when non-zero)
 * - Centered-zero track extending outward from 0 dB
 * - Compact -0.5 / +0.5 dB tonal stepper buttons
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExpressiveGainControl(
    iconRes: Int,
    title: String,
    valueDb: Float,
    enabled: Boolean,
    onValueChange: (Float) -> Unit
) {
    val minDb = SettingsRepository.GAIN_MIN_DB
    val maxDb = SettingsRepository.GAIN_MAX_DB
    val stepDb = SettingsRepository.GAIN_STEP_DB
    val clamped = valueDb.coerceIn(minDb, maxDb)
    val atUnity = abs(clamped) < 0.01f
    val contentAlpha = if (enabled) 1f else 0.38f

    fun nudge(delta: Float) {
        val next = ((clamped + delta) / stepDb).roundToInt() * stepDb
        onValueChange(next.coerceIn(minDb, maxDb))
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = contentAlpha),
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = contentAlpha)
                )
            }

            // Single interactive dB pill (tap to reset to 0.0 dB when modified)
            Surface(
                onClick = { onValueChange(0f) },
                enabled = enabled && !atUnity,
                shape = RoundedCornerShape(percent = 50),
                color = if (!atUnity && enabled) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                },
                contentColor = if (!atUnity && enabled) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = contentAlpha)
                }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = formatGainDb(clamped),
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (!atUnity && enabled) {
                        Icon(
                            imageVector = Icons.Filled.RestartAlt,
                            contentDescription = "Reset $title to 0.0 dB",
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                onClick = { nudge(-stepDb) },
                enabled = enabled && clamped > minDb,
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = contentAlpha),
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Remove,
                        contentDescription = "Decrease $title by 0.5 dB",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            val activeColor = MaterialTheme.colorScheme.primary.copy(alpha = contentAlpha)
            val inactiveColor = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = contentAlpha)
            val tickColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f * contentAlpha)

            Slider(
                value = clamped,
                onValueChange = { raw ->
                    val snapped = (raw / stepDb).roundToInt() * stepDb
                    onValueChange(snapped.coerceIn(minDb, maxDb))
                },
                enabled = enabled,
                valueRange = minDb..maxDb,
                modifier = Modifier.weight(1f),
                track = { sliderState ->
                    val fraction = ((sliderState.value - minDb) / (maxDb - minDb)).coerceIn(0f, 1f)
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                    ) {
                        val radius = CornerRadius(size.height / 2, size.height / 2)
                        drawRoundRect(
                            color = inactiveColor,
                            cornerRadius = radius
                        )
                        val centerX = size.width / 2f
                        val thumbX = size.width * fraction
                        val left = minOf(centerX, thumbX)
                        val width = abs(thumbX - centerX)
                        if (width > 1f) {
                            drawRoundRect(
                                color = activeColor,
                                topLeft = Offset(left, 0f),
                                size = Size(width, size.height),
                                cornerRadius = radius
                            )
                        }
                        // Center 0 dB tick
                        drawRoundRect(
                            color = tickColor,
                            topLeft = Offset(centerX - 1.dp.toPx(), 3.dp.toPx()),
                            size = Size(2.dp.toPx(), size.height - 6.dp.toPx()),
                            cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx())
                        )
                    }
                }
            )

            Surface(
                onClick = { nudge(stepDb) },
                enabled = enabled && clamped < maxDb,
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = contentAlpha),
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Increase $title by 0.5 dB",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 44.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "-24 dB",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = contentAlpha)
            )
            Text(
                text = "0 dB",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = contentAlpha)
            )
            Text(
                text = "+24 dB",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = contentAlpha)
            )
        }
    }
}

private fun formatGainDb(db: Float): String {
    val absVal = abs(db)
    val body = String.format(Locale.US, "%.1f", absVal)
    return when {
        db > 0f -> "+$body dB"
        db < 0f -> "-$body dB"
        else -> "0.0 dB"
    }
}
