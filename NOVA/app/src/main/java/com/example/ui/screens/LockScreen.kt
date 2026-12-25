package com.example.ui.screens

import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorManager
import android.hardware.camera2.CameraManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.OsNotification
import com.example.model.PhoneApp
import com.example.model.SecurityState
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NovaAmber
import com.example.ui.theme.NovaEmerald
import com.example.ui.theme.NovaRose
import com.example.ui.theme.NovaSapphire
import com.example.util.ExternalIntents
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date

@Composable
fun FlagshipLockScreen(
    visible: Boolean,
    security: SecurityState,
    notifications: List<OsNotification>,
    flashlightOn: Boolean,
    onToggleFlashlight: () -> Unit,
    onOpenCamera: () -> Unit,
    onVerifyPin: (String) -> Boolean,
    onUnlocked: () -> Unit
) {
    val context = LocalContext.current
    val platformLocale = LocalLocale.current.platformLocale
    var now by remember { mutableStateOf(Date()) }
    var enteredPin by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }
    var showSos by remember { mutableStateOf(false) }

    LaunchedEffect(visible) {
        if (visible) {
            enteredPin = ""
            pinError = false
            while (true) {
                now = Date()
                delay(15_000L)
            }
        }
    }

    AnimatedVisibility(visible = visible, enter = fadeIn(), exit = fadeOut()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF040711), Color(0xFF0B1426), Color(0xFF04060D))))
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 24.dp, vertical = 20.dp)
                .testTag("flagship_lock_screen")
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        if (security.pinEnabled) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                        contentDescription = null,
                        tint = NovaSapphire,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        SimpleDateFormat("HH:mm", platformLocale).format(now),
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFamily = DisplayFontFamily,
                            fontSize = 68.sp,
                            color = Color.White
                        )
                    )
                    Text(
                        SimpleDateFormat("EEEE, MMMM d", platformLocale).format(now),
                        style = MaterialTheme.typography.titleMedium.copy(color = Color.White.copy(alpha = 0.78f))
                    )
                    Spacer(Modifier.height(16.dp))
                    notifications.take(2).forEach { n ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            shape = RoundedCornerShape(18.dp),
                            color = Color.White.copy(alpha = 0.10f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("${n.appName} • ${n.timeLabel}", style = MaterialTheme.typography.labelSmall, color = Color(n.accentHex))
                                Text(n.title, style = MaterialTheme.typography.titleSmall.copy(color = Color.White), maxLines = 1)
                                Text(n.body, style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.75f)), maxLines = 1)
                            }
                        }
                    }
                }

                if (security.pinEnabled) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            if (pinError) "Wrong PIN — try again" else "Enter 4-digit PIN to unlock",
                            color = if (pinError) NovaRose else Color.White.copy(alpha = 0.8f),
                            style = MaterialTheme.typography.labelLarge
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            repeat(4) { idx ->
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(if (idx < enteredPin.length) NovaSapphire else Color.White.copy(alpha = 0.25f))
                                )
                            }
                        }
                        val rows = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("SOS", "0", "DEL"))
                        rows.forEach { r ->
                            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                                r.forEach { key ->
                                    Box(
                                        modifier = Modifier
                                            .size(62.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = if (key == "SOS") 0.18f else 0.10f))
                                            .clickable {
                                                when (key) {
                                                    "SOS" -> showSos = true
                                                    "DEL" -> if (enteredPin.isNotEmpty()) {
                                                        enteredPin = enteredPin.dropLast(1)
                                                        pinError = false
                                                    }
                                                    else -> {
                                                        if (enteredPin.length < 4) {
                                                            enteredPin += key
                                                            pinError = false
                                                            if (enteredPin.length == 4) {
                                                                if (onVerifyPin(enteredPin)) {
                                                                    enteredPin = ""
                                                                    onUnlocked()
                                                                } else {
                                                                    pinError = true
                                                                    enteredPin = ""
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        when (key) {
                                            "DEL" -> Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = "Delete", tint = Color.White)
                                            "SOS" -> Text("SOS", color = NovaRose, fontWeight = FontWeight.Bold)
                                            else -> Text(key, color = Color.White, fontSize = 22.sp, fontFamily = MonoFontFamily)
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = onUnlocked,
                            shape = RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NovaSapphire, contentColor = Color(0xFF04101C)),
                            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("lock_screen_unlock_btn")
                        ) {
                            Icon(Icons.Rounded.LockOpen, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Tap to Unlock", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Bottom quick actions (Torch, Emergency SOS, Camera)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onToggleFlashlight,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(if (flashlightOn) NovaAmber else Color.White.copy(alpha = 0.14f))
                    ) {
                        Icon(
                            Icons.Rounded.FlashlightOn,
                            contentDescription = "Flashlight",
                            tint = if (flashlightOn) Color(0xFF04101C) else Color.White
                        )
                    }
                    OutlinedButton(onClick = { showSos = true }) {
                        Icon(Icons.Rounded.Emergency, contentDescription = null, tint = NovaRose, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Emergency SOS", color = NovaRose)
                    }
                    IconButton(
                        onClick = onOpenCamera,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = "Camera", tint = Color.White)
                    }
                }
            }
        }
    }

    if (showSos) {
        AlertDialog(
            onDismissRequest = { showSos = false },
            title = { Text("Emergency SOS") },
            text = { Text("Choose an emergency hotline to open directly in the real phone dialer:") },
            confirmButton = {
                Button(
                    onClick = {
                        showSos = false
                        ExternalIntents.openRealDialer(context, "999")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NovaRose, contentColor = Color.White)
                ) { Text("Call 999") }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = {
                        showSos = false
                        ExternalIntents.openRealDialer(context, "112")
                    }) { Text("Call 112") }
                    TextButton(onClick = { showSos = false }) { Text("Cancel") }
                }
            }
        )
    }
}

