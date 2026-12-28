package com.northfield.covenantiq.domain.engine

import com.northfield.covenantiq.domain.model.ComplianceCase
import com.northfield.covenantiq.domain.model.ComplianceCaseType
import com.northfield.covenantiq.domain.model.TimelinePhase
import com.northfield.covenantiq.domain.model.TimelinePoint
import kotlin.math.max
import kotlin.math.min

object FineTimelineCalculator {

    fun computeAccruedFine(case: ComplianceCase, dayOffset: Int): Int {
        val safeDay = max(0, dayOffset)
        if (case.caseType == ComplianceCaseType.ARC_REVIEW) {
            return 0
        }
        val cureEnd = max(1, case.cureWindowDays)
        if (safeDay <= cureEnd) {
            return 0
        }
        val penaltyDays = safeDay - cureEnd
        val raw = penaltyDays * max(0, case.dailyFineUsd)
        return if (case.maxFineUsd > 0) min(raw, case.maxFineUsd) else raw
    }

    fun computePhase(case: ComplianceCase, dayOffset: Int): TimelinePhase {
        val safeDay = max(0, dayOffset)
        val cureEnd = max(1, case.cureWindowDays)
        return when {
            case.caseType == ComplianceCaseType.ARC_REVIEW && safeDay >= cureEnd ->
                TimelinePhase.ARC_DEEMED_APPROVED
            safeDay == case.hearingDayOffset && case.hearingDayOffset > 0 ->
                TimelinePhase.HEARING_MILESTONE
            safeDay <= cureEnd ->
                TimelinePhase.IN_CURE_WINDOW
            else ->
                TimelinePhase.ESCALATING_FINE
        }
    }

    fun computeDaysRemaining(case: ComplianceCase, currentEpochDay: Long): Int {
        val elapsed = (currentEpochDay - case.startEpochDay).toInt()
        return max(1, case.cureWindowDays) - elapsed
    }

    fun buildCurvePoints(case: ComplianceCase, maxDays: Int = 60): List<TimelinePoint> {
        val upper = max(maxDays, case.cureWindowDays + 15)
        return (0..upper).map { day ->
            TimelinePoint(
                dayOffset = day,
                accruedFineUsd = computeAccruedFine(case, day),
                phase = computePhase(case, day),
            )
        }
    }
}
