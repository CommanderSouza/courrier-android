// SPDX-License-Identifier: GPL-3.0-or-later
package local.courrier.android

import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.res.Resources
import android.content.res.loader.ResourcesLoader
import android.content.res.loader.ResourcesProvider
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import app.k9mail.core.ui.legacy.theme2.k9mail.R
import app.k9mail.feature.widget.message.list.MessageListWidgetManager
import app.k9mail.feature.widget.unread.UnreadWidgetUpdater
import java.util.WeakHashMap
import kotlin.concurrent.thread
import local.escale.theme.EscaleTheme
import local.escale.theme.EscaleThemeReceiver
import org.json.JSONException
import org.json.JSONObject
import org.koin.core.context.GlobalContext

/**
 * Escale's palette and roundness for K-9's views and XML themes. The `escale_*` colours and corners
 * in the K-9 theme are replaced at run time with the launcher's values, through a resource loader;
 * Compose screens read the same theme through [EscaleTheme]. Without Escale the device's colours stay.
 *
 * The theme is the one EscaleTheme keeps, so the launcher is asked only once for both.
 */
object EscaleViews : Application.ActivityLifecycleCallbacks {
    private val loader by lazy { ResourcesLoader() }
    private var shown: String? = null
    private val drawnWith = WeakHashMap<Activity, String?>()

    /** Follows Escale's theme in every activity of [app]. */
    fun start(app: Application) {
        apply(app, app.resources)
        app.registerActivityLifecycleCallbacks(this)
    }

    /** Puts the kept theme into [resources]. Call it before the first theme or view is made. */
    fun apply(context: Context, resources: Resources) {
        val theme = saved(context)
        synchronized(this) {
            if (theme != shown) {
                loader.setProviders(theme?.let { providers(context, it) }.orEmpty())
                shown = theme
            }
        }
        resources.addLoaders(loader)
    }

    override fun onActivityPreCreated(activity: Activity, savedInstanceState: Bundle?) {
        apply(activity, activity.resources)
        drawnWith[activity] = shown
    }

    /** Asks Escale again, as broadcasts can be missed, and redraws an activity made with another theme. */
    override fun onActivityResumed(activity: Activity) {
        val app = activity.applicationContext
        thread {
            EscaleTheme.refresh(app)
            val theme = saved(app)
            activity.runOnUiThread {
                apply(app, app.resources)
                if (drawnWith.containsKey(activity) && drawnWith[activity] != theme &&
                    !activity.isFinishing && !activity.isDestroyed
                ) {
                    activity.recreate()
                }
            }
        }
    }

