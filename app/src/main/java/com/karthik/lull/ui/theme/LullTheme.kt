package com.karthik.lull.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

enum class SleepScene(
    val label: String,
    val headline: String,
    val skyTop: Color,
    val skyMid: Color,
    val skyBottom: Color,
    val outerGlow: Color,
    val midGlow: Color,
    val innerGlow: Color,
    val ringColor: Color,
    val cloudPrimary: Color,
    val cloudSecondary: Color,
    val accent: Color,
    val particleColor: Color
) {
    MOONLIT(
        label = "Moonlit tide",
        headline = "Rest well",
        skyTop = Color(0xFF090D18),
        skyMid = Color(0xFF12182C),
        skyBottom = Color(0xFF0B0F1A),
        outerGlow = Color(0x88A498CE),
        midGlow = Color(0x466F6CA0),
        innerGlow = Color(0xB8EBCA9C),
        ringColor = Color(0x36DCD2E8),
        cloudPrimary = Color(0x5269769E),
        cloudSecondary = Color(0x468082A8),
        accent = Color(0xFFE4BF91),
        particleColor = Color(0xFFF4E2C2)
    ),
    EMBER(
        label = "Candlelit",
        headline = "Softly, now",
        skyTop = Color(0xFF0A0605),
        skyMid = Color(0xFF190E0A),
        skyBottom = Color(0xFF0C0705),
        outerGlow = Color(0x7ABC6A3E),
        midGlow = Color(0x3C803E22),
        innerGlow = Color(0xBCF0B676),
        ringColor = Color(0x30E8B280),
        cloudPrimary = Color(0x48783E24),
        cloudSecondary = Color(0x3A66341E),
        accent = Color(0xFFE4A46B),
        particleColor = Color(0xFFF2B876)
    ),
    RAIN(
        label = "Night rain",
        headline = "Let it rain",
        skyTop = Color(0xFF070D14),
        skyMid = Color(0xFF101E2B),
        skyBottom = Color(0xFF081018),
        outerGlow = Color(0x6B84A6BE),
        midGlow = Color(0x36486A84),
        innerGlow = Color(0x94DED2BE),
        ringColor = Color(0x2EB6CEE0),
        cloudPrimary = Color(0x464E6C84),
        cloudSecondary = Color(0x3E405C76),
        accent = Color(0xFFC9D4DC),
        particleColor = Color(0xFFCDE0EE)
    ),
    CEDAR(
        label = "Cedar mist",
        headline = "Be still",
        skyTop = Color(0xFF070E0C),
        skyMid = Color(0xFF10201C),
        skyBottom = Color(0xFF081210),
        outerGlow = Color(0x6B7EA690),
        midGlow = Color(0x36426A5A),
        innerGlow = Color(0x9EE4D8A6),
        ringColor = Color(0x2ECADAC0),
        cloudPrimary = Color(0x483E6656),
        cloudSecondary = Color(0x3E32564A),
        accent = Color(0xFFD3CF9E),
        particleColor = Color(0xFFE8E0A0)
    )
}

enum class BreathCadence(
    val label: String,
    val inMs: Long,
    val holdMs: Long,
    val outMs: Long
) {
    RESTFUL("4–4–6", 4000L, 4000L, 6000L),
    DEEP("4–7–8", 4000L, 7000L, 8000L),
    STILL("Still", 8000L, 1000L, 8000L);

    val totalMs: Long get() = inMs + holdMs + outMs
}

object LullColors {
    val WarmCream = Color(0xEEEDE3D5)
    val SoftCream = Color(0xB8D6CBBD)
    val DimCream = Color(0x78D6CBBD)
    val PillFill = Color(0x0FFFF8EE)
    val PillBorder = Color(0x24EDE3D5)
    val SheetTop = Color(0xF5131826)
    val SheetBottom = Color(0xFA0C101A)
    val SheetBorder = Color(0x1CEDE3D5)
    val SliderTrack = Color(0xFF1F2738)
    val SliderFill = Color(0xFFD9AF7E)
    val BedsideObsidian = Color(0xFF050507)
    val BedsideEmber = Color(0x6B5C3618)
    val BedsideClock = Color(0xE0C4925E)
    val BedsideSub = Color(0x9EA47A51)
    val BedsideHint = Color(0xA67E664F)
}

private val LullDarkScheme = darkColorScheme(
    primary = Color(0xFFE4BF91),
    onPrimary = Color(0xFF17130E),
    background = Color(0xFF090D18),
    onBackground = Color(0xFFEDE3D5),
    surface = Color(0xFF111624),
    onSurface = Color(0xFFEDE3D5),
    surfaceVariant = Color(0xFF1A2133),
    onSurfaceVariant = Color(0xFFCBC1B4)
)

private val LullTypography = Typography(
    displayMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 38.sp,
        lineHeight = 44.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 26.sp,
        lineHeight = 32.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 11.5.sp,
        letterSpacing = 2.2.sp
    )
)

@Composable
fun LullTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LullDarkScheme,
        typography = LullTypography,
        content = content
    )
}
