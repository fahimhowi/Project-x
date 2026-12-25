package com.example.ui.screens

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri
import com.example.model.RealNetworkStatus
import com.example.ui.theme.NovaAmber
import com.example.ui.theme.NovaEmerald
import com.example.ui.theme.NovaSapphire
import com.example.util.ExternalIntents
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

private const val DESKTOP_USER_AGENT =
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

private fun configureCookiePersistence(webView: WebView) {
    runCatching {
        val cm = CookieManager.getInstance()
        cm.setAcceptCookie(true)
        cm.setAcceptThirdPartyCookies(webView, true)
    }
}

private fun handleExternalScheme(context: android.content.Context, url: String): Boolean {
    return when {
        url.startsWith("tel:") ||
            url.startsWith("mailto:") ||
            url.startsWith("smsto:") ||
            url.startsWith("sms:") ||
            url.startsWith("whatsapp:") ||
            url.startsWith("fb:") ||
            url.startsWith("fb-messenger:") ||
            url.startsWith("tg:") ||
            url.startsWith("market:") ||
            url.startsWith("intent:") -> {
            runCatching {
                val intent = if (url.startsWith("intent:")) {
                    android.content.Intent.parseUri(url, android.content.Intent.URI_INTENT_SCHEME)
                } else {
                    android.content.Intent(android.content.Intent.ACTION_VIEW, url.toUri())
                }
                intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
            }.isSuccess
        }
        else -> false
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun EmbeddedLiveAppWebView(
    url: String,
    appName: String,
    playPackage: String? = null,
    desktopDefault: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var desktopMode by remember(url) { mutableStateOf(desktopDefault) }
    var progress by remember { mutableIntStateOf(0) }
    var loading by remember { mutableStateOf(false) }
    var currentUrl by remember(url) { mutableStateOf(url) }
    var canGoBack by remember(url) { mutableStateOf(false) }
    var pageError by remember(url) { mutableStateOf<String?>(null) }

    val webView = remember(url) {
        WebView(context).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.databaseEnabled = true
            settings.loadWithOverviewMode = true
            settings.useWideViewPort = true
            settings.builtInZoomControls = true
            settings.displayZoomControls = false
            settings.allowFileAccess = false
            settings.mediaPlaybackRequiresUserGesture = false
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            if (desktopDefault) settings.userAgentString = DESKTOP_USER_AGENT
            configureCookiePersistence(this)
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    val target = request?.url?.toString().orEmpty()
                    if (handleExternalScheme(context, target)) return true
                    return false
                }
                override fun onPageStarted(view: WebView?, u: String?, favicon: Bitmap?) {
                    loading = true
                    pageError = null
                    canGoBack = view?.canGoBack() == true
                    if (!u.isNullOrBlank()) currentUrl = u
                }
                override fun onPageFinished(view: WebView?, u: String?) {
                    loading = false
                    canGoBack = view?.canGoBack() == true
                    if (!u.isNullOrBlank()) currentUrl = u
                    runCatching { CookieManager.getInstance().flush() }
                }
                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: WebResourceError?
                ) {
                    if (request?.isForMainFrame == true) {
                        loading = false
                        pageError = error?.description?.toString()?.takeIf { it.isNotBlank() }
                            ?: "Unable to load $appName"
                    }
                }
            }
            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    progress = newProgress
                }
            }
            loadUrl(url)
        }
    }

    BackHandler(enabled = canGoBack) {
        webView.goBack()
    }

    var previousDesktopMode by remember(url) { mutableStateOf(desktopDefault) }
    LaunchedEffect(desktopMode) {
        if (desktopMode != previousDesktopMode) {
            previousDesktopMode = desktopMode
            val defaultUa = WebSettings.getDefaultUserAgent(context)
            webView.settings.userAgentString = if (desktopMode) DESKTOP_USER_AGENT else defaultUa
            if (webView.url != null) webView.reload()
        }
    }

    DisposableEffect(webView) {
        onDispose {
            runCatching { CookieManager.getInstance().flush() }
            webView.destroy()
        }
    }

    Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { if (webView.canGoBack()) webView.goBack() },
                    enabled = canGoBack
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                IconButton(onClick = {
                    pageError = null
                    webView.reload()
                }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Reload $appName")
                }
                Text(
                    text = if (desktopMode) "$appName • Desktop" else "$appName • Live",
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
                )
                IconButton(onClick = { desktopMode = !desktopMode }) {
                    Icon(
                        if (desktopMode) Icons.Rounded.Smartphone else Icons.Rounded.DesktopWindows,
                        contentDescription = if (desktopMode) "Switch to Mobile View" else "Switch to Desktop View",
                        tint = if (desktopMode) NovaSapphire else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = { ExternalIntents.shareText(context, appName, currentUrl) }) {
                    Icon(Icons.Rounded.Share, contentDescription = "Share link")
                }
                IconButton(
                    onClick = {
                        ExternalIntents.launchRealAppOrFallback(
                            context = context,
                            packageName = playPackage,
                            fallbackQuery = appName,
                            fallbackWebUrl = currentUrl
                        )
                    }
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = "Open real $appName app",
                        tint = NovaEmerald
                    )
                }
            }
        }
        if (loading && progress in 1..99) {
            LinearProgressIndicator(
                progress = { progress / 100f },
                modifier = Modifier.fillMaxWidth().height(3.dp),
                color = NovaSapphire
            )
        }
        pageError?.let { msg ->
            WebErrorBanner(
                message = msg,
                onRetry = {
                    pageError = null
                    webView.reload()
                }
            )
        }
        AndroidView(
            factory = { webView },
            modifier = Modifier.fillMaxWidth().weight(1f)
        )
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun RealWebBrowserScreen(
    initialUrl: String?,
    realNetwork: RealNetworkStatus,
    onConsumeLaunchUrl: () -> Unit
) {
    val context = LocalContext.current
    var urlInput by remember { mutableStateOf(initialUrl ?: "https://www.google.com") }
    var desktopMode by remember { mutableStateOf(false) }
    var progress by remember { mutableIntStateOf(0) }
    var loading by remember { mutableStateOf(false) }
    var canGoBack by remember { mutableStateOf(false) }
    var canGoForward by remember { mutableStateOf(false) }
    var pageError by remember { mutableStateOf<String?>(null) }

    val webView = remember {
        WebView(context).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.databaseEnabled = true
            settings.loadWithOverviewMode = true
            settings.useWideViewPort = true
            settings.builtInZoomControls = true
            settings.displayZoomControls = false
            settings.allowFileAccess = false
            settings.mediaPlaybackRequiresUserGesture = false
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            configureCookiePersistence(this)
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    val target = request?.url?.toString().orEmpty()
                    if (handleExternalScheme(context, target)) return true
                    return false
                }
                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    loading = true
                    pageError = null
                    canGoBack = view?.canGoBack() == true
                    canGoForward = view?.canGoForward() == true
                    if (!url.isNullOrBlank()) urlInput = url
                }
                override fun onPageFinished(view: WebView?, url: String?) {
                    loading = false
                    canGoBack = view?.canGoBack() == true
                    canGoForward = view?.canGoForward() == true
                    if (!url.isNullOrBlank()) urlInput = url
                    runCatching { CookieManager.getInstance().flush() }
                }
                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: WebResourceError?
                ) {
                    if (request?.isForMainFrame == true) {
                        loading = false
                        pageError = error?.description?.toString()?.takeIf { it.isNotBlank() }
                            ?: "Unable to load web page"
                    }
                }
            }
            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    progress = newProgress
                }
            }
            loadUrl(initialUrl ?: "https://www.google.com")
        }
    }

    BackHandler(enabled = canGoBack) {
        webView.goBack()
    }

    LaunchedEffect(initialUrl) {
        if (!initialUrl.isNullOrBlank()) {
            urlInput = initialUrl
            pageError = null
            if (webView.url != initialUrl) {
                webView.loadUrl(initialUrl)
            }
            onConsumeLaunchUrl()
        }
    }

    var previousDesktopMode by remember { mutableStateOf(false) }
    LaunchedEffect(desktopMode) {
        if (desktopMode != previousDesktopMode) {
            previousDesktopMode = desktopMode
            val defaultUa = WebSettings.getDefaultUserAgent(context)
            webView.settings.userAgentString = if (desktopMode) DESKTOP_USER_AGENT else defaultUa
            if (webView.url != null) webView.reload()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { CookieManager.getInstance().flush() }
            webView.destroy()
        }
    }

    fun navigateToInput(raw: String) {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return
        val finalUrl = when {
            trimmed.startsWith("http://") || trimmed.startsWith("https://") -> trimmed
            trimmed.contains(".") && !trimmed.contains(" ") -> "https://$trimmed"
            else -> "https://www.google.com/search?q=${URLEncoder.encode(trimmed, "UTF-8")}"
        }
        urlInput = finalUrl
        pageError = null
        webView.loadUrl(finalUrl)
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // Address & Navigation Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { if (webView.canGoBack()) webView.goBack() },
                enabled = canGoBack
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Browser Back")
            }
            OutlinedTextField(
                value = urlInput,
                onValueChange = { urlInput = it },
                placeholder = { Text("Search Google or type URL…") },
                singleLine = true,
                shape = RoundedCornerShape(22.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = { navigateToInput(urlInput) }),
                modifier = Modifier.weight(1f).testTag("browser_url_input")
            )
            IconButton(onClick = { desktopMode = !desktopMode }) {
                Icon(
                    if (desktopMode) Icons.Rounded.Smartphone else Icons.Rounded.DesktopWindows,
                    contentDescription = "Toggle Desktop Mode",
                    tint = if (desktopMode) NovaSapphire else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = { if (webView.canGoForward()) webView.goForward() },
                enabled = canGoForward
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Browser Forward")
            }
            IconButton(onClick = {
                pageError = null
                webView.reload()
            }) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Reload")
            }
        }

        // Quick Bookmarks Strip (Real Communication & Google Services)
        val bookmarks = listOf(
            "Google" to "https://www.google.com",
            "Facebook" to "https://m.facebook.com",
            "WhatsApp" to "https://web.whatsapp.com",
            "Messenger" to "https://www.messenger.com",
            "YouTube" to "https://m.youtube.com",
            "Gmail" to "https://mail.google.com",
            "Maps" to "https://maps.google.com",
            "Play Store" to "https://play.google.com/store/apps",
            "Wikipedia" to "https://en.m.wikipedia.org"
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(bookmarks) { (title, link) ->
                FilterChip(
                    selected = urlInput.contains(link.removePrefix("https://").removePrefix("www.").removePrefix("m.").substringBefore("/")),
                    onClick = {
                        if (title == "WhatsApp") desktopMode = true
                        navigateToInput(link)
                    },
                    label = { Text(title) },
                    leadingIcon = { Icon(Icons.Rounded.Public, contentDescription = null, modifier = Modifier.size(14.dp)) }
                )
            }
        }

        if (loading && progress in 1..99) {
            LinearProgressIndicator(
                progress = { progress / 100f },
                modifier = Modifier.fillMaxWidth().height(3.dp),
                color = NovaSapphire
            )
        }

        if (!realNetwork.isOnline) {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.errorContainer
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.WifiOff, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Device appears offline — connect host Wi-Fi or mobile data to load live web pages.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        pageError?.let { msg ->
            WebErrorBanner(
                message = msg,
                onRetry = {
                    pageError = null
                    webView.reload()
                }
            )
        }

        AndroidView(
            factory = { webView },
            modifier = Modifier.fillMaxWidth().weight(1f)
        )
    }
}

