package com.easefun.polyv.livewatch.modules.player.controller;

import android.view.View;

import com.easefun.polyv.businesssdk.api.common.meidacontrol.IPolyvMediaController;
import com.easefun.polyv.livecommon.module.modules.player.playback.contract.IPLVPlaybackPlayerContract;
import com.easefun.polyv.livecommon.module.utils.layout.IPLVBaseLayout;
import com.easefun.polyv.livescenes.playback.video.PolyvPlaybackVideoView;
import com.easefun.polyv.livewatch.modules.player.danmu.PLVLWDanmuWrapper;

/**
 * 回放播放器控制栏接口，继承于回放播放器所需设置的 IPolyvMediaController 接口
 * 定义了：
 * 1、外部直接调用的方法
 * 2、需要外部响应的事件监听器
 */
public interface IPLVLWPlaybackMediaController extends IPolyvMediaController<PolyvPlaybackVideoView>, IPLVBaseLayout {
    // <editor-fold defaultstate="collapsed" desc="1、外部直接调用的方法 - 定义 控制栏布局中 外部可以直接调用的方法">

    /**
     * 设置mvp模式中的回放播放器presenter
     *
     * @param playerPresenter 回放播放器presenter
     */
    void setPlaybackPlayerPresenter(IPLVPlaybackPlayerContract.IPlaybackPlayerPresenter playerPresenter);

    /**
     * 配置弹幕设置
     *
     * @param danmuWrapper
     */
    void setupDanmuWrapper(PLVLWDanmuWrapper danmuWrapper, View.OnClickListener settingViewOnClickListener);

    /**
     * 设置点赞是否开启/关闭
     *
     * @param isSwitchEnabled
     */
    void setOnLikesSwitchEnabled(boolean isSwitchEnabled);

    /**
     * 设置服务端的PPT开关
     *
     * @param enable true表示打开PPT，false表示关闭PPT
     */
    void setServerEnablePPT(boolean enable);

    /**
     * 设置view交互事件监听器
     *
     * @param onViewActionListener 监听器
     */
    void setOnViewActionListener(OnViewActionListener onViewActionListener);

    /**
     * 播放或暂停
     */
    void playOrPause();

    /**
     * 点击关闭悬浮窗
     */
    void updateOnClickCloseFloatingView();

    /**
     * 当是满屏样式时，更新布局
     */
    void updateWhenIsFullScreenStyle(boolean isFullScreenStyle);

    /**
     * 当是PPT模式时，更新布局
     */
    void updateWhenIsPPTMode(boolean isPPTMode);

    /**
     * 设置聊天回放是否可用
     */
    void setChatPlaybackEnabled(boolean isChatPlaybackEnabled, boolean isLiveType);

    /**
     * 设置聊天tab是否显示
     *
     * @param isDisplayEnabled 聊天tab是否显示
     */
    void setChatIsDisplayEnabled(boolean isDisplayEnabled);

    /**
     * 更新聊天室房间状态
     * @param isCloseRoomStatus 是否关闭房间状态
     * @param isFocusModeStatus 是否专注模式状态
     */
    void notifyChatroomStatusChanged(boolean isCloseRoomStatus, boolean isFocusModeStatus);

    /**
     * 更新观看热度
     *
     * @param viewerCount 热度数
     */
    void updateViewerCount(long viewerCount);

    /**
     * 更新在线观看人数
     * @param onlineCount 观看人数
     */
    void updateViewerOnlineCount(int onlineCount);
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="2、需要外部响应的事件监听器 - 定义 控制栏布局中UI控件 触发的交互事件的回调方法">

    /**
     * view交互事件监听器
     */
    interface OnViewActionListener {
        /**
         * 打开发送信息输入框动作
         */
        void onStartSendMessageAction();

        /**
         * 点击显示或隐藏sub布局。如PPT或连麦
         *
         * @param toShow true：显示，false：隐藏
         */
        void onClickShowOrHideSubTab(boolean toShow);

        /**
         * 发送点赞
         */
        void onSendLikesAction();

        /**
         * 小窗点击事件
         */
        void onClickFloating();
    }
    // </editor-fold>
}
