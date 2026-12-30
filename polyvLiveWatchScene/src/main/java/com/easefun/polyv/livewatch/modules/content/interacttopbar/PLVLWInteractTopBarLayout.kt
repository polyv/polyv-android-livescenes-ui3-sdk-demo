package com.easefun.polyv.livewatch.modules.content.interacttopbar

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.LinearLayout
import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager
import com.easefun.polyv.livecommon.module.utils.layout.PLVFrameLayout
import com.easefun.polyv.livewatch.R
import com.easefun.polyv.livewatch.modules.content.interacttopbar.actions.PLVLWInteractTopBarAction
import com.easefun.polyv.livewatch.modules.content.interacttopbar.actions.PLVLWInteractTopBarIntroAction
import com.easefun.polyv.livewatch.modules.content.interacttopbar.actions.PLVLWInteractTopBarMultiVenueAction

/**
 * @author Hoshiiro
 */
class PLVLWInteractTopBarLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVFrameLayout(context, attrs, defStyleAttr) {

    private val interactTopBarActionContainer by lazy { findViewById<LinearLayout>(R.id.plvlw_interact_top_bar_action_container) }

    init {
        LayoutInflater.from(context).inflate(R.layout.plvlw_interact_top_bar_layout, this)
    }

    override fun onInit(liveRoomDataManager: IPLVLiveRoomDataManager) {
        registerAction(PLVLWInteractTopBarIntroAction(context))
        registerAction(PLVLWInteractTopBarMultiVenueAction(context))
    }

    private fun registerAction(action: PLVLWInteractTopBarAction) {
        action.init(liveRoomDataManager)
        interactTopBarActionContainer.addView(
            action,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

}