@Composable
private fun WebErrorBanner(message: String, onRetry: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.errorContainer
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Rounded.WifiOff, contentDescription = null, tint = MaterialTheme.colorScheme.error)
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                maxLines = 2,
                modifier = Modifier.weight(1f)
            )
            Button(onClick = onRetry, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) {
                Text("Retry")
            }
        }
    }
}

private data class CityCoord(val name: String, val lat: Double, val lon: Double)

private data class LiveWeatherData(
    val city: String = "Dhaka",
    val tempC: Int = 28,
    val humidity: Int = 58,
    val windKmh: Int = 12,
    val highC: Int = 31,
    val lowC: Int = 21,
    val condition: String = "Live data ready",
    val isLive: Boolean = false
)

@Composable
fun LiveWeatherScreen() {
    val cities = listOf(
        CityCoord("Dhaka", 23.8103, 90.4125),
        CityCoord("Chittagong", 22.3569, 91.7832),
        CityCoord("Sylhet", 24.8949, 91.8687),
        CityCoord("London", 51.5072, -0.1276),
        CityCoord("New York", 40.7128, -74.0060),
        CityCoord("Tokyo", 35.6762, 139.6503),
        CityCoord("Dubai", 25.2048, 55.2708)
    )
    var selectedCity by remember { mutableStateOf(cities.first()) }
    var data by remember { mutableStateOf(LiveWeatherData()) }
    var loading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val client = remember {
        OkHttpClient.Builder().connectTimeout(7, TimeUnit.SECONDS).readTimeout(7, TimeUnit.SECONDS).build()
    }

    fun fetchWeather(city: CityCoord) {
        scope.launch {
            loading = true
            errorMsg = null
            val fetched = withContext(Dispatchers.IO) {
                runCatching {
                    val url = "https://api.open-meteo.com/v1/forecast?latitude=${city.lat}&longitude=${city.lon}&current=temperature_2m,relative_humidity_2m,wind_speed_10m,weather_code&daily=temperature_2m_max,temperature_2m_min&timezone=auto"
                    val req = Request.Builder().url(url).build()
                    client.newCall(req).execute().use { resp ->
                        if (!resp.isSuccessful) error("HTTP ${resp.code}")
                        val body = resp.body?.string().orEmpty()
                        val json = JSONObject(body)
                        val cur = json.getJSONObject("current")
                        val daily = json.getJSONObject("daily")
                        val code = cur.optInt("weather_code", 0)
                        val desc = when {
                            code == 0 -> "Clear Sky"
                            code in 1..3 -> "Partly Cloudy"
                            code in 45..48 -> "Foggy"
                            code in 51..67 -> "Rain"
                            code in 71..77 -> "Snow"
                            code >= 80 -> "Showers / Storm"
                            else -> "Mild"
                        }
                        LiveWeatherData(
                            city = city.name,
                            tempC = cur.optDouble("temperature_2m", 28.0).toInt(),
                            humidity = cur.optInt("relative_humidity_2m", 60),
                            windKmh = cur.optDouble("wind_speed_10m", 10.0).toInt(),
                            highC = daily.getJSONArray("temperature_2m_max").optDouble(0, 31.0).toInt(),
                            lowC = daily.getJSONArray("temperature_2m_min").optDouble(0, 21.0).toInt(),
                            condition = desc,
                            isLive = true
                        )
                    }
                }
            }
            loading = false
            fetched.onSuccess { data = it }
                .onFailure { errorMsg = "Live weather unavailable offline — showing last snapshot." }
        }
    }

    LaunchedEffect(selectedCity) {
        fetchWeather(selectedCity)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0C4A6E), Color(0xFF091426))))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(selectedCity.name, style = MaterialTheme.typography.headlineLarge.copy(color = Color.White))
                Text(
                    if (data.isLive) "LIVE • Open-Meteo HTTPS" else "Offline Cache",
                    style = MaterialTheme.typography.labelSmall.copy(color = if (data.isLive) NovaEmerald else NovaAmber)
                )
            }
            IconButton(onClick = { fetchWeather(selectedCity) }) {
                if (loading) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                else Icon(Icons.Rounded.Refresh, contentDescription = "Refresh weather", tint = Color.White)
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(cities) { c ->
                FilterChip(
                    selected = selectedCity.name == c.name,
                    onClick = { selectedCity = c },
                    label = { Text(c.name) }
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = NovaAmber, modifier = Modifier.size(64.dp))
            Spacer(Modifier.width(16.dp))
            Column {
                Text("${data.tempC}°C", style = MaterialTheme.typography.displayLarge.copy(color = Color.White))
                Text(
                    "${data.condition} • H ${data.highC}° L ${data.lowC}°",
                    style = MaterialTheme.typography.bodyLarge.copy(color = Color.White.copy(alpha = 0.85f))
                )
            }
        }

        errorMsg?.let { msg ->
            Text(msg, style = MaterialTheme.typography.labelSmall.copy(color = NovaAmber))
        }

        Surface(shape = RoundedCornerShape(22.dp), color = Color.White.copy(alpha = 0.12f)) {
            Row(modifier = Modifier.fillMaxWidth().padding(18.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                WeatherMetric("Humidity", "${data.humidity}%")
                WeatherMetric("Wind", "${data.windKmh} km/h")
                WeatherMetric("High", "${data.highC}°C")
                WeatherMetric("Low", "${data.lowC}°C")
            }
        }
    }
}

@Composable
private fun WeatherMetric(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.7f)))
        Text(value, style = MaterialTheme.typography.titleMedium.copy(color = Color.White))
    }
}
