package com.easefun.polyv.livewatch.modules.content.toolbar.moresetting.actions

import android.content.Context
import android.util.AttributeSet
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager
import com.easefun.polyv.livecommon.module.modules.player.PLVPlayerState
import com.easefun.polyv.livecommon.module.utils.layout.PLVFrameLayout
import com.easefun.polyv.livecommon.ui.widget.menudrawer.Position
import com.easefun.polyv.livewatch.R
import com.easefun.polyv.livewatch.scenes.hidePopupMenu
import com.easefun.polyv.livewatch.scenes.showPopupMenu
import com.easefun.polyv.livewatch.ui.widget.PLVLWToast
import com.plv.business.model.video.PLVDefinitionVO
import com.plv.foundationsdk.utils.PLVScreenUtils
import com.plv.thirdpart.blankj.utilcode.util.ConvertUtils
import com.plv.thirdpart.blankj.utilcode.util.ScreenUtils

/**
 * @author Hoshiiro
 */
class PLVLWMoreBitRateAction @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVLWMoreSettingAction(context, attrs, defStyleAttr) {

    private val bitRateLayout by lazy { PLVLWMoreBitRateLayout(context) }

    var onViewActionListener: PLVLWMoreBitRateLayout.OnViewActionListener?
        get() = bitRateLayout.onViewActionListener
        set(value) {
            bitRateLayout.onViewActionListener = value
        }

    override fun iconResource() = R.drawable.plvlw_more_bit_rate_icon

    override fun titleResource() = R.string.plv_player_definition

    override fun onInit(liveRoomDataManager: IPLVLiveRoomDataManager) {
        bitRateLayout.init(liveRoomDataManager)
    }

    override fun beforeShowMoreSettingLayout() {
        val isPortrait = PLVScreenUtils.isPortrait(context)
        val isSupportSwitchBitRate = (onViewActionListener?.supportBitRates() ?: emptyList()).isNotEmpty()
        val isMediaPlaying = onViewActionListener?.isMediaPlaying() ?: false
        val isAudioMode = onViewActionListener?.isAudioMode() ?: false
        val isLowLatencyMode = onViewActionListener?.isLowLatencyMode() ?: false
        val isJoinRtcChannel = onViewActionListener?.isJoinRtcChannel() ?: false
        val visible = isPortrait && isSupportSwitchBitRate && isMediaPlaying && !isAudioMode && !isLowLatencyMode && !isJoinRtcChannel
        visibility = if (visible) VISIBLE else GONE

        bitRateLayout.updateBitRates()
    }

    override fun onClick(v: View?) {
        bitRateLayout.show()
    }

    fun onPlayerStateChanged(playerState: PLVPlayerState) {
        bitRateLayout.onPlayerStateChanged(playerState)
    }

}

class PLVLWMoreBitRateLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVFrameLayout(context, attrs, defStyleAttr) {

    var onViewActionListener: OnViewActionListener? = null

    private val moreBitRateTitleTv by lazy { findViewById<TextView>(R.id.plvlw_more_bit_rate_title_tv) }
    private val moreBitRateContainer by lazy { findViewById<LinearLayout>(R.id.plvlw_more_bit_rate_container) }

    private var bitRateSwitching: PLVDefinitionVO? = null

    init {
        LayoutInflater.from(context).inflate(R.layout.plvlw_more_bit_rate_layout, this)
    }

    fun updateBitRates() {
        val supportBitRates = onViewActionListener?.supportBitRates() ?: emptyList()
        val selectBitRate = supportBitRates.getOrNull(onViewActionListener?.currentBitRateIndex() ?: -1)
        moreBitRateContainer.removeAllViews()
        supportBitRates.forEach { bitRate ->
            val textView = TextView(context).apply {
                text = bitRate.definition
                textSize = 14F
                setTextColor(context.resources.getColorStateList(R.color.plvlw_more_setting_popup_layout_selectable_item_text))
                setBackgroundResource(R.drawable.plvlw_more_setting_popup_layout_selectable_item_background)
                gravity = Gravity.CENTER
                isSelected = selectBitRate == bitRate
                setOnClickListener {
                    onViewActionListener?.onChangeBitRate(bitRate)
                    bitRateSwitching = bitRate
                    context.hidePopupMenu(this@PLVLWMoreBitRateLayout)
                    PLVLWToast.Builder.create(context)
                        .snackbarStyle()
                        .setText(context.getString(R.string.plvlw_more_bit_rate_switch_toast_start, bitRate.definition))
                        .show()
                }
            }
            moreBitRateContainer.addView(textView, LayoutParams.MATCH_PARENT, ConvertUtils.dp2px(56F))
        }
    }

    fun show() {
        if (ScreenUtils.isPortrait()) {
            getChildAt(0).setBackgroundResource(R.drawable.plvlw_common_popup_background_port)
            context.showPopupMenu(this, Position.BOTTOM, ConvertUtils.dp2px(294F))
        } else {
            getChildAt(0).setBackgroundResource(R.drawable.plvlw_common_popup_background_land)
            context.showPopupMenu(this, Position.END, ConvertUtils.dp2px(375F))
        }
    }

    fun onPlayerStateChanged(playerState: PLVPlayerState) {
        if (playerState == PLVPlayerState.PREPARED && bitRateSwitching != null) {
            PLVLWToast.Builder.create(context)
                .snackbarStyle()
                .setText(
                    context.getString(
                        R.string.plvlw_more_bit_rate_switch_toast_finish,
                        bitRateSwitching!!.definition
                    )
                )
                .show()
            bitRateSwitching = null
        }
    }

    interface OnViewActionListener {
        fun currentBitRateIndex(): Int
        fun supportBitRates(): List<PLVDefinitionVO>
        fun onChangeBitRate(bitRate: PLVDefinitionVO)
        fun isMediaPlaying(): Boolean
        fun isAudioMode(): Boolean
        fun isLowLatencyMode(): Boolean
        fun isJoinRtcChannel(): Boolean
    }

}