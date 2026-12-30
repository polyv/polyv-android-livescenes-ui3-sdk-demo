package com.easefun.polyv.livewatch.modules.player.controller

import android.app.Activity
import android.arch.lifecycle.LifecycleOwner
import android.arch.lifecycle.Observer
import android.content.Context
import android.content.res.Configuration
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.View.OnClickListener
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.MediaController.MediaPlayerControl
import com.easefun.polyv.livecommon.module.config.PLVLiveScene.PORTRAIT
import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager
import com.easefun.polyv.livecommon.module.modules.player.PLVPlayerState.PREPARED
import com.easefun.polyv.livecommon.module.modules.player.floating.PLVFloatingPlayerManager
import com.easefun.polyv.livecommon.module.modules.player.live.contract.IPLVLivePlayerContract.ILivePlayerPresenter
import com.easefun.polyv.livecommon.module.modules.player.live.enums.PLVLiveStateEnum
import com.easefun.polyv.livecommon.module.modules.player.live.presenter.data.PLVPlayInfoVO
import com.easefun.polyv.livecommon.module.utils.PLVToast.Builder
import com.easefun.polyv.livecommon.module.utils.layout.PLVFrameLayout
import com.easefun.polyv.livecommon.module.utils.rotaion.PLVOrientationManager
import com.easefun.polyv.livescenes.video.PolyvLiveVideoView
import com.easefun.polyv.livewatch.R
import com.easefun.polyv.livewatch.R.string
import com.easefun.polyv.livewatch.modules.chatroom.widget.PLVLWRewardMessageLayout
import com.easefun.polyv.livewatch.modules.content.interactsidebar.PLVLWInteractSideBarLayout
import com.easefun.polyv.livewatch.modules.content.interactsidebar.product.PLVLWProductPushCardLayout
import com.easefun.polyv.livewatch.modules.content.interacttopbar.PLVLWInteractTopBarLayout
import com.easefun.polyv.livewatch.modules.content.teacherinfo.PLVLWTeacherInfoLayout
import com.easefun.polyv.livewatch.modules.content.toolbar.PLVLWToolBarLayout
import com.easefun.polyv.livewatch.modules.player.controller.IPLVLWLiveMediaController.OnViewActionListener
import com.easefun.polyv.livewatch.modules.player.danmu.PLVLWDanmuWrapper
import com.easefun.polyv.livewatch.modules.player.widget.PLVLWPPTTurnPageLayout
import com.easefun.polyv.livewatch.modules.player.widget.PLVLWTopBarLayout
import com.plv.livescenes.access.PLVUserAbility.LIVE_DOCUMENT_ALLOW_USE_PAINT_ON_LINKMIC
import com.plv.livescenes.access.PLVUserAbilityManager
import com.plv.livescenes.access.PLVUserAbilityManager.OnUserAbilityChangedListener
import com.plv.livescenes.document.model.PLVPPTStatus
import com.plv.thirdpart.blankj.utilcode.util.ScreenUtils
import java.lang.ref.WeakReference

class PLVLWLiveMediaController @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVFrameLayout(context, attrs, defStyleAttr), IPLVLWLiveMediaController, OnClickListener {
    // 非全屏UI
    private val parentPortLayout by lazy { findViewById<ViewGroup>(R.id.plvlw_parent_port_layout) }
    private val videoScreenSwitchPortIv by lazy { findViewById<ImageView>(R.id.plvlw_video_screen_switch_port_iv) }
    private val videoPausePortIv by lazy { findViewById<ImageView>(R.id.plvlw_video_pause_port_iv) }
    private val videoRefreshPortIv by lazy { findViewById<ImageView>(R.id.plvlw_video_refresh_port_iv) }
    private val danmuSwitchPortIv by lazy { findViewById<ImageView>(R.id.plvlw_danmu_switch_port_iv) }
    private val pptTurnPagePortLayout by lazy { findViewById<PLVLWPPTTurnPageLayout>(R.id.plvlw_video_ppt_turn_page_port_layout) }
    private val controllerEnterPaintPortIv by lazy { findViewById<ImageView>(R.id.plvlw_live_player_controller_enter_paint_port_iv) }

