package com.easefun.polyv.livewatch.modules.content.interacttopbar.actions

import android.arch.lifecycle.LifecycleOwner
import android.arch.lifecycle.Observer
import android.content.Context
import android.graphics.Color
import android.support.constraint.ConstraintLayout
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import com.easefun.polyv.livecommon.module.config.PLVLiveScene
import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager
import com.easefun.polyv.livecommon.module.modules.player.live.enums.PLVLiveStateEnum
import com.easefun.polyv.livecommon.module.modules.player.live.enums.PLVLiveStateEnum.END
import com.easefun.polyv.livecommon.module.modules.player.live.enums.PLVLiveStateEnum.LIVE
import com.easefun.polyv.livecommon.module.modules.player.live.enums.PLVLiveStateEnum.PLAYBACK
import com.easefun.polyv.livecommon.module.modules.player.live.enums.PLVLiveStateEnum.PLAYBACK_CACHED
import com.easefun.polyv.livecommon.module.modules.player.live.enums.PLVLiveStateEnum.STOP
import com.easefun.polyv.livecommon.module.modules.player.live.enums.PLVLiveStateEnum.UNSTART
import com.easefun.polyv.livecommon.module.modules.player.live.enums.PLVLiveStateEnum.WAITING
import com.easefun.polyv.livecommon.module.modules.player.playback.model.datasource.database.entity.PLVPlaybackCacheVideoVO
import com.easefun.polyv.livecommon.module.modules.player.playback.model.enums.PLVPlaybackCacheDownloadStatusEnum
import com.easefun.polyv.livecommon.module.modules.player.playback.prsenter.PLVPlaybackCacheVideoViewModel
import com.easefun.polyv.livecommon.module.utils.imageloader.PLVImageLoader
import com.easefun.polyv.livecommon.module.utils.layout.PLVFrameLayout
import com.easefun.polyv.livecommon.ui.widget.PLVWaveLoadingView
import com.easefun.polyv.livecommon.ui.widget.menudrawer.Position
import com.easefun.polyv.livecommon.ui.widget.roundview.PLVRoundImageView
import com.easefun.polyv.livecommon.ui.widget.webview.PLVSafeWebView
import com.easefun.polyv.livecommon.ui.widget.webview.PLVWebViewContentUtils
import com.easefun.polyv.livecommon.ui.widget.webview.PLVWebViewHelper
import com.easefun.polyv.livewatch.R
import com.easefun.polyv.livewatch.R.color
import com.easefun.polyv.livewatch.R.drawable
import com.easefun.polyv.livewatch.R.string
import com.easefun.polyv.livewatch.scenes.showPopupMenu
import com.plv.foundationsdk.component.di.PLVDependManager.onScope
import com.plv.foundationsdk.utils.PLVAppUtils
import com.plv.foundationsdk.utils.PLVSugarUtil
import com.plv.livescenes.model.PLVLiveClassDetailVO
import com.plv.thirdpart.blankj.utilcode.util.ConvertUtils
import com.plv.thirdpart.blankj.utilcode.util.ScreenUtils
import com.plv.thirdpart.blankj.utilcode.util.StringUtils

/**
 * @author Hoshiiro
 */
class PLVLWInteractTopBarIntroAction @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVLWInteractTopBarAction(context, attrs, defStyleAttr) {

    private val introLayout by lazy { PLVLWInteractTopBarIntroLayout(context).apply { init(liveRoomDataManager) } }

    override fun iconResource() = R.drawable.plvlw_interact_top_bar_intro_icon

    override fun titleResource() = R.string.plv_live_intro_2

    override fun onInit(liveRoomDataManager: IPLVLiveRoomDataManager) {
        visibility = if (liveRoomDataManager.liveScene == PLVLiveScene.PORTRAIT) View.VISIBLE else View.GONE
    }

    override fun onClick(v: View?) {
        if (liveRoomDataManager == null) {
            return
        }
        introLayout.show()
    }

}

class PLVLWInteractTopBarIntroLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVFrameLayout(context, attrs, defStyleAttr) {

    private val interactTopBarIntroTitle by lazy { findViewById<TextView>(R.id.plvlw_interact_top_bar_intro_title) }
    private val descParentLy by lazy { findViewById<RelativeLayout>(R.id.plvlw_desc_parent_ly) }
    private val descTopLy by lazy { findViewById<ConstraintLayout>(R.id.plvlw_desc_top_ly) }
    private val liveCoverIv by lazy { findViewById<PLVRoundImageView>(R.id.plvlw_live_cover_iv) }
    private val titleTv by lazy { findViewById<TextView>(R.id.plvlw_title_tv) }
    private val titleLy by lazy { findViewById<LinearLayout>(R.id.plvlw_title_ly) }
    private val statusTv by lazy { findViewById<TextView>(R.id.plvlw_status_tv) }
    private val statusWv by lazy { findViewById<PLVWaveLoadingView>(R.id.plvlw_status_wv) }
    private val startTimeTv by lazy { findViewById<TextView>(R.id.plvlw_start_time_tv) }
    private val splitView by lazy { findViewById<View>(R.id.plvlw_split_view) }
    private val publisherTv by lazy { findViewById<TextView>(R.id.plvlw_publisher_tv) }
    private val viewerCountTv by lazy { findViewById<TextView>(R.id.plvlw_viewer_count_tv) }

