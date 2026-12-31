package com.easefun.polyv.livewatch.modules.chatroom.widget

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.appcompat.widget.AppCompatTextView
import android.text.Html
import android.text.Html.TagHandler
import android.text.Spanned
import android.text.style.ImageSpan
import android.text.style.ReplacementSpan
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.ImageView
import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager
import com.easefun.polyv.livecommon.module.modules.chatroom.presenter.PLVChatroomPresenter
import com.easefun.polyv.livecommon.module.modules.chatroom.view.PLVAbsChatroomView
import com.easefun.polyv.livecommon.module.utils.layout.PLVFrameLayout
import com.easefun.polyv.livecommon.module.utils.span.PLVSpannableStringBuilder
import com.easefun.polyv.livescenes.model.bulletin.PolyvBulletinVO
import com.easefun.polyv.livewatch.R
import com.plv.foundationsdk.utils.PLVAppUtils
import com.plv.thirdpart.blankj.utilcode.util.ConvertUtils

/**
 * @author Hoshiiro
 */
class PLVLWPinnedAnnouncementLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVFrameLayout(context, attrs, defStyleAttr) {

    private val pinnedAnnouncementTv by lazy { findViewById<PLVLWPinnedAnnouncementTextView>(R.id.plvlw_pinned_announcement_tv) }
    private val pinnedAnnouncementCloseIv by lazy { findViewById<ImageView>(R.id.plvlw_pinned_announcement_close_iv) }

    var onViewActionListener: OnViewActionListener? = null

    init {
        LayoutInflater.from(context).inflate(R.layout.plvlw_pinned_announcement_layout, this)
        setOnClickListener {
            onViewActionListener?.onShowAnnouncement()
        }
        pinnedAnnouncementCloseIv.setOnClickListener {
            visibility = GONE
        }
    }

    override fun onInit(liveRoomDataManager: IPLVLiveRoomDataManager) {
        val chatroomPresenter = liveRoomDataManager.usePresenter(PLVChatroomPresenter::class.java)
        chatroomPresenter.registerView(this.chatroomView)
    }

    private val chatroomView = object : PLVAbsChatroomView() {
        override fun onBulletinEvent(bulletinVO: PolyvBulletinVO) {
            if (!liveRoomDataManager.config.isLive) return
            post {
                if (bulletinVO.isTop == 1) {
                    pinnedAnnouncementTv.text = html2Text(bulletinVO.content).removeSuffix("\n")
                    visibility = VISIBLE
                } else {
                    visibility = GONE
                }
            }
        }

        override fun onRemoveBulletinEvent() {
            post {
                visibility = GONE
            }
        }
    }

    private fun html2Text(origin: String): Spanned {
        val tagHandler = TagHandler { opening, tag, output, xmlReader ->
            if ("img".equals(tag, ignoreCase = true)) {
                val spans = output.getSpans(0, output.length, ImageSpan::class.java)
                if (spans != null) {
                    for (span in spans) {
                        output.replace(
                            output.getSpanStart(span),
                            output.getSpanEnd(span),
                            PLVAppUtils.getString(R.string.plvlw_chat_pinned_announcement_image_alt)
                        )
                        output.removeSpan(span)
                    }
                }
            }
        }
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            Html.fromHtml(origin, Html.FROM_HTML_MODE_COMPACT, null, tagHandler)
        } else {
            Html.fromHtml(origin, null, tagHandler)
        }
    }

    interface OnViewActionListener {
        fun onShowAnnouncement()
    }

}

class PLVLWPinnedAnnouncementTextView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : AppCompatTextView(context, attrs, defStyleAttr) {

    private var widthMeasureSpec: Int = 0
    private var sourceText: CharSequence? = null
    private var bufferType: BufferType? = null

    override fun setText(text: CharSequence?, type: BufferType?) {
        sourceText = text
        bufferType = type
        setTextFitWidth()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        this.widthMeasureSpec = widthMeasureSpec
        setTextFitWidth()
    }

