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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppCategory
import com.example.model.BenchmarkResult
import com.example.model.HardwareTelemetry
import com.example.model.NoteItem
import com.example.model.PerformanceMode
import com.example.model.PhoneApp
import com.example.model.SystemSettings
import com.example.ui.components.PhoneAppIcon
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NovaAmber
import com.example.ui.theme.NovaEmerald
import com.example.ui.theme.NovaIndigo
import com.example.ui.theme.NovaSapphire
import com.example.ui.viewmodel.formatAppSize
import com.example.ui.viewmodel.formatComma
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date

@Composable
fun PerfMonitorScreen(
    telemetry: HardwareTelemetry,
    settings: SystemSettings,
    benchmark: BenchmarkResult,
    storageUsedGb: Float,
    onBoostRam: () -> Unit,
    onRunBenchmark: () -> Unit,
    onChangeMode: (PerformanceMode) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Turbo Lab", style = MaterialTheme.typography.headlineLarge)
            Text(
                "Snapdragon 8 Elite Gen 5 • 3nm Octa-Core • 4.60 GHz",
                style = MaterialTheme.typography.labelSmall,
                color = NovaSapphire
            )
        }

        // Benchmark Hero Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF0C2440), Color(0xFF1A1740))
                            )
                        )
                        .padding(18.dp)
                ) {
                    Text(
                        "FLAGSHIP BENCHMARK SCORE",
                        style = MaterialTheme.typography.labelSmall.copy(color = NovaSapphire)
                    )
                    Text(
                        text = formatComma(benchmark.totalScore),
                        style = MaterialTheme.typography.displayMedium.copy(
                            color = Color.White,
                            fontFamily = MonoFontFamily
                        )
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        BenchMini("CPU", benchmark.cpuScore)
                        BenchMini("GPU", benchmark.gpuScore)
                        BenchMini("MEM", benchmark.memScore)
                        BenchMini("UX", benchmark.uxScore)
                    }
                    Spacer(Modifier.height(14.dp))
                    if (benchmark.isRunning) {
                        LinearProgressIndicator(
                            progress = { benchmark.progress },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = NovaEmerald,
                            trackColor = Color.White.copy(alpha = 0.16f)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(benchmark.stageLabel, style = MaterialTheme.typography.labelSmall.copy(color = NovaEmerald))
                    } else {
                        Button(
                            onClick = onRunBenchmark,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NovaSapphire, contentColor = Color(0xFF06080E)),
                            modifier = Modifier.fillMaxWidth().testTag("run_benchmark_btn")
                        ) {
                            Icon(Icons.Rounded.Speed, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Run Full Benchmark")
                        }
                    }
                }
            }
        }

        // Performance Mode Selector
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PerformanceMode.entries.forEach { mode ->
                    val selected = settings.performanceMode == mode
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onChangeMode(mode) },
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) NovaIndigo else MaterialTheme.colorScheme.surfaceContainer
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                mode.label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // 8-Core Frequency Bars
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("8-Core Clock Telemetry", style = MaterialTheme.typography.titleMedium)
                        Text("${telemetry.tempCelsius}°C", style = MaterialTheme.typography.labelLarge, color = NovaAmber)
                    }
                    Spacer(Modifier.height(10.dp))
                    telemetry.coreFreqGhz.forEachIndexed { idx, freq ->
                        val maxF = if (idx < 2) 4.6f else 3.62f
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                if (idx < 2) "P$idx" else "C$idx",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.width(26.dp)
                            )
                            LinearProgressIndicator(
                                progress = { (freq / maxF).coerceIn(0.1f, 1f) },
                                modifier = Modifier.weight(1f).height(7.dp).clip(RoundedCornerShape(4.dp)),
                                color = if (idx < 2) NovaSapphire else NovaIndigo,
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "%.2f GHz".format(freq),
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.width(56.dp),
                                textAlign = TextAlign.End
                            )
                        }
                    }
                }
            }
        }

        // RAM & Storage Live Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("12 GB LPDDR5X RAM", style = MaterialTheme.typography.titleMedium)
                        TextButton(onClick = onBoostRam) {
                            Icon(Icons.Rounded.CleaningServices, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Boost")
                        }
                    }
                    LinearProgressIndicator(
                        progress = { (telemetry.usedRamGb / 12f).coerceIn(0.05f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(5.dp)),
                        color = NovaSapphire,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "%.1f GB used • %.1f GB free (+%d GB RAM Expansion)".format(
                            telemetry.usedRamGb,
                            telemetry.freeRamMb / 1024f,
                            settings.ramExpansionGb
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(14.dp))
                    Text("512 GB UFS 4.1 Storage", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { (storageUsedGb / 512f).coerceIn(0.04f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(5.dp)),
                        color = NovaEmerald,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "%.1f GB used • %.1f GB available".format(storageUsedGb, (512f - storageUsedGb).coerceAtLeast(0f)),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun BenchMini(label: String, score: Int) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.6f)))
        Text(formatComma(score), style = MaterialTheme.typography.labelLarge.copy(color = Color.White, fontFamily = MonoFontFamily))
    }
}

