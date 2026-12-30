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
import com.plv.thirdpart.blankj.utilcode.util.ConvertUtils
import com.plv.thirdpart.blankj.utilcode.util.ScreenUtils

/**
 * @author Hoshiiro
 */
class PLVLWMoreSwitchLineAction @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVLWMoreSettingAction(context, attrs, defStyleAttr) {

    private val switchLineLayout by lazy { PLVLWMoreSwitchLineLayout(context) }

    var onViewActionListener: PLVLWMoreSwitchLineLayout.OnViewActionListener?
        get() = switchLineLayout.onViewActionListener
        set(value) {
            switchLineLayout.onViewActionListener = value
        }

    override fun iconResource() = R.drawable.plvlw_more_switch_line_icon

    override fun titleResource() = R.string.plv_player_route

    override fun onInit(liveRoomDataManager: IPLVLiveRoomDataManager) {
        switchLineLayout.init(liveRoomDataManager)
    }

    override fun beforeShowMoreSettingLayout() {
        val isSupportSwitchLine = (onViewActionListener?.linesCount() ?: 0) > 1
        val isMediaPlaying = onViewActionListener?.isMediaPlaying() ?: false
        val isLowLatency = onViewActionListener?.isLowLatencyMode() ?: false
        val isJoinRtcChannel = onViewActionListener?.isJoinRtcChannel() ?: false
        val visible = isSupportSwitchLine && isMediaPlaying && !isLowLatency && !isJoinRtcChannel
        visibility = if (visible) VISIBLE else GONE

        switchLineLayout.updateLines()
    }

    override fun onClick(v: View?) {
        switchLineLayout.show()
    }

    fun onPlayerStateChanged(playerState: PLVPlayerState) {
        switchLineLayout.onPlayerStateChanged(playerState)
    }

}

class PLVLWMoreSwitchLineLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVFrameLayout(context, attrs, defStyleAttr) {

    var onViewActionListener: OnViewActionListener? = null

    private val moreSwitchLineTitleTv by lazy { findViewById<TextView>(R.id.plvlw_more_switch_line_title_tv) }
    private val moreSwitchLineContainer by lazy { findViewById<LinearLayout>(R.id.plvlw_more_switch_line_container) }

    private var lineSwitching: String? = null

    init {
        LayoutInflater.from(context).inflate(R.layout.plvlw_more_switch_line_layout, this)
    }

    fun updateLines() {
        val linesCount = onViewActionListener?.linesCount() ?: 0
        val currentLineIndex = onViewActionListener?.currentLineIndex() ?: -1
        moreSwitchLineContainer.removeAllViews()
        repeat(linesCount) { index ->
            val textView = TextView(context).apply {
                text = when (index) {
                    0 -> context.resources.getString(R.string.plv_player_route_1)
                    1 -> context.resources.getString(R.string.plv_player_route_2)
                    2 -> context.resources.getString(R.string.plv_player_route_3)
                    else -> context.resources.getString(R.string.plv_player_route_n, (index + 1).toString())
                }
                textSize = 14F
                setTextColor(context.resources.getColorStateList(R.color.plvlw_more_setting_popup_layout_selectable_item_text))
                setBackgroundResource(R.drawable.plvlw_more_setting_popup_layout_selectable_item_background)
                gravity = Gravity.CENTER
                isSelected = currentLineIndex == index
                setOnClickListener {
                    onViewActionListener?.onChangeLine(index)
                    lineSwitching = text.toString()
                    context.hidePopupMenu(this@PLVLWMoreSwitchLineLayout)
                    PLVLWToast.Builder.create(context)
                        .snackbarStyle()
                        .setText(context.getString(R.string.plvlw_more_line_switch_toast_start, lineSwitching))
                        .show()
                }
            }
            moreSwitchLineContainer.addView(textView, LayoutParams.MATCH_PARENT, ConvertUtils.dp2px(56F))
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
        if (playerState == PLVPlayerState.PREPARED && lineSwitching != null) {
            PLVLWToast.Builder.create(context)
                .snackbarStyle()
                .setText(context.getString(R.string.plvlw_more_line_switch_toast_finish, lineSwitching))
                .show()
            lineSwitching = null
        }
    }

    interface OnViewActionListener {
        fun linesCount(): Int
        fun currentLineIndex(): Int
        fun onChangeLine(index: Int)
        fun isMediaPlaying(): Boolean
        fun isLowLatencyMode(): Boolean
        fun isJoinRtcChannel(): Boolean
    }

}