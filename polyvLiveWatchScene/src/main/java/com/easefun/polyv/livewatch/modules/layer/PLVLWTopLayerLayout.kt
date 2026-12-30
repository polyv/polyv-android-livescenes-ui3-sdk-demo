package com.easefun.polyv.livewatch.modules.layer

import android.arch.lifecycle.LifecycleOwner
import android.arch.lifecycle.Observer
import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager
import com.easefun.polyv.livecommon.module.modules.chatroom.presenter.PLVChatroomPresenter
import com.easefun.polyv.livecommon.module.modules.marquee.PLVMarqueeView
import com.easefun.polyv.livecommon.module.utils.layout.PLVFrameLayout
import com.easefun.polyv.livewatch.R
import com.easefun.polyv.livewatch.modules.content.toolbar.likes.PLVLWLikesParticleLayout
import com.easefun.polyv.livewatch.modules.linkmic.widget.PLVLWSeparateLinkMicView
import com.easefun.polyv.livewatch.modules.ppt.PLVLWFloatingPPTLayout

class PLVLWTopLayerLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVFrameLayout(context, attrs, defStyleAttr) {
    // 悬浮PPT布局
    val floatingPPTLayout by lazy { findViewById<PLVLWFloatingPPTLayout>(R.id.plvlw_ppt_floating_ppt_layout) }
    // 单独显示的连麦视图
    val separateLinkMicView by lazy { findViewById<PLVLWSeparateLinkMicView>(R.id.plvlw_linkmic_separate_linkmic_view) }
    // 跑马灯
    val marqueeView by lazy { findViewById<PLVMarqueeView>(R.id.plvlw_marquee_view) }
    // 全屏播放器控制器容器
    val controllerContainer by lazy { findViewById<FrameLayout>(R.id.plvlw_player_controller_land_container) }

    private val likesParticleLayout by lazy { findViewById<PLVLWLikesParticleLayout>(R.id.plvlw_likes_particle_layout) }

    init {
        inflate(context, R.layout.plvlw_top_layer_layout, this)
    }

    override fun tag(): String {
        return "top_layer"
    }

    override fun onInit(liveRoomDataManager: IPLVLiveRoomDataManager) {
        floatingPPTLayout.init(liveRoomDataManager)
        observe()

        initLikesParticleLayout()
    }

    private fun observe() {
        liveRoomDataManager.layoutHost.landscapeControlBar.observe(context as LifecycleOwner, Observer<View> { view ->
            (view?.parent as? ViewGroup)?.let {
                it.removeView(view)
                controllerContainer.addView(view)
            }
        })
    }

    private fun initLikesParticleLayout() {
        val chatroomPresenter = liveRoomDataManager.usePresenter(PLVChatroomPresenter::class.java)
        chatroomPresenter.data.likesCountData.observe(context as LifecycleOwner, Observer { likesCount ->
            if (likesCount != null) {
                likesParticleLayout.onLikesCountChanged(likesCount, false)
            }
        })
    }

    fun onClickLikesIcon(likesCount: Long) {
        likesParticleLayout.onLikesCountChanged(likesCount, true)
    }

}