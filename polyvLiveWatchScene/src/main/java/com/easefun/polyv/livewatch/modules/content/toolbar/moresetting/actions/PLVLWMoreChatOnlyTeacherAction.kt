package com.easefun.polyv.livewatch.modules.content.toolbar.moresetting.actions

import android.content.Context
import android.util.AttributeSet
import android.view.View
import com.easefun.polyv.livewatch.R
import com.easefun.polyv.livewatch.modules.chatroom.content.fragment.PLVLWChatMessageFilterType

/**
 * @author Hoshiiro
 */
class PLVLWMoreChatOnlyTeacherAction @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVLWMoreSettingAction(context, attrs, defStyleAttr) {

    var onViewActionListener: OnViewActionListener? = null

    override fun iconResource() = R.drawable.plvlw_more_chat_only_teacher_icon

    override fun titleResource() = R.string.plv_chat_view_special_message

    override fun beforeShowMoreSettingLayout() {
        val currentFilterType = onViewActionListener?.currentChatMessageFilterType()
        moreSettingActionIv.isSelected = currentFilterType == PLVLWChatMessageFilterType.SHOW_TEACHER
    }

    override fun onClick(v: View?) {
        val currentFilterType = onViewActionListener?.currentChatMessageFilterType()
        val nextFilterType = when (currentFilterType) {
            PLVLWChatMessageFilterType.SHOW_ALL -> PLVLWChatMessageFilterType.SHOW_TEACHER
            else -> PLVLWChatMessageFilterType.SHOW_ALL
        }
        onViewActionListener?.onChangeChatMessageFilterType(nextFilterType)
        hideMoreSettingPopupMenu?.invoke()
    }

    interface OnViewActionListener {
        fun currentChatMessageFilterType(): PLVLWChatMessageFilterType
        fun onChangeChatMessageFilterType(filterType: PLVLWChatMessageFilterType)
    }

}