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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppCatalog
import com.example.model.HardwareTelemetry
import com.example.model.PhoneApp
import com.example.model.RealNetworkStatus
import com.example.model.SystemSettings
import com.example.model.WallpaperId
import com.example.ui.components.NovaOrbCanvas
import com.example.ui.components.PhoneAppIcon
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NovaEmerald
import com.example.ui.theme.NovaIndigo
import com.example.ui.theme.NovaSapphire
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date

@Composable
fun WallpaperBackground(
    wallpaperId: WallpaperId,
    modifier: Modifier = Modifier
) {
    val resId = when (wallpaperId) {
        WallpaperId.AURORA -> R.drawable.img_wallpaper_aurora_1798152255258
        WallpaperId.TITANIUM -> R.drawable.img_wallpaper_titanium_1798152255836
    }
    val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null
    Box(modifier = modifier.fillMaxSize()) {
        AsyncImage(
            model = resId,
            contentDescription = "Phone Wallpaper",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Subtle readability scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.25f),
                            Color.Black.copy(alpha = 0.10f),
                            Color.Black.copy(alpha = 0.42f)
                        )
                    )
                )
        )
    }
}

@Composable
fun HomeScreen(
    apps: List<PhoneApp>,
    settings: SystemSettings,
    telemetry: HardwareTelemetry,
    storageUsedGb: Float,
    realNetwork: RealNetworkStatus = RealNetworkStatus(),
    onOpenApp: (String) -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenAssistant: () -> Unit,
    onOpenPerfMonitor: () -> Unit,
    modifier: Modifier = Modifier
) {
    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            delay(15_000L)
        }
    }
    val platformLocale = LocalLocale.current.platformLocale
    val timeText = remember(now, platformLocale) {
        SimpleDateFormat("HH:mm", platformLocale).format(now)
    }
    val dateText = remember(now, platformLocale) {
        SimpleDateFormat("EEEE, MMM d", platformLocale).format(now)
    }

    val dockIds = listOf(
        AppCatalog.SYSTEM_PHONE,
        AppCatalog.SYSTEM_MESSAGES,
        AppCatalog.SYSTEM_STORE,
        AppCatalog.SYSTEM_CAMERA
    )
    // Prioritize newly downloaded user apps so users immediately see installs on the Home grid
    val installedApps = remember(apps) {
        val candidates = apps.filter { it.isInstalled && !dockIds.contains(it.id) }
        val userApps = candidates.filter { !it.isSystem }
        val systemApps = candidates.filter { it.isSystem }
        userApps + systemApps
    }
    val dockApps = remember(apps) {
        dockIds.mapNotNull { id -> apps.find { it.id == id } }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Spacer(Modifier.height(10.dp))

            // Flagship Clock + Live Hardware Telemetry Widget
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenPerfMonitor() }
                    .testTag("home_hardware_widget"),
                shape = RoundedCornerShape(26.dp),
                color = Color(0x990B101D)
            ) {
                Column(
                    modifier = Modifier
                        .border(0.8.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(26.dp))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column {
                            Text(
                                text = timeText,
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontFamily = DisplayFontFamily,
                                    color = Color.White,
                                    fontSize = 48.sp,
                                    lineHeight = 48.sp
                                )
                            )
                            Text(
                                text = dateText,
                                style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.78f))
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        Brush.linearGradient(listOf(NovaSapphire.copy(alpha = 0.3f), NovaIndigo.copy(alpha = 0.3f)))
                                    )
                                    .border(0.8.dp, NovaSapphire.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "SD 8 ELITE",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color(0xFFBAE6FD),
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "CPU ${telemetry.cpuUsagePct}% • ${telemetry.currentFps}Hz",
                                style = MaterialTheme.typography.labelSmall.copy(color = NovaEmerald)
                            )
                            Text(
                                text = "${if (realNetwork.isOnline) "ONLINE" else "OFFLINE"} • ${settings.performanceMode.label.uppercase()}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (realNetwork.isOnline) Color(0xFF86EFAC) else Color.White.copy(alpha = 0.65f)
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    // 12GB RAM & 512GB Storage mini live bars
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        HardwareMiniBar(
                            icon = Icons.Rounded.Memory,
                            label = "RAM 12 GB",
                            valueText = "%.1fG free".format(telemetry.freeRamMb / 1024f),
                            progress = (telemetry.usedRamGb / 12f).coerceIn(0.05f, 1f),
                            tint = NovaSapphire,
                            modifier = Modifier.weight(1f)
                        )
                        HardwareMiniBar(
                            icon = Icons.Rounded.Storage,
                            label = "ROM 512 GB",
                            valueText = "%.0fG used".format(storageUsedGb),
                            progress = (storageUsedGb / 512f).coerceIn(0.04f, 1f),
                            tint = NovaEmerald,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Smart Search & Siri-style Voice AI Pill
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clickable { onOpenAssistant() }
                    .testTag("home_ai_pill"),
                shape = RoundedCornerShape(24.dp),
                color = Color(0xB30F172A)
            ) {
                Row(
                    modifier = Modifier
                        .border(0.9.dp, NovaSapphire.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NovaOrbCanvas(modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Ask Nova AI or speak a command…",
                        style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.85f)),
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(
                        Icons.Rounded.Mic,
                        contentDescription = "Voice Assistant",
                        tint = NovaSapphire,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // App Grid (System + Downloaded Apps from Nova Store!)
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                items(installedApps, key = { it.id }) { app ->
                    HomeAppTile(app = app, onClick = { onOpenApp(app.id) })
                }
            }
        }

        // App Drawer quick pill + Floating Glass Dock
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                modifier = Modifier
                    .clickable { onOpenDrawer() }
                    .testTag("home_app_drawer_btn"),
                shape = RoundedCornerShape(14.dp),
                color = Color(0x88111827)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Apps, contentDescription = "All Apps", tint = Color.White, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "All Apps (${apps.count { it.isInstalled }})",
                        style = MaterialTheme.typography.labelSmall.copy(color = Color.White)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                shape = RoundedCornerShape(28.dp),
                color = Color(0x990D1322)
            ) {
                Row(
                    modifier = Modifier
                        .border(0.8.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(28.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    dockApps.forEach { app ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onOpenApp(app.id) }
                                .testTag("dock_${app.id}")
                        ) {
                            PhoneAppIcon(app = app, size = 50.dp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HardwareMiniBar(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    valueText: String,
    progress: Float,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(4.dp))
                Text(label, style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.85f)))
            }
            Text(valueText, style = MaterialTheme.typography.labelSmall.copy(color = tint))
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = tint,
            trackColor = Color.White.copy(alpha = 0.14f)
        )
    }
}

