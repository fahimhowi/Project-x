package com.example.model

enum class AppCategory(val label: String) {
    SYSTEM("System"),
    SOCIAL("Social"),
    GAMES("Games"),
    MEDIA("Media"),
    PRODUCTIVITY("Productivity"),
    TOOLS("Tools"),
    AI("AI")
}

enum class PerformanceMode(val label: String, val desc: String, val cpuBoost: Float) {
    ECO("Eco", "Max battery efficiency • 60Hz cap", 0.65f),
    BALANCED("Balanced", "Adaptive clock • Smart 120Hz", 1.0f),
    TURBO("Turbo Gaming", "Peak 4.6 GHz prime cores • Uncapped FPS", 1.35f)
}

enum class WallpaperId(val label: String) {
    AURORA("Aurora Glass"),
    TITANIUM("Brushed Titanium")
}

enum class ShadeTab {
    CONTROLS,
    NOTIFICATIONS
}

data class PhoneApp(
    val id: String,
    val name: String,
    val developer: String,
    val category: AppCategory,
    val sizeMb: Int,
    val ramMb: Int,
    val rating: Float,
    val downloads: String,
    val version: String,
    val description: String,
    val accentHex: Long,
    val secondaryHex: Long,
    val iconKey: String,
    val isSystem: Boolean = false,
    val isInstalled: Boolean = false,
    val isDownloading: Boolean = false,
    val downloadProgress: Float = 0f,
    val downloadSpeedMbps: Float = 0f,
    val isCustomSideload: Boolean = false,
    val liveWebUrl: String? = null,
    val playPackage: String? = null
)

data class EsimProfile(
    val id: String,
    val carrierName: String,
    val phoneNumber: String,
    val iccid: String,
    val planLabel: String,
    val dataUsedGb: Float,
    val dataTotalGb: Float,
    val signalBars: Int,
    val is5g: Boolean,
    val isActive: Boolean,
    val isDefaultData: Boolean,
    val isDefaultCall: Boolean,
    val isEsim: Boolean,
    val accentHex: Long
)

data class OsNotification(
    val id: String,
    val appId: String,
    val appName: String,
    val title: String,
    val body: String,
    val timeLabel: String,
    val accentHex: Long,
    val isUnread: Boolean = true
)

data class RealNetworkStatus(
    val isOnline: Boolean = false,
    val transportLabel: String = "Checking…",
    val downstreamMbps: Int = 0,
    val lastPingMs: Int? = null,
    val isTestingSpeed: Boolean = false
)

data class SystemSettings(
    val wifiEnabled: Boolean = true,
    val wifiNetwork: String = "NovaFiber-6E 5GHz",
    val bluetoothEnabled: Boolean = true,
    val mobileData5g: Boolean = true,
    val hotspotEnabled: Boolean = false,
    val privateDnsEnabled: Boolean = true,
    val airplaneMode: Boolean = false,
    val flashlightOn: Boolean = false,
    val dndEnabled: Boolean = false,
    val autoRotate: Boolean = true,
    val darkMode: Boolean = true,
    val brightness: Float = 0.85f,
    val mediaVolume: Float = 0.72f,
    val hapticsEnabled: Boolean = true,
    val refreshRateHz: Int = 120,
    val wallpaperId: WallpaperId = WallpaperId.AURORA,
    val performanceMode: PerformanceMode = PerformanceMode.BALANCED,
    val ramExpansionGb: Int = 4,
    val autoSpeakAi: Boolean = true,
    val deviceName: String = "Nova Ultra 5G",
    val ownerName: String = "Nova User"
)

data class DeveloperOptionsState(
    val unlocked: Boolean = true,
    val enabled: Boolean = true,
    val usbDebugging: Boolean = false,
    val wirelessDebugging: Boolean = true,
    val animationScale: Float = 1.0f,
    val showPerfHud: Boolean = false,
    val force120Hz: Boolean = true,
    val showGpuBars: Boolean = false,
    val showTouches: Boolean = false,
    val stayAwake: Boolean = false,
    val oemUnlocking: Boolean = false,
    val backgroundLimit: String = "Standard limit",
    val loggerBuffer: String = "4M",
    val btCodec: String = "LDAC Hi-Res"
)

