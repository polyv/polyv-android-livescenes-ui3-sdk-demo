package com.easefun.polyv.livewatch.modules.content.toolbar

import android.app.Activity
import android.arch.lifecycle.LifecycleOwner
import android.arch.lifecycle.Observer
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.support.constraint.ConstraintLayout
import android.support.v4.app.Fragment
import android.util.AttributeSet
import android.util.Pair
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager
import com.easefun.polyv.livecommon.module.modules.chatroom.presenter.PLVChatroomPresenter
import com.easefun.polyv.livecommon.module.modules.commodity.viewmodel.PLVCommodityViewModel
import com.easefun.polyv.livecommon.module.modules.player.PLVPlayerState
import com.easefun.polyv.livecommon.module.utils.PLVToast
import com.easefun.polyv.livecommon.module.utils.layout.PLVFrameLayout
import com.easefun.polyv.livecommon.module.utils.span.PLVFaceManager
import com.easefun.polyv.livecommon.ui.widget.PLVRoundRectGradientTextView
import com.easefun.polyv.livecommon.ui.widget.scrollview.PLVMaxWidthHorizontalScrollView
import com.easefun.polyv.livescenes.chatroom.PolyvLocalMessage
import com.easefun.polyv.livescenes.chatroom.PolyvQuestionMessage
import com.easefun.polyv.livescenes.chatroom.send.img.PolyvSendLocalImgEvent
import com.easefun.polyv.livewatch.R
import com.easefun.polyv.livewatch.modules.chatroom.PLVLWChatroomFragment
import com.easefun.polyv.livewatch.modules.chatroom.content.fragment.PLVLWChatMessageFilterType
import com.easefun.polyv.livewatch.modules.commodity.PLVLWCommodityPopupLayout
import com.easefun.polyv.livewatch.modules.content.toolbar.chat.PLVLWChatMsgInputWindow
import com.easefun.polyv.livewatch.modules.content.toolbar.chat.PLVLWChatSelectImagePopupMenu
import com.easefun.polyv.livewatch.modules.content.toolbar.moresetting.PLVLWMoreSettingLayout
import com.easefun.polyv.livewatch.modules.linkmic.PLVLWLinkMicControlLayout
import com.plv.business.model.video.PLVDefinitionVO
import com.plv.foundationsdk.component.di.PLVDependManager
import com.plv.foundationsdk.utils.PLVAppUtils
import com.plv.livescenes.chatroom.PLVLocalMessage
import com.plv.livescenes.chatroom.send.img.PLVSendLocalImgEvent
import com.plv.socket.event.PLVBaseEvent
import com.plv.socket.event.chat.PLVChatEmotionEvent
import com.plv.socket.event.chat.PLVChatImgEvent
import com.plv.socket.event.chat.PLVChatQuoteVO
import com.plv.socket.event.chat.PLVSpeakEvent
import com.plv.socket.event.chat.PLVTAnswerEvent
import com.plv.socket.event.history.PLVChatImgHistoryEvent
import com.plv.socket.event.history.PLVSpeakHistoryEvent
import com.plv.socket.event.interact.PLVShowJobDetailEvent
import com.plv.socket.event.interact.PLVShowProductDetailEvent
import com.plv.thirdpart.blankj.utilcode.util.ConvertUtils
import com.plv.thirdpart.blankj.utilcode.util.ScreenUtils
import com.plv.thirdpart.blankj.utilcode.util.StringUtils
import net.polyv.android.common.libs.lang.getString

/**
 * @author Hoshiiro
 */
class PLVLWToolBarLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVFrameLayout(context, attrs, defStyleAttr), View.OnClickListener {

