package com.zikri.islamicapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.zikri.islamicapp.R

// Zikri palette: deep Islamic green, emerald, calm gold, white & black.
val DeepGreen = Color(0xFF0B3D2E)
val DeepGreenDark = Color(0xFF072A20)
val Emerald = Color(0xFF1E8E5A)
val EmeraldBright = Color(0xFF2BB673)
val EmeraldSoft = Color(0xFF6FD3A3)
val Gold = Color(0xFFC9A227)
val GoldSoft = Color(0xFFE3C36A)
val Ivory = Color(0xFFF6F8F4)
val Charcoal = Color(0xFF101613)

val Amiri = FontFamily(
    Font(R.font.amiri_regular, FontWeight.Normal),
    Font(R.font.amiri_bold, FontWeight.Bold)
)

val ZikriTypography = Typography(
    displayLarge = TextStyle(fontFamily = Amiri, fontWeight = FontWeight.Bold, fontSize = 36.sp, lineHeight = 46.sp),
    displayMedium = TextStyle(fontFamily = Amiri, fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 40.sp),
    headlineLarge = TextStyle(fontFamily = Amiri, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 38.sp),
    headlineMedium = TextStyle(fontFamily = Amiri, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 34.sp),
    headlineSmall = TextStyle(fontFamily = Amiri, fontWeight = FontWeight.Bold, fontSize = 21.sp, lineHeight = 30.sp),
    titleLarge = TextStyle(fontFamily = Amiri, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 28.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 24.sp),
    titleSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 22.sp),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 26.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 22.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 14.sp)
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF0E5C43),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCDEFD9),
    onPrimaryContainer = Color(0xFF04291C),
    secondary = Color(0xFF9A7A1E),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF6E7B8),
    onSecondaryContainer = Color(0xFF33270A),
    tertiary = Emerald,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD6F2E1),
    onTertiaryContainer = Color(0xFF06301F),
    background = Ivory,
    onBackground = Color(0xFF111C16),
    surface = Color.White,
    onSurface = Color(0xFF111C16),
    surfaceVariant = Color(0xFFE7EFE8),
    onSurfaceVariant = Color(0xFF44534A),
    outline = Color(0xFF7C8D82),
    outlineVariant = Color(0xFFD3DED6),
    error = Color(0xFFB3261E),
    onError = Color.White,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    surfaceContainer = Color(0xFFF1F5F0),
    surfaceContainerHigh = Color(0xFFEBF1EB),
    surfaceContainerLow = Color(0xFFF7FAF6)
)

private val DarkColors = darkColorScheme(
    primary = EmeraldSoft,
    onPrimary = Color(0xFF003824),
    primaryContainer = DeepGreen,
    onPrimaryContainer = Color(0xFFB9F2D3),
    secondary = GoldSoft,
    onSecondary = Color(0xFF3B2F05),
    secondaryContainer = Color(0xFF4C3D0C),
    onSecondaryContainer = Color(0xFFF8E7B0),
    tertiary = EmeraldBright,
    onTertiary = Color(0xFF00301D),
    tertiaryContainer = Color(0xFF0C4A33),
    onTertiaryContainer = Color(0xFFC5F3DA),
    background = Color(0xFF0A130F),
    onBackground = Color(0xFFE2ECE5),
    surface = Color(0xFF101C16),
    onSurface = Color(0xFFE2ECE5),
    surfaceVariant = Color(0xFF1B2B22),
    onSurfaceVariant = Color(0xFFB6C7BC),
    outline = Color(0xFF869B8E),
    outlineVariant = Color(0xFF2C3E34),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC),
    surfaceContainer = Color(0xFF13221A),
    surfaceContainerHigh = Color(0xFF182A20),
    surfaceContainerLow = Color(0xFF0E1A14)
)

private val AmoledColors = darkColorScheme(
    primary = EmeraldSoft,
    onPrimary = Color(0xFF003824),
    primaryContainer = Color(0xFF0A2C21),
    onPrimaryContainer = Color(0xFFB9F2D3),
    secondary = GoldSoft,
    onSecondary = Color(0xFF3B2F05),
    secondaryContainer = Color(0xFF2B2206),
    onSecondaryContainer = Color(0xFFF8E7B0),
    tertiary = EmeraldBright,
    onTertiary = Color(0xFF00301D),
    tertiaryContainer = Color(0xFF07301F),
    onTertiaryContainer = Color(0xFFC5F3DA),
    background = Color.Black,
    onBackground = Color(0xFFE6EFE8),
    surface = Color.Black,
    onSurface = Color(0xFFE6EFE8),
    surfaceVariant = Color(0xFF101A14),
    onSurfaceVariant = Color(0xFFB6C7BC),
    outline = Color(0xFF6E8477),
    outlineVariant = Color(0xFF1D2A22),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF5C1511),
    onErrorContainer = Color(0xFFF9DEDC),
    surfaceContainer = Color(0xFF070D0A),
    surfaceContainerHigh = Color(0xFF0C1510),
    surfaceContainerLow = Color(0xFF030604)
)

@Composable
fun ZikriTheme(themeMode: String, content: @Composable () -> Unit) {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        "light" -> false
        "dark", "amoled" -> true
        else -> systemDark
    }
    val scheme = when {
        themeMode == "amoled" -> AmoledColors
        isDark -> DarkColors
        else -> LightColors
    }
    MaterialTheme(
        colorScheme = scheme,
        typography = ZikriTypography,
        content = content
    )
}
