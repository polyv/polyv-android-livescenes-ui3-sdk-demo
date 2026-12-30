package com.easefun.polyv.livewatch.modules.player.widget

import android.arch.lifecycle.LifecycleOwner
import android.arch.lifecycle.Observer
import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.view.View.OnClickListener
import android.widget.ImageView
import android.widget.TextView
import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager
import com.easefun.polyv.livecommon.module.modules.player.PLVPlayerState.PREPARED
import com.easefun.polyv.livecommon.module.modules.player.live.enums.PLVLiveStateEnum
import com.easefun.polyv.livecommon.module.modules.player.live.enums.PLVLiveStateEnum.LIVE
import com.easefun.polyv.livecommon.module.utils.layout.PLVFrameLayout
import com.easefun.polyv.livewatch.R
import com.easefun.polyv.livewatch.modules.content.toolbar.PLVLWToolBarLayout
import com.easefun.polyv.livewatch.modules.content.toolbar.moresetting.actions.PLVLWMoreBitRateLayout
import com.easefun.polyv.livewatch.modules.content.toolbar.moresetting.actions.PLVLWMoreSpeedLayout
import com.plv.business.model.video.PLVDefinitionVO

class PLVLWTopBarLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVFrameLayout(context, attrs, defStyleAttr), OnClickListener {
    private val bitrateTv by lazy { findViewById<TextView>(R.id.plv_top_bar_bitrate_tv) }
    private val speedTv by lazy { findViewById<TextView>(R.id.plv_top_bar_speed_tv) }
    private val moreIv by lazy { findViewById<ImageView>(R.id.plv_top_bar_more_iv) }
    private val speedLayout by lazy { PLVLWMoreSpeedLayout(context) }
    private val bitrateLayout by lazy { PLVLWMoreBitRateLayout(context) }
    var onToolBarViewActionListener: PLVLWToolBarLayout.OnViewActionListener? = null
    var onViewActionListener: OnViewActionListener? = null

    init {
        inflate(context, R.layout.plvlw_player_top_bar_layout, this)
        bitrateTv.setOnClickListener(this)
        speedTv.setOnClickListener(this)
        moreIv.setOnClickListener(this)
    }

    override fun onInit(liveRoomDataManager: IPLVLiveRoomDataManager) {
        speedTv.visibility = if (liveRoomDataManager.config.isLive) View.GONE else View.VISIBLE
        speedLayout.onViewActionListener = object : PLVLWMoreSpeedLayout.OnViewActionListener {
            override fun currentSpeed(): Float {
                return onToolBarViewActionListener?.currentSpeed() ?: 1f
            }

            override fun onChangeSpeed(newSpeed: Float) {
                onToolBarViewActionListener?.onChangeSpeed(newSpeed)
            }
        }
        bitrateLayout.onViewActionListener = object : PLVLWMoreBitRateLayout.OnViewActionListener {
            override fun currentBitRateIndex(): Int {
                return onToolBarViewActionListener?.currentBitRateIndex() ?: 0
            }

            override fun supportBitRates(): List<PLVDefinitionVO> {
                return onToolBarViewActionListener?.supportBitRates() ?: emptyList()
            }

            override fun onChangeBitRate(bitRate: PLVDefinitionVO) {
                onToolBarViewActionListener?.onChangeBitRate(bitRate)
                bitrateTv.text = bitRate.definition
            }

            override fun isMediaPlaying(): Boolean {
                return onToolBarViewActionListener?.isMediaPlaying() ?: false
            }

            override fun isAudioMode(): Boolean {
                return onToolBarViewActionListener?.isAudioMode() ?: false
            }

            override fun isLowLatencyMode(): Boolean {
                return onToolBarViewActionListener?.isLowLatencyMode() ?: false
            }

            override fun isJoinRtcChannel(): Boolean {
                return onToolBarViewActionListener?.isJoinRtcChannel() ?: false
            }
        }

        liveRoomDataManager.liveModuleData.playerState.observe(context as LifecycleOwner, Observer<PLVLiveStateEnum?> { liveStateEnum ->
            if (liveStateEnum == null) {
                return@Observer
            }
            if (liveStateEnum == LIVE) {
                bitrateLayout.onPlayerStateChanged(PREPARED)
            }
        })
    }

    fun updateBitRateWhenStatusChanged() {
        val isSupportSwitchBitRate = (onToolBarViewActionListener?.supportBitRates() ?: emptyList()).isNotEmpty()
        val isMediaPlaying = onToolBarViewActionListener?.isMediaPlaying() ?: false
        val isAudioMode = onToolBarViewActionListener?.isAudioMode() ?: false
        val isLowLatencyMode = onToolBarViewActionListener?.isLowLatencyMode() ?: false
        val isJoinRtcChannel = onToolBarViewActionListener?.isJoinRtcChannel() ?: false
        val visible = isSupportSwitchBitRate && isMediaPlaying && !isAudioMode && !isLowLatencyMode && !isJoinRtcChannel
        bitrateTv.visibility = if (visible) View.VISIBLE else View.GONE

        val supportBitRates = onToolBarViewActionListener?.supportBitRates() ?: emptyList()
        val selectBitRate = supportBitRates.getOrNull(onToolBarViewActionListener?.currentBitRateIndex() ?: -1)
        bitrateTv.text = selectBitRate?.definition ?: ""
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            speedTv.id -> {
                speedLayout.updateSpeed()
                speedLayout.show()
            }
            bitrateTv.id -> {
                bitrateLayout.updateBitRates()
                bitrateLayout.show()
            }
            moreIv.id -> {
                onViewActionListener?.onShowMore()
            }
        }
    }

    interface OnViewActionListener {
        fun onShowMore()
    }
}