package com.northfield.covenantiq.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Fts4
import androidx.room.FtsOptions
import androidx.room.Index
import androidx.room.PrimaryKey
import com.northfield.covenantiq.domain.model.CcrSection
import com.northfield.covenantiq.domain.model.ChecklistStep
import com.northfield.covenantiq.domain.model.ComplianceCase
import com.northfield.covenantiq.domain.model.ComplianceCaseType
import com.northfield.covenantiq.domain.model.PropertyBinder
import com.northfield.covenantiq.domain.model.RuleCategory

@Entity(tableName = "property_binders")
data class PropertyBinderEntity(
    @PrimaryKey val id: String,
    val name: String,
    val cityState: String,
    val documentCount: Int,
    val strMinDays: Int,
    val petLimit: String,
    val evReadyFlag: Boolean,
    val maxDailyFineUsd: Int,
) {
    fun toDomain(): PropertyBinder = PropertyBinder(
        id = id,
        name = name,
        cityState = cityState,
        documentCount = documentCount,
        strMinDays = strMinDays,
        petLimit = petLimit,
        evReadyFlag = evReadyFlag,
        maxDailyFineUsd = maxDailyFineUsd,
    )
}

@Entity(
    tableName = "ccr_sections",
    indices = [Index(value = ["propertyId", "categoryKey"])],
)
data class CcrSectionEntity(
    @PrimaryKey val id: String,
    val propertyId: String,
    val sectionCode: String,
    val title: String,
    val categoryKey: String,
    val bodyText: String,
    val plainEnglishTag: String,
    val statutoryNote: String,
    val pageNumber: Int,
    val homeownerNote: String,
    val isBookmarked: Boolean,
) {
    fun toDomain(): CcrSection = CcrSection(
        id = id,
        propertyId = propertyId,
        sectionCode = sectionCode,
        title = title,
        category = RuleCategory.fromKey(categoryKey),
        bodyText = bodyText,
        plainEnglishTag = plainEnglishTag,
        statutoryNote = statutoryNote,
        pageNumber = pageNumber,
        homeownerNote = homeownerNote,
        isBookmarked = isBookmarked,
    )

    companion object {
        fun fromDomain(section: CcrSection): CcrSectionEntity = CcrSectionEntity(
            id = section.id,
            propertyId = section.propertyId,
            sectionCode = section.sectionCode,
            title = section.title,
            categoryKey = section.category.key,
            bodyText = section.bodyText,
            plainEnglishTag = section.plainEnglishTag,
            statutoryNote = section.statutoryNote,
            pageNumber = section.pageNumber,
            homeownerNote = section.homeownerNote,
            isBookmarked = section.isBookmarked,
        )
    }
}

@Fts4(
    contentEntity = CcrSectionEntity::class,
    tokenizer = FtsOptions.TOKENIZER_UNICODE61,
)
@Entity(tableName = "ccr_sections_fts")
data class CcrSectionFtsEntity(
    val sectionCode: String,
    val title: String,
    val categoryKey: String,
    val bodyText: String,
    val plainEnglishTag: String,
    val homeownerNote: String,
)

@Entity(
    tableName = "compliance_cases",
    indices = [Index(value = ["propertyId"])],
)
data class ComplianceCaseEntity(
    @PrimaryKey val id: String,
    val propertyId: String,
    val title: String,
    val citedSection: String,
    val caseType: String,
    val startEpochDay: Long,
    val cureWindowDays: Int,
    val hearingDayOffset: Int,
    val dailyFineUsd: Int,
    val maxFineUsd: Int,
    val notes: String,
) {
    fun toDomain(): ComplianceCase = ComplianceCase(
        id = id,
        propertyId = propertyId,
        title = title,
        citedSection = citedSection,
        caseType = runCatching { ComplianceCaseType.valueOf(caseType) }
            .getOrDefault(ComplianceCaseType.VIOLATION_CURE),
        startEpochDay = startEpochDay,
        cureWindowDays = cureWindowDays,
        hearingDayOffset = hearingDayOffset,
        dailyFineUsd = dailyFineUsd,
        maxFineUsd = maxFineUsd,
        notes = notes,
    )

    companion object {
        fun fromDomain(item: ComplianceCase): ComplianceCaseEntity = ComplianceCaseEntity(
            id = item.id,
            propertyId = item.propertyId,
            title = item.title,
            citedSection = item.citedSection,
            caseType = item.caseType.name,
            startEpochDay = item.startEpochDay,
            cureWindowDays = item.cureWindowDays,
            hearingDayOffset = item.hearingDayOffset,
            dailyFineUsd = item.dailyFineUsd,
            maxFineUsd = item.maxFineUsd,
            notes = item.notes,
        )
    }
}

@Entity(
    tableName = "checklist_steps",
    foreignKeys = [
        ForeignKey(
            entity = ComplianceCaseEntity::class,
            parentColumns = ["id"],
            childColumns = ["caseId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["caseId"])],
)
data class ChecklistStepEntity(
    @PrimaryKey val id: String,
    val caseId: String,
    val label: String,
    val isDone: Boolean,
    val sortOrder: Int,
) {
    fun toDomain(): ChecklistStep = ChecklistStep(
        id = id,
        caseId = caseId,
        label = label,
        isDone = isDone,
        sortOrder = sortOrder,
    )

    companion object {
        fun fromDomain(step: ChecklistStep): ChecklistStepEntity = ChecklistStepEntity(
            id = step.id,
            caseId = step.caseId,
            label = step.label,
            isDone = step.isDone,
            sortOrder = step.sortOrder,
        )
    }
}

@Entity(tableName = "ai_analysis_history")
data class AiAnalysisHistoryEntity(
    @PrimaryKey val id: String,
    val propertyId: String,
    val noticeSnippet: String,
    val resultJson: String,
    @ColumnInfo(defaultValue = "0")
    val createdEpochMs: Long,
)
