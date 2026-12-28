package com.northfield.covenantiq.data.export

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.northfield.covenantiq.domain.engine.FineTimelineCalculator
import com.northfield.covenantiq.domain.model.CcrSection
import com.northfield.covenantiq.domain.model.ChecklistStep
import com.northfield.covenantiq.domain.model.ComplianceCase
import java.io.File
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PdfPacketGenerator(private val context: Context) {

    suspend fun writeTextExport(fileName: String, content: String): Uri = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, fileName)
        file.writeText(content, Charsets.UTF_8)
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    suspend fun generateArcDisputePacketPdf(
        propertyName: String,
        activeCase: ComplianceCase?,
        steps: List<ChecklistStep>,
        citedSections: List<CcrSection>,
    ): Uri = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeStem = propertyName.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
        val outFile = File(dir, "${safeStem}_dispute_packet.pdf")

        val pdf = PdfDocument()
        try {
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = pdf.startPage(pageInfo)
            val canvas = page.canvas

            val titlePaint = Paint().apply {
                color = Color.parseColor("#2E6F40")
                textSize = 20f
                isFakeBoldText = true
            }
            val subPaint = Paint().apply {
                color = Color.parseColor("#414940")
                textSize = 11f
            }
            val headingPaint = Paint().apply {
                color = Color.parseColor("#181D18")
                textSize = 13f
                isFakeBoldText = true
            }
            val bodyPaint = Paint().apply {
                color = Color.parseColor("#181D18")
                textSize = 10.5f
            }

            var y = 48f
            canvas.drawText("CovenantIQ — ARC & Dispute Evidence Packet", 40f, y, titlePaint)
            y += 20f
            canvas.drawText("Property: $propertyName · Generated ${LocalDate.now()}", 40f, y, subPaint)
            y += 26f

            if (activeCase != null) {
                val daysLeft = FineTimelineCalculator.computeDaysRemaining(activeCase, LocalDate.now().toEpochDay())
                val day30Fine = FineTimelineCalculator.computeAccruedFine(activeCase, 30)
                canvas.drawText("Active Matter: ${activeCase.title}", 40f, y, headingPaint)
                y += 16f
                val summaryLine = "Cited: ${activeCase.citedSection} | Cure: ${activeCase.cureWindowDays}d | " +
                    "Left: $daysLeft | Day-30 Fine: $$day30Fine"
                canvas.drawText(
                    summaryLine,
                    40f,
                    y,
                    bodyPaint,
                )
                y += 22f
            }

            val doneLabel = "Compliance Checklist Verification (${steps.count { it.isDone }}/${steps.size}):"
            canvas.drawText(doneLabel, 40f, y, headingPaint)
            y += 16f
            for (step in steps.take(10)) {
                val marker = if (step.isDone) "[DONE]" else "[OPEN]"
                canvas.drawText("$marker ${step.label.take(78)}", 48f, y, bodyPaint)
                y += 15f
            }

            y += 14f
            canvas.drawText("Cited CC&R Sections:", 40f, y, headingPaint)
            y += 16f
            for (sec in citedSections.take(5)) {
                if (y > 760f) break
                canvas.drawText("${sec.sectionCode} — ${sec.title.take(64)}", 40f, y, headingPaint)
                y += 14f
                for (line in sec.bodyText.take(240).chunked(84)) {
                    if (y > 780f) break
                    canvas.drawText(line, 48f, y, bodyPaint)
                    y += 13f
                }
                if (sec.homeownerNote.isNotBlank() && y <= 780f) {
                    canvas.drawText("Homeowner Note: ${sec.homeownerNote.take(70)}", 48f, y, subPaint)
                    y += 15f
                }
                y += 6f
            }

            pdf.finishPage(page)
            outFile.outputStream().use { pdf.writeTo(it) }
        } finally {
            pdf.close()
        }

        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
    }
}
