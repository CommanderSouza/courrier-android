package net.thunderbird.core.ui.setting.dialog.ui.components.list.value

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import net.thunderbird.components.ui.bolt.atom.Switch
import net.thunderbird.components.ui.bolt.atom.text.TextBodyMedium
import net.thunderbird.components.ui.bolt.atom.text.TextTitleMedium
import net.thunderbird.components.ui.bolt.theme.BoltTheme
import net.thunderbird.core.ui.setting.SettingValue
import net.thunderbird.core.ui.setting.component.list.item.SettingItemLayout

private const val DISABLED_ROW_ALPHA = 0.4f

@Composable
internal fun SwitchItem(
    setting: SettingValue.Switch,
    onSettingValueChange: (SettingValue<*>) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val onCheckedChange = { checked: Boolean -> onSettingValueChange(setting.copy(value = checked)) }

    SettingItemLayout(
        onClick = if (enabled) ({ onCheckedChange(!setting.value) }) else null,
        icon = null,
        modifier = modifier.alpha(if (enabled) 1f else DISABLED_ROW_ALPHA),
        trailingContent = {
            Switch(
                enabled = enabled,
                checked = setting.value,
                onCheckedChange = onCheckedChange,
            )
        },
    ) {
        TextTitleMedium(text = setting.title())
        setting.description()?.let {
            TextBodyMedium(text = it, color = BoltTheme.colors.onSurfaceVariant)
        }
    }
}
