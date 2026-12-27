package net.thunderbird.core.ui.setting.component.list.item

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import net.thunderbird.components.ui.bolt.atom.icon.Icon
import net.thunderbird.components.ui.bolt.theme.BoltTheme

@Composable
fun SettingItemLayout(
    onClick: (() -> Unit)?,
    icon: ImageVector?,
    modifier: Modifier = Modifier,
    trailingContent: @Composable (RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .clickable(
                enabled = onClick != null,
                onClick = { onClick?.invoke() },
            ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .heightIn(min = 56.dp)
                .padding(
                    start = if (icon == null) BoltTheme.spacings.double else BoltTheme.spacings.default,
                    end = BoltTheme.spacings.double,
                ),
        ) {
            icon?.let {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .width(56.dp)
                        .padding(end = BoltTheme.spacings.default),
                ) {
                    Icon(
                        imageVector = it,
                        tint = BoltTheme.colors.primary,
                    )
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = BoltTheme.spacings.double),
            ) {
                content()
            }
            trailingContent?.let {
                Spacer(modifier = Modifier.width(BoltTheme.spacings.triple))
                it()
            }
        }
    }
}
