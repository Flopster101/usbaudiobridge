package com.flopster101.usbaudiobridge

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class SettingsGroupPosition {
    Standalone,
    Top,
    Middle,
    Bottom
}

private val GroupOuterCorner = 22.dp
private val GroupInnerCorner = 4.dp

fun groupedCardShape(position: SettingsGroupPosition): RoundedCornerShape {
    return when (position) {
        SettingsGroupPosition.Standalone -> RoundedCornerShape(GroupOuterCorner)
        SettingsGroupPosition.Top -> RoundedCornerShape(
            topStart = GroupOuterCorner,
            topEnd = GroupOuterCorner,
            bottomStart = GroupInnerCorner,
            bottomEnd = GroupInnerCorner
        )
        SettingsGroupPosition.Middle -> RoundedCornerShape(GroupInnerCorner)
        SettingsGroupPosition.Bottom -> RoundedCornerShape(
            topStart = GroupInnerCorner,
            topEnd = GroupInnerCorner,
            bottomStart = GroupOuterCorner,
            bottomEnd = GroupOuterCorner
        )
    }
}

@Composable
fun GroupedSurfaceCard(
    position: SettingsGroupPosition,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = groupedCardShape(position)
    if (onClick != null) {
        Surface(
            onClick = onClick,
            enabled = enabled,
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = containerColor,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                content = content
            )
        }
    } else {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .clip(shape),
            shape = shape,
            color = containerColor,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                content = content
            )
        }
    }
}

@Composable
fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        if (trailing != null) {
            trailing()
        }
    }
}

@Composable
fun ValuePill(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        contentColor = contentColor,
        tonalElevation = 0.dp
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

/**
 * Soft 8-scallop expressive badge shape inspired by Material 3 Expressive Cookie shapes.
 */
val ExpressiveScallopShape: Shape = GenericShape { size, _ ->
    val cx = size.width / 2f
    val cy = size.height / 2f
    val baseRadius = minOf(cx, cy) * 0.90f
    val amplitude = minOf(cx, cy) * 0.085f
    val lobes = 8
    val steps = 96
    for (i in 0..steps) {
        val theta = (2.0 * PI * i) / steps
        val r = baseRadius + amplitude * cos(lobes * theta).toFloat()
        val x = cx + r * cos(theta).toFloat()
        val y = cy + r * sin(theta).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

@Composable
fun ExpressiveAppEmblem(
    size: Dp = 84.dp,
    iconSize: Dp = 36.dp,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.size(size),
        shape = ExpressiveScallopShape,
        color = containerColor,
        contentColor = contentColor
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(R.drawable.ic_usb),
                contentDescription = null,
                modifier = Modifier.size(iconSize),
                tint = contentColor
            )
        }
    }
}

/**
 * Material 3 Expressive filled-tonal connected button group with shape morphing on selection.
 */
