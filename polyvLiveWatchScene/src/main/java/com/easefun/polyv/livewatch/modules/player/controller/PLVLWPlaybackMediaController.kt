package com.easefun.polyv.livewatch.modules.player.controller

import android.app.Activity
import android.arch.lifecycle.LifecycleOwner
import android.arch.lifecycle.Observer
import android.content.Context
import android.content.res.Configuration
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.View.OnClickListener
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.MediaController.MediaPlayerControl
import android.widget.SeekBar
import android.widget.SeekBar.OnSeekBarChangeListener
import android.widget.TextView
import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager
import com.easefun.polyv.livecommon.module.modules.player.playback.contract.IPLVPlaybackPlayerContract.IPlaybackPlayerPresenter
import com.easefun.polyv.livecommon.module.utils.layout.PLVFrameLayout
import com.easefun.polyv.livecommon.module.utils.rotaion.PLVOrientationManager
import com.easefun.polyv.livescenes.playback.video.PolyvPlaybackVideoView
import com.easefun.polyv.livewatch.R
import com.easefun.polyv.livewatch.modules.chatroom.widget.PLVLWRewardMessageLayout
import com.easefun.polyv.livewatch.modules.content.interactsidebar.PLVLWInteractSideBarLayout
import com.easefun.polyv.livewatch.modules.content.interactsidebar.product.PLVLWProductPushCardLayout
import com.easefun.polyv.livewatch.modules.content.interacttopbar.PLVLWInteractTopBarLayout
import com.easefun.polyv.livewatch.modules.content.teacherinfo.PLVLWTeacherInfoLayout
import com.easefun.polyv.livewatch.modules.content.toolbar.PLVLWToolBarLayout
import com.easefun.polyv.livewatch.modules.player.controller.IPLVLWPlaybackMediaController.OnViewActionListener
import com.easefun.polyv.livewatch.modules.player.danmu.PLVLWDanmuWrapper
import com.easefun.polyv.livewatch.modules.player.widget.PLVLWTopBarLayout
import com.plv.foundationsdk.utils.PLVTimeUtils
import com.plv.livescenes.access.PLVChannelFeature
import com.plv.livescenes.access.PLVChannelFeatureManager
import com.plv.livescenes.config.PLVLivePlaybackSeekBarStrategy
import com.plv.livescenes.config.PLVLivePlaybackSeekBarStrategy.ALLOW_SEEK
import com.plv.thirdpart.blankj.utilcode.util.ScreenUtils

class PLVLWPlaybackMediaController @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVFrameLayout(context, attrs, defStyleAttr), IPLVLWPlaybackMediaController, OnClickListener {
    // 非全屏UI
    private val parentPortLayout by lazy { findViewById<ViewGroup>(R.id.plvlw_playback_controller_port_parent) }
    private val ivPlayPausePort by lazy { findViewById<ImageView>(R.id.plvlw_playback_controller_port_iv_play_pause) }
    private val tvCurrentTimePort by lazy { findViewById<TextView>(R.id.plvlw_playback_controller_port_tv_currenttime) }
    private val tvTotalTimePort by lazy { findViewById<TextView>(R.id.plvlw_playback_controller_port_tv_totaltime) }
    private val sbPlayProgressPort by lazy { findViewById<SeekBar>(R.id.plvlw_playback_controller_port_sb_playprogress) }
    private val ivDanmuSwitchPort by lazy { findViewById<ImageView>(R.id.plvlw_playback_controller_port_iv_danmu_switch) }
    private val ivFullScreenPort by lazy { findViewById<ImageView>(R.id.plvlw_playback_controller_port_iv_full_screen) }
    private val lyGradientPort by lazy { findViewById<View>(R.id.plvlw_playback_controller_port_ly_gradient) }

