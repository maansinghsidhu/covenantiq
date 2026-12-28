package com.northfield.covenantiq.data

import android.content.Context
import android.net.Uri
import com.northfield.covenantiq.data.local.AiAnalysisHistoryEntity
import com.northfield.covenantiq.data.local.CcrSectionEntity
import com.northfield.covenantiq.data.local.ChecklistStepEntity
import com.northfield.covenantiq.data.local.ComplianceCaseEntity
import com.northfield.covenantiq.data.local.CovenantDao
import com.northfield.covenantiq.data.local.CovenantSampleCorpus
import com.northfield.covenantiq.domain.engine.ExportSanitizer
import com.northfield.covenantiq.domain.engine.PdfCcrExtractor
import com.northfield.covenantiq.domain.model.CcrSection
import com.northfield.covenantiq.domain.model.ChecklistStep
import com.northfield.covenantiq.domain.model.ComplianceCase
import com.northfield.covenantiq.domain.model.ComplianceCaseType
import com.northfield.covenantiq.domain.model.FineCrossCheckResult
import com.northfield.covenantiq.domain.model.PropertyBinder
import com.northfield.covenantiq.domain.model.RuleCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.ByteArrayOutputStream
import java.time.LocalDate
import java.util.UUID

class CovenantRepository(
    private val context: Context,
    private val dao: CovenantDao,
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (dao.countProperties() == 0) {
            dao.upsertProperties(CovenantSampleCorpus.properties())
            dao.upsertSections(CovenantSampleCorpus.sections())
            dao.upsertCases(CovenantSampleCorpus.cases())
            dao.upsertChecklistSteps(CovenantSampleCorpus.checklistSteps())
        }
    }

    fun observeProperties(): Flow<List<PropertyBinder>> =
        dao.observeProperties().map { list -> list.map { it.toDomain() } }

    fun observeSections(propertyId: String): Flow<List<CcrSection>> =
        dao.observeSections(propertyId).map { list -> list.map { it.toDomain() } }

    fun observeCases(propertyId: String): Flow<List<ComplianceCase>> =
        dao.observeCases(propertyId).map { list -> list.map { it.toDomain() } }

    fun observeAllChecklistSteps(): Flow<List<ChecklistStep>> =
        dao.observeAllChecklistSteps().map { list -> list.map { it.toDomain() } }

    suspend fun searchSections(
        propertyId: String,
        query: String,
        category: RuleCategory,
        bookmarkedOnly: Boolean,
    ): List<CcrSection> = withContext(Dispatchers.IO) {
        val ftsQuery = ExportSanitizer.sanitizeFtsQuery(query)
        val base = if (ftsQuery.isNotBlank()) {
            runCatching {
                dao.searchSectionsFts(propertyId, ftsQuery).map { it.toDomain() }
            }.getOrElse {
                dao.getSectionsForProperty(propertyId)
                    .map { it.toDomain() }
                    .filter { sec ->
                        sec.title.contains(query, ignoreCase = true) ||
                            sec.bodyText.contains(query, ignoreCase = true) ||
                            sec.sectionCode.contains(query, ignoreCase = true)
                    }
            }
        } else {
            dao.getSectionsForProperty(propertyId).map { it.toDomain() }
        }

        base.filter { sec ->
            (category == RuleCategory.ALL || sec.category == category) &&
                (!bookmarkedOnly || sec.isBookmarked)
        }
    }

    suspend fun toggleBookmark(sectionId: String, bookmarked: Boolean) = withContext(Dispatchers.IO) {
        dao.setSectionBookmarked(sectionId, bookmarked)
    }

    suspend fun saveHomeownerNote(sectionId: String, note: String) = withContext(Dispatchers.IO) {
        dao.updateHomeownerNote(sectionId, note.trim())
    }

    suspend fun toggleChecklistStep(stepId: String, isDone: Boolean) = withContext(Dispatchers.IO) {
        dao.setChecklistStepDone(stepId, isDone)
    }

    data class NewCaseRequest(
        val propertyId: String,
        val title: String,
        val citedSection: String,
        val caseType: ComplianceCaseType,
        val cureWindowDays: Int,
        val dailyFineUsd: Int,
    )

    suspend fun createComplianceCase(request: NewCaseRequest): ComplianceCase = withContext(Dispatchers.IO) {
        val id = "case-${UUID.randomUUID().toString().take(8)}"
        val safeCure = request.cureWindowDays.coerceIn(3, 90)
        val newCase = ComplianceCase(
            id = id,
            propertyId = request.propertyId,
            title = request.title.trim(),
            citedSection = request.citedSection.trim().ifBlank { "§9.03" },
            caseType = request.caseType,
            startEpochDay = LocalDate.now().toEpochDay(),
            cureWindowDays = safeCure,
            hearingDayOffset = safeCure + 4,
            dailyFineUsd = if (request.caseType == ComplianceCaseType.ARC_REVIEW) {
                0
            } else {
                request.dailyFineUsd.coerceIn(0, 500)
            },
            maxFineUsd = if (request.caseType == ComplianceCaseType.ARC_REVIEW) 0 else 1500,
            notes = "",
        )
        dao.upsertCase(ComplianceCaseEntity.fromDomain(newCase))

        val defaultSteps = if (request.caseType == ComplianceCaseType.ARC_REVIEW) {
            listOf(
                "Archive certified submission receipt locking Day 0",
                "Attach color swatches, site diagram & contractor specs",
                "Send deemed-approved reminder if no board reply by Day $safeCure",
            )
        } else {
            listOf(
                "Photograph site condition with date watermark",
                "Verify cited section ${newCase.citedSection} in CC&R Rule Deck",
                "Deliver written cure confirmation or request Board hearing before Day $safeCure",
            )
        }
        dao.upsertChecklistSteps(
            defaultSteps.mapIndexed { idx, label ->
                ChecklistStepEntity(
                    id = "$id-step-$idx",
                    caseId = id,
                    label = label,
                    isDone = false,
                    sortOrder = idx + 1,
                )
            },
        )
        newCase
    }

    suspend fun deleteComplianceCase(caseId: String) = withContext(Dispatchers.IO) {
        dao.deleteCaseById(caseId)
    }

    suspend fun importDocumentUri(propertyId: String, uri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val fileName = uri.lastPathSegment?.substringAfterLast('/') ?: "imported_ccr.pdf"
            val bytes = resolver.openInputStream(uri)?.use { stream ->
                val out = ByteArrayOutputStream()
                val buffer = ByteArray(8192)
                var total = 0
                var overflow = false
                while (!overflow) {
                    val read = stream.read(buffer)
                    if (read <= 0) break
                    total += read
                    if (total > PdfCcrExtractor.MAX_IMPORT_BYTES) {
                        overflow = true
                    } else {
                        out.write(buffer, 0, read)
                    }
                }
                require(!overflow) { "Document exceeds 25 MB limit" }
                out.toByteArray()
            } ?: error("Unable to open selected document")

            val extracted = PdfCcrExtractor.extractSectionsFromBytes(propertyId, fileName, bytes)
            dao.upsertSections(extracted.map { CcrSectionEntity.fromDomain(it) })
            extracted.size
        }
    }

    suspend fun saveAiAnalysis(
        propertyId: String,
        noticeSnippet: String,
        result: FineCrossCheckResult,
    ) = withContext(Dispatchers.IO) {
        dao.upsertAiHistory(
            AiAnalysisHistoryEntity(
                id = UUID.randomUUID().toString(),
                propertyId = propertyId,
                noticeSnippet = noticeSnippet.take(180),
                resultJson = json.encodeToString(result),
                createdEpochMs = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun getAllChecklistStepsOnce(): List<ChecklistStep> = withContext(Dispatchers.IO) {
        dao.getAllChecklistStepsOnce().map { it.toDomain() }
    }

    suspend fun getSnapshotForSync(): Triple<List<PropertyBinder>, List<CcrSection>, List<ComplianceCase>> =
        withContext(Dispatchers.IO) {
            Triple(
                dao.getAllProperties().map { it.toDomain() },
                dao.getAllSections().map { it.toDomain() },
                dao.getAllCases().map { it.toDomain() },
            )
        }
}
