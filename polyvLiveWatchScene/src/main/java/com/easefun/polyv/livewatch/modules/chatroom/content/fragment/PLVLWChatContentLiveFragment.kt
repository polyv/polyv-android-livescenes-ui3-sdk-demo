package com.easefun.polyv.livewatch.modules.chatroom.content.fragment

import android.arch.lifecycle.LifecycleOwner
import android.arch.lifecycle.Observer
import android.os.Bundle
import android.support.v7.app.AppCompatActivity
import android.support.v7.widget.LinearLayoutManager
import android.support.v7.widget.RecyclerView
import android.util.Pair
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.TextView
import com.easefun.polyv.livecommon.module.config.PLVLiveScene
import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager
import com.easefun.polyv.livecommon.module.data.PLVStatefulData
import com.easefun.polyv.livecommon.module.modules.chatroom.PLVSpecialTypeTag
import com.easefun.polyv.livecommon.module.modules.chatroom.contract.IPLVChatroomContract
import com.easefun.polyv.livecommon.module.modules.chatroom.holder.PLVChatMessageItemType
import com.easefun.polyv.livecommon.module.modules.chatroom.model.vo.PLVChatroomHistoryCursor
import com.easefun.polyv.livecommon.module.modules.chatroom.presenter.PLVChatroomPresenter
import com.easefun.polyv.livecommon.module.modules.chatroom.view.PLVAbsChatroomView
import com.easefun.polyv.livecommon.module.modules.log.PLVTrackLogHelper
import com.easefun.polyv.livecommon.module.modules.player.live.enums.PLVLiveStateEnum
import com.easefun.polyv.livecommon.module.modules.player.live.enums.PLVLiveStateEnum.PLAYBACK
import com.easefun.polyv.livecommon.module.utils.PLVWebUtils
import com.easefun.polyv.livecommon.module.utils.layout.PLVFragment
import com.easefun.polyv.livecommon.module.utils.layout.PLVLayoutHost
import com.easefun.polyv.livecommon.module.utils.span.PLVTextFaceLoader
import com.easefun.polyv.livecommon.ui.widget.PLVCopyBoardPopupWindow
import com.easefun.polyv.livecommon.ui.widget.PLVGradientView
import com.easefun.polyv.livecommon.ui.widget.PLVSimpleSwipeRefreshLayout
import com.easefun.polyv.livecommon.ui.widget.imageScan.PLVChatImageViewerFragment
import com.easefun.polyv.livecommon.ui.widget.itemview.PLVBaseViewData
import com.easefun.polyv.livecommon.ui.widget.roundview.PLVRoundRectConstraintLayout
import com.easefun.polyv.livescenes.chatroom.PolyvLocalMessage
import com.easefun.polyv.livescenes.chatroom.send.img.PolyvSendLocalImgEvent
import com.easefun.polyv.livescenes.model.PolyvLiveClassDetailVO
import com.easefun.polyv.livewatch.R
import com.easefun.polyv.livewatch.modules.chatroom.adapter.PLVLWChatContentItemAdapter
import com.easefun.polyv.livewatch.modules.chatroom.adapter.item.ChatItemActionCallback
import com.easefun.polyv.livewatch.modules.chatroom.widget.PLVLWChatOverLengthMessageLayout
import com.easefun.polyv.livewatch.modules.chatroom.widget.PLVLWPinnedAnnouncementLayout
import com.plv.livescenes.playback.chat.IPLVChatPlaybackGetDataListener
import com.plv.livescenes.playback.chat.IPLVChatPlaybackManager
import com.plv.livescenes.playback.chat.PLVChatPlaybackCallDataExListener
import com.plv.livescenes.playback.chat.PLVChatPlaybackData
import com.plv.livescenes.playback.chat.PLVChatPlaybackFootDataListener
import com.plv.livescenes.playback.chat.PLVChatPlaybackManager
import com.plv.livescenes.socket.PLVSocketWrapper
import com.plv.socket.event.PLVBaseEvent
import com.plv.socket.event.PLVEventHelper
import com.plv.socket.event.chat.IPLVTimestampEvent
import com.plv.socket.event.chat.PLVChatEmotionEvent
import com.plv.socket.event.chat.PLVSpeakEvent
import com.plv.socket.event.history.PLVFileShareHistoryEvent
import com.plv.socket.event.redpack.PLVRedPaperEvent
import com.plv.socket.event.redpack.PLVRedPaperHistoryEvent
import com.plv.thirdpart.blankj.utilcode.util.ConvertUtils
import com.plv.thirdpart.blankj.utilcode.util.Utils

