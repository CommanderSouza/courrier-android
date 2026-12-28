// SPDX-License-Identifier: GPL-3.0-or-later
package local.courrier.android

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.widget.FrameLayout
import android.widget.LinearLayout
import app.k9mail.feature.widget.message.list.MessageListWidgetService
import com.fsck.k9.ui.push.PushInfoActivity
import com.fsck.k9.widget.list.MessageListWidgetProvider
import app.k9mail.feature.widget.message.list.R
import org.junit.Test
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.Robolectric
import org.robolectric.Shadows.shadowOf

/** The list of mails on the home screen. */
class WidgetsTest(dark: Boolean, corner: Int) : AppTest(dark, corner) {
    @Test
    fun mails() {
        val widgets = shadowOf(AppWidgetManager.getInstance(context))
        val id = widgets.createWidget(MessageListWidgetProvider::class.java, R.layout.message_list_widget_layout)
        val widget = widgets.getViewFor(id)

        // The service that fills the list is not asked here
        val rows = Robolectric.setupService(MessageListWidgetService::class.java).onGetViewFactory(Intent())
        rows.onCreate()
        rows.onDataSetChanged()
        val gap = (2 * context.resources.displayMetrics.density).toInt()
        val list = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        for (row in 0 until rows.count) {
            val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            list.addView(rows.getViewAt(row).apply(context, list), params.apply { bottomMargin = gap })
        }
        widget.findViewById<FrameLayout>(R.id.list_card).apply {
            removeAllViews()
            addView(list)
        }

        open<PushInfoActivity>().setContentView(widget)
        shoot("widget_mails")
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "dark={0} corner={1}")
        fun looks() = LOOKS
    }
}
