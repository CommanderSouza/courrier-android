package net.thunderbird.core.ui.setting.dialog.ui.components.list

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import net.thunderbird.components.ui.bolt.atom.Surface
import net.thunderbird.components.ui.bolt.theme.BoltTheme
import net.thunderbird.core.ui.setting.Setting
import net.thunderbird.core.ui.setting.SettingDecoration
import net.thunderbird.core.ui.setting.SettingValue
import net.thunderbird.core.ui.setting.Settings

/** The settings as Escale's groups: the rows between two titles or dividers share one card. */
@Composable
internal fun SettingList(
    settings: Settings,
    onItemClick: (index: Int, item: Setting) -> Unit,
    onSettingValueChange: (SettingValue<*>) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(BoltTheme.spacings.oneHalf),
    ) {
        itemsIndexed(settings) { index, setting ->
            val content = @Composable {
                SettingItem(
                    setting = setting,
                    onClick = {
                        onItemClick(index, setting)
                    },
                    onSettingValueChange = onSettingValueChange,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (setting.isRow()) {
                val first = settings.getOrNull(index - 1)?.isRow() != true
                val last = settings.getOrNull(index + 1)?.isRow() != true
                Surface(
                    color = BoltTheme.colors.surfaceBright,
                    shape = rowShape(first, last),
                    modifier = Modifier.padding(
                        top = if (first) BoltTheme.spacings.zero else BoltTheme.spacings.quarter,
                    ),
                    content = content,
                )
            } else {
                content()
            }
        }
    }
}

private fun Setting.isRow() = this !is SettingDecoration.SectionHeader && this !is SettingDecoration.SectionDivider

@Composable
private fun rowShape(first: Boolean, last: Boolean): Shape {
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
