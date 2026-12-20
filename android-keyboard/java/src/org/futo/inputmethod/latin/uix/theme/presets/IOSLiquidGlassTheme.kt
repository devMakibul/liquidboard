package org.futo.inputmethod.latin.uix.theme.presets

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import org.futo.inputmethod.latin.R
import org.futo.inputmethod.latin.uix.extendedDarkColorScheme
import org.futo.inputmethod.latin.uix.extendedLightColorScheme
import org.futo.inputmethod.latin.uix.theme.LiquidGlassTokens
import org.futo.inputmethod.latin.uix.theme.ThemeOption
import org.futo.inputmethod.latin.uix.theme.selector.ThemePreview

private val iosGlassLightScheme = with(LiquidGlassTokens.Light) {
    extendedLightColorScheme(
        primary = accent,
        onPrimary = Color.White,
        primaryContainer = Color(0xFFD6E9FF),
        onPrimaryContainer = Color(0xFF003063),
        secondary = textPrimary,
        onSecondary = Color.White,
        secondaryContainer = glassTileTint,
        onSecondaryContainer = textPrimary,
        tertiary = Color(0xFF5856D6),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFE5E5FE),
        onTertiaryContainer = Color(0xFF211F6E),
        error = Color(0xFFFF3B30),
        onError = Color.White,
        errorContainer = Color(0xFFFFDAD6),
        onErrorContainer = Color(0xFF410002),
        outline = Color(0xFFC6C6C8),
        outlineVariant = Color(0xFFE5E5EA),
        surface = settingsBackground,
        onSurface = textPrimary,
        onSurfaceVariant = textSecondary,
        surfaceContainerHighest = settingsCardSurface,
        shadow = keyShadow,
        keyboardSurface = sheetSurface,
        keyboardSurfaceDim = sheetSurfaceSecondary,
        keyboardContainer = keyCap,
        keyboardContainerVariant = keyCapSpecial,
        onKeyboardContainer = textPrimary,
        keyboardPress = keyCapPressed,
        keyboardFade0 = sheetSurface,
        keyboardFade1 = sheetSurfaceSecondary,
        keyboardBackgroundGradient = Brush.verticalGradient(listOf(sheetSurface, sheetSurfaceSecondary)),
        primaryTransparent = accent.copy(alpha = 0.22f),
        onSurfaceTransparent = textPrimary.copy(alpha = 0.08f),
        navigationBarColor = Color.Transparent,
        navigationBarColorForTransparency = sheetSurfaceSecondary,
        keyboardContainerPressed = keyCapSpecialPressed,
        onKeyboardContainerPressed = textPrimary,
        hintColor = textSecondary,
        isIOSLiquidGlass = true
    )
}

private val iosGlassDarkScheme = with(LiquidGlassTokens.Dark) {
    extendedDarkColorScheme(
        primary = accent,
        onPrimary = Color.White,
        primaryContainer = Color(0xFF004999),
        onPrimaryContainer = Color(0xFFD6E9FF),
        secondary = textPrimary,
        onSecondary = Color.Black,
        secondaryContainer = glassTileTint,
        onSecondaryContainer = textPrimary,
        tertiary = Color(0xFF5E5CE6),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFF2D2B6E),
        onTertiaryContainer = Color(0xFFE5E5FE),
        error = Color(0xFFFF453A),
        onError = Color.White,
        errorContainer = Color(0xFF93000A),
        onErrorContainer = Color(0xFFFFDAD6),
        outline = Color(0xFF38383A),
        outlineVariant = Color(0xFF2C2C2E),
        surface = settingsBackground,
        onSurface = textPrimary,
        onSurfaceVariant = textSecondary,
        surfaceContainerHighest = settingsCardSurface,
        shadow = keyShadow,
        keyboardSurface = sheetSurface,
        keyboardSurfaceDim = sheetSurfaceSecondary,
        keyboardContainer = keyCap,
        keyboardContainerVariant = keyCapSpecial,
        onKeyboardContainer = textPrimary,
        keyboardPress = keyCapPressed,
        keyboardFade0 = sheetSurface,
        keyboardFade1 = sheetSurfaceSecondary,
        keyboardBackgroundGradient = Brush.verticalGradient(listOf(sheetSurface, sheetSurfaceSecondary)),
        primaryTransparent = accent.copy(alpha = 0.26f),
        onSurfaceTransparent = textPrimary.copy(alpha = 0.12f),
        navigationBarColor = Color.Transparent,
        navigationBarColorForTransparency = sheetSurfaceSecondary,
        keyboardContainerPressed = keyCapSpecialPressed,
        onKeyboardContainerPressed = textPrimary,
        hintColor = textSecondary,
        isIOSLiquidGlass = true
    )
}

val IOSLiquidGlassLight = ThemeOption(
    dynamic = false,
    key = "IOSLiquidGlassLight",
    name = R.string.theme_ios_glass_light,
    available = { true }
) {
    iosGlassLightScheme
}

val IOSLiquidGlassDark = ThemeOption(
    dynamic = false,
    key = "IOSLiquidGlassDark",
    name = R.string.theme_ios_glass_dark,
    available = { true }
) {
    iosGlassDarkScheme
}

val IOSLiquidGlassAuto = ThemeOption(
    dynamic = true,
    key = "IOSLiquidGlassAuto",
    name = R.string.theme_ios_glass_auto,
    available = { true }
) { context ->
    val uiMode = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
    if (uiMode == Configuration.UI_MODE_NIGHT_YES) {
        iosGlassDarkScheme
    } else {
        iosGlassLightScheme
    }
}

@Composable
@Preview
private fun PreviewIOSGlassTheme() {
    ThemePreview(IOSLiquidGlassLight)
}

