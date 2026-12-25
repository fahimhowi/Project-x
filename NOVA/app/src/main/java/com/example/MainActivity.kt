package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.data.AppCatalog
import com.example.model.OsScreen
import com.example.model.SettingsSection
import com.example.model.ShadeTab
import com.example.ui.assistant.NovaAssistantOverlay
import com.example.ui.components.DeveloperPerfHudOverlay
import com.example.ui.components.NovaStatusBar
import com.example.ui.components.OsBottomGestureBar
import com.example.ui.components.QuickSettingsShade
import com.example.ui.components.SystemToastBanner
import com.example.ui.screens.AppDrawerScreen
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.CameraScreen
import com.example.ui.screens.ClockScreen
import com.example.ui.screens.CompassAndLevelScreen
import com.example.ui.screens.ContactsScreen
import com.example.ui.screens.FilesManagerScreen
import com.example.ui.screens.FlagshipLockScreen
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.HealthWellnessScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InstalledStoreAppScreen
import com.example.ui.screens.LiveWeatherScreen
import com.example.ui.screens.MessagesScreen
import com.example.ui.screens.NotesScreen
import com.example.ui.screens.NovaStoreScreen
import com.example.ui.screens.PerfMonitorScreen
import com.example.ui.screens.PhoneDialerScreen
import com.example.ui.screens.RealWebBrowserScreen
import com.example.ui.screens.RecentsScreen
import com.example.ui.screens.SettingsDetailScreen
import com.example.ui.screens.SettingsHomeScreen
import com.example.ui.screens.TranslateScreen
import com.example.ui.screens.UnitConverterScreen
import com.example.ui.screens.VoiceRecorderScreen
import com.example.ui.screens.WallpaperBackground
import com.example.ui.theme.NovaUltraTheme
import com.example.ui.viewmodel.NovaOsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI or Firebase calls.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            val vm: NovaOsViewModel = viewModel()
            val settings by vm.settings.collectAsState()
            NovaUltraTheme(darkTheme = settings.darkMode) {
                NovaOsRoot(vm = vm)
            }
        }
    }
}