    private fun setTextFitWidth() {
        val announcementSpan = PLVLWPinnedAnnouncementSpan(
            context.resources.getColor(R.color.plvlw_pinned_announcement_span_background),
            context.getDrawable(R.drawable.plvlw_chatroom_pinned_announcement_span_icon)!!,
            context.getString(R.string.plvlw_chat_pinned_announcement_span_text),
            context.resources.getColor(R.color.plvlw_pinned_announcement_span_text)
        )
        val space = "\u00A0"
        if (widthMeasureSpec == 0 || sourceText == null || measuredWidth < MeasureSpec.getSize(widthMeasureSpec)) {
            val spanBuilder = PLVSpannableStringBuilder()
                .appendExclude("[公告]", announcementSpan)
                .append(sourceText)
                .append("$space$space$space$space$space")
            super.setText(spanBuilder, bufferType)
            return
        }

        val paintMeasureWidth = Paint().apply {
            textSize = this@PLVLWPinnedAnnouncementTextView.textSize
        }
        val source = sourceText ?: ""
        val line1 = paintMeasureWidth.breakText(
            source,
            0,
            source.length,
            true,
            measuredWidth.toFloat() - ConvertUtils.dp2px(45F),
            null
        )
        if (line1 == source.length) {
            val spanBuilder = PLVSpannableStringBuilder()
                .appendExclude("[公告]", announcementSpan)
                .append(sourceText)
                .append("$space$space$space$space$space")
            super.setText(spanBuilder, bufferType)
            return
        }
        val line2 = paintMeasureWidth.breakText(
            source,
            line1,
            source.length,
            true,
            measuredWidth.toFloat() - ConvertUtils.dp2px(23F),
            null
        )
        if (line1 + line2 == source.length) {
            val spanBuilder = PLVSpannableStringBuilder()
                .appendExclude("[公告]", announcementSpan)
                .append(sourceText)
            super.setText(spanBuilder, bufferType)
        } else {
            val spanBuilder = PLVSpannableStringBuilder()
                .appendExclude("[公告]", announcementSpan)
                .append(source.subSequence(0, (line1 + line2 - 1).coerceAtLeast(0)))
                .append("...")
            super.setText(spanBuilder, bufferType)
        }
    }

}

class PLVLWPinnedAnnouncementSpan(
    private val spanBackgroundColor: Int,
    private val spanDrawable: Drawable,
    private val spanText: String,
    private val spanTextColor: Int
) : ReplacementSpan() {

    private val spanBackgroundRadius = ConvertUtils.dp2px(20F).toFloat()
    private val spanTextSize = ConvertUtils.dp2px(10F).toFloat()

    override fun getSize(paint: Paint, text: CharSequence?, start: Int, end: Int, fm: Paint.FontMetricsInt?): Int {
        val originalTextSize = paint.textSize
        paint.textSize = spanTextSize
        val paintMeasureWidth = paint.measureText(spanText).toInt()
        paint.textSize = originalTextSize

        return paintMeasureWidth + ConvertUtils.dp2px(25F)
    }

    override fun draw(
        canvas: Canvas,
        text: CharSequence?,
        start: Int,
        end: Int,
        x: Float,
        top: Int,
        y: Int,
        bottom: Int,
        paint: Paint
    ) {
        val paintOriginTextSize = paint.textSize
        val paintOriginColor = paint.color
        val originFontMetricsHeight = paint.fontMetrics.descent - paint.fontMetrics.ascent
        val originCenter = (bottom - top) / 2f

        paint.textSize = spanTextSize
        paint.color = spanTextColor

        val textWidth = paint.measureText(spanText)
        val newFontMetricsHeight = paint.fontMetrics.descent - paint.fontMetrics.ascent
        val scaleFactor = newFontMetricsHeight / originFontMetricsHeight

        val spanWidth = textWidth + ConvertUtils.dp2px(21F)
        val spanHeight = ConvertUtils.dp2px(16F)
        val spanLeft = x
        val spanRight = x + spanWidth
        val spanTop = (bottom - top - spanHeight) / 2F
        val spanBottom = spanTop + spanHeight

        val backgroundPaint = Paint().apply {
            color = spanBackgroundColor
        }
        canvas.drawRoundRect(
            spanLeft,
            spanTop,
            spanRight,
            spanBottom,
            spanBackgroundRadius,
            spanBackgroundRadius,
            backgroundPaint
        )
        spanDrawable.setBounds(
            spanLeft.toInt() + ConvertUtils.dp2px(4F),
            spanTop.toInt() + ConvertUtils.dp2px(2F),
            spanLeft.toInt() + ConvertUtils.dp2px(16F),
            spanTop.toInt() + ConvertUtils.dp2px(14F)
        )
        spanDrawable.draw(canvas)
        canvas.drawText(
            spanText,
            spanLeft + ConvertUtils.dp2px(17F),
            originCenter + (y - originCenter) * scaleFactor,
            paint
        )

        paint.textSize = paintOriginTextSize
        paint.color = paintOriginColor
    }

}