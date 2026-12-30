package com.easefun.polyv.livewatch.modules.chatroom.adapter.item

import android.content.Context
import android.graphics.LinearGradient
import android.graphics.Shader
import android.support.v4.content.ContextCompat
import android.support.v7.widget.AppCompatTextView
import android.support.v7.widget.RecyclerView
import android.text.SpannableStringBuilder
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.Space
import android.widget.TextView
import com.easefun.polyv.livecommon.module.utils.imageloader.PLVImageLoader
import com.easefun.polyv.livecommon.module.utils.span.PLVSpannableStringBuilder
import com.easefun.polyv.livecommon.ui.widget.imageview.PLVNetworkImageSpan
import com.easefun.polyv.livecommon.ui.widget.itemview.PLVBaseViewData
import com.easefun.polyv.livecommon.ui.widget.roundview.PLVRoundRectSpan
import com.easefun.polyv.livewatch.R
import com.plv.foundationsdk.log.PLVCommonLog
import com.plv.foundationsdk.utils.PLVAppUtils
import com.plv.socket.event.PLVEventHelper
import com.plv.socket.event.chat.PLVChatQuoteVO
import com.plv.socket.user.PLVSocketUserConstant
import com.plv.thirdpart.blankj.utilcode.util.ConvertUtils
import kotlin.math.min

/**
 * @author Hoshiiro
 */
private const val TAG = "PLVLWChatContentItem"

sealed class PLVLWChatContentItem(
    itemView: View
) : RecyclerView.ViewHolder(itemView) {
    open fun <T : View> findViewById(id: Int): T = itemView.findViewById(id)
    abstract fun bind(viewData: PLVBaseViewData<out Any>)
    open fun unbind() {}
}

internal class PLVLWChatContentItemNotSupport(
    parent: ViewGroup
) : PLVLWChatContentItem(
    Space(parent.context)
) {
    override fun bind(viewData: PLVBaseViewData<out Any>) {
        PLVCommonLog.e(TAG, "Not support message type ${viewData.data.javaClass}")
    }
}

internal class PLVLWChatContentQuoteMessageLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(
    context, attrs, defStyleAttr
) {
    private val chatContentQuoteSpeakMessageTv by lazy { findViewById<TextView>(R.id.plvlw_chat_content_quote_speak_message_tv) }
    private val chatContentQuoteImageMessageIv by lazy { findViewById<ImageView>(R.id.plvlw_chat_content_quote_image_message_iv) }

    init {
        LayoutInflater.from(context).inflate(R.layout.plvlw_chat_content_quote_message_layout, this)
    }

    fun bind(quote: PLVChatQuoteVO) {
        val isImage = quote.image != null
        if (!isImage) {
            chatContentQuoteSpeakMessageTv.text = "${quote.nick}: ${quote.content}"
            chatContentQuoteImageMessageIv.visibility = GONE
        } else {
            chatContentQuoteSpeakMessageTv.text = "${quote.nick}: "
            chatContentQuoteImageMessageIv.fitImageSize(quote.image?.width ?: .0, quote.image?.height ?: .0)
            PLVImageLoader.getInstance().loadImage(quote.image.url, chatContentQuoteImageMessageIv)
        }
    }
}

