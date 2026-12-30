package com.easefun.polyv.livewatch.modules.chatroom.adapter.item

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import com.easefun.polyv.livecommon.module.utils.imageloader.PLVImageLoader
import com.easefun.polyv.livecommon.module.utils.imageloader.PLVUrlTag
import com.easefun.polyv.livecommon.ui.widget.itemview.PLVBaseViewData
import com.easefun.polyv.livewatch.R
import com.plv.business.model.chat.PLVAnswerVO
import com.plv.foundationsdk.utils.PLVGsonUtil
import com.plv.socket.event.chat.PLVTAnswerEvent
import com.plv.socket.user.PLVSocketUserConstant

/**
 * @author Hoshiiro
 */
internal class PLVLWChatContentItemQuizMessage(
    parent: ViewGroup,
    private val chatItemActionCallback: ChatItemActionCallback
) : PLVLWChatContentItem(
    LayoutInflater.from(parent.context).inflate(R.layout.plvlw_chat_content_item_quiz_message, parent, false)
) {
    private val chatContentSpeakMessageTv by lazy { findViewById<TextView>(R.id.plvlw_chat_content_speak_message_tv) }
    private val chatContentImageIv by lazy { findViewById<ImageView>(R.id.plvlw_chat_content_image_iv) }

    override fun bind(viewData: PLVBaseViewData<out Any>) {
        val data = viewData.data as? PLVTAnswerEvent ?: return
        if (data.isImgEvent) {
            chatContentSpeakMessageTv.text = buildChatContentSpannableString(
                itemView.context,
                data.user?.pic,
                data.user?.actor,
                data.user?.userType ?: PLVSocketUserConstant.USERTYPE_STUDENT,
                data.user?.nick ?: "",
                " ",
                onAvatarLoadFinished = { chatContentSpeakMessageTv.requestLayout() }
            )
            chatContentImageIv.visibility = View.VISIBLE
            val message = data.objects?.getOrNull(0)?.toString() ?: return
            val imageVO = PLVGsonUtil.fromJson(PLVAnswerVO::class.java, message)
            if (imageVO != null) {
                chatContentImageIv.fitImageSize(imageVO.width, imageVO.height)
                PLVImageLoader.getInstance().loadImage(imageVO.url, chatContentImageIv)
                data.obj2 = PLVUrlTag(imageVO.url)
            }
        } else {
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
            chatContentImageIv.visibility = View.GONE
        }

        chatContentImageIv.setOnClickListener {
            chatItemActionCallback.onClickImage(viewData)
        }
        itemView.setOnLongClickListener {
            val showCopyContent = data.objects?.getOrNull(0)?.toString()?.takeIf { !data.isImgEvent }
            chatItemActionCallback.onLongPressedMessage(it, viewData, showCopyContent, false)
            true
        }
    }

}