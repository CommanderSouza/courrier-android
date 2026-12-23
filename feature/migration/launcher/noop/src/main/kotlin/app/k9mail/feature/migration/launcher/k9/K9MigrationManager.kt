package app.k9mail.feature.migration.launcher.k9

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.result.contract.ActivityResultContract
import app.k9mail.feature.migration.launcher.api.MigrationManager

/** Courrier has no QR code import: the scanner and its camera permission are left out. */
class K9MigrationManager : MigrationManager {
    override fun isFeatureIncluded(): Boolean = false

    override fun getQrCodeActivityResultContract(): ActivityResultContract<Unit, Uri?> = NoQrCodeContract

    private object NoQrCodeContract : ActivityResultContract<Unit, Uri?>() {
        override fun createIntent(context: Context, input: Unit): Intent = error("No QR code scanner")

        override fun parseResult(resultCode: Int, intent: Intent?): Uri? = null
    }
}
