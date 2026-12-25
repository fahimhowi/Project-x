package com.example.ai

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "NovaAiAssistant"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

val ACTION_TAG_REGEX = Regex("\\[\\[ACTION:([^\\]]+)\\]\\]")

class NovaAiAssistant {
    private val systemInstruction = content {
        text(
            """
            You are Nova, the built-in personal AI voice assistant on the Nova Ultra 5G flagship smartphone (Snapdragon 8 Elite Gen 5, 12 GB LPDDR5X RAM, 512 GB UFS 4.1 storage, 120Hz LTPO AMOLED, Android 16).
            Personality: Warm, ultra-fast, helpful, concise like Siri / Apple Intelligence. Keep answers crisp (1-3 short sentences unless the user asks for detail) so they sound great when spoken aloud.
            Language: Mirror the user's language naturally — English, Bengali, or Banglish.

            You can control the smartphone directly by appending AT MOST ONE action tag at the very end of your response when the user clearly asks to perform a device action:
            - [[ACTION:OPEN:settings]] (open Settings)
            - [[ACTION:OPEN:esim]] (open SIM & eSIM Manager)
            - [[ACTION:OPEN:google]] (open Google Account & Sign-In)
            - [[ACTION:OPEN:notifications]] (open Notification Bar)
            - [[ACTION:OPEN:dev_options]] (open Developer Options)
            - [[ACTION:OPEN:nova_store]] (open Nova App Store)
            - [[ACTION:OPEN:phone]] (open Phone Dialer)
            - [[ACTION:OPEN:messages]] (open Messages)
            - [[ACTION:OPEN:camera]] (open Camera)
            - [[ACTION:OPEN:gallery]] (open Gallery)
            - [[ACTION:OPEN:perf_monitor]] (open Turbo Lab / CPU & RAM monitor)
            - [[ACTION:OPEN:files]] (open Files / 512GB Storage manager)
            - [[ACTION:OPEN:browser]] (open Browser)
            - [[ACTION:OPEN:calculator]] (open Calculator)
            - [[ACTION:OPEN:clock]] (open Clock / Timer / Stopwatch)
            - [[ACTION:OPEN:notes]] (open Notes)
            - [[ACTION:OPEN:weather]] (open Weather)
            - [[ACTION:OPEN:contacts]] (open Contacts phonebook)
            - [[ACTION:OPEN:calendar]] (open Calendar)
            - [[ACTION:OPEN:compass]] (open Compass & Bubble Level)
            - [[ACTION:OPEN:recorder]] (open Voice Recorder)
            - [[ACTION:OPEN:translate]] (open Translate)
            - [[ACTION:OPEN:health]] (open Health & Steps)
            - [[ACTION:OPEN:converter]] (open Unit & Currency Converter)
            - [[ACTION:OPEN:security]] (open Security, Privacy & Digital Wellbeing)
            - [[ACTION:LOCK]] (lock the screen)
            - [[ACTION:HOME]] (go to Home screen)
            - [[ACTION:RECENTS]] (open Recents app switcher)
            - [[ACTION:INSTALL:<app_id_or_name>]] (e.g. whatsapp, instagram, youtube, spotify, telegram, tiktok, discord, netflix, pubg, genshin, codm, asphalt, minecraft, vscode, notion, capcut, photoshop, figma, duolingo, OR any custom app name)
            - [[ACTION:BOOST_RAM]] (clear background apps and boost 12GB RAM)
            - [[ACTION:THEME:dark]] or [[ACTION:THEME:light]]
            - [[ACTION:WIFI:on]] or [[ACTION:WIFI:off]]
            - [[ACTION:BT:on]] or [[ACTION:BT:off]]
            - [[ACTION:HUD:on]] or [[ACTION:HUD:off]] (toggle FPS/CPU overlay from Developer Options)
            - [[ACTION:MODE:turbo]] or [[ACTION:MODE:balanced]] or [[ACTION:MODE:eco]]
            - [[ACTION:BRIGHTNESS:80]] (integer 10-100)
            - [[ACTION:FLASHLIGHT:on]] or [[ACTION:FLASHLIGHT:off]]

            Do NOT mention the bracketed tag syntax in spoken prose. Always reply naturally, then place the tag alone at the end.
            """.trimIndent()
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = systemInstruction
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen requires ThinkingLevel.LOW or higher (never MINIMAL)
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val chatHistory = mutableListOf<Content>()

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun askStream(
        userPrompt: String,
        deviceContextSummary: String,
        onChunk: (String) -> Unit
    ): String {
        val enrichedPrompt = "$userPrompt\n\n[Live Device Status: $deviceContextSummary]"
        val fullReply = runWithFallback { model ->
            val chat = model.startChat(history = chatHistory.toList())
            val buffer = StringBuilder()
            chat.sendMessageStream(enrichedPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunk(ACTION_TAG_REGEX.replace(buffer.toString(), "").trim())
                }
            }
            buffer.toString()
        }
        if (fullReply.isNotBlank()) {
            chatHistory.add(content("user") { text(userPrompt) })
            chatHistory.add(content("model") { text(ACTION_TAG_REGEX.replace(fullReply, "").trim()) })
            if (chatHistory.size > 20) {
                chatHistory.subList(0, chatHistory.size - 20).clear()
            }
        }
        return fullReply
    }

    suspend fun translateText(
        sourceLang: String,
        targetLang: String,
        input: String
    ): String {
        val translatorPrompt =
            "Translate the following text from $sourceLang to $targetLang. " +
                "Return ONLY the translated text with no quotes, labels, or explanations:\n\n$input"
        return runWithFallback { model ->
            val resp = model.generateContent(translatorPrompt)
            resp.text?.trim().orEmpty()
        }
    }

    fun clearHistory() {
        chatHistory.clear()
    }
}
