package com.easefun.polyv.livewatch.modules.content.interactsidebar.actions

import android.arch.lifecycle.LifecycleOwner
import android.arch.lifecycle.Observer
import android.content.Context
import android.util.AttributeSet
import android.view.View
import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager
import com.easefun.polyv.livecommon.module.modules.redpack.viewmodel.PLVRedpackViewModel
import com.easefun.polyv.livecommon.module.modules.redpack.viewmodel.vo.PLVDelayRedpackVO
import com.easefun.polyv.livewatch.R
import com.easefun.polyv.livewatch.scenes.coroutineScope
import com.plv.foundationsdk.component.di.PLVDependManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import net.polyv.android.common.libs.lang.Duration.Companion.millis

/**
 * @author Hoshiiro
 */
class PLVLWInteractSideBarRedpackAction @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVLWInteractSideBarAction(context, attrs, defStyleAttr) {

    override val sideBarView by lazy {
        SideBarView(context).apply {
            interactSideBarActionIv.setImageResource(R.drawable.plvlw_interact_side_bar_password_redpack_icon)
            setOnClickListener(this@PLVLWInteractSideBarRedpackAction)
        }
    }

    override val popupView by lazy {
        PopupView(context).apply {
            interactSideBarActionIv.setImageResource(R.drawable.plvlw_interact_side_bar_password_redpack_icon)
            interactSideBarActionName.setText(R.string.plv_red_paper_name)
            setOnClickListener(this@PLVLWInteractSideBarRedpackAction)
        }
    }

    private var redpackVO: PLVDelayRedpackVO? = null
    private var loopUpdateCountDownJob: Job? = null

    override fun onInit(liveRoomDataManager: IPLVLiveRoomDataManager) {
        val redpackViewModel = PLVDependManager.onScope(context).get(PLVRedpackViewModel::class.java)
        redpackViewModel.updateDelayRedpackStatus(liveRoomDataManager.config.channelId)
        redpackViewModel.delayRedpackLiveData.observe(context as LifecycleOwner, Observer { redpack ->
            redpackVO = redpack
            if (redpack != null && redpack.redpackSendTime > System.currentTimeMillis()) {
                onRedpackCountDown()
                onActionVisible?.invoke(this)
            } else {
                onRedpackHide()
            }
        })
    }

    private fun onRedpackCountDown() {
        val redpackVO = redpackVO ?: return
        val startTimestamp = redpackVO.redpackSendTime

        loopUpdateCountDownJob?.cancel()
        loopUpdateCountDownJob = context.coroutineScope.launch {
            while (isActive) {
                val currentTimestamp = System.currentTimeMillis()
                if (currentTimestamp >= startTimestamp) {
                    onRedpackHide()
                    return@launch
                }
                val countDownTime = startTimestamp - currentTimestamp
                val countDownTimeStr = countDownTime.millis().toTimeString()
                sideBarView.interactSideBarActionTv.text = countDownTimeStr
                popupView.interactSideBarActionTv.text = countDownTimeStr
                delay(1000)
            }
        }
    }

    private fun onRedpackHide() {
        loopUpdateCountDownJob?.cancel()
        redpackVO = null
        onActionHide?.invoke(this)
    }

    override fun onClick(v: View?) {

    }

}