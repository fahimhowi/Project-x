package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DeveloperMode
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.HeadsetMic
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PhoneApp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun appIconVector(iconKey: String): ImageVector = when (iconKey) {
    "settings" -> Icons.Rounded.Settings
    "phone" -> Icons.Rounded.Phone
    "perf" -> Icons.Rounded.Speed
    "dev" -> Icons.Rounded.DeveloperMode
    "headset" -> Icons.Rounded.HeadsetMic
    "game" -> Icons.Rounded.SportsEsports
    "sparkles_game" -> Icons.Rounded.AutoAwesome
    "target" -> Icons.Rounded.GpsFixed
    "speed" -> Icons.Rounded.DirectionsCar
    "cube" -> Icons.Rounded.ViewInAr
    "code" -> Icons.Rounded.Code
    "doc" -> Icons.Rounded.Description
    "edit_video" -> Icons.Rounded.Videocam
    "palette" -> Icons.Rounded.Palette
    "design" -> Icons.Rounded.Brush
    "book" -> Icons.Rounded.Book
    "ai" -> Icons.Rounded.AutoAwesome
    "zoom" -> Icons.Rounded.Videocam
    "contacts" -> Icons.Rounded.Phone
    else -> Icons.Rounded.Apps
}

@Composable
fun PhoneAppIcon(
    app: PhoneApp,
    size: Dp = 54.dp,
    modifier: Modifier = Modifier
) {
    val corner = size * 0.26f
    val shape = RoundedCornerShape(corner)
    val fontScale = size.value / 54f

    val isWhiteTile = app.iconKey in setOf("store", "gmail", "maps", "gallery", "browser", "calendar", "health")

    Box(
        modifier = modifier
            .size(size)
            .shadow(elevation = 6.dp, shape = shape, clip = false)
            .clip(shape)
            .background(
                when {
                    app.iconKey == "facebook" -> Brush.verticalGradient(listOf(Color(0xFF1E88FF), Color(0xFF1877F2)))
                    app.iconKey == "messenger" -> Brush.linearGradient(listOf(Color(0xFF00B2FF), Color(0xFFA033FF), Color(0xFFFF5280)))
                    app.iconKey == "chat" -> Brush.verticalGradient(listOf(Color(0xFF39E678), Color(0xFF1EBE5D)))
                    app.iconKey == "photo_social" -> Brush.linearGradient(
                        listOf(Color(0xFF515BD4), Color(0xFFDD2A7B), Color(0xFFF58529), Color(0xFFFEDA77)),
                        start = Offset(0f, 0f),
                        end = Offset(140f, 140f)
                    )
                    app.iconKey == "video" -> Brush.verticalGradient(listOf(Color(0xFFFF1E1E), Color(0xFFDC0000)))
                    app.iconKey == "music" -> Brush.verticalGradient(listOf(Color(0xFF22C55E), Color(0xFF16A34A)))
                    app.iconKey == "send" -> Brush.verticalGradient(listOf(Color(0xFF37B7F4), Color(0xFF1D96D2)))
                    app.iconKey == "reel" -> Brush.verticalGradient(listOf(Color(0xFF141418), Color(0xFF050507)))
                    app.iconKey == "x_social" -> Brush.verticalGradient(listOf(Color(0xFF1C1F26), Color(0xFF05070A)))
                    app.iconKey == "snapchat" -> Brush.verticalGradient(listOf(Color(0xFFFFFC00), Color(0xFFF5E600)))
                    app.iconKey == "linkedin" -> Brush.verticalGradient(listOf(Color(0xFF0A66C2), Color(0xFF004182)))
                    app.iconKey == "netflix" -> Brush.verticalGradient(listOf(Color(0xFF18181B), Color(0xFF09090B)))
                    app.iconKey == "camera" -> Brush.verticalGradient(listOf(Color(0xFF334155), Color(0xFF0F172A)))
                    app.iconKey == "calc" -> Brush.verticalGradient(listOf(Color(0xFF1E293B), Color(0xFF0F172A)))
                    app.iconKey == "clock" -> Brush.verticalGradient(listOf(Color(0xFF0F172A), Color(0xFF020617)))
                    app.iconKey == "notes" -> Brush.verticalGradient(listOf(Color(0xFFFFFBEB), Color(0xFFFEF3C7)))
                    app.iconKey == "weather" -> Brush.verticalGradient(listOf(Color(0xFF38BDF8), Color(0xFF0284C7)))
                    app.iconKey == "messages" -> Brush.verticalGradient(listOf(Color(0xFF4ADE80), Color(0xFF16A34A)))
                    app.iconKey == "phone" -> Brush.verticalGradient(listOf(Color(0xFF22C55E), Color(0xFF15803D)))
                    app.iconKey == "zoom" -> Brush.verticalGradient(listOf(Color(0xFF4BA1FF), Color(0xFF2D8CFF)))
                    app.iconKey == "contacts" -> Brush.verticalGradient(listOf(Color(0xFF0EA5E9), Color(0xFF1D4ED8)))
                    app.iconKey == "compass" -> Brush.verticalGradient(listOf(Color(0xFF1E293B), Color(0xFF020617)))
                    app.iconKey == "recorder" -> Brush.verticalGradient(listOf(Color(0xFFFB7185), Color(0xFFE11D48)))
                    app.iconKey == "translate" -> Brush.linearGradient(listOf(Color(0xFF2563EB), Color(0xFF06B6D4)))
                    app.iconKey == "converter" -> Brush.linearGradient(listOf(Color(0xFF7C3AED), Color(0xFF06B6D4)))
                    isWhiteTile -> Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF1F5F9)))
                    else -> Brush.linearGradient(
                        colors = listOf(Color(app.accentHex), Color(app.secondaryHex)),
                        start = Offset(0f, 0f),
                        end = Offset(120f, 120f)
                    )
                }
            )
            .border(
                width = 0.8.dp,
                color = if (isWhiteTile) Color(0x22000000) else Color.White.copy(alpha = 0.24f),
                shape = shape
            ),
        contentAlignment = Alignment.Center
    ) {
        when (app.iconKey) {
            "store" -> Canvas(modifier = Modifier.fillMaxSize()) { drawPlayStorePrism() }
            "chat" -> Canvas(modifier = Modifier.fillMaxSize()) { drawWhatsAppGlyph() }
            "facebook" -> Text(
                text = "f",
                color = Color.White,
                fontSize = (40f * fontScale).sp,
                fontWeight = FontWeight.ExtraBold
            )
            "messenger" -> Canvas(modifier = Modifier.fillMaxSize()) { drawMessengerGlyph() }
            "photo_social" -> Canvas(modifier = Modifier.fillMaxSize()) { drawInstagramGlyph() }
            "video" -> Canvas(modifier = Modifier.fillMaxSize()) { drawYouTubeGlyph() }
            "music" -> Canvas(modifier = Modifier.fillMaxSize()) { drawSpotifyGlyph() }
            "send" -> Canvas(modifier = Modifier.fillMaxSize()) { drawTelegramGlyph() }
            "reel" -> Canvas(modifier = Modifier.fillMaxSize()) { drawTikTokGlyph() }
            "x_social" -> Text(
                text = "𝕏",
                color = Color.White,
                fontSize = (31f * fontScale).sp,
                fontWeight = FontWeight.Bold
            )
            "snapchat" -> Canvas(modifier = Modifier.fillMaxSize()) { drawSnapchatGlyph() }
            "linkedin" -> Text(
                text = "in",
                color = Color.White,
                fontSize = (28f * fontScale).sp,
                fontWeight = FontWeight.ExtraBold
            )
            "netflix" -> Text(
                text = "N",
                color = Color(0xFFE50914),
                fontSize = (36f * fontScale).sp,
                fontWeight = FontWeight.Black
            )
            "gmail" -> Canvas(modifier = Modifier.fillMaxSize()) { drawGmailGlyph() }
            "maps" -> Canvas(modifier = Modifier.fillMaxSize()) { drawMapsPinGlyph() }
            "gallery" -> Canvas(modifier = Modifier.fillMaxSize()) { drawGalleryPinwheel() }
            "browser" -> Canvas(modifier = Modifier.fillMaxSize()) { drawBrowserRing() }
            "camera" -> Canvas(modifier = Modifier.fillMaxSize()) { drawCameraLensGlyph() }
            "messages" -> Canvas(modifier = Modifier.fillMaxSize()) { drawMessagesBubbleGlyph() }
            "weather" -> Canvas(modifier = Modifier.fillMaxSize()) { drawWeatherSunCloud() }
            "calc" -> Canvas(modifier = Modifier.fillMaxSize()) { drawCalculatorGlyph() }
            "clock" -> Canvas(modifier = Modifier.fillMaxSize()) { drawClockDialGlyph() }
            "notes" -> Canvas(modifier = Modifier.fillMaxSize()) { drawNotesGlyph() }
            "files" -> Canvas(modifier = Modifier.fillMaxSize()) { drawFilesFolderGlyph() }
            "wikipedia" -> Text(
                text = "W",
                color = Color.White,
                fontSize = (30f * fontScale).sp,
                fontWeight = FontWeight.Bold
            )
            "contacts" -> Canvas(modifier = Modifier.fillMaxSize()) { drawContactsGlyph() }
            "calendar" -> Canvas(modifier = Modifier.fillMaxSize()) { drawCalendarGlyph() }
            "compass" -> Canvas(modifier = Modifier.fillMaxSize()) { drawCompassGlyph() }
            "recorder" -> Canvas(modifier = Modifier.fillMaxSize()) { drawRecorderGlyph() }
            "translate" -> Text(
                text = "A文",
                color = Color.White,
                fontSize = (20f * fontScale).sp,
                fontWeight = FontWeight.ExtraBold
            )
            "health" -> Canvas(modifier = Modifier.fillMaxSize()) { drawHealthHeartGlyph() }
            "converter" -> Text(
                text = "⇄",
                color = Color.White,
                fontSize = (30f * fontScale).sp,
                fontWeight = FontWeight.Bold
            )
            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.White.copy(alpha = 0.22f), Color.Transparent)
                            )
                        )
                )
                Icon(
                    imageVector = appIconVector(app.iconKey),
                    contentDescription = app.name,
                    tint = Color.White,
                    modifier = Modifier.size(size * 0.52f)
                )
            }
        }
    }
}

