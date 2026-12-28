package com.northfield.covenantiq.ui

import android.app.Activity
import android.app.Application
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.northfield.covenantiq.CovenantIqApp
import com.northfield.covenantiq.MainActivity
import com.northfield.covenantiq.R
import com.northfield.covenantiq.data.billing.PlayBillingManager
import com.northfield.covenantiq.data.local.CovenantSampleCorpus
import com.northfield.covenantiq.data.preferences.UserPrefsSnapshot
import com.northfield.covenantiq.domain.engine.ExportSanitizer
import com.northfield.covenantiq.domain.model.AppTier
import com.northfield.covenantiq.domain.model.BillingUiState
import com.northfield.covenantiq.domain.model.CcrSection
import com.northfield.covenantiq.domain.model.ChecklistStep
import com.northfield.covenantiq.domain.model.CloudAccountState
import com.northfield.covenantiq.domain.model.ComplianceCase
import com.northfield.covenantiq.domain.model.ComplianceCaseType
import com.northfield.covenantiq.domain.model.FineCrossCheckResult
import com.northfield.covenantiq.domain.model.PropertyBinder
import com.northfield.covenantiq.domain.model.RuleCategory
import com.northfield.covenantiq.widget.CovenantDeadlineWidget
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

enum class CovenantTab {
    RULE_DECK,
    COMPLIANCE,
    AI_BINDER,
}

