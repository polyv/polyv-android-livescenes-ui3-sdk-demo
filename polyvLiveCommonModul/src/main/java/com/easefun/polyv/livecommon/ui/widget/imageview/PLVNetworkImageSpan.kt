package com.easefun.polyv.livecommon.ui.widget.imageview

import android.content.Context
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.text.style.ImageSpan
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions
import com.plv.foundationsdk.annos.Dp
import com.plv.thirdpart.blankj.utilcode.util.ConvertUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import net.polyv.android.common.libs.lang.graphic.dp

/**
 * @author Hoshiiro
 */
class PLVNetworkImageSpan private constructor(
    private val drawable: PLVNetworkImageDrawable,
    verticalAlignment: Int = if (Build.VERSION.SDK_INT >= 29) ALIGN_CENTER else ALIGN_BOTTOM,
) : ImageSpan(drawable, verticalAlignment) {

    constructor(
        context: Context,
        url: String,
        @Dp width: Int,
        @Dp height: Int,
        isCircle: Boolean = false,
        onLoadFinished: () -> Unit = {}
    ) : this(PLVNetworkImageDrawable(width, height)) {
        asyncLoadImage(context, url, width, height, isCircle, onLoadFinished)
    }

    private fun asyncLoadImage(
        context: Context,
        url: String,
        @Dp width: Int,
        @Dp height: Int,
        isCircle: Boolean,
        onLoadFinished: () -> Unit
    ) {
        GlobalScope.launch(Dispatchers.IO) {
            val imageDrawable = runCatching {
                Glide.with(context)
                    .load(url)
                    .apply(
                        if (isCircle) RequestOptions.circleCropTransform() else RequestOptions()
                    )
                    .submit()
                    .get()
            }.getOrNull() ?: return@launch
            imageDrawable.setBounds(0, 0, width.dp().px(), height.dp().px())
            drawable.drawable = imageDrawable
            drawable.invalidateSelf()
            launch(Dispatchers.Main) {
                onLoadFinished()
            }
        }
    }

}

private class PLVNetworkImageDrawable(
    @Dp width: Int,
    @Dp height: Int
) : BitmapDrawable() {

    var drawable: Drawable? = null

    init {
        setBounds(0, 0, ConvertUtils.dp2px(width.toFloat()), ConvertUtils.dp2px(height.toFloat()))
    }

    override fun draw(canvas: Canvas) {
        drawable?.draw(canvas)
    }

}