    // 直播介绍webView
    private var descWebView: PLVSafeWebView? = null
    private var currentLiveState: PLVLiveStateEnum? = null
    private var isCachedPlaybackVideo = false
    private var classDetailVO: PLVLiveClassDetailVO? = null

    private val STATUS_COLOR_MAP = PLVSugarUtil.mapOf<PLVLiveStateEnum, Int>(
        PLVSugarUtil.pair<PLVLiveStateEnum, Int>(UNSTART, color.plvlw_function_color_green),
        PLVSugarUtil.pair<PLVLiveStateEnum, Int>(LIVE, color.plvlw_function_color_red),
        PLVSugarUtil.pair<PLVLiveStateEnum, Int>(STOP, color.plvlw_function_color_green),
        PLVSugarUtil.pair<PLVLiveStateEnum, Int>(END, color.plvlw_neutral_light_black_80),
        PLVSugarUtil.pair<PLVLiveStateEnum, Int>(WAITING, color.plvlw_function_color_green),
        PLVSugarUtil.pair<PLVLiveStateEnum, Int>(PLAYBACK, color.plvlw_theme_bg_blue),
        PLVSugarUtil.pair<PLVLiveStateEnum, Int>(PLAYBACK_CACHED, color.plvlw_theme_bg_blue)
    )

    private val STATUS_BACKGROUND_MAP = PLVSugarUtil.mapOf<PLVLiveStateEnum, Int>(
        PLVSugarUtil.pair<PLVLiveStateEnum, Int>(UNSTART, drawable.plvlw_desc_bg_status_green_10),
        PLVSugarUtil.pair<PLVLiveStateEnum, Int>(LIVE, drawable.plvlw_desc_bg_status_red_10),
        PLVSugarUtil.pair<PLVLiveStateEnum, Int>(STOP, drawable.plvlw_desc_bg_status_green_10),
        PLVSugarUtil.pair<PLVLiveStateEnum, Int>(END, drawable.plvlw_desc_bg_status_black_10),
        PLVSugarUtil.pair<PLVLiveStateEnum, Int>(WAITING, drawable.plvlw_desc_bg_status_green_10),
        PLVSugarUtil.pair<PLVLiveStateEnum, Int>(PLAYBACK, drawable.plvlw_desc_bg_status_blue_10),
        PLVSugarUtil.pair<PLVLiveStateEnum, Int>(PLAYBACK_CACHED, drawable.plvlw_desc_bg_status_blue_10)
    )

    init {
        LayoutInflater.from(context).inflate(R.layout.plvlw_interact_top_bar_intro_layout, this)
    }

    override fun onInit(liveRoomDataManager: IPLVLiveRoomDataManager) {
        classDetailVO = liveRoomDataManager.classDetailVO.value?.data
        // 设置直播标题
        titleTv.text = classDetailVO?.data?.name
        // 设置主持人名称
        val publisher = classDetailVO?.data?.publisher
        publisherTv.text = if (publisher.isNullOrEmpty()) PLVAppUtils.getString(R.string.plv_live_publisher_default) else publisher
        // 设置直播图标
        PLVImageLoader.getInstance().loadImage(classDetailVO?.data?.coverImage, liveCoverIv)
        // 设置直播开始时间
        val liveStartTime =
            if (classDetailVO?.data?.startTime.isNullOrEmpty()) "- -" else classDetailVO?.data?.startTime
        startTimeTv.text = liveStartTime
        // 设置直播状态
        updateStatusViewWithClassDetail()
        // 设置介绍内容
        setDescContent()
        // 数据监听
        observe()
    }

    fun show() {
        if (ScreenUtils.isPortrait()) {
            getChildAt(0).setBackgroundResource(R.drawable.plvlw_common_popup_background_port)
            context.showPopupMenu(this, Position.BOTTOM, ConvertUtils.dp2px(513F))
        } else {
            getChildAt(0).setBackgroundResource(R.drawable.plvlw_common_popup_background_land)
            context.showPopupMenu(this, Position.END, ConvertUtils.dp2px(375F))
        }
    }

    // <editor-fold defaultstate="collapsed" desc="直播介绍内容 - 数据处理，webView加载">
    private fun setDescContent() {
        for (channelMenusBean in classDetailVO?.data?.channelMenus ?: emptyList()) {
            if (PLVLiveClassDetailVO.MENUTYPE_DESC == channelMenusBean.menuType) {
                acceptIntroMsg(channelMenusBean.content)
                break
            }
        }
    }

