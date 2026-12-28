package net.thunderbird.feature.account.avatar.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import net.thunderbird.components.ui.bolt.atom.text.TextTitleLarge
import net.thunderbird.components.ui.bolt.atom.text.TextTitleMedium
import net.thunderbird.components.ui.bolt.theme.BoltTheme

/**
 * Composable function to display a monogram avatar.
 *
 * @param monogram The monogram text to display.
 * @param size The size of the avatar.
 * @param modifier The modifier to be applied to the avatar.
 */
@Composable
internal fun AvatarMonogram(
    monogram: String,
    size: AvatarSize,
    modifier: Modifier = Modifier,
) {
    when (size) {
        AvatarSize.MEDIUM -> {
            TextTitleMedium(
                text = monogram.uppercase(),
                color = BoltTheme.colors.onSurface,
                modifier = modifier,
            )
        }

        AvatarSize.LARGE -> {
            TextTitleLarge(
                text = monogram.uppercase(),
                color = BoltTheme.colors.onSurface,
                modifier = modifier,
            )
        }
    }
}
