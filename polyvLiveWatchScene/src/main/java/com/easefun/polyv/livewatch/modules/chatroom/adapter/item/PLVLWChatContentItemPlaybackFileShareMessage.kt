package com.easefun.polyv.livewatch.modules.chatroom.adapter.item

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import com.easefun.polyv.livecommon.ui.widget.itemview.PLVBaseViewData
import com.easefun.polyv.livecommon.ui.widget.roundview.PLVRoundRectConstraintLayout
import com.easefun.polyv.livewatch.R
import com.plv.livescenes.playback.chat.PLVChatPlaybackData
import com.plv.socket.user.PLVSocketUserConstant

/**
 * @author Hoshiiro
 */
internal class PLVLWChatContentItemPlaybackFileShareMessage(
    parent: ViewGroup,
    private val chatItemActionCallback: ChatItemActionCallback
) : PLVLWChatContentItem(
    LayoutInflater.from(parent.context).inflate(R.layout.plvlw_chat_content_item_file_share_message, parent, false)
) {

    private val chatContentActorNickTv by lazy { findViewById<TextView>(R.id.plvlw_chat_content_actor_nick_tv) }
    private val chatContentFileShareLayout by lazy { findViewById<PLVRoundRectConstraintLayout>(R.id.plvlw_chat_content_file_share_layout) }
    private val chatContentFileShareIv by lazy { findViewById<ImageView>(R.id.plvlw_chat_content_file_share_iv) }
    private val chatContentFileShareTv by lazy { findViewById<TextView>(R.id.plvlw_chat_content_file_share_tv) }

    override fun bind(viewData: PLVBaseViewData<out Any>) {
        val data = (viewData.data as? PLVChatPlaybackData)?.takeIf { it.isFileShare } ?: return
        chatContentActorNickTv.text = buildChatContentSpannableString(
            itemView.context,
            data.pic,
            data.actor,
            data.userType ?: PLVSocketUserConstant.USERTYPE_STUDENT,
            data.nick ?: "",
            " ",
            onAvatarLoadFinished = { chatContentActorNickTv.requestLayout() }
        )
        chatContentFileShareTv.text = data.fileData?.name

        chatContentFileShareLayout.setOnClickListener {
            chatItemActionCallback.onClickFileShare(viewData)
        }
    }

}