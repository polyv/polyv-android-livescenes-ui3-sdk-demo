package com.easefun.polyv.livewatch.modules.content.toolbar.moresetting.actions

import android.content.Context
import android.util.AttributeSet
import android.view.View
import com.easefun.polyv.livecommon.ui.widget.PLVPlaySettingPopupWindow
import com.easefun.polyv.livewatch.R
import com.easefun.polyv.livewatch.scenes.coroutineScope
import com.plv.foundationsdk.component.livedata.waitFirst
import kotlinx.coroutines.launch

class PLVLWMorePlaySettingAction @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVLWMoreSettingAction(context, attrs, defStyleAttr) {
    private val playSettingLayout by lazy { PLVPlaySettingPopupWindow(this) }

    override fun iconResource() = R.drawable.plvlw_chatroom_more_play_setting

    override fun titleResource() = R.string.plv_live_play_setting

    override fun beforeShowMoreSettingLayout() {
        context.coroutineScope.launch {
            val globalRtcRecordSettingData = liveRoomDataManager.classDetailVO.waitFirst()?.data?.data?.globalRtcRecordSetting
            if (globalRtcRecordSettingData != null && globalRtcRecordSettingData.isFenestrulePlayEnabled) {
                visibility = VISIBLE
            } else {
                visibility = GONE
            }
        }
    }

    override fun onClick(v: View?) {
        playSettingLayout.show()
        hideMoreSettingPopupMenu?.invoke()
    }

}