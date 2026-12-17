package com.flopster101.usbaudiobridge

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun ScreensaverOverlay(
    state: MainUiState,
    fadeInDurationMs: Int = 250,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    var contentSize by remember { mutableStateOf(IntSize.Zero) }
    val dvdModeEnabled = state.screensaverDvdMode
    val contentPadding = if (dvdModeEnabled) 0.dp else 24.dp
    val contentSpacing = if (dvdModeEnabled) 4.dp else 6.dp

    var isPositioned by remember(state.screensaverActive) { mutableStateOf(false) }

    var position by remember(state.screensaverActive) {
        val screenWidth = context.resources.displayMetrics.widthPixels.toFloat()
        val screenHeight = context.resources.displayMetrics.heightPixels.toFloat()
        val approxContentWidth = 300f
        val approxContentHeight = 200f
        val centerX = maxOf(0f, (screenWidth - approxContentWidth) / 2f)
        val centerY = maxOf(0f, (screenHeight - approxContentHeight) / 2f)
        mutableStateOf(Pair(centerX, centerY))
    }
    var velocity by remember(state.screensaverActive) { mutableStateOf(Pair(0.78f, 0.62f)) }

    LaunchedEffect(contentSize) {
        if (contentSize != IntSize.Zero) {
            val screenWidth = context.resources.displayMetrics.widthPixels.toFloat()
            val screenHeight = context.resources.displayMetrics.heightPixels.toFloat()

            val centerX = maxOf(0f, (screenWidth - contentSize.width) / 2f)
            val centerY = maxOf(0f, (screenHeight - contentSize.height) / 2f)

            position = Pair(centerX, centerY)
            isPositioned = true
        }
    }

    // Random repositioning (jump mode)
    LaunchedEffect(state.screensaverRepositionInterval, state.screensaverDvdMode, contentSize) {
        if (state.screensaverDvdMode) return@LaunchedEffect
        while (true) {
            delay(state.screensaverRepositionInterval * 1000L)
            if (contentSize != IntSize.Zero) {
                val screenWidth = context.resources.displayMetrics.widthPixels.toFloat()
                val screenHeight = context.resources.displayMetrics.heightPixels.toFloat()

                val maxX = maxOf(0f, screenWidth - contentSize.width.toFloat())
                val maxY = maxOf(0f, screenHeight - contentSize.height.toFloat())

                val randomX = kotlin.random.Random.nextFloat() * maxX
                val randomY = kotlin.random.Random.nextFloat() * maxY

                position = Pair(randomX, randomY)
            }
        }
    }

    // DVD bounce mode: glide and bounce continuously, starting after overlay fade-in
    LaunchedEffect(state.screensaverDvdMode, state.screensaverDvdSpeed, state.screensaverFpsLimit, contentSize, isPositioned, fadeInDurationMs) {
        if (!state.screensaverDvdMode) return@LaunchedEffect
        if (!isPositioned || contentSize == IntSize.Zero) return@LaunchedEffect

        delay(fadeInDurationMs.toLong())

        val screenWidth = context.resources.displayMetrics.widthPixels.toFloat()
        val screenHeight = context.resources.displayMetrics.heightPixels.toFloat()
        val fps = state.screensaverFpsLimit.coerceAtLeast(1)
        val frameIntervalMillis = (1000L / fps).coerceAtLeast(1L)
        var lastUpdateNanos = withFrameNanos { it }

        while (true) {
            if (fps >= 1) {
                delay(frameIntervalMillis)
            } else {
                withFrameNanos { }
            }
            val nowNanos = System.nanoTime()
            val dtSeconds = ((nowNanos - lastUpdateNanos).coerceAtLeast(0L) / 1_000_000_000f).coerceAtMost(0.05f)
            lastUpdateNanos = nowNanos

            val maxX = maxOf(0f, screenWidth - contentSize.width.toFloat())
            val maxY = maxOf(0f, screenHeight - contentSize.height.toFloat())

            var vx = velocity.first
            var vy = velocity.second
            var newX = position.first + vx * state.screensaverDvdSpeed * dtSeconds
            var newY = position.second + vy * state.screensaverDvdSpeed * dtSeconds

            if (newX <= 0f) {
                newX = 0f
                vx = kotlin.math.abs(vx)
            } else if (newX >= maxX) {
                newX = maxX
                vx = -kotlin.math.abs(vx)
            }

            if (newY <= 0f) {
                newY = 0f
                vy = kotlin.math.abs(vy)
            } else if (newY >= maxY) {
                newY = maxY
                vy = -kotlin.math.abs(vy)
            }

            velocity = Pair(vx, vy)
            position = Pair(newX, newY)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable { onDismiss() }
    ) {
        Column(
            modifier = Modifier
                .offset {
                    if (isPositioned) {
                        IntOffset(position.first.toInt(), position.second.toInt())
                    } else {
                        IntOffset(-9999, -9999)
                    }
                }
                .onSizeChanged { contentSize = it }
                .padding(contentPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(contentSpacing)
        ) {
            // Matching M3 Expressive scalloped emblem
            ExpressiveAppEmblem(
                size = 64.dp,
                iconSize = 28.dp
            )

            Text(
                text = "USB Audio Bridge",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            // Compact single-line telemetry
            val telemetry = buildList {
                add(state.getGadgetStatusLabel())
                add(state.serviceState)
                if (state.sampleRate != "--") add(state.sampleRate)
            }.joinToString(" · ")

            Text(
                text = telemetry,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )

            // Active bridge & playback route icons
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 2.dp)
            ) {
                val isSpeaker = (state.runningDirections and 1) != 0
                val isMic = (state.runningDirections and 2) != 0
                if (isSpeaker) {
                    Icon(
                        painter = painterResource(if (state.speakerMuted) R.drawable.ic_volume_off else R.drawable.ic_volume_up),
                        contentDescription = if (state.speakerMuted) "Speaker muted" else "Speaker active",
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(18.dp)
                    )
                }
                if (isMic) {
                    Icon(
                        painter = painterResource(if (state.micMuted) R.drawable.ic_mic_off else R.drawable.ic_mic),
                        contentDescription = if (state.micMuted) "Microphone muted" else "Microphone active",
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(18.dp)
                    )
                }
                val playbackIconRes = when (state.playbackDeviceType) {
                    PlaybackDeviceType.BLUETOOTH -> R.drawable.ic_playback_bluetooth
                    PlaybackDeviceType.HEADPHONES -> R.drawable.ic_playback_headphones
                    PlaybackDeviceType.SPEAKER -> R.drawable.ic_playback_speaker
                    else -> null
                }
                if (playbackIconRes != null) {
                    Icon(
                        painter = painterResource(playbackIconRes),
                        contentDescription = state.playbackDeviceType.name,
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
