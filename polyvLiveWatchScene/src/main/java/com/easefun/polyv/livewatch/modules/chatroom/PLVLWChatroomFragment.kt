package com.easefun.polyv.livewatch.modules.chatroom

import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.Observer
import android.graphics.Color
import android.os.Bundle
import androidx.constraintlayout.widget.Barrier
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.Guideline
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.easefun.polyv.livecommon.module.config.PLVLiveScene
import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager
import com.easefun.polyv.livecommon.module.data.PLVStatefulData
import com.easefun.polyv.livecommon.module.utils.layout.PLVFragment
import com.easefun.polyv.livescenes.model.PolyvLiveClassDetailVO
import com.easefun.polyv.livewatch.R
import com.easefun.polyv.livewatch.modules.chatroom.content.PLVLWChatContentLayout
import com.easefun.polyv.livewatch.modules.chatroom.content.fragment.PLVLWChatMessageFilterType
import com.easefun.polyv.livewatch.modules.chatroom.widget.PLVLWChatTopMessageBar
import com.easefun.polyv.livewatch.modules.chatroom.widget.PLVLWRewardMessageLayout
import com.easefun.polyv.livewatch.modules.content.interactsidebar.PLVLWInteractSideBarLayout
import com.easefun.polyv.livewatch.modules.content.interactsidebar.product.PLVLWProductPushCardLayout
import com.plv.socket.event.PLVBaseEvent
import com.plv.socket.event.chat.PLVTAnswerEvent
import com.plv.socket.event.interact.PLVShowLotteryEvent
import com.plv.socket.event.interact.PLVShowPushCardEvent
import com.plv.socket.event.redpack.PLVRedPaperEvent
import com.plv.thirdpart.blankj.utilcode.util.ConvertUtils
import net.polyv.android.common.libs.lang.state.RememberState.Companion.rememberStateOf

class PLVLWChatroomFragment : PLVFragment() {

    private val chatroomLayoutGuidelineMaxWidthRight by lazy { findViewById<Guideline>(R.id.plvlw_chatroom_layout_guideline_max_width_right) }
    private val chatroomLayoutBarrierRight by lazy { findViewById<Barrier>(R.id.plvlw_chatroom_layout_barrier_right) }
    private val productPushCardLayout by lazy { findViewById<PLVLWProductPushCardLayout>(R.id.plvlw_product_push_card_layout) }
    private val interactSideBarLayout by lazy { findViewById<PLVLWInteractSideBarLayout>(R.id.plvlw_interact_side_bar_layout) }
    private val chatTopMessageBar by lazy { findViewById<PLVLWChatTopMessageBar>(R.id.plvlw_chat_top_message_bar) }
    private val chatPlaybackTipsTv by lazy { findViewById<TextView>(R.id.plvlw_chat_playback_tips_tv) }
    private val chatContentLayout by lazy { findViewById<PLVLWChatContentLayout>(R.id.plvlw_chat_content_layout) }
    private val rewardMessageLayout by lazy { findViewById<PLVLWRewardMessageLayout>(R.id.plvlw_reward_message_layout) }

    private var playbackTipsRunnable: Runnable? = null
    private var onViewActionListener: OnViewActionListener? = null

