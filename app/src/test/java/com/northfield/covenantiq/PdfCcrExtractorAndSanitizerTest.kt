package com.northfield.covenantiq

import com.northfield.covenantiq.domain.engine.ExportSanitizer
import com.northfield.covenantiq.domain.engine.PdfCcrExtractor
import com.northfield.covenantiq.domain.model.ChecklistStep
import com.northfield.covenantiq.domain.model.ComplianceCase
import com.northfield.covenantiq.domain.model.ComplianceCaseType
import com.northfield.covenantiq.domain.model.RuleCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PdfCcrExtractorAndSanitizerTest {

    @Test
    fun `chunkDocumentText splits sections and classifies categories accurately`() {
        val sample = """
            Section 4.02 Commercial Parking
            No commercial vehicle or RV trailer may park overnight on any driveway.

            Section 7.05 Solar Panels & EV Chargers
            Homeowners may install rooftop solar panels and Level-2 EV chargers inside garages.

            Section 9.01 Fine Notice & Hearing
            The Board must grant a 14-day cure window before any monetary penalty accrues.
        """.trimIndent()

        val sections = PdfCcrExtractor.chunkDocumentText("prop-1", sample)
        assertEquals(3, sections.size)
        assertEquals("§4.02", sections[0].sectionCode)
        assertEquals(RuleCategory.PARKING, sections[0].category)
        assertEquals(RuleCategory.SOLAR_EV, sections[1].category)
        assertEquals(RuleCategory.FINES, sections[2].category)
    }

    @Test
    fun `extractSectionsFromBytes parses uncompressed pdf text operators`() {
        val fakePdf = (
            "%PDF-1.4\n1 0 obj\n<< /Length 70 >>\nstream\n" +
                "BT /F1 12 Tf (Section 6.04 Short-Term Rental 30-day minimum lease rule.) Tj ET\n" +
                "endstream\nendobj\n%%EOF"
            ).toByteArray(Charsets.ISO_8859_1)

        val sections = PdfCcrExtractor.extractSectionsFromBytes("prop-1", "bylaws.pdf", fakePdf)
        assertTrue(sections.isNotEmpty())
        assertEquals(RuleCategory.RENTALS, sections.first().category)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `extractSectionsFromBytes rejects empty payload`() {
        PdfCcrExtractor.extractSectionsFromBytes("prop-1", "empty.pdf", ByteArray(0))
    }

    @Test
    fun `csv sanitizer neutralizes formula injection prefixes`() {
        assertEquals("\"'=CMD('calc')\"", ExportSanitizer.escapeCsvCell("=CMD('calc')"))
        assertEquals("\"'+1+1\"", ExportSanitizer.escapeCsvCell("+1+1"))
        assertEquals("\"'-2*3\"", ExportSanitizer.escapeCsvCell("-2*3"))
        assertEquals("\"'@SUM(A1)\"", ExportSanitizer.escapeCsvCell("@SUM(A1)"))
        assertEquals("\"Normal \"\"Quoted\"\" Text\"", ExportSanitizer.escapeCsvCell("Normal \"Quoted\" Text"))

        val item = ComplianceCase(
            id = "c1",
            propertyId = "p1",
            title = "=HYPERLINK(\"http://bad\")",
            citedSection = "§9.03",
            caseType = ComplianceCaseType.VIOLATION_CURE,
            startEpochDay = 20000L,
            cureWindowDays = 14,
            hearingDayOffset = 18,
            dailyFineUsd = 50,
            maxFineUsd = 1000,
            notes = "+test",
        )
        val csv = ExportSanitizer.buildCsvComplianceLog(
            cases = listOf(item),
            stepsByCase = mapOf("c1" to listOf(ChecklistStep("s1", "c1", "Step 1", true, 1))),
            currentEpochDay = 20005L,
        )
        assertFalse(csv.contains(",=HYPERLINK"))
        assertTrue(csv.contains("'=HYPERLINK"))
        assertTrue(csv.contains("'+test"))
    }

    @Test
    fun `sanitizeFtsQuery strips punctuation and preserves prefix search`() {
        assertEquals("solar* ev* charger*", ExportSanitizer.sanitizeFtsQuery("solar & ev! (charger)"))
        assertEquals("", ExportSanitizer.sanitizeFtsQuery("§ @ !"))
    }
}
