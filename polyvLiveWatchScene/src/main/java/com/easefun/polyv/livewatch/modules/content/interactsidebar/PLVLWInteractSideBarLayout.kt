package com.easefun.polyv.livewatch.modules.content.interactsidebar

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import androidx.appcompat.widget.LinearLayoutCompat.OrientationMode
import android.util.AttributeSet
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager
import com.easefun.polyv.livecommon.module.utils.layout.PLVFrameLayout
import com.easefun.polyv.livecommon.ui.widget.menudrawer.Position
import com.easefun.polyv.livewatch.R
import com.easefun.polyv.livewatch.modules.content.interactsidebar.actions.PLVLWInteractSideBarAction
import com.easefun.polyv.livewatch.modules.content.interactsidebar.actions.PLVLWInteractSideBarCardPushAction
import com.easefun.polyv.livewatch.modules.content.interactsidebar.actions.PLVLWInteractSideBarLotteryAction
import com.easefun.polyv.livewatch.modules.content.interactsidebar.actions.PLVLWInteractSideBarQuestionnaireAction
import com.easefun.polyv.livewatch.modules.content.interactsidebar.actions.PLVLWInteractSideBarRedpackAction
import com.easefun.polyv.livewatch.modules.content.interactsidebar.actions.PLVLWInteractSideBarWelfareLotteryAction
import com.easefun.polyv.livewatch.scenes.hidePopupMenu
import com.easefun.polyv.livewatch.scenes.showPopupMenu
import com.google.android.flexbox.FlexboxLayout
import com.plv.foundationsdk.ext.children
import com.plv.socket.event.interact.PLVShowLotteryEvent
import com.plv.socket.event.interact.PLVShowPushCardEvent
import com.plv.thirdpart.blankj.utilcode.util.ConvertUtils
import com.plv.thirdpart.blankj.utilcode.util.ScreenUtils

/**
 * @author Hoshiiro
 */
class PLVLWInteractSideBarLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVFrameLayout(context, attrs, defStyleAttr) {

    private val interactSideBarContainer by lazy { findViewById<PLVLWInteractSideBarContainer>(R.id.plvlw_interact_side_bar_container) }
    private val interactSideBarMoreTv by lazy { findViewById<TextView>(R.id.plvlw_interact_side_bar_more_tv) }
    private val popupMenu by lazy { PLVLWInteractSideBarPopupMenu(context) }

    var onViewActionListener: OnViewActionListener? = null

    init {
        LayoutInflater.from(context).inflate(R.layout.plvlw_interact_side_bar_layout, this)
        interactSideBarMoreTv.setOnClickListener {
            popupMenu.show()
        }
    }

    override fun onInit(liveRoomDataManager: IPLVLiveRoomDataManager) {
        registerAction(PLVLWInteractSideBarCardPushAction(context).apply {
            onViewActionListener = object : PLVLWInteractSideBarCardPushAction.OnViewActionListener {
                override fun onShowCardPush(event: PLVShowPushCardEvent) {
                    this@PLVLWInteractSideBarLayout.onViewActionListener?.onShowCardPush(event)
                }
            }
        })

        registerAction(PLVLWInteractSideBarLotteryAction(context).apply {
            onViewActionListener = object : PLVLWInteractSideBarLotteryAction.OnViewActionListener {
                override fun onShowLottery(event: PLVShowLotteryEvent) {
                    this@PLVLWInteractSideBarLayout.onViewActionListener?.onShowLottery(event)
                }
            }
        })

        registerAction(PLVLWInteractSideBarWelfareLotteryAction(context))

        registerAction(PLVLWInteractSideBarRedpackAction(context))

        registerAction(PLVLWInteractSideBarQuestionnaireAction(context).apply {
            onViewActionListener = object : PLVLWInteractSideBarQuestionnaireAction.OnViewActionListener {
                override fun onShowQuestionnaire() {
                    this@PLVLWInteractSideBarLayout.onViewActionListener?.onShowQuestionnaire()
                }
            }
        })
    }

    fun setOrientation(@OrientationMode orientation: Int) {
        interactSideBarContainer.orientation = orientation
        interactSideBarMoreTv.visibility = if (orientation == LinearLayout.VERTICAL) View.VISIBLE else View.GONE
    }

    private fun registerAction(action: PLVLWInteractSideBarAction) {
        action.onActionVisible = {
            interactSideBarContainer.showAction(it)
            popupMenu.showAction(it)
        }
        action.onActionHide = {
            interactSideBarContainer.removeAction(it)
            popupMenu.removeAction(it)
        }
        action.init(liveRoomDataManager)
    }

    interface OnViewActionListener {
        fun onShowCardPush(event: PLVShowPushCardEvent)
        fun onShowLottery(event: PLVShowLotteryEvent)
        fun onShowQuestionnaire()
    }

}

class PLVLWInteractSideBarContainer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : LinearLayout(context, attrs, defStyleAttr) {

