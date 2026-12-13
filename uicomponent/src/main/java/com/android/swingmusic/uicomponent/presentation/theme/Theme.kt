package com.android.swingmusic.uicomponent.presentation.theme

import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView

private val blackColorScheme = darkColorScheme(
    primary = neutral200,
    onPrimary = neutral900,
    primaryContainer = neutral800,
    onPrimaryContainer = neutral50,
    secondary = neutral300,
    onSecondary = neutral900,
    secondaryContainer = neutral800,
    onSecondaryContainer = neutral50,
    tertiary = neutral200,
    onTertiary = neutral900,
    tertiaryContainer = neutral800,
    onTertiaryContainer = neutral50,
    error = destructive,
    onError = neutral950,
    errorContainer = destructiveContainer,
    onErrorContainer = onDestructiveContainer,
    background = neutral950,
    onBackground = neutral50,
    surface = neutral950,
    onSurface = neutral50,
    surfaceVariant = neutral800,
    onSurfaceVariant = neutral400,
    outline = borderWhite10,
    outlineVariant = borderWhite10,
    inverseSurface = neutral200,
    inverseOnSurface = neutral900,
    inversePrimary = neutral900,
    surfaceTint = neutral200,
    scrim = Color.Black,
    surfaceContainerLowest = surfaceLowest,
    surfaceContainerLow = surfaceLow,
    surfaceContainer = neutral900,
    surfaceContainerHigh = surfaceHigh,
    surfaceContainerHighest = neutral800,
)

private fun CajuTheme.colorScheme(): ColorScheme = when (this) {
    CajuTheme.LIGHT -> lightColorScheme(
        primary = Color(0xFFB54D00),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFFDBCA),
        onPrimaryContainer = Color(0xFF3B0B00),
        secondary = Color(0xFF49636F),
        onSecondary = Color.White,
        tertiary = Color(0xFF765A00),
        background = Color(0xFFFFFBFF),
        onBackground = Color(0xFF201A17),
        surface = Color(0xFFFFFBFF),
        onSurface = Color(0xFF201A17),
        surfaceVariant = Color(0xFFF1DED3),
        onSurfaceVariant = Color(0xFF52443B),
        outline = Color(0xFF84746A),
        inverseSurface = Color(0xFF352F2B),
        inverseOnSurface = Color(0xFFF8F0EA),
        surfaceContainer = Color(0xFFF5EDE7),
        surfaceContainerHigh = Color(0xFFEFE7E1),
        surfaceContainerHighest = Color(0xFFE9E1DB),
    )

    CajuTheme.DARK -> blackColorScheme

    CajuTheme.NORD -> darkColorScheme(
        primary = Color(0xFF88C0D0),
        onPrimary = Color(0xFF1F2D37),
        primaryContainer = Color(0xFF3B5E6B),
        onPrimaryContainer = Color(0xFFD8E9EF),
        secondary = Color(0xFFA3BE8C),
        onSecondary = Color(0xFF273321),
        tertiary = Color(0xFFEBCB8B),
        background = Color(0xFF2E3440),
        onBackground = Color(0xFFECEFF4),
        surface = Color(0xFF2E3440),
        onSurface = Color(0xFFECEFF4),
        surfaceVariant = Color(0xFF434C5E),
        onSurfaceVariant = Color(0xFFD8DEE9),
        outline = Color(0xFF616E88),
        inverseSurface = Color(0xFFECEFF4),
        inverseOnSurface = Color(0xFF3B4252),
        surfaceContainerLowest = Color(0xFF272C35),
        surfaceContainerLow = Color(0xFF323944),
        surfaceContainer = Color(0xFF3B4252),
        surfaceContainerHigh = Color(0xFF434C5E),
        surfaceContainerHighest = Color(0xFF4C566A),
    )

    CajuTheme.DRACULA -> darkColorScheme(
        primary = Color(0xFFBD93F9),
        onPrimary = Color(0xFF271C36),
        primaryContainer = Color(0xFF493768),
        onPrimaryContainer = Color(0xFFE9DDFF),
        secondary = Color(0xFFFF79C6),
        onSecondary = Color(0xFF3B1530),
        tertiary = Color(0xFF8BE9FD),
        background = Color(0xFF282A36),
        onBackground = Color(0xFFF8F8F2),
        surface = Color(0xFF282A36),
        onSurface = Color(0xFFF8F8F2),
        surfaceVariant = Color(0xFF44475A),
        onSurfaceVariant = Color(0xFFD8D8E0),
        outline = Color(0xFF777A91),
        inverseSurface = Color(0xFFF8F8F2),
        inverseOnSurface = Color(0xFF343642),
        surfaceContainerLowest = Color(0xFF22232D),
        surfaceContainerLow = Color(0xFF2D2F3B),
        surfaceContainer = Color(0xFF343642),
        surfaceContainerHigh = Color(0xFF3D3F4D),
        surfaceContainerHighest = Color(0xFF44475A),
    )

    CajuTheme.GRUVBOX -> darkColorScheme(
        primary = Color(0xFFFABD2F),
        onPrimary = Color(0xFF342600),
        primaryContainer = Color(0xFF604B16),
        onPrimaryContainer = Color(0xFFFFE08A),
        secondary = Color(0xFF83A598),
        onSecondary = Color(0xFF1C332B),
        tertiary = Color(0xFFD3869B),
        background = Color(0xFF282828),
        onBackground = Color(0xFFEBDBB2),
        surface = Color(0xFF282828),
        onSurface = Color(0xFFEBDBB2),
        surfaceVariant = Color(0xFF3C3836),
        onSurfaceVariant = Color(0xFFD5C4A1),
        outline = Color(0xFF928374),
        inverseSurface = Color(0xFFEBDBB2),
        inverseOnSurface = Color(0xFF3C3836),
        surfaceContainerLowest = Color(0xFF1D2021),
        surfaceContainerLow = Color(0xFF282828),
        surfaceContainer = Color(0xFF32302F),
        surfaceContainerHigh = Color(0xFF3C3836),
        surfaceContainerHighest = Color(0xFF504945),
    )
}

@Composable
fun SwingMusicTheme(
    navBarColor: Color? = null,
    content: @Composable () -> Unit
) {
    val theme = ThemePreferences.selectedTheme
    val colorScheme = theme.colorScheme()
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as ComponentActivity
            val effectiveNavBarColor =
                (navBarColor ?: colorScheme.inverseOnSurface).toArgb()
            activity.enableEdgeToEdge(
                statusBarStyle = if (theme.isLight) {
                    SystemBarStyle.light(Color.Transparent.toArgb(), Color.Black.toArgb())
                } else {
                    SystemBarStyle.dark(Color.Transparent.toArgb())
                },
                navigationBarStyle = if (theme.isLight) {
                    SystemBarStyle.light(effectiveNavBarColor, Color.Black.toArgb())
                } else {
                    SystemBarStyle.dark(effectiveNavBarColor)
                }
            )
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
