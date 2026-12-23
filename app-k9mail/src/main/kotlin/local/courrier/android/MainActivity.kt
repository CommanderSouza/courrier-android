// SPDX-License-Identifier: GPL-3.0-or-later
package local.courrier.android

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import app.k9mail.legacy.message.controller.MessageReference
import com.fsck.k9.activity.MessageHomeActivity
import com.fsck.k9.activity.compose.MessageActions

/**
 * Where Escale sends the user: `local.courrier.action.OPEN` with the extra `id` (a mail's id from
 * the `recent` or `search` answer), `local.courrier.action.COMPOSE` for a new mail, or the app itself.
 */
class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        when (intent?.action) {
            ACTION_OPEN -> {
                val reference = MessageReference.parse(intent.getStringExtra(EXTRA_ID))
                if (reference == null) {
                    MessageHomeActivity.launch(this)
                } else {
                    startActivity(
                        MessageHomeActivity.actionDisplayMessageIntent(this, reference)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    )
                }
            }
            ACTION_COMPOSE -> MessageActions.actionCompose(this)
            else -> MessageHomeActivity.launch(this)
        }
        finish()
    }

    companion object {
        const val ACTION_OPEN = "local.courrier.action.OPEN"
        const val ACTION_COMPOSE = "local.courrier.action.COMPOSE"
        const val EXTRA_ID = "id"
    }
}
