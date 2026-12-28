package com.northfield.covenantiq.domain.engine

import com.northfield.covenantiq.domain.model.CcrSection
import com.northfield.covenantiq.domain.model.RuleCategory
import java.io.ByteArrayOutputStream
import java.util.UUID
import java.util.zip.Inflater

object PdfCcrExtractor {

    const val MAX_IMPORT_BYTES = 25 * 1024 * 1024
    const val MAX_CHUNKS = 200

    fun extractSectionsFromBytes(
        propertyId: String,
        fileName: String,
        bytes: ByteArray,
    ): List<CcrSection> {
        require(bytes.isNotEmpty()) { "File is empty" }
        require(bytes.size <= MAX_IMPORT_BYTES) { "File exceeds 25 MB safety limit" }

        val isPdf = bytes.size >= 4 &&
            bytes[0] == '%'.code.toByte() &&
            bytes[1] == 'P'.code.toByte() &&
            bytes[2] == 'D'.code.toByte() &&
            bytes[3] == 'F'.code.toByte()

        val rawText = if (isPdf) {
            extractTextFromPdfBytes(bytes)
        } else {
            bytes.toString(Charsets.UTF_8)
        }

        val cleaned = rawText.trim()
        if (cleaned.isBlank()) {
            return listOf(
                CcrSection(
                    id = UUID.randomUUID().toString(),
                    propertyId = propertyId,
                    sectionCode = "§1.01",
                    title = "Scanned Folio: $fileName",
                    category = RuleCategory.ARC,
                    bodyText = "Image-only scanned PDF detected ($fileName). " +
                        "Use AI Fine Cross-Examiner in the AI & Binder tab to analyze photographed pages.",
                    plainEnglishTag = "Scanned image PDF — AI vision recommended",
                    statutoryNote = "Keep original notice & mailing envelope for cure-window proof.",
                    pageNumber = 1,
                    homeownerNote = "",
                    isBookmarked = false,
                ),
            )
        }
        return chunkDocumentText(propertyId, cleaned)
    }

    internal fun extractTextFromPdfBytes(bytes: ByteArray): String {
        val rawLatin = bytes.toString(Charsets.ISO_8859_1)
        val extracted = StringBuilder()

        // Extract uncompressed text blocks directly if present
        appendPdfTextOperators(rawLatin, extracted)

        // Decompress FlateDecode streams safely
        val streamRegex = Regex("stream\\r?\\n(.*?)\\r?\\nendstream", RegexOption.DOT_MATCHES_ALL)
        streamRegex.findAll(rawLatin).take(400).forEach { match ->
            val streamBytes = match.groupValues[1].toByteArray(Charsets.ISO_8859_1)
            val inflated = tryInflate(streamBytes)
            if (inflated != null) {
                val decoded = inflated.toString(Charsets.ISO_8859_1)
                appendPdfTextOperators(decoded, extracted)
            }
        }

        return extracted.toString()
            .replace(Regex("[ \\t]+"), " ")
            .replace(Regex("\\n{3,}"), "\n\n")
            .trim()
    }

    private fun tryInflate(input: ByteArray): ByteArray? {
        val inflater = Inflater()
        return try {
            inflater.setInput(input)
            val out = ByteArrayOutputStream()
            val buffer = ByteArray(4096)
            var total = 0
            var stalled = false
            while (!inflater.finished() && !stalled && total < 2 * 1024 * 1024) {
                val count = inflater.inflate(buffer)
                if (count > 0) {
                    out.write(buffer, 0, count)
                    total += count
                } else {
                    stalled = inflater.needsInput() || inflater.needsDictionary()
                }
            }
            if (total > 0) out.toByteArray() else null
        } catch (_: Exception) {
            null
        } finally {
            inflater.end()
        }
    }

    private fun appendPdfTextOperators(source: String, out: StringBuilder) {
        val btEtRegex = Regex("BT(.*?)ET", RegexOption.DOT_MATCHES_ALL)
        val parenTextRegex = Regex("\\(([^()\\\\]*(?:\\\\.[^()\\\\]*)*)\\)")
        for (block in btEtRegex.findAll(source)) {
            val inner = block.groupValues[1]
            var hadMatch = false
            for (textMatch in parenTextRegex.findAll(inner)) {
                val unescaped = unescapePdfLiteral(textMatch.groupValues[1])
                if (unescaped.isNotBlank()) {
                    out.append(unescaped).append(' ')
                    hadMatch = true
                }
            }
            if (hadMatch) out.append('\n')
        }
    }