@Composable
fun FilesManagerScreen(
    apps: List<PhoneApp>,
    telemetry: HardwareTelemetry,
    storageUsedGb: Float,
    onCleanCache: () -> Unit
) {
    val installedGb = remember(apps) { apps.filter { it.isInstalled }.sumOf { it.sizeMb } / 1024f }
    val folders = listOf(
        Triple("System OS & Kernel", "%.1f GB".format(telemetry.systemStorageGb), NovaIndigo),
        Triple("Installed Apps & Games", "%.1f GB (%d apps)".format(installedGb, apps.count { it.isInstalled }), NovaSapphire),
        Triple("DCIM / Media / Photos", "%.1f GB".format(telemetry.mediaStorageGb), NovaEmerald),
        Triple("Temporary App Cache", "%.1f GB".format(telemetry.cacheStorageGb), NovaAmber)
    )
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Files", style = MaterialTheme.typography.headlineLarge)
            Text("Internal Storage • 512 GB UFS 4.1", style = MaterialTheme.typography.labelSmall, color = NovaSapphire)
        }
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("%.1f GB Used".format(storageUsedGb), style = MaterialTheme.typography.titleLarge)
                        Text("%.1f GB Free".format((512f - storageUsedGb).coerceAtLeast(0f)), style = MaterialTheme.typography.titleMedium, color = NovaEmerald)
                    }
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { (storageUsedGb / 512f).coerceIn(0.03f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                        color = NovaSapphire,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = onCleanCache, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Rounded.CleaningServices, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Clean Junk Cache (%.1f GB)".format(telemetry.cacheStorageGb))
                    }
                }
            }
        }
        items(folders) { (name, sz, color) ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Folder, contentDescription = name, tint = color, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    Text(sz, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun CalculatorScreen() {
    var display by remember { mutableStateOf("0") }
    var firstOp by remember { mutableStateOf<Double?>(null) }
    var pendingOp by remember { mutableStateOf<String?>(null) }
    var resetNext by remember { mutableStateOf(false) }

    fun press(key: String) {
        when (key) {
            "C" -> { display = "0"; firstOp = null; pendingOp = null; resetNext = false }
            "⌫" -> { display = if (display.length > 1) display.dropLast(1) else "0" }
            "+", "−", "×", "÷" -> {
                firstOp = display.toDoubleOrNull()
                pendingOp = key
                resetNext = true
            }
            "=" -> {
                val a = firstOp
                val b = display.toDoubleOrNull()
                val op = pendingOp
                if (a != null && b != null && op != null) {
                    val res = when (op) {
                        "+" -> a + b
                        "−" -> a - b
                        "×" -> a * b
                        "÷" -> if (b != 0.0) a / b else Double.NaN
                        else -> b
                    }
                    display = if (res.isNaN()) "Error" else if (res % 1.0 == 0.0) res.toLong().toString() else "%.4f".format(res).trimEnd('0').trimEnd('.')
                }
                firstOp = null; pendingOp = null; resetNext = true
            }
            else -> {
                if (resetNext || display == "0" || display == "Error") {
                    display = if (key == ".") "0." else key
                    resetNext = false
                } else if (key != "." || !display.contains(".")) {
                    display += key
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(
            text = if (firstOp != null && pendingOp != null) "$firstOp $pendingOp" else "",
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
            color = NovaSapphire,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.End
        )
        Text(
            text = display,
            style = MaterialTheme.typography.displayLarge.copy(fontFamily = MonoFontFamily),
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            textAlign = TextAlign.End,
            maxLines = 1
        )
        val keys = listOf(
            listOf("C", "⌫", "÷", "×"),
            listOf("7", "8", "9", "−"),
            listOf("4", "5", "6", "+"),
            listOf("1", "2", "3", "="),
            listOf("0", ".")
        )
        keys.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { k ->
                    val isOp = k in listOf("+", "−", "×", "÷", "=")
                    val bg = when {
                        k == "=" -> NovaSapphire
                        isOp -> MaterialTheme.colorScheme.secondaryContainer
                        k in listOf("C", "⌫") -> MaterialTheme.colorScheme.surfaceContainerHighest
                        else -> MaterialTheme.colorScheme.surfaceContainer
                    }
                    val fg = if (k == "=") Color(0xFF06080E) else MaterialTheme.colorScheme.onSurface
                    Surface(
                        modifier = Modifier
                            .weight(if (k == "0") 2f else 1f)
                            .height(66.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { press(k) },
                        shape = RoundedCornerShape(20.dp),
                        color = bg
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(k, style = MaterialTheme.typography.headlineMedium.copy(color = fg, fontFamily = MonoFontFamily))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ClockScreen() {
    var tab by remember { mutableIntStateOf(0) }
    var now by remember { mutableStateOf(Date()) }
    var swRunning by remember { mutableStateOf(false) }
    var swMs by remember { mutableLongStateOf(0L) }
    var timerSec by remember { mutableIntStateOf(60) }
    var timerRunning by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            delay(1000L)
        }
    }
    LaunchedEffect(swRunning) {
        while (swRunning) {
            delay(50L)
            swMs += 50L
        }
    }
    LaunchedEffect(timerRunning) {
        while (timerRunning && timerSec > 0) {
            delay(1000L)
            timerSec--
            if (timerSec == 0) timerRunning = false
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Clock") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Stopwatch") })
            Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("Timer") })
        }
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            when (tab) {
                0 -> {
                    val platformLocale = LocalLocale.current.platformLocale
                    val clockText = remember(now, platformLocale) {
                        SimpleDateFormat("HH:mm:ss", platformLocale).format(now)
                    }
                    val dateLabel = remember(now, platformLocale) {
                        SimpleDateFormat("EEEE, MMMM d, yyyy", platformLocale).format(now)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            clockText,
                            style = MaterialTheme.typography.displayLarge.copy(fontFamily = MonoFontFamily, fontSize = 46.sp)
                        )
                        Text(
                            dateLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                1 -> Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    val secs = (swMs / 1000) % 60
                    val mins = (swMs / 60000)
                    val tenths = (swMs % 1000) / 10
                    Text(
                        "%02d:%02d.%02d".format(mins, secs, tenths),
                        style = MaterialTheme.typography.displayLarge.copy(fontFamily = MonoFontFamily, fontSize = 42.sp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(onClick = { swRunning = !swRunning }) {
                            Icon(if (swRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(if (swRunning) "Pause" else "Start")
                        }
                        OutlinedButton(onClick = { swRunning = false; swMs = 0L }) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Reset")
                        }
                    }
                }
                else -> Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    val m = timerSec / 60
                    val s = timerSec % 60
                    Text(
                        "%02d:%02d".format(m, s),
                        style = MaterialTheme.typography.displayLarge.copy(fontFamily = MonoFontFamily, fontSize = 48.sp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(30, 60, 180, 300).forEach { preset ->
                            OutlinedButton(onClick = { timerRunning = false; timerSec = preset }) {
                                Text("${if (preset < 60) "${preset}s" else "${preset / 60}m"}")
                            }
                        }
                    }
                    Button(onClick = { if (timerSec > 0) timerRunning = !timerRunning }) {
                        Text(if (timerRunning) "Pause Timer" else "Start Timer")
                    }
                }
            }
        }
    }
}

@Composable
fun NotesScreen(
    notes: List<NoteItem>,
    onAddNote: (String, String) -> Unit,
    onTogglePin: (String) -> Unit,
    onDeleteNote: (String) -> Unit
) {
    var showAdd by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("Notes", style = MaterialTheme.typography.headlineLarge)
                Text("${notes.size} saved locally", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Button(onClick = { showAdd = true }, shape = RoundedCornerShape(14.dp)) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("New")
            }
        }
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(notes, key = { it.id }) { n ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(n.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            IconButton(onClick = { onTogglePin(n.id) }) {
                                Icon(
                                    Icons.Rounded.PushPin,
                                    contentDescription = "Pin note",
                                    tint = if (n.pinned) NovaAmber else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onDeleteNote(n.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete note", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                        Text(n.content, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }

    if (showAdd) {
        var title by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("New Note") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true)
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Write note…") }, minLines = 3)
                }
            },
            confirmButton = {
                Button(onClick = { onAddNote(title, body); showAdd = false }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAdd = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun BrowserScreen() {
    var url by remember { mutableStateOf("https://nova-ultra.os/welcome") }
    var activePage by remember { mutableStateOf("Nova Ultra OS Hub") }
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(16.dp)) {
        OutlinedTextField(
            value = url,
            onValueChange = { url = it },
            leadingIcon = { Icon(Icons.Rounded.Language, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("News", "Specs", "AI Hub").forEach { site ->
                OutlinedButton(onClick = {
                    url = "https://nova-ultra.os/${site.lowercase().replace(" ", "")}"
                    activePage = "Nova $site"
                }) { Text(site) }
            }
        }
        Spacer(Modifier.height(18.dp))
        Surface(
            modifier = Modifier.fillMaxWidth().weight(1f),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainer
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(activePage, style = MaterialTheme.typography.headlineMedium)
                Text("Hardware Accelerated 120Hz Engine • Private DNS Enabled", style = MaterialTheme.typography.labelSmall, color = NovaEmerald)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Nova Browser delivers instant page rendering backed by 12 GB LPDDR5X cache and Snapdragon 8 Elite Gen 5 multi-threaded JavaScript execution.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun WeatherScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0C4A6E), Color(0xFF091426))))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Dhaka", style = MaterialTheme.typography.headlineLarge.copy(color = Color.White))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = NovaAmber, modifier = Modifier.size(64.dp))
            Spacer(Modifier.width(16.dp))
            Column {
                Text("28°", style = MaterialTheme.typography.displayLarge.copy(color = Color.White))
                Text("Clear & Breezy • H 31° L 21°", style = MaterialTheme.typography.bodyLarge.copy(color = Color.White.copy(alpha = 0.85f)))
            }
        }
        Surface(shape = RoundedCornerShape(22.dp), color = Color.White.copy(alpha = 0.12f)) {
            Row(modifier = Modifier.fillMaxWidth().padding(18.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                WeatherStat("Humidity", "58%")
                WeatherStat("Wind", "12 km/h")
                WeatherStat("UV Index", "Moderate")
                WeatherStat("AQI", "42 Good")
            }
        }
    }
}

@Composable
private fun WeatherStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.7f)))
        Text(value, style = MaterialTheme.typography.titleMedium.copy(color = Color.White))
    }
}

@Composable
fun InstalledStoreAppScreen(
    app: PhoneApp,
    telemetry: HardwareTelemetry,
    onOpenLiveWeb: (String) -> Unit = {},
    onUninstall: () -> Unit,
    onBoostRam: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val hasLiveWeb = !app.liveWebUrl.isNullOrBlank()
    var activeTab by remember(app.id) { mutableIntStateOf(if (hasLiveWeb) 0 else 1) }

    var playing by remember { mutableStateOf(false) }
    var trackIdx by remember { mutableIntStateOf(0) }
    var trackProgress by remember { mutableFloatStateOf(0.28f) }
    var actionCount by remember { mutableIntStateOf(0) }
    var codeText by remember { mutableStateOf("fun main() {\n    println(\"Nova Ultra 12GB RAM • Ready!\")\n}") }
    var codeOutput by remember { mutableStateOf("") }
    var gameBoostActive by remember { mutableStateOf(true) }

    LaunchedEffect(playing) {
        while (playing) {
            delay(350L)
            trackProgress = (trackProgress + 0.02f).let { if (it >= 1f) 0f else it }
        }
    }

    val tracks = listOf("Midnight Aurora — Nova Beats", "Titanium Drive — Synth Lab", "5G Horizon — Cyber Mix")
    val bg = Brush.verticalGradient(listOf(Color(app.accentHex).copy(alpha = 0.35f), Color(0xFF070A12)))

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        if (hasLiveWeb) {
            TabRow(selectedTabIndex = activeTab) {
                Tab(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    text = { Text("Live ${app.name}") }
                )
                Tab(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    text = { Text("App & Controls") }
                )
            }
        }

        val liveUrl = app.liveWebUrl
        if (!liveUrl.isNullOrBlank() && activeTab == 0) {
            EmbeddedLiveAppWebView(
                url = liveUrl,
                appName = app.name,
                playPackage = app.playPackage,
                desktopDefault = app.id == "whatsapp",
                modifier = Modifier.weight(1f)
            )
            return@Column
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(bg)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                Spacer(Modifier.height(14.dp))
                PhoneAppIcon(app = app, size = 76.dp)
                Spacer(Modifier.height(12.dp))
                Text(app.name, style = MaterialTheme.typography.headlineLarge.copy(color = Color.White))
                Text(
                    "${app.developer} • v${app.version}",
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.72f))
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(NovaEmerald.copy(alpha = 0.2f)).padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text("${telemetry.currentFps} FPS", style = MaterialTheme.typography.labelSmall.copy(color = NovaEmerald))
                    }
                    Box(
                        modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(NovaSapphire.copy(alpha = 0.2f)).padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text("${app.ramMb} MB RAM", style = MaterialTheme.typography.labelSmall.copy(color = NovaSapphire))
                    }
                    Box(
                        modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.14f)).padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(formatAppSize(app.sizeMb), style = MaterialTheme.typography.labelSmall.copy(color = Color.White))
                    }
                }
                Spacer(Modifier.height(16.dp))

                // Category-specific real interactive workspace
                Surface(shape = RoundedCornerShape(22.dp), color = Color(0xCC0F172A), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        when {
                            app.id == "spotify" -> {
                                Text(tracks[trackIdx], style = MaterialTheme.typography.titleMedium.copy(color = Color.White))
                                Spacer(Modifier.height(10.dp))
                                LinearProgressIndicator(
                                    progress = { trackProgress },
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                    color = Color(app.accentHex)
                                )
                                Spacer(Modifier.height(12.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    OutlinedButton(onClick = { trackIdx = (trackIdx + 1) % tracks.size; trackProgress = 0f }) {
                                        Text("Next Track", color = Color.White)
                                    }
                                    Button(
                                        onClick = { playing = !playing },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(app.accentHex))
                                    ) {
                                        Text(if (playing) "Pause" else "Play", color = Color.White)
                                    }
                                }
                            }
                            app.id == "vscode" -> {
                                OutlinedTextField(
                                    value = codeText,
                                    onValueChange = { codeText = it },
                                    label = { Text("main.kt") },
                                    minLines = 4,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(8.dp))
                                Button(
                                    onClick = {
                                        codeOutput = "Output: Executed ${codeText.lines().size} lines on Snapdragon 8 Elite in 12 ms"
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(app.accentHex))
                                ) {
                                    Text("Run Code", color = Color.White)
                                }
                                if (codeOutput.isNotEmpty()) {
                                    Spacer(Modifier.height(6.dp))
                                    Text(codeOutput, style = MaterialTheme.typography.labelSmall.copy(color = NovaEmerald))
                                }
                            }
                            app.category == AppCategory.GAMES -> {
                                Text(
                                    "Game Turbo: ${if (gameBoostActive) "MAX 120 FPS" else "Standard"} • ${telemetry.tempCelsius}°C",
                                    style = MaterialTheme.typography.labelSmall.copy(color = NovaEmerald)
                                )
                                Spacer(Modifier.height(10.dp))
                                Text(app.description, style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.85f)), textAlign = TextAlign.Center)
                                Spacer(Modifier.height(12.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedButton(onClick = { gameBoostActive = !gameBoostActive }) {
                                        Text(if (gameBoostActive) "Turbo ON" else "Turbo OFF", color = Color.White)
                                    }
                                    Button(
                                        onClick = { actionCount++ },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(app.accentHex))
                                    ) {
                                        Text(if (actionCount == 0) "Start Match" else "Match #$actionCount Live", color = Color.White)
                                    }
                                }
                            }
                            else -> {
                                Text(app.description, style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.85f)), textAlign = TextAlign.Center)
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = {
                                com.example.util.ExternalIntents.launchRealAppOrFallback(
                                    context = context,
                                    packageName = app.playPackage,
                                    fallbackQuery = app.name,
                                    fallbackWebUrl = app.liveWebUrl
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NovaEmerald, contentColor = Color(0xFF042F1E)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Language, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Open Real ${app.name} / Google Play")
                        }

                        if (app.liveWebUrl != null) {
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { onOpenLiveWeb(app.liveWebUrl) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Open in Full Browser", color = Color.White)
                            }
                        }
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onBoostRam, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp)) {
                    Icon(Icons.Rounded.Memory, contentDescription = null, modifier = Modifier.size(16.dp), tint = NovaSapphire)
                    Spacer(Modifier.width(6.dp))
                    Text("Boost RAM", color = Color.White)
                }
                OutlinedButton(onClick = onUninstall, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp)) {
                    Icon(Icons.Rounded.Storage, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.width(6.dp))
                    Text("Uninstall", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