    // 全屏UI
    private val parentLandLayout by lazy { findViewById<ViewGroup>(R.id.plvlw_playback_controller_land_parent) }
    private val teacherInfoLandLayout by lazy { findViewById<PLVLWTeacherInfoLayout>(R.id.plvlw_teacher_info_land_layout) }
    private val ivPlayPauseLand by lazy { findViewById<ImageView>(R.id.plvlw_playback_controller_land_iv_playpause) }
    private val tvCurrentTimeLand by lazy { findViewById<TextView>(R.id.plvlw_playback_controller_land_tv_currenttime) }
    private val tvTotalTimeLand by lazy { findViewById<TextView>(R.id.plvlw_playback_controller_land_tv_totaltime) }
    private val sbPlayProgressLand by lazy { findViewById<SeekBar>(R.id.plvlw_playback_controller_land_sb_playprogress) }
    private val ivDanmuSwitchLand by lazy { findViewById<ImageView>(R.id.plvlw_playback_controller_land_iv_danmu_switch) }
    private val ivDanmuSettingLand by lazy { findViewById<ImageView>(R.id.plvlw_playback_controller_land_iv_danmu_setting) }
    private val lockLandIv by lazy { findViewById<ImageView>(R.id.plvlw_lock_land_iv) }
    private val rewardMessageLayoutLand by lazy { findViewById<PLVLWRewardMessageLayout>(R.id.plvlw_reward_message_layout_land) }
    private val toolBarLayoutLand by lazy { findViewById<PLVLWToolBarLayout>(R.id.plvlw_tool_bar_layout_land) }
    private val interactTopBarLayout by lazy { findViewById<PLVLWInteractTopBarLayout>(R.id.plvlw_interact_top_bar_layout) }
    private val interactSideBarLayoutLand by lazy { findViewById<PLVLWInteractSideBarLayout>(R.id.plvlw_interact_side_bar_layout_land) }
    private val productPushCardLayoutLand by lazy { findViewById<PLVLWProductPushCardLayout>(R.id.plvlw_product_push_card_layout_land) }
    private val topBarLayoutLand by lazy { findViewById<PLVLWTopBarLayout>(R.id.plvlw_top_bar_layout_land) }

    // 锁屏UI
    private val parentLockLayout by lazy { findViewById<ViewGroup>(R.id.plvlw_parent_lock_layout) }
    private val lockLockIv by lazy { findViewById<ImageView>(R.id.plvlw_lock_lock_iv) }
    private val tvCurrentTimeLock by lazy { findViewById<TextView>(R.id.plvlw_playback_controller_lock_tv_currenttime) }
    private val tvTotalTimeLock by lazy { findViewById<TextView>(R.id.plvlw_playback_controller_lock_tv_totaltime) }
    private val sbPlayProgressLock by lazy { findViewById<SeekBar>(R.id.plvlw_playback_controller_lock_sb_playprogress) }

    // 数据
    private lateinit var playerPresenter: IPlaybackPlayerPresenter

    // 进度条是否处于拖动的状态
    private var isPbDragging = false

    // 当前是否锁屏
    private var isLocked = false

    // view动作监听器
    private var onViewActionListener: OnViewActionListener? = null

    // <editor-fold defaultstate="collapsed" desc="控制栏 - 进度条拖动事件处理">
    private val playProgressChangeListener: OnSeekBarChangeListener = object : OnSeekBarChangeListener {
        val normalThumb = resources.getDrawable(R.drawable.plvlw_btn_slider_settings)
        val touchThumb = resources.getDrawable(R.drawable.plvlw_btn_slider_settings_touch)

        override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
            if (!fromUser) {
                return
            }
            show()
            isPbDragging = true
            val seekPosition = (playerPresenter.duration.toLong() * progress / seekBar.max).toInt()
            tvCurrentTimePort.text = PLVTimeUtils.generateTime(seekPosition.toLong(), true)
            tvCurrentTimeLand.text = PLVTimeUtils.generateTime(seekPosition.toLong(), true)
            tvCurrentTimeLock.text = PLVTimeUtils.generateTime(seekPosition.toLong(), true)
        }

        override fun onStartTrackingTouch(seekBar: SeekBar) {
            seekBar.scaleY = if (ScreenUtils.isPortrait()) 4f else 8 / 3f
            adjustThumbSize(seekBar, touchThumb, 0.5f)
        }

        override fun onStopTrackingTouch(seekBar: SeekBar) {
            seekBar.scaleY = 1f
            adjustThumbSize(seekBar, normalThumb, 1f)
            seekBar.post {
                seekBar.progress = seekBar.progress + 1
                seekBar.progress = seekBar.progress - 1
            }

            isPbDragging = false
            playerPresenter.seekTo(seekBar.progress, seekBar.max)
        }

