package net.thunderbird.feature.account.avatar.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import net.thunderbird.components.ui.bolt.PreviewWithTheme

@Composable
@PreviewLightDark
internal fun AvatarMonogramPreview() {
    PreviewWithTheme {
        AvatarMonogram(
            monogram = "AB",
            size = AvatarSize.MEDIUM,
        )
    }
}

@Composable
@PreviewLightDark
internal fun AvatarMonogramLargePreview() {
    PreviewWithTheme {
        AvatarMonogram(
            monogram = "AB",
            size = AvatarSize.LARGE,
        )
    }
}