private fun DrawScope.drawPlayStorePrism() {
    val w = size.width
    val h = size.height
    val left = w * 0.27f
    val right = w * 0.78f
    val top = h * 0.21f
    val bottom = h * 0.79f
    val midY = h * 0.50f
    val innerX = w * 0.56f

    // Blue left triangle
    drawPath(Path().apply {
        moveTo(left, top)
        lineTo(innerX, midY)
        lineTo(left, bottom)
        close()
    }, color = Color(0xFF4285F4))
    // Green top
    drawPath(Path().apply {
        moveTo(left, top)
        lineTo(w * 0.65f, h * 0.40f)
        lineTo(innerX, midY)
        close()
    }, color = Color(0xFF34A853))
    // Red bottom
    drawPath(Path().apply {
        moveTo(left, bottom)
        lineTo(w * 0.65f, h * 0.60f)
        lineTo(innerX, midY)
        close()
    }, color = Color(0xFFEA4335))
    // Yellow tip
    drawPath(Path().apply {
        moveTo(w * 0.65f, h * 0.40f)
        lineTo(right, midY)
        lineTo(w * 0.65f, h * 0.60f)
        lineTo(innerX, midY)
        close()
    }, color = Color(0xFFFBBC05))
}

private fun DrawScope.drawWhatsAppGlyph() {
    val w = size.width
    val h = size.height
    val cx = w * 0.50f
    val cy = h * 0.48f
    val r = w * 0.29f
    // Outer white bubble ring
    drawCircle(color = Color.White, radius = r, center = Offset(cx, cy), style = Stroke(width = w * 0.085f))
    // Speech tail
    drawPath(Path().apply {
        moveTo(cx - r * 0.55f, cy + r * 0.62f)
        lineTo(cx - r * 0.96f, cy + r * 1.06f)
        lineTo(cx - r * 0.05f, cy + r * 0.88f)
        close()
    }, color = Color.White)
    // Inner phone handset arc
    val phonePath = Path().apply {
        moveTo(cx - w * 0.12f, cy - h * 0.11f)
        quadraticTo(cx - w * 0.15f, cy + h * 0.12f, cx + w * 0.12f, cy + h * 0.12f)
    }
    drawPath(phonePath, color = Color.White, style = Stroke(width = w * 0.09f, cap = StrokeCap.Round))
    drawCircle(Color.White, radius = w * 0.055f, center = Offset(cx - w * 0.10f, cy - h * 0.10f))
    drawCircle(Color.White, radius = w * 0.055f, center = Offset(cx + w * 0.11f, cy + h * 0.10f))
}

