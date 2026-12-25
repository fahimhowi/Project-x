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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AppCategory
import com.example.model.PhoneApp
import com.example.ui.components.PhoneAppIcon
import com.example.ui.theme.NovaAmber
import com.example.ui.theme.NovaEmerald
import com.example.ui.theme.NovaSapphire
import com.example.ui.viewmodel.formatAppSize
import com.example.util.ExternalIntents

@Composable
fun NovaStoreScreen(
    apps: List<PhoneApp>,
    storageUsedGb: Float,
    onInstall: (String) -> Unit,
    onCancel: (String) -> Unit,
    onUninstall: (String) -> Unit,
    onOpenApp: (String) -> Unit,
    onDownloadCustom: (String, AppCategory, Int) -> Unit,
    onInstallAll: () -> Unit = {}
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<AppCategory?>(null) }
    var showCustomDialog by remember { mutableStateOf(false) }

    val storeApps = remember(apps, query, selectedCategory) {
        apps.filter { !it.isSystem }
            .filter { selectedCategory == null || it.category == selectedCategory }
            .filter {
                query.isBlank() || it.name.contains(query, true) ||
                    it.developer.contains(query, true) ||
                    it.category.label.contains(query, true)
            }
    }

    val freeGb = (512f - storageUsedGb).coerceAtLeast(0f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Play Store", style = MaterialTheme.typography.headlineLarge)
                Text(
                    text = "%.0f GB free • Official Google Play links enabled".format(freeGb),
                    style = MaterialTheme.typography.labelSmall,
                    color = NovaEmerald
                )
            }
            Button(
                onClick = { showCustomDialog = true },
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier.testTag("store_custom_app_btn")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Any App")
            }
        }

        // Search
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search games, social, tools…") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = if (query.isNotEmpty()) {
                {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear")
                    }
                }
            } else null,
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("store_search_input")
        )

        Spacer(Modifier.height(10.dp))

        // Category Filter Row
        val categories = listOf(
            null to "All",
            AppCategory.SOCIAL to "Social",
            AppCategory.GAMES to "Games",
            AppCategory.MEDIA to "Media",
            AppCategory.PRODUCTIVITY to "Work",
            AppCategory.AI to "AI"
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { (cat, label) ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(label) }
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (query.isBlank() && selectedCategory == null) {
                item {
                    val previewPainter = if (LocalInspectionMode.current) {
                        painterResource(R.drawable.img_store_banner_1798152256377)
                    } else null
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 8.5f)
                            .clip(RoundedCornerShape(24.dp))
                    ) {
                        AsyncImage(
                            model = R.drawable.img_store_banner_1798152256377,
                            contentDescription = "Featured apps banner",
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color(0xCC060911))
                                    )
                                )
                                .padding(16.dp),
                            contentAlignment = Alignment.BottomStart
                        ) {
                            Column {
                                Text(
                                    "5G ULTRA-FAST INSTALLS",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = NovaSapphire,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    "Tuned for 12 GB RAM & 120Hz",
                                    style = MaterialTheme.typography.titleLarge.copy(color = Color.White)
                                )
                                Text(
                                    "Download console-grade games & any app seamlessly",
                                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.8f))
                                )
                            }
                        }
                    }
                    val remainingToInstall = apps.count { !it.isSystem && !it.isInstalled && !it.isDownloading }
                    if (remainingToInstall > 0) {
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Row(
                                modifier = Modifier
                                    .border(0.8.dp, NovaSapphire.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Full System App Pack", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "$remainingToInstall remaining apps ready to install",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Button(
                                    onClick = onInstallAll,
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                    modifier = Modifier.testTag("store_install_all_btn")
                                ) {
                                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Install All")
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                }
            }

            if (storeApps.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Not in featured catalog", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "You can download \"$query\" directly as a custom package.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onDownloadCustom(query, AppCategory.TOOLS, 185) },
                                    enabled = query.isNotBlank()
                                ) {
                                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Install")
                                }
                                OutlinedButton(
                                    onClick = { ExternalIntents.openGooglePlayListing(context, null, query) },
                                    enabled = query.isNotBlank()
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Google Play")
                                }
                            }
                        }
                    }
                }
            }

            items(storeApps, key = { it.id }) { app ->
                StoreAppRow(
                    app = app,
                    onInstall = { onInstall(app.id) },
                    onCancel = { onCancel(app.id) },
                    onUninstall = { onUninstall(app.id) },
                    onOpen = { onOpenApp(app.id) }
                )
            }
        }
    }

    if (showCustomDialog) {
        var nameInput by remember { mutableStateOf("") }
        var sizeInput by remember { mutableStateOf("240") }
        AlertDialog(
            onDismissRequest = { showCustomDialog = false },
            title = { Text("Download Any App") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Enter any app or game name to install it onto your Nova Ultra Home Screen in real time.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("App Name") },
                        placeholder = { Text("e.g., Snapchat, Blender Mobile, X") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("custom_app_name_input")
                    )
                    OutlinedTextField(
                        value = sizeInput,
                        onValueChange = { sizeInput = it.filter(Char::isDigit).take(5) },
                        label = { Text("Package Size (MB)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val sz = sizeInput.toIntOrNull()?.coerceIn(12, 24000) ?: 240
                        onDownloadCustom(nameInput, AppCategory.TOOLS, sz)
                        showCustomDialog = false
                    },
                    enabled = nameInput.isNotBlank()
                ) {
                    Text("Download Now")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun StoreAppRow(
    app: PhoneApp,
    onInstall: () -> Unit,
    onCancel: () -> Unit,
    onUninstall: () -> Unit,
    onOpen: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(
            modifier = Modifier
                .border(0.6.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                .padding(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PhoneAppIcon(app = app, size = 54.dp)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        app.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "${app.developer} • ${app.category.label}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = NovaAmber, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(2.dp))
                        Text("${app.rating}", style = MaterialTheme.typography.labelSmall)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "${formatAppSize(app.sizeMb)} • ${app.ramMb}MB RAM",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))
                when {
                    app.isDownloading -> {
                        OutlinedButton(
                            onClick = onCancel,
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text("Cancel")
                        }
                    }
                    app.isInstalled -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Button(
                                onClick = onOpen,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = NovaEmerald),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("store_open_${app.id}")
                            ) {
                                Text("Open", color = Color(0xFF042F1E))
                            }
                            IconButton(onClick = onUninstall, modifier = Modifier.testTag("store_uninstall_${app.id}")) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Uninstall ${app.name}", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                    else -> {
                        Button(
                            onClick = onInstall,
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("store_get_${app.id}")
                        ) {
                            Text("Get")
                        }
                    }
                }
            }

            if (!app.isDownloading) {
                val ctx = LocalContext.current
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = { ExternalIntents.openGooglePlayListing(ctx, app.playPackage, app.name) },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = "Open ${app.name} on Google Play",
                            tint = NovaSapphire,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "Open on Google Play",
                            style = MaterialTheme.typography.labelSmall,
                            color = NovaSapphire
                        )
                    }
                }
            }

            if (app.isDownloading) {
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { app.downloadProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = NovaSapphire,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
                Spacer(Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        text = if (app.downloadProgress < 0.88f) "Downloading over 5G…" else "Optimizing & Installing…",
                        style = MaterialTheme.typography.labelSmall,
                        color = NovaSapphire
                    )
                    Text(
                        text = "${(app.downloadProgress * 100).toInt()}% • %.0f Mbps".format(app.downloadSpeedMbps),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