    // 全屏UI
    private val landController by lazy { findViewById<ViewGroup>(R.id.plvlw_land_controller) }
    private val parentLandLayout by lazy { landController.findViewById<ViewGroup>(R.id.plvlw_parent_land_layout) }
    private val teacherInfoLandLayout by lazy { landController.findViewById<PLVLWTeacherInfoLayout>(R.id.plvlw_teacher_info_land_layout) }
    private val videoPauseLandIv by lazy { landController.findViewById<ImageView>(R.id.plvlw_video_pause_land_iv) }
    private val videoRefreshLandIv by lazy { landController.findViewById<ImageView>(R.id.plvlw_video_refresh_land_iv) }
    private val danmuSwitchLandIv by lazy { landController.findViewById<ImageView>(R.id.plvlw_danmu_switch_land_iv) }
    private val danmuSettingLandIv by lazy { landController.findViewById<ImageView>(R.id.plvlw_danmu_setting_land_iv) }
    private val pptTurnPageLandLayout by lazy { landController.findViewById<PLVLWPPTTurnPageLayout>(R.id.plvlw_video_ppt_turn_page_land_layout) }
    private val lockLandIv by lazy { landController.findViewById<ImageView>(R.id.plvlw_lock_land_iv) }
    private val controllerEnterPaintLandIv by lazy { landController.findViewById<ImageView>(R.id.plvlw_live_player_controller_enter_paint_land_iv) }
    private val rewardMessageLayoutLand by lazy { landController.findViewById<PLVLWRewardMessageLayout>(R.id.plvlw_reward_message_layout_land) }
    private val toolBarLayoutLand by lazy { landController.findViewById<PLVLWToolBarLayout>(R.id.plvlw_tool_bar_layout_land) }
    val toolBarLinkmicIv
        get() = toolBarLayoutLand.toolBarLinkmicIv
    private val interactTopBarLayout by lazy { landController.findViewById<PLVLWInteractTopBarLayout>(R.id.plvlw_interact_top_bar_layout) }
    private val interactSideBarLayoutLand by lazy { landController.findViewById<PLVLWInteractSideBarLayout>(R.id.plvlw_interact_side_bar_layout_land) }
    private val productPushCardLayoutLand by lazy { landController.findViewById<PLVLWProductPushCardLayout>(R.id.plvlw_product_push_card_layout_land) }
    private val linkmicFullscreenLandIv by lazy { landController.findViewById<ImageView>(R.id.plvlw_linkmic_fullscreen_land_iv) }
    private val topBarLayoutLand by lazy { landController.findViewById<PLVLWTopBarLayout>(R.id.plvlw_top_bar_layout_land) }

    // 锁屏UI
    private val parentLockLayout by lazy { findViewById<ViewGroup>(R.id.plvlw_parent_lock_layout) }
    private val lockLockIv by lazy { findViewById<ImageView>(R.id.plvlw_lock_lock_iv) }

    // 数据
    private lateinit var livePlayerPresenter: ILivePlayerPresenter

    // 服务端的PPT翻页开关
    private var isServerEnablePptTurnPage = true

    // 主播放器是否正在播放
    private var isMainVideoViewPlaying = false

    // 是否rtc频道观看
    private var isRtcChannelWatch = false

    // 频道是否已经开启连麦
    private var isChannelOpenLinkMic = false

    // 是否连麦状态
    private var isLinkMic = false

    // 是否正在请求加入连麦
    private var isRequestingJoinLinkMic = false

    // rtc观看时是否隐藏刷新按钮
    private var hideRefreshButtonInRtcChannel = false

    // 是否正在画笔模式
    private var isInPaintMode = false

    // 是否满屏样式
    private var isFullScreenStyle = false

    // PPT翻页布局是否可见
    private var isPPTTurnPageLayoutShow = false

    // 当前是否锁屏
    private var isLocked = false

    // view动作监听器
    private var onViewActionListener: OnViewActionListener? = null
    private var userAbilityChangedListener: OnUserAbilityChangedListener? = null

    init {
        inflate(context, R.layout.plvlw_live_controller_layout, this)
        initView()
    }

