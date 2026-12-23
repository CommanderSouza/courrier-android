package app.k9mail.provider

import androidx.compose.runtime.Composable
import local.courrier.android.CourrierTheme
import net.thunderbird.core.ui.theme.api.FeatureThemeProvider

internal class K9FeatureThemeProvider : FeatureThemeProvider {
    @Composable
    override fun WithTheme(content: @Composable () -> Unit) {
        CourrierTheme {
            content()
        }
    }

    @Composable
    override fun WithTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
        CourrierTheme(darkTheme = darkTheme) {
            content()
        }
    }
}
