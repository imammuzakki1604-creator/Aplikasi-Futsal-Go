package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "FutsalAiService"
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

data class GeneratedAiProgram(
    val title: String,
    val goal: String,
    val level: String,
    val frequency: String,
    val durationLabel: String,
    val focusSummary: String,
    val drills: List<String>,
)

class FutsalAiService {
    private val programSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Judul singkat program latihan futsal dalam Bahasa Indonesia"),
            "focusSummary" to Schema.string(description = "Ringkasan fokus latihan 1 kalimat dalam Bahasa Indonesia"),
            "drills" to Schema.array(
                items = Schema.string(description = "Format: '<durasi> mnt — <nama latihan dan instruksi singkat>'"),
                description = "Daftar 3 hingga 5 sesi drill latihan berurutan",
            ),
        ),
    )

    private fun programConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = programSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private fun textConfig(level: ThinkingLevel) = generationConfig {
        maxOutputTokens = 1024
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryProgramModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = programConfig(ThinkingLevel.LOW),
        )
    }

    private val fallbackProgramModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = programConfig(ThinkingLevel.MINIMAL),
        )
    }

    private val primaryAdviceModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = textConfig(ThinkingLevel.LOW),
        )
    }

    private val fallbackAdviceModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = textConfig(ThinkingLevel.MINIMAL),
        )
    }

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
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T,
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun generatePersonalProgram(
        goal: String,
        level: String,
        frequency: String,
        durationLabel: String,
    ): GeneratedAiProgram {
        val prompt = """
            Kamu adalah FutsalAI, asisten pelatih futsal profesional untuk FutsalGo Arena Purwokerto.
            Susun satu sesi program latihan mandiri terstruktur dalam Bahasa Indonesia berdasarkan profil berikut:
            - Tujuan utama: $goal
            - Tingkat pemain: $level
            - Frekuensi latihan: $frequency
            - Total durasi sesi: $durationLabel
            Berikan tepat 3 sampai 4 drill latihan berurutan yang total durasinya sesuai dengan $durationLabel.
            Format setiap item drills persis seperti: "10 mnt — Pemanasan & Footwork Cone".
        """.trimIndent()

        val jsonString = runWithFallback(
            primary = primaryProgramModel,
            fallback = fallbackProgramModel,
        ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("FutsalAI mengembalikan respons kosong. Silakan coba lagi.")
        }

        val json = JSONObject(jsonString)
        val title = json.optString("title").ifBlank { goal }
        val focusSummary = json.optString("focusSummary").ifBlank {
            "Fokus latihan $goal untuk level $level ($frequency • $durationLabel)."
        }
        val drillsArray = json.getJSONArray("drills")
        val drills = (0 until drillsArray.length()).mapNotNull { index ->
            drillsArray.optString(index).takeIf { it.isNotBlank() }
        }
        if (drills.isEmpty()) {
            throw IllegalStateException("Daftar drill FutsalAI kosong. Silakan ulangi pembuatan program.")
        }
        return GeneratedAiProgram(
            title = title,
            goal = goal,
            level = level,
            frequency = frequency,
            durationLabel = durationLabel,
            focusSummary = focusSummary,
            drills = drills,
        )
    }

    suspend fun generateProgressRecommendation(
        skillCategory: String,
        recentScores: List<Int>,
    ): String {
        val scoresText = if (recentScores.isEmpty()) "belum ada data" else recentScores.joinToString(", ")
        val prompt = """
            Kamu adalah FutsalAI, asisten pelatih futsal.
            Berikan SATU paragraf pendek (maksimal 2 kalimat) dalam Bahasa Indonesia berisi evaluasi perkembangan dan saran latihan berikutnya untuk keterampilan "$skillCategory" dengan riwayat skor terbaru: $scoresText (skala 0–100).
            Nada suportif, langsung ke inti, dan sebutkan durasi latihan spesifik.
        """.trimIndent()

        val result = runWithFallback(
            primary = primaryAdviceModel,
            fallback = fallbackAdviceModel,
        ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString().trim()
        }

        if (result.isBlank()) {
            throw IllegalStateException("Rekomendasi FutsalAI kosong. Silakan coba kembali.")
        }
        return result
    }
}
