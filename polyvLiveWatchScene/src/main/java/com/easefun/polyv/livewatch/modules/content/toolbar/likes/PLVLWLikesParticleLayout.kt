package com.easefun.polyv.livewatch.modules.content.toolbar.likes

import android.animation.Animator
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.PointF
import androidx.appcompat.widget.AppCompatImageView
import android.util.AttributeSet
import android.view.View
import android.view.ViewGroup
import android.view.animation.LinearInterpolator
import android.widget.FrameLayout
import com.easefun.polyv.livecommon.module.utils.PLVBezierEvaluator
import com.easefun.polyv.livewatch.R
import com.easefun.polyv.livewatch.ui.listener.PLVAnimatorListenerAdapter
import kotlin.random.Random

/**
 * @author Hoshiiro
 */
class PLVLWLikesParticleLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    private var likesCount: Long? = null

    fun onLikesCountChanged(likesCount: Long, fromLocal: Boolean) {
        if (this.likesCount == null) {
            this.likesCount = likesCount
            return
        }
        val diff = likesCount - this.likesCount!!
        this.likesCount = likesCount
        if (diff > 0) {
            emitParticles(diff.coerceAtMost(5), fromLocal)
        }
    }

    private fun emitParticles(count: Long, fromLocal: Boolean) {
        repeat(count.toInt()) { index ->
            postDelayed({
                emitSingleParticle(fromLocal)
            }, index * 200L)
        }
    }

    private fun emitSingleParticle(fromLocal: Boolean) {
        LikesParticleView.emit(this, fromLocal)
    }

    private class LikesParticleView private constructor(
        parent: ViewGroup,
        private val fromLocal: Boolean
    ) : AppCompatImageView(parent.context) {

        companion object {
            private val ICON_IMAGE_RESOURCE = listOf(
                R.drawable.plvlw_chatroom_btn_like_1,
                R.drawable.plvlw_chatroom_btn_like_2,
                R.drawable.plvlw_chatroom_btn_like_3,
                R.drawable.plvlw_chatroom_btn_like_4,
                R.drawable.plvlw_chatroom_btn_like_5,
                R.drawable.plvlw_chatroom_btn_like_6,
                R.drawable.plvlw_chatroom_btn_like_7,
                R.drawable.plvlw_chatroom_btn_like_8,
                R.drawable.plvlw_chatroom_btn_like_9,
                R.drawable.plvlw_chatroom_btn_like_10
            )

            fun emit(parent: ViewGroup, fromLocal: Boolean) = LikesParticleView(parent, fromLocal)
        }

        init {
            scaleType = ScaleType.FIT_CENTER
            setImageResource(ICON_IMAGE_RESOURCE.random())
            val scale = Random.Default.nextInt(7, 11) / 10F
            val width = (drawable.intrinsicWidth * scale).toInt()
            val height = (drawable.intrinsicHeight * scale).toInt()
            layoutParams = LayoutParams(width, height)
            parent.addView(this)
            startAnimate()
        }

        private fun startAnimate() {
            val parentWidth = (parent as View).width.toFloat()
            val parentHeight = (parent as View).height.toFloat()
            val width = layoutParams.width.toFloat()
            val height = layoutParams.height.toFloat()
            val pointStart = PointF(parentWidth - width, parentHeight - height)
            val pointC1 = PointF(
                Random.Default.nextDouble(0.0, 1.0).toFloat() * parentWidth,
                Random.Default.nextDouble(0.5, 1.0).toFloat() * parentHeight
            )
            val pointC2 = PointF(
                Random.Default.nextDouble(0.0, 1.0).toFloat() * parentWidth,
                Random.Default.nextDouble(0.0, 0.5).toFloat() * parentHeight
            )
            val pointEnd = PointF(Random.Default.nextFloat() * (parentWidth - width) / 2, 0F)

            val animator = ValueAnimator.ofObject(PLVBezierEvaluator(pointC1, pointC2), pointStart, pointEnd)
            animator.setTarget(this)
            animator.duration = 2000
            animator.addUpdateListener {
                val point = it.animatedValue as PointF
                x = point.x
                y = point.y
                alpha = if (fromLocal) (1 - it.animatedFraction + 0.5F).coerceAtMost(1F) else 0.3F
                scaleX = (0.5F + it.animatedFraction).coerceAtMost(1F)
                scaleY = (0.5F + it.animatedFraction).coerceAtMost(1F)
            }
            animator.addListener(object : PLVAnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator?) {
                    (parent as? ViewGroup)?.removeView(this@LikesParticleView)
                }
            })
            animator.interpolator = LinearInterpolator()
            animator.start()
        }

    }

}