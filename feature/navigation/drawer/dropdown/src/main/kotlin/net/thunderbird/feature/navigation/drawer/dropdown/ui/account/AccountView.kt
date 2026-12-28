package net.thunderbird.feature.navigation.drawer.dropdown.ui.account

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.snap
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.only
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import net.thunderbird.components.ui.bolt.atom.icon.Icon
import net.thunderbird.components.ui.bolt.atom.icon.Icons
import net.thunderbird.components.ui.bolt.atom.text.TextTitleMedium
import net.thunderbird.components.ui.bolt.theme.BoltTheme
import net.thunderbird.feature.navigation.drawer.dropdown.R
import net.thunderbird.feature.navigation.drawer.dropdown.domain.entity.DisplayAccount
import net.thunderbird.feature.navigation.drawer.dropdown.ui.common.AnimatedExpandIcon
import net.thunderbird.feature.navigation.drawer.dropdown.ui.common.DrawerRow
import net.thunderbird.feature.navigation.drawer.dropdown.ui.common.cardShape

@Composable
internal fun AccountView(
    account: DisplayAccount,
    onClick: () -> Unit,
    onAvatarClick: () -> Unit,
    showAccountSelection: Boolean,
    isShowAnimations: Boolean,
    modifier: Modifier = Modifier,
) {
    DrawerRow(
        onClick = onClick,
        modifier = modifier.clip(cardShape(first = true, last = true)),
        icon = {
            if (showAccountSelection) {
                Icon(imageVector = Icons.Outlined.Group)
            } else {
                AccountAvatar(
                    account = account,
                    onClick = { onAvatarClick() },
                    selected = false,
                )
            }
        },
    ) {
        if (showAccountSelection) {
            TextTitleMedium(
                text = stringResource(R.string.navigation_drawer_dropdown_avount_view_selection_title),
                modifier = Modifier.weight(1f),
            )
        } else {
            AccountSelectedView(account = account, isShowAnimations = isShowAnimations)
        }

        AnimatedExpandIcon(
            isExpanded = showAccountSelection,
            isShowAnimations = isShowAnimations,
            tint = BoltTheme.colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun RowScope.AccountSelectedView(
    account: DisplayAccount,
    isShowAnimations: Boolean,
) {
    AnimatedContent(
        targetState = account,
        transitionSpec = {
            if (isShowAnimations) {
                (slideInHorizontally { it } + fadeIn()) togetherWith
                    (slideOutHorizontally { -it } + fadeOut())
            } else {
                (slideInHorizontally(animationSpec = snap()) { 0 } + fadeIn(animationSpec = snap())) togetherWith
                    (slideOutHorizontally(animationSpec = snap()) { 0 } + fadeOut(animationSpec = snap()))
            }
        },
        label = "AccountSelectedContent",
        contentKey = { it.id },
        modifier = Modifier
            .weight(1f),
    ) { targetAccount ->
        AccountLabel(account = targetAccount)
    }
}

@Composable
fun getDisplayCutOutHorizontalInsetPadding(): WindowInsets {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    return WindowInsets.displayCutout.only(if (isRtl) WindowInsetsSides.Right else WindowInsetsSides.Left)
}