    private val toolBarLayoutRoot by lazy { findViewById<ConstraintLayout>(R.id.plvlw_tool_bar_layout_root) }
    private val toolBarChatInputLayout by lazy { findViewById<ConstraintLayout>(R.id.plvlw_tool_bar_chat_input_layout) }
    private val toolBarChatInputQuizIcon by lazy { findViewById<ImageView>(R.id.plvlw_tool_bar_chat_input_quiz_icon) }
    private val toolBarChatInputQuizSplit by lazy { findViewById<View>(R.id.plvlw_tool_bar_chat_input_quiz_split) }
    private val toolBarChatInputTv by lazy { findViewById<TextView>(R.id.plvlw_tool_bar_chat_input_tv) }
    private val toolBarChatEmojiIv by lazy { findViewById<ImageView>(R.id.plvlw_tool_bar_chat_emoji_iv) }
    private val toolBarChatInputQuizNewMessageTv by lazy { findViewById<PLVRoundRectGradientTextView>(R.id.plvlw_tool_bar_chat_input_quiz_new_message_tv) }
    private val toolBarToolsSv by lazy { findViewById<PLVMaxWidthHorizontalScrollView>(R.id.plvlw_tool_bar_tools_sv) }
    private val toolBarMoreIv by lazy { findViewById<ImageView>(R.id.plvlw_tool_bar_more_iv) }
    val toolBarLinkmicIv by lazy { findViewById<PLVLWLinkMicControlLayout>(R.id.plvlw_tool_bar_linkmic_ly) }
    private val toolBarRewardIv by lazy { findViewById<ImageView>(R.id.plvlw_tool_bar_reward_iv) }
    private val toolBarShoppingIv by lazy { findViewById<ImageView>(R.id.plvlw_tool_bar_shopping_iv) }
    private val toolBarPlaybackListIv by lazy { findViewById<ImageView>(R.id.plvlw_tool_bar_playback_list_iv) }
    private val toolBarLikeLayout by lazy { findViewById<ConstraintLayout>(R.id.plvlw_tool_bar_like_layout) }
    private val toolBarLikeTv by lazy { findViewById<PLVRoundRectGradientTextView>(R.id.plvlw_tool_bar_like_tv) }

    private val moreSettingLayout by lazy { PLVLWMoreSettingLayout(context) }

    private val commodityPopupLayout by lazy { PLVLWCommodityPopupLayout(context) }
    private val chatSelectImagePopupLayout by lazy { PLVLWChatSelectImagePopupMenu(context) }

    private var quoteMessage: PLVBaseEvent? = null
    var onViewActionListener: OnViewActionListener? = null

    init {
        LayoutInflater.from(context).inflate(R.layout.plvlw_tool_bar_layout, this)
        toolBarRewardIv.setOnClickListener(this)
        toolBarPlaybackListIv.setOnClickListener(this)
        toolBarShoppingIv.setOnClickListener(this)
        toolBarMoreIv.setOnClickListener(this)
        toolBarPlaybackListIv.setOnClickListener(this)
    }

    override fun onInit(liveRoomDataManager: IPLVLiveRoomDataManager) {
        initLikeIcon()
        initRewardIcon()
        initShoppingLayout()
        initChatInputLayout()
        initMoreSettingLayout()
        chatSelectImagePopupLayout.init(liveRoomDataManager)
    }

    private fun initLikeIcon() {
        val chatroomPresenter = liveRoomDataManager.usePresenter(PLVChatroomPresenter::class.java)
        chatroomPresenter.data.likesCountData.observe(context as LifecycleOwner, Observer { likesCount ->
            toolBarLikeTv.text = StringUtils.toKString(likesCount ?: 0)
        })
        toolBarLikeLayout.setOnClickListener {
            val newLikesCount = (chatroomPresenter.data.likesCountData.value ?: 0) + 1
            chatroomPresenter.sendLikeMessage()
            onViewActionListener?.onClickLikesIcon(newLikesCount)
        }
    }

    private fun initRewardIcon() {
        val isPlayback = !liveRoomDataManager.config.isLive
        toolBarRewardIv.visibility = if (isPlayback) View.GONE else View.VISIBLE
    }

    private fun initShoppingLayout() {
        commodityPopupLayout.init(liveRoomDataManager)
        commodityPopupLayout.setOnViewActionListener(object : PLVLWCommodityPopupLayout.OnViewActionListener {
            override fun onShowJobDetail(param: PLVShowJobDetailEvent?) {
                onViewActionListener?.onShowJobDetail(param)
            }

            override fun onShowProductDetail(param: PLVShowProductDetailEvent?) {
                onViewActionListener?.onShowProductDetail(param)
            }

            override fun onShowOpenLink() {
                onViewActionListener?.onShowOpenLink()
            }
        })

        val commodityViewModel = PLVDependManager.onScope(context).get(PLVCommodityViewModel::class.java)
        commodityViewModel.commodityUiStateLiveData.observe(context as LifecycleOwner) { uiState ->
            toolBarShoppingIv.visibility = if (uiState?.hasProductView == true) View.VISIBLE else View.GONE
        }
    }

