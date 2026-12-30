package com.easefun.polyv.livewatch.modules.content.toolbar.moresetting.actions

import android.app.Activity
import android.content.Context
import android.util.AttributeSet
import android.view.View
import com.easefun.polyv.livewatch.R
import com.easefun.polyv.livewatch.modules.player.floating.PLVLWFloatingWindow
import com.easefun.polyv.livewatch.scenes.coroutineScope
import com.plv.foundationsdk.component.di.PLVDependManager
import com.plv.foundationsdk.component.livedata.waitFirst
import kotlinx.coroutines.launch

/**
 * @author Hoshiiro
 */
class PLVLWMoreFloatWindowAction @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVLWMoreSettingAction(context, attrs, defStyleAttr) {

    var onViewActionListener: OnViewActionListener? = null

    override fun iconResource() = R.drawable.plvlw_more_float_window_icon

    override fun titleResource() = R.string.plv_player_floating

    override fun beforeShowMoreSettingLayout() {
        val canShowFloatingWindowStatus = onViewActionListener?.canShowFloatingWindowStatus() ?: false
        context.coroutineScope.launch {
            val globalRtcRecordSettingData = liveRoomDataManager.classDetailVO.waitFirst()?.data?.data?.globalRtcRecordSetting
            if (globalRtcRecordSettingData != null && globalRtcRecordSettingData.isFenestrulePlayEnabled) {
                visibility = if (canShowFloatingWindowStatus) VISIBLE else GONE
            } else {
                visibility = GONE
            }
        }
    }

    override fun onClick(v: View?) {
        val floatWindow = PLVDependManager.onScope(context).get(PLVLWFloatingWindow::class.java)
        floatWindow.showByUser(!floatWindow.isRequestingShowByUser) {
            if (it != null) {
                it.run()
                (context as Activity).finish()
            }
        }
        hideMoreSettingPopupMenu?.invoke()
    }

    interface OnViewActionListener {
        fun canShowFloatingWindowStatus(): Boolean
    }

}