package com.example.data

import android.content.Context
import androidx.core.content.edit
import com.example.model.AppCategory
import com.example.model.CalendarEvent
import com.example.model.ContactItem
import com.example.model.DeveloperOptionsState
import com.example.model.EsimProfile
import com.example.model.HealthState
import com.example.model.NoteItem
import com.example.model.PerformanceMode
import com.example.model.PhoneApp
import com.example.model.SecurityState
import com.example.model.SystemSettings
import com.example.model.WallpaperId
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import android.util.Base64

class NovaOsStore(context: Context) {
    private val prefs = context.getSharedPreferences("nova_ultra_os_prefs", Context.MODE_PRIVATE)

    fun loadInstalledAppIds(): Set<String> {
        val raw = prefs.getString("installed_ids", null) ?: return emptySet()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { arr.getString(it) }.toSet()
        }.getOrDefault(emptySet())
    }

    fun saveInstalledAppIds(ids: Set<String>) {
        val arr = JSONArray()
        ids.forEach { arr.put(it) }
        prefs.edit { putString("installed_ids", arr.toString()) }
    }

    fun loadUninstalledAppIds(): Set<String> {
        val raw = prefs.getString("uninstalled_ids", null) ?: return emptySet()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { arr.getString(it) }.toSet()
        }.getOrDefault(emptySet())
    }

    fun saveUninstalledAppIds(ids: Set<String>) {
        val arr = JSONArray()
        ids.forEach { arr.put(it) }
        prefs.edit { putString("uninstalled_ids", arr.toString()) }
    }

    fun loadCustomApps(): List<PhoneApp> {
        val raw = prefs.getString("custom_apps", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                PhoneApp(
                    id = obj.getString("id"),
                    name = obj.getString("name"),
                    developer = obj.optString("developer", "Custom Install"),
                    category = AppCategory.entries.find { it.name == obj.optString("category") }
                        ?: AppCategory.TOOLS,
                    sizeMb = obj.optInt("sizeMb", 120),
                    ramMb = obj.optInt("ramMb", 180),
                    rating = obj.optDouble("rating", 4.8).toFloat(),
                    downloads = "Custom",
                    version = obj.optString("version", "1.0.0"),
                    description = obj.optString("description", "Installed via Nova Store."),
                    accentHex = obj.optLong("accentHex", 0xFF38BDF8),
                    secondaryHex = obj.optLong("secondaryHex", 0xFF6366F1),
                    iconKey = "custom",
                    isSystem = false,
                    isInstalled = true,
                    isCustomSideload = true
                )
            }
        }.getOrDefault(emptyList())
    }

    fun saveCustomApps(apps: List<PhoneApp>) {
        val arr = JSONArray()
        apps.filter { it.isCustomSideload }.forEach { app ->
            arr.put(
                JSONObject().apply {
                    put("id", app.id)
                    put("name", app.name)
                    put("developer", app.developer)
                    put("category", app.category.name)
                    put("sizeMb", app.sizeMb)
                    put("ramMb", app.ramMb)
                    put("rating", app.rating.toDouble())
                    put("version", app.version)
                    put("description", app.description)
                    put("accentHex", app.accentHex)
                    put("secondaryHex", app.secondaryHex)
                }
            )
        }
        prefs.edit { putString("custom_apps", arr.toString()) }
    }

    fun loadEsims(): List<EsimProfile> {
        val raw = prefs.getString("esim_profiles", null) ?: return AppCatalog.initialEsims
        return runCatching {
            val arr = JSONArray(raw)
            if (arr.length() == 0) return AppCatalog.initialEsims
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                EsimProfile(
                    id = o.getString("id"),
                    carrierName = o.getString("carrierName"),
                    phoneNumber = o.getString("phoneNumber"),
                    iccid = o.getString("iccid"),
                    planLabel = o.getString("planLabel"),
                    dataUsedGb = o.optDouble("dataUsedGb", 0.0).toFloat(),
                    dataTotalGb = o.optDouble("dataTotalGb", 100.0).toFloat(),
                    signalBars = o.optInt("signalBars", 4),
                    is5g = o.optBoolean("is5g", true),
                    isActive = o.optBoolean("isActive", true),
                    isDefaultData = o.optBoolean("isDefaultData", false),
                    isDefaultCall = o.optBoolean("isDefaultCall", false),
                    isEsim = o.optBoolean("isEsim", true),
                    accentHex = o.optLong("accentHex", 0xFF38BDF8)
                )
            }
        }.getOrDefault(AppCatalog.initialEsims)
    }

    fun saveEsims(list: List<EsimProfile>) {
        val arr = JSONArray()
        list.forEach { e ->
            arr.put(
                JSONObject().apply {
                    put("id", e.id)
                    put("carrierName", e.carrierName)
                    put("phoneNumber", e.phoneNumber)
                    put("iccid", e.iccid)
                    put("planLabel", e.planLabel)
                    put("dataUsedGb", e.dataUsedGb.toDouble())
                    put("dataTotalGb", e.dataTotalGb.toDouble())
                    put("signalBars", e.signalBars)
                    put("is5g", e.is5g)
                    put("isActive", e.isActive)
                    put("isDefaultData", e.isDefaultData)
                    put("isDefaultCall", e.isDefaultCall)
                    put("isEsim", e.isEsim)
                    put("accentHex", e.accentHex)
                }
            )
        }
        prefs.edit { putString("esim_profiles", arr.toString()) }
    }

    fun loadSettings(): SystemSettings {
        val raw = prefs.getString("system_settings", null) ?: return SystemSettings()
        return runCatching {
            val o = JSONObject(raw)
            SystemSettings(
                wifiEnabled = o.optBoolean("wifiEnabled", true),
                wifiNetwork = o.optString("wifiNetwork", "NovaFiber-6E 5GHz"),
                bluetoothEnabled = o.optBoolean("bluetoothEnabled", true),
                mobileData5g = o.optBoolean("mobileData5g", true),
                hotspotEnabled = o.optBoolean("hotspotEnabled", false),
                privateDnsEnabled = o.optBoolean("privateDnsEnabled", true),
                airplaneMode = o.optBoolean("airplaneMode", false),
                flashlightOn = false,
                dndEnabled = o.optBoolean("dndEnabled", false),
                autoRotate = o.optBoolean("autoRotate", true),
                darkMode = o.optBoolean("darkMode", true),
                brightness = o.optDouble("brightness", 0.85).toFloat(),
                mediaVolume = o.optDouble("mediaVolume", 0.72).toFloat(),
                hapticsEnabled = o.optBoolean("hapticsEnabled", true),
                refreshRateHz = o.optInt("refreshRateHz", 120),
                wallpaperId = WallpaperId.entries.find { it.name == o.optString("wallpaperId") }
                    ?: WallpaperId.AURORA,
                performanceMode = PerformanceMode.entries.find { it.name == o.optString("performanceMode") }
                    ?: PerformanceMode.BALANCED,
                ramExpansionGb = o.optInt("ramExpansionGb", 4),
                autoSpeakAi = o.optBoolean("autoSpeakAi", true),
                deviceName = o.optString("deviceName", "Nova Ultra 5G"),
                ownerName = o.optString("ownerName", "Nova User")
            )
        }.getOrDefault(SystemSettings())
    }

    fun saveSettings(s: SystemSettings) {
        val o = JSONObject().apply {
            put("wifiEnabled", s.wifiEnabled)
            put("wifiNetwork", s.wifiNetwork)
            put("bluetoothEnabled", s.bluetoothEnabled)
            put("mobileData5g", s.mobileData5g)
            put("hotspotEnabled", s.hotspotEnabled)
            put("privateDnsEnabled", s.privateDnsEnabled)
            put("airplaneMode", s.airplaneMode)
            put("dndEnabled", s.dndEnabled)
            put("autoRotate", s.autoRotate)
            put("darkMode", s.darkMode)
            put("brightness", s.brightness.toDouble())
            put("mediaVolume", s.mediaVolume.toDouble())
            put("hapticsEnabled", s.hapticsEnabled)
            put("refreshRateHz", s.refreshRateHz)
            put("wallpaperId", s.wallpaperId.name)
            put("performanceMode", s.performanceMode.name)
            put("ramExpansionGb", s.ramExpansionGb)
            put("autoSpeakAi", s.autoSpeakAi)
            put("deviceName", s.deviceName)
            put("ownerName", s.ownerName)
        }
        prefs.edit { putString("system_settings", o.toString()) }
    }

    fun loadDevOptions(): DeveloperOptionsState {
        val raw = prefs.getString("dev_options", null) ?: return DeveloperOptionsState()
        return runCatching {
            val o = JSONObject(raw)
            DeveloperOptionsState(
                unlocked = o.optBoolean("unlocked", true),
                enabled = o.optBoolean("enabled", true),
                usbDebugging = o.optBoolean("usbDebugging", false),
                wirelessDebugging = o.optBoolean("wirelessDebugging", true),
                animationScale = o.optDouble("animationScale", 1.0).toFloat(),
                showPerfHud = o.optBoolean("showPerfHud", false),
                force120Hz = o.optBoolean("force120Hz", true),
                showGpuBars = o.optBoolean("showGpuBars", false),
                showTouches = o.optBoolean("showTouches", false),
                stayAwake = o.optBoolean("stayAwake", false),
                oemUnlocking = o.optBoolean("oemUnlocking", false),
                backgroundLimit = o.optString("backgroundLimit", "Standard limit"),
                loggerBuffer = o.optString("loggerBuffer", "4M"),
                btCodec = o.optString("btCodec", "LDAC Hi-Res")
            )
        }.getOrDefault(DeveloperOptionsState())
    }

    fun saveDevOptions(d: DeveloperOptionsState) {
        val o = JSONObject().apply {
            put("unlocked", d.unlocked)
            put("enabled", d.enabled)
            put("usbDebugging", d.usbDebugging)
            put("wirelessDebugging", d.wirelessDebugging)
            put("animationScale", d.animationScale.toDouble())
            put("showPerfHud", d.showPerfHud)
            put("force120Hz", d.force120Hz)
            put("showGpuBars", d.showGpuBars)
            put("showTouches", d.showTouches)
            put("stayAwake", d.stayAwake)
            put("oemUnlocking", d.oemUnlocking)
            put("backgroundLimit", d.backgroundLimit)
            put("loggerBuffer", d.loggerBuffer)
            put("btCodec", d.btCodec)
        }
        prefs.edit { putString("dev_options", o.toString()) }
    }

    fun loadNotes(): List<NoteItem> {
        val raw = prefs.getString("notes", null) ?: return AppCatalog.initialNotes
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                NoteItem(
                    id = o.getString("id"),
                    title = o.getString("title"),
                    content = o.getString("content"),
                    timestamp = o.getLong("timestamp"),
                    pinned = o.optBoolean("pinned", false)
                )
            }
        }.getOrDefault(AppCatalog.initialNotes)
    }

    fun saveNotes(notes: List<NoteItem>) {
        val arr = JSONArray()
        notes.forEach { n ->
            arr.put(
                JSONObject().apply {
                    put("id", n.id)
                    put("title", n.title)
                    put("content", n.content)
                    put("timestamp", n.timestamp)
                    put("pinned", n.pinned)
                }
            )
        }
        prefs.edit { putString("notes", arr.toString()) }
    }

    fun loadContacts(): List<ContactItem> {
        val raw = prefs.getString("contacts", null) ?: return AppCatalog.initialContacts
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                ContactItem(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    phone = o.getString("phone"),
                    email = o.optString("email", ""),
                    relation = o.optString("relation", "Mobile"),
                    favorite = o.optBoolean("favorite", false),
                    accentHex = o.optLong("accentHex", 0xFF38BDF8)
                )
            }
        }.getOrDefault(AppCatalog.initialContacts)
    }

    fun saveContacts(list: List<ContactItem>) {
        val arr = JSONArray()
        list.forEach { c ->
            arr.put(
                JSONObject().apply {
                    put("id", c.id)
                    put("name", c.name)
                    put("phone", c.phone)
                    put("email", c.email)
                    put("relation", c.relation)
                    put("favorite", c.favorite)
                    put("accentHex", c.accentHex)
                }
            )
        }
        prefs.edit { putString("contacts", arr.toString()) }
    }

    fun loadCalendarEvents(): List<CalendarEvent> {
        val raw = prefs.getString("calendar_events", null) ?: return AppCatalog.initialCalendarEvents()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                CalendarEvent(
                    id = o.getString("id"),
                    title = o.getString("title"),
                    dayOfMonth = o.getInt("dayOfMonth"),
                    month = o.getInt("month"),
                    year = o.getInt("year"),
                    timeLabel = o.optString("timeLabel", "All day"),
                    note = o.optString("note", ""),
                    accentHex = o.optLong("accentHex", 0xFF38BDF8)
                )
            }
        }.getOrDefault(AppCatalog.initialCalendarEvents())
    }

    fun saveCalendarEvents(list: List<CalendarEvent>) {
        val arr = JSONArray()
        list.forEach { e ->
            arr.put(
                JSONObject().apply {
                    put("id", e.id)
                    put("title", e.title)
                    put("dayOfMonth", e.dayOfMonth)
                    put("month", e.month)
                    put("year", e.year)
                    put("timeLabel", e.timeLabel)
                    put("note", e.note)
                    put("accentHex", e.accentHex)
                }
            )
        }
        prefs.edit { putString("calendar_events", arr.toString()) }
    }

    fun loadHealth(): HealthState {
        return HealthState(
            stepsToday = prefs.getInt("health_steps", 0),
            stepGoal = prefs.getInt("health_step_goal", 8000),
            waterMl = prefs.getInt("health_water", 1000),
            waterGoalMl = prefs.getInt("health_water_goal", 2500)
        )
    }

    fun saveHealth(h: HealthState) {
        prefs.edit {
            putInt("health_steps", h.stepsToday)
            putInt("health_step_goal", h.stepGoal)
            putInt("health_water", h.waterMl)
            putInt("health_water_goal", h.waterGoalMl)
        }
    }

    fun loadAppUsageCounts(): Map<String, Int> {
        val raw = prefs.getString("app_usage_counts", null) ?: return emptyMap()
        return runCatching {
            val o = JSONObject(raw)
            buildMap {
                o.keys().forEach { k -> put(k, o.optInt(k, 0)) }
            }
        }.getOrDefault(emptyMap())
    }

    fun saveAppUsageCounts(counts: Map<String, Int>) {
        val o = JSONObject()
        counts.forEach { (k, v) -> o.put(k, v) }
        prefs.edit { putString("app_usage_counts", o.toString()) }
    }

    fun loadSecurity(): SecurityState = SecurityState(
        pinEnabled = prefs.getBoolean("sec_pin_enabled", false),
        pinSalt = prefs.getString("sec_pin_salt", "").orEmpty(),
        pinHash = prefs.getString("sec_pin_hash", "").orEmpty(),
        lockOnResume = prefs.getBoolean("sec_lock_resume", false),
        alwaysOnClock = prefs.getBoolean("sec_aod", true)
    )

    fun saveSecurity(s: SecurityState) {
        prefs.edit {
            putBoolean("sec_pin_enabled", s.pinEnabled)
            putString("sec_pin_salt", s.pinSalt)
            putString("sec_pin_hash", s.pinHash)
            putBoolean("sec_lock_resume", s.lockOnResume)
            putBoolean("sec_aod", s.alwaysOnClock)
        }
    }

    fun hashPin(pin: String, saltBase64: String? = null): Pair<String, String> {
        val saltBytes = if (saltBase64.isNullOrBlank()) {
            ByteArray(16).also { SecureRandom().nextBytes(it) }
        } else {
            Base64.decode(saltBase64, Base64.NO_WRAP)
        }
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(saltBytes)
        val hashed = digest.digest(pin.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(saltBytes, Base64.NO_WRAP) to
            Base64.encodeToString(hashed, Base64.NO_WRAP)
    }
}
