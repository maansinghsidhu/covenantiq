package com.northfield.covenantiq

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.northfield.covenantiq.data.CovenantRepository
import com.northfield.covenantiq.data.ai.FineCrossExaminerRepository
import com.northfield.covenantiq.data.local.CovenantDatabase
import com.northfield.covenantiq.data.local.CovenantSampleCorpus
import com.northfield.covenantiq.domain.model.ComplianceCaseType
import com.northfield.covenantiq.domain.model.RuleCategory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FineCrossExaminerAndRepoTest {

    private lateinit var context: Context
    private lateinit var db: CovenantDatabase
    private lateinit var repo: CovenantRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, CovenantDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = CovenantRepository(context, db.covenantDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `seed and fts4 search return matching solar and rental rules`() = runTest {
        repo.ensureSeeded()
        val solarHits = repo.searchSections(
            propertyId = CovenantSampleCorpus.DEFAULT_PROPERTY_ID,
            query = "solar",
            category = RuleCategory.ALL,
            bookmarkedOnly = false,
        )
        assertTrue(solarHits.any { it.sectionCode == "§7.02" })

        val bookmarked = repo.searchSections(
            propertyId = CovenantSampleCorpus.DEFAULT_PROPERTY_ID,
            query = "",
            category = RuleCategory.ALL,
            bookmarkedOnly = true,
        )
        assertTrue(bookmarked.isNotEmpty())
        assertTrue(bookmarked.all { it.isBookmarked })
    }

    @Test
    fun `create case seeds checklist steps and delete removes them`() = runTest {
        repo.ensureSeeded()
        val created = repo.createComplianceCase(
            CovenantRepository.NewCaseRequest(
                propertyId = CovenantSampleCorpus.DEFAULT_PROPERTY_ID,
                title = "RV Driveway Notice",
                citedSection = "§4.02",
                caseType = ComplianceCaseType.VIOLATION_CURE,
                cureWindowDays = 14,
                dailyFineUsd = 25,
            ),
        )
        val steps = repo.observeAllChecklistSteps().first().filter { it.caseId == created.id }
        assertEquals(3, steps.size)

        repo.toggleChecklistStep(steps.first().id, true)
        val updated = repo.observeAllChecklistSteps().first().first { it.id == steps.first().id }
        assertTrue(updated.isDone)

        repo.deleteComplianceCase(created.id)
        val remaining = repo.observeAllChecklistSteps().first().filter { it.caseId == created.id }
        assertTrue(remaining.isEmpty())
    }

    @Test
    fun `offline cross examiner returns structured citations and board response letter`() = runTest {
        repo.ensureSeeded()
        val sections = repo.observeSections(CovenantSampleCorpus.DEFAULT_PROPERTY_ID).first()
        val examiner = FineCrossExaminerRepository(context)
        val result = examiner.analyzeNotice(
            propertyName = "Oakridge Commons HOA",
            noticeText = "Fence stain violation under Section 8.01 with $50/day fine.",
            noticeImage = null,
            indexedSections = sections,
        )
        assertFalse(result.isLiveGemini)
        assertTrue(result.citedSections.isNotEmpty())
        assertTrue(result.boardResponseLetter.contains("Oakridge Commons HOA"))
        assertTrue(result.enforceabilityFlags.isNotEmpty())
    }
}
