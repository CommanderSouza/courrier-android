// SPDX-License-Identifier: GPL-3.0-or-later
package net.thunderbird.feature.navigation.drawer.dropdown.ui.common

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import net.thunderbird.components.ui.bolt.atom.Surface
import net.thunderbird.components.ui.bolt.theme.BoltTheme

/** The icon and its space: the text starts 56 dp after the row's padding, as in Escale. */
private val ICON_SLOT = 56.dp
private val ROW_HEIGHT = 56.dp

/**
 * A row of the side panel in Escale's look: a bright card with its icon in the primary colour, or the
 * secondary container when it is the open one. [cardShape] on what holds the rows gives a group its corners.
 */
@Composable
internal fun DrawerRow(
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    indentation: Dp = 0.dp,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = BoltTheme.colors
    val contentColor = if (selected) colors.onSecondaryContainer else colors.onSurface
    Surface(
        color = if (selected) colors.secondaryContainer else colors.surfaceBright,
        contentColor = contentColor,
        modifier = modifier
            .fillMaxWidth()
            .clip(BoltTheme.shapes.extraSmall)
            .selectable(selected = selected, onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = ROW_HEIGHT)
                .padding(start = BoltTheme.spacings.double + indentation, end = BoltTheme.spacings.double),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                color = Color.Transparent,
                contentColor = if (selected) contentColor else colors.primary,
                modifier = Modifier.width(ICON_SLOT),
            ) {
                Box { icon() }
            }
            content()
        }
    }
}

/** The corners of a group's row: round outside at the group's ends, small between its rows. */
@Composable
internal fun cardShape(first: Boolean, last: Boolean): CornerBasedShape {
    val inner = BoltTheme.shapes.extraSmall
    val outer = BoltTheme.shapes.medium
    val top = if (first) outer else inner
    val bottom = if (last) outer else inner
    return inner.copy(
        topStart = top.topStart,
        topEnd = top.topEnd,
        bottomEnd = bottom.bottomEnd,
        bottomStart = bottom.bottomStart,
    )
}