private fun DrawScope.drawMessengerGlyph() {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.48f
    drawOval(
        color = Color.White,
        topLeft = Offset(cx - w * 0.30f, cy - h * 0.27f),
        size = Size(w * 0.60f, h * 0.53f)
    )
    drawPath(Path().apply {
        moveTo(cx - w * 0.16f, cy + h * 0.18f)
        lineTo(cx - w * 0.22f, cy + h * 0.32f)
        lineTo(cx - w * 0.02f, cy + h * 0.23f)
        close()
    }, color = Color.White)
    // Lightning bolt cutout
    drawPath(Path().apply {
        moveTo(cx - w * 0.16f, cy + h * 0.06f)
        lineTo(cx - w * 0.02f, cy - h * 0.09f)
        lineTo(cx + w * 0.03f, cy - h * 0.01f)
        lineTo(cx + w * 0.16f, cy - h * 0.08f)
        lineTo(cx + w * 0.02f, cy + h * 0.08f)
        lineTo(cx - w * 0.03f, cy + h * 0.01f)
        close()
    }, color = Color(0xFF9333EA))
}

private fun DrawScope.drawInstagramGlyph() {
    val w = size.width
    val h = size.height
    val pad = w * 0.21f
    drawRoundRect(
        color = Color.White,
        topLeft = Offset(pad, pad),
        size = Size(w - pad * 2, h - pad * 2),
        cornerRadius = CornerRadius(w * 0.17f, w * 0.17f),
        style = Stroke(width = w * 0.075f)
    )
    drawCircle(
        color = Color.White,
        radius = w * 0.145f,
        center = Offset(w * 0.5f, h * 0.5f),
        style = Stroke(width = w * 0.075f)
    )
    drawCircle(
        color = Color.White,
        radius = w * 0.042f,
        center = Offset(w * 0.66f, h * 0.34f)
    )
}

