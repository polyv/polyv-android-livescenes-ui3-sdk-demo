package com.easefun.polyv.livewatch.modules.chatroom.adapter.item

import android.text.style.ForegroundColorSpan
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import com.easefun.polyv.livecommon.module.utils.span.PLVSpannableStringBuilder
import com.easefun.polyv.livecommon.ui.widget.imageview.PLVNetworkImageSpan
import com.easefun.polyv.livecommon.ui.widget.itemview.PLVBaseViewData
import com.easefun.polyv.livewatch.R
import com.plv.socket.event.PLVEventHelper
import com.plv.socket.event.chat.PLVRewardEvent
import com.plv.socket.user.PLVSocketUserConstant

/**
 * @author Hoshiiro
 */
internal class PLVLWChatContentItemRewardMessage(
    parent: ViewGroup,
    private val chatItemActionCallback: ChatItemActionCallback
) : PLVLWChatContentItem(
    LayoutInflater.from(parent.context).inflate(R.layout.plvlw_chat_content_item_reward_message, parent, false)
) {

    private val chatContentRewardMessageTv by lazy { findViewById<TextView>(R.id.plvlw_chat_content_reward_message_tv) }

    override fun bind(viewData: PLVBaseViewData<out Any>) {
        val data = viewData.data as? PLVRewardEvent ?: return
        val avatar: String = data.getAvatarWithDefault()
        val nick = data.content?.unick ?: ""
        val rewardCount = data.content.goodNum
        chatContentRewardMessageTv.text = PLVSpannableStringBuilder().apply {
            with(itemView.context) {
                appendExclude(
                    "[Image]",
                    PLVNetworkImageSpan(this, PLVEventHelper.fixChatPic(avatar), 16, 16, true) {
                        chatContentRewardMessageTv.requestLayout()
                    }
                )
                append(" ")
                appendExclude(
                    nick,
                    ForegroundColorSpan(color(R.color.plvlw_chat_content_reward_message_nickname_color))
                )
                append(" ")
                appendExclude(
                    getString(R.string.plv_reward_give),
                    ForegroundColorSpan(color(R.color.plvlw_chat_content_reward_message_action_color))
                )
                append(" ")
                appendExclude(
                    data.content?.rewardContent ?: "",
                    ForegroundColorSpan(color(R.color.plvlw_chat_content_reward_message_gift_color))
                )
                append(" ")
                val giftImage = data.content?.gimg
                if (giftImage != null) {
                    appendExclude("[Image]", PLVNetworkImageSpan(itemView.context, giftImage, 18, 18) {
                        chatContentRewardMessageTv.requestLayout()
                    })
                }
                if (rewardCount > 1) {
                    append(" x${rewardCount}")
                }
            }
        }
    }

    private fun PLVRewardEvent.getAvatarWithDefault(): String {
        if (content?.uimg?.isNotBlank() == true) {
            return content.uimg
        }
        return PLVSocketUserConstant.STUDENT_AVATAR_URL
    }

}