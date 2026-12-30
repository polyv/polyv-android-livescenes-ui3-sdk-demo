package com.easefun.polyv.livewatch.modules.chatroom.adapter.item

import android.arch.lifecycle.LifecycleOwner
import android.arch.lifecycle.Observer
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import com.easefun.polyv.livecommon.module.modules.chatroom.model.enums.PLVRedPaperType
import com.easefun.polyv.livecommon.ui.widget.PLVGradientView
import com.easefun.polyv.livecommon.ui.widget.PLVRoundRectGradientTextView
import com.easefun.polyv.livecommon.ui.widget.itemview.PLVBaseViewData
import com.easefun.polyv.livecommon.ui.widget.roundview.PLVRoundRectConstraintLayout
import com.easefun.polyv.livewatch.R
import com.plv.socket.event.redpack.PLVRedPaperEvent
import com.plv.socket.event.redpack.enums.PLVRedPaperReceiveType
import com.plv.socket.user.PLVSocketUserConstant

/**
 * @author Hoshiiro
 */
internal class PLVLWChatContentItemRedPaperMessage(
    parent: ViewGroup,
    private val chatItemActionCallback: ChatItemActionCallback
) : PLVLWChatContentItem(
    LayoutInflater.from(parent.context).inflate(R.layout.plvlw_chat_content_item_red_paper_message, parent, false)
) {
    private val chatContentActorNickTv by lazy { findViewById<TextView>(R.id.plvlw_chat_content_actor_nick_tv) }
    private val chatContentRedPaperLayout by lazy { findViewById<PLVRoundRectConstraintLayout>(R.id.plvlw_chat_content_red_paper_layout) }
    private val chatContentRedPaperLayoutBackground by lazy { findViewById<PLVGradientView>(R.id.plvlw_chat_content_red_paper_layout_background) }
    private val chatContentRedPaperIcon by lazy { findViewById<ImageView>(R.id.plvlw_chat_content_red_paper_icon) }
    private val chatContentRedPaperBlessingContentTv by lazy { findViewById<TextView>(R.id.plvlw_chat_content_red_paper_blessing_content_tv) }
    private val chatContentRedPaperTypeTv by lazy { findViewById<TextView>(R.id.plvlw_chat_content_red_paper_type_tv) }
    private val chatContentRedPaperStatusLayout by lazy { findViewById<FrameLayout>(R.id.plvlw_chat_content_red_paper_status_layout) }
    private val chatContentRedPaperStatusAvailable by lazy { findViewById<PLVRoundRectGradientTextView>(R.id.plvlw_chat_content_red_paper_status_available) }
    private val chatContentRedPaperStatusStamp by lazy { findViewById<ImageView>(R.id.plvlw_chat_content_red_paper_status_stamp) }

    private var data: PLVRedPaperEvent? = null
    private var redPaperReceiveObserver: Observer<PLVRedPaperReceiveType>? = null

    override fun bind(viewData: PLVBaseViewData<out Any>) {
        this.data = viewData.data as? PLVRedPaperEvent ?: return
        chatContentActorNickTv.text = buildChatContentSpannableString(
            itemView.context,
            data?.user?.pic,
            data?.user?.actor,
            data?.user?.userType ?: PLVSocketUserConstant.USERTYPE_STUDENT,
            data?.user?.nick ?: "",
            " ",
            onAvatarLoadFinished = { chatContentActorNickTv.requestLayout() }
        )
        val redPaperType = PLVRedPaperType.match(data?.type ?: "")
        chatContentRedPaperBlessingContentTv.text = data?.content ?: redPaperType?.defaultBlessingMessage
        chatContentRedPaperTypeTv.text = redPaperType?.typeName
        observeRedPaperReceiveType()

        chatContentRedPaperLayout.setOnClickListener {
            chatItemActionCallback.onClickRedPaper(viewData)
        }
    }

    private fun observeRedPaperReceiveType() {
        if (redPaperReceiveObserver != null) {
            this.data?.receiveTypeLiveData?.removeObserver(redPaperReceiveObserver!!)
        }
        this.redPaperReceiveObserver = Observer { receiveType ->
            bindRedPaperReceiveStatus(
                itemView.context,
                receiveType ?: PLVRedPaperReceiveType.EXPIRED,
                chatContentRedPaperLayoutBackground,
                chatContentRedPaperStatusAvailable,
                chatContentRedPaperStatusStamp
            )
        }
        this.data?.receiveTypeLiveData?.observe(itemView.context as LifecycleOwner, this.redPaperReceiveObserver!!)
    }

    override fun unbind() {
        val observer = this.redPaperReceiveObserver
        if (observer != null) {
            this.data?.receiveTypeLiveData?.removeObserver(observer)
        }
        this.data = null
        this.redPaperReceiveObserver = null
    }

}

internal fun bindRedPaperReceiveStatus(
    context: Context,
    redPaperReceiveType: PLVRedPaperReceiveType,
    viewBackground: View,
    viewReceive: View,
    viewStamp: ImageView
) {
    when (redPaperReceiveType) {
        PLVRedPaperReceiveType.AVAILABLE,
        PLVRedPaperReceiveType.AVAILABLE_CLICKED -> {
            viewReceive.visibility = View.VISIBLE
            viewStamp.visibility = View.GONE
            viewBackground.alpha = 1F
        }

        PLVRedPaperReceiveType.RECEIVED -> {
            viewReceive.visibility = View.GONE
            viewStamp.visibility = View.VISIBLE
            viewStamp.setImageDrawable(context.getDrawable(R.drawable.plvlw_chatroom_red_paper_status_received))
            viewBackground.alpha = 0.6F
        }

        PLVRedPaperReceiveType.RUN_OUT -> {
            viewReceive.visibility = View.GONE
            viewStamp.visibility = View.VISIBLE
            viewStamp.setImageDrawable(context.getDrawable(R.drawable.plvlw_chatroom_red_paper_status_run_out))
            viewBackground.alpha = 1F
        }

        PLVRedPaperReceiveType.EXPIRED -> {
            viewReceive.visibility = View.GONE
            viewStamp.visibility = View.VISIBLE
            viewStamp.setImageDrawable(context.getDrawable(R.drawable.plvlw_chatroom_red_paper_status_expired))
            viewReceive.alpha = 1F
        }
    }
}