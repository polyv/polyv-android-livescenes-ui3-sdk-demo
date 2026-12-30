package com.easefun.polyv.livewatch.scenes

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.text.TextUtils
import android.view.MotionEvent
import android.view.View
import com.easefun.polyv.livecommon.module.config.PLVLiveChannelConfigFiller
import com.easefun.polyv.livecommon.module.config.PLVLiveScene
import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager
import com.easefun.polyv.livecommon.module.data.PLVLiveRoomDataManager
import com.easefun.polyv.livecommon.module.modules.di.PLVCommonModule
import com.easefun.polyv.livecommon.module.modules.player.floating.PLVFloatingPlayerManager
import com.easefun.polyv.livecommon.module.modules.player.playback.model.datasource.database.config.PLVPlaybackCacheConfig
import com.easefun.polyv.livecommon.module.modules.player.playback.prsenter.config.PLVPlaybackCacheVideoConfig
import com.easefun.polyv.livecommon.module.utils.PLVLanguageUtil
import com.easefun.polyv.livecommon.module.utils.result.PLVLaunchResult
import com.easefun.polyv.livecommon.ui.window.PLVBaseActivity
import com.easefun.polyv.livewatch.R
import com.easefun.polyv.livewatch.modules.player.floating.PLVLWFloatingWindowModule
import com.plv.foundationsdk.PLVChannelKey
import com.plv.foundationsdk.component.di.PLVDependManager.onScope
import com.plv.foundationsdk.log.PLVCommonLog
import com.plv.foundationsdk.utils.PLVAppUtils
import com.plv.foundationsdk.utils.PLVSugarUtil
import com.plv.livescenes.config.PLVLiveChannelType
import com.plv.livescenes.linkmic.manager.PLVLinkMicConfig
import com.plv.livescenes.playback.video.PLVPlaybackListType
import com.plv.socket.user.PLVSocketUserConstant
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import java.io.File

/**
 * 观看场景下定义的 横屏模版&竖屏模版的直播模式、回放模式 的 共用界面。
 * 直播支持的功能有：播放器、页面菜单(横屏模版独有)、悬浮PPT(三分屏频道独有)、聊天室、互动应用。
 * 回放支持的功能有：播放器、页面菜单(横屏模版独有)、悬浮PPT(三分屏频道独有)。
 */
class PLVLWWatchActivity : PLVBaseActivity() {
    val watchLayout by lazy { findViewById<PLVLWWatchLayout>(R.id.plvlw_watch_layout) }

    internal val coroutineScope = CoroutineScope(
        Dispatchers.Main +
                SupervisorJob() +
                CoroutineExceptionHandler { _, throwable -> PLVCommonLog.exception(throwable) }
    )

    // <editor-folder defaultstate="collapsed" desc="生命周期">
    override fun attachBaseContext(newBase: Context?) {
        super.attachBaseContext(PLVLanguageUtil.attachLanguageActivity(newBase, this))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injectDependency()
        setContentView(R.layout.plvlw_watch_activity)
        watchLayout.init(initParams())
    }

    override fun onResume() {
        super.onResume()
        watchLayout.onResume()
    }

    override fun onStop() {
        super.onStop()
        watchLayout.onStop()
    }

    override fun onBackPressed() {
        if (watchLayout.onBackPressed()) {
            return
        }
        super.onBackPressed()
    }

    override fun onDestroy() {
        super.onDestroy()
        watchLayout.destroy()
        coroutineScope.cancel("LiveWatchActivity onDestroy")
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(PLVLanguageUtil.setToConfiguration(newConfig, this))
    }

    override fun onTouchEvent(event: MotionEvent?): Boolean {
        watchLayout.onSuperTouchEvent(event)
        return super.onTouchEvent(event)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        watchLayout.onActivityResult(requestCode, resultCode, data)
    }

    override fun enableRotationObserver(): Boolean {
        return true
    }

    override fun <T : View> findViewById(id: Int): T {
        return super.findViewById(id) ?: watchLayout.findViewById(id)
    }
    // </editor-folder>