data class CovenantUiState(
    val isLoading: Boolean = true,
    val activeTab: CovenantTab = CovenantTab.RULE_DECK,
    val properties: List<PropertyBinder> = emptyList(),
    val activePropertyId: String = CovenantSampleCorpus.DEFAULT_PROPERTY_ID,
    val searchQuery: String = "",
    val selectedCategory: RuleCategory = RuleCategory.ALL,
    val bookmarkedOnly: Boolean = false,
    val sections: List<CcrSection> = emptyList(),
    val filteredSections: List<CcrSection> = emptyList(),
    val cases: List<ComplianceCase> = emptyList(),
    val activeCaseId: String? = null,
    val selectedTimelineDay: Int = 18,
    val checklistSteps: List<ChecklistStep> = emptyList(),
    val dynamicColorEnabled: Boolean = false,
    val proPreviewOverride: Boolean = false,
    val appTier: AppTier = AppTier.FREE,
    val billingState: BillingUiState = BillingUiState(),
    val cloudState: CloudAccountState = CloudAccountState(),
    val aiNoticeInput: String = "",
    val aiNoticeBitmap: Bitmap? = null,
    val aiAnalyzing: Boolean = false,
    val aiResult: FineCrossCheckResult? = null,
    val snackbarMessage: String? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
class CovenantViewModel @JvmOverloads constructor(
    application: Application,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle(),
) : AndroidViewModel(application) {

    private val app = application as CovenantIqApp
    private val repo = app.covenantRepository
    private val prefsRepo = app.preferencesRepository
    private val billing = app.billingManager
    private val aiRepo = app.fineCrossExaminerRepository
    private val cloudSync = app.cloudSyncRepository
    private val pdfGenerator = app.pdfPacketGenerator

    private val activeTabFlow = savedStateHandle.getStateFlow(KEY_TAB, CovenantTab.RULE_DECK.name)
    private val searchQueryFlow = savedStateHandle.getStateFlow(KEY_SEARCH, "")
    private val categoryFlow = savedStateHandle.getStateFlow(KEY_CATEGORY, RuleCategory.ALL.key)
    private val bookmarkedOnlyFlow = savedStateHandle.getStateFlow(KEY_BOOKMARKED, false)
    private val activeCaseIdFlow = savedStateHandle.getStateFlow<String?>(KEY_CASE_ID, null)
    private val selectedDayFlow = savedStateHandle.getStateFlow(KEY_DAY, 18)
    private val aiNoticeInputFlow = savedStateHandle.getStateFlow(KEY_AI_INPUT, "")
    private val aiBitmapFlow = MutableStateFlow<Bitmap?>(null)
    private val aiAnalyzingFlow = MutableStateFlow(false)
    private val aiResultFlow = MutableStateFlow<FineCrossCheckResult?>(null)
    private val snackbarFlow = MutableStateFlow<String?>(null)
    private val seededFlow = MutableStateFlow(false)

    private val prefsFlow = prefsRepo.prefsFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        UserPrefsSnapshot(),
    )

    private val activePropertyIdFlow = prefsFlow.combine(seededFlow) { prefs, _ ->
        prefs.activePropertyId
    }

    private val sectionsFlow = activePropertyIdFlow.flatMapLatest { propId ->
        repo.observeSections(propId)
    }

    private val casesFlow = activePropertyIdFlow.flatMapLatest { propId ->
        repo.observeCases(propId)
    }

    private val filteredSectionsFlow = combine(
        activePropertyIdFlow,
        searchQueryFlow,
        categoryFlow,
        bookmarkedOnlyFlow,
        sectionsFlow,
    ) { propId, query, catKey, bookmarkedOnly, allForProp ->
        val cat = RuleCategory.fromKey(catKey)
        if (query.isBlank()) {
            allForProp.filter { sec ->
                (cat == RuleCategory.ALL || sec.category == cat) &&
                    (!bookmarkedOnly || sec.isBookmarked)
            }
        } else {
            repo.searchSections(propId, query, cat, bookmarkedOnly)
        }
    }

    val uiState: StateFlow<CovenantUiState> = combine(
        listOf(
            seededFlow,
            activeTabFlow,
            repo.observeProperties(),
            prefsFlow,
            searchQueryFlow,
            categoryFlow,
            bookmarkedOnlyFlow,
            sectionsFlow,
            filteredSectionsFlow,
            casesFlow,
            activeCaseIdFlow,
            selectedDayFlow,
            repo.observeAllChecklistSteps(),
            billing.state,
            cloudSync.accountState,
            aiNoticeInputFlow,
            aiBitmapFlow,
            aiAnalyzingFlow,
            aiResultFlow,
            snackbarFlow,
        ),
    ) { values ->
        val seeded = values[0] as Boolean
        val tabName = values[1] as String
        val tab = runCatching { CovenantTab.valueOf(tabName) }.getOrDefault(CovenantTab.RULE_DECK)

        @Suppress("UNCHECKED_CAST")
        val props = values[2] as List<PropertyBinder>
        val prefs = values[3] as UserPrefsSnapshot
        val query = values[4] as String
        val catKey = values[5] as String
        val cat = RuleCategory.fromKey(catKey)
        val bookmarkedOnly = values[6] as Boolean

        @Suppress("UNCHECKED_CAST")
        val sections = values[7] as List<CcrSection>

        @Suppress("UNCHECKED_CAST")
        val filtered = values[8] as List<CcrSection>

        @Suppress("UNCHECKED_CAST")
        val cases = values[9] as List<ComplianceCase>
        val requestedCaseId = values[10] as String?
        val day = values[11] as Int

        @Suppress("UNCHECKED_CAST")
        val allSteps = values[12] as List<ChecklistStep>
        val billingState = values[13] as BillingUiState
        val cloudState = values[14] as CloudAccountState
        val aiInput = values[15] as String
        val aiBitmap = values[16] as Bitmap?
        val aiBusy = values[17] as Boolean
        val aiRes = values[18] as FineCrossCheckResult?
        val snack = values[19] as String?

        val resolvedCaseId = requestedCaseId?.takeIf { id -> cases.any { it.id == id } }
            ?: cases.firstOrNull()?.id
        val isPro = billingState.isProActive || prefs.billingProActive || prefs.proPreviewOverride

        CovenantUiState(
            isLoading = !seeded,
            activeTab = tab,
            properties = props,
            activePropertyId = prefs.activePropertyId,
            searchQuery = query,
            selectedCategory = cat,
            bookmarkedOnly = bookmarkedOnly,
            sections = sections,
            filteredSections = filtered,
            cases = cases,
            activeCaseId = resolvedCaseId,
            selectedTimelineDay = day,
            checklistSteps = allSteps.filter { it.caseId == resolvedCaseId },
            dynamicColorEnabled = prefs.dynamicColorEnabled,
            proPreviewOverride = prefs.proPreviewOverride,
            appTier = if (isPro) AppTier.PRO else AppTier.FREE,
            billingState = billingState,
            cloudState = cloudState,
            aiNoticeInput = aiInput,
            aiNoticeBitmap = aiBitmap,
            aiAnalyzing = aiBusy,
            aiResult = aiRes,
            snackbarMessage = snack,
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        CovenantUiState(),
    )

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
            cloudSync.refreshAuthState()
            seededFlow.value = true
            refreshWidgets()
        }
    }

    fun onResume() {
        billing.refreshPurchases()
        viewModelScope.launch {
            cloudSync.refreshAuthState()
        }
    }

    fun handleLaunchAction(action: String?) {
        when (action) {
            MainActivity.ACTION_COMPLIANCE_TIMELINE -> savedStateHandle[KEY_TAB] = CovenantTab.COMPLIANCE.name
            MainActivity.ACTION_AI_FINE_CHECK -> savedStateHandle[KEY_TAB] = CovenantTab.AI_BINDER.name
            MainActivity.ACTION_SEARCH_RULES -> savedStateHandle[KEY_TAB] = CovenantTab.RULE_DECK.name
        }
    }

    fun selectTab(tab: CovenantTab) {
        savedStateHandle[KEY_TAB] = tab.name
    }

    fun updateSearchQuery(query: String) {
        savedStateHandle[KEY_SEARCH] = query
    }

    fun selectCategory(category: RuleCategory) {
        savedStateHandle[KEY_CATEGORY] = category.key
    }

    fun toggleBookmarkedOnly() {
        savedStateHandle[KEY_BOOKMARKED] = !bookmarkedOnlyFlow.value
    }

    fun resetFilters() {
        savedStateHandle[KEY_SEARCH] = ""
        savedStateHandle[KEY_CATEGORY] = RuleCategory.ALL.key
        savedStateHandle[KEY_BOOKMARKED] = false
    }

    fun selectProperty(propertyId: String) {
        viewModelScope.launch {
            prefsRepo.setActivePropertyId(propertyId)
            savedStateHandle[KEY_CASE_ID] = null
        }
    }

    fun toggleRuleBookmark(section: CcrSection) {
        viewModelScope.launch {
            repo.toggleBookmark(section.id, !section.isBookmarked)
        }
    }

    fun saveHomeownerNote(sectionId: String, note: String) {
        viewModelScope.launch {
            repo.saveHomeownerNote(sectionId, note)
            snackbarFlow.value = app.getString(R.string.feedback_note_saved)
        }
    }

    fun selectCase(caseId: String) {
        savedStateHandle[KEY_CASE_ID] = caseId
    }

    fun selectTimelineDay(day: Int) {
        savedStateHandle[KEY_DAY] = day.coerceIn(0, 60)
    }

    fun toggleChecklistStep(step: ChecklistStep) {
        viewModelScope.launch {
            repo.toggleChecklistStep(step.id, !step.isDone)
        }
    }

    fun createComplianceCase(
        title: String,
        citedSection: String,
        caseType: ComplianceCaseType,
        cureWindowDays: Int,
        dailyFineUsd: Int,
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val created = repo.createComplianceCase(
                com.northfield.covenantiq.data.CovenantRepository.NewCaseRequest(
                    propertyId = uiState.value.activePropertyId,
                    title = title,
                    citedSection = citedSection,
                    caseType = caseType,
                    cureWindowDays = cureWindowDays,
                    dailyFineUsd = dailyFineUsd,
                ),
            )
            savedStateHandle[KEY_CASE_ID] = created.id
            savedStateHandle[KEY_TAB] = CovenantTab.COMPLIANCE.name
            refreshWidgets()
        }
    }

    fun deleteCase(caseId: String) {
        viewModelScope.launch {
            repo.deleteComplianceCase(caseId)
            savedStateHandle[KEY_CASE_ID] = null
            refreshWidgets()
        }
    }

    fun importDocument(uri: Uri) {
        viewModelScope.launch {
            val propId = uiState.value.activePropertyId
            val fileName = uri.lastPathSegment?.substringAfterLast('/') ?: "ccr_document.pdf"
            repo.importDocumentUri(propId, uri)
                .onSuccess { count ->
                    snackbarFlow.value = app.getString(R.string.feedback_import_success, count, fileName)
                }
                .onFailure { err ->
                    snackbarFlow.value = app.getString(
                        R.string.feedback_import_error,
                        err.localizedMessage ?: "Unsupported file",
                    )
                }
        }
    }

    fun shareMarkdownExcerpts(onShareUri: (Uri, String) -> Unit) {
        viewModelScope.launch {
            val state = uiState.value
            val propName = state.properties.firstOrNull { it.id == state.activePropertyId }?.name
                ?: "HOA Binder"
            val chosen = state.filteredSections.ifEmpty { state.sections }.take(12)
            val md = ExportSanitizer.buildMarkdownExcerptSummary(propName, chosen)
            val uri = pdfGenerator.writeTextExport("covenantiq_excerpts.md", md)
            snackbarFlow.value = app.getString(R.string.feedback_exported_file, "covenantiq_excerpts.md")
            onShareUri(uri, "text/markdown")
        }
    }

    fun shareComplianceCsv(onShareUri: (Uri, String) -> Unit) {
        viewModelScope.launch {
            val state = uiState.value
            val stepsByCase = repo.getAllChecklistStepsOnce().groupBy { it.caseId }
            val csv = ExportSanitizer.buildCsvComplianceLog(
                cases = state.cases,
                stepsByCase = stepsByCase,
                currentEpochDay = LocalDate.now().toEpochDay(),
            )
            val uri = pdfGenerator.writeTextExport("covenantiq_compliance_log.csv", csv)
            snackbarFlow.value = app.getString(R.string.feedback_exported_file, "covenantiq_compliance_log.csv")
            onShareUri(uri, "text/csv")
        }
    }

    fun shareDisputePdfPacket(onShareUri: (Uri, String) -> Unit, onRequirePro: () -> Unit) {
        val state = uiState.value
        if (state.appTier != AppTier.PRO) {
            onRequirePro()
            return
        }
        viewModelScope.launch {
            val propName = state.properties.firstOrNull { it.id == state.activePropertyId }?.name
                ?: "HOA Binder"
            val activeCase = state.cases.firstOrNull { it.id == state.activeCaseId } ?: state.cases.firstOrNull()
            val cited = state.sections.filter { it.isBookmarked }.ifEmpty { state.sections.take(4) }
            val uri = pdfGenerator.generateArcDisputePacketPdf(
                propertyName = propName,
                activeCase = activeCase,
                steps = state.checklistSteps,
                citedSections = cited,
            )
            snackbarFlow.value = app.getString(R.string.feedback_exported_file, "dispute_packet.pdf")
            onShareUri(uri, "application/pdf")
        }
    }

    fun updateAiNoticeInput(text: String) {
        savedStateHandle[KEY_AI_INPUT] = text
    }

    fun setAiNoticeBitmap(bitmap: Bitmap?) {
        aiBitmapFlow.value = bitmap
    }

    fun loadSampleNotice() {
        savedStateHandle[KEY_AI_INPUT] = "HOA NOTICE OF VIOLATION: Pursuant to Section 8.01 & 9.03, " +
            "your side-yard cedar fence stain appears out of palette. " +
            "Cure within 14 days or a $50/day fine will begin without further notice."
    }

    fun runAiCrossCheck(onRequirePro: () -> Unit) {
        val state = uiState.value
        if (state.appTier != AppTier.PRO) {
            onRequirePro()
            return
        }
        val text = state.aiNoticeInput.ifBlank {
            "Check active violation notice against §8.01 and §9.03"
        }
        viewModelScope.launch {
            aiAnalyzingFlow.value = true
            val propName = state.properties.firstOrNull { it.id == state.activePropertyId }?.name
                ?: "Oakridge Commons HOA"
            val result = aiRepo.analyzeNotice(
                propertyName = propName,
                noticeText = text,
                noticeImage = state.aiNoticeBitmap,
                indexedSections = state.sections,
            )
            aiResultFlow.value = result
            repo.saveAiAnalysis(state.activePropertyId, text, result)
            aiAnalyzingFlow.value = false
        }
    }

    fun setDynamicColorEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setDynamicColorEnabled(enabled)
        }
    }

    fun setProPreviewOverride(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setProPreviewOverride(enabled)
        }
    }

    fun purchaseProPlan(activity: Activity?, productId: String) {
        if (activity == null) return
        billing.launchPurchase(activity, productId)
    }

    fun restorePurchases() {
        billing.refreshPurchases()
    }

    fun signInWithGoogle(activity: Activity?) {
        if (activity == null) return
        viewModelScope.launch {
            cloudSync.signInWithGoogle(activity)
                .onFailure { err ->
                    snackbarFlow.value = err.localizedMessage
                        ?: app.getString(R.string.feedback_sync_local_only)
                }
        }
    }

    fun signOutGoogle() {
        viewModelScope.launch {
            cloudSync.signOut()
        }
    }

    fun syncCloudNow() {
        viewModelScope.launch {
            val (props, secs, cases) = repo.getSnapshotForSync()
            cloudSync.syncBinderSnapshot(props, secs, cases)
                .onSuccess {
                    snackbarFlow.value = app.getString(R.string.feedback_sync_complete)
                }
                .onFailure { err ->
                    snackbarFlow.value = err.localizedMessage
                        ?: app.getString(R.string.feedback_sync_local_only)
                }
        }
    }

    fun showMessage(message: String) {
        snackbarFlow.value = message
    }

    fun clearSnackbar() {
        snackbarFlow.value = null
    }

    private fun refreshWidgets() {
        viewModelScope.launch {
            runCatching { CovenantDeadlineWidget().updateAll(app) }
        }
    }

    companion object {
        private const val KEY_TAB = "active_tab"
        private const val KEY_SEARCH = "search_query"
        private const val KEY_CATEGORY = "selected_category"
        private const val KEY_BOOKMARKED = "bookmarked_only"
        private const val KEY_CASE_ID = "active_case_id"
        private const val KEY_DAY = "selected_timeline_day"
        private const val KEY_AI_INPUT = "ai_notice_input"

        val SKU_MONTHLY: String = PlayBillingManager.SKU_MONTHLY
        val SKU_YEARLY: String = PlayBillingManager.SKU_YEARLY
        val SKU_LIFETIME: String = PlayBillingManager.SKU_LIFETIME

        fun shareIntentForUri(uri: Uri, mimeType: String): Intent =
            Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
    }
}
