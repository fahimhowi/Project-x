package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.camera2.CameraManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.speech.tts.TextToSpeech
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.ai.ACTION_TAG_REGEX
import com.example.ai.NovaAiAssistant
import com.example.data.AppCatalog
import com.example.data.NovaOsStore
import com.example.model.AiChatMessage
import com.example.model.AiUiState
import com.example.model.AppCategory
import com.example.model.BenchmarkResult
import com.example.model.CalendarEvent
import com.example.model.CallRecord
import com.example.model.ChatMessageItem
import com.example.model.ContactItem
import com.example.model.DeveloperOptionsState
import com.example.model.EsimProfile
import com.example.model.GalleryShot
import com.example.model.HardwareTelemetry
import com.example.model.HealthState
import com.example.model.MessageThread
import com.example.model.NoteItem
import com.example.model.OsNotification
import com.example.model.OsScreen
import com.example.model.PerformanceMode
import com.example.model.PhoneApp
import com.example.model.RealNetworkStatus
import com.example.model.SecurityState
import com.example.model.SettingsSection
import com.example.model.ShadeTab
import com.example.model.SystemSettings
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt
import kotlin.random.Random

private const val TAG = "NovaOsViewModel"

class NovaOsViewModel(application: Application) : AndroidViewModel(application),
    TextToSpeech.OnInitListener {

    private val store = NovaOsStore(application)
    private val aiAssistant = NovaAiAssistant()
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(6, TimeUnit.SECONDS)
        .build()

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private val connectivityManager =
        application.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    private var networkCallback: ConnectivityManager.NetworkCallback? = null

    private val _screen = MutableStateFlow<OsScreen>(OsScreen.Home)
    val screen: StateFlow<OsScreen> = _screen.asStateFlow()

    private val backStack = mutableListOf<OsScreen>()

    private val _quickSettingsOpen = MutableStateFlow(false)
    val quickSettingsOpen: StateFlow<Boolean> = _quickSettingsOpen.asStateFlow()

    private val _shadeTab = MutableStateFlow(ShadeTab.CONTROLS)
    val shadeTab: StateFlow<ShadeTab> = _shadeTab.asStateFlow()

    private val _settings = MutableStateFlow(store.loadSettings())
    val settings: StateFlow<SystemSettings> = _settings.asStateFlow()

    private val _devOptions = MutableStateFlow(store.loadDevOptions())
    val devOptions: StateFlow<DeveloperOptionsState> = _devOptions.asStateFlow()

    private val _esims = MutableStateFlow(store.loadEsims())
    val esims: StateFlow<List<EsimProfile>> = _esims.asStateFlow()

    private val _notifications = MutableStateFlow(AppCatalog.initialNotifications)
    val notifications: StateFlow<List<OsNotification>> = _notifications.asStateFlow()

    private val _realNetwork = MutableStateFlow(RealNetworkStatus())
    val realNetwork: StateFlow<RealNetworkStatus> = _realNetwork.asStateFlow()

    private val _googleUser = MutableStateFlow<FirebaseUser?>(Firebase.auth.currentUser)
    val googleUser: StateFlow<FirebaseUser?> = _googleUser.asStateFlow()

    private val authListener = FirebaseAuth.AuthStateListener { auth ->
        _googleUser.value = auth.currentUser
    }

    private val _apps = MutableStateFlow(buildInitialApps())
    val apps: StateFlow<List<PhoneApp>> = _apps.asStateFlow()

    private val _runningAppIds = MutableStateFlow(listOf(AppCatalog.SYSTEM_SETTINGS, AppCatalog.SYSTEM_STORE))
    val runningAppIds: StateFlow<List<String>> = _runningAppIds.asStateFlow()

    private val _telemetry = MutableStateFlow(HardwareTelemetry())
    val telemetry: StateFlow<HardwareTelemetry> = _telemetry.asStateFlow()

    private val _notes = MutableStateFlow(store.loadNotes())
    val notes: StateFlow<List<NoteItem>> = _notes.asStateFlow()

    private val _threads = MutableStateFlow(AppCatalog.initialMessages)
    val threads: StateFlow<List<MessageThread>> = _threads.asStateFlow()

    private val _calls = MutableStateFlow(AppCatalog.initialCalls)
    val calls: StateFlow<List<CallRecord>> = _calls.asStateFlow()

    private val _contacts = MutableStateFlow(store.loadContacts())
    val contacts: StateFlow<List<ContactItem>> = _contacts.asStateFlow()

    private val _calendarEvents = MutableStateFlow(store.loadCalendarEvents())
    val calendarEvents: StateFlow<List<CalendarEvent>> = _calendarEvents.asStateFlow()

    private val _health = MutableStateFlow(store.loadHealth())
    val health: StateFlow<HealthState> = _health.asStateFlow()

    private val _security = MutableStateFlow(store.loadSecurity())
    val security: StateFlow<SecurityState> = _security.asStateFlow()

    private val _appUsageCounts = MutableStateFlow(store.loadAppUsageCounts())
    val appUsageCounts: StateFlow<Map<String, Int>> = _appUsageCounts.asStateFlow()

    private val _isLocked = MutableStateFlow(false)
    val isLocked: StateFlow<Boolean> = _isLocked.asStateFlow()

    private val _isVoiceRecording = MutableStateFlow(false)
    val isVoiceRecording: StateFlow<Boolean> = _isVoiceRecording.asStateFlow()

    private val _gallery = MutableStateFlow(
        listOf(
            GalleryShot(
                id = "g1",
                label = "Aurora Glass",
                mode = "Wallpaper",
                zoom = "1x",
                timestamp = System.currentTimeMillis() - 86_400_000L,
                paletteStartHex = 0xFF0EA5E9,
                paletteEndHex = 0xFF6366F1,
                drawableRes = R.drawable.img_wallpaper_aurora_1798152255258
            ),
            GalleryShot(
                id = "g2",
                label = "Brushed Titanium",
                mode = "Wallpaper",
                zoom = "1x",
                timestamp = System.currentTimeMillis() - 43_200_000L,
                paletteStartHex = 0xFF334155,
                paletteEndHex = 0xFF0F172A,
                drawableRes = R.drawable.img_wallpaper_titanium_1798152255836
            )
        )
    )
    val gallery: StateFlow<List<GalleryShot>> = _gallery.asStateFlow()

    private val _benchmark = MutableStateFlow(BenchmarkResult())
    val benchmark: StateFlow<BenchmarkResult> = _benchmark.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    // Siri-like Personal AI Assistant State
    private val _assistantOpen = MutableStateFlow(false)
    val assistantOpen: StateFlow<Boolean> = _assistantOpen.asStateFlow()

    private val _aiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val aiState: StateFlow<AiUiState> = _aiState.asStateFlow()

    private val _aiMessages = MutableStateFlow<List<AiChatMessage>>(emptyList())
    val aiMessages: StateFlow<List<AiChatMessage>> = _aiMessages.asStateFlow()

    // Optional external browser URL passed when launching a live web app
    private val _browserLaunchUrl = MutableStateFlow<String?>(null)
    val browserLaunchUrl: StateFlow<String?> = _browserLaunchUrl.asStateFlow()

    private val downloadJobs = mutableMapOf<String, Job>()
    private var aiJob: Job? = null
    private var toastJob: Job? = null
    private var buildTapCount = 0

    init {
        Firebase.auth.addAuthStateListener(authListener)
        tts = runCatching { TextToSpeech(application, this) }.getOrNull()
        registerNetworkMonitor()
        startTelemetryLoop()
        readBattery()
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            ttsReady = true
            tts?.language = Locale.US
            tts?.setSpeechRate(1.04f)
            tts?.setPitch(1.02f)
        }
    }

    override fun onCleared() {
        super.onCleared()
        Firebase.auth.removeAuthStateListener(authListener)
        networkCallback?.let { runCatching { connectivityManager?.unregisterNetworkCallback(it) } }
        tts?.stop()
        tts?.shutdown()
    }

    private fun buildInitialApps(): List<PhoneApp> {
        val installedIds = store.loadInstalledAppIds()
        val uninstalledIds = store.loadUninstalledAppIds()
        val customApps = store.loadCustomApps()
        val base = AppCatalog.defaultApps.map { app ->
            when {
                app.isSystem -> app
                uninstalledIds.contains(app.id) -> app.copy(isInstalled = false)
                installedIds.contains(app.id) -> app.copy(isInstalled = true)
                else -> app
            }
        }
        return base + customApps
    }

    private fun registerNetworkMonitor() {
        updateRealNetworkSnapshot()
        val cb = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                updateRealNetworkSnapshot()
            }
            override fun onLost(network: Network) {
                updateRealNetworkSnapshot()
            }
            override fun onCapabilitiesChanged(network: Network, nc: NetworkCapabilities) {
                updateRealNetworkSnapshot()
            }
        }
        networkCallback = cb
        runCatching { connectivityManager?.registerDefaultNetworkCallback(cb) }
    }

    private fun updateRealNetworkSnapshot() {
        val cm = connectivityManager ?: return
        val net = cm.activeNetwork
        val caps = net?.let { cm.getNetworkCapabilities(it) }
        val online = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
        val label = when {
            !online -> "Offline"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi Online"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Cellular Online"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet Online"
            else -> "Connected"
        }
        val kbps = caps?.linkDownstreamBandwidthKbps ?: 0
        _realNetwork.update {
            it.copy(
                isOnline = online,
                transportLabel = label,
                downstreamMbps = (kbps / 1000).coerceAtLeast(if (online) 42 else 0)
            )
        }
    }

    fun runRealPingTest() {
        if (_realNetwork.value.isTestingSpeed) return
        viewModelScope.launch {
            _realNetwork.update { it.copy(isTestingSpeed = true) }
            val ping = withContext(Dispatchers.IO) {
                runCatching {
                    val t0 = System.currentTimeMillis()
                    val req = Request.Builder().url("https://www.google.com/generate_204").head().build()
                    httpClient.newCall(req).execute().use {
                        (System.currentTimeMillis() - t0).toInt().coerceAtLeast(8)
                    }
                }.getOrNull()
            }
            updateRealNetworkSnapshot()
            _realNetwork.update { it.copy(isTestingSpeed = false, lastPingMs = ping) }
            if (ping != null) {
                showToast("Internet LIVE • Latency ${ping} ms")
                pushNotification(
                    appId = AppCatalog.SYSTEM_SETTINGS,
                    appName = "Network",
                    title = "Real Internet Connected",
                    body = "${_realNetwork.value.transportLabel} • Ping ${ping} ms • Ready for Browser & Google Sync.",
                    accentHex = 0xFF10B981
                )
            } else {
                showToast("Internet unreachable — check host Wi-Fi/Data")
            }
        }
    }

    private fun startTelemetryLoop() {
        viewModelScope.launch {
            while (true) {
                delay(1500L)
                readBattery()
                val modeBoost = _settings.value.performanceMode.cpuBoost
                val targetHz = if (_devOptions.value.enabled && _devOptions.value.force120Hz) 120 else _settings.value.refreshRateHz
                val activeApps = _runningAppIds.value.size
                val appsRam = _apps.value
                    .filter { _runningAppIds.value.contains(it.id) }
                    .sumOf { it.ramMb }

                val baseCpu = (8 + activeApps * 4 + Random.nextInt(-3, 7)) * modeBoost
                val cpuPct = baseCpu.roundToInt().coerceIn(4, 96)
                val gpuPct = (cpuPct * 0.65f + Random.nextInt(-2, 5)).roundToInt().coerceIn(2, 92)
                val temp = (30.5f + cpuPct * 0.16f + if (_settings.value.performanceMode == PerformanceMode.TURBO) 3.2f else 0f)
                val fpsJitter = if (targetHz >= 120) Random.nextInt(117, 121) else Random.nextInt(targetHz - 2, targetHz + 1)

                val cores = listOf(
                    (1.9f + cpuPct * 0.027f * modeBoost).coerceIn(0.9f, 4.6f),
                    (1.8f + cpuPct * 0.025f * modeBoost).coerceIn(0.9f, 4.5f),
                    (1.3f + cpuPct * 0.021f * modeBoost).coerceIn(0.7f, 3.62f),
                    (1.2f + cpuPct * 0.019f * modeBoost).coerceIn(0.7f, 3.62f),
                    (1.1f + cpuPct * 0.017f * modeBoost).coerceIn(0.6f, 3.4f),
                    (1.0f + cpuPct * 0.016f * modeBoost).coerceIn(0.6f, 3.4f),
                    (0.9f + cpuPct * 0.014f * modeBoost).coerceIn(0.5f, 3.1f),
                    (0.8f + cpuPct * 0.013f * modeBoost).coerceIn(0.5f, 3.1f)
                )

                _telemetry.update { cur ->
                    val nextHistory = (cur.fpsHistory.drop(1) + fpsJitter.toFloat())
                    cur.copy(
                        appsRamMb = appsRam,
                        cpuUsagePct = cpuPct,
                        gpuUsagePct = gpuPct,
                        tempCelsius = (temp * 10f).roundToInt() / 10f,
                        currentFps = fpsJitter,
                        coreFreqGhz = cores,
                        fpsHistory = nextHistory
                    )
                }
            }
        }
    }

    private fun readBattery() {
        val ctx = getApplication<Application>()
        val batteryStatus: Intent? = IntentFilter(Intent.ACTION_BATTERY_CHANGED).let {
            ctx.registerReceiver(null, it)
        }
        val level = batteryStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryStatus?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val status = batteryStatus?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        if (level >= 0 && scale > 0) {
            val pct = (level * 100f / scale).roundToInt().coerceIn(1, 100)
            _telemetry.update { it.copy(batteryPct = pct, isCharging = charging) }
        }
    }

    fun showToast(message: String) {
        toastJob?.cancel()
        _toastMessage.value = message
        toastJob = viewModelScope.launch {
            delay(2600L)
            _toastMessage.value = null
        }
    }

    // Notifications Center
    fun pushNotification(
        appId: String,
        appName: String,
        title: String,
        body: String,
        accentHex: Long = 0xFF38BDF8
    ) {
        val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        val item = OsNotification(
            id = UUID.randomUUID().toString(),
            appId = appId,
            appName = appName,
            title = title,
            body = body,
            timeLabel = time,
            accentHex = accentHex,
            isUnread = true
        )
        _notifications.update { (listOf(item) + it).take(30) }
    }

    fun markNotificationsRead() {
        _notifications.update { list -> list.map { it.copy(isUnread = false) } }
    }

    fun dismissNotification(id: String) {
        _notifications.update { it.filterNot { n -> n.id == id } }
    }

    fun clearAllNotifications() {
        _notifications.value = emptyList()
        showToast("Notifications cleared")
    }

    fun triggerSampleNotification() {
        val samples = listOf(
            Triple("Messages", "Rafiq", "Live update: E-SIM 5G speed test crossed 850 Mbps!"),
            Triple("Nova Store", "Security Scan", "All installed apps verified clean on NovaOS 16."),
            Triple("Weather", "Forecast Alert", "Clear skies ahead — perfect lighting for 200MP shots.")
        )
        val (app, title, body) = samples.random()
        val appId = when (app) {
            "Messages" -> AppCatalog.SYSTEM_MESSAGES
            "Nova Store" -> AppCatalog.SYSTEM_STORE
            else -> AppCatalog.SYSTEM_WEATHER
        }
        pushNotification(appId, app, title, body, 0xFF38BDF8)
        showToast("New notification from $app")
    }

    // Real Torch / Flashlight (no CAMERA permission needed on Android 6+)
    fun toggleFlashlight() {
        val nextOn = !_settings.value.flashlightOn
        updateSettings { it.copy(flashlightOn = nextOn) }
        runCatching {
            val camMgr = getApplication<Application>().getSystemService(Context.CAMERA_SERVICE) as? CameraManager
            val firstId = camMgr?.cameraIdList?.firstOrNull()
            if (firstId != null) camMgr.setTorchMode(firstId, nextOn)
        }
        showToast(if (nextOn) "Flashlight ON" else "Flashlight OFF")
    }

    // Navigation
    fun navigateTo(target: OsScreen, pushBack: Boolean = true) {
        _quickSettingsOpen.value = false
        if (pushBack && _screen.value != target) {
            backStack.add(_screen.value)
            if (backStack.size > 16) backStack.removeAt(0)
        }
        if (target is OsScreen.ActiveApp) {
            _runningAppIds.update { list -> (listOf(target.appId) + list.filterNot { it == target.appId }).take(10) }
        } else if (target is OsScreen.SettingsHome || target is OsScreen.SettingsDetail) {
            _runningAppIds.update { list -> (listOf(AppCatalog.SYSTEM_SETTINGS) + list.filterNot { it == AppCatalog.SYSTEM_SETTINGS }).take(10) }
        }
        _screen.value = target
    }

    fun openApp(appId: String) {
        _appUsageCounts.update { cur ->
            val next = cur.toMutableMap()
            next[appId] = (next[appId] ?: 0) + 1
            store.saveAppUsageCounts(next)
            next
        }
        when (appId) {
            AppCatalog.SYSTEM_SETTINGS -> navigateTo(OsScreen.SettingsHome)
            AppCatalog.SYSTEM_DEV_SHORTCUT -> {
                if (!_devOptions.value.unlocked) {
                    updateDevOptions { it.copy(unlocked = true, enabled = true) }
                }
                navigateTo(OsScreen.SettingsDetail(SettingsSection.DEVELOPER))
            }
            else -> navigateTo(OsScreen.ActiveApp(appId))
        }
    }

    fun openUrlInBrowser(url: String) {
        _browserLaunchUrl.value = url
        navigateTo(OsScreen.ActiveApp(AppCatalog.SYSTEM_BROWSER))
    }

    fun consumeBrowserLaunchUrl() {
        _browserLaunchUrl.value = null
    }

    fun goHome() {
        _quickSettingsOpen.value = false
        _assistantOpen.value = false
        backStack.clear()
        _screen.value = OsScreen.Home
    }

    fun navigateBack(): Boolean {
        if (_assistantOpen.value) {
            closeAssistant()
            return true
        }
        if (_quickSettingsOpen.value) {
            _quickSettingsOpen.value = false
            return true
        }
        if (backStack.isNotEmpty()) {
            _screen.value = backStack.removeAt(backStack.lastIndex)
            return true
        }
        if (_screen.value != OsScreen.Home) {
            _screen.value = OsScreen.Home
            return true
        }
        return false
    }

    fun openShade(tab: ShadeTab) {
        _shadeTab.value = tab
        _quickSettingsOpen.value = true
        if (tab == ShadeTab.NOTIFICATIONS) markNotificationsRead()
    }

    fun toggleQuickSettings(open: Boolean? = null) {
        _quickSettingsOpen.value = open ?: !_quickSettingsOpen.value
    }

    fun setShadeTab(tab: ShadeTab) {
        _shadeTab.value = tab
        if (tab == ShadeTab.NOTIFICATIONS) markNotificationsRead()
    }

    // eSIM Management
    fun addEsimProfile(preset: EsimProfile) {
        val exists = _esims.value.any { it.carrierName.equals(preset.carrierName, true) }
        if (exists) {
            showToast("${preset.carrierName} eSIM is already active")
            return
        }
        val newEsim = preset.copy(
            id = "esim_${UUID.randomUUID().toString().take(8)}",
            isDefaultData = _esims.value.none { it.isDefaultData },
            isDefaultCall = _esims.value.none { it.isDefaultCall }
        )
        _esims.update { list ->
            val next = list + newEsim
            store.saveEsims(next)
            next
        }
        showToast("eSIM Activated: ${newEsim.carrierName}")
        pushNotification(
            appId = AppCatalog.SYSTEM_SETTINGS,
            appName = "SIM & eSIM",
            title = "${newEsim.carrierName} Activated",
            body = "Number ${newEsim.phoneNumber} • 5G data plan ready.",
            accentHex = newEsim.accentHex
        )
    }

    fun addCustomEsim(carrier: String, lpaCode: String, number: String) {
        val cleanCarrier = carrier.trim().ifBlank { "Custom 5G eSIM" }
        val cleanNum = number.trim().ifBlank { "+880 17${Random.nextInt(10, 99)}-${Random.nextInt(100000, 999999)}" }
        val iccid = "8901" + (1..16).joinToString("") { Random.nextInt(0, 9).toString() } + "F"
        val profile = EsimProfile(
            id = "esim_${UUID.randomUUID().toString().take(8)}",
            carrierName = cleanCarrier,
            phoneNumber = cleanNum,
            iccid = iccid,
            planLabel = if (lpaCode.isNotBlank()) "Provisioned • ${lpaCode.take(18)}" else "5G eSIM Profile",
            dataUsedGb = 0f,
            dataTotalGb = 100f,
            signalBars = 4,
            is5g = true,
            isActive = true,
            isDefaultData = _esims.value.none { it.isDefaultData },
            isDefaultCall = _esims.value.none { it.isDefaultCall },
            isEsim = true,
            accentHex = 0xFF10B981
        )
        _esims.update { list ->
            val next = list + profile
            store.saveEsims(next)
            next
        }
        showToast("Installed eSIM: $cleanCarrier")
        pushNotification(
            appId = AppCatalog.SYSTEM_SETTINGS,
            appName = "SIM & eSIM",
            title = "New eSIM Added",
            body = "$cleanCarrier ($cleanNum) is online on 5G.",
            accentHex = 0xFF10B981
        )
    }

    fun toggleEsimActive(id: String) {
        _esims.update { list ->
            val next = list.map { if (it.id == id) it.copy(isActive = !it.isActive) else it }
            store.saveEsims(next)
            next
        }
    }

    fun setDefaultDataEsim(id: String) {
        _esims.update { list ->
            val next = list.map { it.copy(isDefaultData = it.id == id, isActive = if (it.id == id) true else it.isActive) }
            store.saveEsims(next)
            next
        }
        val chosen = _esims.value.find { it.id == id }
        if (chosen != null) showToast("Default 5G data: ${chosen.carrierName}")
    }

    fun setDefaultCallEsim(id: String) {
        _esims.update { list ->
            val next = list.map { it.copy(isDefaultCall = it.id == id, isActive = if (it.id == id) true else it.isActive) }
            store.saveEsims(next)
            next
        }
        val chosen = _esims.value.find { it.id == id }
        if (chosen != null) showToast("Default calling line: ${chosen.carrierName}")
    }

    fun removeEsim(id: String) {
        if (_esims.value.size <= 1) {
            showToast("Keep at least 1 SIM/eSIM profile active")
            return
        }
        val removed = _esims.value.find { it.id == id }
        _esims.update { list ->
            val filtered = list.filterNot { it.id == id }
            val next = if (filtered.none { it.isDefaultData }) {
                filtered.mapIndexed { idx, p -> if (idx == 0) p.copy(isDefaultData = true, isActive = true) else p }
            } else filtered
            store.saveEsims(next)
            next
        }
        if (removed != null) showToast("Removed eSIM: ${removed.carrierName}")
    }

    // Recents & RAM Management
    fun closeRunningApp(appId: String) {
        _runningAppIds.update { it.filterNot { id -> id == appId } }
        val app = _apps.value.find { it.id == appId }
        if (app != null) {
            showToast("Closed ${app.name} • Freed ${app.ramMb} MB RAM")
        }
    }

    fun boostRam() {
        val freedMb = _apps.value
            .filter { _runningAppIds.value.contains(it.id) }
            .sumOf { it.ramMb } + (_telemetry.value.cachedRamMb / 2)
        _runningAppIds.value = emptyList()
        _telemetry.update { it.copy(appsRamMb = 0, cachedRamMb = (it.cachedRamMb * 0.45f).roundToInt()) }
        showToast("RAM Boosted • Freed $freedMb MB memory")
        pushNotification(
            appId = AppCatalog.SYSTEM_PERF,
            appName = "Turbo Lab",
            title = "12 GB RAM Optimized",
            body = "Closed background tasks and freed $freedMb MB memory.",
            accentHex = 0xFF8B5CF6
        )
    }

    fun cleanStorageCache() {
        val freed = _telemetry.value.cacheStorageGb
        _telemetry.update { it.copy(cacheStorageGb = 0.2f) }
        showToast("Cleaned %.1f GB temporary cache".format(freed))
        pushNotification(
            appId = AppCatalog.SYSTEM_FILES,
            appName = "Files",
            title = "Storage Cleaned",
            body = "Freed %.1f GB temporary cache on 512 GB UFS 4.1.".format(freed),
            accentHex = 0xFF06B6D4
        )
    }

    // App Store Real-time Smooth Downloading
    fun installApp(appId: String) {
        val app = _apps.value.find { it.id == appId } ?: return
        if (app.isInstalled || app.isDownloading) return

        downloadJobs[appId]?.cancel()
        downloadJobs[appId] = viewModelScope.launch {
            val totalSteps = (26 + (app.sizeMb / 350)).coerceIn(22, 60)
            for (step in 1..totalSteps) {
                delay(70L)
                val progress = step.toFloat() / totalSteps
                val speed = (680f + Random.nextFloat() * 640f) *
                    if (_realNetwork.value.isOnline) 1f else 0.35f
                _apps.update { list ->
                    list.map {
                        if (it.id == appId) {
                            it.copy(
                                isDownloading = true,
                                downloadProgress = progress,
                                downloadSpeedMbps = speed
                            )
                        } else it
                    }
                }
            }
            _apps.update { list ->
                list.map {
                    if (it.id == appId) {
                        it.copy(
                            isDownloading = false,
                            isInstalled = true,
                            downloadProgress = 1f,
                            downloadSpeedMbps = 0f
                        )
                    } else it
                }
            }
            persistApps()
            showToast("${app.name} installed (${formatAppSize(app.sizeMb)})")
            pushNotification(
                appId = app.id,
                appName = "Play Store",
                title = "${app.name} Installed",
                body = "Ready to launch • ${formatAppSize(app.sizeMb)} on 512 GB storage.",
                accentHex = app.accentHex
            )
        }
    }

    fun cancelDownload(appId: String) {
        downloadJobs[appId]?.cancel()
        downloadJobs.remove(appId)
        _apps.update { list ->
            list.map {
                if (it.id == appId) it.copy(isDownloading = false, downloadProgress = 0f, downloadSpeedMbps = 0f)
                else it
            }
        }
    }

    fun installAllCatalogApps() {
        val pending = _apps.value.filter { !it.isSystem && !it.isInstalled && !it.isDownloading }
        if (pending.isEmpty()) {
            showToast("All ${apps.value.count { it.isInstalled }} apps already installed!")
            return
        }
        showToast("Downloading full suite (${pending.size} apps)…")
        pending.forEach { installApp(it.id) }
    }

    fun uninstallApp(appId: String) {
        val app = _apps.value.find { it.id == appId } ?: return
        if (app.isSystem) return
        _runningAppIds.update { it.filterNot { id -> id == appId } }
        _apps.update { list ->
            if (app.isCustomSideload) {
                list.filterNot { it.id == appId }
            } else {
                list.map { if (it.id == appId) it.copy(isInstalled = false, downloadProgress = 0f) else it }
            }
        }
        persistApps()
        showToast("Uninstalled ${app.name} • Freed ${formatAppSize(app.sizeMb)}")
    }

    fun downloadCustomApp(name: String, category: AppCategory = AppCategory.TOOLS, sizeMb: Int = 185) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        val existing = _apps.value.find { it.name.equals(clean, ignoreCase = true) || it.id.equals(clean, ignoreCase = true) }
        if (existing != null) {
            if (!existing.isInstalled) {
                installApp(existing.id)
                showToast("Downloading ${existing.name}...")
            } else {
                showToast("${existing.name} is already installed")
            }
            return
        }
        val palettes = listOf(
            0xFF0EA5E9 to 0xFF4F46E5,
            0xFF10B981 to 0xFF047857,
            0xFFF59E0B to 0xFFD97706,
            0xFFEC4899 to 0xFF9333EA,
            0xFF06B6D4 to 0xFF2563EB
        )
        val (c1, c2) = palettes.random()
        val id = "custom_${clean.lowercase().replace(Regex("[^a-z0-9]+"), "_")}_${System.currentTimeMillis() % 1000}"
        val customApp = PhoneApp(
            id = id,
            name = clean,
            developer = "Nova Store Verified",
            category = category,
            sizeMb = sizeMb,
            ramMb = (140 + sizeMb / 3).coerceAtMost(950),
            rating = 4.8f,
            downloads = "10M+",
            version = "2.1.0",
            description = "Downloaded directly from Nova Store onto your 512 GB UFS 4.1 storage.",
            accentHex = c1,
            secondaryHex = c2,
            iconKey = "custom",
            isSystem = false,
            isInstalled = false,
            isCustomSideload = true
        )
        _apps.update { it + customApp }
        installApp(id)
    }

    private fun persistApps() {
        val current = _apps.value
        val catalogUserApps = current.filter { !it.isSystem && !it.isCustomSideload }
        store.saveInstalledAppIds(catalogUserApps.filter { it.isInstalled }.map { it.id }.toSet())
        store.saveUninstalledAppIds(catalogUserApps.filter { !it.isInstalled }.map { it.id }.toSet())
        store.saveCustomApps(current.filter { it.isCustomSideload })
    }

    // Settings & Developer Options
    fun updateSettings(transform: (SystemSettings) -> SystemSettings) {
        _settings.update { cur ->
            val next = transform(cur)
            store.saveSettings(next)
            next
        }
    }

    fun updateDevOptions(transform: (DeveloperOptionsState) -> DeveloperOptionsState) {
        _devOptions.update { cur ->
            val next = transform(cur)
            store.saveDevOptions(next)
            next
        }
    }

    fun tapBuildNumber() {
        if (_devOptions.value.unlocked) {
            showToast("Developer options are already enabled")
            return
        }
        buildTapCount++
        val remaining = 7 - buildTapCount
        if (remaining <= 0) {
            updateDevOptions { it.copy(unlocked = true, enabled = true) }
            showToast("You are now a developer!")
        } else {
            showToast("You are $remaining steps away from being a developer")
        }
    }

    // Notes
    fun addNote(title: String, content: String) {
        val note = NoteItem(
            id = UUID.randomUUID().toString(),
            title = title.ifBlank { "Untitled Note" },
            content = content,
            timestamp = System.currentTimeMillis()
        )
        _notes.update {
            val next = listOf(note) + it
            store.saveNotes(next)
            next
        }
    }

    fun togglePinNote(id: String) {
        _notes.update { list ->
            val next = list.map { if (it.id == id) it.copy(pinned = !it.pinned) else it }
                .sortedByDescending { it.pinned }
            store.saveNotes(next)
            next
        }
    }

    fun deleteNote(id: String) {
        _notes.update { list ->
            val next = list.filterNot { it.id == id }
            store.saveNotes(next)
            next
        }
    }

    // Messages
    fun sendMessage(threadId: String, text: String) {
        if (text.isBlank()) return
        val now = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        _threads.update { list ->
            list.map { thread ->
                if (thread.id == threadId) {
                    thread.copy(
                        unread = 0,
                        messages = thread.messages + ChatMessageItem(
                            id = UUID.randomUUID().toString(),
                            sender = "Me",
                            text = text.trim(),
                            timeLabel = now,
                            fromMe = true
                        )
                    )
                } else thread
            }
        }
        // Simulate RCS instant reply & notification for lively messaging feel
        val thread = _threads.value.find { it.id == threadId }
        if (thread != null) {
            viewModelScope.launch {
                delay(1800L)
                val replyText = "Delivered via 5G RCS • Got your message: \"${text.trim().take(28)}\""
                val replyTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                _threads.update { list ->
                    list.map { t ->
                        if (t.id == threadId) {
                            t.copy(
                                messages = t.messages + ChatMessageItem(
                                    id = UUID.randomUUID().toString(),
                                    sender = t.contactName,
                                    text = replyText,
                                    timeLabel = replyTime,
                                    fromMe = false
                                )
                            )
                        } else t
                    }
                }
                pushNotification(AppCatalog.SYSTEM_MESSAGES, "Messages", thread.contactName, replyText, thread.accentHex)
            }
        }
    }

    fun addCallRecord(number: String, name: String = "Dialed Number") {
        val now = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        _calls.update {
            listOf(
                CallRecord(
                    id = UUID.randomUUID().toString(),
                    name = name,
                    number = number,
                    timeLabel = now,
                    type = "outgoing"
                )
            ) + it
        }
    }

    // Camera capture & Gallery external photo import
    fun capturePhoto(mode: String, zoom: String) {
        val palettes = listOf(
            0xFF0EA5E9 to 0xFF0C4A6E,
            0xFF6366F1 to 0xFF312E81,
            0xFFF59E0B to 0xFF78350F,
            0xFF10B981 to 0xFF064E3B,
            0xFFEC4899 to 0xFF831843
        )
        val (p1, p2) = palettes.random()
        val shot = GalleryShot(
            id = UUID.randomUUID().toString(),
            label = "NOVA_${SimpleDateFormat("HHmmss", Locale.getDefault()).format(Date())}.jpg",
            mode = mode,
            zoom = zoom,
            timestamp = System.currentTimeMillis(),
            paletteStartHex = p1,
            paletteEndHex = p2
        )
        _gallery.update { listOf(shot) + it }
        _telemetry.update { it.copy(mediaStorageGb = it.mediaStorageGb + 0.01f) }
        showToast("Captured $mode shot ($zoom) • Saved to Gallery")
        pushNotification(AppCatalog.SYSTEM_GALLERY, "Gallery", "Photo Captured", "${shot.label} ($mode • $zoom)", 0xFFEC4899)
    }

    fun importExternalPhoto(uriString: String) {
        val shot = GalleryShot(
            id = UUID.randomUUID().toString(),
            label = "IMG_${SimpleDateFormat("HHmmss", Locale.getDefault()).format(Date())}.jpg",
            mode = "Imported",
            zoom = "Orig",
            timestamp = System.currentTimeMillis(),
            paletteStartHex = 0xFF38BDF8,
            paletteEndHex = 0xFF6366F1,
            externalUri = uriString
        )
        _gallery.update { listOf(shot) + it }
        showToast("Imported real photo to Gallery")
    }

    // Benchmark Runner
    fun runBenchmark() {
        if (_benchmark.value.isRunning) return
        viewModelScope.launch {
            val stages = listOf(
                "Oryon Prime CPU Multi-Core" to 0.25f,
                "Adreno Ray-Tracing GPU" to 0.55f,
                "12 GB LPDDR5X Bandwidth" to 0.78f,
                "512 GB UFS 4.1 Seq Read/Write" to 0.94f,
                "Finalizing Score..." to 1.0f
            )
            _benchmark.update { it.copy(isRunning = true, progress = 0.02f, stageLabel = "Warming up 3nm cores...") }
            for ((label, target) in stages) {
                var p = _benchmark.value.progress
                while (p < target) {
                    delay(85L)
                    p = (p + 0.045f).coerceAtMost(target)
                    _benchmark.update { it.copy(progress = p, stageLabel = label) }
                }
            }
            val boost = _settings.value.performanceMode.cpuBoost
            val cpu = (720000 + Random.nextInt(15000, 48000) * boost).roundToInt()
            val gpu = (1160000 + Random.nextInt(20000, 75000) * boost).roundToInt()
            val mem = (495000 + Random.nextInt(10000, 32000)).coerceAtLeast(480000)
            val ux = (455000 + Random.nextInt(10000, 29000)).coerceAtLeast(440000)
            _benchmark.value = BenchmarkResult(
                isRunning = false,
                progress = 1f,
                stageLabel = "Complete",
                cpuScore = cpu,
                gpuScore = gpu,
                memScore = mem,
                uxScore = ux,
                totalScore = cpu + gpu + mem + ux,
                lastRunTimestamp = System.currentTimeMillis()
            )
            showToast("Benchmark complete: ${formatComma(cpu + gpu + mem + ux)} pts")
        }
    }

    // Siri-like Personal AI Voice Assistant
    fun openAssistant() {
        _quickSettingsOpen.value = false
        _assistantOpen.value = true
    }

    fun closeAssistant() {
        tts?.stop()
        _assistantOpen.value = false
        if (_aiState.value !is AiUiState.Thinking && _aiState.value !is AiUiState.Streaming) {
            _aiState.value = AiUiState.Idle
        }
    }

    fun setListeningState(listening: Boolean) {
        if (listening) {
            tts?.stop()
            _aiState.value = AiUiState.Listening
        } else if (_aiState.value is AiUiState.Listening) {
            _aiState.value = AiUiState.Idle
        }
    }

    fun stopSpeaking() {
        tts?.stop()
        if (_aiState.value is AiUiState.Speaking) {
            _aiState.value = AiUiState.Idle
        }
    }

    fun clearAssistantHistory() {
        aiAssistant.clearHistory()
        _aiMessages.value = emptyList()
        _aiState.value = AiUiState.Idle
        showToast("Cleared Nova AI conversation")
    }

    fun submitAiQuery(prompt: String) {
        val clean = prompt.trim()
        if (clean.isEmpty()) return

        tts?.stop()
        aiJob?.cancel()
        val userMsg = AiChatMessage(
            id = UUID.randomUUID().toString(),
            isUser = true,
            text = clean
        )
        _aiMessages.update { it + userMsg }
        _aiState.value = AiUiState.Thinking

        aiJob = viewModelScope.launch {
            try {
                val t = _telemetry.value
                val s = _settings.value
                val installedGb = _apps.value.filter { it.isInstalled }.sumOf { it.sizeMb } / 1024f
                val totalUsedGb = t.systemStorageGb + t.mediaStorageGb + t.cacheStorageGb + installedGb
                val activeEsim = _esims.value.firstOrNull { it.isDefaultData && it.isActive }?.carrierName ?: "No SIM"
                val contextSummary = "RAM: %.1f/12.0 GB, Storage: %.1f/512 GB, Net: %s, eSIM: %s, Google: %s, CPU: %d%%, Battery: %d%%, Theme: %s, Mode: %s, DevHUD: %s"
                    .format(
                        t.usedRamGb, totalUsedGb, _realNetwork.value.transportLabel, activeEsim,
                        _googleUser.value?.email ?: "Signed out",
                        t.cpuUsagePct, t.batteryPct,
                        if (s.darkMode) "Dark" else "Light", s.performanceMode.label,
                        if (_devOptions.value.showPerfHud) "ON" else "OFF"
                    )

                val fullRaw = aiAssistant.askStream(
                    userPrompt = clean,
                    deviceContextSummary = contextSummary,
                    onChunk = { partial ->
                        if (partial.isNotBlank()) {
                            _aiState.value = AiUiState.Streaming(partial)
                        }
                    }
                )

                val actionMatch = ACTION_TAG_REGEX.find(fullRaw)
                val actionRaw = actionMatch?.groupValues?.getOrNull(1)?.trim()
                val cleanText = ACTION_TAG_REGEX.replace(fullRaw, "").trim()

                val actionSummary = if (!actionRaw.isNullOrBlank()) {
                    executeAssistantAction(actionRaw)
                } else null

                if (cleanText.isNotBlank()) {
                    _aiMessages.update {
                        it + AiChatMessage(
                            id = UUID.randomUUID().toString(),
                            isUser = false,
                            text = cleanText,
                            executedAction = actionSummary
                        )
                    }
                    if (_settings.value.autoSpeakAi && ttsReady) {
                        _aiState.value = AiUiState.Speaking(cleanText)
                        tts?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, UUID.randomUUID().toString())
                        delay((cleanText.length * 48L).coerceIn(1400L, 9000L))
                    }
                    _aiState.value = AiUiState.Idle
                } else {
                    _aiState.value = AiUiState.Error("Nova AI returned an empty response. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI assistant timed out", e)
                _aiState.value = AiUiState.Error("Response timed out. Please check your connection and retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Firebase AI request failed", e)
                _aiState.value = AiUiState.Error(e.localizedMessage ?: "Failed to reach Nova AI service.")
            }
        }
    }

    private fun executeAssistantAction(actionRaw: String): String? {
        val parts = actionRaw.split(":", limit = 2)
        val cmd = parts.getOrNull(0)?.uppercase() ?: return null
        val arg = parts.getOrNull(1)?.trim().orEmpty()
        return when (cmd) {
            "OPEN" -> {
                when (arg.lowercase()) {
                    "settings" -> { navigateTo(OsScreen.SettingsHome); "Opened Settings" }
                    "esim", "sim" -> { navigateTo(OsScreen.SettingsDetail(SettingsSection.ESIM)); "Opened SIM & eSIM" }
                    "google", "account" -> { navigateTo(OsScreen.SettingsDetail(SettingsSection.GOOGLE_ACCOUNT)); "Opened Google Account" }
                    "dev_options", "developer" -> { navigateTo(OsScreen.SettingsDetail(SettingsSection.DEVELOPER)); "Opened Developer Options" }
                    "store", "nova_store" -> { openApp(AppCatalog.SYSTEM_STORE); "Opened Nova Store" }
                    "phone" -> { openApp(AppCatalog.SYSTEM_PHONE); "Opened Phone" }
                    "messages" -> { openApp(AppCatalog.SYSTEM_MESSAGES); "Opened Messages" }
                    "camera" -> { openApp(AppCatalog.SYSTEM_CAMERA); "Opened Camera" }
                    "gallery" -> { openApp(AppCatalog.SYSTEM_GALLERY); "Opened Gallery" }
                    "perf_monitor", "turbo" -> { openApp(AppCatalog.SYSTEM_PERF); "Opened Turbo Lab" }
                    "files" -> { openApp(AppCatalog.SYSTEM_FILES); "Opened Files" }
                    "browser" -> { openApp(AppCatalog.SYSTEM_BROWSER); "Opened Browser" }
                    "calculator" -> { openApp(AppCatalog.SYSTEM_CALC); "Opened Calculator" }
                    "clock" -> { openApp(AppCatalog.SYSTEM_CLOCK); "Opened Clock" }
                    "notes" -> { openApp(AppCatalog.SYSTEM_NOTES); "Opened Notes" }
                    "weather" -> { openApp(AppCatalog.SYSTEM_WEATHER); "Opened Weather" }
                    "contacts" -> { openApp(AppCatalog.SYSTEM_CONTACTS); "Opened Contacts" }
                    "calendar" -> { openApp(AppCatalog.SYSTEM_CALENDAR); "Opened Calendar" }
                    "compass" -> { openApp(AppCatalog.SYSTEM_COMPASS); "Opened Compass & Level" }
                    "recorder" -> { openApp(AppCatalog.SYSTEM_RECORDER); "Opened Voice Recorder" }
                    "translate" -> { openApp(AppCatalog.SYSTEM_TRANSLATE); "Opened Translate" }
                    "health" -> { openApp(AppCatalog.SYSTEM_HEALTH); "Opened Health & Steps" }
                    "converter" -> { openApp(AppCatalog.SYSTEM_CONVERTER); "Opened Converter" }
                    "security", "privacy", "wellbeing" -> {
                        navigateTo(OsScreen.SettingsDetail(SettingsSection.SECURITY))
                        "Opened Security & Wellbeing"
                    }
                    "notifications" -> { openShade(ShadeTab.NOTIFICATIONS); "Opened Notifications" }
                    else -> {
                        val app = _apps.value.find { it.id.equals(arg, true) || it.name.contains(arg, true) }
                        if (app != null && app.isInstalled) {
                            openApp(app.id)
                            "Opened ${app.name}"
                        } else null
                    }
                }
            }
            "LOCK" -> { lockScreen(); "Screen locked" }
            "HOME" -> { goHome(); "Returned Home" }
            "RECENTS" -> { navigateTo(OsScreen.Recents); "Opened Recents" }
            "INSTALL" -> {
                if (arg.isNotBlank()) {
                    val existing = _apps.value.find { it.id.equals(arg, true) || it.name.contains(arg, true) }
                    if (existing != null) {
                        installApp(existing.id)
                        "Installing ${existing.name}"
                    } else {
                        downloadCustomApp(arg.replaceFirstChar { it.uppercase() })
                        "Downloading $arg"
                    }
                } else null
            }
            "BOOST_RAM" -> { boostRam(); "Boosted 12 GB RAM" }
            "THEME" -> {
                val dark = arg.equals("dark", ignoreCase = true)
                updateSettings { it.copy(darkMode = dark) }
                if (dark) "Switched to Dark Mode" else "Switched to Light Mode"
            }
            "WIFI" -> {
                val on = arg.equals("on", true)
                updateSettings { it.copy(wifiEnabled = on) }
                "Wi-Fi turned ${if (on) "ON" else "OFF"}"
            }
            "BT" -> {
                val on = arg.equals("on", true)
                updateSettings { it.copy(bluetoothEnabled = on) }
                "Bluetooth turned ${if (on) "ON" else "OFF"}"
            }
            "HUD" -> {
                val on = arg.equals("on", true)
                updateDevOptions { it.copy(unlocked = true, enabled = true, showPerfHud = on) }
                "Performance HUD ${if (on) "ON" else "OFF"}"
            }
            "FLASHLIGHT" -> {
                val on = arg.equals("on", true)
                if (_settings.value.flashlightOn != on) toggleFlashlight()
                "Flashlight ${if (on) "ON" else "OFF"}"
            }
            "MODE" -> {
                val mode = when (arg.lowercase()) {
                    "turbo" -> PerformanceMode.TURBO
                    "eco" -> PerformanceMode.ECO
                    else -> PerformanceMode.BALANCED
                }
                updateSettings { it.copy(performanceMode = mode) }
                "Performance Mode: ${mode.label}"
            }
            "BRIGHTNESS" -> {
                val pct = arg.toIntOrNull()?.coerceIn(10, 100) ?: 80
                updateSettings { it.copy(brightness = pct / 100f) }
                "Brightness set to $pct%"
            }
            else -> null
        }
    }

    fun installedStorageUsedGb(): Float {
        val appsGb = _apps.value.filter { it.isInstalled }.sumOf { it.sizeMb } / 1024f
        val t = _telemetry.value
        return t.systemStorageGb + t.mediaStorageGb + t.cacheStorageGb + appsGb
    }

    // Contacts
    fun addContact(name: String, phone: String, email: String, relation: String) {
        val palette = listOf(0xFF38BDF8L, 0xFF10B981L, 0xFFF59E0BL, 0xFFEC4899L, 0xFF8B5CF6L)
        val item = ContactItem(
            id = UUID.randomUUID().toString(),
            name = name,
            phone = phone,
            email = email,
            relation = relation,
            accentHex = palette.random()
        )
        _contacts.update {
            val next = listOf(item) + it
            store.saveContacts(next)
            next
        }
        showToast("Saved contact: $name")
    }

    fun toggleContactFavorite(id: String) {
        _contacts.update { list ->
            val next = list.map { if (it.id == id) it.copy(favorite = !it.favorite) else it }
            store.saveContacts(next)
            next
        }
    }

    fun deleteContact(id: String) {
        _contacts.update { list ->
            val next = list.filterNot { it.id == id }
            store.saveContacts(next)
            next
        }
    }

    // Calendar Events
    fun addCalendarEvent(
        title: String,
        day: Int,
        month: Int,
        year: Int,
        timeLabel: String,
        note: String,
        accentHex: Long
    ) {
        val ev = CalendarEvent(
            id = UUID.randomUUID().toString(),
            title = title,
            dayOfMonth = day,
            month = month,
            year = year,
            timeLabel = timeLabel,
            note = note,
            accentHex = accentHex
        )
        _calendarEvents.update {
            val next = listOf(ev) + it
            store.saveCalendarEvents(next)
            next
        }
        showToast("Scheduled: $title")
    }

    fun deleteCalendarEvent(id: String) {
        _calendarEvents.update { list ->
            val next = list.filterNot { it.id == id }
            store.saveCalendarEvents(next)
            next
        }
    }

    // Health & Steps
    fun addSteps(count: Int) {
        _health.update {
            val next = it.copy(stepsToday = (it.stepsToday + count).coerceAtLeast(0))
            store.saveHealth(next)
            next
        }
    }

    fun addWater(ml: Int) {
        _health.update {
            val next = it.copy(waterMl = (it.waterMl + ml).coerceAtMost(6000))
            store.saveHealth(next)
            next
        }
        showToast("+$ml ml water logged")
    }

    fun resetWater() {
        _health.update {
            val next = it.copy(waterMl = 0)
            store.saveHealth(next)
            next
        }
    }

    // Security & Flagship Lock Screen
    fun setLockPin(pin: String) {
        val (salt, hash) = store.hashPin(pin)
        _security.update {
            val next = it.copy(pinEnabled = true, pinSalt = salt, pinHash = hash)
            store.saveSecurity(next)
            next
        }
        showToast("4-digit lock PIN enabled")
    }

    fun disableLockPin() {
        _security.update {
            val next = it.copy(pinEnabled = false, pinSalt = "", pinHash = "")
            store.saveSecurity(next)
            next
        }
        showToast("Lock PIN turned off")
    }

    fun toggleAlwaysOnClock(enabled: Boolean) {
        _security.update {
            val next = it.copy(alwaysOnClock = enabled)
            store.saveSecurity(next)
            next
        }
    }

    fun verifyPin(pin: String): Boolean {
        val s = _security.value
        if (!s.pinEnabled || s.pinHash.isBlank()) return true
        val (_, candidateHash) = store.hashPin(pin, s.pinSalt)
        return candidateHash == s.pinHash
    }

    fun lockScreen() {
        _quickSettingsOpen.value = false
        _assistantOpen.value = false
        _isLocked.value = true
    }

    fun unlockScreen() {
        _isLocked.value = false
    }

    fun setVoiceRecordingActive(active: Boolean) {
        _isVoiceRecording.value = active
    }

    // Live AI Translate & Speech
    suspend fun translateWithAi(sourceLang: String, targetLang: String, text: String): Result<String> {
        return runCatching {
            aiAssistant.translateText(sourceLang, targetLang, text)
        }
    }

    fun speakText(text: String, locale: Locale) {
        if (!ttsReady || text.isBlank()) {
            showToast("Speech engine warming up…")
            return
        }
        runCatching {
            tts?.language = locale
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, UUID.randomUUID().toString())
        }
    }
}

fun formatAppSize(mb: Int): String =
    if (mb >= 1024) "%.1f GB".format(mb / 1024f) else "$mb MB"

fun formatComma(value: Int): String =
    "%,d".format(Locale.US, value)
