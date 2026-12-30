package com.easefun.polyv.livewatch.modules.content.toolbar.moresetting.actions

import android.content.Context
import android.util.AttributeSet
import android.view.View
import com.easefun.polyv.livecommon.module.utils.imageloader.loadImage
import com.easefun.polyv.livewatch.R
import com.plv.foundationsdk.utils.toJsonNoSpace
import com.plv.livescenes.model.interact.PLVWebviewUpdateAppStatusVO

private val ICON_OVERRIDE_MAP = mapOf(
    "SHOW_FEED_BACK" to R.drawable.plvlw_more_feed_back_icon
)

/**
 * @author Hoshiiro
 */
class PLVLWMoreSettingInteractDynamicAction @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVLWMoreSettingAction(context, attrs, defStyleAttr) {

    var onClickDynamicAction: ((String) -> Unit)? = null

    private var dynamicActionData: PLVWebviewUpdateAppStatusVO.Value.Function? = null

    val event: String?
        get() = dynamicActionData?.event

    override fun iconResource() = 0

    override fun titleResource() = R.string.plvlw_interact_action_default_title

    fun bindDynamicActionData(data: PLVWebviewUpdateAppStatusVO.Value.Function) {
        this.dynamicActionData = data
        moreSettingActionTv.text = data.title
        if (ICON_OVERRIDE_MAP.contains(data.event)) {
            moreSettingActionIv.loadImage(ICON_OVERRIDE_MAP[data.event]!!)
        } else {
            moreSettingActionIv.loadImage(data.icon ?: data.iconUrl)
        }
        visibility = if (data.isShow) VISIBLE else GONE
    }

    override fun onClick(v: View?) {
        onClickDynamicAction?.invoke(
            mapOf(
                "event" to dynamicActionData?.event
            ).toJsonNoSpace()
        )
        hideMoreSettingPopupMenu?.invoke()
    }

}