package com.easefun.polyv.livewatch.modules.chatroom.adapter

import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import android.view.ViewGroup
import com.easefun.polyv.livecommon.ui.widget.itemview.PLVBaseViewData
import com.easefun.polyv.livewatch.modules.chatroom.adapter.item.ChatItemActionCallback
import com.easefun.polyv.livewatch.modules.chatroom.adapter.item.PLVLWChatContentItem
import com.easefun.polyv.livewatch.modules.chatroom.adapter.item.PLVLWChatContentItemEmotionMessage
import com.easefun.polyv.livewatch.modules.chatroom.adapter.item.PLVLWChatContentItemFileShareHistoryMessage
import com.easefun.polyv.livewatch.modules.chatroom.adapter.item.PLVLWChatContentItemFileShareMessage
import com.easefun.polyv.livewatch.modules.chatroom.adapter.item.PLVLWChatContentItemImageHistoryMessage
import com.easefun.polyv.livewatch.modules.chatroom.adapter.item.PLVLWChatContentItemImageMessage
import com.easefun.polyv.livewatch.modules.chatroom.adapter.item.PLVLWChatContentItemLocalEmotionMessage
import com.easefun.polyv.livewatch.modules.chatroom.adapter.item.PLVLWChatContentItemLocalImageMessage
import com.easefun.polyv.livewatch.modules.chatroom.adapter.item.PLVLWChatContentItemLocalSpeakMessage
import com.easefun.polyv.livewatch.modules.chatroom.adapter.item.PLVLWChatContentItemNotSupport
import com.easefun.polyv.livewatch.modules.chatroom.adapter.item.PLVLWChatContentItemQuizLocalMessage
import com.easefun.polyv.livewatch.modules.chatroom.adapter.item.PLVLWChatContentItemQuizMessage
import com.easefun.polyv.livewatch.modules.chatroom.adapter.item.PLVLWChatContentItemRedPaperHistoryMessage
import com.easefun.polyv.livewatch.modules.chatroom.adapter.item.PLVLWChatContentItemRedPaperMessage
import com.easefun.polyv.livewatch.modules.chatroom.adapter.item.PLVLWChatContentItemRedPaperResultMessage
import com.easefun.polyv.livewatch.modules.chatroom.adapter.item.PLVLWChatContentItemRewardMessage
import com.easefun.polyv.livewatch.modules.chatroom.adapter.item.PLVLWChatContentItemSpeakHistoryMessage
import com.easefun.polyv.livewatch.modules.chatroom.adapter.item.PLVLWChatContentItemSpeakMessage
import com.easefun.polyv.livewatch.modules.chatroom.adapter.item.PLVLWChatContentItemPlaybackSpeakMessage
import com.easefun.polyv.livewatch.modules.chatroom.adapter.item.PLVLWChatContentItemPlaybackImageMessage
import com.plv.livescenes.chatroom.PLVLocalMessage
import com.plv.livescenes.chatroom.PLVQuestionMessage
import com.plv.livescenes.chatroom.send.img.PLVSendLocalImgEvent
import com.plv.livescenes.playback.chat.PLVChatPlaybackData
import com.plv.socket.event.chat.PLVChatEmotionEvent
import com.plv.socket.event.chat.PLVChatImgEvent
import com.plv.socket.event.chat.PLVRewardEvent
import com.plv.socket.event.chat.PLVSpeakEvent
import com.plv.socket.event.chat.PLVTAnswerEvent
import com.plv.socket.event.history.PLVChatImgHistoryEvent
import com.plv.socket.event.history.PLVFileShareHistoryEvent
import com.plv.socket.event.history.PLVSpeakHistoryEvent
import com.plv.socket.event.redpack.PLVRedPaperEvent
import com.plv.socket.event.redpack.PLVRedPaperHistoryEvent
import com.plv.socket.event.redpack.PLVRedPaperResultEvent

/**
 * @author Hoshiiro
 */
