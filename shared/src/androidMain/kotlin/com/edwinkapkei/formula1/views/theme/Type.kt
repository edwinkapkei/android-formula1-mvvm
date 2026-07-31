package com.edwinkapkei.formula1.views.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.edwinkapkei.formula1.R

object AppFont {
    val TitilliumWeb =
        FontFamily(
            Font(R.font.regular, FontWeight.Normal),
            Font(R.font.medium, FontWeight.Medium),
            Font(R.font.bold, FontWeight.Bold),
        )
}

private val defaultTypography = Typography()
val Typography =
    Typography(
        displayLarge = defaultTypography.displayLarge.copy(fontFamily = AppFont.TitilliumWeb),
        displayMedium = defaultTypography.displayMedium.copy(fontFamily = AppFont.TitilliumWeb),
        displaySmall = defaultTypography.displaySmall.copy(fontFamily = AppFont.TitilliumWeb),
        headlineLarge = defaultTypography.headlineLarge.copy(fontFamily = AppFont.TitilliumWeb),
        headlineMedium = defaultTypography.headlineMedium.copy(fontFamily = AppFont.TitilliumWeb),
        headlineSmall = defaultTypography.headlineSmall.copy(fontFamily = AppFont.TitilliumWeb),
        titleLarge = defaultTypography.titleLarge.copy(fontFamily = AppFont.TitilliumWeb),
        titleMedium = defaultTypography.titleMedium.copy(fontFamily = AppFont.TitilliumWeb),
        titleSmall = defaultTypography.titleSmall.copy(fontFamily = AppFont.TitilliumWeb),
        bodyLarge = defaultTypography.bodyLarge.copy(fontFamily = AppFont.TitilliumWeb),
        bodyMedium = defaultTypography.bodyMedium.copy(fontFamily = AppFont.TitilliumWeb),
        bodySmall = defaultTypography.bodySmall.copy(fontFamily = AppFont.TitilliumWeb),
        labelLarge = defaultTypography.labelLarge.copy(fontFamily = AppFont.TitilliumWeb),
        labelMedium = defaultTypography.labelMedium.copy(fontFamily = AppFont.TitilliumWeb),
        labelSmall = defaultTypography.labelSmall.copy(fontFamily = AppFont.TitilliumWeb),
    )
