package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.view.Display
import android.view.Surface
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.model.VoiceRecording
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NovaEmerald
import com.example.ui.theme.NovaRose
import com.example.ui.theme.NovaSapphire
import kotlinx.coroutines.delay
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

@Composable
fun CompassAndLevelScreen() {
    val context = LocalContext.current
    var tab by remember { mutableIntStateOf(0) }
    var azimuthDeg by remember { mutableFloatStateOf(0f) }
    var pitchDeg by remember { mutableFloatStateOf(0f) }
    var rollDeg by remember { mutableFloatStateOf(0f) }
    var fieldMicroTesla by remember { mutableFloatStateOf(0f) }
    var hasMag by remember { mutableStateOf(true) }
    var hasAccel by remember { mutableStateOf(true) }

    DisposableEffect(context) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val dm = context.getSystemService(DisplayManager::class.java)
        val accel = sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val mag = sm?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        hasAccel = accel != null
        hasMag = mag != null

        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        val rotMatrix = FloatArray(9)
        val remapped = FloatArray(9)
        val orient = FloatArray(3)
        var gotAccel = false
        var gotMag = false

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                event ?: return
                if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
                    System.arraycopy(event.values, 0, gravity, 0, 3)
                    gotAccel = true
                    val g = gravity
                    val norm = sqrt(g[0] * g[0] + g[1] * g[1] + g[2] * g[2]).coerceAtLeast(0.01f)
                    rollDeg = Math.toDegrees(kotlin.math.asin((g[0] / norm).coerceIn(-1f, 1f).toDouble())).toFloat()
                    pitchDeg = Math.toDegrees(kotlin.math.asin((g[1] / norm).coerceIn(-1f, 1f).toDouble())).toFloat()
                } else if (event.sensor.type == Sensor.TYPE_MAGNETIC_FIELD) {
                    System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                    gotMag = true
                    fieldMicroTesla = sqrt(
                        geomagnetic[0] * geomagnetic[0] +
                            geomagnetic[1] * geomagnetic[1] +
                            geomagnetic[2] * geomagnetic[2]
                    )
                }
                if (gotAccel && gotMag && SensorManager.getRotationMatrix(rotMatrix, null, gravity, geomagnetic)) {
                    val rotation = dm?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
                    val (axisX, axisY) = when (rotation) {
                        Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                        Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                        Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                        else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
                    }
                    SensorManager.remapCoordinateSystem(rotMatrix, axisX, axisY, remapped)
                    SensorManager.getOrientation(remapped, orient)
                    val deg = (Math.toDegrees(orient[0].toDouble()).toFloat() + 360f) % 360f
                    azimuthDeg = deg
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        if (accel != null) sm.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
        if (mag != null) sm.registerListener(listener, mag, SensorManager.SENSOR_DELAY_UI)
        onDispose { sm?.unregisterListener(listener) }
    }

    val cardinal = remember(azimuthDeg) {
        when (azimuthDeg.roundToInt()) {
            in 23..67 -> "NE"
            in 68..112 -> "E"
            in 113..157 -> "SE"
            in 158..202 -> "S"
            in 203..247 -> "SW"
            in 248..292 -> "W"
            in 293..337 -> "NW"
            else -> "N"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0A0F1D), Color(0xFF04070E))))
    ) {
        TabRow(selectedTabIndex = tab, containerColor = Color.Transparent, contentColor = NovaSapphire) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Compass") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Bubble Level") })
        }

        if (tab == 0) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "${azimuthDeg.roundToInt()}° $cardinal",
                        style = MaterialTheme.typography.displayLarge.copy(
                            color = Color.White,
                            fontFamily = MonoFontFamily
                        )
                    )
                    Text(
                        if (hasMag && hasAccel) "Live Sensor • %.1f µT".format(fieldMicroTesla)
                        else "Magnetometer sensor unavailable on this device",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (hasMag) NovaEmerald else Color(0xFFF59E0B)
                    )
                }

                Box(
                    modifier = Modifier.fillMaxWidth(0.78f).aspectRatio(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val r = size.minDimension * 0.44f
                        drawCircle(color = Color.White.copy(alpha = 0.08f), radius = r, center = Offset(cx, cy))
                        drawCircle(
                            color = Color.White.copy(alpha = 0.28f),
                            radius = r,
                            center = Offset(cx, cy),
                            style = Stroke(width = 3f)
                        )
                        // Fixed top indicator notch
                        drawLine(
                            color = NovaRose,
                            start = Offset(cx, cy - r - 18f),
                            end = Offset(cx, cy - r + 14f),
                            strokeWidth = 6f,
                            cap = StrokeCap.Round
                        )
                        rotate(degrees = -azimuthDeg, pivot = Offset(cx, cy)) {
                            for (deg in 0 until 360 step 15) {
                                val rad = Math.toRadians(deg.toDouble() - 90.0)
                                val inner = if (deg % 90 == 0) r * 0.78f else if (deg % 45 == 0) r * 0.84f else r * 0.90f
                                drawLine(
                                    color = if (deg == 0) NovaRose else Color.White.copy(alpha = if (deg % 90 == 0) 0.9f else 0.35f),
                                    start = Offset(cx + (cos(rad) * inner).toFloat(), cy + (sin(rad) * inner).toFloat()),
                                    end = Offset(cx + (cos(rad) * r * 0.96f).toFloat(), cy + (sin(rad) * r * 0.96f).toFloat()),
                                    strokeWidth = if (deg % 90 == 0) 5f else 2f
                                )
                            }
                            val northPath = Path().apply {
                                moveTo(cx, cy - r * 0.56f)
                                lineTo(cx - r * 0.11f, cy)
                                lineTo(cx + r * 0.11f, cy)
                                close()
                            }
                            val southPath = Path().apply {
                                moveTo(cx, cy + r * 0.56f)
                                lineTo(cx - r * 0.11f, cy)
                                lineTo(cx + r * 0.11f, cy)
                                close()
                            }
                            drawPath(northPath, color = NovaRose)
                            drawPath(southPath, color = Color.White.copy(alpha = 0.85f))
                        }
                        drawCircle(color = Color(0xFF0A0F1D), radius = 14f, center = Offset(cx, cy))
                        drawCircle(color = Color.White, radius = 6f, center = Offset(cx, cy))
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Text("N 0°", color = NovaRose, fontWeight = FontWeight.Bold)
                    Text("E 90°", color = Color.White.copy(alpha = 0.7f))
                    Text("S 180°", color = Color.White.copy(alpha = 0.7f))
                    Text("W 270°", color = Color.White.copy(alpha = 0.7f))
                }
            }
        } else {
            val isFlat = abs(pitchDeg) < 2.2f && abs(rollDeg) < 2.2f
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                Text(
                    if (isFlat) "LEVEL ✓" else "TILTED",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        color = if (isFlat) NovaEmerald else Color.White,
                        fontFamily = MonoFontFamily
                    )
                )
                Box(
                    modifier = Modifier.fillMaxWidth(0.72f).aspectRatio(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val r = size.minDimension * 0.44f
                        drawCircle(
                            color = if (isFlat) NovaEmerald.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.08f),
                            radius = r,
                            center = Offset(cx, cy)
                        )
                        drawCircle(color = Color.White.copy(alpha = 0.35f), radius = r, center = Offset(cx, cy), style = Stroke(3f))
                        drawCircle(color = Color.White.copy(alpha = 0.35f), radius = r * 0.25f, center = Offset(cx, cy), style = Stroke(2f))
                        drawLine(color = Color.White.copy(alpha = 0.2f), start = Offset(cx - r, cy), end = Offset(cx + r, cy), strokeWidth = 2f)
                        drawLine(color = Color.White.copy(alpha = 0.2f), start = Offset(cx, cy - r), end = Offset(cx, cy + r), strokeWidth = 2f)
                        val bx = (cx - (rollDeg / 45f) * (r * 0.7f)).coerceIn(cx - r * 0.75f, cx + r * 0.75f)
                        val by = (cy + (pitchDeg / 45f) * (r * 0.7f)).coerceIn(cy - r * 0.75f, cy + r * 0.75f)
                        drawCircle(
                            color = if (isFlat) NovaEmerald else NovaSapphire,
                            radius = r * 0.16f,
                            center = Offset(bx, by)
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("PITCH", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.6f))
                        Text("%.1f°".format(pitchDeg), style = MaterialTheme.typography.titleLarge.copy(color = Color.White, fontFamily = MonoFontFamily))
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("ROLL", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.6f))
                        Text("%.1f°".format(rollDeg), style = MaterialTheme.typography.titleLarge.copy(color = Color.White, fontFamily = MonoFontFamily))
                    }
                }
            }
        }
    }
}

