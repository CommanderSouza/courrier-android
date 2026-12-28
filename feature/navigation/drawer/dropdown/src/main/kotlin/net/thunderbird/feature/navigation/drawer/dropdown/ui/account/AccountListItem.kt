package net.thunderbird.feature.navigation.drawer.dropdown.ui.account

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import net.thunderbird.components.ui.bolt.atom.icon.Icon
import net.thunderbird.components.ui.bolt.atom.icon.Icons
import net.thunderbird.components.ui.bolt.atom.text.TextBodyMedium
import net.thunderbird.components.ui.bolt.atom.text.TextTitleMedium
import net.thunderbird.components.ui.bolt.theme.BoltTheme
import net.thunderbird.feature.account.avatar.ui.Avatar
import net.thunderbird.feature.account.avatar.ui.AvatarSize
import net.thunderbird.feature.navigation.drawer.dropdown.domain.entity.DisplayAccount
import net.thunderbird.feature.navigation.drawer.dropdown.domain.entity.MailDisplayAccount
import net.thunderbird.feature.navigation.drawer.dropdown.ui.common.DrawerRow
import net.thunderbird.feature.navigation.drawer.dropdown.ui.common.getDisplayAccountAvatar
import net.thunderbird.feature.navigation.drawer.dropdown.ui.common.getDisplayAccountColor
import net.thunderbird.feature.navigation.drawer.dropdown.ui.common.getDisplayAccountName

@Composable
internal fun AccountListItem(
    account: DisplayAccount,
    onClick: (DisplayAccount) -> Unit,
    selected: Boolean,
    showStarredCount: Boolean,
    modifier: Modifier = Modifier,
) {
    val color = getDisplayAccountColor(account)
    val avatar = getDisplayAccountAvatar(account)

    DrawerRow(
        selected = selected,
        onClick = { onClick(account) },
        modifier = modifier,
        icon = {
            Avatar(
                avatar = avatar,
                color = color,
                size = AvatarSize.MEDIUM,
            )
        },
    ) {
        AccountLabel(account = account, modifier = Modifier.weight(1f))
        Crossfade(account.hasError) { hasError ->
            if (hasError) {
                Icon(
                    imageVector = Icons.DualTone.Warning,
                    tint = if (selected) {
                        BoltTheme.colors.onSecondaryContainer
                    } else {
                        BoltTheme.colors.error
                    },
                )
            } else {
                AccountListItemBadge(
                    unreadCount = account.unreadMessageCount,
                    starredCount = account.starredMessageCount,
                    showStarredCount = showStarredCount,
                )
            }
        }
    }
}

/** The account's name over its address. */
@Composable
internal fun AccountLabel(
    account: DisplayAccount,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.padding(vertical = BoltTheme.spacings.oneHalf)) {
        TextTitleMedium(
            text = getDisplayAccountName(account),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (account is MailDisplayAccount && account.name != account.email) {
            TextBodyMedium(
                text = account.email,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