/**
 * @author Hoshiiro
 */
private const val TAG = "PLVLWChatContentLiveFragment"

// 有新消息到来时，限制最大保留的消息数量
private const val MAX_CACHE_CHAT_MESSAGE_COUNT: Long = 3000

// 超过最大数量限制，允许溢出一部分再移除，避免频繁移除
private const val MAX_CACHE_MESSAGE_ALLOW_EXCEED_COUNT: Long = 100

// 正在查看顶部n条消息时，不要自动移除消息
private const val AUTO_REMOVE_MESSAGE_LAST_VISIBLE_INDEX_AFTER: Long = 300

// 回放场景只请求当前回放场次的历史消息
private const val PLAYBACK_REQUEST_HISTORY_MESSAGE_ONLY_SESSION = true

class PLVLWChatContentLiveFragment : PLVFragment(), View.OnClickListener {

    private val chatPlaybackManager: PLVChatPlaybackManager = PLVChatPlaybackManager()

    private val chatPinnedAnnouncementLayout by lazy { findViewById<PLVLWPinnedAnnouncementLayout>(R.id.plvlw_chat_pinned_announcement_layout) }
    private val chatSwipeRefreshLayout by lazy { findViewById<PLVSimpleSwipeRefreshLayout>(R.id.plvlw_chat_swipe_refresh_layout) }
    private val chatContentRv by lazy { findViewById<RecyclerView>(R.id.plvlw_chat_content_rv) }
    private val chatContentTopMaskView by lazy { findViewById<PLVGradientView>(R.id.plvlw_chat_content_top_mask_view) }
    private val chatUnreadMessageLayout by lazy { findViewById<PLVRoundRectConstraintLayout>(R.id.plvlw_chat_unread_message_layout) }
    private val chatUnreadMessageTv by lazy { findViewById<TextView>(R.id.plvlw_chat_unread_message_tv) }

