package com.easefun.polyv.livewatch.modules.content.toolbar.moresetting.actions

import android.content.Context
import android.util.AttributeSet
import android.view.View
import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager
import com.easefun.polyv.livewatch.R

/**
 * @author Hoshiiro
 */
class PLVLWMoreShowAnnouncementAction @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVLWMoreSettingAction(context, attrs, defStyleAttr) {

    var onShowAnnouncement: (() -> Unit)? = null

    override fun iconResource(): Int = R.drawable.plvlw_more_show_announcement_icon

    override fun titleResource(): Int = R.string.plv_live_bulletin

    override fun onInit(liveRoomDataManager: IPLVLiveRoomDataManager) {

    }

    override fun beforeShowMoreSettingLayout() {
        val isPlayback = !liveRoomDataManager.config.isLive
        visibility = if (isPlayback) GONE else VISIBLE
    }

    override fun onClick(v: View?) {
        onShowAnnouncement?.invoke()
        hideMoreSettingPopupMenu?.invoke()
    }

}