@Composable
fun SecurityWellbeingSectionContent(
    security: SecurityState,
    usageCounts: Map<String, Int>,
    apps: List<PhoneApp>,
    onSetPin: (String) -> Unit,
    onDisablePin: () -> Unit,
    onToggleAod: (Boolean) -> Unit,
    onLockNow: () -> Unit
) {
    val context = LocalContext.current
    var showPinDialog by remember { mutableStateOf(false) }

    val diagnostics = remember(context) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val pm = context.packageManager
        val hasFlash = runCatching {
            val cm = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
            cm?.cameraIdList?.isNotEmpty() == true
        }.getOrDefault(false)
        listOf(
            "Accelerometer" to (sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null),
            "Magnetometer (Compass)" to (sm?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD) != null),
            "Gyroscope" to (sm?.getDefaultSensor(Sensor.TYPE_GYROSCOPE) != null),
            "Step Counter" to (sm?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) != null),
            "NFC Hardware" to pm.hasSystemFeature(PackageManager.FEATURE_NFC),
            "Fingerprint / Biometrics" to pm.hasSystemFeature(PackageManager.FEATURE_FINGERPRINT),
            "Camera Flash / Torch" to hasFlash
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Security & Screen Lock Card
        Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Rounded.Security, contentDescription = null, tint = NovaSapphire)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Screen Lock & PIN", style = MaterialTheme.typography.titleMedium)
                        Text(
                            if (security.pinEnabled) "Protected with salted SHA-256 4-digit PIN" else "Swipe to unlock (no PIN set)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { showPinDialog = true }, modifier = Modifier.weight(1f)) {
                        Text(if (security.pinEnabled) "Change PIN" else "Set 4-Digit PIN")
                    }
                    if (security.pinEnabled) {
                        OutlinedButton(onClick = onDisablePin) { Text("Turn Off") }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Always-On Lock Clock", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = security.alwaysOnClock, onCheckedChange = onToggleAod)
                }
                OutlinedButton(onClick = onLockNow, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Test Lock Screen Now")
                }
            }
        }

        // Digital Wellbeing (Real In-App Opens)
        Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Digital Wellbeing • App Launches", style = MaterialTheme.typography.titleMedium)
                val topApps = usageCounts.entries.sortedByDescending { it.value }.take(5)
                if (topApps.isEmpty()) {
                    Text("Open apps to start tracking real session usage.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    topApps.forEach { (id, count) ->
                        val name = apps.find { it.id == id }?.name ?: id
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(name, style = MaterialTheme.typography.bodyMedium)
                            Text("$count opens", style = MaterialTheme.typography.labelLarge, color = NovaSapphire)
                        }
                    }
                }
            }
        }

        // Real Hardware Sensor & Feature Diagnostics
        Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Sensors, contentDescription = null, tint = NovaEmerald)
                    Text("Live Hardware Diagnostics", style = MaterialTheme.typography.titleMedium)
                }
                diagnostics.forEach { (label, available) ->
                    Row(
                        modifier = Modifier.fillMaxWidth().border(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(10.dp)).padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(label, style = MaterialTheme.typography.bodyMedium)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(
                                if (available) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                                contentDescription = null,
                                tint = if (available) NovaEmerald else NovaAmber,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                if (available) "Available" else "Not present",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (available) NovaEmerald else NovaAmber
                            )
                        }
                    }
                }
            }
        }
    }

    if (showPinDialog) {
        var newPin by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text("Set 4-Digit Lock PIN") },
            text = {
                OutlinedTextField(
                    value = newPin,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) newPin = it },
                    label = { Text("4-digit PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(enabled = newPin.length == 4, onClick = {
                    onSetPin(newPin)
                    showPinDialog = false
                }) { Text("Save PIN") }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false }) { Text("Cancel") }
            }
        )
    }
}