    private fun acceptIntroMsg(content: String?) {
        if (content.isNullOrEmpty()) {
            if (descWebView?.parent != null) {
                (descWebView?.parent as ViewGroup).removeView(descWebView)
            }
            return
        }
        loadWebView(PLVWebViewContentUtils.toWebViewContent(content, "#313131"))
    }

    private fun loadWebView(content: String?) {
        if (descWebView == null) {
            descWebView = PLVSafeWebView(context)
            descWebView?.clearFocus()
            descWebView?.isFocusable = false
            descWebView?.setFocusableInTouchMode(false)
            descWebView?.setBackgroundColor(Color.TRANSPARENT)
            descWebView?.isHorizontalScrollBarEnabled = false
            descWebView?.isVerticalScrollBarEnabled = false
            val rlp = RelativeLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            rlp.addRule(RelativeLayout.BELOW, R.id.plvlw_desc_top_ly)
            rlp.topMargin = ConvertUtils.dp2px(6f)
            rlp.bottomMargin = ConvertUtils.dp2px(6f)
            descWebView?.layoutParams = rlp
            descParentLy.addView(descWebView)
            PLVWebViewHelper.initWebView(context, descWebView)
            descWebView?.loadDataWithBaseURL(null, content!!, "text/html; charset=UTF-8", null, null)
        } else {
            if (descWebView?.parent != null) {
                (descWebView?.parent as ViewGroup).removeView(descWebView)
            }
            descParentLy.addView(descWebView)
            descWebView?.loadDataWithBaseURL(null, content!!, "text/html; charset=UTF-8", null, null)
        }
    }
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="数据监听">
    private fun observe() {
        if (context == null) return
        onScope(context!!).get(PLVPlaybackCacheVideoViewModel::class.java)
            .playbackCacheUpdateLiveData
            .observe(context as LifecycleOwner, Observer<PLVPlaybackCacheVideoVO> {
                if (it == null) {
                    return@Observer
                }
                isCachedPlaybackVideo = it.downloadStatusEnum == PLVPlaybackCacheDownloadStatusEnum.DOWNLOADED
                updateStatusInner(currentLiveState)
            })
        liveRoomDataManager.liveModuleData.viewerCountData.observe(context as LifecycleOwner, Observer {
            val likesString = StringUtils.toKString(it ?: 0)
            viewerCountTv.text = resources.getString(string.plvlw_live_room_watch_count, likesString)
        })
        liveRoomDataManager.liveModuleData.playerState.observe(
            context as LifecycleOwner,
            Observer<PLVLiveStateEnum?> { liveStateEnum ->
                if (liveStateEnum == null) {
                    return@Observer
                }
                updateStatusInner(liveStateEnum)
            })
    }
    // </editor-fold>

    private fun updateStatusViewWithClassDetail() {
        if (classDetailVO?.data != null) {
            updateStatusInner(PLVLiveStateEnum.parse(classDetailVO?.data?.watchStatus ?: ""))
        }
    }

    private fun updateStatusInner(stateEnum: PLVLiveStateEnum?) {
        if (currentLiveState == null) {
            //记录第一次请求直播间的状态信息
            currentLiveState = stateEnum
        } else {
            //当前获取值直播流状态
            //当直播流状态为END 且 当前状态为 WAIT 或 UNSTART 保持当前状态不变，其余皆更新为直播流状态
            if ((currentLiveState !== WAITING
                        && currentLiveState !== UNSTART)
                || stateEnum !== END
            ) {
                currentLiveState = stateEnum
            }
        }
        if (statusTv == null) {
            return
        }
        val showStatus: PLVLiveStateEnum? = if (isCachedPlaybackVideo) {
            PLAYBACK_CACHED
        } else {
            currentLiveState
        }
        if (showStatus == null) {
            return
        }
        val colorResId = PLVSugarUtil.getOrDefault<Int>(STATUS_COLOR_MAP[showStatus], color.plvlw_function_color_red)
        val backgroundResId = PLVSugarUtil.getOrDefault<Int>(STATUS_BACKGROUND_MAP[showStatus], drawable.plvlw_desc_bg_status_red_10)
        val text = PLVSugarUtil.getOrDefault(showStatus.description, showStatus.status)
        statusTv.text = text
        statusTv.setTextColor(resources.getColor(colorResId))
        statusTv.visibility = View.VISIBLE
        (statusTv.parent as? ViewGroup)?.setBackgroundResource(backgroundResId)
        if (LIVE == showStatus) {
            statusWv.visibility = View.VISIBLE
            statusWv.setColor(resources.getColor(R.color.plvlw_function_color_red))
        } else if (PLAYBACK == showStatus || PLAYBACK_CACHED == showStatus) {
            statusWv.visibility = View.VISIBLE
            statusWv.setColor(resources.getColor(R.color.plvlw_theme_bg_blue))
        } else {
            statusWv.visibility = View.GONE
        }
    }

}