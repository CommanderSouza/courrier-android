package net.thunderbird.feature.navigation.drawer.dropdown.ui.setting

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import net.thunderbird.components.ui.bolt.atom.icon.Icon
import net.thunderbird.components.ui.bolt.atom.icon.Icons
import net.thunderbird.components.ui.bolt.atom.text.TextTitleMedium
import net.thunderbird.components.ui.bolt.theme.BoltTheme
import net.thunderbird.feature.navigation.drawer.dropdown.R
import net.thunderbird.feature.navigation.drawer.dropdown.ui.common.DrawerRow
import net.thunderbird.feature.navigation.drawer.dropdown.ui.common.cardShape

private const val SYNC_ROTATION_DURATION_MS = 1000

/** What stands at the end of the folders: checking for new mail. */
@Composable
internal fun FolderSettingList(
    onSyncAccountClick: () -> Unit,
    onSyncAllAccountsClick: () -> Unit,
    isUnifiedAccount: Boolean,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    SettingList(modifier = modifier) {
        SettingListItem(
            label = stringResource(
                if (isUnifiedAccount) {
                    R.string.navigation_drawer_dropdown_action_sync_all_accounts
                } else {
                    R.string.navigation_drawer_dropdown_action_sync_account
                },
            ),
            onClick = if (isUnifiedAccount) onSyncAllAccountsClick else onSyncAccountClick,
            icon = Icons.Outlined.Sync,
            isLoading = isLoading,
        )
    }
}

/** What stands at the end of the accounts. */
@Composable
internal fun AccountSettingList(
    onAddAccountClick: () -> Unit,
    onSyncAllAccountsClick: () -> Unit,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    SettingList(modifier = modifier) {
        SettingListItem(
            label = stringResource(R.string.navigation_drawer_dropdown_action_sync_all_accounts),
            onClick = onSyncAllAccountsClick,
            icon = Icons.Outlined.Sync,
            isLoading = isLoading,
        )
        SettingListItem(
            label = stringResource(R.string.navigation_drawer_dropdown_action_add_account),
            onClick = onAddAccountClick,
            icon = Icons.Outlined.Add,
        )
    }
}

@Composable
private fun SettingList(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = BoltTheme.spacings.oneHalf)
            .clip(cardShape(first = true, last = true)),
        verticalArrangement = Arrangement.spacedBy(BoltTheme.spacings.quarter),
        content = content,
    )
}

@Composable
private fun SettingListItem(
    label: String,
    onClick: () -> Unit,
    icon: ImageVector,
    isLoading: Boolean = false,
) {
    DrawerRow(
        onClick = onClick,
        icon = {
            Icon(
                imageVector = icon,
                modifier = Modifier.rotate(if (isLoading) syncRotation() else 0f),
            )
        },
    ) {
        TextTitleMedium(text = label, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun syncRotation(): Float {
    val angle by rememberInfiniteTransition(label = "SyncIconRotation").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = SYNC_ROTATION_DURATION_MS, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "SyncIconAngle",
    )
    return angle
}
