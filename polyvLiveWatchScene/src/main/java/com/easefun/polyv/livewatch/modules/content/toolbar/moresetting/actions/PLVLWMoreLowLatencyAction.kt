package com.easefun.polyv.livewatch.modules.content.toolbar.moresetting.actions

import android.content.Context
import android.content.res.ColorStateList
import android.util.AttributeSet
import android.view.View
import com.easefun.polyv.livecommon.module.modules.player.floating.PLVFloatingPlayerManager
import com.easefun.polyv.livewatch.R
import com.plv.livescenes.linkmic.manager.PLVLinkMicConfig

/**
 * @author Hoshiiro
 */
class PLVLWMoreLowLatencyAction @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVLWMoreSettingAction(context, attrs, defStyleAttr) {

    var onViewActionListener: OnViewActionListener? = null

    override fun iconResource() = R.drawable.plvlw_more_low_latency_icon

    override fun titleResource() = R.string.plv_player_low_latency

    init {
        moreSettingActionIv.imageTintList = ColorStateList.valueOf(context.resources.getColor(R.color.plvlw_more_setting_action_popup_layout_not_selected_item_tint))
    }

    override fun beforeShowMoreSettingLayout() {
        val isSupportLowLatency = PLVLinkMicConfig.getInstance(liveRoomDataManager.config.channelId).isLowLatencyWatchEnabled
        val isMediaPlaying = onViewActionListener?.isMediaPlaying() ?: false
        val isFloatWindowShowing = PLVFloatingPlayerManager.getInstance().isFloatingWindowShowing
        val isJoinLinkMic = onViewActionListener?.isJoinLinkMic() ?: false
        val isLowLatency = onViewActionListener?.isLowLatencyMode() ?: false
        val visible = isSupportLowLatency && isMediaPlaying && !isFloatWindowShowing && !isJoinLinkMic
        visibility = if (visible) VISIBLE else GONE
        if (isLowLatency) {
            moreSettingActionIv.imageTintList = ColorStateList.valueOf(context.resources.getColor(R.color.plvlw_more_setting_action_popup_layout_selected_item_tint))
            moreSettingActionTv.setTextColor(context.resources.getColor(R.color.plvlw_more_setting_action_popup_layout_selected_item_text))
        } else {
            moreSettingActionIv.imageTintList = ColorStateList.valueOf(context.resources.getColor(R.color.plvlw_more_setting_action_popup_layout_not_selected_item_tint))
            moreSettingActionTv.setTextColor(context.resources.getColor(R.color.plvlw_more_setting_action_popup_layout_not_selected_item_text))
        }
    }

    override fun onClick(v: View?) {
        val isLowLatency = onViewActionListener?.isLowLatencyMode() ?: false
        onViewActionListener?.onChangeLowLatencyMode(!isLowLatency)
        hideMoreSettingPopupMenu?.invoke()
    }

    interface OnViewActionListener {
        fun isLowLatencyMode(): Boolean
        fun onChangeLowLatencyMode(isLowLatency: Boolean)
        fun isMediaPlaying(): Boolean
        fun isJoinLinkMic(): Boolean
    }

}