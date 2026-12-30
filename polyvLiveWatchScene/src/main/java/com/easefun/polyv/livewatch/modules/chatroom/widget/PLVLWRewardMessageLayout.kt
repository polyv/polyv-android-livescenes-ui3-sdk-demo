package com.easefun.polyv.livewatch.modules.chatroom.widget

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.support.annotation.ColorInt
import android.support.constraint.Guideline
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager
import com.easefun.polyv.livecommon.module.modules.chatroom.presenter.PLVChatroomPresenter
import com.easefun.polyv.livecommon.module.modules.chatroom.view.PLVAbsChatroomView
import com.easefun.polyv.livecommon.module.utils.imageloader.PLVImageLoader
import com.easefun.polyv.livecommon.module.utils.layout.PLVFrameLayout
import com.easefun.polyv.livecommon.ui.widget.roundview.PLVRoundRectConstraintLayout
import com.easefun.polyv.livewatch.R
import com.plv.foundationsdk.ext.children
import com.plv.socket.event.PLVEventHelper
import com.plv.socket.event.chat.PLVRewardEvent
import com.plv.socket.user.PLVSocketUserConstant
import com.plv.thirdpart.blankj.utilcode.util.ConvertUtils
import com.plv.thirdpart.blankj.utilcode.util.ScreenUtils
import de.hdodenhof.circleimageview.CircleImageView

/**
 * @author Hoshiiro
 */
private const val TAG = "PLVLWRewardMessageLayout"
private const val ITEM_EXPAND_DURATION = 300L
private const val ITEM_MOVE_IN_DURATION = 500L
private const val ITEM_SHOW_DURATION = 3000L
private const val ITEM_HIDE_DURATION = 300L
private const val ITEM_SHRINK_DURATION = 300L
private const val MAX_CACHE_REWARD = 100

class PLVLWRewardMessageLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVFrameLayout(context, attrs, defStyleAttr) {

    private val rewardMessageBackgroundSolidBottom by lazy { findViewById<Guideline>(R.id.plvlw_reward_message_background_solid_bottom) }
    private val rewardMessageBackgroundSolid by lazy { findViewById<View>(R.id.plvlw_reward_message_background_solid) }
    private val rewardMessageItemContainer by lazy { findViewById<LinearLayout>(R.id.plvlw_reward_message_item_container) }
    private val rewardMessageItemLayouts
        get() = rewardMessageItemContainer.children().filterIsInstance<PLVLWRewardMessageItemLayout>()

    private var maxConcurrentRewardItemsCount = 2
    private val rewardEvents: MutableList<PLVRewardEvent> = mutableListOf()

    init {
        LayoutInflater.from(context).inflate(R.layout.plvlw_reward_message_layout, this)
        setBackgroundMaskColor(Color.TRANSPARENT)
    }

    override fun onInit(liveRoomDataManager: IPLVLiveRoomDataManager) {
        liveRoomDataManager.usePresenter(PLVChatroomPresenter::class.java).also {
            it.registerView(chatroomView)
        }
    }

    private val chatroomView = object : PLVAbsChatroomView() {
        override fun onRewardEvent(rewardEvent: PLVRewardEvent) {
            if (!liveRoomDataManager.config.isLive) return
            post {
                rewardEvents.add(rewardEvent)
                while (rewardEvents.size > MAX_CACHE_REWARD) {
                    rewardEvents.removeAt(0)
                }
                pickRewardToShow()
            }
        }
    }

    fun setBackgroundMaskColor(@ColorInt color: Int) {
        rewardMessageBackgroundSolid.setBackgroundColor(color)
    }

    fun setMaxConcurrentRewardItemsCount(count: Int) {
        maxConcurrentRewardItemsCount = count
    }

    override fun onRelease() {
        rewardEvents.clear()
    }

    private fun pickRewardToShow() {
        val isDestroyed = (context as? Activity)?.isDestroyed
        if (isDestroyed == null || isDestroyed || !isShown) {
            rewardEvents.clear()
            return
        }
        if (rewardMessageItemLayouts.size >= maxConcurrentRewardItemsCount) {
            return
        }
        val reward = rewardEvents.removeFirstOrNull() ?: return
        val item = PLVLWRewardMessageItemLayout(context)
        rewardMessageItemContainer.addView(item, LayoutParams.WRAP_CONTENT, 0)
        item.onFinish = {
            rewardMessageItemContainer.removeView(item)
            pickRewardToShow()
        }
        item.showReward(reward)
    }

}

class PLVLWRewardMessageItemLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    private val rewardMessageBackground by lazy { findViewById<PLVRoundRectConstraintLayout>(R.id.plvlw_reward_message_background) }
    private val rewardMessageAvatarIv by lazy { findViewById<CircleImageView>(R.id.plvlw_reward_message_avatar_iv) }
    private val rewardMessageNickTv by lazy { findViewById<TextView>(R.id.plvlw_reward_message_nick_tv) }
    private val rewardMessageGiftTv by lazy { findViewById<TextView>(R.id.plvlw_reward_message_gift_tv) }
    private val rewardMessageGiftIv by lazy { findViewById<ImageView>(R.id.plvlw_reward_message_gift_iv) }
    private val rewardMessageGiftCountMultiple by lazy { findViewById<TextView>(R.id.plvlw_reward_message_gift_count_multiple) }
    private val rewardMessageGiftCountTv by lazy { findViewById<TextView>(R.id.plvlw_reward_message_gift_count_tv) }

    var onFinish: () -> Unit = {}

    init {
        LayoutInflater.from(context).inflate(R.layout.plvlw_reward_message_item, this)
        translationX = -ScreenUtils.getScreenOrientatedWidth().toFloat()
    }

    fun showReward(message: PLVRewardEvent) {
        val avatarUrl = PLVEventHelper.fixChatPic(message.getAvatarWithDefault())
        rewardMessageBackground.background = randomBackground()
        PLVImageLoader.getInstance().loadImage(avatarUrl, rewardMessageAvatarIv)
        rewardMessageNickTv.text = message.content.unick
        rewardMessageGiftTv.text = "${context.getString(R.string.plv_reward_give)}${message.content.rewardContent}"
        val giftImageUrl = PLVEventHelper.fixChatPic(message.content.gimg)
        if (giftImageUrl != null) {
            rewardMessageGiftIv.visibility = VISIBLE
            PLVImageLoader.getInstance().loadImage(giftImageUrl, rewardMessageGiftIv)
        } else {
            rewardMessageGiftIv.visibility = GONE
        }
        val count = message.content.goodNum
        if (count <= 1) {
            rewardMessageGiftCountMultiple.visibility = GONE
            rewardMessageGiftCountTv.visibility = GONE
        } else {
            rewardMessageGiftCountMultiple.visibility = VISIBLE
            rewardMessageGiftCountTv.visibility = VISIBLE
            rewardMessageGiftCountTv.text = count.toString()
        }

        postDelayed({ expand() }, 0L)
        postDelayed({ moveIn() }, 0L)
        postDelayed({ hide() }, ITEM_MOVE_IN_DURATION + ITEM_SHOW_DURATION)
        postDelayed({ shrink() }, ITEM_MOVE_IN_DURATION + ITEM_SHOW_DURATION)
        postDelayed({ onFinish() }, ITEM_MOVE_IN_DURATION + ITEM_SHOW_DURATION + ITEM_SHRINK_DURATION)
    }

    private fun expand() {
        val anim = ValueAnimator.ofInt(0, ConvertUtils.dp2px(40F))
        anim.addUpdateListener {
            layoutParams.height = it.animatedValue as Int
            requestLayout()
        }
        anim.duration = ITEM_EXPAND_DURATION
        anim.start()
    }

    private fun moveIn() {
        val anim = ObjectAnimator.ofFloat(this, "translationX", translationX, 0F)
        anim.setAutoCancel(true)
        anim.duration = ITEM_MOVE_IN_DURATION
        anim.start()
    }

    private fun hide() {
        val anim = ObjectAnimator.ofFloat(this, "alpha", 1F, 0F)
        anim.setAutoCancel(true)
        anim.duration = ITEM_HIDE_DURATION
        anim.start()
    }

    private fun shrink() {
        val anim = ValueAnimator.ofInt(layoutParams.height, 0)
        anim.addUpdateListener {
            layoutParams.height = it.animatedValue as Int
            requestLayout()
        }
        anim.duration = ITEM_SHRINK_DURATION
        anim.start()
    }

    private fun randomBackground(): GradientDrawable {
        val colors = listOf(
            intArrayOf(0x80000000.toInt(), 0x1A000000),
            intArrayOf(0x995B46FF.toInt(), 0x1A5B46FF),
            intArrayOf(0xB357ADFF.toInt(), 0x1A57ADFF),
            intArrayOf(0x992DD0C0.toInt(), 0x1A2DD0C0),
            intArrayOf(0x9928DE7A.toInt(), 0x1A28DE7A),
            intArrayOf(0xB3FFC145.toInt(), 0x1AFFC145),
            intArrayOf(0x99FF67C2.toInt(), 0x1AFF67C2),
            intArrayOf(0x99FF4646.toInt(), 0x1AFF4646)
        )
        return GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, colors.random())
    }

    private fun PLVRewardEvent.getAvatarWithDefault(): String {
        if (content?.uimg?.isNotBlank() == true) {
            return content.uimg
        }
        return PLVSocketUserConstant.STUDENT_AVATAR_URL
    }

}