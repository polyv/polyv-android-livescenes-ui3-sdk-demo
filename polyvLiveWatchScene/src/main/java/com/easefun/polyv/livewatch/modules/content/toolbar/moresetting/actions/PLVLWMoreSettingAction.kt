package com.easefun.polyv.livewatch.modules.content.toolbar.moresetting.actions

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
abstract class PLVLWMoreSettingAction @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVFrameLayout(context, attrs, defStyleAttr), View.OnClickListener {

    protected val moreSettingActionIv by lazy { findViewById<ImageView>(R.id.plvlw_more_setting_action_iv) }
    protected val moreSettingActionTv by lazy { findViewById<TextView>(R.id.plvlw_more_setting_action_tv) }

    var hideMoreSettingPopupMenu: (() -> Unit)? = null

    init {
        LayoutInflater.from(context).inflate(R.layout.plvlw_more_setting_action_layout, this)
        moreSettingActionIv.setImageResource(iconResource())
        moreSettingActionTv.setText(titleResource())
        setOnClickListener(this)
    }

    @DrawableRes
    abstract fun iconResource(): Int

    @StringRes
    abstract fun titleResource(): Int

    open fun beforeShowMoreSettingLayout() {

    }

    override fun onClick(v: View?) {

    }

}