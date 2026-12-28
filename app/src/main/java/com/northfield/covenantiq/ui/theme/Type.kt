package com.northfield.covenantiq.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.northfield.covenantiq.R

val BitterDisplayFamily = FontFamily(
    Font(R.font.bitter_variable, FontWeight.Normal),
    Font(R.font.bitter_variable, FontWeight.SemiBold),
    Font(R.font.bitter_variable, FontWeight.Bold),
)

val SourceSansBodyFamily = FontFamily(
    Font(R.font.source_sans_3_variable, FontWeight.Normal),
    Font(R.font.source_sans_3_variable, FontWeight.Medium),
    Font(R.font.source_sans_3_variable, FontWeight.SemiBold),
    Font(R.font.source_sans_3_variable, FontWeight.Bold),
)

val RobotoMonoCodeFamily = FontFamily(
    Font(R.font.roboto_mono_variable, FontWeight.Normal),
    Font(R.font.roboto_mono_variable, FontWeight.Medium),
    Font(R.font.roboto_mono_variable, FontWeight.Bold),
)

val MonoTabularTextStyle = TextStyle(
    fontFamily = RobotoMonoCodeFamily,
    fontWeight = FontWeight.Medium,
    fontFeatureSettings = "tnum",
)

val CovenantTypography = Typography(
    headlineSmall = TextStyle(
        fontFamily = BitterDisplayFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = BitterDisplayFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 25.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = SourceSansBodyFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = SourceSansBodyFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = SourceSansBodyFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = SourceSansBodyFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = RobotoMonoCodeFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontFeatureSettings = "tnum",
    ),
)
