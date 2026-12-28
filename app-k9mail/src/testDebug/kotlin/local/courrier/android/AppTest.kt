// SPDX-License-Identifier: GPL-3.0-or-later
package local.courrier.android

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Looper
import android.os.SystemClock
import android.view.MotionEvent
import androidx.compose.runtime.snapshots.Snapshot
import androidx.test.core.app.ApplicationProvider
import app.k9mail.autodiscovery.demo.DemoServerSettings
import app.k9mail.feature.account.common.domain.entity.Account
import app.k9mail.feature.account.common.domain.entity.AccountOptions
import app.k9mail.feature.account.setup.AccountSetupExternalContract
import app.k9mail.feature.launcher.FeatureLauncherActivity
import app.k9mail.feature.launcher.FeatureLauncherTarget
import app.k9mail.legacy.mailstore.MessageStoreManager
import app.k9mail.legacy.message.controller.MessageReference
import com.fsck.k9.K9
import com.fsck.k9.activity.MessageHomeActivity
import com.fsck.k9.controller.MessagingController
import com.fsck.k9.mail.MessageDownloadState
import com.fsck.k9.mail.internet.MimeMessage
import com.fsck.k9.mailstore.LocalStoreProvider
import com.fsck.k9.mailstore.SaveMessageDataCreator
import com.fsck.k9.provider.AttachmentProvider
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
import java.time.Duration
import kotlinx.coroutines.runBlocking
import net.thunderbird.app.common.feature.account.AccountRemover
import net.thunderbird.core.android.account.LegacyAccountManager
import net.thunderbird.feature.account.AccountId
import net.thunderbird.feature.account.AccountIdFactory
import org.junit.After
import org.junit.Before
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.Robolectric
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.android.controller.ActivityController
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The whole app with K-9's demo mailbox, drawn on the JVM in light and dark and with Escale's square and round corners.
 * `gradle :app-k9mail:recordRoborazziDebug` redraws src/test/screenshots. A WebView stays empty here.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w400dp-h800dp-xhdpi", shadows = [NoWebViewFeatures::class])
@OptIn(ExperimentalRoborazziApi::class)
abstract class AppTest(private val dark: Boolean, private val corner: Int) {
    protected val context: Context get() = ApplicationProvider.getApplicationContext()
    protected val koin get() = GlobalContext.get()
    protected lateinit var account: AccountId

    protected val opened = mutableListOf<ActivityController<*>>()

    @Before
    fun setUp() {
        if (dark) RuntimeEnvironment.setQualifiers("+night")
        SampleLook.use(context, corner)
        // Known once Android has started the provider, which happens late here
        AttachmentProvider.CONTENT_URI = Uri.parse("content://${context.packageName}.attachmentprovider")
        // From the test before
        koin.get<LegacyAccountManager>().findAll().forEach { koin.get<AccountRemover>().removeAccount(it.id) }
        K9.setDatabasesUpToDate(false)
        account = addAccount("ana@example.com", "Personal")
        for (folder in listOf("inbox", "turing")) {
            koin.get<MessagingController>().synchronizeMailboxBlocking(account, folder)
        }
        settle()
    }

    protected fun addAccount(email: String, name: String): AccountId {
        val id = AccountIdFactory.create()
        val made = runBlocking {
            koin.get<AccountSetupExternalContract.AccountCreator>().createAccount(
                Account(
                    id, email, DemoServerSettings.serverSettings, DemoServerSettings.serverSettings, null, null,
                    AccountOptions(name, "Ana", "Ana", checkFrequencyInMinutes = 60, messageDisplayCount = 100, showNotification = false),
                ),
            )
        }
        check(made is AccountSetupExternalContract.AccountCreator.AccountCreatorResult.Success) { made }
        return id
    }

    /** Puts the made-up mail [name] into the inbox. */
    protected fun receive(name: String) {
        val mail = javaClass.getResourceAsStream("/mails/$name.eml")!!.use { MimeMessage.parseMimeMessage(it, true) }
        val data = koin.get<SaveMessageDataCreator>().createSaveMessageData(mail, MessageDownloadState.FULL)
        koin.get<MessageStoreManager>().getMessageStore(account).saveRemoteMessage(folder("inbox"), name, data)
    }

    /** Each test starts the app anew. Koin is forgotten, not closed: K-9's log asks it for its level while it closes. */
    @After
    fun tearDown() {
        // Left open, they go on drawing with the resources of the next test
        opened.forEach { it.close() }
        settle(3)
        for (field in GlobalContext::class.java.declaredFields) {
            if (field.name.startsWith("_koin")) field.apply { isAccessible = true }.set(GlobalContext, null)
        }
    }

    protected fun folder(serverId: String): Long =
        koin.get<LocalStoreProvider>().getInstance(account).getFolder(serverId).apply { open() }.databaseId

    /** Lets the app load and draw. Compose hears of changed state only when told, as it does from its own test rule. */
    protected fun settle(times: Int = 30) = repeat(times) {
        Snapshot.sendApplyNotifications()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
        Thread.sleep(20)
    }

    protected inline fun <reified T : Activity> open(intent: Intent = Intent(context, T::class.java)): T =
        Robolectric.buildActivity(T::class.java, intent).also { opened += it }.setup().get().also { settle() }

    protected fun shoot(file: String) {
        settle()
        captureScreenRoboImage("src/test/screenshots/${file}_${if (dark) "dark" else "light"}_r$corner.png")
    }

    protected fun launcher(target: FeatureLauncherTarget) = open<FeatureLauncherActivity>(FeatureLauncherActivity.getIntent(context, target))

    protected fun home() = open<MessageHomeActivity>()

    protected fun message(uid: String) =
        open<MessageHomeActivity>(MessageHomeActivity.actionDisplayMessageIntent(context, MessageReference(account, folder("inbox"), uid)))

    /** Touches the app at [x], [y] in dp, for what Compose draws. */
    protected fun Activity.tap(x: Int, y: Int) {
        val at = resources.displayMetrics.density.let { it * x to it * y }
        for (action in listOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP)) touch(action, at.first, at.second)
        settle()
    }

    protected fun Activity.touch(action: Int, x: Float, y: Float) {
        val now = SystemClock.uptimeMillis()
        val event = MotionEvent.obtain(now, now, action, x, y, 0)
        window.decorView.dispatchTouchEvent(event)
        event.recycle()
        settle(1)
    }

    companion object {
        /** Dark or not, and Escale's roundness. */
        val LOOKS = listOf(arrayOf<Any>(false, 0), arrayOf<Any>(true, 0), arrayOf<Any>(false, 24), arrayOf<Any>(true, 24))
    }
}
