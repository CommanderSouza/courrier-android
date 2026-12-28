// SPDX-License-Identifier: GPL-3.0-or-later
package local.courrier.android

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.compose.setContent
import androidx.appcompat.widget.SearchView
import androidx.appcompat.widget.Toolbar
import androidx.compose.runtime.Composable
import androidx.core.view.get
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.RecyclerView
import app.k9mail.feature.account.server.certificate.domain.ServerCertificateDomainContract.ServerCertificateErrorRepository
import app.k9mail.feature.account.server.certificate.domain.entity.ServerCertificateError
import app.k9mail.feature.account.server.certificate.ui.ServerCertificateErrorScreen
import app.k9mail.feature.launcher.FeatureLauncherTarget
import app.k9mail.feature.onboarding.permissions.ui.PermissionsScreen
import app.k9mail.legacy.message.controller.MessageReference
import com.fsck.k9.activity.ChooseIdentity
import com.fsck.k9.activity.EditIdentity
import com.fsck.k9.activity.MessageCompose
import com.fsck.k9.activity.MessageHomeActivity
import com.fsck.k9.controller.MessagingController
import com.fsck.k9.ui.R
import com.fsck.k9.ui.messagesource.MessageSourceActivity
import com.fsck.k9.ui.messageview.MessageTopView
import com.fsck.k9.ui.push.PushInfoActivity
import java.io.ByteArrayInputStream
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import net.thunderbird.core.common.mail.Flag
import net.thunderbird.feature.navigation.changelog.api.ChangeLogMode
import net.thunderbird.feature.search.legacy.LocalMessageSearch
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
        val empty = LocalMessageSearch().apply {
            addAccountId(account)
            addAllowedFolder(folder("trash"))
        }
        open<MessageHomeActivity>(MessageHomeActivity.intentDisplaySearch(context, empty, noThreading = false, newTask = false, clearTop = false))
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
        addAccount("work@example.org", "Work, with quite a long account name")
        drawer("drawer_unified")
        opened.last().get().let { it as Activity }.tap(200, 40)
        shoot("drawer_accounts")
        shoot("drawer_accounts")
    }

    private fun drawer(name: String) = home().also {
        it.findViewById<DrawerLayout>(R.id.navigation_drawer_layout).open()
        // The panel is laid out by the first drawing and filled by the second.
        shoot(name)
        shoot(name)
    }

    @Test
    fun nestedFolders() {
        drawer("drawer_nested").tap(296, 528)
        shoot("drawer_nested")
        shoot("drawer_nested")
    }

    @Test
    fun attachments() {
        receive("plan")
        val mail = readBody("plan")
        shoot("message_files")
        mail.findViewById<View>(R.id.attachment_summary_container).performClick()
        shoot("message_files_sheet")
        shoot("message_files_sheet")
    }

    /** Opens [uid] with room for its page, whose text cannot be drawn here. */
    private fun readBody(uid: String) = read(uid).also {
        for (wait in 1..20) if (it.findViewById<View>(R.id.message_content) == null) settle()
        it.findViewById<View>(R.id.message_content).minimumHeight = (PAGE_HEIGHT * it.resources.displayMetrics.density).toInt()
        settle()
    }

    @Test
    fun ownMails() {
        receive("plan")
        receive("lunch")
        home().list.scrollToPosition(8)
        shoot("list_own")
    }

    @Test
    fun chooseIdentity() {
        open<ChooseIdentity>(Intent(context, ChooseIdentity::class.java).putExtra(ChooseIdentity.EXTRA_ACCOUNT, account.toString()))
        shoot("identity_choose")
    }

    @Test
    fun identityOfMail() {
        addAccount("work@example.org", "Work")
        compose(MessageCompose.ACTION_COMPOSE).findViewById<View>(R.id.identity).performClick()
        shoot("compose_identity")
    }

    @Test
    fun source() {
        open<MessageSourceActivity>(MessageSourceActivity.createLaunchIntent(context, MessageReference(account, folder("inbox"), "01-intro")))
        shoot("message_source")
    }

    @Test
    fun welcome() {
        launcher(FeatureLauncherTarget.Onboarding)
        shoot("welcome")
    }

    @Test
    fun permissions() {
        setup("setup_permissions") { PermissionsScreen(onNext = {}) }
    }

    @Test
    fun certificate() {
        koin.get<ServerCertificateErrorRepository>().setCertificateError(
            ServerCertificateError("mail.example.com", 993, listOf(certificate)),
        )
        val screen = setup("setup_certificate") { ServerCertificateErrorScreen(onServerCertificateAcceptClick = {}, onBack = {}) }
        // Its second button, at the end of the screen
        val height = screen.window.decorView.height / screen.resources.displayMetrics.density
        screen.tap(200, (height - 36).toInt())
        shoot("setup_certificate_more")
    }

    private val certificate by lazy {
        javaClass.getResourceAsStream("/certificate.pem")!!.use {
            CertificateFactory.getInstance("X.509").generateCertificate(it) as X509Certificate
        }
    }

    private fun setup(name: String, screen: @Composable () -> Unit) = open<PushInfoActivity>().also {
        it.setContent { CourrierTheme { screen() } }
        shoot(name)
    }

    @Test
    fun changelog() {
        launcher(FeatureLauncherTarget.Changelog(ChangeLogMode.CHANGE_LOG))
        shoot("changelog")
    }

    @Test
    fun listError() = state("list_error", R.layout.message_list_error)

    @Test
    fun noMessage() = state("message_none", R.layout.empty_message_view)

    private fun state(name: String, layout: Int) {
        open<PushInfoActivity>().apply {
            setContentView(layout)
            findViewById<TextView>(R.id.message_list_error_message)?.setText(R.string.message_list_error_folder_not_found)
        }
        shoot(name)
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
        body.findViewById<ImageView>(R.id.crypto_error_icon)?.setImageResource(R.drawable.status_lock_error)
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
        // Pictures of people come after the first drawing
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
        home().findViewById<DrawerLayout>(R.id.navigation_drawer_layout).open()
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
        home().findViewById<DrawerLayout>(R.id.navigation_drawer_layout).open()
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
        private const val PAGE_HEIGHT = 200

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "dark={0} corner={1}")
        fun looks() = LOOKS
    }
}
