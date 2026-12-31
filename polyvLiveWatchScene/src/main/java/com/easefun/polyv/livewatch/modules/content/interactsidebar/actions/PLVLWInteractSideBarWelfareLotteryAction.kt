package com.easefun.polyv.livewatch.modules.content.interactsidebar.actions

import android.content.Context
import androidx.appcompat.widget.AppCompatImageView
import android.util.AttributeSet
import android.view.View
import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager
import com.easefun.polyv.livecommon.module.modules.interact.lottery.welfarelottery.PLVWelfareLotteryManager
import com.easefun.polyv.livewatch.R
import com.plv.foundationsdk.component.di.PLVDependManager

class PLVLWInteractSideBarWelfareLotteryAction @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVLWInteractSideBarAction(context, attrs, defStyleAttr) {

    override val sideBarView by lazy {
        SideBarView(context).apply {
            setOnClickListener(this@PLVLWInteractSideBarWelfareLotteryAction)
        }
    }

    override val popupView by lazy {
        PopupView(context).apply {
            interactSideBarActionName.setText(R.string.plvlw_interact_lottery_title)
            setOnClickListener(this@PLVLWInteractSideBarWelfareLotteryAction)
        }
    }

    override fun onInit(liveRoomDataManager: IPLVLiveRoomDataManager) {
        val welfareLotteryManager = PLVDependManager.onScope(context).get(PLVWelfareLotteryManager::class.java)

        welfareLotteryManager.registerView(object : AppCompatImageView(context) {
            override fun setVisibility(visibility: Int) {
                val visible = visibility == View.VISIBLE
                if (visible) {
                    onActionVisible?.invoke(this@PLVLWInteractSideBarWelfareLotteryAction)
                } else {
                    onActionHide?.invoke(this@PLVLWInteractSideBarWelfareLotteryAction)
                }
            }
        }, null, null)
        welfareLotteryManager.registerView(
            sideBarView.interactSideBarActionIv,
            sideBarView.interactSideBarActionTv,
            null
        )
        welfareLotteryManager.registerView(
            popupView.interactSideBarActionIv,
            popupView.interactSideBarActionTv,
            null
        )
    }

}