internal fun buildChatContentSpannableString(
    context: Context,
    viewerAvatar: String?,
    actor: String?,
    viewerType: String,
    viewerName: String,
    speakMessage: CharSequence,
    nameDefaultColor: Int = PLVAppUtils.getApp()!!.color(R.color.plvlw_chat_name_foreground_viewer),
    onAvatarLoadFinished: () -> Unit = {}
): CharSequence {
    return PLVSpannableStringBuilder().apply {
        if (viewerAvatar != null) {
            appendExclude(
                "[Image]",
                PLVNetworkImageSpan(
                    context,
                    PLVEventHelper.fixChatPic(viewerAvatar),
                    16,
                    16,
                    true,
                    onAvatarLoadFinished
                )
            )
            append(" ")
        }

        if (actor != null) {
            val actorGradientColors = actorBackgroundGradientColor(context, viewerType)
            appendExclude(actor, PLVRoundRectSpan().apply {
                textSize(9)
                textColor(context.resources.getColor(R.color.plvlw_chat_actor_foreground_color))
                paddingLeft(5)
                paddingRight(5)
                marginRight(2)
                radius(8)
                provideBackgroundShader { rect ->
                    LinearGradient(
                        0F, 0F, rect.width(), 0F,
                        actorGradientColors,
                        null,
                        Shader.TileMode.CLAMP
                    )
                }
            })
        }

        appendExclude("$viewerName:", PLVRoundRectSpan().apply {
            marginRight(2)
            textSize(14)
            provideTextShader { rect ->
                LinearGradient(
                    0F, 0F, rect.width(), 0F,
                    nameForegroundGradientColor(context, viewerType, nameDefaultColor),
                    null,
                    Shader.TileMode.CLAMP
                )
            }
        })

        append(speakMessage)
    }
}

internal fun ImageView.fitImageSize(widthIn: Double?, heightIn: Double?) {
    val layoutParam = layoutParams
    val width = widthIn ?: 1.0
    val height = heightIn ?: 1.0
    val ratio = width.coerceAtLeast(1.0) / height.coerceAtLeast(1.0)
    val maxSize = ConvertUtils.dp2px(80F).toDouble()
    val minSize = ConvertUtils.dp2px(50F).toDouble()
    if (ratio > 1) {
        layoutParam.width = maxSize.toInt()
        layoutParam.height = (layoutParam.width / ratio).coerceAtLeast(minSize).toInt()
    } else if (ratio < 1) {
        layoutParam.height = maxSize.toInt()
        layoutParam.width = (layoutParam.height * ratio).coerceAtLeast(minSize).toInt()
    } else {
        layoutParam.width = maxSize.toInt()
        layoutParam.height = maxSize.toInt()
    }
    layoutParams = layoutParam
}

internal fun actorBackgroundGradientColor(context: Context, viewerType: String): IntArray {
    return with(context) {
        when (viewerType) {
            PLVSocketUserConstant.USERTYPE_TEACHER -> arrayOf(
                color(R.color.plvlw_chat_actor_background_teacher_start),
                color(R.color.plvlw_chat_actor_background_teacher_end)
            )

            PLVSocketUserConstant.USERTYPE_ASSISTANT -> arrayOf(
                color(R.color.plvlw_chat_actor_background_assistant_start),
                color(R.color.plvlw_chat_actor_background_assistant_end)
            )

            PLVSocketUserConstant.USERTYPE_GUEST -> arrayOf(
                color(R.color.plvlw_chat_actor_background_guest_start),
                color(R.color.plvlw_chat_actor_background_guest_end)
            )

            PLVSocketUserConstant.USERTYPE_MANAGER -> arrayOf(
                color(R.color.plvlw_chat_actor_background_manager_start),
                color(R.color.plvlw_chat_actor_background_manager_end)
            )

            else -> arrayOf(
                color(R.color.plvlw_chat_actor_background_viewer_start),
                color(R.color.plvlw_chat_actor_background_viewer_end)
            )
        }.toIntArray()
    }
}

internal fun nameForegroundGradientColor(
    context: Context,
    viewerType: String,
    defaultColor: Int = PLVAppUtils.getApp()!!.color(R.color.plvlw_chat_name_foreground_viewer)
): IntArray {
    return with(context) {
        when (viewerType) {
            PLVSocketUserConstant.USERTYPE_TEACHER -> arrayOf(
                color(R.color.plvlw_chat_name_foreground_teacher_start),
                color(R.color.plvlw_chat_name_foreground_teacher_end)
            )

            PLVSocketUserConstant.USERTYPE_ASSISTANT -> arrayOf(
                color(R.color.plvlw_chat_name_foreground_assistant_start),
                color(R.color.plvlw_chat_name_foreground_assistant_end)
            )

            PLVSocketUserConstant.USERTYPE_GUEST -> arrayOf(
                color(R.color.plvlw_chat_name_foreground_guest_start),
                color(R.color.plvlw_chat_name_foreground_guest_end)
            )

            PLVSocketUserConstant.USERTYPE_MANAGER -> arrayOf(
                color(R.color.plvlw_chat_name_foreground_manager_start),
                color(R.color.plvlw_chat_name_foreground_manager_end)
            )

            else -> arrayOf(defaultColor, defaultColor)
        }.toIntArray()
    }
}