internal class PLVLWChatContentItemAdapter(
    private val chatItemActionCallback: ChatItemActionCallback
) : RecyclerView.Adapter<PLVLWChatContentItem>() {

    private var chatMessages: List<PLVBaseViewData<out Any>> = emptyList()
        set(value) {
            field = value
            updateShowMessages()
        }
    private var messageFilter: (PLVBaseViewData<out Any>) -> Boolean = { true }
        set(value) {
            field = value
            updateShowMessages()
        }
    private var showMessages = emptyList<PLVBaseViewData<out Any>>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PLVLWChatContentItem {
        return PLVLWChatContentItemFactory.onCreateViewHolder(parent, viewType, chatItemActionCallback)
    }

    override fun getItemViewType(position: Int): Int {
        return PLVLWChatContentItemFactory.getItemViewType(showMessages[position])
    }

    override fun getItemCount() = showMessages.size

    override fun onBindViewHolder(holder: PLVLWChatContentItem, position: Int) {
        holder.bind(showMessages[position])
    }

    override fun onViewRecycled(holder: PLVLWChatContentItem) {
        holder.unbind()
    }

    fun getChatMessages() = this.chatMessages

    @OptIn(ExperimentalStdlibApi::class)
    fun appendFirst(messages: List<PLVBaseViewData<out Any>>) {
        val oldMessages = chatMessages
        val newMessages = buildList {
            addAll(messages)
            addAll(oldMessages)
        }
        chatMessages = newMessages
    }

    @OptIn(ExperimentalStdlibApi::class)
    fun appendLast(messages: List<PLVBaseViewData<out Any>>) {
        val oldMessages = chatMessages
        val newMessages = buildList {
            addAll(oldMessages)
            addAll(messages)
        }
        chatMessages = newMessages
    }

    fun clear() {
        chatMessages = emptyList()
    }

    fun dropFirst(count: Int) {
        val oldMessages = chatMessages
        val newMessages = oldMessages.drop(count)
        chatMessages = newMessages
    }

    fun dropFromIndex(index: Int, count: Int) {
        // 边界检查：索引不能小于 0 且不能超过列表长度
        if (index < 0 || index > chatMessages.size) return

        // 实际移除的数量不能超出列表尾部
        val realCount = minOf(count, chatMessages.size - index)

        val oldMessages = chatMessages
        val newMessages = oldMessages.take(index) + oldMessages.drop(index + realCount)
        chatMessages = newMessages
    }

    fun setVisibleMessageFilter(filter: (PLVBaseViewData<out Any>) -> Boolean) {
        messageFilter = filter
    }

    private fun updateShowMessages() {
        val messages = chatMessages
        val filter = messageFilter
        val oldMessages = showMessages
        val newMessages = messages.filter(filter)
        showMessages = newMessages
        dispatchUpdate(oldMessages, newMessages)
    }

    private fun dispatchUpdate(
        oldMessages: List<PLVBaseViewData<out Any>>,
        newMessages: List<PLVBaseViewData<out Any>>
    ) {
        DiffUtil.calculateDiff(object : DiffUtil.Callback() {
            override fun getOldListSize() = oldMessages.size

            override fun getNewListSize() = newMessages.size

            override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
                return oldMessages[oldItemPosition] === newMessages[newItemPosition]
            }

            override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
                return oldMessages[oldItemPosition] == newMessages[newItemPosition]
            }
        }).dispatchUpdatesTo(this)
    }

}

internal object PLVLWChatContentItemFactory {

