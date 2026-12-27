// SPDX-License-Identifier: GPL-3.0-or-later
package local.courrier.android

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Looper
import androidx.compose.runtime.snapshots.Snapshot
import androidx.drawerlayout.widget.DrawerLayout
import androidx.navigation.findNavController
import androidx.recyclerview.widget.RecyclerView
import androidx.test.core.app.ApplicationProvider
import app.k9mail.autodiscovery.demo.DemoServerSettings
import app.k9mail.feature.account.common.domain.entity.Account
import app.k9mail.feature.account.common.domain.entity.AccountOptions
import app.k9mail.feature.account.setup.AccountSetupExternalContract
import app.k9mail.feature.launcher.FeatureLauncherActivity
import app.k9mail.feature.launcher.FeatureLauncherTarget
import app.k9mail.legacy.message.controller.MessageReference
import com.fsck.k9.K9
import com.fsck.k9.activity.MessageCompose
import com.fsck.k9.activity.MessageHomeActivity
import com.fsck.k9.controller.MessagingController
import com.fsck.k9.mailstore.LocalStoreProvider
import com.fsck.k9.ui.choosefolder.ChooseFolderActivity
import com.fsck.k9.ui.managefolders.ManageFoldersActivity
import com.fsck.k9.ui.settings.SettingsActivity
import com.fsck.k9.ui.settings.account.AccountSettingsActivity
import com.fsck.k9.ui.settings.general.GeneralSettingsActivity
import com.fsck.k9.ui.settings.general.GeneralSettingsFragment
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
import org.junit.Test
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
class ScreensTest(private val dark: Boolean, private val corner: Int) {
    private val context: Context get() = ApplicationProvider.getApplicationContext()
    private val koin get() = GlobalContext.get()
    private lateinit var account: AccountId

    private val opened = mutableListOf<ActivityController<*>>()

