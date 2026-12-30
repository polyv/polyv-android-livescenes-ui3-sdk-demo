package com.easefun.polyv.livewatch.modules.player.controller.widget

import android.content.Context
import android.util.AttributeSet
import android.widget.FrameLayout
import com.easefun.polyv.livewatch.R.layout

class PLVLWLiveLandController @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    init {
        inflate(context, layout.plvlw_live_controller_layout_land, this)
    }
}