private fun DrawScope.drawYouTubeGlyph() {
    val w = size.width
    val h = size.height
    val path = Path().apply {
        moveTo(w * 0.41f, h * 0.32f)
        lineTo(w * 0.68f, h * 0.50f)
        lineTo(w * 0.41f, h * 0.68f)
        close()
    }
    drawPath(path, color = Color.White)
}

private fun DrawScope.drawSpotifyGlyph() {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val arcStroke = Stroke(width = w * 0.075f, cap = StrokeCap.Round)
    drawArc(Color(0xFF0A0A0A), 205f, 130f, false, Offset(cx - w * 0.30f, h * 0.30f), Size(w * 0.60f, h * 0.48f), style = arcStroke)
    drawArc(Color(0xFF0A0A0A), 205f, 130f, false, Offset(cx - w * 0.24f, h * 0.43f), Size(w * 0.48f, h * 0.40f), style = arcStroke)
    drawArc(Color(0xFF0A0A0A), 208f, 124f, false, Offset(cx - w * 0.18f, h * 0.56f), Size(w * 0.36f, h * 0.32f), style = arcStroke)
}

private fun DrawScope.drawTelegramGlyph() {
    val w = size.width
    val h = size.height
    val plane = Path().apply {
        moveTo(w * 0.78f, h * 0.26f)
        lineTo(w * 0.20f, h * 0.49f)
        lineTo(w * 0.41f, h * 0.57f)
        lineTo(w * 0.66f, h * 0.38f)
        lineTo(w * 0.48f, h * 0.61f)
        lineTo(w * 0.64f, h * 0.74f)
        close()
    }
    drawPath(plane, color = Color.White)
}

