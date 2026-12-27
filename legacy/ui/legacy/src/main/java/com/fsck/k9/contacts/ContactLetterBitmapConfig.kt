package com.fsck.k9.contacts

import android.content.Context
import android.view.ContextThemeWrapper
import com.fsck.k9.ui.resolveColorAttribute
import net.thunderbird.core.preference.display.visualSettings.message.list.MessageListPreferencesManager
import net.thunderbird.core.ui.theme.manager.ThemeManager
import com.google.android.material.R as MaterialR

/**
 * The colours of a contact without a picture: pairs of Escale's palette, as in the other apps, or
 * only the `secondary` pair when the letters are not to be coloured.
 */
class ContactLetterBitmapConfig(
    context: Context,
    themeManager: ThemeManager,
    messageListPreferencesManager: MessageListPreferencesManager,
) {
    /** Background to letter colour. */
    val colors: List<Pair<Int, Int>>

    init {
        val theme = ContextThemeWrapper(context, themeManager.appThemeResourceId).theme
        fun pair(background: Int, letter: Int) =
            theme.resolveColorAttribute(background) to theme.resolveColorAttribute(letter)

        val secondary = pair(MaterialR.attr.colorSecondaryContainer, MaterialR.attr.colorOnSecondaryContainer)
        colors = if (messageListPreferencesManager.getConfig().isColorizeMissingContactPictures) {
            listOf(
                pair(MaterialR.attr.colorPrimaryContainer, MaterialR.attr.colorOnPrimaryContainer),
                secondary,
                pair(MaterialR.attr.colorTertiaryContainer, MaterialR.attr.colorOnTertiaryContainer),
            )
        } else {
            listOf(secondary)
        }
    }
}
