// SPDX-License-Identifier: GPL-3.0-or-later
package local.escale.theme

import android.content.Context
import android.os.Build
import android.util.TypedValue
import android.view.ContextThemeWrapper
import android.widget.RemoteViews
import androidx.annotation.AttrRes
import androidx.annotation.IdRes
import androidx.annotation.RequiresApi
import androidx.core.content.withStyledAttributes
import com.google.android.material.R as MaterialR
import com.google.android.material.color.MaterialColors
import net.thunderbird.core.ui.theme.api.ThemeProvider

/**
 * Escale's palette and corners for a home-screen widget. The home screen draws it with this app's packaged resources,
 * which know nothing of Escale, so every colour and corner goes with the [RemoteViews], in light and dark.
 */
@RequiresApi(Build.VERSION_CODES.S)
class EscaleWidget(context: Context, themes: ThemeProvider) {
    private val light = ContextThemeWrapper(context, themes.appLightThemeResourceId)
    private val dark = ContextThemeWrapper(context, themes.appDarkThemeResourceId)

    fun background(views: RemoteViews, @IdRes id: Int, @AttrRes color: Int) =
        color(views, id, "setBackgroundColor", color)

    fun text(views: RemoteViews, @IdRes id: Int, @AttrRes color: Int) = color(views, id, "setTextColor", color)

    fun icon(views: RemoteViews, @IdRes id: Int, @AttrRes color: Int) = color(views, id, "setColorFilter", color)

    private fun color(views: RemoteViews, id: Int, method: String, color: Int) =
        views.setColorInt(id, method, MaterialColors.getColor(light, color, 0), MaterialColors.getColor(dark, color, 0))

    /** Rounds [id], which clips to its outline, as `medium` does unless told otherwise. */
    fun corners(views: RemoteViews, @IdRes id: Int, @AttrRes size: Int = MaterialR.attr.shapeCornerSizeMedium) {
        var radius = 0f
        light.withStyledAttributes(attrs = intArrayOf(size)) { radius = getDimension(0, 0f) }
        views.setViewOutlinePreferredRadius(id, radius, TypedValue.COMPLEX_UNIT_PX)
    }
}
