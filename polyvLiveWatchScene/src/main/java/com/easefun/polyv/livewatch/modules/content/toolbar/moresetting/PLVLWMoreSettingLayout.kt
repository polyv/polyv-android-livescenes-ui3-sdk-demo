package com.easefun.polyv.livewatch.modules.content.toolbar.moresetting

import android.arch.lifecycle.LifecycleOwner
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager
import com.easefun.polyv.livecommon.module.modules.player.PLVPlayerState
import com.easefun.polyv.livecommon.module.utils.layout.PLVFrameLayout
import com.easefun.polyv.livecommon.ui.widget.menudrawer.Position
import com.easefun.polyv.livewatch.R
import com.easefun.polyv.livewatch.modules.chatroom.content.fragment.PLVLWChatMessageFilterType
import com.easefun.polyv.livewatch.modules.content.toolbar.moresetting.actions.PLVLWMoreAudioModeAction
import com.easefun.polyv.livewatch.modules.content.toolbar.moresetting.actions.PLVLWMoreBitRateAction
import com.easefun.polyv.livewatch.modules.content.toolbar.moresetting.actions.PLVLWMoreBitRateLayout
import com.easefun.polyv.livewatch.modules.content.toolbar.moresetting.actions.PLVLWMoreChatOnlyTeacherAction
import com.easefun.polyv.livewatch.modules.content.toolbar.moresetting.actions.PLVLWMoreFloatWindowAction
import com.easefun.polyv.livewatch.modules.content.toolbar.moresetting.actions.PLVLWMoreLowLatencyAction
import com.easefun.polyv.livewatch.modules.content.toolbar.moresetting.actions.PLVLWMorePlaySettingAction
import com.easefun.polyv.livewatch.modules.content.toolbar.moresetting.actions.PLVLWMoreSettingAction
import com.easefun.polyv.livewatch.modules.content.toolbar.moresetting.actions.PLVLWMoreSettingInteractDynamicAction
import com.easefun.polyv.livewatch.modules.content.toolbar.moresetting.actions.PLVLWMoreShowAnnouncementAction
import com.easefun.polyv.livewatch.modules.content.toolbar.moresetting.actions.PLVLWMoreSpeedAction
import com.easefun.polyv.livewatch.modules.content.toolbar.moresetting.actions.PLVLWMoreSpeedLayout
import com.easefun.polyv.livewatch.modules.content.toolbar.moresetting.actions.PLVLWMoreSwitchLanguageAction
import com.easefun.polyv.livewatch.modules.content.toolbar.moresetting.actions.PLVLWMoreSwitchLineAction
import com.easefun.polyv.livewatch.modules.content.toolbar.moresetting.actions.PLVLWMoreSwitchLineLayout
import com.easefun.polyv.livewatch.scenes.hidePopupMenu
import com.easefun.polyv.livewatch.scenes.showPopupMenu
import com.google.android.flexbox.FlexboxLayout
import com.plv.business.model.video.PLVDefinitionVO
import com.plv.foundationsdk.utils.PLVSugarUtil
import com.plv.thirdpart.blankj.utilcode.util.ConvertUtils
import com.plv.thirdpart.blankj.utilcode.util.ScreenUtils

/**
 * @author Hoshiiro
 */
class PLVLWMoreSettingLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVFrameLayout(context, attrs, defStyleAttr) {

    private val moreSettingActionContainer by lazy { findViewById<FlexboxLayout>(R.id.plvlw_more_setting_action_container) }

    private val moreSettingActions = mutableListOf<PLVLWMoreSettingAction>()

    var onViewActionListener: OnViewActionListener? = null

    init {
        LayoutInflater.from(context).inflate(R.layout.plvlw_more_setting_layout, this)
    }

