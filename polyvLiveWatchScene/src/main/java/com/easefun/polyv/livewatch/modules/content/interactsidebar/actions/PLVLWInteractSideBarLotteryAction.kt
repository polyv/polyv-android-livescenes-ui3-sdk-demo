package com.easefun.polyv.livewatch.modules.content.interactsidebar.actions

import android.arch.lifecycle.LifecycleOwner
import android.arch.lifecycle.Observer
import android.content.Context
import android.util.AttributeSet
import android.view.View
import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager
import com.easefun.polyv.livecommon.module.utils.imageloader.PLVImageLoader
import com.easefun.polyv.livewatch.R
import com.easefun.polyv.livewatch.scenes.coroutineScope
import com.plv.foundationsdk.utils.PLVTimeUnit.Companion.seconds
import com.plv.livescenes.model.interact.PLVWebviewUpdateAppStatusVO
import com.plv.socket.event.interact.PLVShowLotteryEvent
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import net.polyv.android.common.libs.lang.Duration.Companion.millis

/**
 * @author Hoshiiro
 */
private val TAG = "PLVLWInteractSideBarLotteryAction"

private val LOTTERY_STATUS_DELAY_TIME = "delayTime"
private val LOTTERY_STATUS_RUNNING = "running"
private val LOTTERY_STATUS_OVER = "over"

class PLVLWInteractSideBarLotteryAction @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVLWInteractSideBarAction(context, attrs, defStyleAttr) {

    override val sideBarView by lazy {
        SideBarView(context).apply {
            setOnClickListener(this@PLVLWInteractSideBarLotteryAction)
        }
    }

    override val popupView by lazy {
        PopupView(context).apply {
            interactSideBarActionName.setText(R.string.plvlw_interact_lottery_title)
            setOnClickListener(this@PLVLWInteractSideBarLotteryAction)
        }
    }

    private var lotteryEvent: PLVWebviewUpdateAppStatusVO.Value.Function? = null
    private var loopUpdateCountDownJob: Job? = null

    var onViewActionListener: OnViewActionListener? = null

    override fun onInit(liveRoomDataManager: IPLVLiveRoomDataManager) {
        liveRoomDataManager.interactStatusData.observe(context as LifecycleOwner, Observer { statusData ->
            statusData ?: return@Observer
            if (statusData.event != "UPDATE_IAR_PENDANT") {
                return@Observer
            }
            lotteryEvent = statusData.value?.dataArray?.firstOrNull { it.event == "CLICK_LOTTERY_PENDANT" }
            updateLotteryStatus()
        })
    }

    private fun updateLotteryStatus() {
        val lotteryEvent = lotteryEvent
        if (lotteryEvent == null || !lotteryEvent.isShow) {
            onLotteryHide()
            return
        }

        if (lotteryEvent.iconUrl.isNullOrEmpty()) {
            sideBarView.interactSideBarActionIv.setImageResource(R.drawable.plvlw_interact_side_bar_lottery_icon)
            popupView.interactSideBarActionIv.setImageResource(R.drawable.plvlw_interact_side_bar_lottery_icon)
        } else {
            PLVImageLoader.getInstance().loadImage(lotteryEvent.iconUrl, sideBarView.interactSideBarActionIv)
            PLVImageLoader.getInstance().loadImage(lotteryEvent.iconUrl, popupView.interactSideBarActionIv)
        }

        when (lotteryEvent.status) {
            LOTTERY_STATUS_DELAY_TIME -> {
                onLotteryCountDown()
                onActionVisible?.invoke(this)
            }

            LOTTERY_STATUS_RUNNING -> {
                onLotteryRunning()
                onActionVisible?.invoke(this)
            }

            LOTTERY_STATUS_OVER -> {
                onLotteryOver()
                onActionVisible?.invoke(this)
            }

            else -> onLotteryHide()
        }
    }

    private fun onLotteryCountDown() {
        val lotteryEvent = lotteryEvent ?: return
        val runningTimestamp = System.currentTimeMillis() + lotteryEvent.delayTime.seconds().toMillis()

        loopUpdateCountDownJob?.cancel()
        loopUpdateCountDownJob = context.coroutineScope.launch {
            while (isActive) {
                val currentTimestamp = System.currentTimeMillis()
                if (currentTimestamp >= runningTimestamp) {
                    onLotteryRunning()
                    return@launch
                }
                val countDownTime = runningTimestamp - currentTimestamp
                val countDownTimeStr = countDownTime.millis().toTimeString()
                sideBarView.interactSideBarActionTv.text = countDownTimeStr
                popupView.interactSideBarActionTv.text = countDownTimeStr
                delay(1000)
            }
        }
    }

    private fun onLotteryRunning() {
        loopUpdateCountDownJob?.cancel()
        sideBarView.interactSideBarActionTv.setText(R.string.plv_lottery_running)
        popupView.interactSideBarActionTv.setText(R.string.plv_lottery_running)
    }

    private fun onLotteryOver() {
        loopUpdateCountDownJob?.cancel()
        sideBarView.interactSideBarActionTv.setText(R.string.plv_lottery_over)
        popupView.interactSideBarActionTv.setText(R.string.plv_lottery_over)
    }

    private fun onLotteryHide() {
        loopUpdateCountDownJob?.cancel()
        lotteryEvent = null
        onActionHide?.invoke(this)
    }

    override fun onClick(v: View?) {
        if (lotteryEvent?.status in listOf(LOTTERY_STATUS_RUNNING, LOTTERY_STATUS_OVER)) {
            onViewActionListener?.onShowLottery(PLVShowLotteryEvent())
        }
    }

    interface OnViewActionListener {
        fun onShowLottery(event: PLVShowLotteryEvent)
    }

}