    private fun initChatInputLayout() {
        toolBarChatInputLayout.setOnClickListener {
            if (canInputMessage()) {
                showChatInput(false)
            }
        }
        toolBarChatEmojiIv.setOnClickListener {
            if (canInputMessage()) {
                showChatInput(true)
            }
        }
        toolBarChatInputQuizIcon.setOnClickListener(this)
    }

    private fun initMoreSettingLayout() {
        moreSettingLayout.init(liveRoomDataManager)
        moreSettingLayout.onViewActionListener = object : PLVLWMoreSettingLayout.OnViewActionListener {
            override fun onShowAnnouncement() {
                onViewActionListener?.onShowAnnouncement()
            }

            override fun isAudioMode(): Boolean {
                return onViewActionListener?.isAudioMode() ?: false
            }

            override fun onChangeAudioMode(isAudioMode: Boolean) {
                onViewActionListener?.onChangeAudioMode(isAudioMode)
            }

            override fun currentBitRateIndex(): Int {
                return onViewActionListener?.currentBitRateIndex() ?: -1
            }

            override fun supportBitRates(): List<PLVDefinitionVO> {
                return onViewActionListener?.supportBitRates() ?: emptyList()
            }

            override fun onChangeBitRate(bitRate: PLVDefinitionVO) {
                onViewActionListener?.onChangeBitRate(bitRate)
            }

            override fun linesCount(): Int {
                return onViewActionListener?.linesCount() ?: 0
            }

            override fun currentLineIndex(): Int {
                return onViewActionListener?.currentLineIndex() ?: -1
            }

            override fun onChangeLine(index: Int) {
                onViewActionListener?.onChangeLine(index)
            }

            override fun currentSpeed(): Float {
                return onViewActionListener?.currentSpeed() ?: 1F
            }

            override fun onChangeSpeed(newSpeed: Float) {
                onViewActionListener?.onChangeSpeed(newSpeed)
            }

            override fun isLowLatencyMode(): Boolean {
                return onViewActionListener?.isLowLatencyMode() ?: false
            }

            override fun onChangeLowLatencyMode(isLowLatency: Boolean) {
                onViewActionListener?.onChangeLowLatencyMode(isLowLatency)
            }

            override fun isMediaPlaying(): Boolean {
                return onViewActionListener?.isMediaPlaying() ?: false
            }

            override fun isJoinRtcChannel(): Boolean {
                return onViewActionListener?.isJoinRtcChannel() ?: false
            }

            override fun isJoinLinkMic(): Boolean {
                return onViewActionListener?.isJoinLinkMic() ?: false
            }

            override fun currentChatMessageFilterType(): PLVLWChatMessageFilterType {
                return onViewActionListener?.currentChatMessageFilterType() ?: PLVLWChatMessageFilterType.SHOW_ALL
            }

            override fun onChangeChatMessageFilterType(filterType: PLVLWChatMessageFilterType) {
                onViewActionListener?.onChangeChatMessageFilterType(filterType)
            }

            override fun onCallInteractDynamicAction(payload: String) {
                onViewActionListener?.onCallInteractDynamicAction(payload)
            }

            override fun canShowFloatingWindowStatus(): Boolean {
                return onViewActionListener?.canShowFloatingWindowStatus() ?: false
            }
        }
    }

    fun onContentLayoutSelectedTabChanged(position: Int, fragment: Fragment?) {
        val isSelectChatFragment = fragment is PLVLWChatroomFragment
        toolBarLayoutRoot.visibility = if (isSelectChatFragment) View.VISIBLE else View.GONE
    }

    fun onChatQuizTabStateChanged(hasChatTab: Boolean, hasQuizTab: Boolean, isSelectQuizTab: Boolean) {
        toolBarChatInputQuizIcon.visibility = if (hasChatTab && hasQuizTab) View.VISIBLE else View.GONE
        toolBarChatInputQuizSplit.visibility = if (hasChatTab && hasQuizTab) View.VISIBLE else View.GONE
        toolBarChatInputQuizIcon.isSelected = isSelectQuizTab
        toolBarChatInputTv.hint = getChatInputHint()
        if (isSelectQuizTab) {
            toolBarChatInputQuizNewMessageTv.visibility = View.GONE
        }
    }

    fun onQuizNewMessage(answerEvent: PLVTAnswerEvent) {
        if (!toolBarChatInputQuizIcon.isSelected) {
            toolBarChatInputQuizNewMessageTv.visibility = View.VISIBLE
        }
    }