    override fun onInit(liveRoomDataManager: IPLVLiveRoomDataManager) {
        registerAction(PLVLWMoreChatOnlyTeacherAction(context).apply {
            onViewActionListener = object : PLVLWMoreChatOnlyTeacherAction.OnViewActionListener {
                override fun currentChatMessageFilterType(): PLVLWChatMessageFilterType {
                    return this@PLVLWMoreSettingLayout.onViewActionListener?.currentChatMessageFilterType()
                        ?: PLVLWChatMessageFilterType.SHOW_ALL
                }

                override fun onChangeChatMessageFilterType(filterType: PLVLWChatMessageFilterType) {
                    this@PLVLWMoreSettingLayout.onViewActionListener?.onChangeChatMessageFilterType(filterType)
                }
            }
        })
        registerAction(PLVLWMoreShowAnnouncementAction(context).apply {
            onShowAnnouncement = { onViewActionListener?.onShowAnnouncement() }
        })
        registerAction(PLVLWMoreAudioModeAction(context).apply {
            onViewActionListener = object : PLVLWMoreAudioModeAction.OnViewActionListener {
                override fun isAudioMode(): Boolean {
                    return this@PLVLWMoreSettingLayout.onViewActionListener?.isAudioMode() ?: false
                }

                override fun onChangeAudioMode(isAudioMode: Boolean) {
                    this@PLVLWMoreSettingLayout.onViewActionListener?.onChangeAudioMode(isAudioMode)
                }

                override fun isMediaPlaying(): Boolean {
                    return this@PLVLWMoreSettingLayout.onViewActionListener?.isMediaPlaying() ?: false
                }

                override fun isLowLatencyMode(): Boolean {
                    return this@PLVLWMoreSettingLayout.onViewActionListener?.isLowLatencyMode() ?: false
                }

                override fun isJoinRtcChannel(): Boolean {
                    return this@PLVLWMoreSettingLayout.onViewActionListener?.isJoinRtcChannel() ?: false
                }
            }
        })
        registerAction(PLVLWMoreBitRateAction(context).apply {
            onViewActionListener = object : PLVLWMoreBitRateLayout.OnViewActionListener {
                override fun currentBitRateIndex(): Int {
                    return this@PLVLWMoreSettingLayout.onViewActionListener?.currentBitRateIndex() ?: -1
                }

                override fun supportBitRates(): List<PLVDefinitionVO> {
                    return this@PLVLWMoreSettingLayout.onViewActionListener?.supportBitRates() ?: emptyList()
                }

                override fun onChangeBitRate(bitRate: PLVDefinitionVO) {
                    this@PLVLWMoreSettingLayout.onViewActionListener?.onChangeBitRate(bitRate)
                }

                override fun isMediaPlaying(): Boolean {
                    return this@PLVLWMoreSettingLayout.onViewActionListener?.isMediaPlaying() ?: false
                }

                override fun isAudioMode(): Boolean {
                    return this@PLVLWMoreSettingLayout.onViewActionListener?.isAudioMode() ?: false
                }

                override fun isLowLatencyMode(): Boolean {
                    return this@PLVLWMoreSettingLayout.onViewActionListener?.isLowLatencyMode() ?: false
                }

                override fun isJoinRtcChannel(): Boolean {
                    return this@PLVLWMoreSettingLayout.onViewActionListener?.isJoinRtcChannel() ?: false
                }
            }
        })
        registerAction(PLVLWMoreSpeedAction(context).apply {
            onViewActionListener = object : PLVLWMoreSpeedLayout.OnViewActionListener {
                override fun currentSpeed(): Float {
                    return this@PLVLWMoreSettingLayout.onViewActionListener?.currentSpeed() ?: 1F
                }

                override fun onChangeSpeed(newSpeed: Float) {
                    this@PLVLWMoreSettingLayout.onViewActionListener?.onChangeSpeed(newSpeed)
                }
            }
        })
        registerAction(PLVLWMoreFloatWindowAction(context).apply {
            onViewActionListener = object : PLVLWMoreFloatWindowAction.OnViewActionListener {
                override fun canShowFloatingWindowStatus(): Boolean {
                    return this@PLVLWMoreSettingLayout.onViewActionListener?.canShowFloatingWindowStatus() ?: false
                }
            }
        })
        registerAction(PLVLWMorePlaySettingAction(context))
        registerAction(PLVLWMoreSwitchLineAction(context).apply {
            onViewActionListener = object : PLVLWMoreSwitchLineLayout.OnViewActionListener {
                override fun linesCount(): Int {
                    return this@PLVLWMoreSettingLayout.onViewActionListener?.linesCount() ?: 0
                }

                override fun currentLineIndex(): Int {
                    return this@PLVLWMoreSettingLayout.onViewActionListener?.currentLineIndex() ?: 0
                }

                override fun onChangeLine(index: Int) {
                    this@PLVLWMoreSettingLayout.onViewActionListener?.onChangeLine(index)
                }

                override fun isMediaPlaying(): Boolean {
                    return this@PLVLWMoreSettingLayout.onViewActionListener?.isMediaPlaying() ?: false
                }

                override fun isLowLatencyMode(): Boolean {
                    return this@PLVLWMoreSettingLayout.onViewActionListener?.isLowLatencyMode() ?: false
                }

                override fun isJoinRtcChannel(): Boolean {
                    return this@PLVLWMoreSettingLayout.onViewActionListener?.isJoinRtcChannel() ?: false
                }
            }
        })
        registerAction(PLVLWMoreLowLatencyAction(context).apply {
            onViewActionListener = object : PLVLWMoreLowLatencyAction.OnViewActionListener {
                override fun isLowLatencyMode(): Boolean {
                    return this@PLVLWMoreSettingLayout.onViewActionListener?.isLowLatencyMode() ?: false
                }

                override fun onChangeLowLatencyMode(isLowLatency: Boolean) {
                    this@PLVLWMoreSettingLayout.onViewActionListener?.onChangeLowLatencyMode(isLowLatency)
                }

                override fun isMediaPlaying(): Boolean {
                    return this@PLVLWMoreSettingLayout.onViewActionListener?.isMediaPlaying() ?: false
                }

                override fun isJoinLinkMic(): Boolean {
                    return this@PLVLWMoreSettingLayout.onViewActionListener?.isJoinLinkMic() ?: false
                }
            }
        })
        registerAction(PLVLWMoreSwitchLanguageAction(context))

        observeInteractDynamicAction()
    }