private fun DrawScope.drawTikTokGlyph() {
    val w = size.width
    val h = size.height
    val stroke = Stroke(width = w * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    // Cyan offset
    val cOff = -w * 0.03f
    drawCircle(Color(0xFF25F4EE), w * 0.11f, Offset(w * 0.41f + cOff, h * 0.63f + cOff), style = stroke)
    drawLine(Color(0xFF25F4EE), Offset(w * 0.52f + cOff, h * 0.63f + cOff), Offset(w * 0.52f + cOff, h * 0.26f + cOff), strokeWidth = w * 0.085f, cap = StrokeCap.Round)
    // Magenta offset
    val mOff = w * 0.03f
    drawCircle(Color(0xFFFE2C55), w * 0.11f, Offset(w * 0.41f + mOff, h * 0.63f + mOff), style = stroke)
    drawLine(Color(0xFFFE2C55), Offset(w * 0.52f + mOff, h * 0.63f + mOff), Offset(w * 0.52f + mOff, h * 0.26f + mOff), strokeWidth = w * 0.085f, cap = StrokeCap.Round)
    // White core note
    drawCircle(Color.White, w * 0.11f, Offset(w * 0.41f, h * 0.63f), style = stroke)
    drawPath(Path().apply {
        moveTo(w * 0.52f, h * 0.63f)
        lineTo(w * 0.52f, h * 0.26f)
        quadraticTo(w * 0.56f, h * 0.38f, w * 0.69f, h * 0.39f)
    }, color = Color.White, style = stroke)
}

private fun DrawScope.drawSnapchatGlyph() {
    val w = size.width
    val h = size.height
    val ghost = Path().apply {
        moveTo(w * 0.50f, h * 0.22f)
        cubicTo(w * 0.68f, h * 0.22f, w * 0.68f, h * 0.42f, w * 0.66f, h * 0.50f)
        lineTo(w * 0.77f, h * 0.56f)
        lineTo(w * 0.67f, h * 0.62f)
        quadraticTo(w * 0.75f, h * 0.72f, w * 0.62f, h * 0.74f)
        quadraticTo(w * 0.50f, h * 0.79f, w * 0.38f, h * 0.74f)
        quadraticTo(w * 0.25f, h * 0.72f, w * 0.33f, h * 0.62f)
        lineTo(w * 0.23f, h * 0.56f)
        lineTo(w * 0.34f, h * 0.50f)
        cubicTo(w * 0.32f, h * 0.42f, w * 0.32f, h * 0.22f, w * 0.50f, h * 0.22f)
        close()
    }
    drawPath(ghost, color = Color.White)
    drawPath(ghost, color = Color(0xFF111827), style = Stroke(width = w * 0.048f, join = StrokeJoin.Round))
}

private fun DrawScope.drawGmailGlyph() {
    val w = size.width
    val h = size.height
    val strokeW = w * 0.12f
    // Blue left pillar
    drawLine(Color(0xFF4285F4), Offset(w * 0.22f, h * 0.33f), Offset(w * 0.22f, h * 0.72f), strokeW, cap = StrokeCap.Round)
    // Green right pillar
    drawLine(Color(0xFF34A853), Offset(w * 0.78f, h * 0.33f), Offset(w * 0.78f, h * 0.72f), strokeW, cap = StrokeCap.Round)
    // Red M wings
    drawLine(Color(0xFFEA4335), Offset(w * 0.22f, h * 0.33f), Offset(w * 0.50f, h * 0.54f), strokeW, cap = StrokeCap.Round)
    drawLine(Color(0xFFFBBC05), Offset(w * 0.78f, h * 0.33f), Offset(w * 0.50f, h * 0.54f), strokeW, cap = StrokeCap.Round)
}

private fun DrawScope.drawMapsPinGlyph() {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.40f
    // Red top pin
    val pin = Path().apply {
        moveTo(cx, h * 0.80f)
        cubicTo(w * 0.76f, h * 0.56f, w * 0.74f, h * 0.20f, cx, h * 0.20f)
        cubicTo(w * 0.26f, h * 0.20f, w * 0.24f, h * 0.56f, cx, h * 0.80f)
        close()
    }
    drawPath(pin, color = Color(0xFFEA4335))
    drawArc(Color(0xFF34A853), 10f, 100f, false, Offset(cx - w * 0.20f, cy - h * 0.14f), Size(w * 0.40f, h * 0.40f), style = Stroke(w * 0.08f))
    drawArc(Color(0xFFFBBC05), 115f, 100f, false, Offset(cx - w * 0.20f, cy - h * 0.14f), Size(w * 0.40f, h * 0.40f), style = Stroke(w * 0.08f))
    drawArc(Color(0xFF4285F4), 220f, 120f, false, Offset(cx - w * 0.20f, cy - h * 0.14f), Size(w * 0.40f, h * 0.40f), style = Stroke(w * 0.08f))
    drawCircle(Color.White, radius = w * 0.105f, center = Offset(cx, cy))
}

private fun DrawScope.drawGalleryPinwheel() {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f
    val r = w * 0.16f
    // 4 colorful photo petals
    drawOval(Color(0xFFEA4335), Offset(cx - r * 0.9f, cy - r * 1.95f), Size(r * 1.8f, r * 1.9f))
    drawOval(Color(0xFFFBBC05), Offset(cx + r * 0.05f, cy - r * 0.9f), Size(r * 1.9f, r * 1.8f))
    drawOval(Color(0xFF34A853), Offset(cx - r * 0.9f, cy + r * 0.05f), Size(r * 1.8f, r * 1.9f))
    drawOval(Color(0xFF4285F4), Offset(cx - r * 1.95f, cy - r * 0.9f), Size(r * 1.9f, r * 1.8f))
    drawCircle(Color.White, radius = w * 0.055f, center = Offset(cx, cy))
}

private fun DrawScope.drawBrowserRing() {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f
    val ringR = w * 0.27f
    val sw = w * 0.135f
    val rect = Rect(cx - ringR, cy - ringR, cx + ringR, cy + ringR)
    drawArc(Color(0xFFEA4335), 210f, 120f, false, rect.topLeft, rect.size, style = Stroke(sw))
    drawArc(Color(0xFFFBBC05), 330f, 120f, false, rect.topLeft, rect.size, style = Stroke(sw))
    drawArc(Color(0xFF34A853), 90f, 120f, false, rect.topLeft, rect.size, style = Stroke(sw))
    drawCircle(Color.White, radius = w * 0.18f, center = Offset(cx, cy))
    drawCircle(Color(0xFF4285F4), radius = w * 0.135f, center = Offset(cx, cy))
}

private fun DrawScope.drawCameraLensGlyph() {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.52f
    drawRoundRect(
        color = Color(0xFF94A3B8),
        topLeft = Offset(w * 0.17f, h * 0.29f),
        size = Size(w * 0.66f, h * 0.46f),
        cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
    )
    drawRoundRect(
        color = Color(0xFF64748B),
        topLeft = Offset(w * 0.36f, h * 0.21f),
        size = Size(w * 0.28f, h * 0.10f),
        cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
    )
    drawCircle(Color(0xFF0F172A), radius = w * 0.175f, center = Offset(cx, cy))
    drawCircle(Color(0xFF38BDF8), radius = w * 0.125f, center = Offset(cx, cy), style = Stroke(w * 0.04f))
    drawCircle(Color(0xFF0EA5E9), radius = w * 0.075f, center = Offset(cx, cy))
    drawCircle(Color(0xFFF59E0B), radius = w * 0.036f, center = Offset(w * 0.72f, h * 0.38f))
}

private fun DrawScope.drawMessagesBubbleGlyph() {
    val w = size.width
    val h = size.height
    drawRoundRect(
        color = Color.White,
        topLeft = Offset(w * 0.20f, h * 0.23f),
        size = Size(w * 0.60f, h * 0.44f),
        cornerRadius = CornerRadius(w * 0.15f, w * 0.15f)
    )
    drawPath(Path().apply {
        moveTo(w * 0.34f, h * 0.64f)
        lineTo(w * 0.27f, h * 0.79f)
        lineTo(w * 0.48f, h * 0.66f)
        close()
    }, color = Color.White)
    drawCircle(Color(0xFF16A34A), radius = w * 0.042f, center = Offset(w * 0.36f, h * 0.45f))
    drawCircle(Color(0xFF16A34A), radius = w * 0.042f, center = Offset(w * 0.50f, h * 0.45f))
    drawCircle(Color(0xFF16A34A), radius = w * 0.042f, center = Offset(w * 0.64f, h * 0.45f))
}

private fun DrawScope.drawWeatherSunCloud() {
    val w = size.width
    val h = size.height
    drawCircle(Color(0xFFFBBF24), radius = w * 0.19f, center = Offset(w * 0.62f, h * 0.38f))
    drawCircle(Color.White, radius = w * 0.16f, center = Offset(w * 0.38f, h * 0.58f))
    drawCircle(Color.White, radius = w * 0.18f, center = Offset(w * 0.52f, h * 0.53f))
    drawCircle(Color.White, radius = w * 0.14f, center = Offset(w * 0.65f, h * 0.60f))
    drawRoundRect(
        color = Color.White,
        topLeft = Offset(w * 0.24f, h * 0.58f),
        size = Size(w * 0.52f, h * 0.16f),
        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
    )
}

private fun DrawScope.drawCalculatorGlyph() {
    val w = size.width
    val h = size.height
    drawRoundRect(Color(0xFF475569), Offset(w * 0.22f, h * 0.20f), Size(w * 0.24f, h * 0.24f), CornerRadius(w * 0.06f, w * 0.06f))
    drawRoundRect(Color(0xFF475569), Offset(w * 0.54f, h * 0.20f), Size(w * 0.24f, h * 0.24f), CornerRadius(w * 0.06f, w * 0.06f))
    drawRoundRect(Color(0xFF475569), Offset(w * 0.22f, h * 0.52f), Size(w * 0.24f, h * 0.24f), CornerRadius(w * 0.06f, w * 0.06f))
    drawRoundRect(Color(0xFFF97316), Offset(w * 0.54f, h * 0.52f), Size(w * 0.24f, h * 0.24f), CornerRadius(w * 0.06f, w * 0.06f))
    // Plus sign
    drawLine(Color.White, Offset(w * 0.28f, h * 0.32f), Offset(w * 0.40f, h * 0.32f), w * 0.045f, cap = StrokeCap.Round)
    drawLine(Color.White, Offset(w * 0.34f, h * 0.26f), Offset(w * 0.34f, h * 0.38f), w * 0.045f, cap = StrokeCap.Round)
    // Equals sign
    drawLine(Color.White, Offset(w * 0.60f, h * 0.60f), Offset(w * 0.72f, h * 0.60f), w * 0.045f, cap = StrokeCap.Round)
    drawLine(Color.White, Offset(w * 0.60f, h * 0.68f), Offset(w * 0.72f, h * 0.68f), w * 0.045f, cap = StrokeCap.Round)
}

private fun DrawScope.drawClockDialGlyph() {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f
    drawCircle(Color.White, radius = w * 0.34f, center = Offset(cx, cy))
    drawLine(Color(0xFF0F172A), Offset(cx, cy), Offset(cx - w * 0.14f, cy - h * 0.12f), w * 0.055f, cap = StrokeCap.Round)
    drawLine(Color(0xFF0F172A), Offset(cx, cy), Offset(cx + w * 0.02f, cy - h * 0.24f), w * 0.045f, cap = StrokeCap.Round)
    drawLine(Color(0xFFEF4444), Offset(cx, cy), Offset(cx + w * 0.18f, cy + h * 0.12f), w * 0.025f, cap = StrokeCap.Round)
    drawCircle(Color(0xFFEF4444), radius = w * 0.04f, center = Offset(cx, cy))
}

private fun DrawScope.drawNotesGlyph() {
    val w = size.width
    val h = size.height
    drawRect(color = Color(0xFFF59E0B), topLeft = Offset.Zero, size = Size(w, h * 0.28f))
    drawLine(Color(0xFFCBD5E1), Offset(w * 0.18f, h * 0.46f), Offset(w * 0.82f, h * 0.46f), w * 0.04f, cap = StrokeCap.Round)
    drawLine(Color(0xFFCBD5E1), Offset(w * 0.18f, h * 0.62f), Offset(w * 0.82f, h * 0.62f), w * 0.04f, cap = StrokeCap.Round)
    drawLine(Color(0xFFCBD5E1), Offset(w * 0.18f, h * 0.78f), Offset(w * 0.64f, h * 0.78f), w * 0.04f, cap = StrokeCap.Round)
}

private fun DrawScope.drawFilesFolderGlyph() {
    val w = size.width
    val h = size.height
    drawPath(Path().apply {
        moveTo(w * 0.18f, h * 0.30f)
        lineTo(w * 0.42f, h * 0.30f)
        lineTo(w * 0.50f, h * 0.38f)
        lineTo(w * 0.82f, h * 0.38f)
        lineTo(w * 0.82f, h * 0.73f)
        lineTo(w * 0.18f, h * 0.73f)
        close()
    }, color = Color.White)
}

/**
 * Siri / Apple Intelligence inspired animated luminous orb.
 */
@Composable
fun NovaOrbCanvas(
    modifier: Modifier = Modifier,
    intensity: Float = 1f,
    isActive: Boolean = false
) {
    val infinite = rememberInfiniteTransition(label = "nova_orb")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isActive) 2200 else 5000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_phase"
    )
    val pulse by infinite.animateFloat(
        initialValue = if (isActive) 0.88f else 0.94f,
        targetValue = if (isActive) 1.12f else 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isActive) 900 else 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_pulse"
    )

    Canvas(modifier = modifier) {
        val r = (size.minDimension / 2f) * pulse.coerceAtMost(1.06f)
        val cx = size.width / 2f
        val cy = size.height / 2f

        // Outer ambient aura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF38BDF8).copy(alpha = 0.55f * intensity),
                    Color(0xFF818CF8).copy(alpha = 0.30f * intensity),
                    Color(0xFFE879F9).copy(alpha = 0.14f * intensity),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = size.minDimension * 0.55f
            ),
            radius = size.minDimension * 0.55f,
            center = Offset(cx, cy)
        )

        // Core dark glass sphere
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF0F172A), Color(0xFF020617)),
                center = Offset(cx, cy),
                radius = r * 0.78f
            ),
            radius = r * 0.78f,
            center = Offset(cx, cy)
        )

        // Swirling aurora petals (Siri ribbons)
        val colors = listOf(
            Color(0xFF38BDF8),
            Color(0xFF818CF8),
            Color(0xFFE879F9),
            Color(0xFFFB7185),
            Color(0xFF2DD4BF)
        )
        colors.forEachIndexed { idx, col ->
            val angle = phase + idx * (2f * PI.toFloat() / colors.size)
            val ox = cx + cos(angle) * (r * 0.24f)
            val oy = cy + sin(angle * 1.15f) * (r * 0.24f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(col.copy(alpha = 0.85f), col.copy(alpha = 0.0f)),
                    center = Offset(ox, oy),
                    radius = r * 0.62f
                ),
                radius = r * 0.62f,
                center = Offset(ox, oy)
            )
        }

        // Specular highlight
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.82f), Color.Transparent),
                center = Offset(cx - r * 0.22f, cy - r * 0.22f),
                radius = r * 0.42f
            ),
            radius = r * 0.42f,
            center = Offset(cx - r * 0.22f, cy - r * 0.22f)
        )
    }
}

