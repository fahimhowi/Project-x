package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeveloperMode
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NetworkCell
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DeveloperOptionsState
import com.example.model.EsimProfile
import com.example.model.HardwareTelemetry
import com.example.model.OsNotification
import com.example.model.RealNetworkStatus
import com.example.model.ShadeTab
import com.example.model.SystemSettings
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NovaAmber
import com.example.ui.theme.NovaEmerald
import com.example.ui.theme.NovaIndigo
import com.example.ui.theme.NovaSapphire
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NovaStatusBar(
    settings: SystemSettings,
    telemetry: HardwareTelemetry,
    devOptions: DeveloperOptionsState,
    esims: List<EsimProfile>,
    realNetwork: RealNetworkStatus,
    unreadNotifCount: Int,
    lightContent: Boolean,
    isVoiceRecording: Boolean = false,
    onOpenNotifications: () -> Unit,
    onOpenControls: () -> Unit,
    onTapDynamicIsland: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val platformLocale = LocalLocale.current.platformLocale
    var timeLabel by remember(platformLocale) { mutableStateOf(formatTimeNow(platformLocale)) }
    LaunchedEffect(platformLocale) {
        while (true) {
            timeLabel = formatTimeNow(platformLocale)
            delay(15_000L)
        }
    }

    val fg = if (lightContent) Color.White else MaterialTheme.colorScheme.onSurface
    val activeEsimCount = esims.count { it.isActive }
    val primaryCarrier = esims.firstOrNull { it.isDefaultData && it.isActive }?.carrierName
        ?.split(" ")?.firstOrNull() ?: "No SIM"

    Row(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .testTag("status_bar"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left zone: Tap opens Real-Time Notification Bar
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .clickable { onOpenNotifications() }
                .padding(horizontal = 6.dp, vertical = 4.dp)
                .testTag("status_notif_zone"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = timeLabel,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = fg,
                    fontSize = 13.sp
                )
            )
            if (unreadNotifCount > 0) {
                Spacer(Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(NovaSapphire)
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = "$unreadNotifCount",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color(0xFF04101C),
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp
                        )
                    )
                }
            }
            if (devOptions.enabled && devOptions.usbDebugging) {
                Spacer(Modifier.width(5.dp))
                Box(Modifier.size(6.dp).clip(CircleShape).background(NovaEmerald))
            }
            Spacer(Modifier.width(6.dp))
            Text(
                text = primaryCarrier,
                style = MaterialTheme.typography.labelSmall.copy(color = fg.copy(alpha = 0.78f), fontSize = 9.sp),
                maxLines = 1
            )
        }

        // Center Dynamic Island Live Capsule
        if (isVoiceRecording || settings.flashlightOn) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xEE040710))
                    .border(
                        1.dp,
                        if (isVoiceRecording) Color(0xFFF43F5E) else NovaAmber,
                        RoundedCornerShape(16.dp)
                    )
                    .clickable { onTapDynamicIsland() }
                    .padding(horizontal = 10.dp, vertical = 3.dp)
                    .testTag("dynamic_island_pill"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = if (isVoiceRecording) Icons.Rounded.GraphicEq else Icons.Rounded.FlashlightOn,
                    contentDescription = "Live Activity",
                    tint = if (isVoiceRecording) Color(0xFFF43F5E) else NovaAmber,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = if (isVoiceRecording) "REC" else "TORCH",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp
                    )
                )
            }
        }

        // Right zone: Tap opens Control Center
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .clickable { onOpenControls() }
                .padding(horizontal = 6.dp, vertical = 4.dp)
                .testTag("status_control_zone"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (settings.airplaneMode) {
                Icon(Icons.Rounded.AirplanemodeActive, contentDescription = "Airplane mode", tint = fg, modifier = Modifier.size(14.dp))
            } else {
                if (activeEsimCount > 0 && settings.mobileData5g) {
                    Text(
                        text = if (activeEsimCount >= 2) "5G×2" else "5G",
                        style = MaterialTheme.typography.labelSmall.copy(color = fg, fontWeight = FontWeight.Bold, fontSize = 9.sp)
                    )
                }
                Icon(Icons.Rounded.SignalCellularAlt, contentDescription = "eSIM Signal", tint = if (activeEsimCount > 0) fg else fg.copy(alpha = 0.4f), modifier = Modifier.size(14.dp))
                if (settings.wifiEnabled) {
                    Icon(
                        Icons.Rounded.Wifi,
                        contentDescription = "Wi-Fi",
                        tint = if (realNetwork.isOnline) NovaEmerald else fg,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Icon(
                imageVector = if (telemetry.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                contentDescription = "Battery",
                tint = if (telemetry.isCharging) NovaEmerald else fg,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = "${telemetry.batteryPct}%",
                style = MaterialTheme.typography.labelSmall.copy(color = fg, fontSize = 10.sp)
            )
        }
    }
}

@Composable
fun QuickSettingsShade(
    visible: Boolean,
    activeTab: ShadeTab,
    settings: SystemSettings,
    telemetry: HardwareTelemetry,
    esims: List<EsimProfile>,
    realNetwork: RealNetworkStatus,
    notifications: List<OsNotification>,
    onSelectTab: (ShadeTab) -> Unit,
    onDismiss: () -> Unit,
    onUpdateSettings: ((SystemSettings) -> SystemSettings) -> Unit,
    onToggleFlashlight: () -> Unit,
    onBoostRam: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenEsim: () -> Unit,
    onOpenNotificationApp: (String) -> Unit,
    onDismissNotification: (String) -> Unit,
    onClearNotifications: () -> Unit,
    onTriggerTestNotification: () -> Unit,
    onLockScreen: () -> Unit = {}
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.50f))
                .clickable { onDismiss() }
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .clickable(enabled = false) {}
                    .testTag("quick_settings_shade"),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
                tonalElevation = 8.dp,
                shadowElevation = 18.dp
            ) {
                Column(
                    modifier = Modifier
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(28.dp))
                        .padding(14.dp)
                ) {
                    // Header row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (activeTab == ShadeTab.CONTROLS) "Control Center" else "Notification Center",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = if (realNetwork.isOnline) "${realNetwork.transportLabel} • RAM %.1f/12G".format(telemetry.usedRamGb)
                                else "Offline • RAM %.1f/12G".format(telemetry.usedRamGb),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (realNetwork.isOnline) NovaEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row {
                            IconButton(
                                onClick = {
                                    onDismiss()
                                    onLockScreen()
                                },
                                modifier = Modifier.testTag("qs_lock_btn")
                            ) {
                                Icon(Icons.Rounded.Lock, contentDescription = "Lock Screen")
                            }
                            IconButton(
                                onClick = {
                                    onDismiss()
                                    onOpenSettings()
                                },
                                modifier = Modifier.testTag("qs_settings_btn")
                            ) {
                                Icon(Icons.Rounded.Settings, contentDescription = "Open Settings")
                            }
                            IconButton(onClick = onDismiss, modifier = Modifier.testTag("qs_close_btn")) {
                                Icon(Icons.Rounded.Close, contentDescription = "Close Panel")
                            }
                        }
                    }

                    // Two-tab switcher: Notifications vs Controls
                    TabRow(
                        selectedTabIndex = if (activeTab == ShadeTab.NOTIFICATIONS) 0 else 1,
                        containerColor = Color.Transparent
                    ) {
                        Tab(
                            selected = activeTab == ShadeTab.NOTIFICATIONS,
                            onClick = { onSelectTab(ShadeTab.NOTIFICATIONS) },
                            text = { Text("Notifications (${notifications.size})") },
                            icon = { Icon(Icons.Rounded.Notifications, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        )
                        Tab(
                            selected = activeTab == ShadeTab.CONTROLS,
                            onClick = { onSelectTab(ShadeTab.CONTROLS) },
                            text = { Text("Controls") },
                            icon = { Icon(Icons.Rounded.Speed, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    if (activeTab == ShadeTab.NOTIFICATIONS) {
                        if (notifications.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = NovaSapphire, modifier = Modifier.size(34.dp))
                                Spacer(Modifier.height(8.dp))
                                Text("No New Notifications", style = MaterialTheme.typography.titleMedium)
                                Text("Real-time alerts appear here automatically", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(12.dp))
                                OutlinedButton(onClick = onTriggerTestNotification) {
                                    Text("Send Test Notification")
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 310.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(notifications, key = { it.id }) { n ->
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                onDismiss()
                                                onOpenNotificationApp(n.appId)
                                            },
                                        shape = RoundedCornerShape(18.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .padding(top = 4.dp)
                                                    .size(10.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(n.accentHex))
                                            )
                                            Spacer(Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(n.appName, style = MaterialTheme.typography.labelSmall, color = Color(n.accentHex))
                                                    Text(n.timeLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                                Text(n.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text(n.body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                            }
                                            IconButton(onClick = { onDismissNotification(n.id) }) {
                                                Icon(Icons.Rounded.Close, contentDescription = "Dismiss notification", modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                TextButton(onClick = onTriggerTestNotification) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Test Alert")
                                }
                                TextButton(onClick = onClearNotifications) {
                                    Text("Clear All")
                                }
                            }
                        }
                    } else {
                        // Control Center Tiles
                        val activeEsim = esims.firstOrNull { it.isDefaultData && it.isActive }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            QuickTile(
                                title = "Wi-Fi",
                                subtitle = if (settings.wifiEnabled) (if (realNetwork.isOnline) "Connected" else "On") else "Off",
                                icon = Icons.Rounded.Wifi,
                                active = settings.wifiEnabled,
                                onClick = { onUpdateSettings { it.copy(wifiEnabled = !it.wifiEnabled) } },
                                modifier = Modifier.weight(1f)
                            )
                            QuickTile(
                                title = "5G / eSIM",
                                subtitle = activeEsim?.carrierName?.split(" ")?.firstOrNull() ?: "Manage",
                                icon = Icons.Rounded.SimCard,
                                active = settings.mobileData5g && activeEsim != null && !settings.airplaneMode,
                                onClick = {
                                    onDismiss()
                                    onOpenEsim()
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(Modifier.height(10.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            QuickTile(
                                title = "Bluetooth",
                                subtitle = if (settings.bluetoothEnabled) "On • LDAC" else "Off",
                                icon = Icons.Rounded.Bluetooth,
                                active = settings.bluetoothEnabled,
                                onClick = { onUpdateSettings { it.copy(bluetoothEnabled = !it.bluetoothEnabled) } },
                                modifier = Modifier.weight(1f)
                            )
                            QuickTile(
                                title = "Hotspot",
                                subtitle = if (settings.hotspotEnabled) "Broadcasting" else "Off",
                                icon = Icons.Rounded.WifiTethering,
                                active = settings.hotspotEnabled,
                                onClick = { onUpdateSettings { it.copy(hotspotEnabled = !it.hotspotEnabled) } },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(Modifier.height(10.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CompactQuickChip(
                                label = "Torch",
                                icon = Icons.Rounded.FlashlightOn,
                                active = settings.flashlightOn,
                                onClick = onToggleFlashlight,
                                modifier = Modifier.weight(1f)
                            )
                            CompactQuickChip(
                                label = if (settings.darkMode) "Dark" else "Light",
                                icon = if (settings.darkMode) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                                active = settings.darkMode,
                                onClick = { onUpdateSettings { it.copy(darkMode = !it.darkMode) } },
                                modifier = Modifier.weight(1f)
                            )
                            CompactQuickChip(
                                label = "DND",
                                icon = Icons.Rounded.DoNotDisturbOn,
                                active = settings.dndEnabled,
                                onClick = { onUpdateSettings { it.copy(dndEnabled = !it.dndEnabled) } },
                                modifier = Modifier.weight(1f)
                            )
                            CompactQuickChip(
                                label = "Boost",
                                icon = Icons.Rounded.CleaningServices,
                                active = false,
                                onClick = {
                                    onBoostRam()
                                    onDismiss()
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CompactQuickChip(
                                label = "${settings.refreshRateHz}Hz",
                                icon = Icons.Rounded.Speed,
                                active = settings.refreshRateHz >= 120,
                                onClick = {
                                    val nextHz = if (settings.refreshRateHz == 120) 60 else 120
                                    onUpdateSettings { it.copy(refreshRateHz = nextHz) }
                                },
                                modifier = Modifier.weight(1f)
                            )
                            CompactQuickChip(
                                label = "Rotate",
                                icon = Icons.Rounded.ScreenRotation,
                                active = settings.autoRotate,
                                onClick = { onUpdateSettings { it.copy(autoRotate = !it.autoRotate) } },
                                modifier = Modifier.weight(1f)
                            )
                            CompactQuickChip(
                                label = "Air",
                                icon = Icons.Rounded.AirplanemodeActive,
                                active = settings.airplaneMode,
                                onClick = { onUpdateSettings { it.copy(airplaneMode = !it.airplaneMode) } },
                                modifier = Modifier.weight(1f)
                            )
                            CompactQuickChip(
                                label = "Data",
                                icon = Icons.Rounded.NetworkCell,
                                active = settings.mobileData5g && !settings.airplaneMode,
                                onClick = { onUpdateSettings { it.copy(mobileData5g = !it.mobileData5g, airplaneMode = false) } },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Brightness6, contentDescription = "Brightness", modifier = Modifier.size(18.dp), tint = NovaAmber)
                            Spacer(Modifier.width(8.dp))
                            Slider(
                                value = settings.brightness,
                                onValueChange = { v -> onUpdateSettings { it.copy(brightness = v) } },
                                valueRange = 0.25f..1f,
                                modifier = Modifier.weight(1f),
                                colors = SliderDefaults.colors(thumbColor = NovaSapphire, activeTrackColor = NovaSapphire)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("${(settings.brightness * 100).toInt()}%", style = MaterialTheme.typography.labelSmall)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.VolumeUp, contentDescription = "Media Volume", modifier = Modifier.size(18.dp), tint = NovaSapphire)
                            Spacer(Modifier.width(8.dp))
                            Slider(
                                value = settings.mediaVolume,
                                onValueChange = { v -> onUpdateSettings { it.copy(mediaVolume = v) } },
                                valueRange = 0f..1f,
                                modifier = Modifier.weight(1f),
                                colors = SliderDefaults.colors(thumbColor = NovaIndigo, activeTrackColor = NovaIndigo)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("${(settings.mediaVolume * 100).toInt()}%", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (active) {
        Brush.linearGradient(listOf(NovaSapphire, NovaIndigo))
    } else {
        Brush.linearGradient(
            listOf(
                MaterialTheme.colorScheme.surfaceContainerHigh,
                MaterialTheme.colorScheme.surfaceContainerHigh
            )
        )
    }
    val fg = if (active) Color.White else MaterialTheme.colorScheme.onSurface
    Row(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(bg)
            .clickable { onClick() }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = title, tint = fg, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Column {
            Text(title, style = MaterialTheme.typography.labelLarge, color = fg, maxLines = 1)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = fg.copy(alpha = 0.8f), maxLines = 1)
        }
    }
}

@Composable
private fun CompactQuickChip(
    label: String,
    icon: ImageVector,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (active) NovaSapphire.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceContainerHigh
    val fg = if (active) NovaSapphire else MaterialTheme.colorScheme.onSurface
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(1.dp, if (active) NovaSapphire.copy(alpha = 0.55f) else Color.Transparent, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = fg, modifier = Modifier.size(17.dp))
        Spacer(Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = fg, maxLines = 1)
    }
}

@Composable
fun DeveloperPerfHudOverlay(
    telemetry: HardwareTelemetry,
    devOptions: DeveloperOptionsState,
    modifier: Modifier = Modifier
) {
    if (!devOptions.enabled || !devOptions.showPerfHud) return
    Surface(
        modifier = modifier.padding(top = 48.dp, end = 12.dp),
        shape = RoundedCornerShape(14.dp),
        color = Color(0xCC060911),
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .border(0.8.dp, NovaEmerald.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.DeveloperMode, contentDescription = null, tint = NovaEmerald, modifier = Modifier.size(12.dp))
                Spacer(Modifier.width(4.dp))
                Text("${telemetry.currentFps} FPS", style = MaterialTheme.typography.labelSmall.copy(color = NovaEmerald, fontWeight = FontWeight.Bold))
            }
            Text("CPU ${telemetry.cpuUsagePct}% • GPU ${telemetry.gpuUsagePct}%", style = MaterialTheme.typography.labelSmall.copy(color = Color.White, fontSize = 9.sp))
            Text("RAM %.1f/12G • %.1f°C".format(telemetry.usedRamGb, telemetry.tempCelsius), style = MaterialTheme.typography.labelSmall.copy(color = NovaSapphire, fontSize = 9.sp))
            if (devOptions.showGpuBars) {
                Spacer(Modifier.height(3.dp))
                Canvas(modifier = Modifier.width(96.dp).height(14.dp)) {
                    val path = Path()
                    val pts = telemetry.fpsHistory
                    val dx = size.width / (pts.size - 1).coerceAtLeast(1)
                    pts.forEachIndexed { i, v ->
                        val norm = (v / 125f).coerceIn(0f, 1f)
                        val x = i * dx
                        val y = size.height * (1f - norm)
                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    drawPath(path, color = NovaEmerald, style = Stroke(width = 2f))
                    drawLine(
                        color = NovaAmber.copy(alpha = 0.5f),
                        start = Offset(0f, size.height * 0.5f),
                        end = Offset(size.width, size.height * 0.5f),
                        strokeWidth = 1f
                    )
                }
            }
        }
    }
}

@Composable
fun OsBottomGestureBar(
    lightContent: Boolean,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onRecents: () -> Unit,
    onOpenAssistant: () -> Unit,
    modifier: Modifier = Modifier
) {
    val iconColor = if (lightContent) Color.White.copy(alpha = 0.88f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.82f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 20.dp, vertical = 6.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(26.dp),
            color = if (lightContent) Color(0x80090D16) else MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
            tonalElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .border(
                        0.8.dp,
                        if (lightContent) Color.White.copy(alpha = 0.16f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                        RoundedCornerShape(26.dp)
                    )
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("nav_back_btn")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = iconColor)
                }
                IconButton(onClick = onHome, modifier = Modifier.testTag("nav_home_btn")) {
                    Icon(Icons.Rounded.Home, contentDescription = "Home", tint = iconColor)
                }
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable { onOpenAssistant() }
                        .testTag("nav_ai_orb_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    NovaOrbCanvas(modifier = Modifier.size(42.dp))
                }
                IconButton(onClick = onRecents, modifier = Modifier.testTag("nav_recents_btn")) {
                    Icon(Icons.Rounded.ViewCarousel, contentDescription = "Recents", tint = iconColor)
                }
            }
        }
    }
}

@Composable
fun SystemToastBanner(
    message: String?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = message != null,
        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
        modifier = modifier
    ) {
        if (message != null) {
            Surface(
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(top = 42.dp, start = 20.dp, end = 20.dp),
                shape = RoundedCornerShape(22.dp),
                color = Color(0xE6111827),
                shadowElevation = 10.dp
            ) {
                Row(
                    modifier = Modifier
                        .border(1.dp, NovaSapphire.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Speed, contentDescription = null, tint = NovaSapphire, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(message, style = MaterialTheme.typography.labelLarge.copy(color = Color.White), maxLines = 2)
                }
            }
        }
    }
}

private fun formatTimeNow(locale: Locale): String =
    SimpleDateFormat("HH:mm", locale).format(Date())
