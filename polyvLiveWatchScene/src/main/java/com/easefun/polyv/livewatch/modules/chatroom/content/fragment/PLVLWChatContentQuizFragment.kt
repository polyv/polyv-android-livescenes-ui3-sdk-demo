package com.easefun.polyv.livewatch.modules.chatroom.content.fragment

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.ImageView
import android.widget.TextView
import com.easefun.polyv.livecommon.module.config.PLVLiveScene
import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager
import com.easefun.polyv.livecommon.module.modules.chatroom.PLVSpecialTypeTag
import com.easefun.polyv.livecommon.module.modules.chatroom.contract.IPLVChatroomContract
import com.easefun.polyv.livecommon.module.modules.chatroom.holder.PLVChatMessageItemType
import com.easefun.polyv.livecommon.module.modules.chatroom.presenter.PLVChatroomPresenter
import com.easefun.polyv.livecommon.module.modules.chatroom.view.PLVAbsChatroomView
import com.easefun.polyv.livecommon.module.utils.layout.PLVFragment
import com.easefun.polyv.livecommon.module.utils.layout.PLVLayoutHost
import com.easefun.polyv.livecommon.ui.widget.PLVCopyBoardPopupWindow
import com.easefun.polyv.livecommon.ui.widget.PLVGradientView
import com.easefun.polyv.livecommon.ui.widget.PLVRoundRectGradientTextView
import com.easefun.polyv.livecommon.ui.widget.PLVSimpleSwipeRefreshLayout
import com.easefun.polyv.livecommon.ui.widget.imageScan.PLVChatImageViewerFragment
import com.easefun.polyv.livecommon.ui.widget.itemview.PLVBaseViewData
import com.easefun.polyv.livecommon.ui.widget.roundview.PLVRoundRectConstraintLayout
import com.easefun.polyv.livescenes.chatroom.PolyvQuestionMessage
import com.easefun.polyv.livewatch.R
import com.easefun.polyv.livewatch.modules.chatroom.adapter.PLVLWChatContentItemAdapter
import com.easefun.polyv.livewatch.modules.chatroom.adapter.item.ChatItemActionCallback
import com.plv.socket.event.PLVBaseEvent
import com.plv.socket.event.chat.PLVTAnswerEvent

/**
 * @author Hoshiiro
 */
class PLVLWChatContentQuizFragment : PLVFragment(), View.OnClickListener {

    private val chatContentQuizHintLayout by lazy { findViewById<PLVRoundRectConstraintLayout>(R.id.plvlw_chat_content_quiz_hint_layout) }
    private val chatContentQuizHintIv by lazy { findViewById<ImageView>(R.id.plvlw_chat_content_quiz_hint_iv) }
    private val chatSwipeRefreshLayout by lazy { findViewById<PLVSimpleSwipeRefreshLayout>(R.id.plvlw_chat_swipe_refresh_layout) }
    private val chatContentRv by lazy { findViewById<RecyclerView>(R.id.plvlw_chat_content_rv) }
    private val chatContentTopMaskView by lazy { findViewById<PLVGradientView>(R.id.plvlw_chat_content_top_mask_view) }
    private val chatUnreadMessageLayout by lazy { findViewById<PLVRoundRectConstraintLayout>(R.id.plvlw_chat_unread_message_layout) }
    private val chatUnreadMessageTv by lazy { findViewById<TextView>(R.id.plvlw_chat_unread_message_tv) }
    private val chatContentQuizHintNoMessage by lazy { findViewById<PLVRoundRectGradientTextView>(R.id.plvlw_chat_content_quiz_hint_no_message) }