    fun onPlayerStateChanged(playerState: PLVPlayerState) {
        moreSettingLayout.onPlayerStateChanged(playerState)
    }

    fun onHasPlaybackList(hasPlaybackList: Boolean) {
        toolBarPlaybackListIv.visibility = if (hasPlaybackList) View.VISIBLE else View.GONE
    }

    fun hideMoreButton() {
        toolBarMoreIv.visibility = View.GONE
    }

    fun onShowMore() {
        moreSettingLayout.show()
    }

    fun onReplyMessage(message: PLVBaseEvent) {
        this.quoteMessage = message
        showChatInput(false)
    }

    private fun canInputMessage(): Boolean {
        return this.liveRoomDataManager.config.isLive || toolBarChatInputQuizIcon.isSelected
    }

    private fun getChatInputHint(): String {
        return if (toolBarChatInputQuizIcon.isSelected) {
            context.getString(R.string.plv_chat_input_tips_quiz)
        } else if (!this.liveRoomDataManager.config.isLive) {
            context.getString(R.string.plv_chat_input_tips_chatroom_close)
        } else {
            context.getString(R.string.plvlw_tool_bar_chat_input_hint)
        }
    }

    private fun showChatInput(openEmojiPanel: Boolean) {
        fun resolveQuoteMessageParam(): Map<String, String> {
            val message = quoteMessage
            return when (message) {
                is PLVSpeakEvent -> {
                    mapOf(
                        PLVLWChatMsgInputWindow.ANSWER_USER_NAME to message.user.nick,
                        PLVLWChatMsgInputWindow.ANSWER_USER_CONTENT to (message.objects.getOrNull(0)?.toString() ?: "")
                    )
                }

                is PLVSpeakHistoryEvent -> {
                    mapOf(
                        PLVLWChatMsgInputWindow.ANSWER_USER_NAME to message.user.nick,
                        PLVLWChatMsgInputWindow.ANSWER_USER_CONTENT to (message.objects.getOrNull(0)?.toString() ?: "")
                    )
                }

                is PLVLocalMessage -> {
                    mapOf(
                        PLVLWChatMsgInputWindow.ANSWER_USER_NAME to message.socketLoginVO.nickName,
                        PLVLWChatMsgInputWindow.ANSWER_USER_CONTENT to (message.objects.getOrNull(0)?.toString() ?: "")
                    )
                }

                is PLVChatImgEvent -> {
                    mapOf(
                        PLVLWChatMsgInputWindow.ANSWER_USER_NAME to message.user.nick,
                        PLVLWChatMsgInputWindow.ANSWER_USER_CONTENT to getString(R.string.plvlw_chat_pinned_announcement_image_alt)
                    )
                }

                is PLVChatImgHistoryEvent -> {
                    mapOf(
                        PLVLWChatMsgInputWindow.ANSWER_USER_NAME to message.user.nick,
                        PLVLWChatMsgInputWindow.ANSWER_USER_CONTENT to getString(R.string.plvlw_chat_pinned_announcement_image_alt)
                    )
                }

                is PLVSendLocalImgEvent -> {
                    mapOf(
                        PLVLWChatMsgInputWindow.ANSWER_USER_NAME to message.socketLoginVO.nickName,
                        PLVLWChatMsgInputWindow.ANSWER_USER_CONTENT to getString(R.string.plvlw_chat_pinned_announcement_image_alt)
                    )
                }

                is PLVChatEmotionEvent -> {
                    if (message.user != null) {
                        mapOf(
                            PLVLWChatMsgInputWindow.ANSWER_USER_NAME to message.user.nick,
                            PLVLWChatMsgInputWindow.ANSWER_USER_CONTENT to getString(R.string.plvlw_chat_pinned_announcement_image_alt)
                        )
                    } else {
                        mapOf(
                            PLVLWChatMsgInputWindow.ANSWER_USER_NAME to (message.socketLoginVO?.nickName ?: ""),
                            PLVLWChatMsgInputWindow.ANSWER_USER_CONTENT to getString(R.string.plvlw_chat_pinned_announcement_image_alt)
                        )
                    }
                }

                else -> mapOf()
            }
        }

        val chatroomPresenter = liveRoomDataManager?.usePresenter(PLVChatroomPresenter::class.java) ?: return
        val intent = Intent(context, PLVLWChatMsgInputWindow::class.java).apply {
            putExtra(PLVLWChatMsgInputWindow.OPEN_EMOJI_PANEL, openEmojiPanel)
            resolveQuoteMessageParam().forEach { (key, value) ->
                putExtra(key, value)
            }
        }
        PLVLWChatMsgInputWindow.show(
            context as Activity,
            intent,
            object : PLVLWChatMsgInputWindow.MessageSendListener {
                override fun onSendMsg(message: String?): Boolean {
                    if (message.isNullOrBlank()) {
                        PLVToast.Builder.context(context)
                            .setText(R.string.plv_chat_toast_send_text_empty)
                            .build()
                            .show()
                        return false
                    }
                    val sendResult = when (isQuizIconSelected) {
                        false -> chatroomPresenter.sendChatMessage(PolyvLocalMessage(message))
                        true -> {
                            val value = chatroomPresenter.sendQuestionMessage(PolyvQuestionMessage(message))
                            Pair(value > 0, value)
                        }
                    }
                    if (sendResult.first) {
                        return true
                    } else {
                        var errorTips = context.getString(R.string.plv_chat_toast_send_msg_failed) + ": " + sendResult.second
                        if (PolyvLocalMessage.SENDVALUE_NOONLINE == sendResult.second) {
                            errorTips = PLVAppUtils.getString(R.string.plv_streamer_network_bad_2)
                        }
                        //发送失败
                        PLVToast.Builder.context(context)
                            .setText(errorTips)
                            .build()
                            .show()
                        return false
                    }
                }

                override fun onSendImg(imgEvent: PolyvSendLocalImgEvent?) {
                    if (!isQuizIconSelected) {
                        chatroomPresenter.sendChatImage(imgEvent)
                    }
                }

                override fun onRequestSelectImage() {
                    chatSelectImagePopupLayout.show()
                }

                override fun onSendEmotion(emotionId: String?): Boolean {
                    if (isQuizIconSelected) {
                        return false
                    }
                    return chatroomPresenter.sendChatEmotionImage(PLVChatEmotionEvent(emotionId)).first
                }

                override fun onSendQuoteMsg(message: String?): Boolean {
                    if (message.isNullOrBlank()) {
                        PLVToast.Builder.context(context)
                            .setText(R.string.plv_chat_toast_send_text_empty)
                            .build()
                            .show()
                        return false
                    }
                    val chatQuoteVO = quoteMessage?.createQuoteData()
                    if (chatQuoteVO == null) {
                        return onSendMsg(message)
                    }
                    val sendResult = chatroomPresenter.sendQuoteMessage(
                        PolyvLocalMessage(message).apply { quote = chatQuoteVO },
                        chatQuoteVO.messageId
                    )
                    if (sendResult.first) {
                        return true
                    } else {
                        var errorTips = context.getString(R.string.plv_chat_toast_send_msg_failed) + ": " + sendResult.second
                        if (PolyvLocalMessage.SENDVALUE_NOONLINE == sendResult.second) {
                            errorTips = PLVAppUtils.getString(R.string.plv_streamer_network_bad_2)
                        }
                        //发送失败
                        PLVToast.Builder.context(context)
                            .setText(errorTips)
                            .build()
                            .show()
                        return false
                    }
                }

                override fun isShowQuizIcon(): Boolean {
                    return toolBarChatInputQuizIcon.visibility == View.VISIBLE
                }

                override fun isQuizIconSelected(): Boolean {
                    return toolBarChatInputQuizIcon.isSelected
                }

                override fun getChatInputHint(): String {
                    return this@PLVLWToolBarLayout.getChatInputHint()
                }

                override fun canInputMessage(): Boolean {
                    return this@PLVLWToolBarLayout.canInputMessage()
                }

                override fun onChangeQuizTab(toSelectQuizTab: Boolean) {
                    onViewActionListener?.onChangeQuizTab(toSelectQuizTab)
                }

                override fun onCloseQuote() {
                    quoteMessage = null
                }
            })
    }

