package com.northfield.covenantiq.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.northfield.covenantiq.R
import com.northfield.covenantiq.domain.model.AppTier
import com.northfield.covenantiq.domain.model.CcrSection
import com.northfield.covenantiq.domain.model.ComplianceCaseType
import com.northfield.covenantiq.domain.model.PropertyBinder
import com.northfield.covenantiq.ui.CovenantUiState
import com.northfield.covenantiq.ui.CovenantViewModel
import com.northfield.covenantiq.ui.theme.MonoTabularTextStyle

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun RuleDetailSheet(
    section: CcrSection,
    onDismiss: () -> Unit,
    onSaveNote: (String) -> Unit,
    onLogViolationFromRule: (CcrSection) -> Unit,
) {
    var noteDraft by rememberSaveable(section.id) { mutableStateOf(section.homeownerNote) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            Text(
                text = "${section.sectionCode} · ${section.title}",
                style = MaterialTheme.typography.titleLarge,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = section.plainEnglishTag,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = section.bodyText,
                style = MaterialTheme.typography.bodyLarge,
            )

            if (section.statutoryNote.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = stringResource(R.string.rule_detail_statutory_tag),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = section.statutoryNote,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            OutlinedTextField(
                value = noteDraft,
                onValueChange = { noteDraft = it },
                label = { Text(stringResource(R.string.note_input_label)) },
                placeholder = { Text(stringResource(R.string.note_input_hint)) },
                minLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_homeowner_note"),
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { onLogViolationFromRule(section) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_log_violation_from_rule"),
                ) {
                    Text(stringResource(R.string.action_log_violation))
                }
                Button(
                    onClick = {
                        onSaveNote(noteDraft)
                        onDismiss()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_save_note"),
                ) {
                    Text(stringResource(R.string.action_save_note))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun NewComplianceCaseSheet(
    initialTitle: String,
    initialSection: String,
    onDismiss: () -> Unit,
    onCreate: (String, String, ComplianceCaseType, Int, Int) -> Unit,
) {
    var title by rememberSaveable { mutableStateOf(initialTitle) }
    var sectionCode by rememberSaveable { mutableStateOf(initialSection) }
    var caseType by rememberSaveable { mutableStateOf(ComplianceCaseType.VIOLATION_CURE) }
    var cureDaysText by rememberSaveable { mutableStateOf("14") }
    var dailyFineText by rememberSaveable { mutableStateOf("50") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            Text(
                text = stringResource(R.string.new_case_title),
                style = MaterialTheme.typography.titleLarge,
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = caseType == ComplianceCaseType.VIOLATION_CURE,
                    onClick = {
                        caseType = ComplianceCaseType.VIOLATION_CURE
                        cureDaysText = "14"
                    },
                    label = { Text(stringResource(R.string.case_type_violation)) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_type_violation"),
                )
                FilterChip(
                    selected = caseType == ComplianceCaseType.ARC_REVIEW,
                    onClick = {
                        caseType = ComplianceCaseType.ARC_REVIEW
                        cureDaysText = "45"
                    },
                    label = { Text(stringResource(R.string.case_type_arc)) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_type_arc"),
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(stringResource(R.string.case_title_label)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_case_title"),
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = sectionCode,
                onValueChange = { sectionCode = it },
                label = { Text(stringResource(R.string.case_section_label)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_case_section"),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = cureDaysText,
                    onValueChange = { cureDaysText = it.filter(Char::isDigit).take(2) },
                    label = { Text(stringResource(R.string.case_cure_days_label)) },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_case_cure_days"),
                )
                if (caseType == ComplianceCaseType.VIOLATION_CURE) {
                    OutlinedTextField(
                        value = dailyFineText,
                        onValueChange = { dailyFineText = it.filter(Char::isDigit).take(3) },
                        label = { Text(stringResource(R.string.case_daily_fine_label)) },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_case_daily_fine"),
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_cancel_case"),
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
                Button(
                    onClick = {
                        onCreate(
                            title.ifBlank { "HOA Compliance Matter" },
                            sectionCode.ifBlank { "§9.03" },
                            caseType,
                            cureDaysText.toIntOrNull() ?: 14,
                            dailyFineText.toIntOrNull() ?: 50,
                        )
                        onDismiss()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_save_case"),
                ) {
                    Text(stringResource(R.string.case_save_action))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun PropertyPickerSheet(
    properties: List<PropertyBinder>,
    activePropertyId: String,
    onSelectProperty: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            Text(
                text = stringResource(R.string.add_property_label),
                style = MaterialTheme.typography.titleLarge,
            )
            Spacer(modifier = Modifier.height(12.dp))
            properties.forEach { prop ->
                Card(
                    onClick = {
                        onSelectProperty(prop.id)
                        onDismiss()
                    },
                    colors = CardDefaults.cardColors(
                        containerColor = if (prop.id == activePropertyId) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainer
                        },
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .testTag("btn_pick_prop_${prop.id}"),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(prop.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${prop.cityState} · STR >= ${prop.strMinDays}d · ${prop.petLimit}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun SettingsAndSyncSheet(
    state: CovenantUiState,
    onDismiss: () -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onToggleProPreview: (Boolean) -> Unit,
    onOpenPaywall: () -> Unit,
    onSignInGoogle: () -> Unit,
    onSignOutGoogle: () -> Unit,
    onSyncNow: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.titleLarge,
            )
            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (state.appTier == AppTier.PRO) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainer
                    },
                ),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = stringResource(
                            if (state.appTier == AppTier.PRO) {
                                R.string.settings_tier_pro
                            } else {
                                R.string.settings_tier_free
                            },
                        ),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = onOpenPaywall,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("btn_open_paywall"),
                    ) {
                        Text(stringResource(R.string.settings_upgrade_cta))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.settings_dynamic_color), style = MaterialTheme.typography.titleMedium)
                    Text(
                        stringResource(R.string.settings_dynamic_color_sub),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Switch(
                    checked = state.dynamicColorEnabled,
                    onCheckedChange = onToggleDynamicColor,
                    modifier = Modifier.testTag("switch_dynamic_color"),
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.settings_pro_preview_toggle),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        stringResource(R.string.settings_pro_preview_sub),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Switch(
                    checked = state.proPreviewOverride,
                    onCheckedChange = onToggleProPreview,
                    modifier = Modifier.testTag("switch_pro_preview"),
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Text(stringResource(R.string.settings_cloud_sync_title), style = MaterialTheme.typography.titleMedium)
            Text(
                text = state.cloudState.email ?: stringResource(R.string.settings_cloud_sync_sub),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (state.cloudState.isSignedIn) {
                    OutlinedButton(
                        onClick = onSignOutGoogle,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_google_sign_out"),
                    ) {
                        Text(stringResource(R.string.settings_sign_out))
                    }
                    Button(
                        onClick = onSyncNow,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_sync_now"),
                    ) {
                        Text(stringResource(R.string.settings_sync_now))
                    }
                } else {
                    OutlinedButton(
                        onClick = onSignInGoogle,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("btn_google_sign_in"),
                    ) {
                        Text(stringResource(R.string.settings_sign_in_google))
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun ProPaywallSheet(
    state: CovenantUiState,
    onDismiss: () -> Unit,
    onBuyMonthly: () -> Unit,
    onBuyYearly: () -> Unit,
    onBuyLifetime: () -> Unit,
    onRestore: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.paywall_title),
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = stringResource(R.string.paywall_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Button(
                onClick = onBuyYearly,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("btn_buy_yearly"),
            ) {
                Text(stringResource(R.string.paywall_yearly))
            }
            OutlinedButton(
                onClick = onBuyMonthly,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_buy_monthly"),
            ) {
                Text(stringResource(R.string.paywall_monthly))
            }
            OutlinedButton(
                onClick = onBuyLifetime,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_buy_lifetime"),
            ) {
                Text(stringResource(R.string.paywall_lifetime))
            }

            if (!state.billingState.isStoreConnected) {
                Text(
                    text = stringResource(R.string.paywall_billing_offline),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
            if (state.billingState.statusMessage != null) {
                Text(
                    text = state.billingState.statusMessage,
                    style = MonoTabularTextStyle.copy(color = MaterialTheme.colorScheme.primary),
                )
            }

            OutlinedButton(
                onClick = onRestore,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_restore_purchases"),
            ) {
                Text(stringResource(R.string.paywall_restore))
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