    private fun observeInteractDynamicAction() {
        val showLotteryRecord = "CLICK_LOTTERY_PENDANT"
        val unacceptFunctions = listOf(showLotteryRecord)
        liveRoomDataManager.interactStatusData.observe(context as LifecycleOwner) { interactStatusData ->
            val dynamicActions = interactStatusData?.value?.dataArray ?: return@observe
            dynamicActions
                .forEach { action ->
                    val event = action.event
                    if (unacceptFunctions.contains(event)) {
                        return@forEach
                    }
                    val exist = moreSettingActions.filterIsInstance<PLVLWMoreSettingInteractDynamicAction>()
                        .find { it.event == event }
                    if (exist != null) {
                        exist.bindDynamicActionData(action)
                    } else {
                        val newAction = PLVLWMoreSettingInteractDynamicAction(context)
                        newAction.bindDynamicActionData(action)
                        newAction.onClickDynamicAction = { payload ->
                            onViewActionListener?.onCallInteractDynamicAction(payload)
                        }
                        registerAction(newAction)
                    }
                }
        }
    }

    private fun registerAction(action: PLVLWMoreSettingAction) {
        action.init(liveRoomDataManager)
        action.hideMoreSettingPopupMenu = { hide() }
        moreSettingActions.add(action)
        val actionWidth = ScreenUtils.getScreenOrientatedWidth() / 4
        moreSettingActionContainer.addView(action, actionWidth, ConvertUtils.dp2px(76F))
    }

    fun show() {
        moreSettingActions.forEach { it.beforeShowMoreSettingLayout() }
        if (ScreenUtils.isPortrait()) {
            getChildAt(0).setBackgroundResource(R.drawable.plvlw_common_popup_background_port)
            context.showPopupMenu(this, Position.BOTTOM, ConvertUtils.dp2px(274F))
        } else {
            getChildAt(0).setBackgroundResource(R.drawable.plvlw_common_popup_background_land)
            context.showPopupMenu(this, Position.END, ConvertUtils.dp2px(375F))
        }
    }

    fun hide() {
        context.hidePopupMenu(this)
    }

    fun onPlayerStateChanged(playerState: PLVPlayerState) {
        findAction<PLVLWMoreBitRateAction>().onPlayerStateChanged(playerState)
        findAction<PLVLWMoreSwitchLineAction>().onPlayerStateChanged(playerState)
    }

    private inline fun <reified T : PLVLWMoreSettingAction> findAction(): T {
        return moreSettingActions.filterIsInstance<T>().first()
    }

    interface OnViewActionListener {
        fun onShowAnnouncement()
        fun isAudioMode(): Boolean
        fun onChangeAudioMode(isAudioMode: Boolean)
        fun currentBitRateIndex(): Int
        fun supportBitRates(): List<PLVDefinitionVO>
        fun onChangeBitRate(bitRate: PLVDefinitionVO)
        fun linesCount(): Int
        fun currentLineIndex(): Int
        fun onChangeLine(index: Int)
        fun currentSpeed(): Float
        fun onChangeSpeed(newSpeed: Float)
        fun isLowLatencyMode(): Boolean
        fun onChangeLowLatencyMode(isLowLatency: Boolean)
        fun isMediaPlaying(): Boolean
        fun isJoinRtcChannel(): Boolean
        fun isJoinLinkMic(): Boolean
        fun currentChatMessageFilterType(): PLVLWChatMessageFilterType
        fun onChangeChatMessageFilterType(filterType: PLVLWChatMessageFilterType)
        fun onCallInteractDynamicAction(payload: String)
        fun canShowFloatingWindowStatus(): Boolean
    }

}