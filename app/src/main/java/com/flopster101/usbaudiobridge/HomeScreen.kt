package com.flopster101.usbaudiobridge

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    state: MainUiState,
    onToggleGadget: (Boolean) -> Unit,
    onToggleCapture: () -> Unit,
    onToggleSpeakerMute: () -> Unit,
    onToggleMicMute: () -> Unit,
    onToggleRecording: () -> Unit,
    onShareRecording: () -> Unit,
    onToggleLogs: () -> Unit
) {
    val isStreaming = state.isGadgetEnabled && state.isServiceRunning &&
        (state.serviceState.equals("Active", ignoreCase = true) ||
            state.serviceState.equals("Streaming", ignoreCase = true))

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 6.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Card: Signal-Chain Rail + Morphing Primary Buttons + Connected Quick Controls
        item {
            val heroBg by animateColorAsState(
                targetValue = if (isStreaming) {
                    MaterialTheme.colorScheme.surfaceContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLow
                },
                label = "heroBg"
            )

            Surface(
                shape = RoundedCornerShape(28.dp),
                color = heroBg,
                tonalElevation = 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Compact Signal-Chain Strip: USB Host -> Playback Device
                    SignalChainRail(state = state, isStreaming = isStreaming)

                    // Morphing M3 Expressive Primary Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val gadgetCorner by animateDpAsState(
                            targetValue = if (state.isGadgetEnabled) 16.dp else 32.dp,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "gadgetCorner"
                        )
                        val gadgetBg by animateColorAsState(
                            targetValue = if (state.isGadgetEnabled) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                            label = "gadgetBg"
                        )
                        val gadgetFg by animateColorAsState(
                            targetValue = if (state.isGadgetEnabled) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onPrimary
                            },
                            label = "gadgetFg"
                        )

                        Surface(
                            onClick = { onToggleGadget(!state.isGadgetEnabled) },
                            enabled = !state.isGadgetPending,
                            shape = RoundedCornerShape(gadgetCorner),
                            color = gadgetBg,
                            contentColor = gadgetFg,
                            modifier = Modifier
                                .weight(1f)
                                .height(64.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                if (state.isGadgetPending) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = gadgetFg
                                    )
                                } else {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_usb),
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(Modifier.width(9.dp))
                                Column {
                                    Text(
                                        text = "USB gadget",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val sub = when {
                                        state.isGadgetPending && state.lastGadgetActionWasEnable -> "Enabling..."
                                        state.isGadgetPending -> "Disabling..."
                                        state.isGadgetEnabled -> "${state.getGadgetStatusLabel()} active"
                                        else -> "Tap to enable"
                                    }
                                    Text(
                                        text = sub,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = gadgetFg.copy(alpha = 0.82f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        val captureEnabled = state.isGadgetEnabled && !state.isCapturePending
                        val captureCorner by animateDpAsState(
                            targetValue = if (state.isServiceRunning) 16.dp else 32.dp,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "captureCorner"
                        )
                        val captureBg by animateColorAsState(
                            targetValue = if (state.isServiceRunning) {
                                MaterialTheme.colorScheme.tertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHighest
                            },
                            label = "captureBg"
                        )
                        val captureFg by animateColorAsState(
                            targetValue = if (state.isServiceRunning) {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            label = "captureFg"
                        )

                        Surface(
                            onClick = onToggleCapture,
                            enabled = captureEnabled,
                            shape = RoundedCornerShape(captureCorner),
                            color = captureBg.copy(alpha = if (captureEnabled) 1f else 0.45f),
                            contentColor = captureFg.copy(alpha = if (captureEnabled) 1f else 0.45f),
                            modifier = Modifier
                                .weight(1f)
                                .height(64.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                if (state.isCapturePending) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = captureFg
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (state.isServiceRunning) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = if (state.isServiceRunning) "Stop bridge" else "Start bridge",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val sub = when {
                                        state.isCapturePending && state.isServiceRunning -> "Stopping..."
                                        state.isCapturePending -> "Starting..."
                                        state.isServiceRunning -> state.serviceState
                                        else -> "Standby"
                                    }
                                    Text(
                                        text = sub,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = captureFg.copy(alpha = if (captureEnabled) 0.82f else 0.45f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // Gadget error banner
                    AnimatedVisibility(
                        visible = state.gadgetStatusError != null,
                        enter = expandVertically(),
                        exit = shrinkVertically()
                    ) {
                        Text(
                            text = state.gadgetStatusError ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Connected Quick Controls: Speaker Mute, Mic Mute, Record (48dp touch targets)
                    QuickControlsBar(
                        state = state,
                        onToggleSpeakerMute = onToggleSpeakerMute,
                        onToggleMicMute = onToggleMicMute,
                        onToggleRecording = onToggleRecording
                    )

                    // Recording error or saved file chip
                    if (state.recordingError != null) {
                        Text(
                            text = state.recordingError,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    } else if (state.recordingFileName != null && !state.isRecordingActive && !state.isRecordingPending) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Saved ${state.recordingFileName}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = onShareRecording,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Share,
                                        contentDescription = "Share last recording",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Telemetry Section
        item {
            val backendLabel = if (state.useOboeOption) {
                "Oboe · Auto"
            } else {
                when (state.engineTypeOption) {
                    0 -> "AAudio"
                    1 -> "OpenSL ES"
                    else -> "AudioTrack"
                }
            }
            SectionTitle(
                text = "Stream & USB telemetry",
                trailing = {
                    Text(
                        text = backendLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            )
            Spacer(Modifier.height(6.dp))

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                // Segment 1: Audio Stream Metrics
                GroupedSurfaceCard(position = SettingsGroupPosition.Top) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            StatusCell("Sample rate", state.sampleRate)
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            StatusCell("Buffer", state.currentBuffer.replace(" frames", " fr"))
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            StatusCell("Period", state.periodSize.replace(" frames", " fr"))
                        }
                    }
                }

                // Segment 2: USB Kernel Details
                GroupedSurfaceCard(position = SettingsGroupPosition.Bottom) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                StatusCell(
                                    label = "Gadget",
                                    value = state.getGadgetStatusLabel(),
                                    valueColor = if (state.isGadgetEnabled) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                            Box(modifier = Modifier.weight(1.3f)) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "Controller",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = state.udcController,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Active functions",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            val functions = state.activeFunctions
                                .split(",")
                                .map { it.trim() }
                                .filter { it.isNotEmpty() && it != "--" }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (functions.isEmpty()) {
                                    FunctionChip(label = "none", highlighted = false)
                                } else {
                                    functions.forEach { fn ->
                                        val isUac = fn.startsWith("uac", ignoreCase = true)
                                        FunctionChip(label = fn, highlighted = isUac)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Collapsible Debug Logs Card
        item {
            val context = LocalContext.current
            val lineCount = remember(state.logText) {
                state.logText.lines().count { it.isNotBlank() }
            }

            GroupedSurfaceCard(position = SettingsGroupPosition.Standalone) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleLogs() }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Terminal,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Debug logs",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Text(
                                text = "$lineCount lines",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    val rotation by animateFloatAsState(
                        targetValue = if (state.isLogsExpanded) 180f else 0f,
                        label = "arrowRotation"
                    )
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        modifier = Modifier.rotate(rotation),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                AnimatedVisibility(
                    visible = state.isLogsExpanded,
                    enter = expandVertically(),
                    exit = shrinkVertically()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilledTonalButton(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    val clip = ClipData.newPlainText("UsbAudioLogs", state.logText)
                                    clipboard.setPrimaryClip(clip)
                                    Toast.makeText(context, "Logs copied to clipboard", Toast.LENGTH_SHORT).show()
                                },
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_copy),
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Copy", style = MaterialTheme.typography.labelMedium)
                            }

                            FilledTonalButton(
                                onClick = {
                                    try {
                                        val timestamp = SimpleDateFormat("yyyy-MM-dd_HHmmss", Locale.getDefault()).format(Date())
                                        val fileName = "UsbAudioBridge_$timestamp.log"
                                        val logFile = File(context.cacheDir, fileName)
                                        logFile.writeText(state.logText)

                                        val uri = FileProvider.getUriForFile(
                                            context,
                                            "${context.packageName}.fileprovider",
                                            logFile
                                        )

                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_STREAM, uri)
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        context.startActivity(Intent.createChooser(shareIntent, "Share log"))
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Failed to share log", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Share,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Share log", style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        val logScroll = rememberScrollState()
                        var previousMaxValue by remember { mutableIntStateOf(0) }

                        LaunchedEffect(state.logText) {
                            if (previousMaxValue == 0 || logScroll.value >= previousMaxValue - 50) {
                                logScroll.animateScrollTo(logScroll.maxValue)
                            }
                            previousMaxValue = logScroll.maxValue
                        }

                        val nestedScrollInterop = remember {
                            object : NestedScrollConnection {
                                override fun onPostScroll(
                                    consumed: Offset,
                                    available: Offset,
                                    source: NestedScrollSource
                                ): Offset = available

                                override suspend fun onPostFling(
                                    consumed: Velocity,
                                    available: Velocity
                                ): Velocity = available
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 80.dp, max = 260.dp)
                        ) {
                            Box(modifier = Modifier.padding(12.dp)) {
                                SelectionContainer {
                                    Text(
                                        text = state.logText.ifBlank { "No logs yet." },
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.5.sp,
                                        lineHeight = 16.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier
                                            .nestedScroll(nestedScrollInterop)
                                            .verticalScroll(logScroll)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SignalChainRail(
    state: MainUiState,
    isStreaming: Boolean
) {
    val playbackIconRes = when (state.playbackDeviceType) {
        PlaybackDeviceType.BLUETOOTH -> R.drawable.ic_playback_bluetooth
        PlaybackDeviceType.HEADPHONES -> R.drawable.ic_playback_headphones
        PlaybackDeviceType.SPEAKER -> R.drawable.ic_playback_speaker
        else -> R.drawable.ic_volume_up
    }
    val playbackLabel = when (state.playbackDeviceType) {
        PlaybackDeviceType.UNKNOWN -> "Output"
        else -> state.playbackDeviceType.name.lowercase().replaceFirstChar { it.uppercase() }
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Left node: USB Host
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (state.isGadgetEnabled) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHighest
                    },
                    contentColor = if (state.isGadgetEnabled) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(R.drawable.ic_usb),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = "USB Host",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (state.isGadgetEnabled) "${state.getGadgetStatusLabel()} ready" else "Disabled",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Center animated rail
            val primaryColor = MaterialTheme.colorScheme.primary
            val trackColor = MaterialTheme.colorScheme.outlineVariant
            val pulsePos = if (isStreaming) {
                val transition = rememberInfiniteTransition(label = "signalFlow")
                transition.animateFloat(
                    initialValue = -0.35f,
                    targetValue = 1.0f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1200, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "flowOffset"
                ).value
            } else {
                0f
            }

            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
            ) {
                drawRoundRect(
                    color = if (isStreaming) primaryColor.copy(alpha = 0.28f) else trackColor,
                    cornerRadius = CornerRadius(size.height / 2, size.height / 2)
                )
                if (isStreaming) {
                    val segWidth = size.width * 0.42f
                    val startX = pulsePos * size.width
                    drawRoundRect(
                        color = primaryColor,
                        topLeft = Offset(startX, 0f),
                        size = Size(segWidth, size.height),
                        cornerRadius = CornerRadius(size.height / 2, size.height / 2)
                    )
                }
            }

            // Right node: Playback Device
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = playbackLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    val routeSub = if (state.isServiceRunning && state.sampleRate != "--") {
                        state.sampleRate
                    } else {
                        "Standby"
                    }
                    Text(
                        text = routeSub,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                val outputLit = state.isServiceRunning && !state.speakerMuted
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (outputLit) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHighest
                    },
                    contentColor = if (outputLit) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(playbackIconRes),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickControlsBar(
    state: MainUiState,
    onToggleSpeakerMute: () -> Unit,
    onToggleMicMute: () -> Unit,
    onToggleRecording: () -> Unit
) {
    val speakerEnabled = state.isServiceRunning && (state.runningDirections and 1) != 0
    val micEnabled = state.isServiceRunning && (state.runningDirections and 2) != 0
    val recordEnabled = speakerEnabled && !state.isRecordingPending

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        // Speaker Mute
        val spkMuted = speakerEnabled && state.speakerMuted
        val spkInner by animateDpAsState(if (spkMuted) 20.dp else 6.dp, label = "spkCorner")
        Surface(
            onClick = onToggleSpeakerMute,
            enabled = speakerEnabled,
            shape = RoundedCornerShape(
                topStart = 20.dp,
                bottomStart = 20.dp,
                topEnd = spkInner,
                bottomEnd = spkInner
            ),
            color = if (spkMuted) {
                MaterialTheme.colorScheme.errorContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainer
            }.copy(alpha = if (speakerEnabled) 1f else 0.42f),
            contentColor = if (spkMuted) {
                MaterialTheme.colorScheme.onErrorContainer
            } else {
                MaterialTheme.colorScheme.onSurface
            }.copy(alpha = if (speakerEnabled) 1f else 0.42f),
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    painter = painterResource(if (spkMuted) R.drawable.ic_volume_off else R.drawable.ic_volume_up),
                    contentDescription = if (spkMuted) "Unmute speaker" else "Mute speaker",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (spkMuted) "Muted" else "Out",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }

        // Mic Mute
        val micMuted = micEnabled && state.micMuted
        val micInner by animateDpAsState(if (micMuted) 20.dp else 6.dp, label = "micCorner")
        Surface(
            onClick = onToggleMicMute,
            enabled = micEnabled,
            shape = RoundedCornerShape(micInner),
            color = if (micMuted) {
                MaterialTheme.colorScheme.errorContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainer
            }.copy(alpha = if (micEnabled) 1f else 0.42f),
            contentColor = if (micMuted) {
                MaterialTheme.colorScheme.onErrorContainer
            } else {
                MaterialTheme.colorScheme.onSurface
            }.copy(alpha = if (micEnabled) 1f else 0.42f),
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    painter = painterResource(if (micMuted) R.drawable.ic_mic_off else R.drawable.ic_mic),
                    contentDescription = if (micMuted) "Unmute microphone" else "Mute microphone",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (micMuted) "Muted" else "Mic",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }

        // Record WAV / FLAC
        val recInner by animateDpAsState(if (state.isRecordingActive) 20.dp else 6.dp, label = "recCorner")
        val recPulse = if (state.isRecordingActive) {
            val transition = rememberInfiniteTransition(label = "recPulse")
            transition.animateFloat(
                initialValue = 1f,
                targetValue = 0.3f,
                animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse),
                label = "recDotAlpha"
            ).value
        } else {
            1f
        }

        Surface(
            onClick = onToggleRecording,
            enabled = recordEnabled,
            shape = RoundedCornerShape(
                topStart = recInner,
                bottomStart = recInner,
                topEnd = 20.dp,
                bottomEnd = 20.dp
            ),
            color = if (state.isRecordingActive) {
                MaterialTheme.colorScheme.errorContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainer
            }.copy(alpha = if (recordEnabled) 1f else 0.42f),
            contentColor = if (state.isRecordingActive) {
                MaterialTheme.colorScheme.onErrorContainer
            } else {
                MaterialTheme.colorScheme.onSurface
            }.copy(alpha = if (recordEnabled) 1f else 0.42f),
            modifier = Modifier
                .weight(1.35f)
                .height(48.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .alpha(recPulse)
                        .background(
                            color = if (state.isRecordingActive) {
                                MaterialTheme.colorScheme.error
                            } else {
                                LocalContentColor.current
                            },
                            shape = CircleShape
                        )
                )
                Spacer(Modifier.width(7.dp))
                val fmt = if (state.recordingFormat == SettingsRepository.RECORDING_FORMAT_FLAC) "FLAC" else "WAV"
                val label = when {
                    state.isRecordingPending && state.isRecordingActive -> "Stopping"
                    state.isRecordingPending -> "Starting"
                    state.isRecordingActive -> state.recordingDuration
                    else -> "Rec $fmt"
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun FunctionChip(label: String, highlighted: Boolean) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (highlighted) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        contentColor = if (highlighted) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        }
    ) {
        Text(
            text = label,
            fontFamily = FontFamily.Monospace,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}
