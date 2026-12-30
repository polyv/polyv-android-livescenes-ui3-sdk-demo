package com.easefun.polyv.livewatch.modules.content.interactsidebar.actions

import android.arch.lifecycle.LifecycleOwner
import android.arch.lifecycle.Observer
import android.content.Context
import android.util.AttributeSet
import android.view.View
import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager
import com.easefun.polyv.livewatch.R
import com.plv.socket.event.interact.PLVCallAppEvent

/**
 * @author Hoshiiro
 */
class PLVLWInteractSideBarQuestionnaireAction @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVLWInteractSideBarAction(context, attrs, defStyleAttr) {

    override val sideBarView by lazy {
        SideBarView(context).apply {
            interactSideBarActionIv.setImageResource(R.drawable.plvlw_interact_side_bar_questionnaire_icon)
            interactSideBarActionTv.setText(R.string.plvlw_interact_questionnaire_icon_text)
            setOnClickListener(this@PLVLWInteractSideBarQuestionnaireAction)
        }
    }

    override val popupView by lazy {
        PopupView(context).apply {
            interactSideBarActionIv.setImageResource(R.drawable.plvlw_interact_side_bar_questionnaire_icon)
            interactSideBarActionTv.setText(R.string.plvlw_interact_questionnaire_icon_text)
            interactSideBarActionName.setText(R.string.plvlw_interact_questionnaire_title)
            setOnClickListener(this@PLVLWInteractSideBarQuestionnaireAction)
        }
    }

    private var questionnaireEvent: PLVCallAppEvent.ValueBean.DataBean? = null

    var onViewActionListener: OnViewActionListener? = null

    override fun onInit(liveRoomDataManager: IPLVLiveRoomDataManager) {
        liveRoomDataManager.interactEntranceData.observe(context as LifecycleOwner, Observer { entranceData ->
            questionnaireEvent = entranceData?.firstOrNull { it.isShowQuestionnaireEvent }
            updateQuestionnaireStatus()
        })
    }

    private fun updateQuestionnaireStatus() {
        val questionnaireEvent = questionnaireEvent
        if (questionnaireEvent == null || !questionnaireEvent.isShow) {
            onActionHide?.invoke(this)
        } else {
            onActionVisible?.invoke(this)
        }
    }

    override fun onClick(v: View?) {
        onViewActionListener?.onShowQuestionnaire()
    }

    interface OnViewActionListener {
        fun onShowQuestionnaire()
    }

}