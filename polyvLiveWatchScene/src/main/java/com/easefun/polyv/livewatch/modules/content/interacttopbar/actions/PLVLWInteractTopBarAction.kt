package com.easefun.polyv.livewatch.modules.content.interacttopbar.actions

import android.content.Context
import android.support.annotation.DrawableRes
import android.support.annotation.StringRes
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.easefun.polyv.livecommon.module.utils.layout.PLVFrameLayout
import com.easefun.polyv.livewatch.R

/**
 * @author Hoshiiro
 */
abstract class PLVLWInteractTopBarAction @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVFrameLayout(context, attrs, defStyleAttr), View.OnClickListener {

    private val interactTopBarActionIv by lazy { findViewById<ImageView>(R.id.plvlw_interact_top_bar_action_iv) }
    private val interactTopBarActionTv by lazy { findViewById<TextView>(R.id.plvlw_interact_top_bar_action_tv) }

    init {
        LayoutInflater.from(context).inflate(R.layout.plvlw_interact_top_bar_action_layout, this)
        interactTopBarActionIv.setImageResource(iconResource())
        interactTopBarActionTv.setText(titleResource())
        setOnClickListener(this)
    }

    @DrawableRes
    abstract fun iconResource(): Int

    @StringRes
    abstract fun titleResource(): Int

    override fun onClick(v: View?) {

    }

}