    private fun initView() {
        // 非全屏UI
        videoScreenSwitchPortIv.setOnClickListener(this)
        videoPausePortIv.setOnClickListener(this)
        videoRefreshPortIv.setOnClickListener(this)
        controllerEnterPaintPortIv.setOnClickListener(this)
        pptTurnPagePortLayout.setOnPPTTurnPageListener { type -> onViewActionListener?.onPPTTurnPage(type) }
        // 全屏UI
        videoPauseLandIv.setOnClickListener(this)
        videoRefreshLandIv.setOnClickListener(this)
        controllerEnterPaintLandIv.setOnClickListener(this)
        pptTurnPageLandLayout.setOnPPTTurnPageListener { type -> onViewActionListener?.onPPTTurnPage(type) }
        lockLandIv.setOnClickListener(this)
        rewardMessageLayoutLand.setMaxConcurrentRewardItemsCount(1)
        linkmicFullscreenLandIv.setOnClickListener(this)
        // 锁屏UI
        lockLockIv.setOnClickListener(this)

        if (ScreenUtils.isPortrait()) setPortraitController() else setLandscapeController()
    }

    override fun setVisibility(visibility: Int) {
        super.setVisibility(if (canShow()) visibility else GONE)
        landController.visibility = getVisibility()
    }

    override fun tag(): String {
        return "live_media_controller"
    }

    override fun onInit(liveRoomDataManager: IPLVLiveRoomDataManager) {
        if (liveRoomDataManager.liveScene == PORTRAIT) {
            updateWhenIsFullScreenStyle(true)
        }
        liveRoomDataManager.layoutHost.landscapeControlBar.postValue(landController)
        teacherInfoLandLayout.init(liveRoomDataManager)
        rewardMessageLayoutLand.init(liveRoomDataManager)
        interactTopBarLayout.init(liveRoomDataManager)
        productPushCardLayoutLand.init(liveRoomDataManager)
        initToolBarLayout()
        initInteractSideBarLayout()
        initTopBarLayout()
        observePaintAbility()
        observeFloatingPlayerShowingState()
        observeLiveRoomData()
    }

    override fun onRelease() {

    }

    override fun onConfigurationChanged(newConfig: Configuration?) {
        super.onConfigurationChanged(newConfig)
        if (ScreenUtils.isPortrait()) setPortraitController() else setLandscapeController()
    }

    override fun hide() {
        if (isLocked) {
            visibility = View.VISIBLE
            setupLockLayoutVisibility(View.GONE)
        } else {
            visibility = View.GONE
        }
        onViewActionListener?.onShow(false)
    }

    override fun isShowing(): Boolean {
        return isShown && (!isLocked || parentLockLayout.visibility == View.VISIBLE)
    }

    override fun setAnchorView(view: View?) {

    }

    override fun setMediaPlayer(player: MediaPlayerControl?) {

    }

    override fun show() {
        if (isLocked) {
            setupLockLayoutVisibility(View.VISIBLE)
        }
        visibility = View.VISIBLE
        onViewActionListener?.onShow(true)
    }

    override fun onPrepared(mp: PolyvLiveVideoView?) {

    }

    override fun onLongBuffering(tip: String?) {

    }

    override fun setLivePlayerPresenter(livePlayerPresenter: ILivePlayerPresenter) {
        this.livePlayerPresenter = livePlayerPresenter
    }

    override fun changePlayPause() {
        getLiveMediaDispatcher().changePlayPause()
    }

    override fun setServerEnablePPT(enable: Boolean) {

    }

    override fun setServerEnablePptTurnPage(enable: Boolean) {
        this.isServerEnablePptTurnPage = enable
        if (!isServerEnablePptTurnPage) {
            pptTurnPagePortLayout.visibility = GONE
            pptTurnPageLandLayout.visibility = GONE
        }
    }

    override fun setTurnPageLayoutStatus(isShow: Boolean) {
        isPPTTurnPageLayoutShow = isShow
        if (!isServerEnablePptTurnPage) {
            isPPTTurnPageLayoutShow = false
        }
        pptTurnPagePortLayout.visibility = if (isPPTTurnPageLayoutShow) VISIBLE else GONE
        pptTurnPageLandLayout.visibility = if (isPPTTurnPageLayoutShow) VISIBLE else GONE

        // ppt在主屏时，不显示非全屏皮肤暂停播放按钮和刷新按钮
        videoPausePortIv.apply {
            alpha = if (isPPTTurnPageLayoutShow || isFullScreenStyle) 0f else 1f
            isClickable = !(isPPTTurnPageLayoutShow || isFullScreenStyle)
        }
        videoRefreshPortIv.apply {
            alpha = if (isPPTTurnPageLayoutShow || isFullScreenStyle) 0f else 1f
            isClickable = !(isPPTTurnPageLayoutShow || isFullScreenStyle)
        }
    }

