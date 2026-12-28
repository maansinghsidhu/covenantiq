package com.northfield.covenantiq.domain.model

import com.northfield.covenantiq.R
import kotlinx.serialization.Serializable

enum class RuleCategory(val key: String, val labelResId: Int) {
    ALL("all", R.string.filter_all),
    PARKING("parking", R.string.filter_parking),
    PETS("pets", R.string.filter_pets),
    RENTALS("rentals", R.string.filter_rentals),
    SOLAR_EV("solar_ev", R.string.filter_solar_ev),
    ARC("arc", R.string.filter_arc),
    FINES("fines", R.string.filter_fines),
    ;

    companion object {
        fun fromKey(key: String): RuleCategory =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: ALL
    }
}

enum class ComplianceCaseType {
    VIOLATION_CURE,
    ARC_REVIEW,
}

enum class TimelinePhase {
    IN_CURE_WINDOW,
    HEARING_MILESTONE,
    ESCALATING_FINE,
    ARC_DEEMED_APPROVED,
}

enum class AppTier {
    FREE,
    PRO,
}

data class PropertyBinder(
    val id: String,
    val name: String,
    val cityState: String,
    val documentCount: Int,
    val strMinDays: Int,
    val petLimit: String,
    val evReadyFlag: Boolean,
    val maxDailyFineUsd: Int,
)

data class CcrSection(
    val id: String,
    val propertyId: String,
    val sectionCode: String,
    val title: String,
    val category: RuleCategory,
    val bodyText: String,
    val plainEnglishTag: String,
    val statutoryNote: String,
    val pageNumber: Int,
    val homeownerNote: String,
    val isBookmarked: Boolean,
)

data class ComplianceCase(
    val id: String,
    val propertyId: String,
    val title: String,
    val citedSection: String,
    val caseType: ComplianceCaseType,
    val startEpochDay: Long,
    val cureWindowDays: Int,
    val hearingDayOffset: Int,
    val dailyFineUsd: Int,
    val maxFineUsd: Int,
    val notes: String,
)

data class ChecklistStep(
    val id: String,
    val caseId: String,
    val label: String,
    val isDone: Boolean,
    val sortOrder: Int,
)

data class TimelinePoint(
    val dayOffset: Int,
    val accruedFineUsd: Int,
    val phase: TimelinePhase,
)

@Serializable
data class FineCrossCheckResult(
    val isLiveGemini: Boolean = false,
    val ruleSummary: String = "",
    val citedSections: List<String> = emptyList(),
    val enforceabilityFlags: List<String> = emptyList(),
    val recommendedCureDays: Int = 14,
    val boardResponseLetter: String = "",
)

data class CloudAccountState(
    val isAvailable: Boolean = false,
    val isSignedIn: Boolean = false,
    val displayName: String? = null,
    val email: String? = null,
    val uid: String? = null,
    val lastSyncEpochMs: Long = 0L,
)

data class BillingUiState(
    val isStoreConnected: Boolean = false,
    val isProActive: Boolean = false,
    val isPendingPurchase: Boolean = false,
    val monthlyPrice: String = "$4.99",
    val yearlyPrice: String = "$29.99",
    val lifetimePrice: String = "$49.99",
    val statusMessage: String? = null,
)