data class HardwareTelemetry(
    val totalRamMb: Int = 12288,
    val osRamMb: Int = 2640,
    val cachedRamMb: Int = 920,
    val appsRamMb: Int = 0,
    val totalStorageGb: Float = 512f,
    val systemStorageGb: Float = 18.4f,
    val mediaStorageGb: Float = 14.2f,
    val cacheStorageGb: Float = 2.8f,
    val cpuUsagePct: Int = 14,
    val gpuUsagePct: Int = 9,
    val tempCelsius: Float = 32.4f,
    val currentFps: Int = 120,
    val batteryPct: Int = 92,
    val isCharging: Boolean = false,
    val coreFreqGhz: List<Float> = listOf(2.4f, 2.3f, 1.8f, 1.6f, 1.4f, 1.3f, 1.1f, 1.1f),
    val fpsHistory: List<Float> = List(24) { 120f }
) {
    val usedRamMb: Int get() = (osRamMb + cachedRamMb + appsRamMb).coerceAtMost(totalRamMb)
    val freeRamMb: Int get() = (totalRamMb - usedRamMb).coerceAtLeast(0)
    val usedRamGb: Float get() = usedRamMb / 1024f
    val totalRamGb: Float get() = totalRamMb / 1024f
}

data class NoteItem(
    val id: String,
    val title: String,
    val content: String,
    val timestamp: Long,
    val pinned: Boolean = false
)

data class ChatMessageItem(
    val id: String,
    val sender: String,
    val text: String,
    val timeLabel: String,
    val fromMe: Boolean
)

data class MessageThread(
    val id: String,
    val contactName: String,
    val contactNumber: String,
    val unread: Int,
    val accentHex: Long,
    val messages: List<ChatMessageItem>
)

data class CallRecord(
    val id: String,
    val name: String,
    val number: String,
    val timeLabel: String,
    val type: String
)

data class GalleryShot(
    val id: String,
    val label: String,
    val mode: String,
    val zoom: String,
    val timestamp: Long,
    val paletteStartHex: Long,
    val paletteEndHex: Long,
    val drawableRes: Int? = null,
    val externalUri: String? = null
)

data class BenchmarkResult(
    val isRunning: Boolean = false,
    val progress: Float = 0f,
    val stageLabel: String = "",
    val cpuScore: Int = 742180,
    val gpuScore: Int = 1198420,
    val memScore: Int = 512640,
    val uxScore: Int = 468900,
    val totalScore: Int = 2922140,
    val lastRunTimestamp: Long = 0L
)

data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val executedAction: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Listening : AiUiState
    data object Thinking : AiUiState
    data class Streaming(val partialText: String) : AiUiState
    data class Speaking(val text: String) : AiUiState
    data class Error(val message: String) : AiUiState
}

data class ContactItem(
    val id: String,
    val name: String,
    val phone: String,
    val email: String = "",
    val relation: String = "Mobile",
    val favorite: Boolean = false,
    val accentHex: Long = 0xFF38BDF8
)

data class CalendarEvent(
    val id: String,
    val title: String,
    val dayOfMonth: Int,
    val month: Int,
    val year: Int,
    val timeLabel: String,
    val note: String = "",
    val accentHex: Long = 0xFF38BDF8
)

data class VoiceRecording(
    val id: String,
    val title: String,
    val filePath: String,
    val durationSec: Int,
    val timestamp: Long
)

data class HealthState(
    val stepsToday: Int = 0,
    val stepGoal: Int = 8000,
    val waterMl: Int = 1000,
    val waterGoalMl: Int = 2500
)

data class SecurityState(
    val pinEnabled: Boolean = false,
    val pinSalt: String = "",
    val pinHash: String = "",
    val lockOnResume: Boolean = false,
    val alwaysOnClock: Boolean = true
)

enum class SettingsSection(val title: String) {
    GOOGLE_ACCOUNT("Google Account"),
    ESIM("SIM & eSIM Manager"),
    WIFI("Network & Internet"),
    BLUETOOTH("Bluetooth & Devices"),
    DISPLAY("Display & Brightness"),
    SOUND("Sound & Haptics"),
    BATTERY("Battery & Performance"),
    MEMORY("Memory (12 GB RAM)"),
    STORAGE("Storage (512 GB)"),
    SECURITY("Security, Privacy & Wellbeing"),
    AI_ASSISTANT("Nova AI Assistant"),
    ABOUT("About Phone"),
    DEVELOPER("Developer Options")
}

sealed interface OsScreen {
    data object Home : OsScreen
    data object AppDrawer : OsScreen
    data object Recents : OsScreen
    data class ActiveApp(val appId: String) : OsScreen
    data object SettingsHome : OsScreen
    data class SettingsDetail(val section: SettingsSection) : OsScreen
}
