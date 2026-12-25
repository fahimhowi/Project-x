package com.example.util

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.net.toUri
import java.net.URLEncoder

object ExternalIntents {

    fun openRealDialer(context: Context, phoneNumber: String) {
        val clean = phoneNumber.trim().replace(" ", "")
        if (clean.isEmpty()) return
        val intent = Intent(Intent.ACTION_DIAL, "tel:$clean".toUri()).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
            .onFailure { Toast.makeText(context, "Dialer unavailable on this device", Toast.LENGTH_SHORT).show() }
    }

    fun openRealSms(context: Context, phoneNumber: String, message: String = "") {
        val clean = phoneNumber.trim().replace(" ", "")
        val uri = if (clean.isNotEmpty()) "smsto:$clean".toUri() else "smsto:".toUri()
        val intent = Intent(Intent.ACTION_SENDTO, uri).apply {
            if (message.isNotBlank()) putExtra("sms_body", message)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
            .onFailure { Toast.makeText(context, "SMS app unavailable on this device", Toast.LENGTH_SHORT).show() }
    }

    fun shareText(context: Context, title: String, body: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        val chooser = Intent.createChooser(sendIntent, "Share via").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(chooser) }
            .onFailure { Toast.makeText(context, "No sharing app found", Toast.LENGTH_SHORT).show() }
    }

    fun openExternalUrl(context: Context, url: String) {
        val normalized = if (url.startsWith("http://") || url.startsWith("https://")) url else "https://$url"
        val intent = Intent(Intent.ACTION_VIEW, normalized.toUri()).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
            .onFailure { Toast.makeText(context, "Unable to open link", Toast.LENGTH_SHORT).show() }
    }

    fun openGooglePlayListing(context: Context, packageName: String?, fallbackQuery: String) {
        val marketIntent = if (!packageName.isNullOrBlank()) {
            Intent(Intent.ACTION_VIEW, "market://details?id=$packageName".toUri())
        } else {
            val encoded = URLEncoder.encode(fallbackQuery.ifBlank { "apps" }, "UTF-8")
            Intent(Intent.ACTION_VIEW, "market://search?q=$encoded&c=apps".toUri())
        }.apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }

        val webFallbackUrl = if (!packageName.isNullOrBlank()) {
            "https://play.google.com/store/apps/details?id=$packageName"
        } else {
            val encoded = URLEncoder.encode(fallbackQuery.ifBlank { "apps" }, "UTF-8")
            "https://play.google.com/store/search?q=$encoded&c=apps"
        }

        runCatching { context.startActivity(marketIntent) }
            .onFailure { openExternalUrl(context, webFallbackUrl) }
    }

    /**
     * Tries launching the real installed Android app on the host phone first.
     * If not installed, opens Google Play Store or falls back to the embedded web app.
     */
    fun launchRealAppOrFallback(
        context: Context,
        packageName: String?,
        fallbackQuery: String,
        fallbackWebUrl: String?
    ): Boolean {
        if (!packageName.isNullOrBlank()) {
            val launchIntent = runCatching {
                context.packageManager.getLaunchIntentForPackage(packageName)
            }.getOrNull()
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                val started = runCatching { context.startActivity(launchIntent) }.isSuccess
                if (started) return true
            }
        }
        if (!packageName.isNullOrBlank()) {
            openGooglePlayListing(context, packageName, fallbackQuery)
            return false
        }
        if (!fallbackWebUrl.isNullOrBlank()) {
            openExternalUrl(context, fallbackWebUrl)
        }
        return false
    }
}