private fun DrawScope.drawContactsGlyph() {
    val cx = size.width * 0.5f
    drawCircle(color = Color.White, radius = size.minDimension * 0.16f, center = Offset(cx, size.height * 0.36f))
    drawArc(
        color = Color.White,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(size.width * 0.22f, size.height * 0.54f),
        size = Size(size.width * 0.56f, size.height * 0.48f)
    )
}

private fun DrawScope.drawCalendarGlyph() {
    val w = size.width
    val h = size.height
    drawRoundRect(color = Color(0xFFEF4444), topLeft = Offset(0f, 0f), size = Size(w, h * 0.32f))
    drawRoundRect(
        color = Color(0xFF0F172A),
        topLeft = Offset(w * 0.22f, h * 0.46f),
        size = Size(w * 0.14f, h * 0.14f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRoundRect(
        color = Color(0xFFEF4444),
        topLeft = Offset(w * 0.43f, h * 0.46f),
        size = Size(w * 0.14f, h * 0.14f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRoundRect(
        color = Color(0xFF64748B),
        topLeft = Offset(w * 0.64f, h * 0.46f),
        size = Size(w * 0.14f, h * 0.14f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRoundRect(
        color = Color(0xFF64748B),
        topLeft = Offset(w * 0.22f, h * 0.67f),
        size = Size(w * 0.14f, h * 0.14f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRoundRect(
        color = Color(0xFF64748B),
        topLeft = Offset(w * 0.43f, h * 0.67f),
        size = Size(w * 0.14f, h * 0.14f),
        cornerRadius = CornerRadius(4f, 4f)
    )
}

private fun DrawScope.drawCompassGlyph() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.5f
    val r = size.minDimension * 0.36f
    drawCircle(color = Color.White.copy(alpha = 0.25f), radius = r, center = Offset(cx, cy), style = Stroke(width = size.minDimension * 0.04f))
    val north = Path().apply {
        moveTo(cx, cy - r * 0.85f)
        lineTo(cx - r * 0.22f, cy)
        lineTo(cx + r * 0.22f, cy)
        close()
    }
    val south = Path().apply {
        moveTo(cx, cy + r * 0.85f)
        lineTo(cx - r * 0.22f, cy)
        lineTo(cx + r * 0.22f, cy)
        close()
    }
    drawPath(north, color = Color(0xFFEF4444))
    drawPath(south, color = Color.White)
    drawCircle(color = Color(0xFF0F172A), radius = r * 0.12f, center = Offset(cx, cy))
}

private fun DrawScope.drawRecorderGlyph() {
    val heights = listOf(0.22f, 0.48f, 0.68f, 0.42f, 0.56f, 0.26f)
    val count = heights.size
    val barW = size.width * 0.075f
    val totalGap = size.width * 0.28f
    val step = (size.width - totalGap) / count
    val startX = totalGap * 0.5f
    heights.forEachIndexed { idx, frac ->
        val h = size.height * frac
        val x = startX + idx * step
        val y = (size.height - h) * 0.5f
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(x, y),
            size = Size(barW, h),
            cornerRadius = CornerRadius(barW, barW)
        )
    }
}

private fun DrawScope.drawHealthHeartGlyph() {
    val w = size.width
    val h = size.height
    val path = Path().apply {
        moveTo(w * 0.50f, h * 0.78f)
        cubicTo(w * 0.12f, h * 0.54f, w * 0.14f, h * 0.22f, w * 0.36f, h * 0.22f)
        cubicTo(w * 0.44f, h * 0.22f, w * 0.49f, h * 0.29f, w * 0.50f, h * 0.34f)
        cubicTo(w * 0.51f, h * 0.29f, w * 0.56f, h * 0.22f, w * 0.64f, h * 0.22f)
        cubicTo(w * 0.86f, h * 0.22f, w * 0.88f, h * 0.54f, w * 0.50f, h * 0.78f)
        close()
    }
    drawPath(path, brush = Brush.linearGradient(listOf(Color(0xFFFB7185), Color(0xFFEC4899))))
}
