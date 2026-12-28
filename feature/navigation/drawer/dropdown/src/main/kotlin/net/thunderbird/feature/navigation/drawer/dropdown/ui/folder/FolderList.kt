package net.thunderbird.feature.navigation.drawer.dropdown.ui.folder

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalResources
import app.k9mail.legacy.ui.folder.FolderNameFormatter
import net.thunderbird.components.ui.bolt.theme.BoltTheme
import net.thunderbird.feature.mail.folder.FolderType
import net.thunderbird.feature.navigation.drawer.dropdown.domain.entity.DisplayFolder
import net.thunderbird.feature.navigation.drawer.dropdown.domain.entity.DisplayTreeFolder
import net.thunderbird.feature.navigation.drawer.dropdown.domain.entity.MailDisplayFolder
import net.thunderbird.feature.navigation.drawer.dropdown.ui.common.cardShape

@Composable
internal fun FolderList(
    rootFolder: DisplayTreeFolder,
    selectedFolder: DisplayFolder?,
    onFolderClick: (DisplayFolder) -> Unit,
    showStarredCount: Boolean,
    modifier: Modifier = Modifier,
    isExpandedInitial: Boolean = false,
    footer: (@Composable () -> Unit)? = null,
) {
    val resources = LocalResources.current
    val folderNameFormatter = remember { FolderNameFormatter(resources) }
    val listState = rememberLazyListState()

    // First the inbox and the other special folders, then the rest
    val split = remember(rootFolder) {
        rootFolder.children.indexOfFirst { it.isOwnFolder() }
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(vertical = BoltTheme.spacings.oneHalf),
        verticalArrangement = Arrangement.spacedBy(BoltTheme.spacings.quarter),
    ) {
        itemsIndexed(
            items = rootFolder.children,
            key = { _, folder -> folder.displayFolder?.folderId ?: '0' },
        ) { index, folder ->
            val currentDisplayFolder = folder.displayFolder
            val opensGroup = index == split && index > 0

            FolderListItem(
                displayFolder = requireNotNull(currentDisplayFolder) {
                    "Null DisplayFolder for folder ${folder.displayName}"
                },
                treeFolder = folder,
                showStarredCount = showStarredCount,
                onClick = onFolderClick,
                folderNameFormatter = folderNameFormatter,
                selectedFolderId = selectedFolder?.folderId,
                isExpandInitial = isExpandedInitial,
                modifier = Modifier
                    .padding(top = if (opensGroup) BoltTheme.spacings.default else BoltTheme.spacings.zero)
                    .clip(
                        cardShape(
                            first = index == 0 || index == split,
                            last = index == rootFolder.children.lastIndex || index == split - 1,
                        ),
                    ),
            )
        }
        if (footer != null) item { footer() }
    }
}

private fun DisplayTreeFolder.isOwnFolder(): Boolean {
    val folder = displayFolder as? MailDisplayFolder ?: return false
    return folder.folder.type == FolderType.REGULAR && !folder.isInTopGroup
}