    private val chatContentAdapter = PLVLWChatContentItemAdapter(newChatItemActionCallback())
    private val chatContentLayoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false).apply {
        stackFromEnd = true
    }

    private var chatroomPresenter: IPLVChatroomContract.IChatroomPresenter? = null
    private var onViewActionListener: OnViewActionListener? = null
    private var chatImageViewerFragment: PLVChatImageViewerFragment? = null
    private var readLatestMessageIndex: Int = -1

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.plvlw_chat_content_fragment_quiz_layout, null).also { view = it }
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
            presenter.requestQuizHistory()
        }
    }

    override fun onInit(liveRoomDataManager: IPLVLiveRoomDataManager) {
        runAfterOnActivityCreated {
            liveRoomDataManager.layoutHost.registerBackPressedHandler(
                this,
                PLVLayoutHost.BACK_PRIORITY_CHAT_IMAGE_PREVIEW
            )
            this.chatroomPresenter = liveRoomDataManager.usePresenter(PLVChatroomPresenter::class.java).also {
                it.registerView(this.chatroomView)
                it.requestQuizHistory()
            }

            chatContentTopMaskView.visibility = if (liveRoomDataManager.liveScene == PLVLiveScene.LANDSCAPE) View.VISIBLE else View.GONE
        }
    }

    private val chatroomView = object : PLVAbsChatroomView() {

        override fun onQuizHistoryDataList(
            answerEvents: MutableList<PLVBaseViewData<PLVBaseEvent>>,
            isNoMoreQuizHistory: Boolean
        ) {
            chatSwipeRefreshLayout.isRefreshing = false
            if (isNoMoreQuizHistory) {
                chatSwipeRefreshLayout.isEnabled = false
            }
            val isFirstLoad = chatContentAdapter.itemCount == 0
            val isTop = isScrollerAtTop()
            chatContentAdapter.appendFirst(answerEvents)
            if (isFirstLoad) {
                chatContentRv.scrollToBottom()
            } else if (isTop) {
                chatContentRv.scrollToTop()
            }
            readLatestMessageIndex += answerEvents.size
            updateMessageUnreadView()
            updateNoMessageHint()
        }

        override fun onLocalQuestionMessage(questionMessage: PolyvQuestionMessage?) {
            view.post {
                val viewData = PLVBaseViewData<PolyvQuestionMessage>(
                    questionMessage,
                    PLVChatMessageItemType.ITEMTYPE_SEND_SPEAK,
                    PLVSpecialTypeTag(questionMessage!!.getUserId(liveRoomDataManager.config.channelKey))
                )
                chatContentAdapter.appendLast(listOf(viewData))
                chatContentRv.scrollToBottom()
                updateNoMessageHint()
            }
        }

        override fun onAnswerEvent(answerEvent: PLVTAnswerEvent) {
            view.post {
                val viewData = PLVBaseViewData<PLVTAnswerEvent>(
                    answerEvent,
                    if (answerEvent.isImgEvent) PLVChatMessageItemType.ITEMTYPE_RECEIVE_IMG else PLVChatMessageItemType.ITEMTYPE_RECEIVE_QUIZ,
                    PLVSpecialTypeTag(answerEvent.userId)
                )
                val isBottom = isScrollerAtBottom()
                chatContentAdapter.appendLast(listOf(viewData))
                if (isBottom) {
                    chatContentRv.scrollToBottom()
                }
                updateMessageUnreadView()
                updateNoMessageHint()
                onViewActionListener?.onQuizNewMessage(answerEvent)
            }
        }

    }

    fun setLayoutManagerMeasureCacheEnabled(enable: Boolean) {
        chatContentLayoutManager.isMeasurementCacheEnabled = enable
    }

    fun setOnViewActionListener(onViewActionListener: OnViewActionListener) {
        this.onViewActionListener = onViewActionListener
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

    private fun updateNoMessageHint() {
        val hasMessage = chatContentAdapter.itemCount > 0
        chatContentQuizHintNoMessage.visibility = if (hasMessage) View.GONE else View.VISIBLE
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
                if (showCopy != null) {
                    PLVCopyBoardPopupWindow.show(anchor, true, showCopy)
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
        fun onQuizNewMessage(answerEvent: PLVTAnswerEvent)
    }

    // </editor-fold>

    private fun RecyclerView.scrollToTop(smooth: Boolean = false) =
        if (smooth) smoothScrollToPosition(0) else scrollToPosition(0)

    private fun RecyclerView.scrollToBottom(smooth: Boolean = false) =
        if (smooth) smoothScrollToPosition((adapter?.itemCount ?: 0) - 1) else scrollToPosition((adapter?.itemCount ?: 0) - 1)

}