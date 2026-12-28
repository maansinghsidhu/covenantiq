package com.northfield.covenantiq.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.northfield.covenantiq.R
import com.northfield.covenantiq.domain.model.ChecklistStep
import com.northfield.covenantiq.ui.CovenantUiState
import com.northfield.covenantiq.ui.components.ComplianceTimelineCanvas
import com.northfield.covenantiq.ui.theme.MonoTabularTextStyle

@Composable
fun ComplianceScreen(
    state: CovenantUiState,
    onSelectCase: (String) -> Unit,
    onOpenNewCase: () -> Unit,
    onDeleteCase: (String) -> Unit,
    onSelectTimelineDay: (Int) -> Unit,
    onToggleChecklistStep: (ChecklistStep) -> Unit,
    onExportCsv: () -> Unit,
    onExportPdf: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeCase = state.cases.firstOrNull { it.id == state.activeCaseId } ?: state.cases.firstOrNull()
    val doneSteps = state.checklistSteps.count { it.isDone }
    val totalSteps = state.checklistSteps.size.coerceAtLeast(1)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("list_compliance"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.compliance_header),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = onOpenNewCase,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_new_case"),
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.compliance_new_case))
                }
            }
        }

        if (state.cases.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    state.cases.forEach { item ->
                        FilterChip(
                            selected = item.id == activeCase?.id,
                            onClick = { onSelectCase(item.id) },
                            label = { Text("${item.citedSection} · ${item.title.take(22)}") },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("chip_case_${item.id}"),
                        )
                    }
                }
            }
        }

        if (activeCase != null) {
            item {
                ComplianceTimelineCanvas(
                    activeCase = activeCase,
                    selectedDay = state.selectedTimelineDay,
                    onSelectDay = onSelectTimelineDay,
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(0, 14, 30, 45).forEach { dayPreset ->
                        OutlinedButton(
                            onClick = { onSelectTimelineDay(dayPreset) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_day_$dayPreset"),
                        ) {
                            Text(
                                text = "D+$dayPreset",
                                style = MonoTabularTextStyle,
                            )
                        }
                    }
                    if (state.cases.size > 1) {
                        IconButton(
                            onClick = { onDeleteCase(activeCase.id) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("btn_delete_case"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = stringResource(R.string.action_delete_case),
                                tint = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(R.string.compliance_checklist_title),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(
                                R.string.compliance_checklist_progress_format,
                                doneSteps,
                                state.checklistSteps.size,
                            ),
                            style = MonoTabularTextStyle.copy(color = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.testTag("txt_checklist_progress"),
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { doneSteps.toFloat() / totalSteps.toFloat() },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            items(state.checklistSteps, key = { it.id }) { step ->
                Card(
                    onClick = { onToggleChecklistStep(step) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_step_${step.id}"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = step.isDone,
                            onCheckedChange = { onToggleChecklistStep(step) },
                            modifier = Modifier.testTag("chk_step_${step.id}"),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = step.label,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                textDecoration = if (step.isDone) TextDecoration.LineThrough else TextDecoration.None,
                            ),
                            color = if (step.isDone) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onExportCsv,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_export_csv"),
                    ) {
                        Icon(Icons.Outlined.TableChart, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.compliance_export_csv))
                    }
                    Button(
                        onClick = onExportPdf,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_export_pdf"),
                    ) {
                        Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.compliance_export_pdf))
                    }
                }
            }
        }
    }
}