@Composable
private fun NovaOsRoot(vm: NovaOsViewModel) {
    val screen by vm.screen.collectAsState()
    val settings by vm.settings.collectAsState()
    val devOptions by vm.devOptions.collectAsState()
    val telemetry by vm.telemetry.collectAsState()
    val apps by vm.apps.collectAsState()
    val runningAppIds by vm.runningAppIds.collectAsState()
    val quickOpen by vm.quickSettingsOpen.collectAsState()
    val shadeTab by vm.shadeTab.collectAsState()
    val esims by vm.esims.collectAsState()
    val notifications by vm.notifications.collectAsState()
    val realNetwork by vm.realNetwork.collectAsState()
    val googleUser by vm.googleUser.collectAsState()
    val browserLaunchUrl by vm.browserLaunchUrl.collectAsState()
    val toast by vm.toastMessage.collectAsState()
    val notes by vm.notes.collectAsState()
    val threads by vm.threads.collectAsState()
    val calls by vm.calls.collectAsState()
    val gallery by vm.gallery.collectAsState()
    val benchmark by vm.benchmark.collectAsState()
    val assistantOpen by vm.assistantOpen.collectAsState()
    val aiState by vm.aiState.collectAsState()
    val aiMessages by vm.aiMessages.collectAsState()
    val contacts by vm.contacts.collectAsState()
    val calendarEvents by vm.calendarEvents.collectAsState()
    val health by vm.health.collectAsState()
    val security by vm.security.collectAsState()
    val usageCounts by vm.appUsageCounts.collectAsState()
    val isLocked by vm.isLocked.collectAsState()
    val isVoiceRecording by vm.isVoiceRecording.collectAsState()
    val unreadNotifCount = notifications.count { it.isUnread }

    val storageUsedGb = vm.installedStorageUsedGb()
    val isOverlayLight = screen is OsScreen.Home || screen is OsScreen.Recents ||
        (screen is OsScreen.ActiveApp && (screen as OsScreen.ActiveApp).appId == AppCatalog.SYSTEM_CAMERA) ||
        (screen is OsScreen.ActiveApp && (screen as OsScreen.ActiveApp).appId == AppCatalog.SYSTEM_WEATHER) ||
        (screen is OsScreen.ActiveApp && (screen as OsScreen.ActiveApp).appId == AppCatalog.SYSTEM_COMPASS) ||
        settings.darkMode

    // Handle Android system back gesture cleanly across sub-screens & overlays
    BackHandler(enabled = !isLocked && (assistantOpen || quickOpen || screen != OsScreen.Home)) {
        vm.navigateBack()
    }

    val animDuration = if (devOptions.enabled) {
        (220 * devOptions.animationScale).toInt().coerceIn(0, 600)
    } else 220

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // Wallpaper Layer (always crisp behind Home & Recents)
        if (screen is OsScreen.Home || screen is OsScreen.Recents) {
            WallpaperBackground(wallpaperId = settings.wallpaperId)
        }

        Column(modifier = Modifier.fillMaxSize()) {
            // Persistent Flagship Status Bar (tap left for Notifications, right for Controls)
            NovaStatusBar(
                settings = settings,
                telemetry = telemetry,
                devOptions = devOptions,
                esims = esims,
                realNetwork = realNetwork,
                unreadNotifCount = unreadNotifCount,
                lightContent = isOverlayLight,
                isVoiceRecording = isVoiceRecording,
                onOpenNotifications = { vm.openShade(ShadeTab.NOTIFICATIONS) },
                onOpenControls = { vm.openShade(ShadeTab.CONTROLS) },
                onTapDynamicIsland = {
                    if (isVoiceRecording) vm.openApp(AppCatalog.SYSTEM_RECORDER)
                    else vm.toggleFlashlight()
                }
            )

            // Main Active Screen with Developer-Options-Scaled Transitions
            AnimatedContent(
                targetState = screen,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                transitionSpec = {
                    (fadeIn(tween(animDuration)) + scaleIn(initialScale = 0.96f, animationSpec = tween(animDuration)))
                        .togetherWith(fadeOut(tween(animDuration)))
                },
                label = "os_screen_transition"
            ) { current ->
                when (current) {
                    OsScreen.Home -> HomeScreen(
                        apps = apps,
                        settings = settings,
                        telemetry = telemetry,
                        storageUsedGb = storageUsedGb,
                        realNetwork = realNetwork,
                        onOpenApp = { vm.openApp(it) },
                        onOpenDrawer = { vm.navigateTo(OsScreen.AppDrawer) },
                        onOpenAssistant = { vm.openAssistant() },
                        onOpenPerfMonitor = { vm.openApp(AppCatalog.SYSTEM_PERF) }
                    )

                    OsScreen.AppDrawer -> AppDrawerScreen(
                        apps = apps,
                        onOpenApp = { vm.openApp(it) },
                        onOpenStore = { vm.openApp(AppCatalog.SYSTEM_STORE) }
                    )

                    OsScreen.Recents -> RecentsScreen(
                        runningAppIds = runningAppIds,
                        apps = apps,
                        telemetry = telemetry,
                        onOpenApp = { vm.openApp(it) },
                        onCloseApp = { vm.closeRunningApp(it) },
                        onBoostAll = { vm.boostRam() }
                    )

                    OsScreen.SettingsHome -> SettingsHomeScreen(
                        settings = settings,
                        devOptions = devOptions,
                        telemetry = telemetry,
                        esims = esims,
                        realNetwork = realNetwork,
                        googleUser = googleUser,
                        storageUsedGb = storageUsedGb,
                        onOpenSection = { section -> vm.navigateTo(OsScreen.SettingsDetail(section)) }
                    )

                    is OsScreen.SettingsDetail -> SettingsDetailScreen(
                        section = current.section,
                        settings = settings,
                        devOptions = devOptions,
                        telemetry = telemetry,
                        apps = apps,
                        runningAppIds = runningAppIds,
                        esims = esims,
                        realNetwork = realNetwork,
                        googleUser = googleUser,
                        storageUsedGb = storageUsedGb,
                        onBack = { vm.navigateBack() },
                        onUpdateSettings = { vm.updateSettings(it) },
                        onUpdateDevOptions = { vm.updateDevOptions(it) },
                        onTapBuildNumber = { vm.tapBuildNumber() },
                        onBoostRam = { vm.boostRam() },
                        onCleanCache = { vm.cleanStorageCache() },
                        onCloseRunningApp = { vm.closeRunningApp(it) },
                        onUninstallApp = { vm.uninstallApp(it) },
                        onClearAiHistory = { vm.clearAssistantHistory() },
                        onOpenAssistant = { vm.openAssistant() },
                        onGoogleSignedIn = { name, email ->
                            vm.updateSettings { it.copy(ownerName = name) }
                            vm.pushNotification(
                                appId = AppCatalog.SYSTEM_SETTINGS,
                                appName = "Google Account",
                                title = "Signed in as $name",
                                body = "$email is now connected to Nova Ultra 5G.",
                                accentHex = 0xFF4285F4
                            )
                            vm.showToast("Signed in as $name")
                        },
                        onGoogleSignedOut = {
                            vm.updateSettings { it.copy(ownerName = "Nova User") }
                            vm.showToast("Signed out of Google Account")
                        },
                        onAddEsimPreset = { vm.addEsimProfile(it) },
                        onAddCustomEsim = { carrier, lpa, number -> vm.addCustomEsim(carrier, lpa, number) },
                        onToggleEsimActive = { vm.toggleEsimActive(it) },
                        onSetDataEsim = { vm.setDefaultDataEsim(it) },
                        onSetCallEsim = { vm.setDefaultCallEsim(it) },
                        onRemoveEsim = { vm.removeEsim(it) },
                        onRunPingTest = { vm.runRealPingTest() },
                        security = security,
                        usageCounts = usageCounts,
                        onSetPin = { vm.setLockPin(it) },
                        onDisablePin = { vm.disableLockPin() },
                        onToggleAod = { vm.toggleAlwaysOnClock(it) },
                        onLockNow = { vm.lockScreen() },
                        onInstallAllApps = { vm.installAllCatalogApps() }
                    )

                    is OsScreen.ActiveApp -> {
                        when (current.appId) {
                            AppCatalog.SYSTEM_STORE -> NovaStoreScreen(
                                apps = apps,
                                storageUsedGb = storageUsedGb,
                                onInstall = { vm.installApp(it) },
                                onCancel = { vm.cancelDownload(it) },
                                onUninstall = { vm.uninstallApp(it) },
                                onOpenApp = { vm.openApp(it) },
                                onDownloadCustom = { name, cat, sz -> vm.downloadCustomApp(name, cat, sz) },
                                onInstallAll = { vm.installAllCatalogApps() }
                            )
                            AppCatalog.SYSTEM_PHONE -> PhoneDialerScreen(
                                calls = calls,
                                onCallPlaced = { num, name -> vm.addCallRecord(num, name) }
                            )
                            AppCatalog.SYSTEM_MESSAGES -> MessagesScreen(
                                threads = threads,
                                onSendMessage = { id, text -> vm.sendMessage(id, text) }
                            )
                            AppCatalog.SYSTEM_CAMERA -> CameraScreen(
                                onCapture = { mode, zoom -> vm.capturePhoto(mode, zoom) },
                                onRealPhotoCaptured = { vm.importExternalPhoto(it) }
                            )
                            AppCatalog.SYSTEM_GALLERY -> GalleryScreen(
                                shots = gallery,
                                onImportPhoto = { vm.importExternalPhoto(it) }
                            )
                            AppCatalog.SYSTEM_PERF -> PerfMonitorScreen(
                                telemetry = telemetry,
                                settings = settings,
                                benchmark = benchmark,
                                storageUsedGb = storageUsedGb,
                                onBoostRam = { vm.boostRam() },
                                onRunBenchmark = { vm.runBenchmark() },
                                onChangeMode = { mode -> vm.updateSettings { it.copy(performanceMode = mode) } }
                            )
                            AppCatalog.SYSTEM_FILES -> FilesManagerScreen(
                                apps = apps,
                                telemetry = telemetry,
                                storageUsedGb = storageUsedGb,
                                onCleanCache = { vm.cleanStorageCache() }
                            )
                            AppCatalog.SYSTEM_CALC -> CalculatorScreen()
                            AppCatalog.SYSTEM_CLOCK -> ClockScreen()
                            AppCatalog.SYSTEM_NOTES -> NotesScreen(
                                notes = notes,
                                onAddNote = { t, b -> vm.addNote(t, b) },
                                onTogglePin = { vm.togglePinNote(it) },
                                onDeleteNote = { vm.deleteNote(it) }
                            )
                            AppCatalog.SYSTEM_BROWSER -> RealWebBrowserScreen(
                                initialUrl = browserLaunchUrl,
                                realNetwork = realNetwork,
                                onConsumeLaunchUrl = { vm.consumeBrowserLaunchUrl() }
                            )
                            AppCatalog.SYSTEM_WEATHER -> LiveWeatherScreen()
                            AppCatalog.SYSTEM_CONTACTS -> ContactsScreen(
                                contacts = contacts,
                                onAddContact = { n, p, e, r -> vm.addContact(n, p, e, r) },
                                onToggleFavorite = { vm.toggleContactFavorite(it) },
                                onDeleteContact = { vm.deleteContact(it) },
                                onCallPlaced = { num, name -> vm.addCallRecord(num, name) }
                            )
                            AppCatalog.SYSTEM_CALENDAR -> CalendarScreen(
                                events = calendarEvents,
                                onAddEvent = { t, d, m, y, tl, n, c -> vm.addCalendarEvent(t, d, m, y, tl, n, c) },
                                onDeleteEvent = { vm.deleteCalendarEvent(it) }
                            )
                            AppCatalog.SYSTEM_COMPASS -> CompassAndLevelScreen()
                            AppCatalog.SYSTEM_RECORDER -> VoiceRecorderScreen(
                                onRecordingStateChanged = { vm.setVoiceRecordingActive(it) }
                            )
                            AppCatalog.SYSTEM_TRANSLATE -> TranslateScreen(
                                onTranslate = { from, to, text -> vm.translateWithAi(from, to, text) },
                                onSpeak = { text, locale -> vm.speakText(text, locale) },
                                onShowToast = { vm.showToast(it) }
                            )
                            AppCatalog.SYSTEM_HEALTH -> HealthWellnessScreen(
                                health = health,
                                onAddSteps = { vm.addSteps(it) },
                                onAddWater = { vm.addWater(it) },
                                onResetWater = { vm.resetWater() }
                            )
                            AppCatalog.SYSTEM_CONVERTER -> UnitConverterScreen()
                            else -> {
                                val app = apps.find { it.id == current.appId }
                                if (app != null) {
                                    InstalledStoreAppScreen(
                                        app = app,
                                        telemetry = telemetry,
                                        onOpenLiveWeb = { url -> vm.openUrlInBrowser(url) },
                                        onUninstall = {
                                            vm.uninstallApp(app.id)
                                            vm.goHome()
                                        },
                                        onBoostRam = { vm.boostRam() }
                                    )
                                } else {
                                    HomeScreen(
                                        apps = apps,
                                        settings = settings,
                                        telemetry = telemetry,
                                        storageUsedGb = storageUsedGb,
                                        realNetwork = realNetwork,
                                        onOpenApp = { vm.openApp(it) },
                                        onOpenDrawer = { vm.navigateTo(OsScreen.AppDrawer) },
                                        onOpenAssistant = { vm.openAssistant() },
                                        onOpenPerfMonitor = { vm.openApp(AppCatalog.SYSTEM_PERF) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom OS Navigation & Siri-Style AI Orb Bar
            OsBottomGestureBar(
                lightContent = isOverlayLight,
                onBack = { vm.navigateBack() },
                onHome = { vm.goHome() },
                onRecents = {
                    if (screen is OsScreen.Recents) vm.goHome() else vm.navigateTo(OsScreen.Recents)
                },
                onOpenAssistant = { vm.openAssistant() }
            )
        }

        // Developer Options Live FPS / CPU / RAM Overlay HUD
        DeveloperPerfHudOverlay(
            telemetry = telemetry,
            devOptions = devOptions,
            modifier = Modifier.align(Alignment.TopEnd)
        )

        // Notification Center & Control Center Shade
        QuickSettingsShade(
            visible = quickOpen,
            activeTab = shadeTab,
            settings = settings,
            telemetry = telemetry,
            esims = esims,
            realNetwork = realNetwork,
            notifications = notifications,
            onSelectTab = { vm.setShadeTab(it) },
            onDismiss = { vm.toggleQuickSettings(false) },
            onUpdateSettings = { vm.updateSettings(it) },
            onToggleFlashlight = { vm.toggleFlashlight() },
            onBoostRam = { vm.boostRam() },
            onOpenSettings = { vm.navigateTo(OsScreen.SettingsHome) },
            onOpenEsim = { vm.navigateTo(OsScreen.SettingsDetail(SettingsSection.ESIM)) },
            onOpenNotificationApp = { appId ->
                vm.toggleQuickSettings(false)
                if (appId == AppCatalog.SYSTEM_SETTINGS) {
                    vm.navigateTo(OsScreen.SettingsHome)
                } else {
                    vm.openApp(appId)
                }
            },
            onDismissNotification = { vm.dismissNotification(it) },
            onClearNotifications = { vm.clearAllNotifications() },
            onTriggerTestNotification = { vm.triggerSampleNotification() },
            onLockScreen = { vm.lockScreen() }
        )

        // Live Brightness Simulation Scrim (capped so screen never becomes unreadable)
        val dimAlpha = ((1f - settings.brightness) * 0.48f).coerceIn(0f, 0.38f)
        if (dimAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = dimAlpha))
            )
        }

        // Siri-Style Personal AI Voice Assistant Overlay (powered by Firebase AI Logic)
        NovaAssistantOverlay(
            visible = assistantOpen,
            aiState = aiState,
            messages = aiMessages,
            onDismiss = { vm.closeAssistant() },
            onSubmitQuery = { vm.submitAiQuery(it) },
            onSetListening = { vm.setListeningState(it) },
            onStopSpeaking = { vm.stopSpeaking() },
            onClearHistory = { vm.clearAssistantHistory() }
        )

        // Flagship Lock Screen Overlay (with Emergency SOS & Salted SHA-256 PIN)
        FlagshipLockScreen(
            visible = isLocked,
            security = security,
            notifications = notifications,
            flashlightOn = settings.flashlightOn,
            onToggleFlashlight = { vm.toggleFlashlight() },
            onOpenCamera = {
                vm.unlockScreen()
                vm.openApp(AppCatalog.SYSTEM_CAMERA)
            },
            onVerifyPin = { vm.verifyPin(it) },
            onUnlocked = { vm.unlockScreen() }
        )

        // System Toast Notification Pill
        SystemToastBanner(
            message = toast,
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}
