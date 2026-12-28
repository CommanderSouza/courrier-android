// SPDX-License-Identifier: GPL-3.0-or-later
package local.courrier.android

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.SearchView
import androidx.appcompat.widget.Toolbar
import androidx.core.view.get
import androidx.recyclerview.widget.RecyclerView
import app.k9mail.legacy.message.controller.MessageReference
import com.fsck.k9.activity.EditIdentity
import com.fsck.k9.activity.MessageCompose
import com.fsck.k9.activity.MessageHomeActivity
import com.fsck.k9.controller.MessagingController
import net.thunderbird.core.common.mail.Flag
import com.fsck.k9.ui.R
import com.fsck.k9.ui.messageview.MessageTopView
import com.fsck.k9.ui.push.PushInfoActivity
import java.io.ByteArrayInputStream
import net.thunderbird.feature.mail.folder.FolderType
import org.junit.Test
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

/** Mail as it is used: read, chosen, searched for, answered; the menus, and the states a list or a mail can be in. */
class MailScreensTest(dark: Boolean, corner: Int) : AppTest(dark, corner) {
    private val Activity.bar get() = findViewById<Toolbar>(R.id.toolbar)
    private val Activity.list get() = findViewById<RecyclerView>(R.id.message_list)

    private fun flag(uid: String, flag: Flag, of: String = "inbox") =
        koin.get<MessagingController>().setFlag(account, folder(of), uid, flag, true)

    /** Some mails read, one with a star. */
    private fun someRead() {
        for (uid in listOf("01-intro", "05-inline-image-data-uri", "07-localpart-exceeds-length-limit")) flag(uid, Flag.SEEN)
        flag("03-thread-1", Flag.SEEN)
        flag("04-thread-2", Flag.SEEN)
        flag("04-thread-2", Flag.FLAGGED)
        settle()
    }

    /** The body waits for the page, which never comes here. */
    private fun read(uid: String): MessageHomeActivity = message(uid).also { it.top.displayViewOnLoadFinished(false) }

    private val Activity.top get() = findViewById<MessageTopView>(R.id.message_view)

    private fun shortcut(type: FolderType) = open<MessageHomeActivity>(MessageHomeActivity.shortcutIntent(context, account, type))

    private fun compose(action: String, uid: String? = null) = open<MessageCompose>(
        Intent(context, MessageCompose::class.java).setAction(action).apply {
            if (uid == null) {
                putExtra(MessageCompose.EXTRA_ACCOUNT, account.toString())
            } else {
                putExtra(MessageCompose.EXTRA_MESSAGE_REFERENCE, MessageReference(account, folder("inbox"), uid).toIdentityString())
            }
        },
    )

    @Test
    fun mixedList() {
        someRead()
        home()
        shoot("list_mixed")
    }

    @Test
    fun listMenu() {
        home().bar.showOverflowMenu()
        shoot("list_menu")
    }

    @Test
    fun sortMenu() {
        home().bar.menu.performIdentifierAction(R.id.set_sort, 0)
        shoot("list_sort")
    }

    @Test
    fun search() {
        val item = home().bar.menu.findItem(R.id.search)
        item.expandActionView()
        (item.actionView as SearchView).apply {
            isIconified = false
            setQuery("invoice", false)
        }
        shoot("search")
    }

    @Test
    fun emptyFolder() {
        shortcut(FolderType.TRASH)
        shoot("list_empty")
    }

    @Test
    fun swipe() {
        val home = home()
        val row = home.list[2]
        val place = IntArray(2).also(row::getLocationInWindow)
        val y = place[1] + row.height / 2f
        home.touch(MotionEvent.ACTION_DOWN, 100f, y)
        for (x in 150..500 step 50) home.touch(MotionEvent.ACTION_MOVE, x.toFloat(), y)
        shoot("list_swipe")
    }

    @Test
    fun conversation() {
        val list = home().list
        list[3].performClick()
        shoot("conversation")
    }

    @Test
    fun accounts() {
        home().apply {
            findViewById<androidx.drawerlayout.widget.DrawerLayout>(R.id.navigation_drawer_layout).open()
            shoot("drawer_accounts")
            tap(200, 40)
        }
        shoot("drawer_accounts")
    }

    @Test
    fun nestedFolders() {
        home().apply {
            findViewById<androidx.drawerlayout.widget.DrawerLayout>(R.id.navigation_drawer_layout).open()
            shoot("drawer_nested")
            tap(296, 528)
        }
        shoot("drawer_nested")
    }

