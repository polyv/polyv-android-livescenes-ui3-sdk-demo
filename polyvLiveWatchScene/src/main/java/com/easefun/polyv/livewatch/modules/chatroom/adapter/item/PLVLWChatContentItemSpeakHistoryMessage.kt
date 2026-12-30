package com.easefun.polyv.livewatch.modules.chatroom.adapter.item

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import com.easefun.polyv.livecommon.ui.widget.PLVCopyBoardPopupWindow
import com.easefun.polyv.livecommon.ui.widget.itemview.PLVBaseViewData
import com.easefun.polyv.livewatch.R
import com.easefun.polyv.livewatch.scenes.coroutineScope
import com.plv.socket.event.history.PLVSpeakHistoryEvent
import com.plv.socket.user.PLVSocketUserConstant
import kotlinx.coroutines.launch

/**
 * @author Hoshiiro
 */
internal class PLVLWChatContentItemSpeakHistoryMessage(
    parent: ViewGroup,
    private val chatItemActionCallback: ChatItemActionCallback
) : PLVLWChatContentItem(
    LayoutInflater.from(parent.context).inflate(R.layout.plvlw_chat_content_item_speak_message, parent, false)
) {
    private val chatContentItemQuoteMessage by lazy { findViewById<PLVLWChatContentQuoteMessageLayout>(R.id.plvlw_chat_content_item_quote_message) }
    private val chatContentItemQuoteMessageDivider by lazy { findViewById<View>(R.id.plvlw_chat_content_item_quote_message_divider) }
    private val chatContentSpeakMessageTv by lazy { findViewById<TextView>(R.id.plvlw_chat_content_speak_message_tv) }
    private val chatContentSpeakMessageOverLengthLayout by lazy { findViewById<LinearLayout>(R.id.plvlw_chat_content_speak_message_over_length_layout) }
    private val chatContentSpeakMessageOverLengthCopyTv by lazy { findViewById<TextView>(R.id.plvlw_chat_content_speak_message_over_length_copy_tv) }
    private val chatContentSpeakMessageOverLengthMoreTv by lazy { findViewById<TextView>(R.id.plvlw_chat_content_speak_message_over_length_more_tv) }

    override fun bind(viewData: PLVBaseViewData<out Any>) {
        val data = viewData.data as? PLVSpeakHistoryEvent ?: return
        val quote = data.quote
        if (quote != null) {
            chatContentItemQuoteMessage.bind(quote)
            chatContentItemQuoteMessage.visibility = View.VISIBLE
            chatContentItemQuoteMessageDivider.visibility = View.VISIBLE
        } else {
            chatContentItemQuoteMessage.visibility = View.GONE
            chatContentItemQuoteMessageDivider.visibility = View.GONE
        }
        val speakMessageParsed = data.objects?.getOrNull(0) as? CharSequence ?: return
        chatContentSpeakMessageTv.text = buildChatContentSpannableString(
            itemView.context,
            data.user?.pic,
            data.user?.actor,
            data.user?.userType ?: PLVSocketUserConstant.USERTYPE_STUDENT,
            data.user?.nick ?: "",
            speakMessageParsed,
            onAvatarLoadFinished = { chatContentSpeakMessageTv.requestLayout() }
        )
        if (data.isOverLength) {
            chatContentSpeakMessageTv.maxLines = 5
            chatContentSpeakMessageOverLengthLayout.visibility = View.VISIBLE
        } else {
            chatContentSpeakMessageTv.maxLines = Int.MAX_VALUE
            chatContentSpeakMessageOverLengthLayout.visibility = View.GONE
        }

        itemView.setOnLongClickListener { view ->
            chatItemActionCallback.onLongPressedMessage(view, viewData, speakMessageParsed.toString(), true)
            true
        }
        chatContentSpeakMessageOverLengthCopyTv.setOnClickListener {
            itemView.context.coroutineScope.launch {
                PLVCopyBoardPopupWindow.copy(itemView.context, data.overLengthFullMessage?.get() ?: "")
            }
        }
        chatContentSpeakMessageOverLengthMoreTv.setOnClickListener {
            chatItemActionCallback.onClickOverLengthShowFullMessage(viewData)
        }
    }

}