    override fun setOnViewActionListener(listener: OnViewActionListener?) {
        onViewActionListener = listener
    }

    override fun setVideoName(videoName: String?) {

    }

    override fun updateViewerCount(viewerCount: Long) {

    }

    override fun updateViewerOnlineCount(onlineCount: Int) {

    }

    override fun updateWhenSubVideoViewClick(mainVideoViewPlaying: Boolean) {
        isMainVideoViewPlaying = mainVideoViewPlaying
        videoPausePortIv.visibility = GONE
        videoPauseLandIv.visibility = GONE
        videoRefreshPortIv.visibility = GONE
        videoRefreshLandIv.visibility = GONE

        getLiveMediaDispatcher().updateViewProperties()
    }

    override fun updateWhenVideoViewPrepared() {
        isMainVideoViewPlaying = true
        videoPausePortIv.visibility = VISIBLE
        videoPauseLandIv.visibility = VISIBLE
        videoRefreshPortIv.visibility = VISIBLE
        videoRefreshLandIv.visibility = VISIBLE

        getLiveMediaDispatcher().updateViewProperties()
    }

    override fun updateWhenJoinRtc(isHideRefreshButton: Boolean) {
        isRtcChannelWatch = true
        hideRefreshButtonInRtcChannel = isHideRefreshButton
        getLiveMediaDispatcher().updateViewProperties()
    }

    override fun updateWhenLeaveRtc() {
        isRtcChannelWatch = false
        getLiveMediaDispatcher().updateViewProperties()
    }

    override fun updateWhenRequestJoinLinkMic(isRequestJoinLinkMic: Boolean) {
        isRequestingJoinLinkMic = isRequestJoinLinkMic
        getLiveMediaDispatcher().updateViewProperties()
    }

    override fun updateWhenLinkMicOpenOrClose(isOpenLinkMic: Boolean) {
        if (isChannelOpenLinkMic == isOpenLinkMic) {
            return
        }
        isChannelOpenLinkMic = isOpenLinkMic
        if (!isOpenLinkMic) {
            isRequestingJoinLinkMic = false
            getLiveMediaDispatcher().updateViewProperties()
        }
    }

    override fun updateWhenJoinLinkMic(isHideRefreshButton: Boolean) {
        isLinkMic = true
        isRequestingJoinLinkMic = false
        hideRefreshButtonInRtcChannel = isHideRefreshButton
        getLiveMediaDispatcher().updateViewProperties()
        updatePaintModeEntrance()
        updateLinkmicFullscreen()
    }

    override fun updateWhenLeaveLinkMic() {
        isLinkMic = false
        isRequestingJoinLinkMic = false
        getLiveMediaDispatcher().updateViewProperties()
        updatePaintModeEntrance()
        updateLinkmicFullscreen()
    }

    override fun updateWhenIsFullScreenStyle(isFullScreenStyle: Boolean) {
        this.isFullScreenStyle = isFullScreenStyle
        videoPausePortIv.apply {
            alpha = if (isPPTTurnPageLayoutShow || isFullScreenStyle) 0f else 1f
            isClickable = !(isPPTTurnPageLayoutShow || isFullScreenStyle)
        }
        videoRefreshPortIv.apply {
            alpha = if (isPPTTurnPageLayoutShow || isFullScreenStyle) 0f else 1f
            isClickable = !(isPPTTurnPageLayoutShow || isFullScreenStyle)
        }
        danmuSwitchPortIv.apply {
            alpha = if (isFullScreenStyle) 0f else 1f
            isClickable = !isFullScreenStyle
        }
        videoScreenSwitchPortIv.apply {
            alpha = if (isFullScreenStyle) 0f else 1f
            isClickable = !isFullScreenStyle
        }
        controllerEnterPaintPortIv.apply {
            alpha = if (isFullScreenStyle) 0f else 1f
            isClickable = !isFullScreenStyle
        }
    }

    override fun updateWhenOnlyAudio(isOnlyAudio: Boolean) {

    }

