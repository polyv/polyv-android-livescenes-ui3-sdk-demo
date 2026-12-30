package com.easefun.polyv.livewatch.ui.widget

import android.content.Context
import android.view.Gravity
import com.easefun.polyv.livecommon.module.utils.PLVToast
import com.plv.foundationsdk.utils.PLVAppUtils
import com.plv.thirdpart.blankj.utilcode.util.ConvertUtils
import com.plv.thirdpart.blankj.utilcode.util.ScreenUtils

/**
 * @author Hoshiiro
 */
class PLVLWToast private constructor() {
    class Builder private constructor(
        private val context: Context
    ) : PLVToast.Builder() {

        init {
            setContext(context)
        }

        companion object {
            @JvmStatic
            @JvmOverloads
            fun create(context: Context = PLVAppUtils.getApp()!!) = Builder(context)
        }

        fun snackbarStyle() = apply {
            setGravity(if (ScreenUtils.isPortrait()) Gravity.CENTER_HORIZONTAL or Gravity.TOP else Gravity.START or Gravity.BOTTOM)
            setOffsetX(if (ScreenUtils.isPortrait()) 0 else ConvertUtils.dp2px(60F))
            setOffsetY(if (ScreenUtils.isPortrait()) ConvertUtils.dp2px(91F) else ConvertUtils.dp2px(84F))
            setMaxWidth(if (ScreenUtils.isPortrait()) ConvertUtils.dp2px(228F) else ConvertUtils.dp2px(400F))
            setBackgroundColor(0xCC000000.toInt())
            setCornerRadiusSingleLine(ConvertUtils.dp2px(8F))
            setOnOrientationChanged { it.cancel() }
        }
    }
}