    private fun PLVBaseEvent.createQuoteData(): PLVChatQuoteVO? {
        val message = this
        val chatQuoteVO = PLVChatQuoteVO()
        when (message) {
            is PLVSpeakEvent -> {
                chatQuoteVO.messageId = message.id
                chatQuoteVO.userId = message.user.userId
                chatQuoteVO.nick = message.user.nick
                chatQuoteVO.content = message.objects.getOrNull(0)?.toString()
            }

            is PLVSpeakHistoryEvent -> {
                chatQuoteVO.messageId = message.id
                chatQuoteVO.userId = message.user.userId
                chatQuoteVO.nick = message.user.nick
                chatQuoteVO.content = message.content
            }

            is PLVLocalMessage -> {
                chatQuoteVO.messageId = message.id
                chatQuoteVO.userId = message.socketLoginVO.userId
                chatQuoteVO.nick = message.socketLoginVO.nickName
                chatQuoteVO.content = message.speakMessage
            }

            is PLVChatImgEvent -> {
                chatQuoteVO.messageId = message.id
                chatQuoteVO.userId = message.user.userId
                chatQuoteVO.nick = message.user.nick
                chatQuoteVO.image = PLVChatQuoteVO.ImageBean().apply {
                    url = message.values.getOrNull(0)?.uploadImgUrl
                    width = message.values.getOrNull(0)?.size?.width ?: 80.0
                    height = message.values.getOrNull(0)?.size?.height ?: 80.0
                }
            }

            is PLVChatImgHistoryEvent -> {
                chatQuoteVO.messageId = message.id
                chatQuoteVO.userId = message.user.userId
                chatQuoteVO.nick = message.user.nick
                chatQuoteVO.image = PLVChatQuoteVO.ImageBean().apply {
                    url = message.content.uploadImgUrl
                    width = message.content.size.width
                    height = message.content.size.height
                }
            }

            is PLVSendLocalImgEvent -> {
                chatQuoteVO.messageId = message.id
                chatQuoteVO.userId = message.socketLoginVO.userId
                chatQuoteVO.nick = message.socketLoginVO.nickName
                chatQuoteVO.image = PLVChatQuoteVO.ImageBean().apply {
                    url = message.imageFilePath
                    width = message.width.toDouble()
                    height = message.height.toDouble()
                }
            }

            is PLVChatEmotionEvent -> {
                chatQuoteVO.messageId = message.messageId
                if (message.user != null) {
                    chatQuoteVO.userId = message.user.userId
                    chatQuoteVO.nick = message.user.nick
                } else if (message.socketLoginVO != null) {
                    chatQuoteVO.userId = message.socketLoginVO.userId
                    chatQuoteVO.nick = message.socketLoginVO.nickName
                }
                val chatImgUrl = PLVFaceManager.getInstance().getEmotionUrl(message.id)
                chatQuoteVO.image = PLVChatQuoteVO.ImageBean().apply {
                    url = chatImgUrl
                    width = 80.0
                    height = 80.0
                }
            }

            else -> return null
        }
        return chatQuoteVO
    }

