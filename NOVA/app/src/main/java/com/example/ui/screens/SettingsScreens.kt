package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DeveloperMode
import androidx.compose.material.icons.rounded.DisplaySettings
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.model.DeveloperOptionsState
import com.example.model.EsimProfile
import com.example.model.HardwareTelemetry
import com.example.model.PerformanceMode
import com.example.model.PhoneApp
import com.example.model.RealNetworkStatus
import com.example.model.SecurityState
import com.example.model.SettingsSection
import com.example.model.SystemSettings
import com.example.model.WallpaperId
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NovaAmber
import com.example.ui.theme.NovaEmerald
import com.example.ui.theme.NovaIndigo
import com.example.ui.theme.NovaMagenta
import com.example.ui.theme.NovaRose
import com.example.ui.theme.NovaSapphire
import com.example.ui.viewmodel.formatAppSize
import com.google.firebase.auth.FirebaseUser

private data class SettingsMenuRow(
    val section: SettingsSection,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val tint: Color
)

@Composable
fun SettingsHomeScreen(
    settings: SystemSettings,
    devOptions: DeveloperOptionsState,
    telemetry: HardwareTelemetry,
    esims: List<EsimProfile>,
    realNetwork: RealNetworkStatus,
    googleUser: FirebaseUser?,
    storageUsedGb: Float,
    onOpenSection: (SettingsSection) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val activeEsims = esims.count { it.isActive }
    val rows = listOf(
        SettingsMenuRow(
            SettingsSection.GOOGLE_ACCOUNT,
            "Google Account",
            googleUser?.email ?: "Sign in with Google to sync profile",
            Icons.Rounded.AccountCircle,
            Color(0xFF4285F4)
        ),
        SettingsMenuRow(
            SettingsSection.ESIM,
            "SIM & eSIM Manager",
            "$activeEsims active • ${esims.firstOrNull { it.isActive }?.carrierName ?: "Add 5G eSIM"}",
            Icons.Rounded.SimCard,
            NovaEmerald
        ),
        SettingsMenuRow(
            SettingsSection.WIFI,
            "Network & Internet",
            "${realNetwork.transportLabel} • ${if (settings.hotspotEnabled) "Hotspot On" else "Wi-Fi 6E & 5G"}",
            Icons.Rounded.Wifi,
            NovaSapphire
        ),
        SettingsMenuRow(SettingsSection.BLUETOOTH, "Bluetooth & Devices", if (settings.bluetoothEnabled) "On • Ready to pair" else "Off", Icons.Rounded.Bluetooth, Color(0xFF3B82F6)),
        SettingsMenuRow(SettingsSection.DISPLAY, "Display & Brightness", "${if (settings.darkMode) "Dark" else "Light"} • ${settings.refreshRateHz}Hz • ${settings.wallpaperId.label}", Icons.Rounded.DisplaySettings, NovaAmber),
        SettingsMenuRow(SettingsSection.SOUND, "Sound & Haptics", "Media ${(settings.mediaVolume * 100).toInt()}% • ${if (settings.hapticsEnabled) "Haptics On" else "Off"}", Icons.Rounded.VolumeUp, Color(0xFFEC4899)),
        SettingsMenuRow(SettingsSection.BATTERY, "Battery & Performance", "${telemetry.batteryPct}% • ${settings.performanceMode.label}", Icons.Rounded.BatteryChargingFull, NovaEmerald),
        SettingsMenuRow(SettingsSection.MEMORY, "Memory (12 GB RAM)", "%.1f / 12 GB used • +%d GB Expansion".format(telemetry.usedRamGb, settings.ramExpansionGb), Icons.Rounded.Memory, NovaIndigo),
        SettingsMenuRow(SettingsSection.STORAGE, "Storage (512 GB)", "%.1f / 512 GB used (UFS 4.1)".format(storageUsedGb), Icons.Rounded.Storage, Color(0xFF06B6D4)),
        SettingsMenuRow(SettingsSection.SECURITY, "Security, Privacy & Wellbeing", "Screen Lock PIN • Sensors • App Usage", Icons.Rounded.Security, Color(0xFFF43F5E)),
        SettingsMenuRow(SettingsSection.AI_ASSISTANT, "Nova AI Assistant", "Voice Orb • Auto-speak ${if (settings.autoSpeakAi) "On" else "Off"}", Icons.Rounded.AutoAwesome, NovaMagenta),
        SettingsMenuRow(SettingsSection.ABOUT, "About Phone", "Snapdragon 8 Elite • Android 16", Icons.Rounded.PhoneAndroid, Color(0xFF94A3B8)),
        SettingsMenuRow(SettingsSection.DEVELOPER, "Developer Options", if (devOptions.enabled) "Active • USB / HUD / 120Hz" else "Tap Build Number 7x", Icons.Rounded.DeveloperMode, Color(0xFF22C55E))
    )
    val filtered = remember(query, rows) {
        if (query.isBlank()) rows else rows.filter {
            it.title.contains(query, true) || it.subtitle.contains(query, true)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Settings", style = MaterialTheme.typography.headlineLarge)
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search settings & developer tools…") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))

            // Device Hero Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onOpenSection(if (googleUser == null) SettingsSection.GOOGLE_ACCOUNT else SettingsSection.ABOUT)
                    },
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Row(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(listOf(Color(0xFF0E243F), Color(0xFF1A1B3A)))
                        )
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (googleUser?.photoUrl != null) {
                        AsyncImage(
                            model = googleUser.photoUrl,
                            contentDescription = "Google Profile",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, NovaEmerald, CircleShape)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(NovaSapphire, NovaIndigo))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            googleUser?.displayName ?: settings.deviceName,
                            style = MaterialTheme.typography.titleLarge.copy(color = Color.White)
                        )
                        Text(
                            googleUser?.email ?: "SD 8 Elite • 12 GB RAM • 512 GB • Tap for Google",
                            style = MaterialTheme.typography.labelSmall.copy(color = if (googleUser != null) NovaEmerald else NovaSapphire),
                            maxLines = 1
                        )
                    }
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Color.White.copy(alpha = 0.7f))
                }
            }
            Spacer(Modifier.height(6.dp))
        }

        items(filtered, key = { it.section.name }) { row ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenSection(row.section) }
                    .testTag("settings_row_${row.section.name.lowercase()}"),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(row.tint.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(row.icon, contentDescription = null, tint = row.tint, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(row.title, style = MaterialTheme.typography.titleMedium)
                        Text(row.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                    }
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun SettingsDetailScreen(
    section: SettingsSection,
    settings: SystemSettings,
    devOptions: DeveloperOptionsState,
    telemetry: HardwareTelemetry,
    apps: List<PhoneApp>,
    runningAppIds: List<String>,
    esims: List<EsimProfile>,
    realNetwork: RealNetworkStatus,
    googleUser: FirebaseUser?,
    storageUsedGb: Float,
    onBack: () -> Unit,
    onUpdateSettings: ((SystemSettings) -> SystemSettings) -> Unit,
    onUpdateDevOptions: ((DeveloperOptionsState) -> DeveloperOptionsState) -> Unit,
    onTapBuildNumber: () -> Unit,
    onBoostRam: () -> Unit,
    onCleanCache: () -> Unit,
    onCloseRunningApp: (String) -> Unit,
    onUninstallApp: (String) -> Unit,
    onClearAiHistory: () -> Unit,
    onOpenAssistant: () -> Unit,
    onGoogleSignedIn: (String, String) -> Unit,
    onGoogleSignedOut: () -> Unit,
    onAddEsimPreset: (EsimProfile) -> Unit,
    onAddCustomEsim: (carrier: String, lpa: String, number: String) -> Unit,
    onToggleEsimActive: (String) -> Unit,
    onSetDataEsim: (String) -> Unit,
    onSetCallEsim: (String) -> Unit,
    onRemoveEsim: (String) -> Unit,
    onRunPingTest: () -> Unit,
    security: SecurityState = SecurityState(),
    usageCounts: Map<String, Int> = emptyMap(),
    onSetPin: (String) -> Unit = {},
    onDisablePin: () -> Unit = {},
    onToggleAod: (Boolean) -> Unit = {},
    onLockNow: () -> Unit = {},
    onInstallAllApps: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("settings_detail_back")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Text(section.title, style = MaterialTheme.typography.headlineMedium)
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (section) {
                SettingsSection.GOOGLE_ACCOUNT -> {
                    item {
                        GoogleAccountSectionContent(
                            googleUser = googleUser,
                            onSignedIn = onGoogleSignedIn,
                            onSignedOut = onGoogleSignedOut
                        )
                    }
                }

                SettingsSection.ESIM -> {
                    item {
                        EsimManagerContent(
                            esims = esims,
                            onAddPreset = onAddEsimPreset,
                            onAddCustom = onAddCustomEsim,
                            onToggleActive = onToggleEsimActive,
                            onSetDataDefault = onSetDataEsim,
                            onSetCallDefault = onSetCallEsim,
                            onRemove = onRemoveEsim
                        )
                    }
                }

                SettingsSection.SECURITY -> {
                    item {
                        SecurityWellbeingSectionContent(
                            security = security,
                            usageCounts = usageCounts,
                            apps = apps,
                            onSetPin = onSetPin,
                            onDisablePin = onDisablePin,
                            onToggleAod = onToggleAod,
                            onLockNow = onLockNow
                        )
                    }
                }

                SettingsSection.WIFI -> {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Column(
                                modifier = Modifier
                                    .background(Brush.linearGradient(listOf(Color(0xFF0A243B), Color(0xFF121C34))))
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Rounded.Public,
                                        contentDescription = null,
                                        tint = if (realNetwork.isOnline) NovaEmerald else NovaRose,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            if (realNetwork.isOnline) "Connected to Outside World" else "Offline / No Internet",
                                            style = MaterialTheme.typography.titleMedium.copy(color = Color.White)
                                        )
                                        Text(
                                            "${realNetwork.transportLabel} • ${if (realNetwork.downstreamMbps > 0) "${realNetwork.downstreamMbps} Mbps est." else "Measuring…"}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = if (realNetwork.isOnline) NovaEmerald else NovaRose
                                            )
                                        )
                                    }
                                    if (realNetwork.lastPingMs != null) {
                                        Text(
                                            "${realNetwork.lastPingMs} ms",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = MonoFontFamily,
                                                color = NovaSapphire,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                }
                                Button(
                                    onClick = onRunPingTest,
                                    enabled = !realNetwork.isTestingSpeed,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("run_ping_test_btn")
                                ) {
                                    if (realNetwork.isTestingSpeed) {
                                        CircularProgressIndicator(Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                                        Spacer(Modifier.width(8.dp))
                                        Text("Testing live latency…")
                                    } else {
                                        Icon(Icons.Rounded.Speed, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("Run Live Ping Test")
                                    }
                                }
                            }
                        }
                    }
                    item {
                        ToggleRow("Wi-Fi", settings.wifiNetwork, settings.wifiEnabled) { v ->
                            onUpdateSettings { it.copy(wifiEnabled = v) }
                        }
                    }
                    item {
                        Text("Available Networks", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    items(listOf("NovaFiber-6E 5GHz", "Studio-Mesh-WiFi7", "Home_5G_Ultra")) { net ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onUpdateSettings { it.copy(wifiEnabled = true, wifiNetwork = net) } },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Wifi, contentDescription = null, tint = if (settings.wifiNetwork == net) NovaSapphire else MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.width(12.dp))
                                Text(net, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                if (settings.wifiNetwork == net && settings.wifiEnabled) {
                                    Text("Connected", style = MaterialTheme.typography.labelSmall, color = NovaEmerald)
                                }
                            }
                        }
                    }
                    item {
                        ToggleRow("Ultra-Wideband 5G", "Peak speed up to 1.4 Gbps", settings.mobileData5g) { v ->
                            onUpdateSettings { it.copy(mobileData5g = v) }
                        }
                    }
                    item {
                        ToggleRow("Personal Hotspot", "Share Nova Ultra 5G Wi-Fi with nearby devices", settings.hotspotEnabled) { v ->
                            onUpdateSettings { it.copy(hotspotEnabled = v) }
                        }
                    }
                    item {
                        ToggleRow("Private DNS (Encrypted)", "DNS-over-TLS security protection", settings.privateDnsEnabled) { v ->
                            onUpdateSettings { it.copy(privateDnsEnabled = v) }
                        }
                    }
                    item {
                        ToggleRow("Airplane Mode", "Disable all wireless radios", settings.airplaneMode) { v ->
                            onUpdateSettings { it.copy(airplaneMode = v) }
                        }
                    }
                }

                SettingsSection.BLUETOOTH -> {
                    item {
                        ToggleRow("Bluetooth 5.4", "Lossless LDAC / aptX Adaptive", settings.bluetoothEnabled) { v ->
                            onUpdateSettings { it.copy(bluetoothEnabled = v) }
                        }
                    }
                    items(listOf("Nova Buds Pro 3 • Connected", "Titanium Watch Ultra • Paired", "Car Audio Hi-Res • Saved")) { dev ->
                        Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Bluetooth, contentDescription = null, tint = NovaSapphire)
                                Spacer(Modifier.width(12.dp))
                                Text(dev, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }

                SettingsSection.DISPLAY -> {
                    item {
                        ToggleRow("Dark Mode", "True AMOLED obsidian interface", settings.darkMode) { v ->
                            onUpdateSettings { it.copy(darkMode = v) }
                        }
                    }
                    item {
                        Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Screen Brightness (${(settings.brightness * 100).toInt()}%)", style = MaterialTheme.typography.titleMedium)
                                Slider(
                                    value = settings.brightness,
                                    onValueChange = { v -> onUpdateSettings { it.copy(brightness = v) } },
                                    valueRange = 0.2f..1f
                                )
                            }
                        }
                    }
                    item {
                        Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Refresh Rate (LTPO AMOLED)", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(60, 90, 120).forEach { hz ->
                                        FilterChip(
                                            selected = settings.refreshRateHz == hz,
                                            onClick = { onUpdateSettings { it.copy(refreshRateHz = hz) } },
                                            label = { Text("${hz}Hz") }
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Home Wallpaper", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    WallpaperId.entries.forEach { w ->
                                        FilterChip(
                                            selected = settings.wallpaperId == w,
                                            onClick = { onUpdateSettings { it.copy(wallpaperId = w) } },
                                            label = { Text(w.label) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                SettingsSection.SOUND -> {
                    item {
                        Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Media Volume (${(settings.mediaVolume * 100).toInt()}%)", style = MaterialTheme.typography.titleMedium)
                                Slider(
                                    value = settings.mediaVolume,
                                    onValueChange = { v -> onUpdateSettings { it.copy(mediaVolume = v) } },
                                    valueRange = 0f..1f
                                )
                            }
                        }
                    }
                    item {
                        ToggleRow("Haptic Feedback", "Crisp linear motor vibration", settings.hapticsEnabled) { v ->
                            onUpdateSettings { it.copy(hapticsEnabled = v) }
                        }
                    }
                    item {
                        ToggleRow("Do Not Disturb", "Silence alerts and calls", settings.dndEnabled) { v ->
                            onUpdateSettings { it.copy(dndEnabled = v) }
                        }
                    }
                }

                SettingsSection.BATTERY -> {
                    item {
                        Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("${telemetry.batteryPct}% • 5,800 mAh Silicon-Carbon", style = MaterialTheme.typography.headlineMedium, color = NovaEmerald)
                                Text(if (telemetry.isCharging) "120W HyperCharge Connected" else "Estimated 18h 40m remaining", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(10.dp))
                                LinearProgressIndicator(
                                    progress = { telemetry.batteryPct / 100f },
                                    modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                                    color = NovaEmerald
                                )
                            }
                        }
                    }
                    items(PerformanceMode.entries) { mode ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onUpdateSettings { it.copy(performanceMode = mode) } },
                            shape = RoundedCornerShape(16.dp),
                            color = if (settings.performanceMode == mode) NovaIndigo.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(mode.label, style = MaterialTheme.typography.titleMedium)
                                    Text(mode.desc, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (settings.performanceMode == mode) {
                                    Text("Active", style = MaterialTheme.typography.labelSmall, color = NovaSapphire)
                                }
                            }
                        }
                    }
                }

                SettingsSection.MEMORY -> {
                    item {
                        Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("12 GB LPDDR5X RAM", style = MaterialTheme.typography.headlineMedium)
                                Text(
                                    "%.1f GB used • %.1f GB available (+%d GB virtual)".format(
                                        telemetry.usedRamGb,
                                        telemetry.freeRamMb / 1024f,
                                        settings.ramExpansionGb
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NovaSapphire
                                )
                                Spacer(Modifier.height(10.dp))
                                LinearProgressIndicator(
                                    progress = { (telemetry.usedRamGb / 12f).coerceIn(0.05f, 1f) },
                                    modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                                    color = NovaSapphire
                                )
                                Spacer(Modifier.height(12.dp))
                                Text("RAM Expansion", style = MaterialTheme.typography.titleMedium)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(0, 4, 8).forEach { gb ->
                                        FilterChip(
                                            selected = settings.ramExpansionGb == gb,
                                            onClick = { onUpdateSettings { it.copy(ramExpansionGb = gb) } },
                                            label = { Text("+${gb} GB") }
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Button(onClick = onBoostRam, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                                    Icon(Icons.Rounded.CleaningServices, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Free Memory Now")
                                }
                            }
                        }
                    }
                    item { Text("Active Processes (${runningAppIds.size})", style = MaterialTheme.typography.labelLarge) }
                    items(runningAppIds) { id ->
                        val app = apps.find { it.id == id }
                        if (app != null) {
                            Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
                                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(app.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                    Text("${app.ramMb} MB", style = MaterialTheme.typography.labelSmall, color = NovaSapphire)
                                    Spacer(Modifier.width(8.dp))
                                    OutlinedButton(onClick = { onCloseRunningApp(id) }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
                                        Text("Stop")
                                    }
                                }
                            }
                        }
                    }
                }

                SettingsSection.STORAGE -> {
                    item {
                        Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("%.1f GB / 512 GB".format(storageUsedGb), style = MaterialTheme.typography.headlineMedium, color = NovaEmerald)
                                Text("UFS 4.1 Flash Storage • 4,200 MB/s read", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(10.dp))
                                LinearProgressIndicator(
                                    progress = { (storageUsedGb / 512f).coerceIn(0.04f, 1f) },
                                    modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                                    color = NovaEmerald
                                )
                                Spacer(Modifier.height(12.dp))
                                Button(onClick = onCleanCache, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                                    Text("Clean Cache (%.1f GB)".format(telemetry.cacheStorageGb))
                                }
                            }
                        }
                    }
                    item { Text("Installed User Apps", style = MaterialTheme.typography.labelLarge) }
                    items(apps.filter { !it.isSystem && it.isInstalled }, key = { it.id }) { app ->
                        Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(app.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                Text(formatAppSize(app.sizeMb), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.width(8.dp))
                                OutlinedButton(onClick = { onUninstallApp(app.id) }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
                                    Text("Remove")
                                }
                            }
                        }
                    }
                }

                SettingsSection.AI_ASSISTANT -> {
                    item {
                        ToggleRow("Voice Output (TTS)", "Nova speaks replies aloud like Siri", settings.autoSpeakAi) { v ->
                            onUpdateSettings { it.copy(autoSpeakAi = v) }
                        }
                    }
                    item {
                        InfoRow("Engine", "Gemini via Firebase AI Logic")
                    }
                    item {
                        InfoRow("Languages", "English, বাংলা, Banglish")
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(onClick = onOpenAssistant, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp)) {
                                Text("Summon Nova AI")
                            }
                            OutlinedButton(onClick = onClearAiHistory, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp)) {
                                Text("Clear History")
                            }
                        }
                    }
                }

                SettingsSection.ABOUT -> {
                    item {
                        val pendingSuite = apps.count { !it.isSystem && !it.isInstalled && !it.isDownloading }
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Column(
                                modifier = Modifier
                                    .background(Brush.linearGradient(listOf(Color(0xFF0E243F), Color(0xFF1A1B3A))))
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    "NovaUI 6.0 • Full Flagship System",
                                    style = MaterialTheme.typography.titleMedium.copy(color = Color.White)
                                )
                                Text(
                                    "To download & install this full app onto your physical Android phone, open the AI Studio Settings menu and choose Generate APK (or Export ZIP).",
                                    style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.82f))
                                )
                                if (pendingSuite > 0) {
                                    Button(
                                        onClick = onInstallAllApps,
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Text("Download All $pendingSuite Remaining Apps")
                                    }
                                } else {
                                    Text(
                                        "Full System App Suite Installed ✓",
                                        style = MaterialTheme.typography.labelLarge.copy(color = NovaEmerald)
                                    )
                                }
                            }
                        }
                    }
                    val specs = listOf(
                        "Device Model" to settings.deviceName,
                        "Processor (SoC)" to "Snapdragon 8 Elite Gen 5 (3nm)",
                        "CPU Architecture" to "2×4.60 GHz + 6×3.62 GHz Oryon",
                        "GPU" to "Adreno 840 Ray-Tracing",
                        "RAM" to "12 GB LPDDR5X (+${settings.ramExpansionGb} GB VRAM)",
                        "Storage" to "512 GB UFS 4.1",
                        "Display" to "6.9\" LTPO AMOLED 120Hz",
                        "Camera" to "200MP Main + 50MP Periscope",
                        "Battery" to "5,800 mAh (120W Charge)",
                        "OS Version" to "Android 16 • NovaUI 6.0",
                        "Security Patch" to "December 2026"
                    )
                    items(specs) { (k, v) -> InfoRow(k, v) }
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onTapBuildNumber() }
                                .testTag("about_build_number"),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("Build Number", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "AP4A.261224.001.NOVA • Tap 7× for Developer Options",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NovaSapphire
                                )
                            }
                        }
                    }
                }

                SettingsSection.DEVELOPER -> {
                    item {
                        ToggleRow("Use Developer Options", "Master switch for advanced OS controls", devOptions.enabled) { v ->
                            onUpdateDevOptions { it.copy(enabled = v) }
                        }
                    }
                    item {
                        ToggleRow("Show FPS / CPU Overlay", "Live on-screen performance HUD", devOptions.showPerfHud) { v ->
                            onUpdateDevOptions { it.copy(showPerfHud = v) }
                        }
                    }
                    item {
                        ToggleRow("Force Peak 120Hz Refresh", "Disable dynamic 60Hz throttling", devOptions.force120Hz) { v ->
                            onUpdateDevOptions { it.copy(force120Hz = v) }
                        }
                    }
                    item {
                        ToggleRow("Profile GPU Rendering Bars", "Show live frame graph inside HUD", devOptions.showGpuBars) { v ->
                            onUpdateDevOptions { it.copy(showGpuBars = v) }
                        }
                    }
                    item {
                        Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Window Animation Scale (${devOptions.animationScale}×)", style = MaterialTheme.typography.titleMedium)
                                Text("Live controls OS screen transition speed", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(0f, 0.5f, 1.0f, 1.5f, 2.0f).forEach { s ->
                                        FilterChip(
                                            selected = devOptions.animationScale == s,
                                            onClick = { onUpdateDevOptions { it.copy(animationScale = s) } },
                                            label = { Text("${if (s == 0f) "Off" else "${s}×"}") }
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item {
                        ToggleRow("USB Debugging (ADB)", "Allow debug bridge over USB", devOptions.usbDebugging) { v ->
                            onUpdateDevOptions { it.copy(usbDebugging = v) }
                        }
                    }
                    item {
                        ToggleRow("Wireless Debugging", "Debug mode over Wi-Fi 6E", devOptions.wirelessDebugging) { v ->
                            onUpdateDevOptions { it.copy(wirelessDebugging = v) }
                        }
                    }
                    item {
                        ToggleRow("Show Taps", "Visual touch feedback indicator", devOptions.showTouches) { v ->
                            onUpdateDevOptions { it.copy(showTouches = v) }
                        }
                    }
                    item {
                        ToggleRow("Stay Awake", "Screen never sleeps while charging", devOptions.stayAwake) { v ->
                            onUpdateDevOptions { it.copy(stayAwake = v) }
                        }
                    }
                    item {
                        ToggleRow("OEM Unlocking", "Allow bootloader to be unlocked", devOptions.oemUnlocking) { v ->
                            onUpdateDevOptions { it.copy(oemUnlocking = v) }
                        }
                    }
                    item {
                        Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Logger Buffer Size", style = MaterialTheme.typography.titleMedium)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("1M", "4M", "16M").forEach { buf ->
                                        FilterChip(
                                            selected = devOptions.loggerBuffer == buf,
                                            onClick = { onUpdateDevOptions { it.copy(loggerBuffer = buf) } },
                                            label = { Text(buf) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Bluetooth Audio Codec", style = MaterialTheme.typography.titleMedium)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf("LDAC Hi-Res", "aptX Adaptive", "AAC").forEach { c ->
                                        FilterChip(
                                            selected = devOptions.btCodec == c,
                                            onClick = { onUpdateDevOptions { it.copy(btCodec = c) } },
                                            label = { Text(c) }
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
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) },
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily), modifier = Modifier.padding(start = 12.dp))
        }
    }
}
