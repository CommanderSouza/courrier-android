package net.thunderbird.components.ui.bolt.atom.button

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import net.thunderbird.components.ui.bolt.PreviewWithThemes
import net.thunderbird.components.ui.bolt.atom.text.TextLabelLarge
import net.thunderbird.components.ui.bolt.theme.BoltTheme

/**
 * A segmented button group that allows the user to select a single option from a list of options.
 *
 * @param onClick The callback to be invoked when an option is clicked.
 * @param options The list of options to be displayed.
 * @param optionTitle A function that returns the title of an option.
 * @param modifier The [Modifier] to be applied to the segmented button group.
 * @param selectedOption The currently selected option. If null, no option is selected.
 */
@Composable
fun <T> ButtonSegmentedSingleChoice(
    onClick: (T) -> Unit,
    options: ImmutableList<T>,
    optionTitle: (T) -> String,
    modifier: Modifier = Modifier,
    selectedOption: T? = null,
) {
    if (options.isEmpty()) {
        return
    }

    Row(
        horizontalArrangement = Arrangement.spacedBy(BoltTheme.spacings.quarter),
        modifier = modifier.selectableGroup(),
    ) {
        options.forEachIndexed { index, option ->
            val selected = option == selectedOption
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 40.dp)
                    .clip(segmentShape(first = index == 0, last = index == options.lastIndex))
                    .background(if (selected) BoltTheme.colors.primary else BoltTheme.colors.surfaceContainerHighest)
                    .selectable(selected = selected, role = Role.RadioButton, onClick = { onClick(option) })
                    .padding(horizontal = BoltTheme.spacings.default),
            ) {
                TextLabelLarge(
                    text = optionTitle(option),
                    color = if (selected) BoltTheme.colors.onPrimary else BoltTheme.colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** A connected group: `large` corners at its ends, `small` ones between the options. */
@Composable
private fun segmentShape(first: Boolean, last: Boolean): Shape {
    val inner = BoltTheme.shapes.small
    val outer = BoltTheme.shapes.large
    val start = if (first) outer else inner
    val end = if (last) outer else inner
    return inner.copy(
        topStart = start.topStart,
        bottomStart = start.bottomStart,
        topEnd = end.topEnd,
        bottomEnd = end.bottomEnd,
    )
}

private val options = persistentListOf<String>(
    "Option 1",
    "Option 2",
    "Option 3",
)

@Composable
@Preview(showBackground = true)
internal fun ButtonSegmentedSingleChoicePreview() {
    PreviewWithThemes {
        ButtonSegmentedSingleChoice(
            modifier = Modifier,
            onClick = {},
            options = options,
            optionTitle = { it },
            selectedOption = null,
        )
    }
}

@Composable
@Preview(showBackground = true)
internal fun ButtonSegmentedSingleChoiceWithSelectionPreview() {
    PreviewWithThemes {
        ButtonSegmentedSingleChoice(
            modifier = Modifier,
            onClick = {},
            options = options,
            optionTitle = { it },
            selectedOption = options[1],
        )
    }
}

@Composable
@Preview(showBackground = true)
internal fun ButtonSegmentedSingleChoiceEmptyPreview() {
    PreviewWithThemes {
        ButtonSegmentedSingleChoice(
            modifier = Modifier,
            onClick = {},
            options = persistentListOf<String>(),
            optionTitle = { it },
            selectedOption = null,
        )
    }
}
