// SPDX-License-Identifier: GPL-3.0-or-later
package local.courrier.android

import android.content.Intent
import androidx.drawerlayout.widget.DrawerLayout
import androidx.navigation.findNavController
import androidx.recyclerview.widget.RecyclerView
import app.k9mail.feature.launcher.FeatureLauncherTarget
import com.fsck.k9.activity.MessageCompose
import com.fsck.k9.ui.choosefolder.ChooseFolderActivity
import com.fsck.k9.ui.managefolders.ManageFoldersActivity
import com.fsck.k9.ui.settings.SettingsActivity
import com.fsck.k9.ui.settings.account.AccountSettingsActivity
import com.fsck.k9.ui.settings.general.GeneralSettingsActivity
import com.fsck.k9.ui.settings.general.GeneralSettingsFragment
import org.junit.Test
import org.robolectric.ParameterizedRobolectricTestRunner

/** The screens and the settings as they open. */
class ScreensTest(dark: Boolean, corner: Int) : AppTest(dark, corner) {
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
        fun looks() = AppTest.LOOKS
    }
}
