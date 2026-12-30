package com.easefun.polyv.livewatch.modules.content.interactsidebar.actions

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import com.easefun.polyv.livecommon.module.utils.layout.PLVFrameLayout
import com.easefun.polyv.livecommon.ui.widget.PLVRoundRectGradientTextView
import com.easefun.polyv.livecommon.ui.widget.roundview.PLVRoundRectConstraintLayout
import com.easefun.polyv.livewatch.R
import com.plv.foundationsdk.utils.PLVTimeUtils
import net.polyv.android.common.libs.lang.Duration
import java.util.Locale

/**
 * @author Hoshiiro
 */
abstract class PLVLWInteractSideBarAction @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVFrameLayout(context, attrs, defStyleAttr), View.OnClickListener {

    var onActionVisible: ((action: PLVLWInteractSideBarAction) -> Unit)? = null
    var onActionHide: ((action: PLVLWInteractSideBarAction) -> Unit)? = null

    init {
        setOnClickListener(this)
    }

    abstract val sideBarView: View?

    abstract val popupView: View?

    override fun onClick(v: View?) {

    }

    protected fun Duration.toTimeString(): String {
        val seconds = toSeconds() % 60
        val minutes = toMinutes()
        return if (minutes > 99) {
            PLVTimeUtils.generateTime(toMillis())
        } else {
            String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
        }
    }

    class SideBarView @JvmOverloads constructor(
        context: Context,
        attrs: AttributeSet? = null,
        defStyleAttr: Int = 0
    ) : FrameLayout(context, attrs, defStyleAttr) {

        val interactSideBarActionIv by lazy { findViewById<ImageView>(R.id.plvlw_interact_side_bar_action_iv) }
        val interactSideBarActionTv by lazy { findViewById<PLVRoundRectGradientTextView>(R.id.plvlw_interact_side_bar_action_tv) }

        init {
            LayoutInflater.from(context).inflate(R.layout.plvlw_interact_side_bar_action_common_side_bar_view, this)
        }

    }

    class PopupView @JvmOverloads constructor(
        context: Context,
        attrs: AttributeSet? = null,
        defStyleAttr: Int = 0
    ) : FrameLayout(context, attrs, defStyleAttr) {

        val interactSideBarActionIconLayout by lazy { findViewById<PLVRoundRectConstraintLayout>(R.id.plvlw_interact_side_bar_action_icon_layout) }
        val interactSideBarActionIv by lazy { findViewById<ImageView>(R.id.plvlw_interact_side_bar_action_iv) }
        val interactSideBarActionTv by lazy { findViewById<PLVRoundRectGradientTextView>(R.id.plvlw_interact_side_bar_action_tv) }
        val interactSideBarActionName by lazy { findViewById<TextView>(R.id.plvlw_interact_side_bar_action_name) }

        init {
            LayoutInflater.from(context).inflate(R.layout.plvlw_interact_side_bar_action_common_popup_view, this)
        }

    }

}