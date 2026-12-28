package com.fsck.k9.ui.messagelist

import android.content.Context
import android.graphics.drawable.Drawable
import android.util.TypedValue
import androidx.annotation.AttrRes
import androidx.annotation.ColorInt
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.appcompat.R as AppCompatR
import androidx.core.content.res.ResourcesCompat
import app.k9mail.core.ui.legacy.designsystem.atom.icon.Icons
import com.google.android.material.R as MaterialR
import net.thunderbird.core.common.action.SwipeAction
import net.thunderbird.feature.mail.message.list.R as MessageListR

/** What is under a swiped mail, before and after the swipe is far enough to act. */
data class SwipeColors(
    @get:ColorInt val foreground: Int,
    @get:ColorInt val background: Int,
    @get:ColorInt val reachedForeground: Int,
    @get:ColorInt val reachedBackground: Int,
)

class SwipeResourceProvider(private val context: Context) {

    fun getActionIcon(action: SwipeAction): Drawable? {
        val drawableId = when (action) {
            SwipeAction.None -> error("action == SwipeAction.None")
            SwipeAction.ToggleSelection -> Icons.Outlined.CheckCircle
            SwipeAction.ToggleRead -> Icons.Outlined.MarkEmailRead
            SwipeAction.ToggleStar -> Icons.Filled.Star
            SwipeAction.ArchiveDisabled -> null
            SwipeAction.Archive, SwipeAction.ArchiveSetupArchiveFolder -> Icons.Outlined.Archive
            SwipeAction.Delete -> Icons.Outlined.Delete
            SwipeAction.Spam -> Icons.Outlined.Report
            SwipeAction.Move -> Icons.Outlined.DriveFileMove
        }

        return drawableId?.let(context::loadDrawable)
    }

    fun getActionIconToggled(action: SwipeAction): Drawable? {
        return when (action) {
            SwipeAction.None -> error("action == SwipeAction.None")
            SwipeAction.ToggleRead -> context.loadDrawable(Icons.Outlined.MarkEmailUnread)
            SwipeAction.ToggleStar -> context.loadDrawable(Icons.Outlined.Star)

            else -> null
        }
    }

    /** The palette's own colours: red for what removes a mail, the secondary ones for what only marks it. */
    fun getActionColors(action: SwipeAction): SwipeColors = when (action) {
        SwipeAction.None -> error("action == SwipeAction.None")

        SwipeAction.Delete, SwipeAction.Spam -> swipeColors(
            foreground = MaterialR.attr.colorOnErrorContainer,
            background = MaterialR.attr.colorErrorContainer,
            reachedForeground = MaterialR.attr.colorOnError,
            reachedBackground = AppCompatR.attr.colorError,
        )

        SwipeAction.ArchiveDisabled, SwipeAction.ArchiveSetupArchiveFolder -> swipeColors(
            foreground = MaterialR.attr.colorOnSurfaceVariant,
            background = MaterialR.attr.colorSurfaceContainerHigh,
            reachedForeground = MaterialR.attr.colorOnSurface,
            reachedBackground = MaterialR.attr.colorSurfaceContainerHighest,
        )

        else -> swipeColors(
            foreground = MaterialR.attr.colorOnSecondaryContainer,
            background = MaterialR.attr.colorSecondaryContainer,
            reachedForeground = MaterialR.attr.colorOnPrimary,
            reachedBackground = AppCompatR.attr.colorPrimary,
        )
    }

    private fun swipeColors(
        @AttrRes foreground: Int,
        @AttrRes background: Int,
        @AttrRes reachedForeground: Int,
        @AttrRes reachedBackground: Int,
    ) = SwipeColors(
        foreground = context.resolveColorAttribute(foreground),
        background = context.resolveColorAttribute(background),
        reachedForeground = context.resolveColorAttribute(reachedForeground),
        reachedBackground = context.resolveColorAttribute(reachedBackground),
    )

    fun getActionName(action: SwipeAction): String {
        return context.loadString(
            when (action) {
                SwipeAction.None -> error("action == SwipeAction.None")
                SwipeAction.ToggleSelection -> MessageListR.string.swipe_action_select
                SwipeAction.ToggleRead -> MessageListR.string.swipe_action_mark_as_read
                SwipeAction.ToggleStar -> MessageListR.string.swipe_action_add_star
                SwipeAction.Archive -> MessageListR.string.swipe_action_archive
                SwipeAction.ArchiveSetupArchiveFolder -> MessageListR.string.swipe_action_archive_folder_not_set
                SwipeAction.ArchiveDisabled -> MessageListR.string.swipe_action_change_swipe_gestures
                SwipeAction.Delete -> MessageListR.string.swipe_action_delete
                SwipeAction.Spam -> MessageListR.string.swipe_action_spam
                SwipeAction.Move -> MessageListR.string.swipe_action_move
            },
        )
    }

    fun getActionNameToggled(action: SwipeAction): String? {
        return when (action) {
            SwipeAction.None -> error("action == SwipeAction.None")
            SwipeAction.ToggleSelection -> context.loadString(MessageListR.string.swipe_action_deselect)
            SwipeAction.ToggleRead -> context.loadString(MessageListR.string.swipe_action_mark_as_unread)
            SwipeAction.ToggleStar -> context.loadString(MessageListR.string.swipe_action_remove_star)

            else -> null
        }
    }
}

private fun Context.loadDrawable(@DrawableRes drawableResId: Int): Drawable {
    // mutate() is called to ensure that the drawable can be modified and doesn't affect other drawables
    return ResourcesCompat.getDrawable(resources, drawableResId, theme)!!.mutate()
}

fun Context.resolveColorAttribute(attrId: Int): Int {
    val typedValue = TypedValue()

    val found = theme.resolveAttribute(attrId, typedValue, true)
    if (!found) {
        error("Couldn't resolve attribute (${resources.getResourceName(attrId)}")
    }

    return typedValue.data
}

private fun Context.loadString(@StringRes stringResId: Int): String {
    return resources.getString(stringResId)
}