@Composable
fun ExpressiveConnectedButtonGroup(
    labels: List<String>,
    selectedStates: List<Boolean>,
    onToggle: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        val lastIndex = labels.lastIndex
        labels.forEachIndexed { index, label ->
            val selected = selectedStates.getOrElse(index) { false }
            val innerCorner by animateDpAsState(
                targetValue = if (selected) 20.dp else 8.dp,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "cgInnerCorner$index"
            )
            val startCorner = if (index == 0) 20.dp else innerCorner
            val endCorner = if (index == lastIndex) 20.dp else innerCorner
            val shape = RoundedCornerShape(
                topStart = startCorner,
                bottomStart = startCorner,
                topEnd = endCorner,
                bottomEnd = endCorner
            )
            val containerColor by animateColorAsState(
                targetValue = if (selected) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                },
                label = "cgContainer$index"
            )
            val contentColor by animateColorAsState(
                targetValue = if (selected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                label = "cgContent$index"
            )

            Surface(
                onClick = { onToggle(index) },
                enabled = enabled,
                shape = shape,
                color = containerColor,
                contentColor = contentColor,
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun StatusCell(label: String, value: String, valueColor: Color = MaterialTheme.colorScheme.onSurface) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> SelectionDialog(
    title: String,
    options: List<T>,
    labels: List<String>,
    selectedOption: T,
    onDismiss: () -> Unit,
    onOptionSelected: (T) -> Unit,
    headerContent: @Composable (() -> Unit)? = null
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )

            if (headerContent != null) {
                Spacer(Modifier.height(6.dp))
                Box(modifier = Modifier.padding(horizontal = 8.dp)) {
                    headerContent()
                }
            }

            Spacer(Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                options.forEachIndexed { index, option ->
                    val selected = option == selectedOption
                    val position = when {
                        options.size == 1 -> SettingsGroupPosition.Standalone
                        index == 0 -> SettingsGroupPosition.Top
                        index == options.lastIndex -> SettingsGroupPosition.Bottom
                        else -> SettingsGroupPosition.Middle
                    }
                    val shape = if (selected) {
                        RoundedCornerShape(18.dp)
                    } else {
                        groupedCardShape(position)
                    }
                    Surface(
                        onClick = { onOptionSelected(option) },
                        shape = shape,
                        color = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainer
                        },
                        contentColor = if (selected) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = labels[index],
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KernelNoticeDialog(onDismiss: (Boolean) -> Unit) {
    var dontShowAgain by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { onDismiss(dontShowAgain) },
        shape = RoundedCornerShape(28.dp),
        icon = {
            Icon(
                Icons.Default.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = { Text("Kernel compatibility notice") },
        text = {
            Column {
                Text(
                    "This app requires USB Gadget audio support in your device's kernel (UAC2 recommended, UAC1 optional for compatibility).",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "CONFIG_USB_CONFIGFS_F_UAC2=y",
                    style = MaterialTheme.typography.labelLarge,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    "CONFIG_USB_CONFIGFS_F_UAC1=y",
                    style = MaterialTheme.typography.labelLarge,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "UAC2 is commonly enabled by default from GKI 2.0 (Android 12, kernel 5.10+). UAC1 exists on older kernels but is usually disabled in stock/GKI builds.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { dontShowAgain = !dontShowAgain }
                ) {
                    Checkbox(
                        checked = dontShowAgain,
                        onCheckedChange = { dontShowAgain = it },
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Don't show again", style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            FilledTonalButton(onClick = { onDismiss(dontShowAgain) }) {
                Text("Got it")
            }
        }
    )
}

@Composable
fun OldKernelNoticeDialog(onDismiss: (Boolean) -> Unit) {
    var dontShowAgain by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { onDismiss(dontShowAgain) },
        shape = RoundedCornerShape(28.dp),
        icon = {
            Icon(
                Icons.Default.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = { Text("Windows audio setup required") },
        text = {
            Column {
                Text(
                    "Your kernel is older than 5.4. Windows may detect this gadget as an 'Internal AUX port' and disable it by default.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "If audio doesn't work, open the Sound Control Panel in Windows, locate the disabled device, and enable it manually.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "Note: If you are using 'FloppyKernel', this issue is already fixed and you can ignore this.",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { dontShowAgain = !dontShowAgain }
                ) {
                    Checkbox(
                        checked = dontShowAgain,
                        onCheckedChange = { dontShowAgain = it },
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Don't show again", style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            FilledTonalButton(onClick = { onDismiss(dontShowAgain) }) {
                Text("Dismiss")
            }
        }
    )
}

@Composable
fun NoUacSupportDialog(uacVersion: Int, onDismiss: () -> Unit) {
    val uacLabel = if (uacVersion == 1) "UAC1" else "UAC2"
    val uacLongName = if (uacVersion == 1) "USB Audio Class 1.0" else "USB Audio Class 2.0"
    val configOption = if (uacVersion == 1) "CONFIG_USB_CONFIGFS_F_UAC1=y" else "CONFIG_USB_CONFIGFS_F_UAC2=y"

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        icon = {
            Icon(
                Icons.Default.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error
            )
        },
        title = { Text("Kernel support missing") },
        text = {
            Column {
                Text(
                    "Setup failed because your device's kernel does not support $uacLabel ($uacLongName).",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    if (uacVersion == 1) {
                        "UAC1 may exist on older kernels, but it is often disabled in stock/GKI builds. To enable it, rebuild the kernel with:"
                    } else {
                        "UAC2 is unavailable or disabled in this kernel. To enable it, rebuild the kernel with:"
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    configOption,
                    style = MaterialTheme.typography.labelLarge,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(vertical = 6.dp)
                )
                Text(
                    if (uacVersion == 2) {
                        "You can also try UAC1 compatibility mode first."
                    } else {
                        "Rebuild it yourself or ask your kernel/ROM maintainer to enable it."
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        },
        confirmButton = {
            FilledTonalButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun GadgetSetupFailedDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        icon = {
            Icon(
                Icons.Default.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error
            )
        },
        title = { Text("Gadget setup failed") },
        text = {
            Column {
                Text(
                    "The USB gadget could not be configured.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "This can happen if the selected sample rate is not supported by the kernel, due to a kernel bug, or because this device is not yet supported.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "Try a different sample rate. If none work, please report the issue in the repository with logs.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        },
        confirmButton = {
            FilledTonalButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun FpsLimitDialog(currentValue: Int, onDismiss: () -> Unit, onSave: (Int) -> Unit) {
    var text by remember { mutableStateOf(currentValue.toString()) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        title = { Text("Frame rate limit") },
        text = {
            Column {
                Text(
                    "Limits screensaver redraw rate to save power, especially with DVD bounce mode.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it.filter { c -> c.isDigit() }.take(3) },
                    label = { Text("Frames per second") },
                    singleLine = true,
                    isError = error != null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                if (error != null) {
                    Text(
                        text = error!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        },
        confirmButton = {
            FilledTonalButton(onClick = {
                val value = text.toIntOrNull()
                if (value != null && value in 1..120) {
                    onSave(value)
                } else {
                    error = "Enter a value between 1 and 120."
                }
            }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun KeepAdbFailedDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        icon = {
            Icon(
                Icons.Default.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error
            )
        },
        title = { Text("Keep ADB not supported") },
        text = {
            Column {
                Text(
                    "This device can't keep ADB enabled while the USB gadget is active.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "Disable the Keep ADB option and try again.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        },
        confirmButton = {
            FilledTonalButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
