package com.easefun.polyv.livewatch.modules.chatroom.widget

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import android.widget.ScrollView
import android.widget.TextView
import com.easefun.polyv.livecommon.module.utils.span.PLVTextFaceLoader
import com.easefun.polyv.livecommon.ui.widget.PLVCopyBoardPopupWindow
import com.easefun.polyv.livecommon.ui.widget.PLVRoundRectGradientTextView
import com.easefun.polyv.livecommon.ui.widget.menudrawer.Position
import com.easefun.polyv.livewatch.R
import com.easefun.polyv.livewatch.modules.chatroom.adapter.item.buildChatContentSpannableString
import com.easefun.polyv.livewatch.scenes.coroutineScope
import com.easefun.polyv.livewatch.scenes.showPopupMenu
import com.plv.socket.event.PLVBaseEvent
import com.plv.socket.event.chat.PLVSpeakEvent
import com.plv.socket.event.history.PLVSpeakHistoryEvent
import com.plv.socket.user.PLVSocketUserConstant
import com.plv.thirdpart.blankj.utilcode.util.ScreenUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * @author Hoshiiro
 */
class PLVLWChatOverLengthMessageLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    private val chatroomOverLengthMessageTitle by lazy { findViewById<TextView>(R.id.plvlw_chatroom_over_length_message_title) }
    private val chatroomOverLengthMessageTitleSplitLine by lazy { findViewById<View>(R.id.plvlw_chatroom_over_length_message_title_split_line) }
    private val chatroomOverLengthMessageContentSv by lazy { findViewById<ScrollView>(R.id.plvlw_chatroom_over_length_message_content_sv) }
    private val chatroomOverLengthMessageTextTv by lazy { findViewById<TextView>(R.id.plvlw_chatroom_over_length_message_text_tv) }
    private val chatroomOverLengthMessageCopyBtn by lazy { findViewById<PLVRoundRectGradientTextView>(R.id.plvlw_chatroom_over_length_message_copy_btn) }

    init {
        LayoutInflater.from(context).inflate(R.layout.plvlw_chat_over_length_message_layout, this)
    }

    fun show(message: PLVBaseEvent) {
        updateMessage(message)
        context.showPopupMenu(this, Position.BOTTOM, (ScreenUtils.getScreenOrientatedHeight() * 0.65F).toInt())
    }

    private fun updateMessage(message: PLVBaseEvent) {
        chatroomOverLengthMessageTextTv.text = ""
        context.coroutineScope.launch(Dispatchers.IO) {
            val parsed = when (message) {
                is PLVSpeakEvent -> {
                    val fullText = message.overLengthFullMessage?.get() ?: ""
                    buildChatContentSpannableString(
                        context,
                        null,
                        message.user?.actor,
                        message.user?.userType ?: PLVSocketUserConstant.USERTYPE_STUDENT,
                        message.user?.nick ?: "",
                        PLVTextFaceLoader.messageToSpan(fullText, 14, context),
                        nameDefaultColor = 0xFF333333.toInt()
                    )
                }

                is PLVSpeakHistoryEvent -> {
                    val fullText = message.overLengthFullMessage?.get() ?: ""
                    buildChatContentSpannableString(
                        context,
                        null,
                        message.user?.actor,
                        message.user?.userType ?: PLVSocketUserConstant.USERTYPE_STUDENT,
                        message.user?.nick ?: "",
                        PLVTextFaceLoader.messageToSpan(fullText, 14, context),
                        nameDefaultColor = 0xFF333333.toInt()
                    )
                }

                else -> ""
            }

            withContext(Dispatchers.Main) {
                chatroomOverLengthMessageTextTv.text = parsed
            }
        }

        chatroomOverLengthMessageCopyBtn.setOnClickListener {
            context.coroutineScope.launch {
                when (message) {
                    is PLVSpeakEvent -> {
                        PLVCopyBoardPopupWindow.copy(context, message.overLengthFullMessage?.get() ?: "")
                    }

                    is PLVSpeakHistoryEvent -> {
                        PLVCopyBoardPopupWindow.copy(context, message.overLengthFullMessage?.get() ?: "")
                    }
                }
            }
        }
    }

}