package com.easefun.polyv.livewatch.scenes

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.text.TextUtils
import android.util.AttributeSet
import android.util.Pair
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.ViewStub
import android.widget.FrameLayout
import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager
import com.easefun.polyv.livecommon.module.data.PLVStatefulData
import com.easefun.polyv.livecommon.module.modules.interact.PLVInteractLayout2.OnOpenInsideWebViewListener
import com.easefun.polyv.livecommon.module.modules.interact.PLVInteractLayout2.OpenUrlParam
import com.easefun.polyv.livecommon.module.modules.player.PLVPlayerState
import com.easefun.polyv.livecommon.module.modules.player.PLVPlayerState.IDLE
import com.easefun.polyv.livecommon.module.modules.player.PLVPlayerState.LIVE_END
import com.easefun.polyv.livecommon.module.modules.player.PLVPlayerState.LIVE_STOP
import com.easefun.polyv.livecommon.module.modules.player.PLVPlayerState.NO_LIVE
import com.easefun.polyv.livecommon.module.modules.player.PLVPlayerState.PREPARED
import com.easefun.polyv.livecommon.module.modules.player.floating.PLVFloatingPlayerManager
import com.easefun.polyv.livecommon.module.modules.player.playback.prsenter.data.PLVPlayInfoVO
import com.easefun.polyv.livecommon.module.modules.popover.IPLVPopoverLayout
import com.easefun.polyv.livecommon.module.utils.PLVLanguageUtil
import com.easefun.polyv.livecommon.module.utils.PLVViewSwitcher
import com.easefun.polyv.livecommon.module.utils.PLVWebUtils
import com.easefun.polyv.livecommon.module.utils.listener.IPLVOnDataChangedListener
import com.easefun.polyv.livecommon.module.utils.rotaion.PLVOrientationManager
import com.easefun.polyv.livecommon.ui.widget.PLVSwitchViewAnchorLayout
import com.easefun.polyv.livecommon.ui.widget.menudrawer.PLVMenuDrawer
import com.easefun.polyv.livecommon.ui.widget.menudrawer.Position
import com.easefun.polyv.livewatch.R
import com.easefun.polyv.livewatch.modules.chatroom.content.fragment.PLVLWChatMessageFilterType
import com.easefun.polyv.livewatch.modules.commodity.PLVLWCommodityDetailActivity
import com.easefun.polyv.livewatch.modules.layer.PLVLWBottomLayerLayout
import com.easefun.polyv.livewatch.modules.layer.PLVLWContentLayerLayout
import com.easefun.polyv.livewatch.modules.layer.PLVLWTopLayerLayout
import com.easefun.polyv.livewatch.modules.linkmic.IPLVLWLinkMicLayout
import com.easefun.polyv.livewatch.modules.player.IPLVLWVideoLayout
import com.easefun.polyv.livewatch.modules.player.controller.PLVLWLiveMediaController
import com.easefun.polyv.livewatch.modules.player.floating.PLVLWFloatingWindow
import com.easefun.polyv.livewatch.modules.ppt.IPLVLWPPTView.OnPLVLWLivePPTViewListener
import com.easefun.polyv.livewatch.modules.ppt.enums.PLVLWMarkToolEnums
import com.easefun.polyv.livewatch.ui.listener.PLVOnDoubleTapListener
import com.easefun.polyv.livewatch.ui.listener.PLVOnGestureListener
import com.plv.business.model.video.PLVDefinitionVO
import com.plv.business.model.video.PLVMediaPlayMode
import com.plv.foundationsdk.component.di.PLVDependManager.onScope
import com.plv.foundationsdk.log.PLVCommonLog
import com.plv.foundationsdk.utils.PLVAppUtils
import com.plv.foundationsdk.utils.PLVScreenUtils
import com.plv.linkmic.PLVLinkMicConstant.NetworkQuality
import com.plv.livescenes.document.model.PLVPPTPaintStatus
import com.plv.livescenes.document.model.PLVPPTStatus
import com.plv.livescenes.video.api.IPLVLiveListenerEvent.OnRTCPlayEventListener
import com.plv.socket.event.chat.PLVChatQuoteVO
import com.plv.socket.event.interact.PLVShowJobDetailEvent
import com.plv.socket.event.interact.PLVShowLotteryEvent
import com.plv.socket.event.interact.PLVShowProductDetailEvent
import com.plv.socket.event.interact.PLVShowPushCardEvent
import com.plv.socket.event.redpack.PLVRedPaperEvent
import com.plv.thirdpart.blankj.utilcode.util.ScreenUtils

class PLVLWWatchLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {
    private val TAG = PLVLWWatchLayout::class.java.simpleName
    private lateinit var liveRoomDataManager: IPLVLiveRoomDataManager
    private val bottomLayerLayout by lazy { findViewById<PLVLWBottomLayerLayout>(R.id.plvlw_bottom_layer_layout) }
    private val contentLayerLayout by lazy { findViewById<PLVLWContentLayerLayout>(R.id.plvlw_content_layer_layout) }
    private val topLayerLayout by lazy { findViewById<PLVLWTopLayerLayout>(R.id.plvlw_top_layer_layout) }