    override fun onActivityDestroyed(activity: Activity) {
        drawnWith.remove(activity)
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
    override fun onActivityStarted(activity: Activity) = Unit
    override fun onActivityPaused(activity: Activity) = Unit
    override fun onActivityStopped(activity: Activity) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit

    /** The theme EscaleTheme keeps, as it stores it; null without Escale. */
    private fun saved(context: Context): String? {
        EscaleTheme.load(context)
        return context.getSharedPreferences("escale_theme", Context.MODE_PRIVATE).getString("theme", null)
    }

    private fun providers(context: Context, theme: String): List<ResourcesProvider> = try {
        val json = JSONObject(theme)
        val corner = json.getInt("corner")
        val values = colors(json.getJSONObject("light"), LIGHT + NOTIFICATION) + colors(json.getJSONObject("dark"), DARK) +
            CORNERS.map { (id, thirds) -> ResourceTable.dp(id, corner * thirds / 3) }
        ResourceTable.create(context.resources, context.packageName, values).use {
            listOf(ResourcesProvider.loadFromTable(it, null))
        }
    } catch (e: JSONException) {
        Log.w(TAG, "Unreadable theme", e)
        emptyList()
    } catch (e: Exception) {
        Log.w(TAG, "Could not use Escale's theme", e)
        emptyList()
    }

    private fun colors(roles: JSONObject, ids: List<Pair<String, Int>>) =
        ids.filter { roles.has(it.first) }.map { (role, id) -> ResourceTable.color(id, roles.getInt(role)) }

    private const val TAG = "EscaleViews"

    private val LIGHT = listOf(
        "primary" to R.color.escale_light_primary,
        "onPrimary" to R.color.escale_light_on_primary,
        "primaryContainer" to R.color.escale_light_primary_container,
        "onPrimaryContainer" to R.color.escale_light_on_primary_container,
        "secondary" to R.color.escale_light_secondary,
        "onSecondary" to R.color.escale_light_on_secondary,
        "secondaryContainer" to R.color.escale_light_secondary_container,
        "onSecondaryContainer" to R.color.escale_light_on_secondary_container,
        "tertiary" to R.color.escale_light_tertiary,
        "onTertiary" to R.color.escale_light_on_tertiary,
        "tertiaryContainer" to R.color.escale_light_tertiary_container,
        "onTertiaryContainer" to R.color.escale_light_on_tertiary_container,
        "error" to R.color.escale_light_error,
        "onError" to R.color.escale_light_on_error,
        "errorContainer" to R.color.escale_light_error_container,
        "onErrorContainer" to R.color.escale_light_on_error_container,
        "surface" to R.color.escale_light_surface,
        "onSurface" to R.color.escale_light_on_surface,
        "onSurfaceVariant" to R.color.escale_light_on_surface_variant,
        "outline" to R.color.escale_light_outline,
        "outlineVariant" to R.color.escale_light_outline_variant,
        "inverseSurface" to R.color.escale_light_inverse_surface,
        "inverseOnSurface" to R.color.escale_light_inverse_on_surface,
        "inversePrimary" to R.color.escale_light_inverse_primary,
        "surfaceDim" to R.color.escale_light_surface_dim,
        "surfaceBright" to R.color.escale_light_surface_bright,
        "surfaceContainerLowest" to R.color.escale_light_surface_container_lowest,
        "surfaceContainerLow" to R.color.escale_light_surface_container_low,
        "surfaceContainer" to R.color.escale_light_surface_container,
        "surfaceContainerHigh" to R.color.escale_light_surface_container_high,
        "surfaceContainerHighest" to R.color.escale_light_surface_container_highest,
        "surfaceVariant" to R.color.escale_light_surface_variant,
        "background" to R.color.escale_light_background,
        "onBackground" to R.color.escale_light_on_background,
    )

    private val DARK = listOf(
        "primary" to R.color.escale_dark_primary,
        "onPrimary" to R.color.escale_dark_on_primary,
        "primaryContainer" to R.color.escale_dark_primary_container,
        "onPrimaryContainer" to R.color.escale_dark_on_primary_container,
        "secondary" to R.color.escale_dark_secondary,
        "onSecondary" to R.color.escale_dark_on_secondary,
        "secondaryContainer" to R.color.escale_dark_secondary_container,
        "onSecondaryContainer" to R.color.escale_dark_on_secondary_container,
        "tertiary" to R.color.escale_dark_tertiary,
        "onTertiary" to R.color.escale_dark_on_tertiary,
        "tertiaryContainer" to R.color.escale_dark_tertiary_container,
        "onTertiaryContainer" to R.color.escale_dark_on_tertiary_container,
        "error" to R.color.escale_dark_error,
        "onError" to R.color.escale_dark_on_error,
        "errorContainer" to R.color.escale_dark_error_container,
        "onErrorContainer" to R.color.escale_dark_on_error_container,
        "surface" to R.color.escale_dark_surface,
        "onSurface" to R.color.escale_dark_on_surface,
        "onSurfaceVariant" to R.color.escale_dark_on_surface_variant,
        "outline" to R.color.escale_dark_outline,
        "outlineVariant" to R.color.escale_dark_outline_variant,
        "inverseSurface" to R.color.escale_dark_inverse_surface,
        "inverseOnSurface" to R.color.escale_dark_inverse_on_surface,
        "inversePrimary" to R.color.escale_dark_inverse_primary,
        "surfaceDim" to R.color.escale_dark_surface_dim,
        "surfaceBright" to R.color.escale_dark_surface_bright,
        "surfaceContainerLowest" to R.color.escale_dark_surface_container_lowest,
        "surfaceContainerLow" to R.color.escale_dark_surface_container_low,
        "surfaceContainer" to R.color.escale_dark_surface_container,
        "surfaceContainerHigh" to R.color.escale_dark_surface_container_high,
        "surfaceContainerHighest" to R.color.escale_dark_surface_container_highest,
        "surfaceVariant" to R.color.escale_dark_surface_variant,
        "background" to R.color.escale_dark_background,
        "onBackground" to R.color.escale_dark_on_background,
    )

    /** Notifications take the light primary colour, as the system draws them on its own background. */
    private val NOTIFICATION = listOf("primary" to com.fsck.k9.core.R.color.escale_notification)

    /** Material's shape scale in thirds of Escale's corner, the way the launcher builds its own. */
    private val CORNERS = listOf(
        R.dimen.escale_corner_extra_small to 1,
        R.dimen.escale_corner_small to 2,
        R.dimen.escale_corner_medium to 3,
        R.dimen.escale_corner_large to 4,
        R.dimen.escale_corner_extra_large to 7,
    )
}

/** Escale's `local.escale.THEME_CHANGED`: reads the theme again, for the views of the app as well. */
class ThemeChangedReceiver : EscaleThemeReceiver() {
    override fun changed(context: Context) {
        Handler(Looper.getMainLooper()).post {
            EscaleViews.apply(context, context.resources)
            val koin = GlobalContext.get()
            koin.get<MessageListWidgetManager>().redraw()
            koin.get<UnreadWidgetUpdater>().updateAll()
        }
    }
}
