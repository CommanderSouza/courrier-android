// SPDX-License-Identifier: GPL-3.0-or-later
package local.courrier.android

import android.content.Context
import android.os.Bundle
import android.util.Log
import app.k9mail.legacy.mailstore.MessageListRepository
import app.k9mail.legacy.mailstore.MessageMapper
import app.k9mail.legacy.message.controller.MessageCountsProvider
import app.k9mail.legacy.message.controller.MessageReference
import com.fsck.k9.helper.MessageHelper
import local.escale.integration.EscaleProvider
import net.thunderbird.core.android.account.LegacyAccount
import net.thunderbird.core.android.account.LegacyAccountManager
import net.thunderbird.feature.search.legacy.SearchAccount
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * What Courrier shares with Escale, the launcher (Escale's docs/integrations.md):
 *
 * - `recent` (`limit`): mail of the unified inbox, unread first, then newest first; and `unread`, how
 *   many unread there are in it.
 * - `search` (the words; `limit`): mail whose senders, recipients, subject or preview hold every word,
 *   newest first, in any folder.
 *
 * Both answer `ids` (to open the mail with `local.courrier.action.OPEN`), `accounts`, `colors` (the
 * account's colour), `senders`, `subjects`, `previews`, `times` (ms) and `unreadFlags`. `ready` is
 * false until an account is set up.
 */
class ShareWithEscale : EscaleProvider(), KoinComponent {
    private val accountManager: LegacyAccountManager by inject()
    private val messageListRepository: MessageListRepository by inject()
    private val messageHelper: MessageHelper by inject()
    private val messageCountsProvider: MessageCountsProvider by inject()

    override fun answer(context: Context, method: String, arg: String?, extras: Bundle?): Bundle? {
        val limit = (extras?.getInt("limit", DEFAULT_LIMIT) ?: DEFAULT_LIMIT).coerceIn(1, MAX_LIMIT)
        val accounts = accountManager.findAll()
        if (method != "recent" && method != "search") return null
        if (accounts.isEmpty()) return Bundle().apply { putBoolean("ready", false) }
        return when (method) {
            "recent" -> bundle(recent(accounts, limit)).apply { putInt("unread", unread()) }
            else -> bundle(search(accounts, arg.orEmpty(), limit))
        }
    }

    private fun recent(accounts: List<LegacyAccount>, limit: Int): List<Mail> =
        accounts.flatMap { load(it, "folders.integrate = 1", emptyArray(), "messages.read ASC, messages.date DESC", limit) }
            .sortedWith(compareBy<Mail> { !it.unread }.thenByDescending { it.time })
            .take(limit)

    private fun search(accounts: List<LegacyAccount>, query: String, limit: Int): List<Mail> {
        val words = query.split(Regex("\\s+")).filter { it.isNotEmpty() }.take(MAX_WORDS)
        if (words.isEmpty()) return emptyList()
        val selection = words.joinToString(" AND ") { "(${FIELDS.joinToString(" OR ") { "$it LIKE ? ESCAPE '\\'" }})" }
        val args = words.flatMap { word ->
            val pattern = "%" + word.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%"
            List(FIELDS.size) { pattern }
        }.toTypedArray()
        return accounts.flatMap { load(it, selection, args, "messages.date DESC", limit) }
            .sortedByDescending { it.time }
            .take(limit)
    }

    @Suppress("TooGenericExceptionCaught")
    private fun load(account: LegacyAccount, selection: String, args: Array<String>, order: String, limit: Int): List<Mail> =
        try {
            val mapper = MessageMapper { message ->
                val from = message.fromAddresses.firstOrNull()
                Mail(
                    id = MessageReference(account.id, message.folderId, message.messageServerId).toIdentityString(),
                    account = account.profile.name.ifBlank { account.email },
                    color = account.profile.color,
                    sender = messageHelper.getSenderDisplayName(from).toString(),
                    subject = message.subject.orEmpty(),
                    preview = if (message.preview.isPreviewTextAvailable) message.preview.previewText else "",
                    time = message.messageDate,
                    unread = !message.isRead,
                )
            }
            // The list query ends with its order, so the limit can follow it.
            messageListRepository.getMessages(account.id, selection, args, "$order LIMIT $limit", mapper)
        } catch (e: Exception) {
            Log.w(TAG, "Could not read the mail of an account", e)
            emptyList()
        }

    private fun unread(): Int = try {
        messageCountsProvider.getMessageCounts(SearchAccount.createUnifiedInboxSearch("", "")).unread
    } catch (e: Exception) {
        Log.w(TAG, "Could not count unread mail", e)
        0
    }

    private fun bundle(mails: List<Mail>) = Bundle().apply {
        putBoolean("ready", true)
        putStringArray("ids", mails.map { it.id }.toTypedArray())
        putStringArray("accounts", mails.map { it.account }.toTypedArray())
        putIntArray("colors", mails.map { it.color }.toIntArray())
        putStringArray("senders", mails.map { it.sender }.toTypedArray())
        putStringArray("subjects", mails.map { it.subject }.toTypedArray())
        putStringArray("previews", mails.map { it.preview }.toTypedArray())
        putLongArray("times", mails.map { it.time }.toLongArray())
        putBooleanArray("unreadFlags", mails.map { it.unread }.toBooleanArray())
    }

    private data class Mail(
        val id: String,
        val account: String,
        val color: Int,
        val sender: String,
        val subject: String,
        val preview: String,
        val time: Long,
        val unread: Boolean,
    )

    companion object {
        private const val TAG = "ShareWithEscale"
        private const val DEFAULT_LIMIT = 5
        private const val MAX_LIMIT = 50
        private const val MAX_WORDS = 8
        private val FIELDS = listOf("sender_list", "to_list", "cc_list", "subject", "preview")

        /** Tells Escale whenever a message list changes, so it asks again. */
        fun start(context: Context, messageListRepository: MessageListRepository) {
            val app = context.applicationContext
            messageListRepository.addListener { EscaleProvider.changed(app) }
        }
    }
}