        private fun adjustThumbSize(seekBar: SeekBar, thumb: Drawable, scaleFactor: Float) {
            val newWidth = thumb.intrinsicWidth
            val newHeight = (thumb.intrinsicHeight * scaleFactor).toInt()
            val topScale = if (ScreenUtils.isPortrait()) scaleFactor else scaleFactor * 0.5f
            val cutValue = 1
            val top = (newHeight * topScale - cutValue).toInt()
            val bottom = if (scaleFactor != 1f && ScreenUtils.isLandscape()) {
                newHeight + top
            } else {
                newHeight
            }
            seekBar.thumb.setBounds(0, if (scaleFactor == 1f) 0 else top, newWidth, bottom)
        }
    }
    // </editor-fold>

    init {
        inflate(context, R.layout.plvlw_playback_controller_layout, this)
        initView()
    }

    private fun initView() {
        // 非全屏UI
        ivPlayPausePort.setOnClickListener(this)
        sbPlayProgressPort.setOnSeekBarChangeListener(playProgressChangeListener)
        ivFullScreenPort.setOnClickListener(this)
        // 全屏UI
        ivPlayPauseLand.setOnClickListener(this)
        sbPlayProgressLand.setOnSeekBarChangeListener(playProgressChangeListener)
        lockLandIv.setOnClickListener(this)
        rewardMessageLayoutLand.setMaxConcurrentRewardItemsCount(1)
        // 锁屏UI
        lockLockIv.setOnClickListener(this)
        sbPlayProgressLock.isEnabled = false

        if (ScreenUtils.isPortrait()) setPortraitController() else setLandscapeController()
    }

    override fun tag(): String {
        return "playback_media_controller"
    }

    override fun onInit(liveRoomDataManager: IPLVLiveRoomDataManager) {
        teacherInfoLandLayout.init(liveRoomDataManager)
        rewardMessageLayoutLand.init(liveRoomDataManager)
        interactTopBarLayout.init(liveRoomDataManager)
        productPushCardLayoutLand.init(liveRoomDataManager)
        initToolBarLayout()
        initInteractSideBarLayout()
        initTopBarLayout()
        val channelId = liveRoomDataManager.config.channelId
        val enablePlayButton = PLVChannelFeatureManager.onChannel(channelId).isFeatureSupport(PLVChannelFeature.LIVE_PLAYBACK_PLAY_BUTTON_ENABLE)
        val seekBarStrategy = PLVChannelFeatureManager.onChannel(channelId)
            .getOrDefault(PLVChannelFeature.LIVE_PLAYBACK_SEEK_BAR_STRATEGY, ALLOW_SEEK)

        ivPlayPausePort.visibility = if (enablePlayButton) VISIBLE else GONE
        ivPlayPauseLand.visibility = if (enablePlayButton) VISIBLE else GONE
        sbPlayProgressPort.visibility = if (seekBarStrategy != PLVLivePlaybackSeekBarStrategy.INVISIBLE) VISIBLE else GONE
        sbPlayProgressLand.visibility = if (seekBarStrategy != PLVLivePlaybackSeekBarStrategy.INVISIBLE) VISIBLE else GONE
        sbPlayProgressLock.visibility = if (seekBarStrategy != PLVLivePlaybackSeekBarStrategy.INVISIBLE) VISIBLE else GONE

        liveRoomDataManager.layoutHost.playPauseButton.postValue(ivPlayPausePort)
        observe()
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
    }

    override fun onPrepared(mp: PolyvPlaybackVideoView?) {
        updateTotalTimeView()
    }

    override fun onLongBuffering(tip: String?) {

    }

    override fun setPlaybackPlayerPresenter(playerPresenter: IPlaybackPlayerPresenter) {
        this.playerPresenter = playerPresenter
        observePlayInfoVO()
    }

    override fun setupDanmuWrapper(danmuWrapper: PLVLWDanmuWrapper, listener: OnClickListener?) {
        danmuWrapper.addDanmuSwitchLandView(ivDanmuSwitchPort)
        danmuWrapper.addDanmuSwitchLandView(ivDanmuSwitchLand)
        val danmuSwitchOnClickListener = OnClickListener { v ->
            danmuWrapper.dispatchDanmuSwitchOnClicked(v)
            ivDanmuSettingLand.visibility = if (!v.isSelected) VISIBLE else GONE
        }
        ivDanmuSwitchPort.setOnClickListener(danmuSwitchOnClickListener)
        ivDanmuSwitchLand.setOnClickListener(danmuSwitchOnClickListener)
        danmuWrapper.addDanmuSwitchSettingView(ivDanmuSettingLand)
        ivDanmuSettingLand.setOnClickListener {
            hide()
            listener?.onClick(it)
        }
    }

    override fun setOnLikesSwitchEnabled(isSwitchEnabled: Boolean) {

    }

    override fun setServerEnablePPT(enable: Boolean) {

    }

    override fun setOnViewActionListener(onViewActionListener: OnViewActionListener?) {
        this.onViewActionListener = onViewActionListener
    }

    override fun playOrPause() {
        var enablePlayButton = true
        if (liveRoomDataManager != null) {
            val channelId = liveRoomDataManager.config.channelId
            enablePlayButton = PLVChannelFeatureManager.onChannel(channelId).isFeatureSupport(PLVChannelFeature.LIVE_PLAYBACK_PLAY_BUTTON_ENABLE)
        }
        if (!enablePlayButton) {
            return
        }

        if (playerPresenter.isPlaying) {
            playerPresenter.pause()
            ivPlayPausePort.isSelected = false
            ivPlayPauseLand.isSelected = false
        } else {
            playerPresenter.resume()
            ivPlayPausePort.isSelected = true
            ivPlayPauseLand.isSelected = true
        }
        liveRoomDataManager.layoutHost.playPauseButton.postValue(ivPlayPausePort)
    }

    override fun updateOnClickCloseFloatingView() {

    }

    override fun updateWhenIsFullScreenStyle(isFullScreenStyle: Boolean) {
        (ivPlayPausePort.parent as? View)?.apply {
            visibility = if (isFullScreenStyle) View.GONE else View.VISIBLE
        }
        lyGradientPort.apply {
            visibility = if (isFullScreenStyle) View.GONE else View.VISIBLE
        }
    }

    override fun updateWhenIsPPTMode(isPPTMode: Boolean) {
//        val channelId = liveRoomDataManager.config.channelId
//        val enablePlayButton = PLVChannelFeatureManager.onChannel(channelId).isFeatureSupport(PLVChannelFeature.LIVE_PLAYBACK_PLAY_BUTTON_ENABLE)
//        // ppt在主屏时，不显示非全屏皮肤暂停播放按钮
//        ivPlayPausePort.apply {
//            alpha = if (isPPTMode || !enablePlayButton) 0f else 1f
//            isClickable = !isPPTMode
//            layoutParams?.width = if (isPPTMode || !enablePlayButton) 1 else ConvertUtils.dp2px(36f)
//        }
    }

    override fun setChatPlaybackEnabled(isChatPlaybackEnabled: Boolean, isLiveType: Boolean) {

    }

    override fun setChatIsDisplayEnabled(isDisplayEnabled: Boolean) {

    }

    override fun notifyChatroomStatusChanged(isCloseRoomStatus: Boolean, isFocusModeStatus: Boolean) {

    }

    override fun updateViewerCount(viewerCount: Long) {

    }

    override fun updateViewerOnlineCount(onlineCount: Int) {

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
    // </editor-folder>

    // </editor-fold>
    // <editor-fold defaultstate="collapsed" desc="控制栏 - 视频准备完成后更新view">
    private fun updateTotalTimeView() {
        val totalTime = PLVTimeUtils.generateTime(playerPresenter.duration.toLong(), true)
        tvTotalTimePort.text = totalTime
        tvTotalTimeLand.text = totalTime
        tvTotalTimeLock.text = totalTime
    }
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="事件监听 - 监听播放信息变化">
    private fun observePlayInfoVO() {
        //监听播放信息变化
        playerPresenter.data.playInfoVO.observe((context as LifecycleOwner), Observer { playInfoVO ->
            if (playInfoVO == null) {
                return@Observer
            }
            val position = playInfoVO.position
            val totalTime = playInfoVO.totalTime
            val bufPercent = playInfoVO.bufPercent
            val isPlaying = playInfoVO.isPlaying
            //在拖动进度条的时候，这里不更新
            if (!isPbDragging) {
                tvCurrentTimePort.text = PLVTimeUtils.generateTime(position.toLong(), true)
                tvCurrentTimeLand.text = PLVTimeUtils.generateTime(position.toLong(), true)
                tvCurrentTimeLock.text = PLVTimeUtils.generateTime(position.toLong(), true)
                if (totalTime > 0) {
                    sbPlayProgressPort.progress = (sbPlayProgressPort.max.toLong() * position / totalTime).toInt()
                    sbPlayProgressLand.progress = (sbPlayProgressLand.max.toLong() * position / totalTime).toInt()
                    sbPlayProgressLock.progress = (sbPlayProgressLand.max.toLong() * position / totalTime).toInt()
                } else {
                    sbPlayProgressPort.progress = 0
                    sbPlayProgressLand.progress = 0
                    sbPlayProgressLock.progress = 0
                }
            }
            sbPlayProgressPort.secondaryProgress = sbPlayProgressPort.max * bufPercent / 100
            sbPlayProgressLand.secondaryProgress = sbPlayProgressPort.max * bufPercent / 100
            sbPlayProgressLock.secondaryProgress = sbPlayProgressPort.max * bufPercent / 100
            if (isPlaying) {
                ivPlayPausePort.isSelected = true
                ivPlayPauseLand.isSelected = true
            } else {
                ivPlayPausePort.isSelected = false
                ivPlayPauseLand.isSelected = false
            }
            liveRoomDataManager.layoutHost.playPauseButton.postValue(ivPlayPausePort)
        })
    }

    private fun observe() {
        liveRoomDataManager.layoutHost.playPauseButtonClick.observe((context as LifecycleOwner), Observer {
            playOrPause()
        })
    }
    // </editor-fold>

    // <editor-folder defaultstate="collapsed" desc="点击事件">
    override fun onClick(v: View) {
        when (v.id) {
            ivPlayPausePort.id, ivPlayPauseLand.id -> playOrPause()
            ivFullScreenPort.id -> {
                PLVOrientationManager.getInstance().unlockOrientation()
                PLVOrientationManager.getInstance().setLandscape(context as Activity)
            }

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
}