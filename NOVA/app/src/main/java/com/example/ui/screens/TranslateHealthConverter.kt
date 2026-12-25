package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.HealthState
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NovaAmber
import com.example.ui.theme.NovaEmerald
import com.example.ui.theme.NovaIndigo
import com.example.ui.theme.NovaRose
import com.example.ui.theme.NovaSapphire
import com.example.util.ExternalIntents
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.abs
import kotlin.math.sqrt

@Composable
fun TranslateScreen(
    onTranslate: suspend (sourceLang: String, targetLang: String, text: String) -> Result<String>,
    onSpeak: (String, Locale) -> Unit,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    val langs = remember {
        listOf(
            "English" to Locale.US,
            "Bengali" to Locale.forLanguageTag("bn-BD"),
            "Hindi" to Locale.forLanguageTag("hi-IN"),
            "Arabic" to Locale.forLanguageTag("ar-SA"),
            "Spanish" to Locale.forLanguageTag("es-ES"),
            "French" to Locale.FRENCH,
            "German" to Locale.GERMAN,
            "Japanese" to Locale.JAPAN,
            "Korean" to Locale.KOREA,
            "Turkish" to Locale.forLanguageTag("tr-TR")
        )
    }
    var fromIdx by remember { mutableIntStateOf(0) }
    var toIdx by remember { mutableIntStateOf(1) }
    var inputText by remember { mutableStateOf("") }
    var outputText by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun runTranslate(text: String) {
        val clean = text.trim()
        if (clean.isEmpty() || loading) return
        scope.launch {
            loading = true
            errorMsg = null
            val res = onTranslate(langs[fromIdx].first, langs[toIdx].first, clean)
            loading = false
            res.onSuccess { outputText = it }
                .onFailure { errorMsg = it.localizedMessage ?: "Translation failed — check internet" }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Rounded.Translate, contentDescription = null, tint = NovaSapphire)
            Column {
                Text("Translate", style = MaterialTheme.typography.headlineLarge)
                Text("Powered by live AI • Voice pronunciation", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                FilterChip(
                    selected = true,
                    onClick = { fromIdx = (fromIdx + 1) % langs.size },
                    label = { Text(langs[fromIdx].first) }
                )
                IconButton(onClick = {
                    val tmp = fromIdx
                    fromIdx = toIdx
                    toIdx = tmp
                    if (outputText.isNotBlank()) {
                        inputText = outputText
                        outputText = ""
                    }
                }) {
                    Icon(Icons.Rounded.SwapHoriz, contentDescription = "Swap languages", tint = NovaSapphire)
                }
                FilterChip(
                    selected = true,
                    onClick = { toIdx = (toIdx + 1) % langs.size },
                    label = { Text(langs[toIdx].first) }
                )
            }
        }

        OutlinedTextField(
            value = inputText,
            onValueChange = { inputText = it },
            placeholder = { Text("Enter text to translate…") },
            minLines = 3,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth().testTag("translate_input")
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(listOf("Hello, how are you?", "Where is the nearest station?", "Thank you so much!")) { phrase ->
                FilterChip(
                    selected = false,
                    onClick = {
                        inputText = phrase
                        runTranslate(phrase)
                    },
                    label = { Text(phrase) }
                )
            }
        }

        Button(
            onClick = { runTranslate(inputText) },
            enabled = inputText.isNotBlank() && !loading,
            modifier = Modifier.fillMaxWidth().testTag("translate_go_btn"),
            shape = RoundedCornerShape(16.dp)
        ) {
            if (loading) {
                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                Spacer(Modifier.width(8.dp))
                Text("Translating…")
            } else {
                Text("Translate to ${langs[toIdx].first}")
            }
        }

        errorMsg?.let { msg ->
            Text(msg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }

        if (outputText.isNotBlank()) {
            Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(langs[toIdx].first, style = MaterialTheme.typography.labelSmall, color = NovaSapphire)
                    Text(outputText, style = MaterialTheme.typography.titleLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(onClick = { onSpeak(outputText, langs[toIdx].second) }) {
                            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Speak translation", tint = NovaEmerald)
                        }
                        IconButton(onClick = {
                            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cb?.setPrimaryClip(ClipData.newPlainText("Translation", outputText))
                            onShowToast("Copied translation")
                        }) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy translation")
                        }
                        IconButton(onClick = { ExternalIntents.shareText(context, "Translation", outputText) }) {
                            Icon(Icons.Rounded.Share, contentDescription = "Share translation")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HealthWellnessScreen(
    health: HealthState,
    onAddSteps: (Int) -> Unit,
    onAddWater: (Int) -> Unit,
    onResetWater: () -> Unit
) {
    val context = LocalContext.current
    var tab by remember { mutableIntStateOf(0) }
    var lastStepTime by remember { mutableStateOf(0L) }
    var prevMag by remember { mutableFloatStateOf(9.8f) }

    // Live accelerometer step peak detector (no extra runtime permissions required!)
    DisposableEffect(context) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val accel = sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                event ?: return
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]
                val mag = sqrt(x * x + y * y + z * z)
                val delta = abs(mag - prevMag)
                prevMag = mag
                val now = System.currentTimeMillis()
                if (delta > 3.2f && now - lastStepTime > 380L) {
                    lastStepTime = now
                    onAddSteps(1)
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        if (accel != null) sm.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
        onDispose { sm?.unregisterListener(listener) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Activity") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("BMI") })
            Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("Breathe") })
        }

        when (tab) {
            0 -> {
                val stepProgress = (health.stepsToday.toFloat() / health.stepGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
                val km = health.stepsToday * 0.00076f
                val kcal = (health.stepsToday * 0.04f).toInt()
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(shape = RoundedCornerShape(26.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(modifier = Modifier.size(168.dp), contentAlignment = Alignment.Center) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val stroke = Stroke(width = 18f, cap = StrokeCap.Round)
                                    drawArc(
                                        color = Color.White.copy(alpha = 0.12f),
                                        startAngle = -90f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        style = stroke
                                    )
                                    drawArc(
                                        brush = Brush.sweepGradient(listOf(NovaRose, NovaAmber, NovaEmerald, NovaSapphire)),
                                        startAngle = -90f,
                                        sweepAngle = 360f * stepProgress.coerceAtLeast(0.02f),
                                        useCenter = false,
                                        style = stroke
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Rounded.DirectionsWalk, contentDescription = null, tint = NovaRose)
                                    Text("${health.stepsToday}", style = MaterialTheme.typography.headlineLarge.copy(fontFamily = MonoFontFamily))
                                    Text("/ ${health.stepGoal} steps", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("%.2f km".format(Locale.US, km), style = MaterialTheme.typography.titleMedium)
                                    Text("Distance", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("$kcal kcal", style = MaterialTheme.typography.titleMedium)
                                    Text("Burned", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Text(
                                "Auto-counts live motion via accelerometer sensor",
                                style = MaterialTheme.typography.labelSmall,
                                color = NovaEmerald
                            )
                        }
                    }

                    Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
                        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.LocalDrink, contentDescription = null, tint = NovaSapphire)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Water Intake", style = MaterialTheme.typography.titleMedium)
                                    Text("${health.waterMl} / ${health.waterGoalMl} ml", style = MaterialTheme.typography.bodySmall, color = NovaSapphire)
                                }
                                OutlinedButton(onClick = onResetWater) { Text("Reset") }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { onAddWater(250) }, modifier = Modifier.weight(1f)) { Text("+250 ml") }
                                Button(onClick = { onAddWater(500) }, modifier = Modifier.weight(1f)) { Text("+500 ml") }
                            }
                        }
                    }
                }
            }
            1 -> {
                var weightKg by remember { mutableStateOf("70") }
                var heightCm by remember { mutableStateOf("172") }
                val w = weightKg.toFloatOrNull() ?: 0f
                val hM = (heightCm.toFloatOrNull() ?: 0f) / 100f
                val bmi = if (w > 0f && hM > 0f) w / (hM * hM) else 0f
                val label = when {
                    bmi <= 0f -> "Enter valid height & weight"
                    bmi < 18.5f -> "Underweight"
                    bmi < 25f -> "Normal & Healthy"
                    bmi < 30f -> "Overweight"
                    else -> "Obese"
                }
                Column(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    OutlinedTextField(
                        value = weightKg,
                        onValueChange = { weightKg = it },
                        label = { Text("Weight (kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = heightCm,
                        onValueChange = { heightCm = it },
                        label = { Text("Height (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                if (bmi > 0f) "%.1f".format(Locale.US, bmi) else "--",
                                style = MaterialTheme.typography.displayLarge.copy(fontFamily = MonoFontFamily, color = NovaEmerald)
                            )
                            Text(label, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }
            else -> {
                var running by remember { mutableStateOf(false) }
                var phaseText by remember { mutableStateOf("Tap Start for 4-7-8 calm breathing") }
                var targetScale by remember { mutableFloatStateOf(0.55f) }
                val scale by animateFloatAsState(
                    targetValue = targetScale,
                    animationSpec = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
                    label = "breath_scale"
                )
                LaunchedEffect(running) {
                    while (running) {
                        phaseText = "Inhale deeply… (4s)"
                        targetScale = 1.0f
                        delay(4000L)
                        phaseText = "Hold gently… (7s)"
                        delay(7000L)
                        phaseText = "Exhale slowly… (8s)"
                        targetScale = 0.50f
                        delay(8000L)
                    }
                    phaseText = "Tap Start for 4-7-8 calm breathing"
                    targetScale = 0.55f
                }
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    Text(phaseText, style = MaterialTheme.typography.titleLarge)
                    Box(modifier = Modifier.size(210.dp), contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size((200f * scale).dp)
                                .clip(CircleShape)
                                .background(Brush.radialGradient(listOf(NovaSapphire, NovaIndigo, NovaRose.copy(alpha = 0.4f))))
                        )
                    }
                    Button(onClick = { running = !running }, shape = RoundedCornerShape(18.dp)) {
                        Text(if (running) "Stop Session" else "Start Breathing")
                    }
                }
            }
        }
    }
}

@Composable
fun UnitConverterScreen() {
    val categories = remember {
        listOf("Currency", "Length", "Weight", "Temp", "Data", "Speed")
    }
    var selectedCat by remember { mutableStateOf("Currency") }
    var amountInput by remember { mutableStateOf("100") }
    var fromUnit by remember { mutableStateOf("USD") }
    var toUnit by remember { mutableStateOf("BDT") }
    var ratesStatus by remember { mutableStateOf("Tap refresh for live rates") }
    var loadingRates by remember { mutableStateOf(false) }
    val currencyRates = remember {
        mutableStateMapOf(
            "USD" to 1.0,
            "BDT" to 119.5,
            "EUR" to 0.92,
            "GBP" to 0.79,
            "INR" to 84.5,
            "SAR" to 3.75,
            "AED" to 3.67,
            "JPY" to 154.0
        )
    }
    val scope = rememberCoroutineScope()
    val client = remember {
        OkHttpClient.Builder().connectTimeout(6, TimeUnit.SECONDS).readTimeout(6, TimeUnit.SECONDS).build()
    }

    fun fetchCurrencyRates() {
        scope.launch {
            loadingRates = true
            val fetched = withContext(Dispatchers.IO) {
                runCatching {
                    val req = Request.Builder().url("https://open.er-api.com/v6/latest/USD").build()
                    client.newCall(req).execute().use { resp ->
                        if (!resp.isSuccessful) error("HTTP ${resp.code}")
                        val json = JSONObject(resp.body?.string().orEmpty())
                        val rates = json.getJSONObject("rates")
                        listOf("USD", "BDT", "EUR", "GBP", "INR", "SAR", "AED", "JPY").associateWith {
                            rates.optDouble(it, currencyRates[it] ?: 1.0)
                        }
                    }
                }
            }
            loadingRates = false
            fetched.onSuccess { map ->
                map.forEach { (k, v) -> currencyRates[k] = v }
                ratesStatus = "LIVE rates updated"
            }.onFailure {
                ratesStatus = "Offline — using last cached rates"
            }
        }
    }

    LaunchedEffect(Unit) { fetchCurrencyRates() }

    val unitsForCat = remember(selectedCat) {
        when (selectedCat) {
            "Currency" -> listOf("USD", "BDT", "EUR", "GBP", "INR", "SAR", "AED", "JPY")
            "Length" -> listOf("m", "km", "cm", "mi", "ft", "in")
            "Weight" -> listOf("kg", "g", "lb", "oz")
            "Temp" -> listOf("°C", "°F", "K")
            "Data" -> listOf("GB", "MB", "TB", "KB")
            else -> listOf("km/h", "m/s", "mph")
        }
    }

    LaunchedEffect(selectedCat) {
        fromUnit = unitsForCat[0]
        toUnit = unitsForCat[1]
    }

    val amount = amountInput.toDoubleOrNull() ?: 0.0
    val result = remember(selectedCat, amount, fromUnit, toUnit, currencyRates.toMap()) {
        when (selectedCat) {
            "Currency" -> {
                val baseUsd = amount / (currencyRates[fromUnit] ?: 1.0)
                baseUsd * (currencyRates[toUnit] ?: 1.0)
            }
            "Length" -> {
                val toM = mapOf("m" to 1.0, "km" to 1000.0, "cm" to 0.01, "mi" to 1609.344, "ft" to 0.3048, "in" to 0.0254)
                amount * (toM[fromUnit] ?: 1.0) / (toM[toUnit] ?: 1.0)
            }
            "Weight" -> {
                val toKg = mapOf("kg" to 1.0, "g" to 0.001, "lb" to 0.453592, "oz" to 0.0283495)
                amount * (toKg[fromUnit] ?: 1.0) / (toKg[toUnit] ?: 1.0)
            }
            "Data" -> {
                val toMb = mapOf("KB" to 1.0 / 1024.0, "MB" to 1.0, "GB" to 1024.0, "TB" to 1024.0 * 1024.0)
                amount * (toMb[fromUnit] ?: 1.0) / (toMb[toUnit] ?: 1.0)
            }
            "Speed" -> {
                val toKmh = mapOf("km/h" to 1.0, "m/s" to 3.6, "mph" to 1.609344)
                amount * (toKmh[fromUnit] ?: 1.0) / (toKmh[toUnit] ?: 1.0)
            }
            else -> {
                val c = when (fromUnit) {
                    "°F" -> (amount - 32.0) * 5.0 / 9.0
                    "K" -> amount - 273.15
                    else -> amount
                }
                when (toUnit) {
                    "°F" -> c * 9.0 / 5.0 + 32.0
                    "K" -> c + 273.15
                    else -> c
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("Converter", style = MaterialTheme.typography.headlineLarge)
                Text(
                    if (selectedCat == "Currency") ratesStatus else "Instant precision unit converter",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selectedCat == "Currency" && ratesStatus.startsWith("LIVE")) NovaEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (selectedCat == "Currency") {
                IconButton(onClick = { fetchCurrencyRates() }) {
                    if (loadingRates) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    else Icon(Icons.Rounded.Refresh, contentDescription = "Refresh rates")
                }
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categories) { cat ->
                FilterChip(selected = selectedCat == cat, onClick = { selectedCat = cat }, label = { Text(cat) })
            }
        }

        OutlinedTextField(
            value = amountInput,
            onValueChange = { amountInput = it },
            label = { Text("Amount ($fromUnit)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = true,
                onClick = { fromUnit = unitsForCat[(unitsForCat.indexOf(fromUnit) + 1) % unitsForCat.size] },
                label = { Text("From: $fromUnit") },
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = {
                val tmp = fromUnit
                fromUnit = toUnit
                toUnit = tmp
            }) {
                Icon(Icons.Rounded.SwapHoriz, contentDescription = "Swap units", tint = NovaSapphire)
            }
            FilterChip(
                selected = true,
                onClick = { toUnit = unitsForCat[(unitsForCat.indexOf(toUnit) + 1) % unitsForCat.size] },
                label = { Text("To: $toUnit") },
                modifier = Modifier.weight(1f)
            )
        }

        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("$amountInput $fromUnit =", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    "%.2f $toUnit".format(Locale.US, result),
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontFamily = MonoFontFamily,
                        color = NovaSapphire,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        LazyRow(contentPadding = PaddingValues(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(unitsForCat) { unit ->
                OutlinedButton(onClick = { toUnit = unit }) { Text(unit) }
            }
        }
    }
}
