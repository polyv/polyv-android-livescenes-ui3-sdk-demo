package com.easefun.polyv.livewatch.modules.layer

import android.content.Context
import android.util.AttributeSet
import android.view.ViewStub
import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager
import com.easefun.polyv.livecommon.module.utils.layout.PLVFrameLayout
import com.easefun.polyv.livewatch.R
import com.easefun.polyv.livewatch.R.layout
import com.easefun.polyv.livewatch.modules.linkmic.IPLVLWLinkMicLayout
import com.easefun.polyv.livewatch.modules.player.IPLVLWVideoLayout

class PLVLWBottomLayerLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVFrameLayout(context, attrs, defStyleAttr) {
    // 播放器ViewStub
    private val videoLyViewStub by lazy { findViewById<ViewStub>(R.id.plvlw_video_viewstub) }
    // 连麦ViewStub
    private val linkmicViewStub by lazy { findViewById<ViewStub>(R.id.plvlw_linkmic_viewstub) }
    // 播放器布局
    lateinit var videoLayout: IPLVLWVideoLayout
    // 连麦布局
    var linkMicLayout: IPLVLWLinkMicLayout? = null

    init {
        inflate(context, R.layout.plvlw_bottom_layer_layout, this)
    }

    override fun tag(): String {
        return "bottom_layer"
    }

    override fun onInit(liveRoomDataManager: IPLVLiveRoomDataManager) {
        if (liveRoomDataManager.config.isLive) {
            // 直播播放器布局
            videoLyViewStub.layoutResource = layout.plvlw_live_video_layout_view_stub
            // 连麦布局
            linkMicLayout = linkmicViewStub.inflate() as IPLVLWLinkMicLayout
            linkMicLayout?.init(liveRoomDataManager)
        } else {
            // 回放播放器布局
            videoLyViewStub.layoutResource = layout.plvlw_playback_video_layout_view_stub
        }
        videoLayout = videoLyViewStub.inflate() as IPLVLWVideoLayout
        videoLayout.init(liveRoomDataManager)
    }
}