    override fun updateOnClickCloseFloatingView() {

    }

    override fun updatePPTStatusChange(plvpptStatus: PLVPPTStatus?) {
        pptTurnPagePortLayout.updatePageData(plvpptStatus)
        pptTurnPageLandLayout.updatePageData(plvpptStatus)
    }

    override fun showMoreLayout() {

    }

    override fun setupDanmuWrapper(danmuWrapper: PLVLWDanmuWrapper, listener: OnClickListener?) {
        danmuWrapper.addDanmuSwitchLandView(danmuSwitchPortIv)
        danmuWrapper.addDanmuSwitchLandView(danmuSwitchLandIv)
        val danmuSwitchOnClickListener = OnClickListener { v ->
            danmuWrapper.dispatchDanmuSwitchOnClicked(v)
            danmuSettingLandIv.visibility = if (!v.isSelected) VISIBLE else GONE
        }
        danmuSwitchPortIv.setOnClickListener(danmuSwitchOnClickListener)
        danmuSwitchLandIv.setOnClickListener(danmuSwitchOnClickListener)
        danmuWrapper.addDanmuSwitchSettingView(danmuSettingLandIv)
        danmuSettingLandIv.setOnClickListener {
            hide()
            listener?.onClick(it)
        }
    }

    override fun notifyChatroomStatusChanged(isCloseRoomStatus: Boolean, isFocusModeStatus: Boolean) {

    }

    override fun setChatIsDisplayEnabled(isDisplayEnabled: Boolean) {

    }

    override fun updateRewardView(enable: Boolean) {

    }

    override fun notifyPaintModeStatus(isInPaintMode: Boolean) {
        this.isInPaintMode = isInPaintMode
        if (isInPaintMode) {
            hide()
        } else {
            show()
        }
    }

    override fun setShowOnlineCount(showOnlineCount: Boolean) {

    }

    // <editor-folder defaultstate="collapsed" desc="内部API">
    private fun setLandscapeController() {
        post {
            parentPortLayout.visibility = GONE
            setupLockLayoutVisibility(GONE)
            parentLandLayout.visibility = VISIBLE
        }
    }

    private fun setPortraitController() {
        post {
            parentLandLayout.visibility = GONE
            setupLockLayoutVisibility(GONE)
            parentPortLayout.visibility = VISIBLE
        }
    }

    private fun setLockController() {
        post {
            parentLandLayout.visibility = GONE
            parentPortLayout.visibility = GONE
            setupLockLayoutVisibility(VISIBLE)
        }
    }

    private val hideControllerTask = Runnable {
        hide()
    }

    private fun setupLockLayoutVisibility(visibility: Int) {
        if (parentLockLayout.visibility == visibility) {
            return
        }
        parentLockLayout.visibility = visibility
        parentLockLayout.removeCallbacks(hideControllerTask)
        if (visibility == VISIBLE) {
            parentLockLayout.postDelayed(hideControllerTask, 5000)
        }
    }

    private fun canShow(): Boolean {
        return !isInPaintMode
    }

    private fun updatePaintModeEntrance() {
        val showEntrance = isLinkMic && PLVUserAbilityManager.myAbility().hasAbility(LIVE_DOCUMENT_ALLOW_USE_PAINT_ON_LINKMIC)
        controllerEnterPaintPortIv.visibility = if (showEntrance) VISIBLE else GONE
        controllerEnterPaintLandIv.visibility = if (showEntrance) VISIBLE else GONE
    }

    private fun updateLinkmicFullscreen() {
//        linkmicFullscreenLandIv.visibility = if (isLinkMic) VISIBLE else GONE
//        linkmicFullscreenLandIv.isSelected = false;
    }

    private fun initToolBarLayout() {
        toolBarLayoutLand.init(liveRoomDataManager)
        toolBarLayoutLand.hideMoreButton()
        val (listener) = liveRoomDataManager.useViewActionListener(PLVLWToolBarLayout.OnViewActionListener::class.java)
        toolBarLayoutLand.onViewActionListener = listener
    }

    private fun initInteractSideBarLayout() {
        interactSideBarLayoutLand.init(liveRoomDataManager)
        interactSideBarLayoutLand.setOrientation(LinearLayout.HORIZONTAL)
        val (listener) = liveRoomDataManager.useViewActionListener(PLVLWInteractSideBarLayout.OnViewActionListener::class.java)
        interactSideBarLayoutLand.onViewActionListener = listener
    }