    // <editor-fold defaultstate="collapsed" desc="初始化 - 依赖注入">
    private fun injectDependency() {
        onScope(this)
            .addModule(PLVCommonModule.instance)
            .addModule(PLVLWFloatingWindowModule.instance)
    }
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="初始化 - 页面参数">
    private fun initParams(): IPLVLiveRoomDataManager {
        // 获取输入数据
        val intent = intent
        val isLive = intent.getBooleanExtra(EXTRA_IS_LIVE, true)
        val channelType = intent.getSerializableExtra(EXTRA_CHANNEL_TYPE) as PLVLiveChannelType?
        val channelId = intent.getStringExtra(EXTRA_CHANNEL_ID)
        val viewerId = intent.getStringExtra(EXTRA_VIEWER_ID)
        val viewerName = intent.getStringExtra(EXTRA_VIEWER_NAME)
        val viewerAvatar = intent.getStringExtra(EXTRA_VIEWER_AVATAR)
        val vid = PLVSugarUtil.firstNotEmpty(
            intent.getStringExtra(EXTRA_VID),
            intent.getStringExtra(EXTRA_TEMP_STORE_FILE_ID)
        )
        val videoListType = intent.getSerializableExtra(EXTRA_VIDEO_LIST_TYPE) as PLVPlaybackListType?
        val materialLibraryEnabled = intent.getBooleanExtra(EXTRA_MATERIAL_LIBRARY_ENABLED, false)

        // 设置Config数据
        PLVLiveChannelConfigFiller.setIsLive(isLive)
        PLVLiveChannelConfigFiller.setChannelType(channelType)
        PLVLiveChannelConfigFiller.setupUser(
            viewerId, viewerName, viewerAvatar,
            if (PLVLinkMicConfig.getInstance(channelId).liveChannelTypeNew == PLVLiveChannelType.PPT) PLVSocketUserConstant.USERTYPE_SLICE else PLVSocketUserConstant.USERTYPE_STUDENT
        )
        PLVLiveChannelConfigFiller.setupChannelKey(PLVChannelKey.create(channelId))
        PLVFloatingPlayerManager.getInstance().saveIntent(intent)
        // 根据不同模式，设置对应参数
        if (isLive) {
            PLVFloatingPlayerManager.getInstance().setTag(channelId + "_live")
        } else { // 回放模式
            PLVLiveChannelConfigFiller.setupVid(vid ?: "")
            PLVLiveChannelConfigFiller.setupVideoListType(videoListType ?: PLVPlaybackListType.PLAYBACK)
            PLVLiveChannelConfigFiller.setMaterialLibraryEnabled(materialLibraryEnabled)
            PLVFloatingPlayerManager.getInstance().setTag(channelId + "_" + (vid ?: "playback"))
        }
        initPlaybackParam(vid, channelId, viewerId, viewerName, viewerAvatar, channelType, videoListType)

        val liveRoomDataManager = PLVLiveRoomDataManager(PLVLiveChannelConfigFiller.generateNewChannelConfig(), this)
        val templateType = intent.getSerializableExtra(EXTRA_TEMPLATE_TYPE) as PLVLiveScene?
        liveRoomDataManager.liveScene = templateType
        return liveRoomDataManager
    }

    private fun initPlaybackParam(
        vid: String?,
        channelId: String?,
        viewerId: String?,
        viewerName: String?,
        viewerAvatar: String?,
        channelType: PLVLiveChannelType?,
        playbackListType: PLVPlaybackListType?
    ) {
        onScope(this).get(PLVPlaybackCacheConfig::class.java)
            .setApplicationContext(applicationContext)
            .setDatabaseNameByViewerId(viewerId)
            .setDownloadRootDirectory(File(PLVPlaybackCacheConfig.defaultPlaybackCacheDownloadDirectory(this)))
        onScope(this).get(PLVPlaybackCacheVideoConfig::class.java)
            .setVid(vid)
            .setVideoPoolIdByVid(vid)
            .setChannelId(channelId)
            .setViewerId(viewerId)
            .setViewerName(viewerName)
            .setViewerAvatar(viewerAvatar)
            .setChannelType(channelType)
            .setPlaybackListType(playbackListType)
    }
    // </editor-fold>

