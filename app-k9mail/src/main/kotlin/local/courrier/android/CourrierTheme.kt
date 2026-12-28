// SPDX-License-Identifier: GPL-3.0-or-later
package local.courrier.android

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import local.escale.theme.EscaleTheme
import net.thunderbird.components.ui.bolt.resources.Res
import net.thunderbird.components.ui.bolt.resources.bolt_k9mail_logo
import net.thunderbird.components.ui.bolt.theme.BoltTheme
import net.thunderbird.components.ui.bolt.theme.ThemeColorScheme
import net.thunderbird.components.ui.bolt.theme.ThemeColorSchemeVariants
import net.thunderbird.components.ui.bolt.theme.ThemeConfig
import net.thunderbird.components.ui.bolt.theme.ThemeImageVariants
import net.thunderbird.components.ui.bolt.theme.ThemeImages
import net.thunderbird.components.ui.bolt.theme.ThemeShapes
import net.thunderbird.components.ui.bolt.theme.default.defaultThemeElevations
import net.thunderbird.components.ui.bolt.theme.default.defaultThemeShapes
import net.thunderbird.components.ui.bolt.theme.default.defaultThemeSizes
import net.thunderbird.components.ui.bolt.theme.default.defaultThemeSpacings
import net.thunderbird.components.ui.bolt.theme.default.defaultTypography

/**
 * K-9's design system (Bolt) drawn with Escale's palette and roundness, or with the device's own
 * colours when Escale is not installed. Material 3 Expressive inside.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CourrierTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val context = LocalContext.current
    EscaleTheme.load(context)
    // Screens are grey and hold bright cards, as Escale's
    val material = EscaleTheme.colorScheme(context, darkTheme).let { it.copy(background = it.surfaceContainer) }
    val colors = material.toBolt(darkTheme)
    val images = ThemeImages(logo = Res.drawable.bolt_k9mail_logo)
    val config = ThemeConfig(
        colors = ThemeColorSchemeVariants(dark = colors, light = colors),
        elevations = defaultThemeElevations,
        images = ThemeImageVariants(light = images, dark = images),
        shapes = escaleShapes(),
        sizes = defaultThemeSizes,
        spacings = defaultThemeSpacings,
        typography = defaultTypography,
    )
    BoltTheme(themeConfig = config, darkTheme = darkTheme) {
        MaterialExpressiveTheme(
            colorScheme = material,
            motionScheme = MotionScheme.expressive(),
            shapes = MaterialTheme.shapes,
            typography = MaterialTheme.typography,
            content = content,
        )
    }
}

/** Material's shape scale in thirds of Escale's corner, as the launcher builds its own. */
private fun escaleShapes(): ThemeShapes {
    val corner = EscaleTheme.corner?.value ?: return defaultThemeShapes
    fun shape(thirds: Int) = RoundedCornerShape((corner * thirds / 3f).dp)
    return ThemeShapes(extraSmall = shape(1), small = shape(2), medium = shape(3), large = shape(4), extraLarge = shape(7))
}

private fun ColorScheme.toBolt(dark: Boolean) = ThemeColorScheme(
    primary = primary,
    onPrimary = onPrimary,
    primaryContainer = primaryContainer,
    onPrimaryContainer = onPrimaryContainer,
    secondary = secondary,
    onSecondary = onSecondary,
    secondaryContainer = secondaryContainer,
    onSecondaryContainer = onSecondaryContainer,
    tertiary = tertiary,
    onTertiary = onTertiary,
    tertiaryContainer = tertiaryContainer,
    onTertiaryContainer = onTertiaryContainer,
    error = error,
    onError = onError,
    errorContainer = errorContainer,
    onErrorContainer = onErrorContainer,
    surfaceDim = surfaceDim,
    surface = surfaceContainer,
    surfaceBright = surfaceBright,
    onSurface = onSurface,
    onSurfaceVariant = onSurfaceVariant,
    surfaceContainerLowest = surfaceContainerLowest,
    surfaceContainerLow = surfaceContainerLow,
    surfaceContainer = surfaceContainer,
    surfaceContainerHigh = surfaceContainerHigh,
    surfaceContainerHighest = surfaceContainerHighest,
    inverseSurface = inverseSurface,
    inverseOnSurface = inverseOnSurface,
    inversePrimary = inversePrimary,
    outline = outline,
    outlineVariant = outlineVariant,
    scrim = scrim,
    // Escale has no roles for these; K-9's own stay.
    info = if (dark) Color(0xFFBEE6FF) else Color(0xFF004F9B),
    onInfo = if (dark) Color(0xFF002E41) else Color(0xFFFFFFFF),
    infoContainer = if (dark) Color(0xFF262C40) else Color(0xFFF0F8FF),
    onInfoContainer = if (dark) Color(0xFFBEE6FF) else Color(0xFF004F9B),
    success = if (dark) Color(0xFF8EE7AA) else Color(0xFF194E2C),
    onSuccess = if (dark) Color(0xFF082B16) else Color(0xFFFFFFFF),
    successContainer = if (dark) Color(0xFF082B16) else Color(0xFFF4F9F4),
    onSuccessContainer = if (dark) Color(0xFF8EE7AA) else Color(0xFF194E2C),
    warning = if (dark) Color(0xFFFEE78A) else Color(0xFF713F12),
    onWarning = if (dark) Color(0xFF411107) else Color(0xFFFEFAE8),
    warningContainer = if (dark) Color(0xFF423606) else Color(0xFFFEFAE8),
    onWarningContainer = if (dark) Color(0xFFFEE78A) else Color(0xFF713F12),
)