    private fun unescapePdfLiteral(raw: String): String =
        raw.replace("\\(", "(")
            .replace("\\)", ")")
            .replace("\\\\", "\\")
            .replace("\\n", "\n")
            .replace("\\r", " ")
            .replace("\\t", " ")

    fun chunkDocumentText(propertyId: String, rawText: String): List<CcrSection> {
        val sectionSplitRegex = Regex("(?m)(?=^(?:Section|Article|§)\\s*[0-9IVX]+(?:\\.[0-9]+)*)")
        val rawChunks = rawText.split(sectionSplitRegex)
            .map { it.trim() }
            .filter { it.length >= 20 }
            .ifEmpty {
                rawText.chunked(700).map { it.trim() }.filter { it.isNotEmpty() }
            }
            .take(MAX_CHUNKS)

        return rawChunks.mapIndexed { idx, chunk ->
            val lines = chunk.lines().map { it.trim() }.filter { it.isNotEmpty() }
            val header = lines.firstOrNull().orEmpty()
            val codeMatch = Regex("(?:Section|Article|§)\\s*([0-9IVX]+(?:\\.[0-9]+)*)").find(header)
            val sectionCode = codeMatch?.let { "§${it.groupValues[1]}" } ?: "§${idx + 1}.0"
            val title = header.take(64).ifBlank { "Imported Rule Section ${idx + 1}" }
            val category = classifyCategory(chunk)
            CcrSection(
                id = UUID.randomUUID().toString(),
                propertyId = propertyId,
                sectionCode = sectionCode,
                title = title,
                category = category,
                bodyText = chunk.take(1600),
                plainEnglishTag = plainEnglishTagFor(category),
                statutoryNote = statutoryHintFor(category),
                pageNumber = (idx / 2) + 1,
                homeownerNote = "",
                isBookmarked = false,
            )
        }
    }

    fun classifyCategory(text: String): RuleCategory {
        val lower = text.lowercase()
        return when {
            hasAny(lower, "solar", "ev ", "charger", "electric vehicle") -> RuleCategory.SOLAR_EV
            hasAny(lower, "short-term", "rental", "lease", "airbnb") -> RuleCategory.RENTALS
            hasAny(lower, "park", "vehicle", "driveway", "rv ") -> RuleCategory.PARKING
            hasAny(lower, "pet", "dog", "leash", "animal") -> RuleCategory.PETS
            hasAny(lower, "fine", "cure", "hearing", "penalty") -> RuleCategory.FINES
            else -> RuleCategory.ARC
        }
    }

    private fun hasAny(text: String, vararg needles: String): Boolean =
        needles.any { text.contains(it) }

    private fun plainEnglishTagFor(category: RuleCategory): String = when (category) {
        RuleCategory.PARKING -> "Driveway, guest & commercial vehicle limits"
        RuleCategory.PETS -> "Household pet count, weight & leash rules"
        RuleCategory.RENTALS -> "Lease duration & short-term rental restrictions"
        RuleCategory.SOLAR_EV -> "Solar panels & EV charger right-to-install"
        RuleCategory.ARC -> "Exterior paint, fence & architectural approval"
        RuleCategory.FINES -> "Cure notice window, hearing rights & fine caps"
        RuleCategory.ALL -> "General HOA covenant provision"
    }

    private fun statutoryHintFor(category: RuleCategory): String = when (category) {
        RuleCategory.SOLAR_EV -> "Many states restrict HOAs from prohibiting rooftop solar or reasonable EV chargers."
        RuleCategory.FINES ->
            "Verify statutory written notice & opportunity-to-be-heard window before daily fines accrue."
        RuleCategory.ARC ->
            "Check whether CC&Rs include a 30–45 day deemed-approved clause if the board fails to respond."
        else -> ""
    }
}