@Composable
fun HomeAppTile(
    app: PhoneApp,
    onClick: () -> Unit,
    textColor: Color = Color.White
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(vertical = 4.dp)
            .testTag("app_tile_${app.id}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PhoneAppIcon(app = app, size = 52.dp)
        Spacer(Modifier.height(5.dp))
        Text(
            text = app.name,
            style = MaterialTheme.typography.labelMedium.copy(
                color = textColor,
                fontWeight = FontWeight.Medium
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun AppDrawerScreen(
    apps: List<PhoneApp>,
    onOpenApp: (String) -> Unit,
    onOpenStore: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val installed = remember(apps, query) {
        apps.filter { it.isInstalled }
            .filter { query.isBlank() || it.name.contains(query, true) || it.category.label.contains(query, true) }
            .sortedBy { it.name }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.94f))
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("App Drawer", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "${apps.count { it.isInstalled }} apps installed on 512 GB UFS 4.1",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Button(
                onClick = onOpenStore,
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier.testTag("drawer_store_btn")
            ) {
                Text("Get More")
            }
        }

        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search installed apps…") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = if (query.isNotEmpty()) {
                {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                    }
                }
            } else null,
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NovaSapphire,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(14.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(installed, key = { it.id }) { app ->
                HomeAppTile(
                    app = app,
                    onClick = { onOpenApp(app.id) },
                    textColor = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }
}

@Composable
fun RecentsScreen(
    runningAppIds: List<String>,
    apps: List<PhoneApp>,
    telemetry: HardwareTelemetry,
    onOpenApp: (String) -> Unit,
    onCloseApp: (String) -> Unit,
    onBoostAll: () -> Unit
) {
    val running = remember(runningAppIds, apps) {
        runningAppIds.mapNotNull { id -> apps.find { it.id == id } }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "Active Apps",
                    style = MaterialTheme.typography.headlineMedium.copy(color = Color.White)
                )
                Text(
                    text = "%.1f / 12.0 GB RAM used • %.1f GB available".format(
                        telemetry.usedRamGb,
                        telemetry.freeRamMb / 1024f
                    ),
                    style = MaterialTheme.typography.labelSmall.copy(color = NovaSapphire)
                )
            }
            if (running.isNotEmpty()) {
                Button(
                    onClick = onBoostAll,
                    colors = ButtonDefaults.buttonColors(containerColor = NovaSapphire, contentColor = Color(0xFF06080E)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.testTag("recents_boost_btn")
                ) {
                    Icon(Icons.Rounded.CleaningServices, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Close All")
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        LinearProgressIndicator(
            progress = { (telemetry.usedRamGb / 12f).coerceIn(0.05f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = NovaSapphire,
            trackColor = Color.White.copy(alpha = 0.16f)
        )
        Spacer(Modifier.height(18.dp))

        if (running.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(NovaEmerald.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Memory, contentDescription = null, tint = NovaEmerald, modifier = Modifier.size(32.dp))
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("All Background Apps Cleared", style = MaterialTheme.typography.titleMedium.copy(color = Color.White))
                    Text(
                        "12 GB LPDDR5X memory is clean and ready",
                        style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.65f))
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(running, key = { it.id }) { app ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenApp(app.id) },
                        shape = RoundedCornerShape(22.dp),
                        color = Color(0xFF141B29)
                    ) {
                        Row(
                            modifier = Modifier
                                .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(22.dp))
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PhoneAppIcon(app = app, size = 48.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(app.name, style = MaterialTheme.typography.titleMedium.copy(color = Color.White))
                                Text(
                                    text = "${app.ramMb} MB RAM • Running smoothly",
                                    style = MaterialTheme.typography.labelSmall.copy(color = NovaEmerald)
                                )
                            }
                            IconButton(
                                onClick = { onCloseApp(app.id) },
                                modifier = Modifier.testTag("close_recent_${app.id}")
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Close ${app.name}", tint = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}