    private val chatContentAdapter = PLVLWChatContentItemAdapter(newChatItemActionCallback())
    private val chatContentLayoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false).apply {
        stackFromEnd = true
    }
    private val chatOverLengthLayout by lazy { PLVLWChatOverLengthMessageLayout(context!!) }

    private var onViewActionListener: OnViewActionListener? = null

    private var chatroomPresenter: IPLVChatroomContract.IChatroomPresenter? = null
    private var chatImageViewerFragment: PLVChatImageViewerFragment? = null
    private var readLatestMessageIndex: Int = -1
    // 当前播放场次
    private var currentSessionId: String? = null
    private var isChatPlaybackEnable: Boolean = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.plvlw_chat_content_fragment_layout, null).also { view = it }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        chatUnreadMessageLayout.setOnClickListener(this)

        chatContentRv.adapter = chatContentAdapter
        chatContentRv.layoutManager = chatContentLayoutManager
        chatContentRv.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                updateMessageUnreadView()
            }
        })
        chatSwipeRefreshLayout.setColorSchemeResources(R.color.plvlw_theme_bg_blue)
        chatSwipeRefreshLayout.setOnRefreshListener {
            val presenter = chatroomPresenter ?: return@setOnRefreshListener
            if (isChatPlaybackEnable) {
                chatPlaybackManager.loadPrevious()
            } else {
                if (PLAYBACK_REQUEST_HISTORY_MESSAGE_ONLY_SESSION && !liveRoomDataManager.config.isLive && currentSessionId.isNullOrEmpty()) {
                    chatSwipeRefreshLayout.isRefreshing = false
                    return@setOnRefreshListener
                }
                presenter.requestChatHistory(presenter.getViewIndex(this.chatroomView))
            }
        }
    }

    override fun onInit(liveRoomDataManager: IPLVLiveRoomDataManager) {
        runAfterOnActivityCreated {
            initChatPlaybackManager()
            liveRoomDataManager.layoutHost.registerBackPressedHandler(
                this,
                PLVLayoutHost.BACK_PRIORITY_CHAT_IMAGE_PREVIEW
            )
            this.chatroomPresenter = liveRoomDataManager.usePresenter(PLVChatroomPresenter::class.java).also {
                it.registerView(this.chatroomView)
                it.setGetChatHistoryCount(20)
            }
            liveRoomDataManager.classDetailVO.observe(context as LifecycleOwner, object : Observer<PLVStatefulData<PolyvLiveClassDetailVO>> {
                override fun onChanged(data: PLVStatefulData<PolyvLiveClassDetailVO>?) {
                    liveRoomDataManager.classDetailVO.removeObserver(this)
                    if (data?.data?.data == null) {
                        return
                    }
                    // 聊天回放开关
                    isChatPlaybackEnable = data.data.data.isChatPlaybackEnabled && !liveRoomDataManager.config.isLive
                    loadHistoryMessageFirstTime()
                    observePlayerState()
                }
            })
            liveRoomDataManager.liveModuleData.seekComplete.observe(context as LifecycleOwner, Observer<Int?> { seekTime ->
                if (isChatPlaybackEnable) {
                    chatPlaybackManager.seek(seekTime ?: 0)
                }
            })

            // 追踪红包曝光事件
            PLVTrackLogHelper.trackReadRedpack(chatContentRv, chatContentAdapter.getChatMessages(), liveRoomDataManager)

            chatPinnedAnnouncementLayout.init(liveRoomDataManager)
            chatPinnedAnnouncementLayout.onViewActionListener = object :
                PLVLWPinnedAnnouncementLayout.OnViewActionListener {
                override fun onShowAnnouncement() {
                    onViewActionListener?.onShowAnnouncement()
                }
            }

            chatContentTopMaskView.visibility = if (liveRoomDataManager.liveScene == PLVLiveScene.LANDSCAPE) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        chatPlaybackManager.destroy()
    }

    private fun observePlayerState() {
        liveRoomDataManager.liveModuleData.playerState.observe(context as LifecycleOwner, Observer<PLVLiveStateEnum?> { liveStateEnum ->
            if (liveStateEnum == null) {
                return@Observer
            }
            if (liveStateEnum == PLAYBACK && !liveRoomDataManager.config.isLive) {
                if (isChatPlaybackEnable) {
                    chatPlaybackManager.start(liveRoomDataManager.sessionId, liveRoomDataManager.config.channelId, liveRoomDataManager.fileId)
                }
                onPlaybackSessionId(liveRoomDataManager.sessionId)
            }
        })
    }

    private fun initChatPlaybackManager() {
        chatPlaybackManager.setOnGetDataListener(object : IPLVChatPlaybackGetDataListener {
            override fun currentTime(): Int {
                return onViewActionListener?.getVideoCurrentPosition() ?: 0
            }

            override fun canScrollBottom(): Boolean {
                return chatContentRv.canScrollVertically(1)
            }

            override fun getParsedEmoObjects(content: String?): Array<Any> {
                @Suppress("UNCHECKED_CAST")
                return if (chatroomPresenter != null) {
                    PLVTextFaceLoader.messageToSpan(PLVChatroomPresenter.convertSpecialString(content), chatroomPresenter!!.speakEmojiSizes, Utils.getApp()) as Array<Any>
                } else {
                    arrayOf<Any>(
                        PLVTextFaceLoader.messageToSpan(
                            PLVChatroomPresenter.convertSpecialString(content),
                            ConvertUtils.dp2px(16f),
                            Utils.getApp()
                        )
                    )
                }
            }
        })
        chatPlaybackManager.addOnCallDataListener(object : PLVChatPlaybackCallDataExListener() {
            override fun onHasNotAddedData() {
            }

            override fun onLoadPreviousFinish() {
                chatSwipeRefreshLayout.isRefreshing = false
            }

            override fun onDataInserted(startPosition: Int, count: Int, insertDataList: MutableList<PLVChatPlaybackData>?, inHead: Boolean, time: Int) {
                if (insertDataList == null) return
                val dataList: MutableList<PLVBaseViewData<*>> = ArrayList()
                for (chatPlaybackData in insertDataList) {
                    val isSpecialTypeOrMe = PLVEventHelper.isSpecialType(chatPlaybackData.userType)
                            || PLVSocketWrapper.getInstance(liveRoomDataManager.config.channelKey).loginVO.userId == chatPlaybackData.userId
                    val itemType = if (chatPlaybackData.isImgMsg) PLVChatMessageItemType.ITEMTYPE_RECEIVE_IMG else PLVChatMessageItemType.ITEMTYPE_RECEIVE_SPEAK
                    // 可通过userType判断是否是特别身份
                    dataList.add(PLVBaseViewData(chatPlaybackData, itemType, if (isSpecialTypeOrMe) PLVSpecialTypeTag(chatPlaybackData.userId) else null))
                }
                if (inHead) {
                    chatContentAdapter.appendFirst(dataList)
                } else {
                    val isScrollEnd = !chatContentRv.canScrollVertically(1)
                    chatContentAdapter.appendLast(dataList)
                    updateMessageUnreadView()
                    if (isScrollEnd) {
                        chatContentRv.scrollToBottom()
                    }
                }
            }

            override fun onDataRemoved(startPosition: Int, count: Int, removeDataList: MutableList<PLVChatPlaybackData>?, inHead: Boolean) {
                chatContentAdapter.dropFromIndex(startPosition, count)
                if (!chatContentRv.canScrollVertically(1)) {
                    chatContentRv.scrollToPosition(chatContentAdapter.itemCount - 1)
                }
            }

            override fun onDataCleared() {
                readLatestMessageIndex = 0
                chatContentAdapter.clear()
            }

            override fun onData(dataList: MutableList<PLVChatPlaybackData>?) {
            }

            override fun onManager(chatPlaybackManager: IPLVChatPlaybackManager?) {
            }

            override fun onLoadPreviousEnabled(enabled: Boolean, isByClearData: Boolean) {
                chatSwipeRefreshLayout.isEnabled = enabled
            }
        })
        chatPlaybackManager.addOnCallDataListener(object : PLVChatPlaybackFootDataListener(10) {
            override fun onFootAtTimeDataInserted(insertDataList: MutableList<PLVChatPlaybackData?>?) {
                insertDataList?.forEach { chatPlaybackData ->
                    val isSpecialTypeOrMe = PLVEventHelper.isSpecialType(chatPlaybackData!!.userType)
                            || PLVSocketWrapper.getInstance(liveRoomDataManager.config.channelKey).loginVO.userId == chatPlaybackData.userId
                    liveRoomDataManager.layoutHost.submitDanmu.postValue(Pair(chatPlaybackData?.objects?.get(0) as CharSequence?, isSpecialTypeOrMe))
                }
            }
        })
    }

    private fun onPlaybackSessionId(sessionId: String?) {
        if (chatroomPresenter != null && PLAYBACK_REQUEST_HISTORY_MESSAGE_ONLY_SESSION) {
            chatroomPresenter!!.setLimitRequestChatHistorySessionId(sessionId)
            if (sessionId != null && sessionId != currentSessionId) {
                chatroomPresenter!!.clearRequestChatHistoryRecord()
                chatContentAdapter.clear()
            }
        }
        currentSessionId = sessionId
        loadHistoryMessageFirstTime()
    }

    private fun loadHistoryMessageFirstTime() {
        if (chatroomPresenter == null || liveRoomDataManager == null) {
            return
        }
        val isFirstTime = chatroomPresenter!!.chatHistoryTime == 0
        val isChatReplay: Boolean = isChatPlaybackEnable
        val isPlayback = !liveRoomDataManager.config.isLive
        var loadMessage = true
        if (!isFirstTime) {
            loadMessage = false
        }
        if (isChatReplay) {
            loadMessage = false
        } else if (isPlayback && PLAYBACK_REQUEST_HISTORY_MESSAGE_ONLY_SESSION) {
            if (currentSessionId == null) {
                loadMessage = false
            }
        }
        if (loadMessage) {
            chatroomPresenter!!.requestChatHistory(chatroomPresenter!!.getViewIndex(this.chatroomView))
        }
    }

    private val chatroomView = object : PLVAbsChatroomView() {
        override fun onSpeakImgDataList(chatMessageDataList: MutableList<PLVBaseViewData<Any>>?) {
            if (!liveRoomDataManager.config.isLive) return
            view.post {
                val isBottom = isScrollerAtBottom()
                val messages = chatMessageDataList ?: emptyList()
                chatContentAdapter.appendLast(messages)
                if (isBottom) {
                    chatContentRv.scrollToBottom()
                }
                dropExceedMessages()
                updateMessageUnreadView()
            }
        }

        override fun onHistoryDataList(
            chatMessageDataList: MutableList<PLVBaseViewData<PLVBaseEvent>>?,
            requestSuccessTime: Int,
            isNoMoreHistory: Boolean,
            viewIndex: Int
        ) {
            if (isChatPlaybackEnable) return
            if (viewIndex != chatroomPresenter?.getViewIndex(this)) return

            chatSwipeRefreshLayout.isRefreshing = false
            chatSwipeRefreshLayout.isEnabled = true
            if (isNoMoreHistory) {
                chatSwipeRefreshLayout.isEnabled = false
            }
            val isFirstLoad = chatContentAdapter.itemCount == 0
            val isTop = isScrollerAtTop()
            val messages = chatMessageDataList ?: emptyList()
            chatContentAdapter.appendFirst(messages)
            if (isFirstLoad) {
                chatContentRv.scrollToBottom()
            } else if (isTop) {
                chatContentRv.scrollToTop()
            }
            readLatestMessageIndex += messages.size
            updateMessageUnreadView()
        }

        override fun onRetrieveHistoryCursor(): PLVChatroomHistoryCursor {
            var lastTimestamp: Long? = null
            var count: Long? = null
            for (chatMessage in chatContentAdapter.getChatMessages()) {
                val data = chatMessage.data
                if (data !is IPLVTimestampEvent) {
                    continue
                }
                if (lastTimestamp == null) {
                    lastTimestamp = data.time
                    count = 1
                } else if (lastTimestamp == data.time) {
                    count = (count ?: 1) + 1
                } else {
                    break
                }
            }
            return PLVChatroomHistoryCursor(lastTimestamp, count)
        }

        override fun onLocalSpeakMessage(localMessage: PolyvLocalMessage?) {
            if (!liveRoomDataManager.config.isLive) return
            view.post {
                val viewData = PLVBaseViewData<PolyvLocalMessage>(
                    localMessage,
                    PLVChatMessageItemType.ITEMTYPE_SEND_SPEAK,
                    PLVSpecialTypeTag(localMessage!!.getUserId(liveRoomDataManager.config.channelKey))
                )
                chatContentAdapter.appendLast(listOf(viewData))
                chatContentRv.scrollToBottom()
                dropExceedMessages()
            }
        }

        override fun onLocalImageMessage(localImgEvent: PolyvSendLocalImgEvent?) {
            if (!liveRoomDataManager.config.isLive) return
            view.post {
                val viewData = PLVBaseViewData<PolyvSendLocalImgEvent>(
                    localImgEvent,
                    PLVChatMessageItemType.ITEMTYPE_SEND_IMG,
                    PLVSpecialTypeTag(localImgEvent!!.getUserId(liveRoomDataManager.config.channelKey))
                )
                chatContentAdapter.appendLast(listOf(viewData))
                chatContentRv.scrollToBottom()
                dropExceedMessages()
            }
        }

        override fun onLoadEmotionMessage(emotionEvent: PLVChatEmotionEvent?) {
            if (!liveRoomDataManager.config.isLive) return
            view.post {
                val channelKey = liveRoomDataManager.config.channelKey
                val viewData = PLVBaseViewData<PLVChatEmotionEvent>(
                    emotionEvent,
                    PLVChatMessageItemType.ITEMTYPE_EMOTION,
                    if (emotionEvent!!.isSpecialTypeOrMe(channelKey)) {
                        PLVSpecialTypeTag(emotionEvent.getUserId(channelKey))
                    } else null
                )
                chatContentAdapter.appendLast(listOf(viewData))
                chatContentRv.scrollToBottom()
                dropExceedMessages()
            }
        }
    }

    fun setLayoutManagerMeasureCacheEnabled(enable: Boolean) {
        chatContentLayoutManager.isMeasurementCacheEnabled = enable
    }

    fun setOnViewActionListener(onViewActionListener: OnViewActionListener) {
        this.onViewActionListener = onViewActionListener
    }

    var chatMessageFilterType = PLVLWChatMessageFilterType.SHOW_ALL
        set(value) {
            field = value
            when (value) {
                PLVLWChatMessageFilterType.SHOW_ALL -> {
                    chatContentAdapter.setVisibleMessageFilter { true }
                }

                PLVLWChatMessageFilterType.SHOW_TEACHER -> {
                    chatContentAdapter.setVisibleMessageFilter {
                        it.tag is PLVSpecialTypeTag
                    }
                }

                PLVLWChatMessageFilterType.SHOW_FOCUS_MODE -> {
                    chatContentAdapter.setVisibleMessageFilter {
                        it.tag is PLVSpecialTypeTag && (it.tag as PLVSpecialTypeTag).isMySelf(liveRoomDataManager.config.channelKey)
                    }
                }
            }
        }

    private fun updateMessageUnreadView() {
        val lastVisible = chatContentLayoutManager.findLastVisibleItemPosition()
        readLatestMessageIndex = if (lastVisible > readLatestMessageIndex) lastVisible else readLatestMessageIndex
        val lastIndex = chatContentAdapter.itemCount - 1
        val unreadMessageCount = lastIndex - readLatestMessageIndex
        if (unreadMessageCount > 0) {
            chatUnreadMessageLayout.visibility = View.VISIBLE
            chatUnreadMessageTv.text = view.context.getString(
                R.string.plv_chat_view_new_msg_4,
                unreadMessageCount.toString()
            )
        } else {
            chatUnreadMessageLayout.visibility = View.GONE
        }
    }

    private fun dropExceedMessages() {
        val currentCount = chatContentAdapter.itemCount
        if (currentCount < MAX_CACHE_CHAT_MESSAGE_COUNT + MAX_CACHE_MESSAGE_ALLOW_EXCEED_COUNT) {
            return
        }
        val lastVisibleIndex = chatContentLayoutManager.findLastVisibleItemPosition()
        if (lastVisibleIndex < AUTO_REMOVE_MESSAGE_LAST_VISIBLE_INDEX_AFTER) {
            return
        }
        val dropCount = (currentCount - MAX_CACHE_CHAT_MESSAGE_COUNT).coerceIn(0, Int.MAX_VALUE.toLong()).toInt()
        chatContentAdapter.dropFirst(dropCount)
        readLatestMessageIndex -= dropCount
        updateMessageUnreadView()
        if (dropCount > 0) {
            chatSwipeRefreshLayout.isEnabled = true
        }
    }

    private fun isScrollerAtTop(): Boolean {
        return chatContentLayoutManager.findFirstVisibleItemPosition() == 0
    }

    private fun isScrollerAtBottom(): Boolean {
        return chatContentLayoutManager.findLastVisibleItemPosition() == chatContentLayoutManager.itemCount - 1
    }

    // <editor-fold defaultstate="collapsed" desc="点击事件">

    override fun onClick(v: View?) {
        val id = v?.id ?: return
        when (id) {
            chatUnreadMessageLayout.id -> {
                chatContentRv.scrollToBottom(chatContentAdapter.itemCount - chatContentLayoutManager.findLastVisibleItemPosition() < 50)
            }

            else -> return
        }
    }

    private fun newChatItemActionCallback(): ChatItemActionCallback {
        return ChatItemActionCallback().apply {
            onLongPressedMessage = { anchor, message, showCopy, showReply ->
                if (showCopy != null || showReply) {
                    val onlyShowCopy = showCopy != null && !showReply
                    PLVCopyBoardPopupWindow.showAndAnswer(
                        anchor,
                        true,
                        onlyShowCopy,
                        showCopy,
                        object : PLVCopyBoardPopupWindow.CopyBoardClickListener() {
                            override fun onClickAnswerButton() {
                                onViewActionListener?.onReplyMessage(message.data as PLVBaseEvent)
                            }

                            override fun onClickCopyButton(): Boolean = false

                            override fun onClickPinButton() {

                            }
                        })
                }
            }
            onClickImage = { message ->
                chatImageViewerFragment?.hide()
                chatImageViewerFragment = PLVChatImageViewerFragment.show(
                    view.context as AppCompatActivity,
                    chatContentAdapter.getChatMessages(),
                    message as PLVBaseViewData<PLVBaseEvent>,
                    Window.ID_ANDROID_CONTENT
                )
            }
            onClickFileShare = { message ->
                val data = message.data
                var url: String? = null
                when (data) {
                    is PLVSpeakEvent -> {
                        url = data.fileData?.url
                    }

                    is PLVFileShareHistoryEvent -> {
                        url = data.fileData?.url
                    }
                }
                if (url != null) {
                    PLVWebUtils.openWebLink(url, context)
                }
            }
            onClickRedPaper = { message ->
                val data = message.data
                when (data) {
                    is PLVRedPaperEvent -> {
                        onViewActionListener?.onReceiveRedPaper(data)
                    }

                    is PLVRedPaperHistoryEvent -> {
                        onViewActionListener?.onReceiveRedPaper(data.asRedPaperEvent())
                    }
                }
            }
            onClickReward = { message ->
                onViewActionListener?.onOpenRewardLayout()
            }
            onClickOverLengthShowFullMessage = { message ->
                chatOverLengthLayout.show(message.data as PLVBaseEvent)
            }
        }
    }

    // </editor-fold>

    override fun onBackPressed(): Boolean {
        if (chatImageViewerFragment?.isVisible == true) {
            chatImageViewerFragment?.hide()
            return true
        }
        return false
    }

    // <editor-fold defaultstate="collapsed" desc="对外回调">

    interface OnViewActionListener {
        fun onReceiveRedPaper(event: PLVRedPaperEvent)
        fun onOpenRewardLayout()
        fun onShowAnnouncement()
        fun onReplyMessage(event: PLVBaseEvent)
        fun getVideoCurrentPosition(): Int
    }

    // </editor-fold>

    private fun RecyclerView.scrollToTop(smooth: Boolean = false) =
        if (smooth) smoothScrollToPosition(0) else scrollToPosition(0)

    private fun RecyclerView.scrollToBottom(smooth: Boolean = false) =
        if (smooth) smoothScrollToPosition((adapter?.itemCount ?: 0) - 1) else scrollToPosition((adapter?.itemCount ?: 0) - 1)

}

enum class PLVLWChatMessageFilterType {
    /**
     * 显示全部消息
     */
    SHOW_ALL,

    /**
     * 只看讲师模式：显示自己和特殊角色（讲师、助教、管理员等）的消息
     */
    SHOW_TEACHER,

    /**
     * 专注模式：显示特殊角色的消息
     */
    SHOW_FOCUS_MODE
}