package com.easefun.polyv.livewatch.modules.layer

import android.app.Activity
import android.arch.lifecycle.LifecycleOwner
import android.arch.lifecycle.Observer
import android.content.Context
import android.content.res.Configuration
import android.support.v4.app.Fragment
import android.support.v7.app.AlertDialog
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import com.easefun.polyv.livecommon.module.config.PLVLiveScene.PORTRAIT
import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager
import com.easefun.polyv.livecommon.module.modules.chatroom.contract.IPLVChatroomContract.IChatroomPresenter
import com.easefun.polyv.livecommon.module.modules.chatroom.presenter.PLVChatroomPresenter
import com.easefun.polyv.livecommon.module.modules.player.PLVPlayerState
import com.easefun.polyv.livecommon.module.modules.player.live.enums.PLVLiveStateEnum
import com.easefun.polyv.livecommon.module.modules.socket.IPLVSocketLoginManager
import com.easefun.polyv.livecommon.module.modules.socket.PLVAbsOnSocketEventListener
import com.easefun.polyv.livecommon.module.modules.socket.PLVSocketLoginManager
import com.easefun.polyv.livecommon.module.utils.PLVToast
import com.easefun.polyv.livecommon.module.utils.layout.PLVFrameLayout
import com.easefun.polyv.livecommon.ui.widget.PLVNoInterceptTouchViewPager
import com.easefun.polyv.livecommon.ui.widget.PLVToTopView
import com.easefun.polyv.livecommon.ui.widget.itemview.adapter.PLVContentPagerAdapter
import com.easefun.polyv.livewatch.R
import com.easefun.polyv.livewatch.modules.chatroom.content.fragment.PLVLWChatMessageFilterType
import com.easefun.polyv.livewatch.modules.content.interacttopbar.PLVLWInteractTopBarLayout
import com.easefun.polyv.livewatch.modules.content.tabcontent.PLVLWTabContentLayout
import com.easefun.polyv.livewatch.modules.content.teacherinfo.PLVLWTeacherInfoLayout
import com.easefun.polyv.livewatch.modules.content.toolbar.PLVLWToolBarLayout
import com.easefun.polyv.livewatch.modules.player.controller.widget.PLVLWPlaybackPortraitEmbedController
import com.plv.business.model.video.PLVDefinitionVO
import com.plv.foundationsdk.utils.PLVAppUtils
import com.plv.foundationsdk.utils.PLVScreenUtils
import com.plv.socket.event.PLVBaseEvent
import com.plv.socket.event.chat.PLVTAnswerEvent
import com.plv.socket.event.interact.PLVShowJobDetailEvent
import com.plv.socket.event.interact.PLVShowLotteryEvent
import com.plv.socket.event.interact.PLVShowProductDetailEvent
import com.plv.socket.event.interact.PLVShowPushCardEvent
import com.plv.socket.event.login.PLVKickEvent
import com.plv.socket.event.login.PLVLoginRefuseEvent
import com.plv.socket.event.login.PLVReloginEvent
import com.plv.socket.event.redpack.PLVRedPaperEvent
import com.plv.thirdpart.blankj.utilcode.util.ScreenUtils
import com.plv.thirdpart.blankj.utilcode.util.ToastUtils
import com.plv.thirdpart.blankj.utilcode.util.Utils

class PLVLWContentLayerLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVFrameLayout(context, attrs, defStyleAttr) {
    private val contentLayout by lazy { inflate(context, R.layout.plvlw_content_layer_layout, null) }
    private val emptyLayout by lazy { inflate(context, R.layout.plvlw_content_layer_empty_layout, null) }
    val contentViewPager by lazy { findViewById<PLVNoInterceptTouchViewPager>(R.id.plvlw_content_view_pager) }
    private val teacherInfoLayout by lazy { contentLayout.findViewById<PLVLWTeacherInfoLayout>(R.id.plvlw_teacher_info_layout) }
    private val interactTopBarLayout by lazy { contentLayout.findViewById<PLVLWInteractTopBarLayout>(R.id.plvlw_interact_top_bar_layout) }
    private val toTopView by lazy { contentLayout.findViewById<PLVToTopView>(R.id.plvlw_chatroom_to_top_view) }
    private val playerPlaceholderView by lazy { contentLayout.findViewById<View>(R.id.plvlw_player_placeholder_view) }
    private val linkmicPlaceholderView by lazy { contentLayout.findViewById<View>(R.id.plvlw_linkmic_placeholder_view) }
    val tabContentLayout by lazy { contentLayout.findViewById<PLVLWTabContentLayout>(R.id.plvlw_tab_content_layout) }
    val playbackPortraitEmbedController by lazy { contentLayout.findViewById<PLVLWPlaybackPortraitEmbedController>(R.id.plvlw_playback_portrait_embed_controller) }
    val toolBarLayout by lazy { contentLayout.findViewById<PLVLWToolBarLayout>(R.id.plvlw_tool_bar_layout) }
    private var isLinkMicLayoutVisible = false
    // socket登录管理器
    private var socketLoginManager: IPLVSocketLoginManager? = null

    // 聊天室presenter
    private var chatroomPresenter: IChatroomPresenter? = null

    private var onViewActionListener: OnViewActionListener? = null

    init {
        inflate(context, R.layout.plvlw_content_layer_view_pager_layout, this)
        playerPlaceholderView.layoutParams.height = if (ScreenUtils.isPortrait()) ScreenUtils.getScreenWidth() * 9 / 16 else LayoutParams.MATCH_PARENT
    }

    override fun onConfigurationChanged(newConfig: Configuration?) {
        super.onConfigurationChanged(newConfig)
        if (ScreenUtils.isPortrait()) {
            teacherInfoLayout.visibility = View.VISIBLE
            interactTopBarLayout.visibility = View.VISIBLE
            linkmicPlaceholderView.visibility = if (isLinkMicLayoutVisible) View.VISIBLE else View.GONE
            playerPlaceholderView.layoutParams.height = ScreenUtils.getScreenWidth() * 9 / 16
            toolBarLayout.visibility = View.VISIBLE
        } else {
            teacherInfoLayout.visibility = View.GONE
            interactTopBarLayout.visibility = View.GONE
            linkmicPlaceholderView.visibility = View.GONE
            playerPlaceholderView.layoutParams.height = LayoutParams.MATCH_PARENT
            toolBarLayout.visibility = View.GONE
        }
        postPlayerPosition()
    }

    override fun tag(): String {
        return "content_layer"
    }

