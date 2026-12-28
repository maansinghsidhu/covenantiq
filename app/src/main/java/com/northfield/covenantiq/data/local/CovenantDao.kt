package com.northfield.covenantiq.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface CovenantDao {

    @Query("SELECT * FROM property_binders ORDER BY name ASC")
    fun observeProperties(): Flow<List<PropertyBinderEntity>>

    @Query("SELECT * FROM property_binders ORDER BY name ASC")
    suspend fun getAllProperties(): List<PropertyBinderEntity>

    @Query("SELECT COUNT(*) FROM property_binders")
    suspend fun countProperties(): Int

    @Upsert
    suspend fun upsertProperties(items: List<PropertyBinderEntity>)

    @Upsert
    suspend fun upsertProperty(item: PropertyBinderEntity)

    @Query("SELECT * FROM ccr_sections WHERE propertyId = :propertyId ORDER BY sectionCode ASC")
    fun observeSections(propertyId: String): Flow<List<CcrSectionEntity>>

    @Query("SELECT * FROM ccr_sections WHERE propertyId = :propertyId ORDER BY sectionCode ASC")
    suspend fun getSectionsForProperty(propertyId: String): List<CcrSectionEntity>

    @Query("SELECT * FROM ccr_sections ORDER BY sectionCode ASC")
    suspend fun getAllSections(): List<CcrSectionEntity>

    @Query(
        """
        SELECT ccr_sections.* FROM ccr_sections
        JOIN ccr_sections_fts ON ccr_sections.rowid = ccr_sections_fts.rowid
        WHERE ccr_sections.propertyId = :propertyId
          AND ccr_sections_fts MATCH :ftsQuery
        ORDER BY ccr_sections.sectionCode ASC
        """,
    )
    suspend fun searchSectionsFts(propertyId: String, ftsQuery: String): List<CcrSectionEntity>

    @Upsert
    suspend fun upsertSections(sections: List<CcrSectionEntity>)

    @Upsert
    suspend fun upsertSection(section: CcrSectionEntity)

    @Query("UPDATE ccr_sections SET isBookmarked = :bookmarked WHERE id = :sectionId")
    suspend fun setSectionBookmarked(sectionId: String, bookmarked: Boolean)

    @Query("UPDATE ccr_sections SET homeownerNote = :note WHERE id = :sectionId")
    suspend fun updateHomeownerNote(sectionId: String, note: String)

    @Query("SELECT * FROM compliance_cases WHERE propertyId = :propertyId ORDER BY startEpochDay DESC")
    fun observeCases(propertyId: String): Flow<List<ComplianceCaseEntity>>

    @Query("SELECT * FROM compliance_cases ORDER BY startEpochDay DESC")
    suspend fun getAllCases(): List<ComplianceCaseEntity>

    @Upsert
    suspend fun upsertCases(cases: List<ComplianceCaseEntity>)

    @Upsert
    suspend fun upsertCase(item: ComplianceCaseEntity)

    @Query("DELETE FROM compliance_cases WHERE id = :caseId")
    suspend fun deleteCaseById(caseId: String)

    @Query("SELECT * FROM checklist_steps ORDER BY sortOrder ASC")
    fun observeAllChecklistSteps(): Flow<List<ChecklistStepEntity>>

    @Query("SELECT * FROM checklist_steps ORDER BY sortOrder ASC")
    suspend fun getAllChecklistStepsOnce(): List<ChecklistStepEntity>

    @Query("SELECT * FROM checklist_steps WHERE caseId = :caseId ORDER BY sortOrder ASC")
    suspend fun getChecklistForCase(caseId: String): List<ChecklistStepEntity>

    @Upsert
    suspend fun upsertChecklistSteps(steps: List<ChecklistStepEntity>)

    @Query("UPDATE checklist_steps SET isDone = :isDone WHERE id = :stepId")
    suspend fun setChecklistStepDone(stepId: String, isDone: Boolean)

    @Upsert
    suspend fun upsertAiHistory(entry: AiAnalysisHistoryEntity)

    @Query("SELECT * FROM ai_analysis_history WHERE propertyId = :propertyId ORDER BY createdEpochMs DESC LIMIT 10")
    fun observeAiHistory(propertyId: String): Flow<List<AiAnalysisHistoryEntity>>
}