    private fun initTopBarLayout() {
        topBarLayoutLand.init(liveRoomDataManager)
        val (listener) = liveRoomDataManager.useViewActionListener(PLVLWToolBarLayout.OnViewActionListener::class.java)
        topBarLayoutLand.onToolBarViewActionListener = listener
        topBarLayoutLand.onViewActionListener = object : PLVLWTopBarLayout.OnViewActionListener {
            override fun onShowMore() {
                toolBarLayoutLand.onShowMore()
            }
        }
    }

    private fun observePaintAbility() {
        PLVUserAbilityManager.myAbility()
            .addUserAbilityChangeListener(WeakReference<OnUserAbilityChangedListener>(OnUserAbilityChangedListener { addedAbilities, removedAbilities ->
                var updatePaintModeEntrance = false
                if (addedAbilities.contains(LIVE_DOCUMENT_ALLOW_USE_PAINT_ON_LINKMIC)) {
                    updatePaintModeEntrance = true
                    Builder.context(context)
                        .setText(string.plv_ppt_allow_use_paint)
                        .show()
                    show()
                }
                if (removedAbilities.contains(LIVE_DOCUMENT_ALLOW_USE_PAINT_ON_LINKMIC)) {
                    updatePaintModeEntrance = true
                    Builder.context(context)
                        .setText(string.plv_ppt_no_allow_use_paint)
                        .show()
                }
                if (updatePaintModeEntrance) {
                    updatePaintModeEntrance()
                }
            }.also { userAbilityChangedListener = it }))
    }

    private fun observeFloatingPlayerShowingState() {
        PLVFloatingPlayerManager.getInstance().floatingViewShowState
            .observe((context as LifecycleOwner), Observer { showing ->
                if (showing == null) {
                    return@Observer
                }
                getLiveMediaDispatcher().updateViewProperties()
            })
    }

    private fun observeLiveRoomData() {
        // 监听 播放器信息
        livePlayerPresenter.data.playInfoVO.observe((context as LifecycleOwner), Observer { playInfoVO ->
            getLiveMediaDispatcher().acceptPlayInfo(playInfoVO)
        })
        liveRoomDataManager.layoutHost.playPauseButtonClick.observe((context as LifecycleOwner), Observer {
            getLiveMediaDispatcher().changePlayPause()
        })
        liveRoomDataManager.layoutHost.refreshButtonClick.observe((context as LifecycleOwner), Observer {
            livePlayerPresenter.restartPlay()
        })
        liveRoomDataManager.liveModuleData.playerState.observe(context as LifecycleOwner, Observer<PLVLiveStateEnum?> { liveStateEnum ->
            if (liveStateEnum == null) {
                return@Observer
            }
            if (liveStateEnum == PLVLiveStateEnum.LIVE) {
                toolBarLayoutLand.onPlayerStateChanged(PREPARED)
            }
        })
    }
    // </editor-folder>

