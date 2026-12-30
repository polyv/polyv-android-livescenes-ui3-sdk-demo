package com.easefun.polyv.livewatch.modules.content.toolbar.moresetting.actions

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager
import com.easefun.polyv.livecommon.module.utils.layout.PLVFrameLayout
import com.easefun.polyv.livecommon.ui.widget.menudrawer.Position
import com.easefun.polyv.livewatch.R
import com.easefun.polyv.livewatch.scenes.hidePopupMenu
import com.easefun.polyv.livewatch.scenes.showPopupMenu
import com.easefun.polyv.livewatch.ui.widget.PLVLWToast
import com.plv.livescenes.access.PLVChannelFeature
import com.plv.livescenes.access.PLVChannelFeatureManager
import com.plv.thirdpart.blankj.utilcode.util.ConvertUtils
import com.plv.thirdpart.blankj.utilcode.util.ScreenUtils

/**
 * @author Hoshiiro
 */
class PLVLWMoreSpeedAction @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVLWMoreSettingAction(context, attrs, defStyleAttr) {

    private val speedLayout by lazy { PLVLWMoreSpeedLayout(context) }

    var onViewActionListener: PLVLWMoreSpeedLayout.OnViewActionListener?
        get() = speedLayout.onViewActionListener
        set(value) {
            speedLayout.onViewActionListener = value
        }

    override fun iconResource() = R.drawable.plvlw_more_speed_icon

    override fun titleResource() = R.string.plv_player_speed

    override fun onInit(liveRoomDataManager: IPLVLiveRoomDataManager) {
        speedLayout.init(liveRoomDataManager)
    }

    override fun beforeShowMoreSettingLayout() {
        val channelSupportSpeedControl = PLVChannelFeatureManager.onChannel(liveRoomDataManager.config.channelId)
            .isFeatureSupport(PLVChannelFeature.LIVE_PLAYBACK_SPEED_CONTROL_ENABLE)
        val isPlayback = !liveRoomDataManager.config.isLive
        val visible = channelSupportSpeedControl && isPlayback
        visibility = if (visible) VISIBLE else GONE

        speedLayout.updateSpeed()
    }

    override fun onClick(v: View?) {
        speedLayout.show()
    }

}

class PLVLWMoreSpeedLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVFrameLayout(context, attrs, defStyleAttr) {

    var onViewActionListener: OnViewActionListener? = null

    private val moreSpeedTitleTv by lazy { findViewById<TextView>(R.id.plvlw_more_speed_title_tv) }
    private val moreSpeed2 by lazy { findViewById<TextView>(R.id.plvlw_more_speed_2) }
    private val moreSpeed15 by lazy { findViewById<TextView>(R.id.plvlw_more_speed_1_5) }
    private val moreSpeed125 by lazy { findViewById<TextView>(R.id.plvlw_more_speed_1_25) }
    private val moreSpeed1 by lazy { findViewById<TextView>(R.id.plvlw_more_speed_1) }
    private val moreSpeed05 by lazy { findViewById<TextView>(R.id.plvlw_more_speed_0_5) }

    init {
        LayoutInflater.from(context).inflate(R.layout.plvlw_more_speed_layout, this)
    }

    fun updateSpeed() {
        val currentSpeed = onViewActionListener?.currentSpeed() ?: 1F

        mapOf(
            moreSpeed2 to 2F,
            moreSpeed15 to 1.5F,
            moreSpeed125 to 1.25F,
            moreSpeed1 to 1F,
            moreSpeed05 to 0.5F
        ).forEach { (textView, speed) ->
            textView.setOnClickListener {
                onViewActionListener?.onChangeSpeed(speed)
                context.hidePopupMenu(this@PLVLWMoreSpeedLayout)
                PLVLWToast.Builder.create(context)
                    .snackbarStyle()
                    .setText(context.getString(R.string.plvlw_more_speed_switch_toast, speed.toString()))
                    .show()
            }
            textView.isSelected = speed == currentSpeed
        }
    }

    fun show() {
        if (ScreenUtils.isPortrait()) {
            getChildAt(0).setBackgroundResource(R.drawable.plvlw_common_popup_background_port)
            context.showPopupMenu(this, Position.BOTTOM, ConvertUtils.dp2px(422F))
        } else {
            getChildAt(0).setBackgroundResource(R.drawable.plvlw_common_popup_background_land)
            context.showPopupMenu(this, Position.END, ConvertUtils.dp2px(375F))
        }
    }

    interface OnViewActionListener {
        fun currentSpeed(): Float
        fun onChangeSpeed(newSpeed: Float)
    }

}