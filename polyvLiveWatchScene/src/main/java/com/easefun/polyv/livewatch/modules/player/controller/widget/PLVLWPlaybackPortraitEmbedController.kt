package com.easefun.polyv.livewatch.modules.player.controller.widget

import android.arch.lifecycle.LifecycleOwner
import android.arch.lifecycle.Observer
import android.content.Context
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.View
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.SeekBar.OnSeekBarChangeListener
import android.widget.TextView
import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager
import com.easefun.polyv.livecommon.module.modules.player.playback.contract.IPLVPlaybackPlayerContract.IPlaybackPlayerPresenter
import com.easefun.polyv.livecommon.module.utils.layout.PLVFrameLayout
import com.easefun.polyv.livewatch.R
import com.easefun.polyv.livewatch.R.layout
import com.plv.foundationsdk.utils.PLVTimeUtils
import com.plv.thirdpart.blankj.utilcode.util.ScreenUtils

class PLVLWPlaybackPortraitEmbedController @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVFrameLayout(context, attrs, defStyleAttr) {
    // 非全屏UI
    private val ivPlayPausePort by lazy { findViewById<ImageView>(R.id.plvlw_playback_controller_port_iv_play_pause) }
    private val tvCurrentTimePort by lazy { findViewById<TextView>(R.id.plvlw_playback_controller_port_tv_currenttime) }
    private val tvTotalTimePort by lazy { findViewById<TextView>(R.id.plvlw_playback_controller_port_tv_totaltime) }
    private val sbPlayProgressPort by lazy { findViewById<SeekBar>(R.id.plvlw_playback_controller_port_sb_playprogress) }
    private val ivDanmuSwitchPort by lazy { findViewById<ImageView>(R.id.plvlw_playback_controller_port_iv_danmu_switch) }
    private val ivFullScreenPort by lazy { findViewById<ImageView>(R.id.plvlw_playback_controller_port_iv_full_screen) }
    private val lyGradientPort by lazy { findViewById<View>(R.id.plvlw_playback_controller_port_ly_gradient) }

    // 数据
    private var playerPresenter: IPlaybackPlayerPresenter? = null

    // 进度条是否处于拖动的状态
    private var isPbDragging = false

    // <editor-fold defaultstate="collapsed" desc="控制栏 - 进度条拖动事件处理">
    private val playProgressChangeListener: OnSeekBarChangeListener = object : OnSeekBarChangeListener {
        val normalThumb = resources.getDrawable(R.drawable.plvlw_btn_slider_settings)
        val touchThumb = resources.getDrawable(R.drawable.plvlw_btn_slider_settings_touch)

        override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
            if (!fromUser) {
                return
            }
            isPbDragging = true
            val seekPosition = ((playerPresenter?.duration?.toLong() ?: 0) * progress / seekBar.max).toInt()
            tvCurrentTimePort.text = PLVTimeUtils.generateTime(seekPosition.toLong(), true)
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
            playerPresenter?.seekTo(seekBar.progress, seekBar.max)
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
        inflate(context, layout.plvlw_playback_controller_layout_portrait, this)
        initView()
    }

    private fun initView() {
        ivDanmuSwitchPort.visibility = View.GONE
        ivFullScreenPort.visibility = View.GONE
        lyGradientPort.visibility = View.GONE

        sbPlayProgressPort.setOnSeekBarChangeListener(playProgressChangeListener)
        ivPlayPausePort.setOnClickListener {
            liveRoomDataManager.layoutHost.playPauseButtonClick.postValue(it)
        }
    }

    override fun onInit(liveRoomDataManager: IPLVLiveRoomDataManager) {
    }

    fun setPlaybackPlayerPresenter(playerPresenter: IPlaybackPlayerPresenter) {
        this.playerPresenter = playerPresenter
        observePlayInfoVO()
    }

    // <editor-fold defaultstate="collapsed" desc="事件监听 - 监听播放信息变化">
    private fun observePlayInfoVO() {
        //监听播放信息变化
        playerPresenter?.data?.playInfoVO?.observe((context as LifecycleOwner), Observer { playInfoVO ->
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
                if (totalTime > 0) {
                    sbPlayProgressPort.progress = (sbPlayProgressPort.max.toLong() * position / totalTime).toInt()
                } else {
                    sbPlayProgressPort.progress = 0
                }
            }
            tvTotalTimePort.text = playerPresenter?.duration.let {
                PLVTimeUtils.generateTime(it?.toLong() ?: 0, true)
            }
            sbPlayProgressPort.secondaryProgress = sbPlayProgressPort.max * bufPercent / 100
            ivPlayPausePort.isSelected = isPlaying
        })
    }
    // </editor-fold>
}