    var hasChatMenu = false
    var hasQuizMenu = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.plvlw_chatroom_fragment, null).also { view = it }
    }

    override fun onInit(liveRoomDataManager: IPLVLiveRoomDataManager) {
        runAfterOnActivityCreated {
            chatContentLayout.initChatTabs(hasChatMenu, hasQuizMenu)
            chatContentLayout.init(liveRoomDataManager)
            chatTopMessageBar.init(liveRoomDataManager)
            rewardMessageLayout.init(liveRoomDataManager)
            productPushCardLayout.init(liveRoomDataManager)
            interactSideBarLayout.init(liveRoomDataManager)

            updateLayoutStyle()
            liveRoomDataManager.layoutHost.videoSize.observe(context as LifecycleOwner) {
                updateLayoutStyle()
            }
            liveRoomDataManager.classDetailVO.observe(context as LifecycleOwner, object : Observer<PLVStatefulData<PolyvLiveClassDetailVO>> {
                override fun onChanged(data: PLVStatefulData<PolyvLiveClassDetailVO>?) {
                    liveRoomDataManager.classDetailVO.removeObserver(this)
                    if (data?.data?.data == null) {
                        return
                    }
                    // 聊天回放开关
                    val isChatPlaybackEnable: Boolean = data.data.data.isChatPlaybackEnabled && !liveRoomDataManager.config.isLive
                    if (isChatPlaybackEnable) {
                        chatPlaybackTipsTv.visibility = View.VISIBLE
                        chatPlaybackTipsTv.postDelayed(Runnable { chatPlaybackTipsTv.visibility = View.GONE }.also { playbackTipsRunnable = it }, 5000)
                    }
                }
            })

            chatContentLayout.setOnViewActionListener(object : PLVLWChatContentLayout.OnViewActionListener {
                override fun onReceiveRedPaper(event: PLVRedPaperEvent) {
                    onViewActionListener?.onReceiveRedPaper(event)
                }

                override fun onOpenRewardLayout() {
                    onViewActionListener?.onOpenRewardLayout()
                }

                override fun onChatQuizTabStateChanged(
                    hasChatTab: Boolean,
                    hasQuizTab: Boolean,
                    isSelectQuizTab: Boolean
                ) {
                    onViewActionListener?.onChatQuizTabStateChanged(hasChatTab, hasQuizTab, isSelectQuizTab)
                    rewardMessageLayout.visibility = if (isSelectQuizTab) View.GONE else View.VISIBLE
                }

                override fun onQuizNewMessage(answerEvent: PLVTAnswerEvent) {
                    onViewActionListener?.onQuizNewMessage(answerEvent)
                }

                override fun onShowAnnouncement() {
                    onViewActionListener?.onShowAnnouncement()
                }

                override fun onReplyMessage(event: PLVBaseEvent) {
                    onViewActionListener?.onReplyMessage(event)
                }

                override fun getVideoCurrentPosition(): Int {
                    return onViewActionListener?.getVideoCurrentPosition() ?: 0
                }
            })

            val (interactSideBarListener, setInteractSideBarListener) = liveRoomDataManager.useViewActionListener(
                PLVLWInteractSideBarLayout.OnViewActionListener::class.java
            )
            interactSideBarLayout.onViewActionListener = interactSideBarListener
            setInteractSideBarListener.set(object : PLVLWInteractSideBarLayout.OnViewActionListener {
                override fun onShowCardPush(event: PLVShowPushCardEvent) {
                    onViewActionListener?.onShowCardPush(event)
                }

                override fun onShowLottery(event: PLVShowLotteryEvent) {
                    onViewActionListener?.onShowLottery(event)
                }

                override fun onShowQuestionnaire() {
                    onViewActionListener?.onShowQuestionnaire()
                }
            })
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        chatPlaybackTipsTv?.removeCallbacks(playbackTipsRunnable)
    }

    fun setOnViewActionListener(onViewActionListener: OnViewActionListener) {
        this.onViewActionListener = onViewActionListener
    }

    fun changeQuizTab(toSelectQuizTab: Boolean) {
        chatContentLayout.changeQuizTab(toSelectQuizTab)
    }

    fun setMessageFilterType(filterType: PLVLWChatMessageFilterType) {
        chatContentLayout.setMessageFilterType(filterType)
    }

    fun getMessageFilterType(): PLVLWChatMessageFilterType {
        return chatContentLayout.getMessageFilterType()
    }

    private fun updateLayoutStyle() {
        val isPortraitScene = liveRoomDataManager.liveScene == PLVLiveScene.PORTRAIT
        val videoSize = liveRoomDataManager.layoutHost.videoSize.value
        val isPortraitVideo = videoSize != null && videoSize.size >= 2 && videoSize[0] < videoSize[1]
        val isLandscapeStyle = !isPortraitScene || !isPortraitVideo

        val root = view ?: return
        root.rememberStateOf("updateLayoutStyle")
            .compareLastAndSet(isLandscapeStyle)
            .ifNotEquals {
                updateRewardBackgroundMask(isLandscapeStyle)
                layoutChatContent(isLandscapeStyle)
            }
    }

    private fun updateRewardBackgroundMask(isLandscapeStyle: Boolean) {
        rewardMessageLayout.setBackgroundMaskColor(
            if (isLandscapeStyle) {
                view.context.resources.getColor(R.color.plvlw_theme_bg_blue_merge_dark_70)
            } else Color.TRANSPARENT
        )
    }

    private fun layoutChatContent(isLandscapeStyle: Boolean) {
        val topMessageBarLayoutParam = chatTopMessageBar.layoutParams as ConstraintLayout.LayoutParams
        val chatContentLayoutParam = chatContentLayout.layoutParams as ConstraintLayout.LayoutParams
        val rewardLayoutParam = rewardMessageLayout.layoutParams as ConstraintLayout.LayoutParams
        if (isLandscapeStyle) {
            topMessageBarLayoutParam.topToTop = ConstraintLayout.LayoutParams.PARENT_ID
            chatContentLayoutParam.topToBottom = chatTopMessageBar.id
            rewardLayoutParam.topToTop = chatContentLayout.id
            topMessageBarLayoutParam.bottomToTop = ConstraintLayout.LayoutParams.UNSET
            rewardLayoutParam.bottomToTop = ConstraintLayout.LayoutParams.UNSET
            chatContentLayoutParam.height = 0
        } else {
            chatContentLayoutParam.height = ConvertUtils.dp2px(250F)
            topMessageBarLayoutParam.bottomToTop = chatContentLayout.id
            rewardLayoutParam.bottomToTop = chatTopMessageBar.id
            chatContentLayoutParam.topToBottom = ConstraintLayout.LayoutParams.UNSET
            topMessageBarLayoutParam.topToTop = ConstraintLayout.LayoutParams.UNSET
            rewardLayoutParam.topToTop = ConstraintLayout.LayoutParams.UNSET
        }
        chatTopMessageBar.layoutParams = topMessageBarLayoutParam
        chatContentLayout.layoutParams = chatContentLayoutParam
        rewardMessageLayout.layoutParams = rewardLayoutParam
    }

    interface OnViewActionListener {
        fun onReceiveRedPaper(event: PLVRedPaperEvent)
        fun onOpenRewardLayout()
        fun onChatQuizTabStateChanged(hasChatTab: Boolean, hasQuizTab: Boolean, isSelectQuizTab: Boolean)
        fun onQuizNewMessage(answerEvent: PLVTAnswerEvent)
        fun onShowAnnouncement()
        fun onShowCardPush(event: PLVShowPushCardEvent)
        fun onShowLottery(event: PLVShowLotteryEvent)
        fun onShowQuestionnaire()
        fun onReplyMessage(event: PLVBaseEvent)
        fun getVideoCurrentPosition(): Int
    }

}