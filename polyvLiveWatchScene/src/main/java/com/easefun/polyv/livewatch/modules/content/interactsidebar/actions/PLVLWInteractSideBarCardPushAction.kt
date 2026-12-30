package com.easefun.polyv.livewatch.modules.content.interactsidebar.actions

import android.content.Context
import android.util.AttributeSet
import android.view.View
import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager
import com.easefun.polyv.livecommon.module.modules.chatroom.presenter.PLVChatroomPresenter
import com.easefun.polyv.livecommon.module.modules.chatroom.view.PLVAbsChatroomView
import com.easefun.polyv.livecommon.module.modules.interact.cardpush.PLVCardLookTimeLocalRepository
import com.easefun.polyv.livecommon.module.utils.imageloader.PLVImageLoader
import com.easefun.polyv.livewatch.R
import com.easefun.polyv.livewatch.scenes.coroutineScope
import com.plv.foundationsdk.component.coroutine.subscribeAsResult
import com.plv.livescenes.model.interact.PLVCardPushVO
import com.plv.socket.event.interact.PLVNewsPushStartEvent
import com.plv.socket.event.interact.PLVShowPushCardEvent
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import net.polyv.android.common.libs.lang.Duration.Companion.millis

/**
 * @author Hoshiiro
 */
class PLVLWInteractSideBarCardPushAction @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVLWInteractSideBarAction(context, attrs, defStyleAttr) {

    override val sideBarView by lazy {
        SideBarView(context).apply {
            setOnClickListener(this@PLVLWInteractSideBarCardPushAction)
        }
    }

    override val popupView by lazy {
        PopupView(context).apply {
            interactSideBarActionName.setText(R.string.plvlw_interact_card_push_title)
            setOnClickListener(this@PLVLWInteractSideBarCardPushAction)
        }
    }

    private var cardPushStartEvent: PLVNewsPushStartEvent? = null
    private var cardPushInfo: PLVCardPushVO? = null
    private var loopUpdateLookingJob: Job? = null

    var onViewActionListener: OnViewActionListener? = null

    override fun onInit(liveRoomDataManager: IPLVLiveRoomDataManager) {
        val chatroomPresenter = liveRoomDataManager.usePresenter(PLVChatroomPresenter::class.java)
        chatroomPresenter.registerView(chatroomView)
    }

    private val chatroomView = object : PLVAbsChatroomView() {
        override fun onNewsPushStartMessage(newsPushStartEvent: PLVNewsPushStartEvent) {
            context.coroutineScope.launch {
                cardPushStartEvent = newsPushStartEvent
                val chatroomPresenter = liveRoomDataManager.usePresenter(PLVChatroomPresenter::class.java)
                val id = newsPushStartEvent.id
                cardPushInfo = chatroomPresenter.getCardPushInfo(id).subscribeAsResult().getOrThrow()
                onCardPushStart()
            }
        }

        override fun onNewsPushCancelMessage() {
            context.coroutineScope.launch {
                onCardPushCancel()
            }
        }
    }

    private fun onCardPushStart() {
        val cardPushStartEvent = cardPushStartEvent ?: return
        val cardPushInfo = cardPushInfo ?: return
        val id = cardPushStartEvent.id
        val needLookTime = cardPushStartEvent.lookTime
        val alreadyLookTime = PLVCardLookTimeLocalRepository.getCache(id)
        val keepEntrance = cardPushStartEvent.isEntrance
        val needKeepLooking = alreadyLookTime < needLookTime

        if (cardPushInfo.isCustomType) {
            val image = cardPushInfo.data.enterImage
            PLVImageLoader.getInstance().loadImage(image, sideBarView.interactSideBarActionIv)
            PLVImageLoader.getInstance().loadImage(image, popupView.interactSideBarActionIv)
        } else {
            sideBarView.interactSideBarActionIv.setImageResource(R.drawable.plvlw_interact_side_bar_card_push_icon)
            popupView.interactSideBarActionIv.setImageResource(R.drawable.plvlw_interact_side_bar_card_push_icon)
        }

        loopUpdateLookingTime()

        if (needKeepLooking || keepEntrance) {
            onActionVisible?.invoke(this)
        }
    }

    private fun loopUpdateLookingTime() {
        loopUpdateLookingJob?.cancel()
        loopUpdateLookingJob = context.coroutineScope.launch {
            val cardPushStartEvent = cardPushStartEvent ?: return@launch
            val cardPushInfo = cardPushInfo ?: return@launch
            val id = cardPushStartEvent.id
            val needLookTime = cardPushStartEvent.lookTime
            var lookTime = PLVCardLookTimeLocalRepository.getCache(id)
            val keepEntrance = cardPushStartEvent.isEntrance

            while (isActive) {
                val restLookTime = needLookTime - lookTime
                if (restLookTime <= 0) {
                    sideBarView.interactSideBarActionTv.setText(R.string.plvlw_interact_card_push_receive)
                    popupView.interactSideBarActionTv.setText(R.string.plvlw_interact_card_push_receive)
                    if (!keepEntrance) {
                        onActionHide?.invoke(this@PLVLWInteractSideBarCardPushAction)
                    }
                    this@PLVLWInteractSideBarCardPushAction.callOnClick()
                    return@launch
                }
                val restLookTimeStr = restLookTime.millis().toTimeString()
                sideBarView.interactSideBarActionTv.text = restLookTimeStr
                popupView.interactSideBarActionTv.text = restLookTimeStr
                delay(1000)
                lookTime += 1000
                PLVCardLookTimeLocalRepository.saveCache(id, lookTime)
            }
        }
    }

    private fun onCardPushCancel() {
        loopUpdateLookingJob?.cancel()
        cardPushStartEvent = null
        cardPushInfo = null
        onActionHide?.invoke(this)
    }

    override fun onClick(v: View?) {
        val cardPushStartEvent = cardPushStartEvent ?: return
        val id = cardPushStartEvent.id
        val needLookTime = cardPushStartEvent.lookTime
        val alreadyLookTime = PLVCardLookTimeLocalRepository.getCache(id)
        val needKeepLooking = alreadyLookTime < needLookTime
        if (needKeepLooking) {
            return
        }
        onViewActionListener?.onShowCardPush(PLVShowPushCardEvent(cardPushStartEvent))
    }

    interface OnViewActionListener {
        fun onShowCardPush(event: PLVShowPushCardEvent)
    }

}