    override fun onConfigurationChanged(newConfig: Configuration?) {
        super.onConfigurationChanged(newConfig)
        if (ScreenUtils.isPortrait()) {
            toolBarChatInputLayout.maxWidth = Int.MAX_VALUE
        } else {
            toolBarChatInputLayout.maxWidth = ConvertUtils.dp2px(150F)
        }
    }

    override fun onClick(v: View?) {
        val id = v?.id ?: return
        when (id) {
            toolBarRewardIv.id -> onViewActionListener?.onOpenRewardLayout()
            toolBarShoppingIv.id -> {
                commodityPopupLayout.setLandspace(ScreenUtils.isLandscape())
                commodityPopupLayout.show()
            }
            toolBarChatInputQuizIcon.id -> onViewActionListener?.onChangeQuizTab(!toolBarChatInputQuizIcon.isSelected)
            toolBarMoreIv.id -> moreSettingLayout.show()
            toolBarPlaybackListIv.id -> onViewActionListener?.onShowPlaybackList()
            else -> {}
        }
    }

    override fun onRelease() {
        commodityPopupLayout.destroy()
    }

    interface OnViewActionListener {
        fun onOpenRewardLayout()
        fun onClickLikesIcon(likesCount: Long)
        fun onChangeQuizTab(toSelectQuizTab: Boolean)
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
        fun onShowJobDetail(param: PLVShowJobDetailEvent?)
        fun onShowProductDetail(param: PLVShowProductDetailEvent?)
        fun onShowOpenLink()
        fun onCallInteractDynamicAction(payload: String)
        fun onShowPlaybackList()
        fun canShowFloatingWindowStatus(): Boolean
    }

}