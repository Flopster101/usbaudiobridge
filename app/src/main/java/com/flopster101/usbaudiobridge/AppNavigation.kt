package com.flopster101.usbaudiobridge

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(
    state: MainUiState,
    onToggleGadget: (Boolean) -> Unit,
    onToggleCapture: () -> Unit,
    onToggleRecording: () -> Unit,
    onShareRecording: () -> Unit,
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
    onScreensaverActivate: () -> Unit,
    onScreensaverDeactivate: () -> Unit,
    onToggleSpeakerMute: () -> Unit,
    onToggleMicMute: () -> Unit,
    onMuteOnMediaButtonChange: (Boolean) -> Unit,
    onThemeModeChange: (Int) -> Unit,
    onDynamicColorsChange: (Boolean) -> Unit,
    onResetSettings: () -> Unit,
    onToggleLogs: () -> Unit
) {
    val screensaverFadeDurationMs = 250
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "home"

    // Screensaver timer logic
    val screensaverEnabled = state.keepScreenOnOption && state.screensaverEnabled
    val isBusy = state.isGadgetPending || state.isCapturePending
    val isBusyState = rememberUpdatedState(isBusy)
    var lastInteractionTime by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(currentRoute) {
        lastInteractionTime = System.currentTimeMillis()
    }

    LaunchedEffect(isBusy) {
        if (!isBusy) {
            lastInteractionTime = System.currentTimeMillis()
        }
    }

    val interactionScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                lastInteractionTime = System.currentTimeMillis()
                return Offset.Zero
            }

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                lastInteractionTime = System.currentTimeMillis()
                return Offset.Zero
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.nestedScroll(interactionScrollConnection),
            containerColor = MaterialTheme.colorScheme.surface,
            topBar = {
                ExpressiveTopBar(
                    currentRoute = currentRoute,
                    state = state
                )
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = "home",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding())
            ) {
                composable("home") {
                    HomeScreen(
                        state = state,
                        onToggleGadget = onToggleGadget,
                        onToggleCapture = onToggleCapture,
                        onToggleSpeakerMute = onToggleSpeakerMute,
                        onToggleMicMute = onToggleMicMute,
                        onToggleRecording = onToggleRecording,
                        onShareRecording = onShareRecording,
                        onToggleLogs = onToggleLogs
                    )
                }
                composable("settings") {
                    SettingsScreen(
                        state = state,
                        onBufferSizeChange = onBufferSizeChange,
                        onBufferModeChange = onBufferModeChange,
                        onLatencyPresetChange = onLatencyPresetChange,
                        onPeriodSizeChange = onPeriodSizeChange,
                        onEngineTypeChange = onEngineTypeChange,
                        onUseOboeChange = onUseOboeChange,
                        onSampleRateChange = onSampleRateChange,
                        onUacVersionChange = onUacVersionChange,
                        onKeepAdbChange = onKeepAdbChange,
                        onAutoRestartChange = onAutoRestartChange,
                        onActiveDirectionsChange = onActiveDirectionsChange,
                        onMicSourceChange = onMicSourceChange,
                        onRecordingFormatChange = onRecordingFormatChange,
                        onOutputGainChange = onOutputGainChange,
                        onInputGainChange = onInputGainChange,
                        onChooseRecordingDirectory = onChooseRecordingDirectory,
                        onUseDefaultRecordingDirectory = onUseDefaultRecordingDirectory,
                        onNotificationEnabledChange = onNotificationEnabledChange,
                        onKeepScreenOnChange = onKeepScreenOnChange,
                        onScreensaverEnabledChange = onScreensaverEnabledChange,
                        onScreensaverTimeoutChange = onScreensaverTimeoutChange,
                        onScreensaverRepositionIntervalChange = onScreensaverRepositionIntervalChange,
                        onScreensaverDvdModeChange = onScreensaverDvdModeChange,
                        onScreensaverDvdSpeedChange = onScreensaverDvdSpeedChange,
                        onScreensaverFpsLimitChange = onScreensaverFpsLimitChange,
                        onScreensaverFullscreenChange = onScreensaverFullscreenChange,
                        onMuteOnMediaButtonChange = onMuteOnMediaButtonChange,
                        onThemeModeChange = onThemeModeChange,
                        onDynamicColorsChange = onDynamicColorsChange,
                        onResetSettings = onResetSettings
                    )
                }
                composable("about") {
                    AboutScreen()
                }
            }
        }

        // Material 3 Expressive Floating Pill Navigation Bar
        FloatingPillNavBar(
            navController = navController,
            currentRoute = currentRoute,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 16.dp)
        )
    }

    // Screensaver timer
    LaunchedEffect(screensaverEnabled, state.screensaverTimeout) {
        if (!screensaverEnabled) return@LaunchedEffect

        lastInteractionTime = System.currentTimeMillis()

        while (true) {
            delay(1000)
            if (isBusyState.value) continue
            val timeSinceLastInteraction = System.currentTimeMillis() - lastInteractionTime
            val shouldActivate = timeSinceLastInteraction >= (state.screensaverTimeout * 1000L)

            if (shouldActivate && !state.screensaverActive) {
                onScreensaverActivate()
            }
        }
    }

    // Screensaver overlay with fade transitions
    AnimatedVisibility(
        visible = state.screensaverActive,
        enter = fadeIn(animationSpec = tween(durationMillis = screensaverFadeDurationMs)),
        exit = fadeOut(animationSpec = tween(durationMillis = screensaverFadeDurationMs))
    ) {
        ScreensaverOverlay(
            state = state,
            fadeInDurationMs = screensaverFadeDurationMs,
            onDismiss = {
                onScreensaverDeactivate()
                lastInteractionTime = System.currentTimeMillis()
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExpressiveTopBar(
    currentRoute: String,
    state: MainUiState
) {
    val title = when (currentRoute) {
        "settings" -> "Settings"
        "about" -> "About"
        else -> "USB Audio Bridge"
    }

    TopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        },
        actions = {
            if (currentRoute == "home") {
                LiveStatusPill(
                    state = state,
                    modifier = Modifier.padding(end = 16.dp)
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            scrolledContainerColor = MaterialTheme.colorScheme.surface
        )
    )
}

@Composable
private fun LiveStatusPill(
    state: MainUiState,
    modifier: Modifier = Modifier
) {
    val isActiveStream = state.isServiceRunning &&
        (state.serviceState.equals("Active", ignoreCase = true) ||
            state.serviceState.equals("Streaming", ignoreCase = true))

    val containerColor by animateColorAsState(
        targetValue = when {
            isActiveStream -> MaterialTheme.colorScheme.primaryContainer
            state.isServiceRunning -> MaterialTheme.colorScheme.tertiaryContainer
            else -> MaterialTheme.colorScheme.surfaceContainerHigh
        },
        label = "statusPillBg"
    )
    val contentColor by animateColorAsState(
        targetValue = when {
            isActiveStream -> MaterialTheme.colorScheme.onPrimaryContainer
            state.isServiceRunning -> MaterialTheme.colorScheme.onTertiaryContainer
            else -> MaterialTheme.colorScheme.onSurfaceVariant
        },
        label = "statusPillFg"
    )

    val pulseAlpha = if (isActiveStream) {
        val infiniteTransition = rememberInfiniteTransition(label = "statusPulse")
        infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 0.35f,
            animationSpec = infiniteRepeatable(
                animation = tween(800),
                repeatMode = RepeatMode.Reverse
            ),
            label = "dotAlpha"
        ).value
    } else {
        1f
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(percent = 50),
        color = containerColor,
        contentColor = contentColor,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .alpha(pulseAlpha)
                    .background(contentColor, CircleShape)
            )
            Text(
                text = state.serviceState,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private data class NavDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
private fun FloatingPillNavBar(
    navController: NavController,
    currentRoute: String,
    modifier: Modifier = Modifier
) {
    val items = remember {
        listOf(
            NavDestination("home", "Home", Icons.Filled.Home, Icons.Outlined.Home),
            NavDestination("settings", "Settings", Icons.Filled.Settings, Icons.Outlined.Settings),
            NavDestination("about", "About", Icons.Filled.Info, Icons.Outlined.Info)
        )
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(percent = 50),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 4.dp,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier.padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val selected = currentRoute == item.route
                val pillBg by animateColorAsState(
                    targetValue = if (selected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        Color.Transparent
                    },
                    label = "navBg_${item.route}"
                )
                val pillFg by animateColorAsState(
                    targetValue = if (selected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    label = "navFg_${item.route}"
                )

                Surface(
                    onClick = {
                        if (!selected) {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    shape = RoundedCornerShape(percent = 50),
                    color = pillBg,
                    contentColor = pillFg
                ) {
                    Row(
                        modifier = Modifier
                            .height(46.dp)
                            .padding(horizontal = if (selected) 20.dp else 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Icon(
                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.label,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}
