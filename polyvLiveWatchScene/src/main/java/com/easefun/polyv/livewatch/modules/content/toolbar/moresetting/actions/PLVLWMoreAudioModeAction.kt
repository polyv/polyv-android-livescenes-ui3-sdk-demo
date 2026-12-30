package com.easefun.polyv.livewatch.modules.content.toolbar.moresetting.actions

import android.content.Context
import android.content.res.ColorStateList
import android.util.AttributeSet
import android.view.View
import com.easefun.polyv.livewatch.R

/**
 * @author Hoshiiro
 */
class PLVLWMoreAudioModeAction @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVLWMoreSettingAction(context, attrs, defStyleAttr) {

    var onViewActionListener: OnViewActionListener? = null

    override fun iconResource() = R.drawable.plvlw_more_audio_mode_icon

    override fun titleResource() = R.string.plv_player_audio_mode

    override fun beforeShowMoreSettingLayout() {
        val isMediaPlaying = onViewActionListener?.isMediaPlaying() ?: false
        val isLowLatencyMode = onViewActionListener?.isLowLatencyMode() ?: false
        val isJoinRtcChannel = onViewActionListener?.isJoinRtcChannel() ?: false
        val isAudioMode = onViewActionListener?.isAudioMode() ?: false
        val isPlayback = !liveRoomDataManager.config.isLive
        val visible = isMediaPlaying && !isLowLatencyMode && !isJoinRtcChannel && !isPlayback
        visibility = if (visible) VISIBLE else GONE
        if (isAudioMode) {
            moreSettingActionIv.imageTintList = ColorStateList.valueOf(context.resources.getColor(R.color.plvlw_more_setting_action_popup_layout_selected_item_tint))
            moreSettingActionTv.setTextColor(context.resources.getColor(R.color.plvlw_more_setting_action_popup_layout_selected_item_text))
        } else {
            moreSettingActionIv.imageTintList = null
            moreSettingActionTv.setTextColor(context.resources.getColor(R.color.plvlw_more_setting_action_popup_layout_not_selected_item_text))
        }
    }

    override fun onClick(v: View?) {
        val isAudioMode = onViewActionListener?.isAudioMode() ?: false
        onViewActionListener?.onChangeAudioMode(!isAudioMode)
        hideMoreSettingPopupMenu?.invoke()
    }

    interface OnViewActionListener {
        fun isAudioMode(): Boolean
        fun onChangeAudioMode(isAudioMode: Boolean)
        fun isMediaPlaying(): Boolean
        fun isLowLatencyMode(): Boolean
        fun isJoinRtcChannel(): Boolean
    }

}