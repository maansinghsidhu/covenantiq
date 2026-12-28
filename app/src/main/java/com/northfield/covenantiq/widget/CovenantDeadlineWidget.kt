package com.northfield.covenantiq.widget

import android.content.Context
import android.content.Intent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.northfield.covenantiq.MainActivity
import com.northfield.covenantiq.R
import com.northfield.covenantiq.data.local.CovenantDatabase
import com.northfield.covenantiq.domain.engine.FineTimelineCalculator
import java.time.LocalDate

class CovenantDeadlineWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val db = CovenantDatabase.getInstance(context)
        val activeCase = runCatching {
            db.covenantDao().getAllCases().firstOrNull()?.toDomain()
        }.getOrNull()

        val daysLeft = activeCase?.let {
            FineTimelineCalculator.computeDaysRemaining(it, LocalDate.now().toEpochDay())
        }
        val titleText = activeCase?.title ?: context.getString(R.string.widget_no_active_case)
        val statusLine = when {
            activeCase == null || daysLeft == null -> context.getString(R.string.app_subtitle)
            daysLeft >= 0 ->
                "${activeCase.citedSection} · ${context.getString(R.string.widget_days_left_format, daysLeft)}"
            else -> "${activeCase.citedSection} · ${context.getString(R.string.widget_overdue_format, -daysLeft)}"
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            action = MainActivity.ACTION_COMPLIANCE_TIMELINE
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(Color(0xFFEBF0E6))
                    .padding(14.dp)
                    .clickable(actionStartActivity(launchIntent)),
            ) {
                Text(
                    text = context.getString(R.string.app_name),
                    style = TextStyle(
                        color = ColorProvider(Color(0xFF2E6F40)),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                Spacer(modifier = GlanceModifier.height(4.dp))
                Text(
                    text = titleText,
                    style = TextStyle(
                        color = ColorProvider(Color(0xFF181D18)),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    maxLines = 2,
                )
                Spacer(modifier = GlanceModifier.height(4.dp))
                Text(
                    text = statusLine,
                    style = TextStyle(
                        color = ColorProvider(Color(0xFF9A4306)),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
        }
    }
}
