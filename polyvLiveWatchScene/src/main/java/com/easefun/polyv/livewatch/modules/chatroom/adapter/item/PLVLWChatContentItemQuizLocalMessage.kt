package com.easefun.polyv.livewatch.modules.chatroom.adapter.item

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import com.easefun.polyv.livecommon.ui.widget.itemview.PLVBaseViewData
import com.easefun.polyv.livewatch.R
import com.plv.livescenes.chatroom.PLVQuestionMessage
import com.plv.socket.user.PLVSocketUserConstant

/**
 * @author Hoshiiro
 */
internal class PLVLWChatContentItemQuizLocalMessage(
    parent: ViewGroup,
    private val chatItemActionCallback: ChatItemActionCallback
) : PLVLWChatContentItem(
    LayoutInflater.from(parent.context).inflate(R.layout.plvlw_chat_content_item_quiz_message, parent, false)
) {
    private val chatContentSpeakMessageTv by lazy { findViewById<TextView>(R.id.plvlw_chat_content_speak_message_tv) }
    private val chatContentImageIv by lazy { findViewById<ImageView>(R.id.plvlw_chat_content_image_iv) }

    override fun bind(viewData: PLVBaseViewData<out Any>) {
        val data = viewData.data as? PLVQuestionMessage ?: return
        chatContentImageIv.visibility = View.GONE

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

        itemView.setOnLongClickListener {
            chatItemActionCallback.onLongPressedMessage(it, viewData, speakMessageParsed.toString(), false)
            true
        }
    }

}