package com.easefun.polyv.livewatch.modules.chatroom.widget

import android.animation.Animator
import android.animation.ObjectAnimator
import android.app.Activity
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.TextView
import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager
import com.easefun.polyv.livecommon.module.modules.chatroom.contract.IPLVChatroomContract
import com.easefun.polyv.livecommon.module.modules.chatroom.presenter.PLVChatroomPresenter
import com.easefun.polyv.livecommon.module.modules.chatroom.view.PLVAbsChatroomView
import com.easefun.polyv.livecommon.module.utils.layout.PLVFrameLayout
import com.easefun.polyv.livecommon.ui.widget.roundview.PLVRoundRectConstraintLayout
import com.easefun.polyv.livewatch.R
import com.easefun.polyv.livewatch.ui.listener.PLVAnimatorListenerAdapter
import com.plv.socket.event.PLVMessageBaseEvent
import com.plv.socket.event.login.PLVLoginEvent
import com.plv.thirdpart.blankj.utilcode.util.ScreenUtils

/**
 * 聊天区顶部消息：观众进入直播间
 *
 * @author Hoshiiro
 */
private const val TAG = "PLVLWChatTopMessageBar"
private const val MOVE_IN_DURATION = 500L
private const val SHOW_DURATION = 3000L
private const val HIDE_DURATION = 1000L

class PLVLWChatTopMessageBar @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVFrameLayout(context, attrs, defStyleAttr) {

    private val chatTopMessageRoot by lazy { findViewById<PLVRoundRectConstraintLayout>(R.id.plvlw_chat_top_message_root) }
    private val chatTopMessageText by lazy { findViewById<TextView>(R.id.plvlw_chat_top_message_text) }

    private var chatroomPresenter: IPLVChatroomContract.IChatroomPresenter? = null

    private val messageCountMap: MutableMap<Class<out PLVMessageBaseEvent>, Int> = mutableMapOf()
    private val messageRepresentList: MutableList<PLVMessageBaseEvent> = mutableListOf()
    private var isMessageShowing: Boolean = false

    init {
        LayoutInflater.from(context).inflate(R.layout.plvlw_chat_top_message_bar_layout, this)
    }

    override fun onInit(liveRoomDataManager: IPLVLiveRoomDataManager) {
        this.chatroomPresenter = liveRoomDataManager.usePresenter(PLVChatroomPresenter::class.java).also {
            it.registerView(this.chatroomView)
        }
    }

    private val chatroomView = object : PLVAbsChatroomView() {
        override fun onLoginEvent(loginEvent: PLVLoginEvent) {
            if (!liveRoomDataManager.config.isLive) return
            post {
                val listHasLoginEvent = messageRepresentList.any { it is PLVLoginEvent }
                if (!listHasLoginEvent) {
                    messageRepresentList.add(loginEvent)
                }
                val count = messageCountMap[loginEvent.javaClass] ?: 0
                messageCountMap[loginEvent.javaClass] = count + 1
                pickMessageToShow()
            }
        }
    }

    override fun onRelease() {
        messageCountMap.clear()
        messageRepresentList.clear()
    }

    private fun pickMessageToShow() {
        val isDestroyed = (context as? Activity)?.isDestroyed
        if (isDestroyed == null || isDestroyed || isMessageShowing) {
            return
        }
        val message = messageRepresentList.firstOrNull()
        if (message == null) {
            hide()
            return
        }
        val messageCount = messageCountMap[message.javaClass] ?: 1
        removeMessageWithType(message.javaClass)

        when (message) {
            is PLVLoginEvent -> chatTopMessageText.text = buildLoginMessageText(message, messageCount)
            else -> {
                hide()
                return
            }
        }

        chatTopMessageRoot.translationX = -ScreenUtils.getScreenOrientatedWidth().toFloat()
        chatTopMessageRoot.alpha = 1F
        val animMoveIn = ObjectAnimator.ofFloat(chatTopMessageRoot, "translationX", chatTopMessageRoot.translationX, 0F)
        animMoveIn.setAutoCancel(true)
        animMoveIn.duration = MOVE_IN_DURATION
        animMoveIn.addListener(object : PLVAnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator?) {
                chatTopMessageRoot.postDelayed({
                    isMessageShowing = false
                    pickMessageToShow()
                }, SHOW_DURATION)
            }
        })
        animMoveIn.start()
    }

    private fun hide() {
        val animHide = ObjectAnimator.ofFloat(chatTopMessageRoot, "alpha", 1F, 0F)
        animHide.setAutoCancel(true)
        animHide.duration = HIDE_DURATION
        animHide.start()
    }

    private fun buildLoginMessageText(message: PLVLoginEvent, count: Int): String {
        val nick = message.user.nick ?: ""
        val clampNick = if (nick.length > 5) "${nick.substring(0, 5)}..." else nick
        return if (count == 1) {
            context.getString(R.string.plvlw_chatroom_login_message_single, clampNick)
        } else {
            context.getString(R.string.plvlw_chatroom_login_message_multiple, clampNick, count.toString())
        }
    }

    private fun removeMessageWithType(clazz: Class<out PLVMessageBaseEvent>) {
        messageCountMap[clazz] = 0
        messageRepresentList.removeAll { it.javaClass == clazz }
    }

}