    override fun onInit(liveRoomDataManager: IPLVLiveRoomDataManager) {
        postPlayerPosition()
        contentViewPager.apply {
            adapter = PLVContentPagerAdapter(
                if (PORTRAIT == liveRoomDataManager.liveScene) listOf(contentLayout, emptyLayout)
                else listOf(contentLayout)
            )
            offscreenPageLimit = 1
        }
        liveRoomDataManager.let {
            toTopView.setIsLiveType(it.config.isLive)
            toTopView.init(it)
            teacherInfoLayout.init(it)
            playbackPortraitEmbedController.init(it)
            interactTopBarLayout.init(it)
            interactTopBarLayout.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
                postPlayerPosition()
            }
            tabContentLayout.init(it)
            tabContentLayout.setOnViewActionListener(object : PLVLWTabContentLayout.OnViewActionListener {
                override fun onSelectedTabChanged(position: Int, fragment: Fragment?) {
                    toolBarLayout.onContentLayoutSelectedTabChanged(position, fragment)
                }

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
                    toolBarLayout.onChatQuizTabStateChanged(hasChatTab, hasQuizTab, isSelectQuizTab)
                }

                override fun onQuizNewMessage(answerEvent: PLVTAnswerEvent) {
                    toolBarLayout.onQuizNewMessage(answerEvent)
                }

                override fun onShowAnnouncement() {
                    onViewActionListener?.onShowAnnouncement()
                }

                override fun onChangeVideoVidAction(vid: String, fileId: String) {
                    onViewActionListener?.onChangeVideoVidAction(vid, fileId)
                }

                override fun onSeekToAction(progress: Int) {
                    onViewActionListener?.onSeekToAction(progress)
                }

                override fun onShowCardPush(event: PLVShowPushCardEvent) {
                    onViewActionListener?.onShowCardPush(event)
                }

                override fun onShowLottery(event: PLVShowLotteryEvent) {
                    onViewActionListener?.onShowLottery(event)
                }

                override fun onShowQuestionnaire() {
                    onViewActionListener?.onShowQuestionnaire()
                }

                override fun onReplyMessage(event: PLVBaseEvent) {
                    toolBarLayout.onReplyMessage(event)
                }

                override fun getVideoCurrentPosition(): Int {
                    return onViewActionListener?.getVideoCurrentPosition() ?: 0
                }
            })
        }

        // 初始化聊天室
        chatroomPresenter = liveRoomDataManager.usePresenter(PLVChatroomPresenter::class.java).apply {
            init()
            // 获取表情列表
            getChatEmotionImages()
        }
        // 初始化toTopView
        chatroomPresenter?.registerView(toTopView.chatroomView)
        initToolBarLayout()
        // 初始化socket并登录
        initSocketLoginManager()
        // 数据监听
        observe()
    }

    override fun onSuperTouchEvent(e: MotionEvent) {
        contentViewPager.onSuperTouchEvent(e)
    }

    override fun onRelease() {
        super.onRelease()
        chatroomPresenter?.destroy()
        destroySocketLoginManager()
    }

    fun setOnViewActionListener(onViewActionListener: OnViewActionListener) {
        this.onViewActionListener = onViewActionListener
    }

    fun onPlayerStateChanged(playerState: PLVPlayerState) {
        toolBarLayout.onPlayerStateChanged(playerState)
    }

    // <editor-fold defaultstate="collapsed" desc="socket - 初始化、登录、销毁">
    private fun initSocketLoginManager() {
        socketLoginManager = PLVSocketLoginManager(liveRoomDataManager).apply {
            init()
            setOnSocketEventListener(onSocketEventListener)
            login()
        }
    }

    private fun destroySocketLoginManager() {
        socketLoginManager?.destroy()
    }

    private val onSocketEventListener: IPLVSocketLoginManager.OnSocketEventListener = object : PLVAbsOnSocketEventListener() {
        override fun handleLoginIng(isReconnect: Boolean) {
            super.handleLoginIng(isReconnect)
            if (isReconnect) {
                ToastUtils.showShort(R.string.plv_chat_toast_reconnecting)
            } else {
                ToastUtils.showShort(R.string.plv_chat_toast_logging)
            }
        }

        override fun handleLoginSuccess(isReconnect: Boolean) {
            super.handleLoginSuccess(isReconnect)
            if (isReconnect) {
                ToastUtils.showShort(R.string.plv_chat_toast_reconnect_success)
            } else {
                ToastUtils.showShort(R.string.plv_chat_toast_login_success)
            }
        }

        override fun handleLoginFailed(throwable: Throwable) {
            super.handleLoginFailed(throwable)
            ToastUtils.showShort(resources.getString(R.string.plv_chat_toast_login_failed) + ":" + throwable.message)
        }

        override fun onKickEvent(kickEvent: PLVKickEvent, isOwn: Boolean) {
            super.onKickEvent(kickEvent, isOwn)
            if (isOwn) {
                PLVToast.Builder.context(Utils.getApp())
                    .shortDuration()
                    .setText(R.string.plv_chat_toast_been_kicked)
                    .build()
                    .show()
                (getContext() as Activity).finish()
            }
        }

        override fun onLoginRefuseEvent(loginRefuseEvent: PLVLoginRefuseEvent) {
            super.onLoginRefuseEvent(loginRefuseEvent)
            showExitDialog(R.string.plv_chat_toast_been_kicked)
        }

        override fun onReloginEvent(reloginEvent: PLVReloginEvent) {
            super.onReloginEvent(reloginEvent)
            PLVToast.Builder.context(Utils.getApp())
                .shortDuration()
                .setText(R.string.plv_chat_toast_account_login_elsewhere)
                .build()
                .show()
            postDelayed({
                (context as Activity).finish()
            }, 3000)
        }
    }

    private fun showExitDialog(messageId: Int) {
        AlertDialog.Builder(context)
            .setTitle(PLVAppUtils.getString(R.string.plv_common_dialog_tip_warm))
            .setMessage(messageId)
            .setPositiveButton(
                PLVAppUtils.getString(R.string.plv_common_dialog_confirm_2)
            ) { _, _ -> (context as Activity).finish() }
            .setCancelable(false)
            .show()
    }
    // </editor-fold>

    private fun postPlayerPosition() {
        post {
            val location = IntArray(2)
            playerPlaceholderView.getLocationInWindow(location)
            liveRoomDataManager.layoutHost.playerLocation.postValue(intArrayOf(
                location[0],
                location[1],
                LayoutParams.MATCH_PARENT,
                playerPlaceholderView.layoutParams.height
            ))
        }
    }

    private fun initToolBarLayout() {
        toolBarLayout.init(liveRoomDataManager)
        val (listener, setListener) = liveRoomDataManager.useViewActionListener(PLVLWToolBarLayout.OnViewActionListener::class.java)
        toolBarLayout.onViewActionListener = listener
        setListener.set(object : PLVLWToolBarLayout.OnViewActionListener {
            override fun onOpenRewardLayout() {
                onViewActionListener?.onOpenRewardLayout()
            }

            override fun onClickLikesIcon(likesCount: Long) {
                onViewActionListener?.onClickLikesIcon(likesCount)
            }

            override fun onChangeQuizTab(toSelectQuizTab: Boolean) {
                tabContentLayout.changeQuizTab(toSelectQuizTab)
            }

            override fun onShowAnnouncement() {
                onViewActionListener?.onShowAnnouncement()
            }

            override fun isAudioMode(): Boolean {
                return onViewActionListener?.isAudioMode() ?: false
            }

            override fun onChangeAudioMode(isAudioMode: Boolean) {
                onViewActionListener?.onChangeAudioMode(isAudioMode)
            }

            override fun currentBitRateIndex(): Int {
                return onViewActionListener?.currentBitRateIndex() ?: -1
            }

            override fun supportBitRates(): List<PLVDefinitionVO> {
                return onViewActionListener?.supportBitRates() ?: emptyList()
            }

            override fun onChangeBitRate(bitRate: PLVDefinitionVO) {
                onViewActionListener?.onChangeBitRate(bitRate)
            }

            override fun linesCount(): Int {
                return onViewActionListener?.linesCount() ?: 0
            }

            override fun currentLineIndex(): Int {
                return onViewActionListener?.currentLineIndex() ?: -1
            }

            override fun onChangeLine(index: Int) {
                onViewActionListener?.onChangeLine(index)
            }

            override fun currentSpeed(): Float {
                return onViewActionListener?.currentSpeed() ?: 1F
            }

            override fun onChangeSpeed(newSpeed: Float) {
                onViewActionListener?.onChangeSpeed(newSpeed)
            }

            override fun isLowLatencyMode(): Boolean {
                return onViewActionListener?.isLowLatencyMode() ?: false
            }

            override fun onChangeLowLatencyMode(isLowLatency: Boolean) {
                onViewActionListener?.onChangeLowLatencyMode(isLowLatency)
            }

            override fun isMediaPlaying(): Boolean {
                return onViewActionListener?.isMediaPlaying() ?: false
            }

            override fun isJoinRtcChannel(): Boolean {
                return onViewActionListener?.isJoinRtcChannel() ?: false
            }

            override fun isJoinLinkMic(): Boolean {
                return onViewActionListener?.isJoinLinkMic() ?: false
            }

            override fun currentChatMessageFilterType(): PLVLWChatMessageFilterType {
                return tabContentLayout.getChatMessageFilterType()
            }

            override fun onChangeChatMessageFilterType(filterType: PLVLWChatMessageFilterType) {
                tabContentLayout.setChatMessageFilterType(filterType)
                onViewActionListener?.onChangeChatMessageFilterType(filterType)
            }

            override fun onShowJobDetail(param: PLVShowJobDetailEvent?) {
                onViewActionListener?.onShowJobDetail(param)
            }

            override fun onShowProductDetail(param: PLVShowProductDetailEvent?) {
                onViewActionListener?.onShowProductDetail(param)
            }

            override fun onShowOpenLink() {
                onViewActionListener?.onShowOpenLink()
            }

            override fun onCallInteractDynamicAction(payload: String) {
                onViewActionListener?.onCallInteractDynamicAction(payload)
            }

            override fun onShowPlaybackList() {
                liveRoomDataManager.layoutHost.showPlaybackListLayout.postValue(true)
            }

            override fun canShowFloatingWindowStatus(): Boolean {
                return onViewActionListener?.canShowFloatingWindowStatus() ?: false
            }
        })
    }

    private fun observe() {
        liveRoomDataManager.layoutHost.isLinkMicLayoutVisible.observe(context as LifecycleOwner, Observer { isVisible ->
            isLinkMicLayoutVisible = isVisible == true
            linkmicPlaceholderView.visibility = if (isLinkMicLayoutVisible && PLVScreenUtils.isPortrait(context)) View.VISIBLE else View.GONE
            postPlayerPosition()
        })
        liveRoomDataManager.liveModuleData.playerState.observe(context as LifecycleOwner, Observer<PLVLiveStateEnum?> { liveStateEnum ->
            if (liveStateEnum == null) {
                return@Observer
            }
            toTopView.setShowEnabled(liveStateEnum != PLVLiveStateEnum.END)
        })
        liveRoomDataManager.layoutHost.isShowPlaybackListButton.observe(context as LifecycleOwner, Observer<Boolean> {
            toolBarLayout.onHasPlaybackList(it == true)
        })
        liveRoomDataManager.layoutHost.videoSize.observe(context as LifecycleOwner, Observer {
            if (it != null) {
                val isFullScreenStyle = it[1] > it[0] && liveRoomDataManager.liveScene == PORTRAIT
                playbackPortraitEmbedController.visibility = if (isFullScreenStyle && !liveRoomDataManager.config.isLive) View.VISIBLE else View.GONE
            }
        })
    }

    interface OnViewActionListener {
        fun onReceiveRedPaper(event: PLVRedPaperEvent)
        fun onOpenRewardLayout()
        fun onShowAnnouncement()
        fun onChangeVideoVidAction(vid: String, fileId: String)
        fun onSeekToAction(progress: Int)
        fun onShowCardPush(event: PLVShowPushCardEvent)
        fun onShowLottery(event: PLVShowLotteryEvent)
        fun onShowQuestionnaire()
        fun isAudioMode(): Boolean
        fun onChangeAudioMode(isAudioMode: Boolean)
        fun currentBitRateIndex(): Int
        fun supportBitRates(): List<PLVDefinitionVO>
        fun onChangeBitRate(bitRate: PLVDefinitionVO)
        fun linesCount(): Int
        fun currentLineIndex(): Int
        fun onChangeLine(index: Int)
        fun currentSpeed(): Float
        fun onChangeSpeed(newSpeed: Float)
        fun isLowLatencyMode(): Boolean
        fun onChangeLowLatencyMode(isLowLatency: Boolean)
        fun isMediaPlaying(): Boolean
        fun isJoinRtcChannel(): Boolean
        fun isJoinLinkMic(): Boolean
        fun onChangeChatMessageFilterType(filterType: PLVLWChatMessageFilterType)
        fun onShowJobDetail(param: PLVShowJobDetailEvent?)
        fun onShowProductDetail(param: PLVShowProductDetailEvent?)
        fun onShowOpenLink()
        fun onCallInteractDynamicAction(payload: String)
        fun canShowFloatingWindowStatus(): Boolean
        fun onClickLikesIcon(likesCount: Long)
        fun getVideoCurrentPosition(): Int
    }
}