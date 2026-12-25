package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.CallMade
import androidx.compose.material.icons.automirrored.rounded.CallMissed
import androidx.compose.material.icons.automirrored.rounded.CallReceived
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.FlipCameraAndroid
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PhoneForwarded
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.CallRecord
import com.example.model.GalleryShot
import com.example.model.MessageThread
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NovaAmber
import com.example.ui.theme.NovaCoral
import com.example.ui.theme.NovaEmerald
import com.example.ui.theme.NovaSapphire
import com.example.util.ExternalIntents
import kotlinx.coroutines.delay
import java.io.File
import java.io.FileOutputStream

@Composable
fun PhoneDialerScreen(
    calls: List<CallRecord>,
    onCallPlaced: (String, String) -> Unit
) {
    val context = LocalContext.current
    var tab by remember { mutableIntStateOf(0) }
    var number by remember { mutableStateOf("") }
    var activeCallNumber by remember { mutableStateOf<String?>(null) }
    var callSeconds by remember { mutableIntStateOf(0) }
    var muted by remember { mutableStateOf(false) }
    var speaker by remember { mutableStateOf(false) }

    LaunchedEffect(activeCallNumber) {
        callSeconds = 0
        while (activeCallNumber != null) {
            delay(1000L)
            callSeconds++
        }
    }

    if (activeCallNumber != null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF0A192F), Color(0xFF05070D))))
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.height(36.dp))
                Text("5G HD VoLTE CALL", style = MaterialTheme.typography.labelSmall.copy(color = NovaEmerald))
                Spacer(Modifier.height(10.dp))
                Text(
                    activeCallNumber ?: "",
                    style = MaterialTheme.typography.headlineLarge.copy(color = Color.White, fontFamily = MonoFontFamily)
                )
                Spacer(Modifier.height(6.dp))
                val m = callSeconds / 60
                val s = callSeconds % 60
                Text(
                    "%02d:%02d".format(m, s),
                    style = MaterialTheme.typography.titleLarge.copy(color = Color.White.copy(alpha = 0.75f))
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    Surface(
                        modifier = Modifier.size(64.dp).clickable { muted = !muted },
                        shape = CircleShape,
                        color = if (muted) NovaSapphire else Color.White.copy(alpha = 0.14f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.MicOff, contentDescription = "Mute", tint = Color.White)
                        }
                    }
                    Surface(
                        modifier = Modifier.size(64.dp).clickable { speaker = !speaker },
                        shape = CircleShape,
                        color = if (speaker) NovaSapphire else Color.White.copy(alpha = 0.14f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.VolumeUp, contentDescription = "Speaker", tint = Color.White)
                        }
                    }
                }
                Spacer(Modifier.height(32.dp))
                Surface(
                    modifier = Modifier.size(72.dp).clickable { activeCallNumber = null },
                    shape = CircleShape,
                    color = NovaCoral
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.CallEnd, contentDescription = "End call", tint = Color.White, modifier = Modifier.size(32.dp))
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Keypad") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Recents") })
        }

        if (tab == 0) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = number.ifEmpty { "Enter number" },
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontFamily = MonoFontFamily,
                            color = if (number.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (number.isNotEmpty()) {
                        IconButton(onClick = { number = number.dropLast(1) }) {
                            Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = "Delete digit")
                        }
                    }
                }

                val rows = listOf(
                    listOf("1" to "", "2" to "ABC", "3" to "DEF"),
                    listOf("4" to "GHI", "5" to "JKL", "6" to "MNO"),
                    listOf("7" to "PQRS", "8" to "TUV", "9" to "WXYZ"),
                    listOf("*" to "", "0" to "+", "#" to "")
                )
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    rows.forEach { r ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            r.forEach { (d, sub) ->
                                Surface(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(CircleShape)
                                        .clickable { number += d },
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(d, style = MaterialTheme.typography.headlineMedium.copy(fontFamily = MonoFontFamily))
                                        if (sub.isNotEmpty()) {
                                            Text(sub, style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { ExternalIntents.openRealDialer(context, number) },
                        enabled = number.isNotBlank(),
                        shape = RoundedCornerShape(18.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Icon(Icons.Rounded.PhoneForwarded, contentDescription = "Real SIM Call", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Real SIM")
                    }
                    Surface(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .clickable(enabled = number.isNotBlank()) {
                                onCallPlaced(number, "Dialed Number")
                                activeCallNumber = number
                            },
                        shape = CircleShape,
                        color = if (number.isNotBlank()) NovaEmerald else MaterialTheme.colorScheme.surfaceContainerHighest
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Call, contentDescription = "Call", tint = Color.White, modifier = Modifier.size(30.dp))
                        }
                    }
                    OutlinedButton(
                        onClick = { ExternalIntents.openRealSms(context, number) },
                        enabled = number.isNotBlank(),
                        shape = RoundedCornerShape(18.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Icon(Icons.Rounded.Sms, contentDescription = "Send Real SMS", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("SMS")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(calls, key = { it.id }) { rec ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onCallPlaced(rec.number, rec.name)
                                activeCallNumber = rec.name
                            },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val icon = when (rec.type) {
                                "incoming" -> Icons.AutoMirrored.Rounded.CallReceived
                                "missed" -> Icons.AutoMirrored.Rounded.CallMissed
                                else -> Icons.AutoMirrored.Rounded.CallMade
                            }
                            val tint = when (rec.type) {
                                "missed" -> NovaCoral
                                "incoming" -> NovaEmerald
                                else -> NovaSapphire
                            }
                            Icon(icon, contentDescription = rec.type, tint = tint)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rec.name, style = MaterialTheme.typography.titleMedium)
                                Text(rec.number, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(rec.timeLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            IconButton(onClick = { ExternalIntents.openRealDialer(context, rec.number) }) {
                                Icon(Icons.Rounded.Call, contentDescription = "Dial real number", tint = NovaEmerald)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MessagesScreen(
    threads: List<MessageThread>,
    onSendMessage: (String, String) -> Unit
) {
    val context = LocalContext.current
    var openThreadId by remember { mutableStateOf<String?>(null) }
    var showNewSmsDialog by remember { mutableStateOf(false) }
    val activeThread = threads.find { it.id == openThreadId }

    if (activeThread != null) {
        var draft by remember { mutableStateOf("") }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { openThreadId = null }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to messages")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(activeThread.contactName, style = MaterialTheme.typography.titleMedium)
                        Text(activeThread.contactNumber, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { ExternalIntents.openRealDialer(context, activeThread.contactNumber) }) {
                        Icon(Icons.Rounded.Call, contentDescription = "Call real number", tint = NovaEmerald)
                    }
                    IconButton(onClick = { ExternalIntents.openRealSms(context, activeThread.contactNumber, draft) }) {
                        Icon(Icons.Rounded.Sms, contentDescription = "Send real SMS", tint = NovaSapphire)
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(activeThread.messages, key = { it.id }) { msg ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.fromMe) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (msg.fromMe) NovaSapphire else MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                Text(
                                    msg.text,
                                    color = if (msg.fromMe) Color(0xFF06101B) else MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    msg.timeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (msg.fromMe) Color(0xFF0B253A) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Text message…") },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        onSendMessage(activeThread.id, draft)
                        draft = ""
                    },
                    enabled = draft.isNotBlank()
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = NovaSapphire)
                }
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Messages", style = MaterialTheme.typography.headlineLarge)
                Text("RCS & Real SMS Ready", style = MaterialTheme.typography.labelSmall, color = NovaEmerald)
            }
            Button(
                onClick = { showNewSmsDialog = true },
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Rounded.Sms, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Real SMS")
            }
        }
        Spacer(Modifier.height(14.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(threads, key = { it.id }) { t ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { openThreadId = t.id },
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(Color(t.accentHex)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                t.contactName.take(1).uppercase(),
                                style = MaterialTheme.typography.titleLarge.copy(color = Color.White)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(t.contactName, style = MaterialTheme.typography.titleMedium)
                            Text(
                                t.messages.lastOrNull()?.text.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (t.unread > 0) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(NovaSapphire),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${t.unread}", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF06080E)))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewSmsDialog) {
        var phoneInput by remember { mutableStateOf("") }
        var bodyInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewSmsDialog = false },
            title = { Text("Send Real SMS") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { phoneInput = it },
                        label = { Text("Phone Number") },
                        placeholder = { Text("+880 17XX-XXXXXX") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = bodyInput,
                        onValueChange = { bodyInput = it },
                        label = { Text("Message") },
                        minLines = 2
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        ExternalIntents.openRealSms(context, phoneInput, bodyInput)
                        showNewSmsDialog = false
                    },
                    enabled = phoneInput.isNotBlank()
                ) { Text("Open SMS") }
            },
            dismissButton = {
                TextButton(onClick = { showNewSmsDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun CameraScreen(
    onCapture: (String, String) -> Unit,
    onRealPhotoCaptured: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val modes = listOf("NIGHT", "PORTRAIT", "PHOTO", "VIDEO", "200MP")
    val zooms = listOf("0.5x", "1x", "3x", "10x")
    var selectedMode by remember { mutableStateOf("PHOTO") }
    var selectedZoom by remember { mutableStateOf("1x") }
    var flashOn by remember { mutableStateOf(false) }
    var frontCam by remember { mutableStateOf(false) }
    var shutterFlash by remember { mutableStateOf(false) }

    val realCameraLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            runCatching {
                val file = File(context.cacheDir, "cam_${System.currentTimeMillis()}.jpg")
                FileOutputStream(file).use { out ->
                    bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 92, out)
                }
                onRealPhotoCaptured(android.net.Uri.fromFile(file).toString())
            }
        }
    }

    LaunchedEffect(shutterFlash) {
        if (shutterFlash) {
            delay(140L)
            shutterFlash = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { flashOn = !flashOn }) {
                    Icon(
                        if (flashOn) Icons.Rounded.FlashOn else Icons.Rounded.FlashOff,
                        contentDescription = "Flash",
                        tint = if (flashOn) NovaAmber else Color.White
                    )
                }
                Text(
                    text = if (frontCam) "50MP SELFIE" else "200MP LEICA-CLASS OPTICS",
                    style = MaterialTheme.typography.labelSmall.copy(color = NovaSapphire)
                )
                IconButton(onClick = { frontCam = !frontCam }) {
                    Icon(Icons.Rounded.FlipCameraAndroid, contentDescription = "Switch camera", tint = Color.White)
                }
            }

            // Viewfinder
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 12.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        Brush.radialGradient(
                            if (frontCam) listOf(Color(0xFF1E293B), Color(0xFF090D16))
                            else listOf(Color(0xFF0F2942), Color(0xFF06080E))
                        )
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(28.dp)),
                contentAlignment = Alignment.Center
            ) {
                // Rule of thirds reticle
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .border(1.2.dp, NovaAmber.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                )
                Column(
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.Black.copy(alpha = 0.5f))
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        zooms.forEach { z ->
                            val active = z == selectedZoom
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (active) NovaAmber else Color.Transparent)
                                    .clickable { selectedZoom = z }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    z,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (active) Color.Black else Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }
                }
                androidx.compose.animation.AnimatedVisibility(
                    visible = shutterFlash,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Box(Modifier.fillMaxSize().background(Color.White.copy(alpha = 0.85f)))
                }
            }

            // Bottom shutter & mode strip
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    modes.forEach { m ->
                        val active = m == selectedMode
                        Text(
                            m,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (active) NovaAmber else Color.White.copy(alpha = 0.65f),
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                            ),
                            modifier = Modifier.clickable { selectedMode = m }.padding(vertical = 4.dp)
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { runCatching { realCameraLauncher.launch(null) } },
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Rounded.PhotoCamera, contentDescription = "Open Real Camera", tint = NovaSapphire, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Real Cam", color = Color.White)
                    }
                    Box(
                        modifier = Modifier
                            .size(74.dp)
                            .clip(CircleShape)
                            .border(4.dp, Color.White, CircleShape)
                            .padding(6.dp)
                            .clip(CircleShape)
                            .background(if (selectedMode == "VIDEO") NovaCoral else Color.White)
                            .clickable {
                                shutterFlash = true
                                onCapture(selectedMode, selectedZoom)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.CameraAlt,
                            contentDescription = "Capture",
                            tint = if (selectedMode == "VIDEO") Color.White else Color.Black,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(Modifier.width(68.dp))
                }
            }
        }
    }
}

@Composable
fun GalleryScreen(
    shots: List<GalleryShot>,
    onImportPhoto: (String) -> Unit = {}
) {
    var previewShot by remember { mutableStateOf<GalleryShot?>(null) }
    val picker = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onImportPhoto(uri.toString())
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Gallery", style = MaterialTheme.typography.headlineLarge)
                Text("${shots.size} photos stored on UFS 4.1", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Button(
                onClick = {
                    picker.launch(
                        androidx.activity.result.PickVisualMediaRequest(
                            androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly
                        )
                    )
                },
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Import")
            }
        }
        Spacer(Modifier.height(14.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(shots, key = { it.id }) { shot ->
                Box(
                    modifier = Modifier
                        .aspectRatio(0.82f)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { previewShot = shot }
                ) {
                    when {
                        shot.externalUri != null -> {
                            AsyncImage(
                                model = shot.externalUri,
                                contentDescription = shot.label,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        shot.drawableRes != null -> {
                            val p = if (LocalInspectionMode.current) painterResource(shot.drawableRes) else null
                            AsyncImage(
                                model = shot.drawableRes,
                                contentDescription = shot.label,
                                placeholder = p,
                                error = p,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        else -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(shot.paletteStartHex), Color(shot.paletteEndHex))
                                        )
                                    )
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.55f))
                            .padding(10.dp)
                    ) {
                        Column {
                            Text(shot.label, style = MaterialTheme.typography.labelLarge.copy(color = Color.White), maxLines = 1)
                            Text("${shot.mode} • ${shot.zoom}", style = MaterialTheme.typography.labelSmall.copy(color = NovaSapphire))
                        }
                    }
                }
            }
        }
    }

    previewShot?.let { shot ->
        AlertDialog(
            onDismissRequest = { previewShot = null },
            title = { Text(shot.label) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.05f)
                            .clip(RoundedCornerShape(16.dp))
                    ) {
                        when {
                            shot.externalUri != null -> {
                                AsyncImage(
                                    model = shot.externalUri,
                                    contentDescription = shot.label,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            shot.drawableRes != null -> {
                                val p = if (LocalInspectionMode.current) painterResource(shot.drawableRes) else null
                                AsyncImage(
                                    model = shot.drawableRes,
                                    contentDescription = shot.label,
                                    placeholder = p,
                                    error = p,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            else -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.linearGradient(
                                                listOf(Color(shot.paletteStartHex), Color(shot.paletteEndHex))
                                            )
                                        )
                                )
                            }
                        }
                    }
                    Text("Mode: ${shot.mode}\nOptical Zoom: ${shot.zoom}\nStorage: 512 GB UFS 4.1")
                }
            },
            confirmButton = {
                TextButton(onClick = { previewShot = null }) { Text("Close") }
            }
        )
    }
}