    // 悬浮PPT布局 和 播放器布局 的切换器
    private val pptViewSwitcher = PLVViewSwitcher()
    private val floatingWindow: PLVLWFloatingWindow
    private lateinit var gestureScanner: GestureDetector

    // 弹窗布局
    private lateinit var popoverLayout: IPLVPopoverLayout

    init {
        inflate(context, R.layout.plvlw_watch_layout, this)
        floatingWindow = onScope(context).get(PLVLWFloatingWindow::class.java)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            PLVScreenUtils.enterLandscape(context as Activity)
        } else {
            PLVScreenUtils.exitFullScreen(context as Activity)
        }
    }

    // <editor-folder defaultstate="collapsed" desc="对外API">
    fun init(liveRoomDataManager: IPLVLiveRoomDataManager) {
        this.liveRoomDataManager = liveRoomDataManager
        initLiveRoomManager()
        initView()
    }

    fun onSuperTouchEvent(e: MotionEvent?) {
        this.liveRoomDataManager.layoutHost.onSuperTouchEvent(e)
    }

    fun onResume() {
        floatingWindow.hideWhenOnlyShowByGoHome()
    }

    fun onStop() {
        floatingWindow.showByGoHomeWhenEnabled()
    }

    fun onBackPressed(): Boolean {
        if (this.liveRoomDataManager.layoutHost.onBackPressed()) return true
        floatingWindow.showByExitPageWhenEnabled { callback ->
            callback?.run()
            (context as Activity).finish()
        }
        return true
    }

    fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        liveRoomDataManager.layoutHost.onActivityResult(requestCode, resultCode, data)
    }

    fun destroy() {
        PLVFloatingPlayerManager.getInstance().runOnFloatingWindowClosed {
            PLVLanguageUtil.detachLanguageActivity(context as Activity)
            PLVFloatingPlayerManager.getInstance().clear()
            liveRoomDataManager.destroy()
        }
    }
    // </editor-folder>

    // <editor-fold defaultstate="collapsed" desc="初始化 - 直播间数据管理器">
    private fun initLiveRoomManager() {
        // 进行网络请求，获取上报观看热度
        liveRoomDataManager.requestPageViewer()
        // 进行网络请求，获取直播详情数据
        liveRoomDataManager.requestChannelDetail()
        // 进行网络请求，获取功能开关数据
        liveRoomDataManager.requestChannelSwitch()
    }
    // </editor-fold>

    // <editor-folder defaultstate="collapsed" desc="初始化 - 页面UI">
    private fun initView() {
        // 锁定屏幕旋转
        PLVOrientationManager.getInstance().lockOrientation()
        bottomLayerLayout.init(liveRoomDataManager)
        contentLayerLayout.init(liveRoomDataManager)
        initTopLayerLayout()
        bottomLayerLayout.videoLayout.apply {
            if (this.playbackPlayerPresenter != null) {
                contentLayerLayout.playbackPortraitEmbedController.setPlaybackPlayerPresenter(this.playbackPlayerPresenter)
            }
            setMarqueeView(topLayerLayout.marqueeView)
            setPPTView(topLayerLayout.floatingPPTLayout.pptView?.playbackPPTViewToBindInPlayer)
            setFloatPPTView(topLayerLayout.floatingPPTLayout.pptView)
            startPlay()
        }
        bottomLayerLayout.linkMicLayout?.apply {
            setupControlBar(contentLayerLayout.toolBarLayout.toolBarLinkmicIv)
            val liveMediaController = findViewById<PLVLWLiveMediaController>(R.id.plvlw_controller_view)
            setupControlBar(liveMediaController.toolBarLinkmicIv)
            setLogoView(bottomLayerLayout.videoLayout.logoView)
            setupSeparateLinkMicView(topLayerLayout.separateLinkMicView)
            hideAll()
        }
        initPopoverLayout()
        initPPTTurnPageLandLayout()
        initPPTSwitcher()
        initGesture()
        // 数据监听
        observeVideoLayout()
        observeFloatingPPTLayout()
        observeLinkMicLayout()
        observeContentLayerLayout()
    }

    private fun initTopLayerLayout() {
        topLayerLayout.init(liveRoomDataManager)
    }

    private fun initPopoverLayout() {
        // 弹窗布局(包括积分打赏、互动应用)
        val floatViewStub = findViewById<ViewStub>(R.id.plvlw_popover_layout)
        popoverLayout = floatViewStub.inflate() as IPLVPopoverLayout
        popoverLayout.init(liveRoomDataManager)
        popoverLayout.setOnPointRewardListener { enable ->
            liveRoomDataManager.pointRewardEnableData.postValue(PLVStatefulData.success(enable))
        }
        popoverLayout.setOnOpenInsideWebViewListener(object : OnOpenInsideWebViewListener {
            override fun onOpenWithParam(isLandscape: Boolean): OpenUrlParam {
                val containerView = findViewById<ViewGroup>(R.id.plvlw_popup_container)
                return OpenUrlParam((containerView.height * 0.3f).toInt(), containerView);
            }

            override fun onClosed() {
            }
        })
        popoverLayout.setOnClickProductListener { link ->
            if (!TextUtils.isEmpty(link)) {
                PLVLWCommodityDetailActivity.start(context, link)
            }
        }
        popoverLayout.interactLayout.updateOrientationLock(true)
    }

    private fun initPPTTurnPageLandLayout() {
        bottomLayerLayout.videoLayout.onTurnPageLayoutChange(!topLayerLayout.floatingPPTLayout.isPPTInFloatingLayout)
    }

    private fun initPPTSwitcher() {
        // 注册 悬浮PPT布局 和 播放器布局 的切换器
        pptViewSwitcher.registerSwitchView(topLayerLayout.floatingPPTLayout.pptSwitchView, bottomLayerLayout.videoLayout.playerSwitchView)
    }

    private fun initGesture() {
        gestureScanner = GestureDetector(context, object : PLVOnGestureListener {
            override fun onDown(e: MotionEvent?): Boolean {
                return true
            }

            override fun onShowPress(e: MotionEvent?) {
                PLVCommonLog.d(TAG, "onShowPress")
            }

            override fun onSingleTapUp(e: MotionEvent?): Boolean {
                return false
            }

            override fun onScroll(e1: MotionEvent?, e2: MotionEvent?, distanceX: Float, distanceY: Float): Boolean {
                PLVCommonLog.d(TAG, "onScroll")
                return false
            }

            override fun onLongPress(e: MotionEvent?) {
                PLVCommonLog.d(TAG, "onLongPress")
            }

            override fun onFling(e1: MotionEvent?, e2: MotionEvent?, velocityX: Float, velocityY: Float): Boolean {
                return false
            }
        })
        gestureScanner.setOnDoubleTapListener(object : PLVOnDoubleTapListener {
            override fun onSingleTapConfirmed(e: MotionEvent?): Boolean {
                if (bottomLayerLayout.videoLayout.isSubVideoViewShow) {
                    if (bottomLayerLayout.videoLayout.subVideoViewHerf.isNotEmpty()) {
                        PLVWebUtils.openWebLink(bottomLayerLayout.videoLayout.subVideoViewHerf, context)
                    }
                    return true
                }/* else {
                    if (!bottomLayerLayout.videoLayout.isSubVideoViewShow) {
                        if (bottomLayerLayout.linkMicLayout?.isJoinChannel != true && !bottomLayerLayout.videoLayout.isPlaying) {
                            videoResume()
                        }
                    }
                }*/
                return false
            }

            override fun onDoubleTap(e: MotionEvent?): Boolean {
                if (bottomLayerLayout.videoLayout.isSubVideoViewShow) {
                    return true
                }
                if (bottomLayerLayout.linkMicLayout == null || (bottomLayerLayout.linkMicLayout?.isJoinChannel != true && bottomLayerLayout.linkMicLayout?.isPlayRtcAsMixStream != true)) {
                    bottomLayerLayout.videoLayout.changePlayPause()
                } else {
                    if (bottomLayerLayout.linkMicLayout?.isPausing == true) {
                        bottomLayerLayout.linkMicLayout?.resume()
                    } else {
                        bottomLayerLayout.linkMicLayout?.pause()
                    }
                }
                bottomLayerLayout.videoLayout.updatePlayCenterView()
                return true
            }

            override fun onDoubleTapEvent(e: MotionEvent?): Boolean {
                return true
            }
        })
        contentLayerLayout.contentViewPager.setOnTouchListener { v, event ->
            val needGesture = bottomLayerLayout.linkMicLayout?.isJoinChannel != true
                    && bottomLayerLayout.videoLayout.isFullScreenStyle
                    && topLayerLayout.floatingPPTLayout.isPPTInFloatingLayout
            if (!needGesture) {
                false
            } else gestureScanner.onTouchEvent(event)
        }
    }
    // </editor-folder>

    // <editor-folder defaultstate="collapsed" desc="数据监听 - 播放器">
    private fun observeVideoLayout() {
        // 设置view事件监听器
        bottomLayerLayout.videoLayout.setOnViewActionListener(object : IPLVLWVideoLayout.OnViewActionListener {
            override fun onClickShowOrHideSubTab(toShow: Boolean) {
                if (liveRoomDataManager.config.isLive) {
                    if (bottomLayerLayout.linkMicLayout?.isJoinChannel == true) {
                        if (toShow) {
                            bottomLayerLayout.linkMicLayout?.showAll()
                        } else {
                            bottomLayerLayout.linkMicLayout?.hideLinkMicList()
                        }
                    } else {
                        if (toShow) {
                            topLayerLayout.floatingPPTLayout.show()
                        } else {
                            topLayerLayout.floatingPPTLayout.hide()
                        }
                    }
                } else {
                    if (toShow) {
                        topLayerLayout.floatingPPTLayout.show()
                    } else {
                        topLayerLayout.floatingPPTLayout.hide()
                    }
                }
            }

            override fun onShowMediaController(show: Boolean) {
            }

            override fun onSendChatMessageAction(message: String, chatQuoteVO: PLVChatQuoteVO?): Pair<Boolean, Int>? {
                return null
            }

            override fun getChatQuoteContent(): PLVChatQuoteVO? {
                return null
            }

            override fun onCloseChatQuote() {

            }

            override fun onShowBulletinAction() {
                if (liveRoomDataManager.config.isLive) {
                    popoverLayout.interactLayout.showBulletin()
                }
            }

            override fun onShowRewardAction() {
                if (liveRoomDataManager.config.isLive) {
                    popoverLayout.rewardView.showPointRewardDialog(true)
                }
            }

            override fun onSendLikesAction() {
            }

            override fun onPPTTurnPage(type: String) {
                topLayerLayout.floatingPPTLayout.pptView?.turnPagePPT(type)
            }

            override fun onWatchLowLatency(watchLowLatency: Boolean) {
                topLayerLayout.floatingPPTLayout.setIsLowLatencyWatch(watchLowLatency)
                bottomLayerLayout.linkMicLayout?.setWatchLowLatency(watchLowLatency)
            }

            override fun onRtcPauseResume(toPause: Boolean) {
                if (toPause) {
                    bottomLayerLayout.linkMicLayout?.pause()
                } else {
                    bottomLayerLayout.linkMicLayout?.resume()
                }
            }

            override fun isRtcPausing(): Boolean {
                return bottomLayerLayout.linkMicLayout?.isPausing == true
            }

            override fun onPaintModeChanged(isInPaintMode: Boolean) {
                if (isInPaintMode && bottomLayerLayout.linkMicLayout?.isMediaShowInLinkMicList == true) {
                    bottomLayerLayout.linkMicLayout?.switchMediaToMainScreen()
                }
                topLayerLayout.floatingPPTLayout.pptView?.notifyPaintModeStatus(isInPaintMode)
            }

            override fun onPaintMarkToolChanged(markTool: PLVLWMarkToolEnums.MarkTool) {
                topLayerLayout.floatingPPTLayout.pptView?.notifyPaintMarkToolChanged(markTool)
            }

            override fun onPaintMarkToolColorChanged(color: PLVLWMarkToolEnums.Color) {
                topLayerLayout.floatingPPTLayout.pptView?.notifyPaintMarkToolColorChanged(color)
            }

            override fun onPaintUndo() {
                topLayerLayout.floatingPPTLayout.pptView?.notifyUndoLastPaint()
            }

            override fun onFinishChangeTextContent(content: String) {
                topLayerLayout.floatingPPTLayout.pptView?.notifyPaintUpdateTextContent(content)
            }

            override fun onShowJobDetail(param: PLVShowJobDetailEvent) {
                popoverLayout.interactLayout.onShowJobDetail(param)
            }

            override fun onShowLandscapeMemberList() {

            }

            override fun isPlayRtcAsMixStream(): Boolean {
                return bottomLayerLayout.linkMicLayout?.isPlayRtcAsMixStream == true
            }

            override fun isRtcMixStreamPlaying(): Boolean {
                return bottomLayerLayout.linkMicLayout?.isPlayRtcAsMixStream == true && bottomLayerLayout.linkMicLayout?.isPausing != true
            }
        })

        // 当前页面 监听 播放器数据中的PPT是否显示状态
        bottomLayerLayout.videoLayout.addOnPPTShowStateListener(IPLVOnDataChangedListener<Boolean?> { isPptVisible ->
            if (isPptVisible == null) {
                return@IPLVOnDataChangedListener
            }
            topLayerLayout.floatingPPTLayout.setServerEnablePPT(isPptVisible)
        })

        // 监听播放状态
        bottomLayerLayout.videoLayout.addOnPlayerStateListener(IPLVOnDataChangedListener<PLVPlayerState?> { playerState ->
            if (playerState == null) {
                return@IPLVOnDataChangedListener
            }
            if (liveRoomDataManager.config.isLive) {
                // 处理直播播放状态
                when (playerState) {
                    PREPARED -> {
                        topLayerLayout.floatingPPTLayout.show()
                        bottomLayerLayout.linkMicLayout?.showAll()
                        floatingWindow.updateWhenPlayerPrepared(true)
                    }

                    LIVE_STOP -> {
                        if (liveRoomDataManager.config.isPPTChannelType) {
                            // 对于三分屏频道，直播结束，将PPT和播放器各自切回到各自的位置
                            if (!topLayerLayout.floatingPPTLayout.isPPTInFloatingLayout()) {
                                pptViewSwitcher.switchView()
                            }
                        }
                        topLayerLayout.floatingPPTLayout.hide()
                        bottomLayerLayout.linkMicLayout?.setLiveEnd()
                        bottomLayerLayout.linkMicLayout?.hideAll()
                    }

                    NO_LIVE, LIVE_END -> {
                        if (liveRoomDataManager.config.isPPTChannelType) {
                            // 对于三分屏频道，直播结束，将PPT和播放器各自切回到各自的位置
                            if (!topLayerLayout.floatingPPTLayout.isPPTInFloatingLayout()) {
                                pptViewSwitcher.switchView()
                            }
                        }
                        topLayerLayout.floatingPPTLayout.hide()
                        bottomLayerLayout.linkMicLayout?.setLiveEnd()
                        bottomLayerLayout.linkMicLayout?.hideAll()
                        floatingWindow.updateWhenPlayerPrepared(false)
                    }

                    else -> {}
                }
            } else {
                // 处理回放播放状态
                when (playerState) {
                    PREPARED -> {
                        topLayerLayout.floatingPPTLayout.show()
                        floatingWindow.updateWhenPlayerPrepared(true)
                    }

                    IDLE -> topLayerLayout.floatingPPTLayout.hide()
                    else -> {}
                }
            }
            contentLayerLayout.onPlayerStateChanged(playerState)
        })
        if (liveRoomDataManager.config.isLive) {
            // 监听回放回调：
            // 当前页面 监听 播放器数据中的连麦的->是否开启状态，连麦类型
            bottomLayerLayout.videoLayout.addOnLinkMicStateListener(object : IPLVOnDataChangedListener<Pair<Boolean, Boolean>?> {
                override fun onChanged(linkMicState: Pair<Boolean, Boolean>?) {
                    if (linkMicState == null) {
                        return
                    }
                    val isLinkMicOpen = linkMicState.first
                    val isAudio = linkMicState.second
                    if (!isLinkMicOpen) {
                        floatingWindow.updateWhenJoinRequestLinkMic(false)
                    }
                    bottomLayerLayout.linkMicLayout?.setIsAudio(isAudio)
                    bottomLayerLayout.linkMicLayout?.setIsTeacherOpenLinkMic(isLinkMicOpen)
                }
            })
            // 当前页面 监听 播放器数据中的sei数据
            bottomLayerLayout.videoLayout.addOnSeiDataListener(IPLVOnDataChangedListener<Long?> { aLong ->
                if (aLong == null) {
                    return@IPLVOnDataChangedListener
                }
                topLayerLayout.floatingPPTLayout.pptView?.sendSEIData(aLong)
            })
            bottomLayerLayout.videoLayout.setOnRTCPlayEventListener(object : OnRTCPlayEventListener {
                override fun onRTCLiveStart() {
                    bottomLayerLayout.linkMicLayout?.setLiveStart()
                }

                override fun onRTCLiveEnd() {
                    bottomLayerLayout.linkMicLayout?.setLiveEnd()
                }
            })
        } else {
            // 监听回放回调：
            bottomLayerLayout.videoLayout.addOnPlayInfoVOListener(IPLVOnDataChangedListener<PLVPlayInfoVO?> { plvPlayInfoVO ->
                if (plvPlayInfoVO == null) {
                    return@IPLVOnDataChangedListener
                }
                // 将当前回放视频的进度保存到PPT中
                topLayerLayout.floatingPPTLayout.pptView?.setPlaybackCurrentPosition(plvPlayInfoVO.position)
                contentLayerLayout.tabContentLayout.previousPlaybackPresenter?.updatePlaybackCurrentPosition(plvPlayInfoVO)
            })
            bottomLayerLayout.videoLayout.addOnSeekCompleteListener(IPLVOnDataChangedListener<Int?> { integer ->
                if (integer == null) {
                    return@IPLVOnDataChangedListener
                }
            })
        }
    }
    // </editor-folder>

    // <editor-folder defaultstate="collapsed" desc="数据监听 - PPT">
    private fun observeFloatingPPTLayout() {
        // 设置悬浮窗点击监听器
        topLayerLayout.floatingPPTLayout.setOnFloatingViewClickListener {
            pptViewSwitcher.switchView()
            initPPTTurnPageLandLayout()
        }
        // 设置关闭悬浮窗的点击监听器
        topLayerLayout.floatingPPTLayout.setOnClickCloseListener {
            bottomLayerLayout.videoLayout.updateOnClickCloseFloatingView()
        }
        if (liveRoomDataManager.config.isLive) {
            // 设置直播PPT事件监听器
            topLayerLayout.floatingPPTLayout.pptView?.initLivePPT(object : OnPLVLWLivePPTViewListener {
                override fun onLiveSwitchPPTViewLocation(toMainScreen: Boolean) {
                    if (!liveRoomDataManager.config.isPPTChannelType) {
                        return
                    }
                    // ppt翻页控件显示隐藏处理
                    bottomLayerLayout.videoLayout.onTurnPageLayoutChange(toMainScreen)
                    if (bottomLayerLayout.linkMicLayout?.isJoinChannel == false) {
                        if (toMainScreen) {
                            if (!pptViewSwitcher.isViewSwitched) {
                                pptViewSwitcher.switchView()
                            }
                        } else {
                            if (pptViewSwitcher.isViewSwitched) {
                                pptViewSwitcher.switchView()
                            }
                        }
                    }
                }

                override fun onLiveChangeToLandscape(toLandscape: Boolean) {
                    if (toLandscape) {
                        PLVOrientationManager.getInstance().setLandscape(context as Activity)
                    } else {
                        PLVOrientationManager.getInstance().setPortrait(context as Activity)
                    }
                }

                override fun onLiveStartOrPauseVideoView(toStart: Boolean) {
                    if (toStart) {
                        bottomLayerLayout.videoLayout.startPlay()
                    } else {
                        bottomLayerLayout.videoLayout.stop()
                    }
                }

                override fun onLiveRestartVideoView() {
                    bottomLayerLayout.videoLayout.startPlay()
                }

                override fun onLiveBackTopActivity() {
                    if (ScreenUtils.isLandscape()) {
                        PLVOrientationManager.getInstance().setPortrait(context as Activity)
                    } else {
                        (context as Activity).finish()
                    }
                }

                override fun onLivePPTStatusChange(plvpptStatus: PLVPPTStatus) {
                    // 更新PPT状态
                    bottomLayerLayout.videoLayout.updatePPTStatusChange(plvpptStatus)
                }

                override fun onPaintEditText(paintStatus: PLVPPTPaintStatus) {
                    bottomLayerLayout.videoLayout.onPaintEditText(paintStatus)
                }
            })
        } else {
            // 设置回放PPT事件监听
            topLayerLayout.floatingPPTLayout.pptView?.initPlaybackPPT { toMainScreen ->
                if (toMainScreen) {
                    if (!pptViewSwitcher.isViewSwitched) {
                        pptViewSwitcher.switchView()
                    }
                } else {
                    if (pptViewSwitcher.isViewSwitched) {
                        pptViewSwitcher.switchView()
                    }
                }
            }
        }
    }
    // </editor-folder>

    // <editor-folder defaultstate="collapsed" desc="数据监听 - 连麦">
    private fun observeLinkMicLayout() {
        // 连麦 View 和主屏幕的切换器
        val linkMicItemSwitcher = PLVViewSwitcher()
        // 设置连麦布局监听器
        bottomLayerLayout.linkMicLayout?.setOnPLVLinkMicLayoutListener(object : IPLVLWLinkMicLayout.OnPLVLinkMicLayoutListener {
            override fun onRequireMixStreamVideoContainer(): ViewGroup? {
                return bottomLayerLayout.videoLayout.rtcMixStreamContainer
            }

            override fun onStartRtcWatch() {
                // 更新PPT的延迟时间为0
                topLayerLayout.floatingPPTLayout.pptView?.notifyStartRtcWatch()
                // 更新播放器布局
                bottomLayerLayout.videoLayout.updateWhenStartRtcWatch(bottomLayerLayout.linkMicLayout?.landscapeWidth ?: 0)
            }

            override fun onStopRtcWatch() {
                // 重置PPT延迟时间
                topLayerLayout.floatingPPTLayout.pptView?.notifyStopRtcWatch()
                // 更新播放器布局
                bottomLayerLayout.videoLayout.updateWhenLeaveRtcWatch()
            }

            override fun onStartPureRtcWatch() {
                if (liveRoomDataManager.config.isPPTChannelType) {
                    // 对于三分屏频道，如果PPT此时还在悬浮窗，则将PPT从悬浮窗切到主屏幕，将播放器从主屏幕切到悬浮窗
                    if (topLayerLayout.floatingPPTLayout.isPPTInFloatingLayout) {
                        pptViewSwitcher.switchView()
                        bottomLayerLayout.linkMicLayout?.notifySwitchedPptToMainScreenOnJoinChannel()
                    }
                }
                // 隐藏悬浮窗
                topLayerLayout.floatingPPTLayout.hide()
            }

            override fun onStopPureRtcWatch() {
                // 显示悬浮窗
                topLayerLayout.floatingPPTLayout.show()
            }

            override fun onChannelLinkMicOpenStatusChanged(isOpen: Boolean) {
                bottomLayerLayout.videoLayout.updateWhenLinkMicOpenStatusChanged(isOpen)
                if (!isOpen) {
                    floatingWindow.updateWhenJoinRequestLinkMic(false)
                }
            }

            override fun onRequestJoinLinkMic() {
                bottomLayerLayout.videoLayout.updateWhenRequestJoinLinkMic(true)
                floatingWindow.updateWhenJoinRequestLinkMic(true)
            }

            override fun onCancelRequestJoinLinkMic() {
                bottomLayerLayout.videoLayout.updateWhenRequestJoinLinkMic(false)
                floatingWindow.updateWhenJoinRequestLinkMic(false)
            }

            override fun onJoinLinkMic() {
                bottomLayerLayout.videoLayout.updateWhenJoinLinkMic()
                floatingWindow.updateWhenJoinLinkMic(true)
            }

            override fun onLeaveLinkMic() {
                bottomLayerLayout.videoLayout.updateWhenLeaveLinkMic()
                floatingWindow.updateWhenJoinLinkMic(false)
            }

            override fun onShowLandscapeRTCLayout(show: Boolean) {
                if (show) {
                    bottomLayerLayout.videoLayout.setShowLandscapeRTCLayout()
                } else {
                    bottomLayerLayout.videoLayout.setHideLandscapeRTCLayout()
                }
            }

            override fun onNetworkQuality(quality: NetworkQuality) {
                bottomLayerLayout.videoLayout.acceptNetworkQuality(quality)
            }

            override fun onCheckLinkMicItemSwitcher() {
                if (linkMicItemSwitcher.isViewSwitched) {
                    linkMicItemSwitcher.switchView()
                }
            }

            override fun onChangeTeacherLocation(viewSwitcher: PLVViewSwitcher, switchView: PLVSwitchViewAnchorLayout) {
                viewSwitcher.registerSwitchView(switchView, bottomLayerLayout.videoLayout.playerSwitchView)
                viewSwitcher.switchView()
                bottomLayerLayout.videoLayout.playerSwitchView.post {
                    // 兼容 constraint-layout 升级到 2.0.0+ 出现的无延迟黑屏问题
                    bottomLayerLayout.videoLayout.playerSwitchView?.requestLayout()
                }
            }

            override fun onClickSwitchWithMediaOnce(switchView: PLVSwitchViewAnchorLayout) {
                linkMicItemSwitcher.registerSwitchView(switchView, bottomLayerLayout.videoLayout.getPlayerSwitchView())
                linkMicItemSwitcher.switchView()
                checkMediaViewPosition()
            }

            override fun onClickSwitchWithMediaTwice(switchViewHasMedia: PLVSwitchViewAnchorLayout, switchViewGoMainScreen: PLVSwitchViewAnchorLayout) {
                // 先将PPT从连麦列表切到主屏幕
                linkMicItemSwitcher.registerSwitchView(switchViewHasMedia, bottomLayerLayout.videoLayout.playerSwitchView)
                linkMicItemSwitcher.switchView()

                // 再将要切到主屏幕的item和PPT交换位置
                linkMicItemSwitcher.registerSwitchView(switchViewGoMainScreen, bottomLayerLayout.videoLayout.playerSwitchView)
                linkMicItemSwitcher.switchView()
                checkMediaViewPosition()
            }

            override fun onRTCPrepared() {
                bottomLayerLayout.videoLayout.notifyRTCPrepared()
            }

            override fun isInPaintMode(): Boolean {
                return bottomLayerLayout.videoLayout.isInPaintMode
            }

            private fun checkMediaViewPosition() {
                PLVAppUtils.postToMainThread {
                    bottomLayerLayout.linkMicLayout?.isMediaShowInLinkMicList?.let { bottomLayerLayout.videoLayout.notifyMediaLayoutPosition(it) }
                }
            }
        })
    }
    // </editor-folder>

    private fun observeContentLayerLayout() {
        contentLayerLayout.setOnViewActionListener(object : PLVLWContentLayerLayout.OnViewActionListener {
            override fun onReceiveRedPaper(event: PLVRedPaperEvent) {
                popoverLayout.interactLayout.receiveRedPaper(event)
            }

            override fun onOpenRewardLayout() {
                popoverLayout.rewardView.showPointRewardDialog(true)
            }

            override fun onShowAnnouncement() {
                popoverLayout.interactLayout.showBulletin()
            }

            override fun onChangeVideoVidAction(vid: String, fileId: String) {
                bottomLayerLayout.videoLayout.updatePlayBackVideVidAndPlay(vid, fileId)
            }

            override fun onSeekToAction(progress: Int) {
                bottomLayerLayout.videoLayout.seekTo(progress * 1000, bottomLayerLayout.videoLayout.duration)
            }

            override fun onShowCardPush(event: PLVShowPushCardEvent) {
                popoverLayout.interactLayout.showCardPush(event)
            }

            override fun onShowLottery(event: PLVShowLotteryEvent) {
                popoverLayout.interactLayout.showLottery(event)
            }

            override fun onShowQuestionnaire() {
                popoverLayout.interactLayout.showQuestionnaire()
            }

            override fun isAudioMode(): Boolean {
                return bottomLayerLayout.videoLayout.mediaPlayMode == PLVMediaPlayMode.MODE_AUDIO
            }

            override fun onChangeAudioMode(isAudioMode: Boolean) {
                bottomLayerLayout.videoLayout.changeMediaPlayMode(if (isAudioMode) PLVMediaPlayMode.MODE_AUDIO else PLVMediaPlayMode.MODE_VIDEO)
            }

            override fun currentBitRateIndex(): Int {
                return bottomLayerLayout.videoLayout.bitratePos
            }

            override fun supportBitRates(): List<PLVDefinitionVO> {
                return bottomLayerLayout.videoLayout.bitrateVO ?: emptyList()
            }

            override fun onChangeBitRate(bitRate: PLVDefinitionVO) {
                bottomLayerLayout.videoLayout.changeBitRate(supportBitRates().indexOf(bitRate))
            }

            override fun linesCount(): Int {
                return bottomLayerLayout.videoLayout.linesCount
            }

            override fun currentLineIndex(): Int {
                return bottomLayerLayout.videoLayout.linesPos
            }

            override fun onChangeLine(index: Int) {
                bottomLayerLayout.videoLayout.changeLines(index)
            }

            override fun currentSpeed(): Float {
                return bottomLayerLayout.videoLayout.speed
            }

            override fun onChangeSpeed(newSpeed: Float) {
                bottomLayerLayout.videoLayout.speed = newSpeed
            }

            override fun isLowLatencyMode(): Boolean {
                return bottomLayerLayout.videoLayout.isCurrentLowLatencyMode
            }

            override fun onChangeLowLatencyMode(isLowLatency: Boolean) {
                bottomLayerLayout.videoLayout.switchLowLatencyMode(isLowLatency)
            }

            override fun isMediaPlaying(): Boolean {
                return bottomLayerLayout.videoLayout.isPlaying
            }

            override fun isJoinRtcChannel(): Boolean {
                return bottomLayerLayout.linkMicLayout?.isJoinChannel ?: false
            }

            override fun isJoinLinkMic(): Boolean {
                return bottomLayerLayout.linkMicLayout?.isJoinLinkMic ?: false
            }

            override fun onChangeChatMessageFilterType(filterType: PLVLWChatMessageFilterType) {
                bottomLayerLayout.videoLayout.setChatMessageFilterType(filterType)
            }

            override fun onShowJobDetail(param: PLVShowJobDetailEvent?) {
                popoverLayout.interactLayout.onShowJobDetail(param)
            }

            override fun onShowProductDetail(param: PLVShowProductDetailEvent?) {
                if (param == null) return
                popoverLayout.productDetailLayout.showProductDetail(param.productId)
            }

            override fun onShowOpenLink() {
                popoverLayout.interactLayout.onShowOpenLink()
            }

            override fun onCallInteractDynamicAction(payload: String) {
                popoverLayout.interactLayout.onCallDynamicFunction(payload)
            }

            override fun canShowFloatingWindowStatus(): Boolean {
                return floatingWindow.canShowFloatingWindowStatus()
            }

            override fun onClickLikesIcon(likesCount: Long) {
                topLayerLayout.onClickLikesIcon(likesCount)
            }

            override fun getVideoCurrentPosition(): Int {
                return bottomLayerLayout.videoLayout.videoCurrentPosition
            }
        })
    }
}