    private enum class ItemMapping(
        val predicate: (message: PLVBaseViewData<out Any>) -> Boolean,
        val viewHolderConstructor: (parent: ViewGroup, chatItemActionCallback: ChatItemActionCallback) -> PLVLWChatContentItem
    ) {
        SPEAK_MESSAGE(
            { it.data is PLVSpeakEvent && !(it.data as PLVSpeakEvent).isFileShareEvent },
            { parent, callback -> PLVLWChatContentItemSpeakMessage(parent, callback) }
        ),
        SPEAK_HISTORY_MESSAGE(
            { it.data is PLVSpeakHistoryEvent },
            { parent, callback -> PLVLWChatContentItemSpeakHistoryMessage(parent, callback) }
        ),
        SPEAK_LOCAL_MESSAGE(
            { it.data is PLVLocalMessage },
            { parent, callback -> PLVLWChatContentItemLocalSpeakMessage(parent, callback) }
        ),
        IMAGE_MESSAGE(
            { it.data is PLVChatImgEvent },
            { parent, callback -> PLVLWChatContentItemImageMessage(parent, callback) }
        ),
        IMAGE_HISTORY_MESSAGE(
            { it.data is PLVChatImgHistoryEvent },
            { parent, callback -> PLVLWChatContentItemImageHistoryMessage(parent, callback) }
        ),
        IMAGE_LOCAL_MESSAGE(
            { it.data is PLVSendLocalImgEvent },
            { parent, callback -> PLVLWChatContentItemLocalImageMessage(parent, callback) }
        ),
        EMOTION_MESSAGE(
            { (it.data as? PLVChatEmotionEvent)?.user != null },
            { parent, callback -> PLVLWChatContentItemEmotionMessage(parent, callback) }
        ),
        EMOTION_LOCAL_MESSAGE(
            { it.data is PLVChatEmotionEvent },
            { parent, callback -> PLVLWChatContentItemLocalEmotionMessage(parent, callback) }
        ),
        REWARD_MESSAGE(
            { it.data is PLVRewardEvent },
            { parent, callback -> PLVLWChatContentItemRewardMessage(parent, callback) }
        ),
        RED_PAPER_MESSAGE(
            { it.data is PLVRedPaperEvent },
            { parent, callback -> PLVLWChatContentItemRedPaperMessage(parent, callback) }
        ),
        RED_PAPER_HISTORY_MESSAGE(
            { it.data is PLVRedPaperHistoryEvent },
            { parent, callback -> PLVLWChatContentItemRedPaperHistoryMessage(parent, callback) }
        ),
        RED_PAPER_RESULT_MESSAGE(
            { it.data is PLVRedPaperResultEvent },
            { parent, callback -> PLVLWChatContentItemRedPaperResultMessage(parent, callback) }
        ),
        FILE_SHARE_MESSAGE(
            { it.data is PLVSpeakEvent && (it.data as PLVSpeakEvent).isFileShareEvent },
            { parent, callback -> PLVLWChatContentItemFileShareMessage(parent, callback) }
        ),
        FILE_SHARE_HISTORY_MESSAGE(
            { it.data is PLVFileShareHistoryEvent },
            { parent, callback -> PLVLWChatContentItemFileShareHistoryMessage(parent, callback) }
        ),
        QUIZ_MESSAGE(
            { it.data is PLVTAnswerEvent },
            { parent, callback -> PLVLWChatContentItemQuizMessage(parent, callback) }
        ),
        QUIZ_LOCAL_MESSAGE(
            { it.data is PLVQuestionMessage },
            { parent, callback -> PLVLWChatContentItemQuizLocalMessage(parent, callback) }
        ),
        PLAYBACK_SPEAK_MESSAGE(
            { it.data is PLVChatPlaybackData && (it.data as PLVChatPlaybackData).isTextMsg },
            { parent, callback -> PLVLWChatContentItemPlaybackSpeakMessage(parent, callback) }
        ),
        PLAYBACK_IMAGE_MESSAGE(
            { it.data is PLVChatPlaybackData && (it.data as PLVChatPlaybackData).isImgMsg },
            { parent, callback -> PLVLWChatContentItemPlaybackImageMessage(parent, callback) }
        ),
        PLAYBACK_FILE_SHARE_MESSAGE(
            { it.data is PLVChatPlaybackData && (it.data as PLVChatPlaybackData).isFileShare },
            { parent, callback -> PLVLWChatContentItemFileShareMessage(parent, callback) }
        )
    }

    fun getItemViewType(item: PLVBaseViewData<out Any>): Int {
        return ItemMapping.values().find { it.predicate(item) }?.ordinal ?: -1
    }

    fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
        chatItemActionCallback: ChatItemActionCallback
    ): PLVLWChatContentItem {
        return ItemMapping.values().getOrNull(viewType)?.viewHolderConstructor?.invoke(parent, chatItemActionCallback)
            ?: PLVLWChatContentItemNotSupport(parent)
    }

}