    companion object {
        const val EXTRA_TEMPLATE_TYPE = "templateType"
        const val EXTRA_CHANNEL_ID = "channelId" // 频道号
        const val EXTRA_VIEWER_ID = "viewerId" // 观看者Id
        const val EXTRA_VIEWER_NAME = "viewerName" // 观看者昵称
        const val EXTRA_VIEWER_AVATAR = "viewerAvatar" //观看者头像地址
        const val EXTRA_VID = "vid" //回放视频Id
        const val EXTRA_TEMP_STORE_FILE_ID = "temp_store_file_id" //暂存视频id
        const val EXTRA_VIDEO_LIST_TYPE = "video_list_type" //回放列表类型
        const val EXTRA_MATERIAL_LIBRARY_ENABLED = "material_library_enabled" //素材库回放
        const val EXTRA_IS_LIVE = "is_live" //是否是直播
        const val EXTRA_CHANNEL_TYPE = "channel_type" //频道类型

        /**
         * 启动直播页
         *
         * @param templateType 模版类型
         * @param activity    上下文Activity
         * @param channelId   频道号
         * @param channelType 频道类型
         * @param viewerId    观众ID
         * @param viewerName  观众昵称
         * @param langType    观看页语言
         * @return PLVLaunchResult.isSuccess=true表示启动成功，PLVLaunchResult.isSuccess=false表示启动失败
         */
        @JvmStatic fun launchLive(
            templateType: PLVLiveScene,
            activity: Activity,
            channelId: String,
            channelType: PLVLiveChannelType,
            viewerId: String,
            viewerName: String,
            viewerAvatar: String,
            langType: String?
        ): PLVLaunchResult {
            if (TextUtils.isEmpty(channelId)) {
                return PLVLaunchResult.error(PLVAppUtils.getString(R.string.plvlw_login_live_error_channel_id_is_empty))
            }
            if (TextUtils.isEmpty(viewerId)) {
                return PLVLaunchResult.error(PLVAppUtils.getString(R.string.plvlw_login_live_error_viewer_id_is_empty))
            }
            if (TextUtils.isEmpty(viewerName)) {
                return PLVLaunchResult.error(PLVAppUtils.getString(R.string.plvlw_login_live_error_viewer_name_is_empty))
            }
            PLVLanguageUtil.checkOverrideLanguage(channelId, langType)
            val intent = Intent(activity, PLVLWWatchActivity::class.java)
            intent.putExtra(EXTRA_TEMPLATE_TYPE, templateType)
            intent.putExtra(EXTRA_CHANNEL_ID, channelId)
            intent.putExtra(EXTRA_CHANNEL_TYPE, channelType)
            intent.putExtra(EXTRA_VIEWER_ID, viewerId)
            intent.putExtra(EXTRA_VIEWER_NAME, viewerName)
            intent.putExtra(EXTRA_VIEWER_AVATAR, viewerAvatar)
            intent.putExtra(EXTRA_IS_LIVE, true)
            activity.startActivity(intent)
            return PLVLaunchResult.success()
        }

        /**
         * 启动回放页面
         * 如果没有输入vid的情况下会加载该频道的往期视频列表，如果输入vid的话就直接播放相应vid的视频，
         * 这样的话就不会加载往期视频列表
         *
         * @param templateType  模版类型
         * @param activity      上下文Activity
         * @param channelId     频道号
         * @param channelType   频道类型
         * @param vid           视频ID
         * @param viewerId      观众ID
         * @param viewerName    观众昵称
         * @param videoListType 回放视频类型 [PLVPlaybackListType]
         * @param langType      观看页语言
         * @param materialLibraryEnabled 素材库回放
         * @return PLVLaunchResult.isSuccess=true表示启动成功，PLVLaunchResult.isSuccess=false表示启动失败
         */
        @JvmStatic fun launchPlayback(
            templateType: PLVLiveScene,
            activity: Activity,
            channelId: String,
            channelType: PLVLiveChannelType,
            vid: String?,
            tempStoreFileId: String?,
            viewerId: String,
            viewerName: String,
            viewerAvatar: String,
            videoListType: PLVPlaybackListType?,
            langType: String?,
            materialLibraryEnabled: Boolean
        ): PLVLaunchResult {
            if (TextUtils.isEmpty(channelId)) {
                return PLVLaunchResult.error(PLVAppUtils.getString(R.string.plvlw_login_playback_error_channel_id_is_empty))
            }
            if (TextUtils.isEmpty(viewerId)) {
                return PLVLaunchResult.error(PLVAppUtils.getString(R.string.plvlw_login_playback_error_viewer_id_is_empty))
            }
            if (TextUtils.isEmpty(viewerName)) {
                return PLVLaunchResult.error(PLVAppUtils.getString(R.string.plvlw_login_playback_error_viewer_name_is_empty))
            }
            PLVLanguageUtil.checkOverrideLanguage(channelId, langType)
            val intent = Intent(activity, PLVLWWatchActivity::class.java)
            intent.putExtra(EXTRA_TEMPLATE_TYPE, templateType)
            intent.putExtra(EXTRA_CHANNEL_ID, channelId)
            intent.putExtra(EXTRA_CHANNEL_TYPE, channelType)
            intent.putExtra(EXTRA_VIEWER_ID, viewerId)
            intent.putExtra(EXTRA_VIEWER_NAME, viewerName)
            intent.putExtra(EXTRA_VIEWER_AVATAR, viewerAvatar)
            intent.putExtra(EXTRA_VID, vid)
            intent.putExtra(EXTRA_TEMP_STORE_FILE_ID, tempStoreFileId)
            intent.putExtra(EXTRA_VIDEO_LIST_TYPE, videoListType)
            intent.putExtra(EXTRA_MATERIAL_LIBRARY_ENABLED, materialLibraryEnabled)
            intent.putExtra(EXTRA_IS_LIVE, false)
            activity.startActivity(intent)
            return PLVLaunchResult.success()
        }
    }
}

@get:JvmSynthetic
internal val Context.coroutineScope: CoroutineScope
    get() = (this as PLVLWWatchActivity).coroutineScope