    // <editor-folder defaultstate="collapsed" desc="点击事件">
    override fun onClick(v: View) {
        when (v.id) {
            videoPausePortIv.id, videoPauseLandIv.id -> getLiveMediaDispatcher().changePlayPause()
            videoScreenSwitchPortIv.id -> {
                PLVOrientationManager.getInstance().unlockOrientation()
                PLVOrientationManager.getInstance().setLandscape(context as Activity)
            }

            controllerEnterPaintPortIv.id, controllerEnterPaintLandIv.id -> onViewActionListener?.onEnterPaintMode()
            videoRefreshPortIv.id, videoRefreshLandIv.id -> livePlayerPresenter.restartPlay()
            lockLandIv.id -> {
                PLVOrientationManager.getInstance().lockOrientation()
                setLockController()
                isLocked = true
            }

            lockLockIv.id -> {
                PLVOrientationManager.getInstance().unlockOrientation()
                setLandscapeController()
                isLocked = false
            }
            linkmicFullscreenLandIv.id -> {
                //selected == true时就是隐藏状态，false时是显示状态
                val isNotShowState = linkmicFullscreenLandIv.isSelected
                val isShowState = !isNotShowState
                linkmicFullscreenLandIv.isSelected = isShowState
                onViewActionListener?.onClickShowOrHideSubTab(isNotShowState)
                if (isLinkMic) {
                    Builder.context(context)
                        .setText(string.plv_player_layout_adjusted)
                        .show()
                }
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent?): Boolean {
        if (isLocked) {
            if (event?.action == MotionEvent.ACTION_UP) {
                if (isShowing) hide() else show()
            }
            return true
        }
        return super.onTouchEvent(event)
    }
    // </editor-folder>

    // <editor-fold defaultstate="collapsed" desc="内部类 - 不同观看模式的分发">
    private fun getLiveMediaDispatcher(): LiveMediaDispatcher {
        if (isLinkMic) {
            return LinkMicMediaDispatcher()
        }
        if (isRtcChannelWatch) {
            return RtcMediaDispatcher()
        }
        return VideoViewDispatcher()
    }


    private interface LiveMediaDispatcher {
        fun updateViewProperties()
        val isPlaying: Boolean
        fun changePlayPause()
        fun acceptPlayInfo(playInfoVO: PLVPlayInfoVO?)
    }


    private open inner class VideoViewDispatcher : LiveMediaDispatcher {
        override fun updateViewProperties() {
            videoPausePortIv.visibility = VISIBLE
            videoPauseLandIv.visibility = VISIBLE
            videoRefreshPortIv.visibility = VISIBLE
            videoRefreshLandIv.visibility = VISIBLE
            liveRoomDataManager.layoutHost.playPauseButton.postValue(videoPausePortIv)
            topBarLayoutLand.updateBitRateWhenStatusChanged()
        }

        override val isPlaying: Boolean
            get() = livePlayerPresenter.isPlaying

        override fun changePlayPause() {
            if (isPlaying) {
                livePlayerPresenter.pause()
            } else {
                livePlayerPresenter.restartPlay()
            }
        }

        override fun acceptPlayInfo(playInfoVO: PLVPlayInfoVO?) {
            if (playInfoVO == null) {
                return
            }
            videoPausePortIv.isSelected = playInfoVO.isPlaying
            videoPauseLandIv.isSelected = playInfoVO.isPlaying
            liveRoomDataManager.layoutHost.playPauseButton.postValue(videoPausePortIv)
        }
    }

    private inner class LowLatencyMediaDispatcher : VideoViewDispatcher()

    private open inner class RtcMediaDispatcher : LiveMediaDispatcher {
        override fun updateViewProperties() {
            videoPausePortIv.visibility = VISIBLE
            videoPauseLandIv.visibility = VISIBLE
            if (hideRefreshButtonInRtcChannel) {
                videoRefreshPortIv.visibility = GONE
                videoRefreshLandIv.visibility = GONE
            }
            liveRoomDataManager.layoutHost.playPauseButton.postValue(videoPausePortIv)
            topBarLayoutLand.updateBitRateWhenStatusChanged()
        }

        override val isPlaying: Boolean
            get() = onViewActionListener?.isRtcPausing == false

        override fun changePlayPause() {
            val toPause = isPlaying
            //更新播放器本身的状态
            if (toPause) {
                livePlayerPresenter.pause()
            } else {
                livePlayerPresenter.resume()
            }
            onViewActionListener?.onRtcPauseResume(toPause)
            acceptPlayInfo(null)
        }

        override fun acceptPlayInfo(playInfoVO: PLVPlayInfoVO?) {
            val isPlaying = isPlaying
            videoPausePortIv.isSelected = isPlaying
            videoPauseLandIv.isSelected = isPlaying
            liveRoomDataManager.layoutHost.playPauseButton.postValue(videoPausePortIv)
        }
    }

    private inner class LinkMicMediaDispatcher : RtcMediaDispatcher() {
        override fun updateViewProperties() {
            videoPausePortIv.visibility = GONE
            videoPauseLandIv.visibility = GONE
            if (hideRefreshButtonInRtcChannel) {
                videoRefreshPortIv.visibility = GONE
                videoRefreshLandIv.visibility = GONE
            }
            liveRoomDataManager.layoutHost.playPauseButton.postValue(videoPausePortIv)
            topBarLayoutLand.updateBitRateWhenStatusChanged()
        }
    }
    // </editor-fold>
}
