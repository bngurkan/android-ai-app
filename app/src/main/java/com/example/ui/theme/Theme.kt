package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class HakikatExtraColors(
    val gold: Color,
    val goldSoft: Color,
    val deepGreen: Color,
    val success: Color,
    val successSoft: Color,
    val softGreenTint: Color,
    val border: Color,
    val errorSoft: Color,
    val subtleSurface: Color
)

private val LightExtraColors = HakikatExtraColors(
    gold = HakikatGold,
    goldSoft = HakikatGoldSoft,
    deepGreen = HakikatDeepGreen,
    success = HakikatSuccess,
    successSoft = HakikatSuccessSoft,
    softGreenTint = HakikatSoftGreenTint,
    border = HakikatBorderLight,
    errorSoft = HakikatErrorSoft,
    subtleSurface = HakikatSurfaceSubtleLight
)

private val DarkExtraColors = HakikatExtraColors(
    gold = HakikatGoldDark,
    goldSoft = HakikatGoldSoftDark,
    deepGreen = Color(0xFF081411),
    success = HakikatSuccessDark,
    successSoft = Color(0xFF17362A),
    softGreenTint = Color(0xFF19352D),
    border = HakikatBorderDark,
    errorSoft = Color(0xFF391F1F),
    subtleSurface = HakikatSurfaceSubtleDark
)

val LocalHakikatColors = staticCompositionLocalOf { LightExtraColors }

private val LightColorScheme = lightColorScheme(
    primary = HakikatPrimaryGreen,
    onPrimary = Color.White,
    primaryContainer = HakikatSoftGreenTint,
    onPrimaryContainer = HakikatDeepGreen,
    secondary = HakikatSecondaryGreen,
    onSecondary = Color.White,
    secondaryContainer = HakikatSurfaceSubtleLight,
    onSecondaryContainer = HakikatHeadingLight,
    tertiary = HakikatGold,
    onTertiary = HakikatDeepGreen,
    tertiaryContainer = HakikatGoldSoft,
    onTertiaryContainer = Color(0xFF4C3C1B),
    background = HakikatBgLight,
    onBackground = HakikatHeadingLight,
    surface = HakikatCardLight,
    onSurface = HakikatHeadingLight,
    surfaceVariant = HakikatSurfaceSubtleLight,
    onSurfaceVariant = HakikatMutedLight,
    surfaceContainerLowest = HakikatCardLight,
    surfaceContainerLow = Color(0xFFFCFBF8),
    surfaceContainer = HakikatCardLight,
    surfaceContainerHigh = HakikatSurfaceSubtleLight,
    outline = HakikatBorderLight,
    outlineVariant = Color(0xFFECECE4),
    error = HakikatError,
    onError = Color.White,
    errorContainer = HakikatErrorSoft,
    onErrorContainer = Color(0xFF6F2323)
)

private val DarkColorScheme = darkColorScheme(
    primary = HakikatPrimaryDark,
    onPrimary = Color(0xFF071914),
    primaryContainer = HakikatPrimaryContainerDark,
    onPrimaryContainer = Color(0xFFD5F2E7),
    secondary = HakikatSecondaryDark,
    onSecondary = Color(0xFF071914),
    secondaryContainer = HakikatSurfaceSubtleDark,
    onSecondaryContainer = HakikatHeadingDark,
    tertiary = HakikatGoldDark,
    onTertiary = Color(0xFF281F0C),
    tertiaryContainer = HakikatGoldSoftDark,
    onTertiaryContainer = Color(0xFFF0D9A8),
    background = HakikatBgDark,
    onBackground = HakikatHeadingDark,
    surface = HakikatCardDark,
    onSurface = HakikatHeadingDark,
    surfaceVariant = HakikatSurfaceSubtleDark,
    onSurfaceVariant = HakikatMutedDark,
    surfaceContainerLowest = Color(0xFF081411),
    surfaceContainerLow = HakikatCardDark,
    surfaceContainer = HakikatCardDark,
    surfaceContainerHigh = HakikatSurfaceSubtleDark,
    outline = HakikatBorderDark,
    outlineVariant = Color(0xFF1B3029),
    error = HakikatErrorDark,
    onError = Color(0xFF3A0F0F),
    errorContainer = Color(0xFF391F1F),
    onErrorContainer = Color(0xFFF8D0D0)
)

// Spec: Ana kartlar 18dp, Büyük butonlar 14dp, Küçük etiketler 10dp
val HakikatShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

object HakikatSpacing {
    val screenHorizontal = 20.dp
    val cardPadding = 16.dp
    val sectionGap = 24.dp
    val itemGap = 12.dp
    val touchMin = 48.dp
    val buttonHeight = 54.dp
}

@Composable
fun HakikatTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extraColors = if (darkTheme) DarkExtraColors else LightExtraColors

    CompositionLocalProvider(LocalHakikatColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = HakikatTypography,
            shapes = HakikatShapes,
            content = content
        )
    }
}

val MaterialTheme.hakikatColors: HakikatExtraColors
    @Composable
    get() = LocalHakikatColors.current