    @Before
    fun setUp() {
        if (dark) RuntimeEnvironment.setQualifiers("+night")
        SampleLook.use(context, corner)
        // From the test before
        koin.get<LegacyAccountManager>().findAll().forEach { koin.get<AccountRemover>().removeAccount(it.id) }
        K9.setDatabasesUpToDate(false)
        account = AccountIdFactory.create()
        val made = runBlocking {
            koin.get<AccountSetupExternalContract.AccountCreator>().createAccount(
                Account(
                    account, "ana@example.com", DemoServerSettings.serverSettings, DemoServerSettings.serverSettings, null, null,
                    AccountOptions("Personal", "Ana", "Ana", checkFrequencyInMinutes = 60, messageDisplayCount = 100, showNotification = false),
                ),
            )
        }
        check(made is AccountSetupExternalContract.AccountCreator.AccountCreatorResult.Success) { made }
        for (folder in listOf("inbox", "turing")) {
            koin.get<MessagingController>().synchronizeMailboxBlocking(account, folder)
        }
        settle()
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

    private fun folder(serverId: String): Long =
        koin.get<LocalStoreProvider>().getInstance(account).getFolder(serverId).apply { open() }.databaseId

    /** Lets the app load and draw. Compose hears of changed state only when told, as it does from its own test rule. */
    private fun settle(times: Int = 30) = repeat(times) {
        Snapshot.sendApplyNotifications()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
        Thread.sleep(20)
    }

    private inline fun <reified T : Activity> open(intent: Intent = Intent(context, T::class.java)): T =
        Robolectric.buildActivity(T::class.java, intent).also { opened += it }.setup().get().also { settle() }

    private fun shoot(file: String) {
        settle()
        captureScreenRoboImage("src/test/screenshots/${file}_${if (dark) "dark" else "light"}_r$corner.png")
    }

    private fun launcher(target: FeatureLauncherTarget) = open<FeatureLauncherActivity>(FeatureLauncherActivity.getIntent(context, target))

    private fun home() = open<MessageHomeActivity>()

    private fun message(uid: String) =
        open<MessageHomeActivity>(MessageHomeActivity.actionDisplayMessageIntent(context, MessageReference(account, folder("inbox"), uid)))

    @Test
    fun list() {
        home()
        shoot("list")
    }

    @Test
    fun drawer() {
        home().findViewById<DrawerLayout>(com.fsck.k9.ui.R.id.navigation_drawer_layout).open()
        // The panel is laid out by the first drawing and filled by the second.
        shoot("drawer")
        shoot("drawer")
    }

    @Test
    fun message() {
        message("01-intro")
        shoot("message")
    }

    @Test
    fun compose() {
        open<MessageCompose>(Intent(context, MessageCompose::class.java).setAction(MessageCompose.ACTION_COMPOSE).putExtra(MessageCompose.EXTRA_ACCOUNT, account.toString()))
        shoot("compose")
    }

    @Test
    fun settings() {
        open<SettingsActivity>()
        shoot("settings")
    }

    @Test
    fun generalSettings() {
        open<GeneralSettingsActivity>()
        shoot("settings_general")
    }

    @Test
    fun accountSettings() {
        launcher(FeatureLauncherTarget.AccountSettings(account))
        shoot("settings_account")
    }

    @Test
    fun readingSettings() {
        launcher(FeatureLauncherTarget.AccountReadingMailSettings(account))
        shoot("settings_reading")
    }

    @Test
    fun accountSetup() {
        launcher(FeatureLauncherTarget.AccountSetup)
        shoot("setup")
    }

    @Test
    fun attachment() {
        message("06-inline-image-attachment")
        shoot("message_attachment")
    }

    @Test
    fun selection() {
        val list = home().findViewById<RecyclerView>(com.fsck.k9.ui.R.id.message_list)
        list.getChildAt(1).performLongClick()
        shoot("list_selection")
    }

    @Test
    fun displaySettings() = generalScreen("display_preferences")

    @Test
    fun interactionSettings() = generalScreen("interaction_preferences")

    private fun generalScreen(key: String) {
        val activity = open<GeneralSettingsActivity>()
        activity.supportFragmentManager.beginTransaction()
            .replace(com.fsck.k9.ui.R.id.generalSettingsContainer, GeneralSettingsFragment.create(key)).commit()
        shoot("settings_general_${key.substringBefore('_')}")
    }

    @Test
    fun notificationSettings() {
        open<AccountSettingsActivity>(
            Intent(context, AccountSettingsActivity::class.java).putExtra("accountUuid", account.toString()).putExtra("startScreen", "notifications"),
        )
        shoot("settings_account_notifications")
    }

    @Test
    fun folders() {
        open<ManageFoldersActivity>(Intent(context, ManageFoldersActivity::class.java).putExtra("account", account.toString()))
        shoot("folders")
    }

    @Test
    fun chooseFolder() {
        open<ChooseFolderActivity>(ChooseFolderActivity.buildLaunchIntent(context, ChooseFolderActivity.Action.MOVE, account, folder("inbox")))
        shoot("folders_choose")
    }

    @Test
    fun export() = settingsScreen("export", com.fsck.k9.ui.R.id.action_settingsListScreen_to_settingsExportScreen)

    @Test
    fun importSettings() = settingsScreen("import", com.fsck.k9.ui.R.id.action_settingsListScreen_to_settingsImportScreen)

    @Test
    fun about() = settingsScreen("about", com.fsck.k9.ui.R.id.action_settingsListScreen_to_aboutScreen)

    private fun settingsScreen(name: String, action: Int) {
        open<SettingsActivity>().findNavController(com.fsck.k9.ui.R.id.nav_host_fragment).navigate(action)
        shoot("settings_$name")
    }

    @Test
    fun incomingServer() {
        launcher(FeatureLauncherTarget.AccountEditIncomingSettings(account))
        shoot("server_incoming")
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "dark={0} corner={1}")
        fun looks() = listOf(arrayOf<Any>(false, 24), arrayOf<Any>(true, 0))
    }
}