@JvmSynthetic
internal fun Context.showPopupMenu(
    view: View,
    position: Position,
    size: Int,
    onDrawerStateChange: PLVMenuDrawer.OnDrawerStateChangeListener? = null,
    onClosed: (() -> Unit)? = null
): PLVMenuDrawer {
    val activity = this as PLVLWWatchActivity
    val menuDrawer = PLVMenuDrawer.attach(
        activity,
        PLVMenuDrawer.Type.OVERLAY,
        position,
        PLVMenuDrawer.MENU_DRAG_CONTAINER,
        activity.findViewById(R.id.plvlw_popup_container)
    ).apply {
        menuView = view
        menuSize = size
        touchMode = PLVMenuDrawer.TOUCH_MODE_BEZEL
        drawOverlay = false
        setDropShadowEnabled(false)
        setOnDrawerStateChangeListener(object : PLVMenuDrawer.OnDrawerStateChangeListener {
            override fun onDrawerStateChange(oldState: Int, newState: Int) {
                if (newState == PLVMenuDrawer.STATE_CLOSED) {
                    this@apply.detachToContainer()
                    view.setTag(R.id.plv_menu_drawer_instance_tag, null)
                }
                onDrawerStateChange?.onDrawerStateChange(oldState, newState)
                if (newState == PLVMenuDrawer.STATE_CLOSED) {
                    onClosed?.invoke()
                }
            }

            override fun onDrawerSlide(openRatio: Float, offsetPixels: Int) {
                onDrawerStateChange?.onDrawerSlide(openRatio, offsetPixels)
            }
        })
    }

    menuDrawer.openMenu()
    view.setTag(R.id.plv_menu_drawer_instance_tag, menuDrawer)
    return menuDrawer
}

@JvmSynthetic
internal fun Context.hidePopupMenu(view: View) {
    val menuDrawer = view.getTag(R.id.plv_menu_drawer_instance_tag) as? PLVMenuDrawer
    menuDrawer?.closeMenu()
}