    @Test
    fun attachments() {
        read("06-inline-image-attachment")
        shoot("message_body")
    }

    @Test
    fun blockedPictures() {
        read("01-intro").findViewById<View>(R.id.extra_header_container).visibility = View.VISIBLE
        shoot("message_pictures")
    }

    @Test
    fun manyRecipients() {
        read("02-many-recipients").findViewById<View>(R.id.participants_container).performClick()
        shoot("message_details")
    }

    @Test
    fun messageMenu() {
        read("01-intro").bar.showOverflowMenu()
        shoot("message_menu")
    }

    @Test
    fun replyMenu() {
        read("02-many-recipients").findViewById<View>(R.id.menu_overflow).performClick()
        shoot("message_reply_menu")
    }

    @Test
    fun cryptoError() = crypto("cancelled", R.layout.message_content_crypto_cancelled)

    @Test
    fun cryptoMissing() = crypto("missing", R.layout.message_content_crypto_no_provider)

    private fun crypto(name: String, layout: Int) {
        val body = read("01-intro").findViewById<ViewGroup>(R.id.message_container)
        body.removeAllViews()
        LayoutInflater.from(body.context).inflate(layout, body)
        shoot("message_crypto_$name")
    }

    @Test
    fun deleting() {
        val home = home()
        home.list[1].performLongClick()
        settle()
        home.bar.menu
        shoot("list_choice")
    }

    @Test
    fun replyAll() {
        compose(MessageCompose.ACTION_REPLY_ALL, "02-many-recipients")
        shoot("compose_reply")
    }

    @Test
    fun forward() {
        compose(MessageCompose.ACTION_FORWARD, "06-inline-image-attachment")
        shoot("compose_forward")
    }

    @Test
    fun attached() {
        val picture = Uri.parse("content://sample/notes.txt")
        shadowOf(context.contentResolver).registerInputStream(picture, ByteArrayInputStream(ByteArray(48_000)))
        open<MessageCompose>(
            Intent(context, MessageCompose::class.java).setAction(Intent.ACTION_SEND).setType("text/plain")
                .putExtra(Intent.EXTRA_STREAM, picture)
                .putExtra(Intent.EXTRA_EMAIL, arrayOf("bruno@example.com", "Marina de Albuquerque Figueiredo <marina@example.com>"))
                .putExtra(Intent.EXTRA_SUBJECT, "Notes from the workshop").putExtra(Intent.EXTRA_TEXT, "Hello, here they are."),
        )
        shoot("compose_attached")
    }

    @Test
    fun composeMenu() {
        compose(MessageCompose.ACTION_COMPOSE).bar.showOverflowMenu()
        shoot("compose_menu")
    }

    @Test
    fun largeFont() {
        RuntimeEnvironment.setFontScale(2f)
        someRead()
        home()
        shoot("large_list")
    }

    @Test
    fun largeFontMessage() {
        RuntimeEnvironment.setFontScale(2f)
        read("06-inline-image-attachment")
        shoot("large_message")
    }

    @Test
    fun largeFontCompose() {
        RuntimeEnvironment.setFontScale(2f)
        compose(MessageCompose.ACTION_REPLY_ALL, "02-many-recipients")
        shoot("large_compose")
    }

    @Test
    fun largeFontDrawer() {
        RuntimeEnvironment.setFontScale(2f)
        home().findViewById<androidx.drawerlayout.widget.DrawerLayout>(R.id.navigation_drawer_layout).open()
        shoot("large_drawer")
        shoot("large_drawer")
    }

    @Test
    fun portuguese() {
        RuntimeEnvironment.setQualifiers("+pt-rBR")
        home().bar.showOverflowMenu()
        shoot("pt_list_menu")
    }

    @Test
    fun wide() {
        RuntimeEnvironment.setQualifiers("+w800dp-h400dp-land")
        home().findViewById<androidx.drawerlayout.widget.DrawerLayout>(R.id.navigation_drawer_layout).open()
        shoot("wide_drawer")
        shoot("wide_drawer")
    }

    @Test
    fun identity() {
        open<EditIdentity>(Intent(context, EditIdentity::class.java).putExtra(EditIdentity.EXTRA_ACCOUNT, account.toString()))
        shoot("identity")
    }

    @Test
    fun pushInfo() {
        open<PushInfoActivity>()
        shoot("push_info")
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "dark={0} corner={1}")
        fun looks() = LOOKS
    }
}