internal fun Context.color(resId: Int): Int = ContextCompat.getColor(this, resId)

internal class ChatItemActionCallback {
    var onLongPressedMessage: (anchor: View, viewData: PLVBaseViewData<out Any>, showCopy: String?, showReply: Boolean) -> Unit = { _, _, _, _ -> }
    var onClickImage: (PLVBaseViewData<out Any>) -> Unit = {}
    var onClickFileShare: (PLVBaseViewData<out Any>) -> Unit = {}
    var onClickRedPaper: (PLVBaseViewData<out Any>) -> Unit = {}
    var onClickReward: (PLVBaseViewData<out Any>) -> Unit = {}
    var onClickOverLengthShowFullMessage: (PLVBaseViewData<out Any>) -> Unit = {}
}

internal class PLVLWChatContentTextView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : AppCompatTextView(context, attrs, defStyleAttr) {

    private var text: CharSequence? = null
    private var bufferType: BufferType? = null
    private var measureSpecMaxWidth: Int = 0

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        val measureSpecMaxWidth = MeasureSpec.getSize(widthMeasureSpec)
        if (this.measureSpecMaxWidth != measureSpecMaxWidth) {
            this.measureSpecMaxWidth = measureSpecMaxWidth
            post { updateText(text, bufferType) }
        }
    }

    override fun setText(text: CharSequence?, type: BufferType?) {
        this.text = text
        this.bufferType = type
        updateText(text, bufferType)
    }

    private fun updateText(text: CharSequence?, type: BufferType?) {
        if (text == null) return super.setText(text, type)
        val maxWidth = when {
            measureSpecMaxWidth > 0 -> min(maxWidth, measureSpecMaxWidth)
            else -> maxWidth
        }
        val builder = SpannableStringBuilder()

        fun appendSubsequence(from: Int, to: Int) {
            if (text !is SpannableStringBuilder) {
                builder.append(text, from, to)
                return
            }

            var i = from
            while (i < to) {
                val spans = text.getSpans(i, i, Object::class.java)
                    .filter { text.getSpanEnd(it) != i }
                if (spans.isEmpty()) {
                    builder.append(text.get(i))
                    i++
                    continue
                }
                val span = spans[0]
                val end = text.getSpanEnd(span).coerceAtMost(to)
                val newSpan = if (span is PLVRoundRectSpan) span.copy() else span
                val subsequence = text.subSequence(i, end)
                builder.append(subsequence, newSpan, SpannableStringBuilder.SPAN_EXCLUSIVE_EXCLUSIVE)
                i = end
            }
        }

        var from = 0
        var to = 0
        for (i in 0 until text.length) {
            val measureWidth = paint.measureText(text, from, i)
            val maxWidth = maxWidth
            if (measureWidth < maxWidth) {
                to = i
            } else {
                val nonTextSpans = if (text is SpannableStringBuilder) {
                    text.getSpans(i, i, Object::class.java)
                        .filter { text.getSpanEnd(it) != i }
                        .filter { it !is PLVRoundRectSpan }
                } else {
                    emptyList()
                }
                if (nonTextSpans.isNotEmpty()) {
                    to = i
                } else {
                    appendSubsequence(from, to + 1)
                    from = i
                    to = i
                }
            }
        }
        appendSubsequence(from, text.length)
        super.setText(builder, type)
    }

}