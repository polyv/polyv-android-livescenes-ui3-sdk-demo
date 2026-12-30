package com.easefun.polyv.livewatch.modules.chatroom.adapter.item

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import com.easefun.polyv.livecommon.module.utils.imageloader.PLVImageLoader
import com.easefun.polyv.livecommon.ui.widget.itemview.PLVBaseViewData
import com.easefun.polyv.livewatch.R
import com.plv.livescenes.playback.chat.PLVChatPlaybackData
import com.plv.socket.user.PLVSocketUserConstant

/**
 * @author Hoshiiro
 */
internal class PLVLWChatContentItemPlaybackImageMessage(
    parent: ViewGroup,
    private val chatItemActionCallback: ChatItemActionCallback
) : PLVLWChatContentItem(
    LayoutInflater.from(parent.context).inflate(R.layout.plvlw_chat_content_item_image_message, parent, false)
) {
    private val chatContentActorNickTv by lazy { findViewById<TextView>(R.id.plvlw_chat_content_actor_nick_tv) }
    private val chatContentImageIv by lazy { findViewById<ImageView>(R.id.plvlw_chat_content_image_iv) }

    override fun bind(viewData: PLVBaseViewData<out Any>) {
        val data = viewData.data as? PLVChatPlaybackData ?: return
        val imageUrl = data.chatImgContent.uploadImgUrl
        chatContentActorNickTv.text = buildChatContentSpannableString(
            itemView.context,
            data.pic,
            data.actor,
            data.userType ?: PLVSocketUserConstant.USERTYPE_STUDENT,
            data.nick ?: "",
            " ",
            onAvatarLoadFinished = { chatContentActorNickTv.requestLayout() }
        )
        if (imageUrl != null) {
            chatContentImageIv.fitImageSize(
                data.chatImgContent.size?.width ?: .0,
                data.chatImgContent.size?.height ?: .0
            )
            PLVImageLoader.getInstance().loadImage(imageUrl, chatContentImageIv)
            chatContentImageIv.visibility = View.VISIBLE
        } else {
            chatContentImageIv.visibility = View.GONE
        }

        chatContentImageIv.setOnClickListener {
            chatItemActionCallback.onClickImage(viewData)
        }
    }

}