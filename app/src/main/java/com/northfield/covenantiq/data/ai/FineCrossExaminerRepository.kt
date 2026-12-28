package com.northfield.covenantiq.data.ai

import android.content.Context
import android.graphics.Bitmap
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.northfield.covenantiq.domain.model.CcrSection
import com.northfield.covenantiq.domain.model.FineCrossCheckResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class FineCrossExaminerRepository(private val context: Context) {

    private val jsonParser = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun analyzeNotice(
        propertyName: String,
        noticeText: String,
        noticeImage: Bitmap?,
        indexedSections: List<CcrSection>,
    ): FineCrossCheckResult = withContext(Dispatchers.IO) {
        val firebaseReady = runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)
        if (firebaseReady && (noticeText.isNotBlank() || noticeImage != null)) {
            val remoteResult = runCatching {
                callGeminiFlash(propertyName, noticeText, noticeImage, indexedSections)
            }.getOrNull()
            if (remoteResult != null && remoteResult.ruleSummary.isNotBlank()) {
                return@withContext remoteResult
            }
        }
        buildOfflineDeterministicResult(propertyName, noticeText, indexedSections)
    }

    private suspend fun callGeminiFlash(
        propertyName: String,
        noticeText: String,
        noticeImage: Bitmap?,
        indexedSections: List<CcrSection>,
    ): FineCrossCheckResult {
        val model = Firebase.ai.generativeModel(
            modelName = "gemini-2.5-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                temperature = 0.2f
            },
        )
        val contextExcerpts = indexedSections.take(10).joinToString("\n") { sec ->
            "[${sec.sectionCode}] ${sec.title}: ${sec.bodyText.take(280)}"
        }
        val prompt = """
            You are CovenantIQ, an HOA CC&R compliance analyst for property "$propertyName".
            Cross-examine the homeowner's violation notice against these indexed CC&R sections:
            $contextExcerpts

            Notice text provided by homeowner:
            $noticeText

            Return strict JSON matching this schema:
            {
              "ruleSummary": "2-sentence plain-English explanation of what the HOA cited and whether it holds up",
              "citedSections": ["§9.03", "§8.01"],
              "enforceabilityFlags": ["Flag 1 (e.g. Missing 14-day cure notice)", "Flag 2"],
              "recommendedCureDays": 14,
              "boardResponseLetter": "Polite, factual email to the HOA board requesting cure confirmation or hearing"
            }
        """.trimIndent()

        val response = model.generateContent(
            content {
                if (noticeImage != null) {
                    image(noticeImage)
                }
                text(prompt)
            },
        )
        val rawJson = response.text?.trim().orEmpty()
        val parsed = jsonParser.decodeFromString<FineCrossCheckResult>(rawJson)
        return parsed.copy(isLiveGemini = true)
    }

    internal fun buildOfflineDeterministicResult(
        propertyName: String,
        noticeText: String,
        indexedSections: List<CcrSection>,
    ): FineCrossCheckResult {
        val queryWords = noticeText.lowercase()
            .split(Regex("[^a-z0-9§.]+"))
            .filter { it.length >= 3 }
            .toSet()

        val ranked = indexedSections
            .map { sec ->
                val haystack = "${sec.sectionCode} ${sec.title} ${sec.bodyText}".lowercase()
                val score = queryWords.count { haystack.contains(it) }
                sec to score
            }
            .sortedByDescending { it.second }
            .filter { it.second > 0 }
            .map { it.first }
            .ifEmpty { indexedSections.take(2) }
            .take(3)

        val citations = ranked.map { "${it.sectionCode} (${it.title.take(36)})" }
        val flags = mutableListOf<String>()
        if (ranked.any { it.statutoryNote.isNotBlank() }) {
            ranked.mapNotNull { it.statutoryNote.takeIf(String::isNotBlank) }.forEach { flags.add(it) }
        }
        if (!noticeText.contains("hearing", ignoreCase = true)) {
            flags.add("Notice does not mention statutory Board hearing opportunity prior to fine assessment.")
        }
        if (!noticeText.contains("14", ignoreCase = true) && !noticeText.contains("cure", ignoreCase = true)) {
            flags.add("Verify whether a written 14-day cure window was properly granted before daily penalties.")
        }

        val cureDays = Regex("(\\d{1,2})[- ]day").find(noticeText)?.groupValues?.get(1)?.toIntOrNull() ?: 14
        val summary = if (ranked.isNotEmpty()) {
            "Matched ${ranked.joinToString(", ") { it.sectionCode }} in $propertyName. " +
                "${ranked.first().plainEnglishTag}."
        } else {
            "Cross-checked notice against $propertyName binder; " +
                "verify written cure window and hearing rights before paying any fine."
        }

        val letter = buildString {
            appendLine("Subject: Written Response & Cure Verification — $propertyName")
            appendLine()
            appendLine("Dear Architectural Review & Compliance Committee,")
            appendLine()
            appendLine(
                "Thank you for your recent notice regarding our lot at $propertyName. " +
                    "We have reviewed ${ranked.joinToString(", ") { it.sectionCode }} in our recorded CC&Rs.",
            )
            appendLine()
            appendLine(
                "Please confirm in writing that our ${cureDays}-day cure window remains open while we " +
                    "submit documentation and, if needed, reserve our right to a Board hearing.",
            )
            appendLine()
            appendLine("Respectfully,")
            appendLine("Homeowner — $propertyName")
        }

        return FineCrossCheckResult(
            isLiveGemini = false,
            ruleSummary = summary,
            citedSections = citations,
            enforceabilityFlags = flags.distinct().take(4),
            recommendedCureDays = cureDays.coerceIn(7, 45),
            boardResponseLetter = letter.trim(),
        )
    }
}
