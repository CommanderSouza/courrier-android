package net.thunderbird.feature.changelog.internal

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.ImmutableList
import net.thunderbird.components.ui.bolt.atom.Checkbox
import net.thunderbird.components.ui.bolt.atom.Surface
import net.thunderbird.components.ui.bolt.atom.button.ButtonIcon
import net.thunderbird.components.ui.bolt.atom.icon.Icon
import net.thunderbird.components.ui.bolt.atom.icon.Icons
import net.thunderbird.components.ui.bolt.atom.text.TextBodyMedium
import net.thunderbird.components.ui.bolt.atom.text.TextLabelLarge
import net.thunderbird.components.ui.bolt.atom.text.TextTitleMedium
import net.thunderbird.components.ui.bolt.organism.TopAppBar
import net.thunderbird.components.ui.bolt.template.Scaffold
import net.thunderbird.components.ui.bolt.theme.BoltTheme

private val ROW_HEIGHT = 56.dp

@Composable
internal fun ChangelogScreen(
    releaseItems: ImmutableList<ReleaseUiModel>,
    showRecentChanges: Boolean,
    onShowRecentChangesCheck: (Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = stringResource(R.string.changelog_title),
                navigationIcon = {
                    ButtonIcon(
                        onClick = onBack,
                        imageVector = Icons.Outlined.ArrowBack,
                    )
                },
            )
        },
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
        ) {
            Column {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                ) {
                    items(
                        items = releaseItems,
                        key = { it.version },
                    ) { releaseItem ->
                        Spacer(modifier = Modifier.height(BoltTheme.spacings.default))
                        ReleaseComposable(
                            releaseItem = releaseItem,
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .padding(BoltTheme.spacings.oneHalf)
                        .clip(BoltTheme.shapes.medium)
                        .background(BoltTheme.colors.surfaceBright)
                        .fillMaxWidth()
                        .heightIn(min = ROW_HEIGHT)
                        .clickable {
                            onShowRecentChangesCheck(showRecentChanges)
                        },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = showRecentChanges,
                        onCheckedChange = {
                            onShowRecentChangesCheck(it)
                        },
                    )

                    TextTitleMedium(
                        text = stringResource(R.string.changelog_show_recent_changes),
                    )
                }
            }
        }
    }
}

@Composable
private fun ReleaseComposable(
    releaseItem: ReleaseUiModel,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = BoltTheme.spacings.oneHalf),
    ) {
        ReleaseItemHeader(
            release = releaseItem.version,
            isLatest = releaseItem.isLatest,
            date = releaseItem.date ?: "",
        )
        Surface(
            color = BoltTheme.colors.surfaceBright,
            shape = BoltTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(BoltTheme.spacings.double),
                verticalArrangement = Arrangement.spacedBy(BoltTheme.spacings.default),
            ) {
                releaseItem.changes.forEach { changeGroup ->
                    val color = when (changeGroup.key) {
                        ChangeType.NEW.name -> BoltTheme.colors.onSuccessContainer
                        ChangeType.FIXED.name -> BoltTheme.colors.onWarningContainer
                        else -> BoltTheme.colors.onInfoContainer
                    }
                    val backgroundColor = when (changeGroup.key) {
                        ChangeType.NEW.name -> BoltTheme.colors.successContainer
                        ChangeType.FIXED.name -> BoltTheme.colors.warningContainer
                        else -> BoltTheme.colors.infoContainer
                    }
                    Label(
                        text = changeGroup.key.toLocalizedText(),
                        color = color,
                        backgroundColor = backgroundColor,
                    )
                    changeGroup.value.forEach { change ->
                        Change(change = change, color = color)
                    }
                }
            }
        }
    }
}

@Composable
private fun ReleaseItemHeader(
    release: String,
    isLatest: Boolean,
    date: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.padding(horizontal = BoltTheme.spacings.double, vertical = BoltTheme.spacings.default),
        horizontalArrangement = Arrangement.spacedBy(BoltTheme.spacings.default),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextTitleMedium(text = release, color = BoltTheme.colors.secondary)
        if (isLatest) {
            Label(
                text = stringResource(R.string.changelog_latest_label_text),
                color = BoltTheme.colors.onSecondaryContainer,
                backgroundColor = BoltTheme.colors.secondaryContainer,
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        TextBodyMedium(text = date, color = BoltTheme.colors.onSurfaceVariant)
    }
}

@Composable
private fun Label(
    text: String,
    color: Color,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = backgroundColor,
        shape = BoltTheme.shapes.small,
        modifier = modifier,
    ) {
        TextLabelLarge(
            text = text,
            color = color,
            modifier = Modifier.padding(horizontal = BoltTheme.spacings.default, vertical = BoltTheme.spacings.half),
        )
    }
}

@Composable
private fun Change(
    change: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier) {
        ChangeDot(
            color = color,
        )
        Spacer(modifier = Modifier.width(BoltTheme.spacings.default))
        TextBodyMedium(
            text = change,
            color = BoltTheme.colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun ChangeDot(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .padding(top = BoltTheme.spacings.half),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Filled.Dot,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(BoltTheme.sizes.smaller),
        )
    }
}

@Composable
private fun String.toLocalizedText() = when (this) {
    ChangeType.NEW.name -> stringResource(R.string.changelog_type_new_text)
    ChangeType.FIXED.name -> stringResource(R.string.changelog_type_fixed_text)
    else -> stringResource(R.string.changelog_type_changed_text)
}
