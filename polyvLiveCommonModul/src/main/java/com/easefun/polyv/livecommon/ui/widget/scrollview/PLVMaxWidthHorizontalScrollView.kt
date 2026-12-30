package com.easefun.polyv.livecommon.ui.widget.scrollview

import android.content.Context
import android.util.AttributeSet
import android.widget.HorizontalScrollView
import com.easefun.polyv.livecommon.R

/**
 * @author Hoshiiro
 */
class PLVMaxWidthHorizontalScrollView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : HorizontalScrollView(context, attrs, defStyleAttr) {

    private var maxWidth = -1F

    init {
        if (attrs != null) {
            val typedArray = getContext().obtainStyledAttributes(attrs, R.styleable.PLVMaxWidthHorizontalScrollView)
            maxWidth = typedArray.getDimension(R.styleable.PLVMaxWidthHorizontalScrollView_plv_max_width, -1F)
            typedArray.recycle()
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        if (maxWidth >= 0 && measuredWidth > maxWidth) {
            setMeasuredDimension(maxWidth.toInt(), measuredHeight)
        }
    }

}