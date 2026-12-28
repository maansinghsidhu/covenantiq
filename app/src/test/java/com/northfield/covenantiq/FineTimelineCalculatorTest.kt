package com.northfield.covenantiq

import com.northfield.covenantiq.domain.engine.FineTimelineCalculator
import com.northfield.covenantiq.domain.model.ComplianceCase
import com.northfield.covenantiq.domain.model.ComplianceCaseType
import com.northfield.covenantiq.domain.model.TimelinePhase
import org.junit.Assert.assertEquals
import org.junit.Test

class FineTimelineCalculatorTest {

    private val violationCase = ComplianceCase(
        id = "c1",
        propertyId = "p1",
        title = "Fence Stain Notice",
        citedSection = "§8.01",
        caseType = ComplianceCaseType.VIOLATION_CURE,
        startEpochDay = 20000L,
        cureWindowDays = 14,
        hearingDayOffset = 18,
        dailyFineUsd = 50,
        maxFineUsd = 1000,
        notes = "",
    )

    private val arcCase = ComplianceCase(
        id = "c2",
        propertyId = "p1",
        title = "Solar ARC",
        citedSection = "§7.02",
        caseType = ComplianceCaseType.ARC_REVIEW,
        startEpochDay = 20000L,
        cureWindowDays = 45,
        hearingDayOffset = 30,
        dailyFineUsd = 0,
        maxFineUsd = 0,
        notes = "",
    )

    @Test
    fun `violation accrues zero fine during cure window and caps at maxFineUsd`() {
        assertEquals(0, FineTimelineCalculator.computeAccruedFine(violationCase, 0))
        assertEquals(0, FineTimelineCalculator.computeAccruedFine(violationCase, 14))
        assertEquals(50, FineTimelineCalculator.computeAccruedFine(violationCase, 15))
        assertEquals(800, FineTimelineCalculator.computeAccruedFine(violationCase, 30))
        assertEquals(1000, FineTimelineCalculator.computeAccruedFine(violationCase, 50))
    }

    @Test
    fun `phase transitions across cure window hearing and escalating fine`() {
        assertEquals(TimelinePhase.IN_CURE_WINDOW, FineTimelineCalculator.computePhase(violationCase, 10))
        assertEquals(TimelinePhase.HEARING_MILESTONE, FineTimelineCalculator.computePhase(violationCase, 18))
        assertEquals(TimelinePhase.ESCALATING_FINE, FineTimelineCalculator.computePhase(violationCase, 25))
    }

    @Test
    fun `arc review case never accrues fines and becomes deemed approved at day 45`() {
        assertEquals(0, FineTimelineCalculator.computeAccruedFine(arcCase, 60))
        assertEquals(TimelinePhase.IN_CURE_WINDOW, FineTimelineCalculator.computePhase(arcCase, 44))
        assertEquals(TimelinePhase.ARC_DEEMED_APPROVED, FineTimelineCalculator.computePhase(arcCase, 45))
    }

    @Test
    fun `days remaining handles before and past cure deadline`() {
        assertEquals(10, FineTimelineCalculator.computeDaysRemaining(violationCase, 20004L))
        assertEquals(0, FineTimelineCalculator.computeDaysRemaining(violationCase, 20014L))
        assertEquals(-3, FineTimelineCalculator.computeDaysRemaining(violationCase, 20017L))
    }
}
