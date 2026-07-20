package br.com.gucalabs.arqhub.core.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class AppColors(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val background: Color,
    val onBackground: Color,
    val surface: Color,
    val onSurface: Color,
    val error: Color,
    val onError: Color,
    val outline: Color,
    val disabled: Color,
    val disabledContainer: Color,
    val onDisabledContainer: Color,
    val textMuted: Color,
    val light: Color,
    val white: Color,
    val black: Color,
    val blue: Color,
    val danger: Color,
    val success: Color,
    val warning: Color,
    val info: Color,
)

val LocalAppColors = staticCompositionLocalOf {
    AppColors(
        primary = Color.Unspecified,
        onPrimary = Color.Unspecified,
        primaryContainer = Color.Unspecified,
        secondary = Color.Unspecified,
        onSecondary = Color.Unspecified,
        secondaryContainer = Color.Unspecified,
        background = Color.Unspecified,
        onBackground = Color.Unspecified,
        surface = Color.Unspecified,
        onSurface = Color.Unspecified,
        error = Color.Unspecified,
        onError = Color.Unspecified,
        outline = Color.Unspecified,
        disabled = Color.Unspecified,
        disabledContainer = Color.Unspecified,
        onDisabledContainer = Color.Unspecified,
        textMuted = Color.Unspecified,
        light = Color.Unspecified,
        white = Color.Unspecified,
        black = Color.Unspecified,
        blue = Color.Unspecified,
        danger = Color.Unspecified,
        success = Color.Unspecified,
        warning = Color.Unspecified,
        info = Color.Unspecified,
    )
}

private val LightAppColors = AppColors(
    primary = BrandBlue600,
    onPrimary = WhiteColor,
    primaryContainer = BrandBlue50,
    secondary = SecondaryColor,
    onSecondary = OnSecondaryColor,
    secondaryContainer = SecondaryContainerColor,
    background = Gray50,
    onBackground = Gray900,
    surface = WhiteColor,
    onSurface = Gray900,
    error = Red700,
    onError = WhiteColor,
    outline = Gray200,
    disabled = Gray400,
    disabledContainer = Gray100,
    onDisabledContainer = Gray500,
    textMuted = Gray500,
    light = Gray200,
    white = WhiteColor,
    black = BlackColor,
    blue = BrandBlue600,
    danger = Red700,
    success = Green700,
    warning = Yellow700,
    info = Gray300
)

private val DarkAppColors = AppColors(
    primary = BrandBlue600,
    onPrimary = WhiteColor,
    primaryContainer = BrandBlue700,
    secondary = SecondaryColor,
    onSecondary = OnSecondaryColor,
    secondaryContainer = SecondaryContainerColor,
    background = Gray950,
    onBackground = Gray300,
    surface = Gray900,
    onSurface = WhiteColor,
    error = Red700,
    onError = WhiteColor,
    outline = Gray800,
    disabled = Gray500,
    disabledContainer = Gray800,
    onDisabledContainer = Gray400,
    textMuted = Gray400,
    light = Gray800,
    white = WhiteColor,
    black = BlackColor,
    blue = BrandBlue600,
    danger = Red700,
    success = Green700,
    warning = Yellow700,
    info = Gray700
)

@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) {
        DarkAppColors
    } else {
        LightAppColors
    }

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = colors.primary,
            onPrimary = colors.onPrimary,
            primaryContainer = colors.primaryContainer,
            background = colors.background,
            onBackground = colors.onBackground,
            surface = colors.surface,
            onSurface = colors.onSurface,
            error = colors.error,
            onError = colors.onError,
            outline = colors.outline
        )
    } else {
        lightColorScheme(
            primary = colors.primary,
            onPrimary = colors.onPrimary,
            primaryContainer = colors.primaryContainer,
            background = colors.background,
            onBackground = colors.onBackground,
            surface = colors.surface,
            onSurface = colors.onSurface,
            error = colors.error,
            onError = colors.onError,
            outline = colors.outline
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography
    ) {
        CompositionLocalProvider(
            LocalAppColors provides colors,
            LocalAppSpacing provides AppSpacing(),
            LocalAppShapes provides AppShapes(),
            LocalAppCustomTypography provides CustomTypography
        ) {
            content()
        }
    }
}

object AppTheme {
    val colors: AppColors
        @Composable
        get() = LocalAppColors.current

    val spacing: AppSpacing
        @Composable
        get() = LocalAppSpacing.current

    val shapes: AppShapes
        @Composable
        get() = LocalAppShapes.current

    val typography: AppCustomTypography
        @Composable
        get() = LocalAppCustomTypography.current

    val icons = AppIcons
}
