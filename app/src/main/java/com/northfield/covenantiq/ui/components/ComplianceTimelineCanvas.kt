package com.northfield.covenantiq.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.covenantiq.R
import com.northfield.covenantiq.domain.engine.FineTimelineCalculator
import com.northfield.covenantiq.domain.model.ComplianceCase
import com.northfield.covenantiq.domain.model.ComplianceCaseType
import com.northfield.covenantiq.domain.model.TimelinePhase
import com.northfield.covenantiq.ui.theme.MonoTabularTextStyle
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun ComplianceTimelineCanvas(
    activeCase: ComplianceCase,
    selectedDay: Int,
    onSelectDay: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val points = remember(activeCase) { FineTimelineCalculator.buildCurvePoints(activeCase, maxDays = 60) }
    val maxDay = points.lastOrNull()?.dayOffset ?: 60
    val maxFine = max(100, points.maxOfOrNull { it.accruedFineUsd } ?: 100)
    val clampedDay = selectedDay.coerceIn(0, maxDay)
    val currentFine = FineTimelineCalculator.computeAccruedFine(activeCase, clampedDay)
    val currentPhase = FineTimelineCalculator.computePhase(activeCase, clampedDay)

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val errorColor = MaterialTheme.colorScheme.error
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("card_compliance_timeline"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AnimatedContent(targetState = clampedDay, label = "day_readout") { dayVal ->
                    Text(
                        text = stringResource(R.string.compliance_day_format, dayVal),
                        style = MonoTabularTextStyle.copy(color = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.testTag("txt_timeline_day"),
                    )
                }
                AnimatedContent(targetState = currentFine, label = "fine_readout") { fineVal ->
                    Text(
                        text = stringResource(R.string.compliance_accrued_fine_format, fineVal),
                        style = MonoTabularTextStyle.copy(
                            color = if (fineVal > 0) errorColor else primaryColor,
                        ),
                        modifier = Modifier.testTag("txt_timeline_fine"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            val phaseLabelRes = when (currentPhase) {
                TimelinePhase.IN_CURE_WINDOW -> R.string.compliance_status_in_cure
                TimelinePhase.HEARING_MILESTONE -> R.string.compliance_status_hearing
                TimelinePhase.ESCALATING_FINE -> R.string.compliance_status_escalating
                TimelinePhase.ARC_DEEMED_APPROVED -> R.string.compliance_status_arc_deemed
            }
            Surface(
                color = when (currentPhase) {
                    TimelinePhase.IN_CURE_WINDOW, TimelinePhase.ARC_DEEMED_APPROVED ->
                        MaterialTheme.colorScheme.primaryContainer
                    TimelinePhase.HEARING_MILESTONE -> MaterialTheme.colorScheme.secondaryContainer
                    TimelinePhase.ESCALATING_FINE -> MaterialTheme.colorScheme.errorContainer
                },
                shape = MaterialTheme.shapes.small,
            ) {
                Text(
                    text = stringResource(phaseLabelRes),
                    style = MaterialTheme.typography.labelLarge,
                    color = when (currentPhase) {
                        TimelinePhase.IN_CURE_WINDOW, TimelinePhase.ARC_DEEMED_APPROVED ->
                            MaterialTheme.colorScheme.onPrimaryContainer
                        TimelinePhase.HEARING_MILESTONE -> MaterialTheme.colorScheme.onSecondaryContainer
                        TimelinePhase.ESCALATING_FINE -> MaterialTheme.colorScheme.onErrorContainer
                    },
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .testTag("canvas_compliance_timeline")
                    .pointerInput(maxDay) {
                        detectTapGestures { offset ->
                            val ratio = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                            val targetDay = (ratio * maxDay).roundToInt()
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectDay(targetDay)
                        }
                    }
                    .pointerInput(maxDay) {
                        detectHorizontalDragGestures { change, _ ->
                            change.consume()
                            val ratio = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                            val targetDay = (ratio * maxDay).roundToInt()
                            if (targetDay != clampedDay) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectDay(targetDay)
                            }
                        }
                    },
            ) {
                val padTop = 18f
                val padBottom = 22f
                val chartHeight = (size.height - padTop - padBottom).coerceAtLeast(40f)
                val baselineY = size.height - padBottom
                val width = size.width.coerceAtLeast(1f)

                // Shaded statutory cure window zone
                val cureRatio = (activeCase.cureWindowDays.toFloat() / maxDay.toFloat()).coerceIn(0f, 1f)
                val cureX = width * cureRatio
                drawRect(
                    color = primaryColor.copy(alpha = 0.14f),
                    topLeft = Offset(0f, padTop),
                    size = Size(cureX, chartHeight),
                )

                // Horizontal grid lines
                for (step in 0..3) {
                    val y = padTop + (chartHeight / 3f) * step
                    drawLine(
                        color = gridColor.copy(alpha = 0.55f),
                        start = Offset(0f, y),
                        end = Offset(width, y),
                        strokeWidth = 1.5f,
                    )
                }

                // Escalating fine curve + gradient fill
                val curvePath = Path()
                val fillPath = Path()
                points.forEachIndexed { index, pt ->
                    val x = (pt.dayOffset.toFloat() / maxDay.toFloat()) * width
                    val normY = if (activeCase.caseType == ComplianceCaseType.ARC_REVIEW) {
                        if (pt.dayOffset >= activeCase.cureWindowDays) 0.55f else 0.1f
                    } else {
                        (pt.accruedFineUsd.toFloat() / maxFine.toFloat()).coerceIn(0f, 1f)
                    }
                    val y = baselineY - (normY * chartHeight)
                    if (index == 0) {
                        curvePath.moveTo(x, y)
                        fillPath.moveTo(x, baselineY)
                        fillPath.lineTo(x, y)
                    } else {
                        curvePath.lineTo(x, y)
                        fillPath.lineTo(x, y)
                    }
                }
                fillPath.lineTo(width, baselineY)
                fillPath.close()

                val curveBrushColor = if (activeCase.caseType == ComplianceCaseType.ARC_REVIEW) {
                    tertiaryColor
                } else {
                    secondaryColor
                }
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(curveBrushColor.copy(alpha = 0.30f), curveBrushColor.copy(alpha = 0.02f)),
                        startY = padTop,
                        endY = baselineY,
                    ),
                )
                drawPath(
                    path = curvePath,
                    color = curveBrushColor,
                    style = Stroke(width = 5f, cap = StrokeCap.Round),
                )

                // Cure deadline vertical marker
                drawLine(
                    color = primaryColor,
                    start = Offset(cureX, padTop),
                    end = Offset(cureX, baselineY),
                    strokeWidth = 3f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
                )

                // Hearing date marker
                if (activeCase.hearingDayOffset in 1..maxDay) {
                    val hearingX = (activeCase.hearingDayOffset.toFloat() / maxDay.toFloat()) * width
                    drawCircle(
                        color = tertiaryColor,
                        radius = 7f,
                        center = Offset(hearingX, baselineY),
                    )
                }

                // Active scrubber handle
                val scrubX = (clampedDay.toFloat() / maxDay.toFloat()) * width
                val scrubYNorm = if (activeCase.caseType == ComplianceCaseType.ARC_REVIEW) {
                    if (clampedDay >= activeCase.cureWindowDays) 0.55f else 0.1f
                } else {
                    (currentFine.toFloat() / maxFine.toFloat()).coerceIn(0f, 1f)
                }
                val scrubY = baselineY - (scrubYNorm * chartHeight)

                drawLine(
                    color = onSurfaceColor.copy(alpha = 0.45f),
                    start = Offset(scrubX, padTop),
                    end = Offset(scrubX, baselineY),
                    strokeWidth = 2.5f,
                )
                drawCircle(
                    color = curveBrushColor,
                    radius = 11f,
                    center = Offset(scrubX, scrubY),
                )
                drawCircle(
                    color = Color.White,
                    radius = 4.5f,
                    center = Offset(scrubX, scrubY),
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.compliance_scrub_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
