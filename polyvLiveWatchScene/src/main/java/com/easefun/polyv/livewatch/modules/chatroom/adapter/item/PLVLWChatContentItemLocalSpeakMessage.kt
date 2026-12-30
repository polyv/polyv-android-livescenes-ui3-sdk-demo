package com.easefun.polyv.livewatch.modules.chatroom.adapter.item

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.easefun.polyv.livecommon.ui.widget.itemview.PLVBaseViewData
import com.easefun.polyv.livewatch.R
import com.plv.livescenes.chatroom.PLVLocalMessage
import com.plv.socket.user.PLVSocketUserConstant

/**
 * @author Hoshiiro
 */
internal class PLVLWChatContentItemLocalSpeakMessage(
    parent: ViewGroup,
    private val chatItemActionCallback: ChatItemActionCallback
) : PLVLWChatContentItem(
    LayoutInflater.from(parent.context).inflate(R.layout.plvlw_chat_content_item_speak_message, parent, false)
) {
    private val chatContentItemQuoteMessage by lazy { findViewById<PLVLWChatContentQuoteMessageLayout>(R.id.plvlw_chat_content_item_quote_message) }
    private val chatContentItemQuoteMessageDivider by lazy { findViewById<View>(R.id.plvlw_chat_content_item_quote_message_divider) }
    private val chatContentSpeakMessageTv by lazy { findViewById<TextView>(R.id.plvlw_chat_content_speak_message_tv) }

    override fun bind(viewData: PLVBaseViewData<out Any>) {
        val data = viewData.data as? PLVLocalMessage ?: return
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
            data.socketLoginVO?.avatarUrl,
            data.socketLoginVO?.actor,
            data.socketLoginVO?.userType ?: PLVSocketUserConstant.USERTYPE_STUDENT,
            data.socketLoginVO?.nickName ?: "",
            speakMessageParsed,
            onAvatarLoadFinished = { chatContentSpeakMessageTv.requestLayout() }
        )

        itemView.setOnLongClickListener { view ->
            chatItemActionCallback.onLongPressedMessage(view, viewData, speakMessageParsed.toString(), true)
            true
        }
    }

}