@Composable
fun VoiceRecorderScreen(
    onRecordingStateChanged: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val dir = remember { File(context.filesDir, "recordings").apply { mkdirs() } }
    val recordings = remember { mutableStateListOf<VoiceRecording>() }
    var isRecording by remember { mutableStateOf(false) }
    var recordSec by remember { mutableIntStateOf(0) }
    var playingId by remember { mutableStateOf<String?>(null) }
    var statusText by remember { mutableStateOf("Tap mic to start real audio recording") }
    val waveBars = remember { mutableStateListOf<Float>().apply { repeat(28) { add(0.08f) } } }

    var recorderRef by remember { mutableStateOf<MediaRecorder?>(null) }
    var currentFileRef by remember { mutableStateOf<File?>(null) }
    var playerRef by remember { mutableStateOf<MediaPlayer?>(null) }

    fun reloadList() {
        val files = dir.listFiles()?.filter { it.extension == "m4a" }?.sortedByDescending { it.lastModified() }.orEmpty()
        recordings.clear()
        files.forEach { f ->
            recordings.add(
                VoiceRecording(
                    id = f.name,
                    title = f.nameWithoutExtension,
                    filePath = f.absolutePath,
                    durationSec = (f.length() / 4000L).toInt().coerceAtLeast(1),
                    timestamp = f.lastModified()
                )
            )
        }
    }

    LaunchedEffect(Unit) { reloadList() }

    fun stopPlayback() {
        runCatching { playerRef?.stop() }
        runCatching { playerRef?.release() }
        playerRef = null
        playingId = null
    }

    fun stopRecording() {
        if (!isRecording) return
        val savedFile = currentFileRef
        runCatching { recorderRef?.stop() }
        runCatching { recorderRef?.release() }
        recorderRef = null
        currentFileRef = null
        isRecording = false
        onRecordingStateChanged(false)
        statusText = if (savedFile != null && savedFile.exists() && savedFile.length() > 0) {
            "Saved ${savedFile.name}"
        } else "Recording cancelled"
        recordSec = 0
        reloadList()
    }

    fun startRecording() {
        stopPlayback()
        val fileName = "Memo_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())}.m4a"
        val outFile = File(dir, fileName)
        val created = runCatching {
            val rec = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            rec.setAudioSource(MediaRecorder.AudioSource.MIC)
            rec.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            rec.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            rec.setAudioEncodingBitRate(64_000)
            rec.setAudioSamplingRate(22_050)
            rec.setOutputFile(outFile.absolutePath)
            rec.prepare()
            rec.start()
            rec
        }
        created.onSuccess { rec ->
            recorderRef = rec
            currentFileRef = outFile
            isRecording = true
            recordSec = 0
            statusText = "Recording live microphone…"
            onRecordingStateChanged(true)
        }.onFailure {
            statusText = "Microphone unavailable on this device"
        }
    }

    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startRecording()
        else statusText = "Microphone permission denied"
    }

    LaunchedEffect(isRecording) {
        var ticks = 0
        while (isRecording) {
            delay(120L)
            ticks++
            if (ticks % 8 == 0) recordSec++
            val amp = runCatching { (recorderRef?.maxAmplitude ?: 0) / 32767f }.getOrDefault(0f)
            waveBars.removeAt(0)
            waveBars.add(amp.coerceIn(0.06f, 1f))
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            stopRecording()
            stopPlayback()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column {
            Text("Voice Recorder", style = MaterialTheme.typography.headlineLarge)
            Text(statusText, style = MaterialTheme.typography.labelSmall, color = if (isRecording) NovaRose else MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    "%02d:%02d".format(Locale.US, recordSec / 60, recordSec % 60),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = MonoFontFamily,
                        color = if (isRecording) NovaRose else MaterialTheme.colorScheme.onSurface,
                        fontSize = 44.sp
                    )
                )
                Canvas(modifier = Modifier.fillMaxWidth().height(54.dp)) {
                    val count = waveBars.size
                    val barW = size.width / (count * 1.6f)
                    val gap = (size.width - barW * count) / (count - 1).coerceAtLeast(1)
                    waveBars.forEachIndexed { idx, v ->
                        val h = (size.height * (if (isRecording) v else 0.1f)).coerceAtLeast(6f)
                        val x = idx * (barW + gap)
                        val y = (size.height - h) / 2f
                        drawRoundRect(
                            color = if (isRecording) NovaRose else NovaSapphire.copy(alpha = 0.45f),
                            topLeft = Offset(x, y),
                            size = Size(barW, h),
                            cornerRadius = CornerRadius(barW, barW)
                        )
                    }
                }
                Button(
                    onClick = {
                        if (isRecording) stopRecording()
                        else {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) startRecording()
                            else permLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isRecording) MaterialTheme.colorScheme.error else NovaRose,
                        contentColor = Color.White
                    ),
                    shape = CircleShape,
                    modifier = Modifier.size(68.dp).testTag("recorder_toggle_btn")
                ) {
                    Icon(
                        if (isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                        contentDescription = if (isRecording) "Stop recording" else "Start recording",
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
        }

        Text("Saved Recordings (${recordings.size})", style = MaterialTheme.typography.titleMedium)

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (recordings.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer
                    ) {
                        Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.width(10.dp))
                            Text("No voice memos yet", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            } else {
                items(recordings, key = { it.id }) { rec ->
                    val isPlaying = playingId == rec.id
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    if (isPlaying) {
                                        stopPlayback()
                                    } else {
                                        stopPlayback()
                                        runCatching {
                                            MediaPlayer().apply {
                                                setDataSource(rec.filePath)
                                                prepare()
                                                setOnCompletionListener { stopPlayback() }
                                                start()
                                                playerRef = this
                                                playingId = rec.id
                                            }
                                        }.onFailure {
                                            statusText = "Could not play recording"
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isPlaying) "Pause" else "Play",
                                    tint = NovaSapphire
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rec.title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                Text(
                                    SimpleDateFormat("MMM d • HH:mm", Locale.US).format(Date(rec.timestamp)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = {
                                    if (isPlaying) stopPlayback()
                                    File(rec.filePath).delete()
                                    reloadList()
                                }
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete recording", tint = NovaRose)
                            }
                        }
                    }
                }
            }
        }
    }
}
