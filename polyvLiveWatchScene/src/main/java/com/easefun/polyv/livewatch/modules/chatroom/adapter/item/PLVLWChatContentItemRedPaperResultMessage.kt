package com.easefun.polyv.livewatch.modules.chatroom.adapter.item

import android.text.style.ForegroundColorSpan
import android.text.style.ImageSpan
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import com.easefun.polyv.livecommon.module.modules.chatroom.model.enums.PLVRedPaperType
import com.easefun.polyv.livecommon.module.utils.span.PLVSpannableStringBuilder
import com.easefun.polyv.livecommon.ui.widget.itemview.PLVBaseViewData
import com.easefun.polyv.livewatch.R
import com.plv.socket.event.redpack.PLVRedPaperResultEvent
import com.plv.thirdpart.blankj.utilcode.util.ConvertUtils

/**
 * @author Hoshiiro
 */
internal class PLVLWChatContentItemRedPaperResultMessage(
    parent: ViewGroup,
    private val chatItemActionCallback: ChatItemActionCallback
) : PLVLWChatContentItem(
    LayoutInflater.from(parent.context)
        .inflate(R.layout.plvlw_chat_content_item_red_paper_result_message, parent, false)
) {

    private val chatContentRedPaperResultTv by lazy { findViewById<TextView>(R.id.plvlw_chat_content_red_paper_result_tv) }

    override fun bind(viewData: PLVBaseViewData<out Any>) {
        val data = viewData.data as? PLVRedPaperResultEvent ?: return

        chatContentRedPaperResultTv.text = PLVSpannableStringBuilder().apply {
            with(itemView.context) {
                appendExclude(
                    "${data?.nick ?: ""}: ",
                    ForegroundColorSpan(color(R.color.plvlw_chat_name_foreground_viewer))
                )
                val redPaperIconDrawable = getDrawable(R.drawable.plvlw_chatroom_red_paper_icon)
                    ?.apply {
                        setBounds(0, 0, ConvertUtils.dp2px(16F), ConvertUtils.dp2px(16F))
                    }
                if (redPaperIconDrawable != null) {
                    appendExclude("[RedPaper]", ImageSpan(redPaperIconDrawable))
                    append(" ")
                }
                appendExclude(
                    getString(R.string.plvlw_chatroom_red_paper_result_receive),
                    ForegroundColorSpan(color(R.color.plvlw_chat_red_paper_result_receive_text))
                )
                append(" ")
                appendExclude(
                    PLVRedPaperType.match(data?.type ?: "")?.typeName ?: "",
                    ForegroundColorSpan(color(R.color.plvlw_chat_red_paper_result_receive_type))
                )
            }
        }
    }

}