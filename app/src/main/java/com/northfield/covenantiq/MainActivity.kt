package com.northfield.covenantiq

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.ImageDecoder
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.covenantiq.ui.CovenantTab
import com.northfield.covenantiq.ui.CovenantUiState
import com.northfield.covenantiq.ui.CovenantViewModel
import com.northfield.covenantiq.ui.screens.AiBinderScreen
import com.northfield.covenantiq.ui.screens.ComplianceScreen
import com.northfield.covenantiq.ui.screens.NewComplianceCaseSheet
import com.northfield.covenantiq.ui.screens.ProPaywallSheet
import com.northfield.covenantiq.ui.screens.PropertyPickerSheet
import com.northfield.covenantiq.ui.screens.RuleDeckScreen
import com.northfield.covenantiq.ui.screens.RuleDetailSheet
import com.northfield.covenantiq.ui.screens.SettingsAndSyncSheet
import com.northfield.covenantiq.ui.theme.CovenantIqTheme

class MainActivity : ComponentActivity() {

    private val viewModel: CovenantViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) {
            viewModel.handleLaunchAction(intent?.action)
        }
        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            CovenantIqTheme(dynamicColor = state.dynamicColorEnabled) {
                CovenantRootScreen(
                    state = state,
                    viewModel = viewModel,
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.onResume()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        viewModel.handleLaunchAction(intent.action)
    }

    companion object {
        const val ACTION_SEARCH_RULES = "com.northfield.covenantiq.ACTION_SEARCH_RULES"
        const val ACTION_COMPLIANCE_TIMELINE = "com.northfield.covenantiq.ACTION_COMPLIANCE_TIMELINE"
        const val ACTION_AI_FINE_CHECK = "com.northfield.covenantiq.ACTION_AI_FINE_CHECK"
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun CovenantRootScreen(
    state: CovenantUiState,
    viewModel: CovenantViewModel,
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedRuleId by rememberSaveable { mutableStateOf<String?>(null) }
    var showNewCaseSheet by rememberSaveable { mutableStateOf(false) }
    var prefillCaseTitle by rememberSaveable { mutableStateOf("") }
    var prefillCaseSection by rememberSaveable { mutableStateOf("§9.03") }
    var showPropertyPicker by rememberSaveable { mutableStateOf(false) }
    var showSettingsSheet by rememberSaveable { mutableStateOf(false) }
    var showPaywallSheet by rememberSaveable { mutableStateOf(false) }

    val documentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) viewModel.importDocument(uri)
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview(),
    ) { bitmap ->
        if (bitmap != null) viewModel.setAiNoticeBitmap(bitmap)
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val src = ImageDecoder.createSource(context.contentResolver, uri)
                    ImageDecoder.decodeBitmap(src)
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }
            }.onSuccess { bmp -> viewModel.setAiNoticeBitmap(bmp) }
        }
    }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val activePropName = state.properties.firstOrNull { it.id == state.activePropertyId }?.name
        ?: stringResource(R.string.app_name)

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .semantics { testTagsAsResourceId = true },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineSmall,
                        )
                        Text(
                            text = stringResource(R.string.app_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    OutlinedButton(
                        onClick = { showPropertyPicker = true },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .widthIn(max = 172.dp)
                            .testTag("tag_property_selector"),
                    ) {
                        Text(
                            text = activePropName.take(18),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            Icons.Outlined.ArrowDropDown,
                            contentDescription = stringResource(R.string.cd_property_switcher),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    IconButton(
                        onClick = { showSettingsSheet = true },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("btn_settings"),
                    ) {
                        Icon(
                            Icons.Outlined.Settings,
                            contentDescription = stringResource(R.string.cd_settings),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                val tabs = listOf(
                    Triple(CovenantTab.RULE_DECK, R.string.nav_rule_deck, "tab_rule_deck"),
                    Triple(CovenantTab.COMPLIANCE, R.string.nav_compliance, "tab_compliance"),
                    Triple(CovenantTab.AI_BINDER, R.string.nav_ai_binder, "tab_ai_binder"),
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    tabs.forEachIndexed { idx, (tab, labelRes, tag) ->
                        SegmentedButton(
                            selected = state.activeTab == tab,
                            onClick = { viewModel.selectTab(tab) },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = tabs.size),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag(tag),
                        ) {
                            Text(
                                text = stringResource(labelRes),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        val launchShare: (android.net.Uri, String) -> Unit = { uri, mime ->
            val share = CovenantViewModel.shareIntentForUri(uri, mime)
            runCatching {
                context.startActivity(Intent.createChooser(share, context.getString(R.string.app_name)))
            }
        }

        when (state.activeTab) {
            CovenantTab.RULE_DECK -> RuleDeckScreen(
                state = state,
                onSearchQueryChange = viewModel::updateSearchQuery,
                onSelectCategory = viewModel::selectCategory,
                onToggleBookmarkedOnly = viewModel::toggleBookmarkedOnly,
                onResetFilters = viewModel::resetFilters,
                onToggleBookmark = viewModel::toggleRuleBookmark,
                onOpenRuleDetail = { selectedRuleId = it.id },
                onImportDocument = {
                    runCatching {
                        documentLauncher.launch(arrayOf("application/pdf", "text/plain", "text/markdown"))
                    }
                },
                onExportMarkdown = { viewModel.shareMarkdownExcerpts(launchShare) },
                modifier = contentModifier,
            )

            CovenantTab.COMPLIANCE -> ComplianceScreen(
                state = state,
                onSelectCase = viewModel::selectCase,
                onOpenNewCase = {
                    prefillCaseTitle = ""
                    prefillCaseSection = "§9.03"
                    showNewCaseSheet = true
                },
                onDeleteCase = viewModel::deleteCase,
                onSelectTimelineDay = viewModel::selectTimelineDay,
                onToggleChecklistStep = viewModel::toggleChecklistStep,
                onExportCsv = { viewModel.shareComplianceCsv(launchShare) },
                onExportPdf = {
                    viewModel.shareDisputePdfPacket(
                        onShareUri = launchShare,
                        onRequirePro = { showPaywallSheet = true },
                    )
                },
                modifier = contentModifier,
            )

            CovenantTab.AI_BINDER -> AiBinderScreen(
                state = state,
                onNoticeInputChange = viewModel::updateAiNoticeInput,
                onSnapPhoto = {
                    runCatching { cameraLauncher.launch(null) }
                        .onFailure { viewModel.loadSampleNotice() }
                },
                onPickImage = {
                    runCatching {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    }
                },
                onLoadSampleNotice = viewModel::loadSampleNotice,
                onAnalyzeNotice = {
                    viewModel.runAiCrossCheck(onRequirePro = { showPaywallSheet = true })
                },
                onCopyBoardLetter = { letter ->
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    clipboard?.setPrimaryClip(ClipData.newPlainText("HOA Board Letter", letter))
                    viewModel.showMessage(context.getString(R.string.feedback_copied))
                },
                onImportDocument = {
                    runCatching {
                        documentLauncher.launch(arrayOf("application/pdf", "text/plain", "text/markdown"))
                    }
                },
                onExportPdfPacket = {
                    viewModel.shareDisputePdfPacket(
                        onShareUri = launchShare,
                        onRequirePro = { showPaywallSheet = true },
                    )
                },
                onOpenPaywall = { showPaywallSheet = true },
                modifier = contentModifier,
            )
        }
    }

    val detailRule = selectedRuleId?.let { id -> state.sections.firstOrNull { it.id == id } }
    if (detailRule != null) {
        RuleDetailSheet(
            section = detailRule,
            onDismiss = { selectedRuleId = null },
            onSaveNote = { note -> viewModel.saveHomeownerNote(detailRule.id, note) },
            onLogViolationFromRule = { rule ->
                selectedRuleId = null
                prefillCaseTitle = rule.title.take(40)
                prefillCaseSection = rule.sectionCode
                showNewCaseSheet = true
            },
        )
    }

    if (showNewCaseSheet) {
        NewComplianceCaseSheet(
            initialTitle = prefillCaseTitle,
            initialSection = prefillCaseSection,
            onDismiss = { showNewCaseSheet = false },
            onCreate = viewModel::createComplianceCase,
        )
    }

    if (showPropertyPicker) {
        PropertyPickerSheet(
            properties = state.properties,
            activePropertyId = state.activePropertyId,
            onSelectProperty = viewModel::selectProperty,
            onDismiss = { showPropertyPicker = false },
        )
    }

    if (showSettingsSheet) {
        SettingsAndSyncSheet(
            state = state,
            onDismiss = { showSettingsSheet = false },
            onToggleDynamicColor = viewModel::setDynamicColorEnabled,
            onToggleProPreview = viewModel::setProPreviewOverride,
            onOpenPaywall = {
                showSettingsSheet = false
                showPaywallSheet = true
            },
            onSignInGoogle = { viewModel.signInWithGoogle(activity) },
            onSignOutGoogle = viewModel::signOutGoogle,
            onSyncNow = viewModel::syncCloudNow,
        )
    }

    if (showPaywallSheet) {
        ProPaywallSheet(
            state = state,
            onDismiss = { showPaywallSheet = false },
            onBuyMonthly = { viewModel.purchaseProPlan(activity, CovenantViewModel.SKU_MONTHLY) },
            onBuyYearly = { viewModel.purchaseProPlan(activity, CovenantViewModel.SKU_YEARLY) },
            onBuyLifetime = { viewModel.purchaseProPlan(activity, CovenantViewModel.SKU_LIFETIME) },
            onRestore = viewModel::restorePurchases,
        )
    }
}