    fun showAction(action: PLVLWInteractSideBarAction) {
        val view = action.sideBarView?.takeIf { it.parent == null } ?: return
        addView(view, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    }

    fun removeAction(action: PLVLWInteractSideBarAction) {
        val view = action.sideBarView ?: return
        removeView(view)
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        if (orientation == VERTICAL) {
            children().forEach { measureChild(it, widthMeasureSpec, heightMeasureSpec) }
        }
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        if (orientation == VERTICAL) {
            layoutVertical(changed, l, t, r, b)
        } else {
            super.onLayout(changed, l, t, r, b)
        }
    }

    private fun layoutVertical(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        val visibleItemsIndex = mutableListOf<Int>()
        val width = right - left
        val height = bottom - top

        @SuppressLint("WrongCall")
        val moreButton = getChildAt(0) ?: return super.onLayout(changed, left, top, right, bottom)
        val moreButtonLayoutParam = moreButton.layoutParams as LayoutParams
        val moreButtonHeightOccupy = moreButton.measuredHeight + moreButtonLayoutParam.topMargin + moreButtonLayoutParam.bottomMargin

        var childVerticalSpare = height - paddingTop - paddingBottom
        var childsTotalHeight = 0
        var i = childCount - 1
        while (i > 0) {
            val child = getChildAt(i)
            if (child == null) {
                i--
                continue
            }
            if (child.visibility == View.GONE) {
                visibleItemsIndex.add(i)
                i--
                continue
            }
            val childLayoutParam = child.layoutParams as LayoutParams
            val childHeightOccupy = child.measuredHeight + childLayoutParam.topMargin + childLayoutParam.bottomMargin
            if (childVerticalSpare >= childHeightOccupy + moreButtonHeightOccupy) {
                visibleItemsIndex.add(i)
                childVerticalSpare -= childHeightOccupy
                childsTotalHeight += childHeightOccupy
            } else if (i == 1 && childVerticalSpare >= childHeightOccupy) {
                visibleItemsIndex.add(i)
                childVerticalSpare -= childHeightOccupy
                childsTotalHeight += childHeightOccupy
            } else break
            i--
        }
        val showMoreButton = i > 0
        if (showMoreButton) {
            visibleItemsIndex.add(0)
            childsTotalHeight += moreButtonHeightOccupy
        }

        var childTop = bottom - paddingBottom - childsTotalHeight

        var childLeft: Int
        val childRight: Int = width - paddingRight
        // Space available for child
        val childSpace: Int = width - paddingLeft - paddingRight

        val crossGravity: Int = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            gravity and Gravity.RELATIVE_HORIZONTAL_GRAVITY_MASK
        } else {
            Gravity.RIGHT
        }

        i = 0
        while (i < childCount) {
            val child: View = getChildAt(i)
            if (child.visibility == View.GONE || !visibleItemsIndex.contains(i)) {
                i++
                child.layout(0, 0, 0, 0)
                continue
            }
            val childWidth = child.measuredWidth
            val childHeight = child.measuredHeight

            val lp = child.layoutParams as LayoutParams

            var gravity = lp.gravity
            if (gravity < 0) {
                gravity = crossGravity
            }
            val layoutDirection = layoutDirection
            val absoluteGravity = Gravity.getAbsoluteGravity(gravity, layoutDirection)
            childLeft = when (absoluteGravity and Gravity.HORIZONTAL_GRAVITY_MASK) {
                Gravity.CENTER_HORIZONTAL -> (paddingLeft + ((childSpace - childWidth) / 2) + lp.leftMargin) - lp.rightMargin
                Gravity.RIGHT -> childRight - childWidth - lp.rightMargin
                Gravity.LEFT -> paddingLeft + lp.leftMargin
                else -> paddingLeft + lp.leftMargin
            }

            childTop += lp.topMargin
            child.layout(childLeft, childTop, childLeft + childWidth, childTop + childHeight)
            childTop += childHeight + lp.bottomMargin

            i++
        }
    }

}

class PLVLWInteractSideBarPopupMenu @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVFrameLayout(context, attrs, defStyleAttr) {

    private val interactSideBarPopupTitleTv by lazy { findViewById<TextView>(R.id.plvlw_interact_side_bar_popup_title_tv) }
    private val interactSideBarPopupActionContainer by lazy { findViewById<FlexboxLayout>(R.id.plvlw_interact_side_bar_popup_action_container) }

    init {
        LayoutInflater.from(context).inflate(R.layout.plvlw_interact_side_bar_popup_layout, this)
    }

    fun showAction(action: PLVLWInteractSideBarAction) {
        val view = action.popupView?.takeIf { it.parent == null } ?: return
        val width = ScreenUtils.getScreenOrientatedWidth() / 5
        val height = ConvertUtils.dp2px(92F)
        interactSideBarPopupActionContainer.addView(view, width, height)
    }

    fun removeAction(action: PLVLWInteractSideBarAction) {
        val view = action.popupView ?: return
        interactSideBarPopupActionContainer.removeView(view)
    }

    fun show() {
        context.showPopupMenu(this, Position.BOTTOM, ConvertUtils.dp2px(282F))
    }

    fun hide() {
        context.hidePopupMenu(this)
    }

}