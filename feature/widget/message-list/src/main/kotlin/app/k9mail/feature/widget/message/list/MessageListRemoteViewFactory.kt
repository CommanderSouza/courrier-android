package app.k9mail.feature.widget.message.list

import android.content.Context
import android.graphics.Typeface
import android.text.SpannableString
import android.text.style.StyleSpan
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import android.widget.RemoteViewsService.RemoteViewsFactory
import com.fsck.k9.CoreResourceProvider
import com.fsck.k9.activity.MessageHomeActivity
import local.escale.theme.EscaleWidget
import net.thunderbird.core.android.account.SortType
import net.thunderbird.core.preference.GeneralSettingsManager
import net.thunderbird.core.ui.theme.api.ThemeProvider
import net.thunderbird.feature.search.legacy.LocalMessageSearch
import net.thunderbird.feature.search.legacy.SearchAccount
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import com.google.android.material.R as MaterialR

@Suppress("TooManyFunctions")
internal class MessageListRemoteViewFactory(private val context: Context) : RemoteViewsFactory, KoinComponent {
    private val messageListLoader: MessageListLoader by inject()
    private val coreResourceProvider: CoreResourceProvider by inject()
    private val generalSettingsManager: GeneralSettingsManager by inject()
    private val themeProvider: ThemeProvider by inject()

    private lateinit var unifiedInboxFolders: LocalMessageSearch

    private var messageListItems = emptyList<MessageListItem>()
    private var senderAboveSubject = false
    private var look = EscaleWidget(context, themeProvider)

    override fun onCreate() {
        unifiedInboxFolders = SearchAccount.createUnifiedInboxSearch(
            title = coreResourceProvider.searchUnifiedFoldersTitle(),
            detail = coreResourceProvider.searchUnifiedFoldersDetail(),
        ).relatedSearch

        senderAboveSubject = generalSettingsManager.getConfig().display.inboxSettings.isMessageListSenderAboveSubject
    }

    override fun onDataSetChanged() {
        look = EscaleWidget(context, themeProvider)
        loadMessageList()
    }

    private fun loadMessageList() {
        // TODO: Use same sort order that is used for the Unified Inbox inside the app
        val messageListConfig = MessageListConfig(
            search = unifiedInboxFolders,
            showingThreadedList = generalSettingsManager.getConfig()
                .display
                .inboxSettings
                .isThreadedViewEnabled,
            sortType = SortType.SORT_DATE,
            sortAscending = false,
            sortDateAscending = false,
        )

        messageListItems = messageListLoader.getMessageList(messageListConfig)
    }

    override fun onDestroy() = Unit

    override fun getCount(): Int = messageListItems.size

    override fun getViewAt(position: Int): RemoteViews {
        val remoteView = RemoteViews(context.packageName, R.layout.message_list_widget_list_item)

        val item = messageListItems[position]

        val displayName = if (item.isRead) item.displayName else bold(item.displayName)
        val subject = if (item.isRead) item.subject else bold(item.subject)

        if (senderAboveSubject) {
            remoteView.setTextViewText(R.id.sender, displayName)
            remoteView.setTextViewText(R.id.mail_subject, subject)
        } else {
            remoteView.setTextViewText(R.id.sender, subject)
            remoteView.setTextViewText(R.id.mail_subject, displayName)
        }

        remoteView.setTextViewText(R.id.mail_date, item.displayDate)
        remoteView.setTextViewText(R.id.mail_preview, item.preview)
        remoteView.setViewVisibility(R.id.mail_preview, if (item.preview.isBlank()) View.GONE else View.VISIBLE)

        if (item.threadCount > 1) {
            remoteView.setTextViewText(R.id.thread_count, item.threadCount.toString())
            remoteView.setInt(R.id.thread_count, "setVisibility", View.VISIBLE)
        } else {
            remoteView.setInt(R.id.thread_count, "setVisibility", View.GONE)
        }

        draw(remoteView, item)

        if (item.hasAttachments) {
            remoteView.setInt(R.id.attachment, "setVisibility", View.VISIBLE)
        } else {
            remoteView.setInt(R.id.attachment, "setVisibility", View.GONE)
        }

        val intent = MessageHomeActivity.actionDisplayMessageTemplateFillIntent(item.messageReference)
        remoteView.setOnClickFillInIntent(R.id.mail_list_item, intent)

        remoteView.setInt(R.id.chip, "setBackgroundColor", item.accountColor)

        return remoteView
    }

    override fun getLoadingView(): RemoteViews {
        return RemoteViews(context.packageName, R.layout.message_list_widget_list_item_loading).apply {
            // Set the text here instead of in the layout so the app language override is used
            setTextViewText(R.id.loadingText, context.getString(R.string.message_list_widget_list_item_loading))
        }
    }

    override fun getViewTypeCount(): Int = 2

    override fun getItemId(position: Int): Long = messageListItems[position].uniqueId

    override fun hasStableIds(): Boolean = true

    private fun bold(text: String): CharSequence {
        return SpannableString(text).apply {
            setSpan(StyleSpan(Typeface.BOLD), 0, text.length, 0)
        }
    }

    private fun draw(row: RemoteViews, item: MessageListItem) = with(look) {
        background(row, R.id.mail_list_item, MaterialR.attr.colorSurfaceBright)
        corners(row, R.id.mail_list_item, MaterialR.attr.shapeCornerSizeExtraSmall)
        text(row, R.id.sender, MaterialR.attr.colorOnSurface)
        text(row, R.id.mail_subject, MaterialR.attr.colorOnSurface)
        text(row, R.id.mail_preview, MaterialR.attr.colorOnSurfaceVariant)
        val dateColor = if (item.isRead) MaterialR.attr.colorOnSurfaceVariant else android.R.attr.colorPrimary
        text(row, R.id.mail_date, dateColor)
        icon(row, R.id.attachment, MaterialR.attr.colorOnSurfaceVariant)
        background(row, R.id.thread_count, MaterialR.attr.colorSurfaceContainerHighest)
        text(row, R.id.thread_count, MaterialR.attr.colorOnSurfaceVariant)
        corners(row, R.id.thread_count, MaterialR.attr.shapeCornerSizeExtraSmall)
        row.setViewOutlinePreferredRadius(R.id.chip, CHIP_RADIUS, TypedValue.COMPLEX_UNIT_DIP)
    }

    private companion object {
        const val CHIP_RADIUS = 4f
    }
}
