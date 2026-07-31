package com.edwinkapkei.formula1.views.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.edwinkapkei.formula1.R

object AppFont {
    val Formula1 =
        FontFamily(
            Font(R.font.formula1_regular, FontWeight.Normal),
            Font(R.font.formula1_bold, FontWeight.Bold),
            Font(R.font.formula1_black, FontWeight.Black),
            Font(R.font.formula1_wide, FontWeight.ExtraBold),
        )
}

private val defaultTypography = Typography()
val Typography =
    Typography(
        displayLarge = defaultTypography.displayLarge.copy(fontFamily = AppFont.Formula1),
        displayMedium = defaultTypography.displayMedium.copy(fontFamily = AppFont.Formula1),
        displaySmall = defaultTypography.displaySmall.copy(fontFamily = AppFont.Formula1),
        headlineLarge = defaultTypography.headlineLarge.copy(fontFamily = AppFont.Formula1),
        headlineMedium = defaultTypography.headlineMedium.copy(fontFamily = AppFont.Formula1),
        headlineSmall = defaultTypography.headlineSmall.copy(fontFamily = AppFont.Formula1),
        titleLarge = defaultTypography.titleLarge.copy(fontFamily = AppFont.Formula1),
        titleMedium = defaultTypography.titleMedium.copy(fontFamily = AppFont.Formula1),
        titleSmall = defaultTypography.titleSmall.copy(fontFamily = AppFont.Formula1),
        bodyLarge = defaultTypography.bodyLarge.copy(fontFamily = AppFont.Formula1),
        bodyMedium = defaultTypography.bodyMedium.copy(fontFamily = AppFont.Formula1),
        bodySmall = defaultTypography.bodySmall.copy(fontFamily = AppFont.Formula1),
        labelLarge = defaultTypography.labelLarge.copy(fontFamily = AppFont.Formula1),
        labelMedium = defaultTypography.labelMedium.copy(fontFamily = AppFont.Formula1),
        labelSmall = defaultTypography.labelSmall.copy(fontFamily = AppFont.Formula1),
    )
