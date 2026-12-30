package com.easefun.polyv.livecommon.module.modules.chatroom.model.vo

/**
 * @author Hoshiiro
 */
data class PLVChatroomHistoryCursor(
    val oldestMessageTimestamp: Long?,
    val timestampDuplicateMessagesCount: Long?
)
