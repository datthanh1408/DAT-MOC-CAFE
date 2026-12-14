package com.example.datmoccoffee.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontVariation
import com.example.datmoccoffee.R

@OptIn(ExperimentalTextApi::class)
private fun family(resource: Int) = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold).map { weight ->
        Font(resource, weight, variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)))
    }
)

private val inter = family(R.font.inter)
private val playfair = family(R.font.playfairdisplay)

private fun style(size: Int, height: Int, weight: FontWeight, family: FontFamily = inter) =
    TextStyle(fontFamily = family, fontWeight = weight, fontSize = size.sp, lineHeight = height.sp)

val DatMocTypography = Typography(
    headlineLarge = style(28, 36, FontWeight.Bold, playfair),
    headlineMedium = style(22, 30, FontWeight.Bold, playfair),
    titleLarge = style(19, 26, FontWeight.Bold),
    titleMedium = style(16, 22, FontWeight.SemiBold),
    titleSmall = style(14, 20, FontWeight.SemiBold),
    bodyLarge = style(16, 23, FontWeight.Normal),
    bodyMedium = style(14, 20, FontWeight.Normal),
    bodySmall = style(12, 17, FontWeight.Normal),
    labelLarge = style(14, 20, FontWeight.SemiBold),
    labelMedium = style(12, 16, FontWeight.Medium),
    labelSmall = style(11, 15, FontWeight.SemiBold)
)
