package net.thunderbird.core.ui.setting.dialog.ui.components.list.decoration

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import net.thunderbird.components.ui.bolt.theme.BoltTheme

@Composable
internal fun SectionDividerItem(
    modifier: Modifier = Modifier,
) {
    Spacer(modifier = modifier.height(BoltTheme.spacings.oneHalf))
}
