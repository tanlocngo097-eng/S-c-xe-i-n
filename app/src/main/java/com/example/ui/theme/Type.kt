package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppFontChoice
import com.example.data.AppLanguage

val BeVietnamProFontFamily = FontFamily(
    Font(resId = R.font.be_vietnam_pro, weight = FontWeight.Normal),
    Font(resId = R.font.be_vietnam_pro_medium, weight = FontWeight.Medium),
    Font(resId = R.font.be_vietnam_pro_semibold, weight = FontWeight.SemiBold),
    Font(resId = R.font.be_vietnam_pro_bold, weight = FontWeight.Bold)
)

@OptIn(ExperimentalTextApi::class)
val PlusJakartaSansFontFamily = FontFamily(
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400))
    ),
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500))
    ),
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(600))
    ),
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(700))
    )
)

@OptIn(ExperimentalTextApi::class)
val NunitoFontFamily = FontFamily(
    Font(
        resId = R.font.nunito,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400))
    ),
    Font(
        resId = R.font.nunito,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500))
    ),
    Font(
        resId = R.font.nunito,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(600))
    ),
    Font(
        resId = R.font.nunito,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(700))
    )
)

val JetBrainsMono = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium),
    Font(R.font.jetbrains_mono, FontWeight.Bold)
)

fun resolveFontFamily(language: AppLanguage, fontChoice: AppFontChoice): FontFamily {
    return when (fontChoice) {
        AppFontChoice.AUTO -> if (language == AppLanguage.EN) {
            PlusJakartaSansFontFamily
        } else {
            BeVietnamProFontFamily
        }
        AppFontChoice.BE_VIETNAM_PRO -> BeVietnamProFontFamily
        AppFontChoice.PLUS_JAKARTA_SANS -> PlusJakartaSansFontFamily
        AppFontChoice.NUNITO -> NunitoFontFamily
        AppFontChoice.SYSTEM -> FontFamily.SansSerif
    }
}

private fun TextUnit.scaled(scale: Float): TextUnit = (this.value * scale).sp

fun createAppTypography(
    language: AppLanguage = AppLanguage.VI,
    fontChoice: AppFontChoice = AppFontChoice.AUTO,
    fontScale: Float = 1.0f
): Typography {
    val bodyFamily = resolveFontFamily(language, fontChoice)
    val scale = fontScale.coerceIn(0.85f, 1.30f)
    val clockScale = 1f + (scale - 1f) * 0.35f

    return Typography(
        displayLarge = TextStyle(
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Bold,
            fontSize = 48.sp.scaled(clockScale),
            lineHeight = 56.sp.scaled(clockScale),
            letterSpacing = (-1.0).sp,
            fontFeatureSettings = "tnum"
        ),
        displayMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp.scaled(scale),
            lineHeight = 40.sp.scaled(scale),
            letterSpacing = (-0.25).sp,
            fontFeatureSettings = "tnum"
        ),
        displaySmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp.scaled(scale),
            lineHeight = 36.sp.scaled(scale),
            letterSpacing = (-0.15).sp,
            fontFeatureSettings = "tnum"
        ),
        headlineLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp.scaled(scale),
            lineHeight = 34.sp.scaled(scale),
            letterSpacing = (-0.1).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp.scaled(scale),
            lineHeight = 30.sp.scaled(scale),
            letterSpacing = (-0.1).sp
        ),
        headlineSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp.scaled(scale),
            lineHeight = 27.sp.scaled(scale)
        ),
        titleLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp.scaled(scale),
            lineHeight = 25.sp.scaled(scale),
            fontFeatureSettings = "tnum"
        ),
        titleMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp.scaled(scale),
            lineHeight = 22.sp.scaled(scale),
            fontFeatureSettings = "tnum"
        ),
        titleSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp.scaled(scale),
            lineHeight = 20.sp.scaled(scale),
            fontFeatureSettings = "tnum"
        ),
        bodyLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp.scaled(scale),
            lineHeight = 23.sp.scaled(scale)
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp.scaled(scale),
            lineHeight = 21.sp.scaled(scale)
        ),
        bodySmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp.scaled(scale),
            lineHeight = 18.sp.scaled(scale)
        ),
        labelLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp.scaled(scale),
            lineHeight = 18.sp.scaled(scale),
            fontFeatureSettings = "tnum"
        ),
        labelMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp.scaled(scale),
            lineHeight = 16.sp.scaled(scale),
            fontFeatureSettings = "tnum"
        ),
        labelSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp.scaled(scale),
            lineHeight = 15.sp.scaled(scale),
            fontFeatureSettings = "tnum"
        )
    )
}

val Typography = createAppTypography()
