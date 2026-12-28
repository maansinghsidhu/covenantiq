package com.northfield.covenantiq.domain.engine

import com.northfield.covenantiq.domain.model.CcrSection
import com.northfield.covenantiq.domain.model.ChecklistStep
import com.northfield.covenantiq.domain.model.ComplianceCase

object ExportSanitizer {

    private val dangerousFormulaPrefixes = setOf('=', '+', '-', '@', '\t', '\r')

    fun escapeCsvCell(raw: String): String {
        val trimmedStart = raw.trimStart()
        val needsFormulaGuard = raw.firstOrNull() in dangerousFormulaPrefixes ||
            trimmedStart.firstOrNull() in dangerousFormulaPrefixes
        val guarded = if (needsFormulaGuard) "'$raw" else raw
        val escapedQuotes = guarded.replace("\"", "\"\"")
        return "\"$escapedQuotes\""
    }

    fun buildCsvComplianceLog(
        cases: List<ComplianceCase>,
        stepsByCase: Map<String, List<ChecklistStep>>,
        currentEpochDay: Long,
    ): String {
        val sb = StringBuilder()
        sb.appendLine(
            "CaseTitle,CitedSection,Type,CureWindowDays,DaysRemaining,ProjectedDay30FineUSD,ChecklistCompleted,Notes",
        )
        for (item in cases) {
            val steps = stepsByCase[item.id].orEmpty()
            val doneCount = steps.count { it.isDone }
            val daysRemaining = FineTimelineCalculator.computeDaysRemaining(item, currentEpochDay)
            val day30Fine = FineTimelineCalculator.computeAccruedFine(item, 30)
            val row = listOf(
                escapeCsvCell(item.title),
                escapeCsvCell(item.citedSection),
                escapeCsvCell(item.caseType.name),
                escapeCsvCell(item.cureWindowDays.toString()),
                escapeCsvCell(daysRemaining.toString()),
                escapeCsvCell(day30Fine.toString()),
                escapeCsvCell("$doneCount/${steps.size}"),
                escapeCsvCell(item.notes),
            ).joinToString(",")
            sb.appendLine(row)
        }
        return sb.toString()
    }

    fun buildMarkdownExcerptSummary(
        propertyName: String,
        sections: List<CcrSection>,
    ): String {
        val sb = StringBuilder()
        sb.appendLine("# $propertyName — CC&R Excerpt Summary")
        sb.appendLine()
        for (sec in sections) {
            sb.appendLine("## ${sec.sectionCode} — ${sec.title}")
            sb.appendLine("- **Category:** ${sec.category.key}")
            sb.appendLine("- **Plain-English Tag:** ${sec.plainEnglishTag}")
            if (sec.statutoryNote.isNotBlank()) {
                sb.appendLine("- **Statutory Check:** ${sec.statutoryNote}")
            }
            sb.appendLine()
            sb.appendLine("> ${sec.bodyText}")
            if (sec.homeownerNote.isNotBlank()) {
                sb.appendLine()
                sb.appendLine("**Homeowner Note:** ${sec.homeownerNote}")
            }
            sb.appendLine()
        }
        return sb.toString()
    }

    fun sanitizeFtsQuery(rawQuery: String): String {
        val tokens = rawQuery
            .replace(Regex("[^\\p{L}\\p{Nd}\\s]"), " ")
            .trim()
            .split(Regex("\\s+"))
            .filter { it.length >= 2 }
            .take(8)
        if (tokens.isEmpty()) return ""
        return tokens.joinToString(" ") { "$it*" }
    }
}
