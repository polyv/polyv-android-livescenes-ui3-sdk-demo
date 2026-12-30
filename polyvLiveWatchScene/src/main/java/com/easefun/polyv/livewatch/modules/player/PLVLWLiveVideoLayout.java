package com.easefun.polyv.livewatch.modules.player;

import static com.plv.foundationsdk.utils.PLVAppUtils.postToMainThread;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.arch.lifecycle.LifecycleOwner;
import android.arch.lifecycle.Observer;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.os.CountDownTimer;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentTransaction;
import android.support.v7.app.AppCompatActivity;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.Pair;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.easefun.polyv.businesssdk.api.auxiliary.PolyvAuxiliaryVideoview;
import com.easefun.polyv.businesssdk.api.common.player.PolyvBaseVideoView;
import com.easefun.polyv.businesssdk.api.common.player.PolyvPlayError;
import com.easefun.polyv.businesssdk.api.common.ppt.IPolyvPPTView;
import com.easefun.polyv.businesssdk.model.video.PolyvDefinitionVO;
import com.easefun.polyv.businesssdk.model.video.PolyvMediaPlayMode;
import com.easefun.polyv.livecommon.module.config.PLVLiveScene;
import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager;
import com.easefun.polyv.livecommon.module.data.PLVStatefulData;
import com.easefun.polyv.livecommon.module.modules.chatroom.presenter.PLVChatroomPresenter;
import com.easefun.polyv.livecommon.module.modules.marquee.IPLVMarqueeView;
import com.easefun.polyv.livecommon.module.modules.player.PLVPlayErrorMessageUtils;
import com.easefun.polyv.livecommon.module.modules.player.PLVPlayerState;
import com.easefun.polyv.livecommon.module.modules.player.floating.PLVFloatingPlayerManager;
import com.easefun.polyv.livecommon.module.modules.player.live.contract.IPLVLivePlayerContract;
import com.easefun.polyv.livecommon.module.modules.player.live.presenter.PLVLivePlayerPresenter;
import com.easefun.polyv.livecommon.module.modules.player.live.view.PLVAbsLivePlayerView;
import com.easefun.polyv.livecommon.module.modules.player.playback.contract.IPLVPlaybackPlayerContract;
import com.easefun.polyv.livecommon.module.modules.player.playback.prsenter.data.PLVPlayInfoVO;
import com.easefun.polyv.livecommon.module.modules.watermark.IPLVWatermarkView;
import com.easefun.polyv.livecommon.module.utils.PLVScreenshotHelper;
import com.easefun.polyv.livecommon.module.utils.PLVVideoSizeUtils;
import com.easefun.polyv.livecommon.module.utils.imageloader.PLVImageLoader;
import com.easefun.polyv.livecommon.module.utils.layout.PLVFrameLayout;
import com.easefun.polyv.livecommon.module.utils.layout.PLVLayoutHost;
import com.easefun.polyv.livecommon.module.utils.listener.IPLVOnDataChangedListener;
import com.easefun.polyv.livecommon.module.utils.rotaion.PLVOrientationManager;
import com.easefun.polyv.livecommon.ui.widget.PLVPlaceHolderView;
import com.easefun.polyv.livecommon.ui.widget.PLVPlayerLogoView;
import com.easefun.polyv.livecommon.ui.widget.PLVSwitchViewAnchorLayout;
import com.easefun.polyv.livecommon.ui.widget.PLVVisibilityLinearLayout;
import com.easefun.polyv.livescenes.model.PolyvLiveClassDetailVO;
import com.easefun.polyv.livescenes.video.PolyvLiveVideoView;
import com.easefun.polyv.livescenes.video.api.IPolyvLiveListenerEvent;
import com.easefun.polyv.livewatch.R;
import com.easefun.polyv.livewatch.modules.chatroom.content.fragment.PLVLWChatMessageFilterType;
import com.easefun.polyv.livewatch.modules.player.controller.IPLVLWLiveMediaController;
import com.easefun.polyv.livewatch.modules.player.danmu.IPLVLWDanmuController;
import com.easefun.polyv.livewatch.modules.player.danmu.IPLVLWLandscapeMessageSender;
import com.easefun.polyv.livewatch.modules.player.danmu.PLVLWDanmuFragment;
import com.easefun.polyv.livewatch.modules.player.danmu.PLVLWDanmuSettingLayout;
import com.easefun.polyv.livewatch.modules.player.danmu.PLVLWDanmuWrapper;
import com.easefun.polyv.livewatch.modules.player.danmu.PLVLWLandscapeMessageSendPanel;
import com.easefun.polyv.livewatch.modules.player.floating.PLVLWFloatingWindow;
import com.easefun.polyv.livewatch.modules.player.widget.PLVLWLightTipsView;
import com.easefun.polyv.livewatch.modules.player.widget.PLVLWLiveAudioModeView;
import com.easefun.polyv.livewatch.modules.player.widget.PLVLWNetworkTipsView;
import com.easefun.polyv.livewatch.modules.player.widget.PLVLWVideoLoadingLayout;
import com.easefun.polyv.livewatch.modules.player.widget.PLVLWVolumeTipsView;
import com.easefun.polyv.livewatch.modules.ppt.IPLVLWPPTView;
import com.easefun.polyv.livewatch.modules.ppt.enums.PLVLWMarkToolEnums;
import com.easefun.polyv.livewatch.modules.ppt.widget.PLVLWMarkToolControllerLayout;
import com.easefun.polyv.livewatch.modules.ppt.widget.PLVLWPPTInputWidget;
import com.plv.business.api.common.player.PLVPlayerConstant;
import com.plv.business.api.common.ppt.IPLVPPTWebViewListener;
import com.plv.foundationsdk.component.di.PLVDependManager;
import com.plv.foundationsdk.log.PLVCommonLog;
import com.plv.foundationsdk.log.elog.PLVELogsService;
import com.plv.foundationsdk.utils.PLVAppUtils;
import com.plv.foundationsdk.utils.PLVScreenUtils;
import com.plv.linkmic.PLVLinkMicConstant;
import com.plv.livescenes.access.PLVChannelFeature;
import com.plv.livescenes.access.PLVChannelFeatureManager;
import com.plv.livescenes.document.model.PLVPPTPaintStatus;
import com.plv.livescenes.document.model.PLVPPTStatus;
import com.plv.livescenes.linkmic.manager.PLVLinkMicConfig;
import com.plv.livescenes.log.player.PLVPlayerElog;
import com.plv.socket.event.chat.PLVChatQuoteVO;
import com.plv.thirdpart.blankj.utilcode.util.ScreenUtils;
import com.plv.thirdpart.blankj.utilcode.util.StringUtils;
import com.plv.thirdpart.blankj.utilcode.util.TimeUtils;
import com.plv.thirdpart.blankj.utilcode.util.ToastUtils;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * 直播观看场景下的直播播放器布局，实现 IPLVLWVideoLayout 接口
 */
public class PLVLWLiveVideoLayout extends PLVFrameLayout implements IPLVLWVideoLayout {
    // <editor-fold defaultstate="collapsed" desc="变量">
    private static final String TAG = "PLVLWLiveVideoLayout";
    private static final float RATIO_WH = 16f / 9;//播放器竖屏宽高使用16:9比例
    private static final String DEFAULT_COVER_IMAGE = "https://s1.videocc.net/default-img/channel/default-splash.png";

    //是否允许播放片头广告
    private boolean isAllowOpenAdhead = true;
    //播放器SwitchView，支持和外部View切换位置
    private PLVSwitchViewAnchorLayout playerSwitchAnchor;
    private FrameLayout flLivePlayerSwitchView;
    private View playerView;
    private FrameLayout livePlayerRtcMixStreamVideoContainer;
    //主播放器渲染视图view
    private PolyvLiveVideoView videoView;
    //子播放器渲染视图view
    private PolyvAuxiliaryVideoview subVideoView;

    private TextView tvCountDown;
    private LinearLayout llAuxiliaryCountDown;

    private PLVLWMarkToolControllerLayout liveMarkToolControllerLayout;

    //音频模式view
    private PLVLWLiveAudioModeView audioModeView;
    // Logo
    private PLVPlayerLogoView logoView;
    //主播放器控制栏
    private IPLVLWLiveMediaController mediaController;
    //封面图
    private ImageView coverImageView;

    //播放器缓冲显示的view
    private PLVLWVideoLoadingLayout loadingView;
    //当前没有直播显示的view
    private PLVPlaceHolderView noStreamView;
    //播放失败/加载缓慢的占位View
    private PLVPlaceHolderView playErrorView;
    //直播停止时显示的view
    private PLVVisibilityLinearLayout stopStreamView;
    // 网络较差时提示view
    private PLVLWNetworkTipsView networkTipsView;

    //tips view
    private PLVLWLightTipsView lightTipsView;
    private PLVLWVolumeTipsView volumeTipsView;

    //弹幕
    private IPLVLWDanmuController danmuController;
    //弹幕包装器
    private PLVLWDanmuWrapper danmuWrapper;
    //弹幕设置layout
    private PLVLWDanmuSettingLayout danmuSettingLayout;
    //信息发送输入框弹窗
    private IPLVLWLandscapeMessageSender landscapeMessageSender;

    //跑马灯
    private IPLVMarqueeView marqueeView = null;
    private IPLVWatermarkView watermarkView = null;

    //截图，用于刷新直播的时候防止黑屏
    private ImageView screenshotIV;

    //播放控制按钮
    private ImageView playCenterView;

    //倒计时
    private TextView timeCountDownTv;
    private TextView livePlayerFloatingPlayingPlaceholderTv;
    //开始时间倒计时器
    private CountDownTimer startTimeCountDown;
    //直播开始时间
    private String liveStartTime;

    //横屏时为连麦预留的右偏移量
    private int landscapeMarginRightForLinkMicLayout;
    //是否加入了RTC
    private boolean isJoinRTC;
    //是否加入了连麦
    private boolean isJoinLinkMic;
    // 是否无延迟观看
    private boolean isLowLatency;
    //ppt或连麦在点击右下角的显示按钮后的显示状态，默认ppt或者连麦是显示的
    private boolean isClickShowSubTab = true;
    private boolean isShowLandscapeRTCLayout = false;
    private boolean isLandscape;
    //是否满屏样式，当竖屏模版且视频高>宽，即为满屏样式
    private boolean isFullScreenStyle;
    private boolean isLinkMicLayoutVisible;
    private boolean isTeacherInMainScreen = false;
    private int isPlaceHolderViewInMainScreen = 0;
    //内容层的播放器位置
    private int[] playerLocation;

    private boolean isOnlyAudio = false;
    private String coverImage = DEFAULT_COVER_IMAGE;

    private boolean isInPaintMode;
    private boolean isPPTMode;
    private PLVLWChatMessageFilterType chatMessageFilterType;

    //播放器presenter
    private IPLVLivePlayerContract.ILivePlayerPresenter livePlayerPresenter;
    private PLVLWFloatingWindow floatingWindow;

    // 漂浮窗内的pptView
    private IPLVLWPPTView floatPPTView;

    //Listener
    private OnViewActionListener onViewActionListener;
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="构造器">
    public PLVLWLiveVideoLayout(@NonNull Context context) {
        this(context, null);
    }

    public PLVLWLiveVideoLayout(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public PLVLWLiveVideoLayout(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView();
    }
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="初始化view">
    private void initView() {
        setVisibility(View.INVISIBLE);
        LayoutInflater.from(getContext()).inflate(R.layout.plvlw_live_player_layout, this);
        playerSwitchAnchor = findViewById(R.id.plvlw_player_switch_layout_anchor);
        flLivePlayerSwitchView = findViewById(R.id.plvlw_player_switch_layout_parent);
        videoView = findViewById(R.id.plvlw_live_video_view);
        playerView = videoView.findViewById(PolyvBaseVideoView.IJK_VIDEO_ID);
        livePlayerRtcMixStreamVideoContainer = findViewById(R.id.plvlw_live_player_rtc_mix_stream_video_container);
        subVideoView = findViewById(R.id.plvlw_sub_video_view);
        tvCountDown = findViewById(R.id.plvlw_auxiliary_tv_count_down);
        llAuxiliaryCountDown = findViewById(R.id.plvlw_auxiliary_controller_ll_tips);
        llAuxiliaryCountDown.setVisibility(GONE);
        audioModeView = findViewById(R.id.plvlw_audio_mode_ly);
        logoView = findViewById(R.id.plvlw_live_logo_view);
        loadingView = findViewById(R.id.plvlw_video_loading_view);
        noStreamView = findViewById(R.id.plvlw_no_stream_ly);
        playErrorView = findViewById(R.id.plvlw_play_error_ly);
        stopStreamView = findViewById(R.id.plvlw_stop_stream_ly);
        lightTipsView = findViewById(R.id.plvlw_light_view);
        volumeTipsView = findViewById(R.id.plvlw_volume_view);
        screenshotIV = findViewById(R.id.plvlw_screenshot_iv);
        timeCountDownTv = findViewById(R.id.plvlw_time_count_down_tv);
        liveMarkToolControllerLayout = findViewById(R.id.plvlw_live_mark_tool_controller_layout);
        mediaController = findViewById(R.id.plvlw_controller_view);

        coverImageView = findViewById(R.id.plvlw_cover_image_view);
        watermarkView = findViewById(R.id.plvlw_watermark_view);
        networkTipsView = (PLVLWNetworkTipsView) findViewById(R.id.plvlw_network_tips_view);
        livePlayerFloatingPlayingPlaceholderTv = findViewById(R.id.plvlw_player_floating_playing_placeholder_tv);

        playCenterView = findViewById(R.id.plvlw_play_center);
        hidePlayCenterView();
        playCenterView.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                mediaController.changePlayPause();
            }
        });

        // 底部占位图
        PLVPlaceHolderView placeHolderView = new PLVPlaceHolderView(getContext());
        placeHolderView.setVisibility(VISIBLE);
        placeHolderView.setPlaceHolderText("");
        addView(placeHolderView, 0);

        initVideoView();
        initPlayErrorView();
        initDanmuView();
        initMarkToolControllerLayout();
        initMediaController();
        initAudioModeView();
        initLoadingView();
        initSwitchView();
        initNetworkTipsLayout();

        initFloatingPlayer();
    }

    private void initVideoView() {
        //设置noStreamView
        noStreamView.setPlaceHolderImg(R.drawable.plvlc_bg_player_no_stream);
        noStreamView.setPlaceHolderText(getResources().getString(R.string.plv_player_video_live_no_stream));
        noStreamView.setOnVisibilityListener(new PLVPlaceHolderView.OnVisibilityListener() {
            @Override
            public void onVisibilityChanged(boolean isVisible) {
                if (isVisible) {
                    isPlaceHolderViewInMainScreen |= 1 << 1;
                } else {
                    isPlaceHolderViewInMainScreen &= ~(1 << 1);
                }
                setupPlayerLocation();
            }
        });
        stopStreamView.setOnVisibilityListener(new PLVVisibilityLinearLayout.OnVisibilityListener() {
            @Override
            public void onVisibilityChanged(boolean isVisible) {
                if (isVisible) {
                    isPlaceHolderViewInMainScreen |= 1 << 2;
                } else {
                    isPlaceHolderViewInMainScreen &= ~(1 << 2);
                }
                setupPlayerLocation();
            }
        });

        videoView.setSubVideoView(subVideoView);
        videoView.setAudioModeView(audioModeView);
        videoView.setPlayerBufferingIndicator(loadingView);
        videoView.setNoStreamIndicator(noStreamView);
        videoView.setStopStreamIndicator(stopStreamView);
        videoView.setMediaController(mediaController);
        videoView.disableScreenCAP((Activity) getContext(), PLVScreenshotHelper.DISABLE_SCREEN_CAP); // 防录屏开关，true为开启
    }

    private void initPlayErrorView() {
        playErrorView.setPlaceHolderImg(R.drawable.plv_bg_player_error_ic);
        playErrorView.setOnChangeLinesViewClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                mediaController.showMoreLayout();
            }
        });
        playErrorView.setOnRefreshViewClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                livePlayerPresenter.restartPlay();
            }
        });
        playErrorView.setOnVisibilityListener(new PLVPlaceHolderView.OnVisibilityListener() {
            @Override
            public void onVisibilityChanged(boolean isVisible) {
                if (isVisible) {
                    isPlaceHolderViewInMainScreen |= 1 << 3;
                } else {
                    isPlaceHolderViewInMainScreen &= ~(1 << 3);
                }
                setupPlayerLocation();
            }
        });
    }

    private void initDanmuView() {
        danmuController = new PLVLWDanmuFragment();
        FragmentTransaction fragmentTransaction = ((AppCompatActivity) getContext()).getSupportFragmentManager().beginTransaction();
        fragmentTransaction.add(R.id.plvlw_danmu_ly, (Fragment) danmuController, "danmuFragment").commitAllowingStateLoss();

        danmuWrapper = new PLVLWDanmuWrapper(this);
        danmuWrapper.setDanmuController(danmuController);

        landscapeMessageSender = new PLVLWLandscapeMessageSendPanel((AppCompatActivity) getContext(), this);
        landscapeMessageSender.setOnSendMessageListener(new IPLVLWLandscapeMessageSender.OnSendMessageListener() {
            @Override
            public void onSend(String message, @Nullable PLVChatQuoteVO chatQuoteVO) {
                if (onViewActionListener != null) {
                    //发送信息到聊天室
                    Pair<Boolean, Integer> result = onViewActionListener.onSendChatMessageAction(message, chatQuoteVO);
                    if (!result.first) {
                        ToastUtils.showShort(getResources().getString(R.string.plv_chat_toast_send_msg_failed) + ": " + result.second);
                    }
                }
            }

            @Nullable
            @Override
            public PLVChatQuoteVO getChatQuoteContent() {
                if (onViewActionListener == null) {
                    return null;
                }
                return onViewActionListener.getChatQuoteContent();
            }

            @Override
            public void onCloseChatQuote() {
                if (onViewActionListener != null) {
                    onViewActionListener.onCloseChatQuote();
                }
            }
        });

        danmuSettingLayout = new PLVLWDanmuSettingLayout(this);
        danmuSettingLayout.registerDanWrapper(danmuWrapper);

        mediaController.setupDanmuWrapper(danmuWrapper, new OnClickListener() {
            @Override
            public void onClick(View v) {
                danmuSettingLayout.show();
            }
        });
    }

    private void initMarkToolControllerLayout() {
        liveMarkToolControllerLayout.setOnMarkToolActionListener(new PLVLWMarkToolControllerLayout.OnMarkToolActionListener() {
            @Override
            public void onPaintModeChanged(boolean isInPaintMode) {
                PLVLWLiveVideoLayout.this.isInPaintMode = isInPaintMode;
                mediaController.notifyPaintModeStatus(isInPaintMode);
                if (onViewActionListener != null) {
                    onViewActionListener.onPaintModeChanged(isInPaintMode);
                }
                updatePlayerGesture();
            }

            @Override
            public void onChangeMarkTool(PLVLWMarkToolEnums.MarkTool newMarkTool) {
                if (onViewActionListener != null) {
                    onViewActionListener.onPaintMarkToolChanged(newMarkTool);
                }
            }

            @Override
            public void onChangeColor(PLVLWMarkToolEnums.Color newColor) {
                if (onViewActionListener != null) {
                    onViewActionListener.onPaintMarkToolColorChanged(newColor);
                }
            }

            @Override
            public void onUndo() {
                if (onViewActionListener != null) {
                    onViewActionListener.onPaintUndo();
                }
            }
        });
    }

    private void initMediaController() {
        mediaController.setOnViewActionListener(new IPLVLWLiveMediaController.OnViewActionListener() {
            @Override
            public void onStartSendMessageAction() {
                landscapeMessageSender.openMessageSender();
            }

            @Override
            public void onClickShowOrHideSubTab(boolean toShow) {
                isClickShowSubTab = toShow;
                //如果加入连麦，并且是横屏状态，则在显示和隐藏连麦布局时，播放器布局的尺寸也要变化。
                if (isJoinRTC && PLVScreenUtils.isLandscape(getContext())) {
                    if (toShow) {
                        //switch anchor
                        showLandscapeRTCLayout(true);
                    } else {
                        //switch anchor
                        showLandscapeRTCLayout(false);
                    }
                }
                if (onViewActionListener != null) {
                    onViewActionListener.onClickShowOrHideSubTab(toShow);
                }
            }

            @Override
            public void onShowBulletinAction() {
                if (onViewActionListener != null) {
                    onViewActionListener.onShowBulletinAction();
                }
            }

            @Override
            public void onShowRewardView() {
                if (onViewActionListener != null) {
                    onViewActionListener.onShowRewardAction();
                }
            }

            @Override
            public void onSendLikesAction() {
                if (onViewActionListener != null) {
                    onViewActionListener.onSendLikesAction();
                }
            }

            @Override
            public void onShow(boolean show) {
                if (onViewActionListener != null) {
                    onViewActionListener.onShowMediaController(show);
                }
            }

            @Override
            public void onPPTTurnPage(String type) {
                onViewActionListener.onPPTTurnPage(type);
            }

            @Override
            public void onChangeLowLatencyMode(boolean isLowLatency) {
                PLVLWLiveVideoLayout.this.isLowLatency = isLowLatency;
                livePlayerPresenter.startPlay(isLowLatency);
                if (isLowLatency) {
                    PLVELogsService.getInstance().addStaticsLog(PLVPlayerElog.class, PLVPlayerElog.Event.SWITCH_TO_NO_DELAY, " isLowLatency: " + isLowLatency);
                } else {
                    PLVELogsService.getInstance().addStaticsLog(PLVPlayerElog.class, PLVPlayerElog.Event.SWITCH_TO_DELAY, " isLowLatency: " + isLowLatency);
                }
                if (onViewActionListener != null) {
                    onViewActionListener.onWatchLowLatency(isLowLatency);
                }
                networkTipsView.setIsLowLatency(isLowLatency);
            }

            @Override
            public void onRtcPauseResume(boolean toPause) {
                if (onViewActionListener != null) {
                    onViewActionListener.onRtcPauseResume(toPause);
                }
            }

            @Override
            public boolean isRtcPausing() {
                if (onViewActionListener != null) {
                    return onViewActionListener.isRtcPausing();
                }
                return false;
            }

            @Override
            public void onClickFloating() {
                if (floatingWindow != null) {
                    floatingWindow.showByUser(!floatingWindow.isRequestingShowByUser(), new PLVLWFloatingWindow.Callback() {
                        @Override
                        public void run(@Nullable Runnable callback) {
                            if (callback != null) {
                                callback.run();
                                ((Activity) getContext()).finish();
                            }
                        }
                    });
                }
            }

            @Override
            public void onEnterPaintMode() {
                liveMarkToolControllerLayout.enterPaintMode();
                postToMainThread(new Runnable() {
                    @Override
                    public void run() {
                        ScreenUtils.setLandscape((Activity) getContext());
                    }
                });
            }

            @Override
            public void onShowLandscapeMemberList() {
                if (onViewActionListener != null) {
                    onViewActionListener.onShowLandscapeMemberList();
                }
            }
        });
    }

    private void initAudioModeView() {
        audioModeView.setOnChangeVideoModeListener(new PLVLWLiveAudioModeView.OnChangeVideoModeListener() {
            @Override
            public void onClickPlayVideo() {
                livePlayerPresenter.changeMediaPlayMode(PolyvMediaPlayMode.MODE_VIDEO);
            }
        });
    }

    private void initLoadingView() {
        loadingView.bindVideoView(videoView);
    }

    private void initSwitchView() {
        playerSwitchAnchor.setOnSwitchListener(new PLVSwitchViewAnchorLayout.IPLVSwitchViewAnchorLayoutListener() {
            @Override
            protected void onSwitchElsewhereBefore() {
                View childOfAnchor;
                try {
                    childOfAnchor = playerSwitchAnchor.getSwitchView();
                } catch (IllegalAccessException e) {
                    PLVCommonLog.exception(e);
                    return;
                }
                PLVCommonLog.d(TAG, "onSwitchElsewhereBefore-> childOfAnchor= " + childOfAnchor);
                //主屏幕的switch view anchor内的switch view可能是播放器，PPT，连麦item。只有当他是播放器时，
                //才处理播放器的switch逻辑
                if (childOfAnchor == flLivePlayerSwitchView) {
                    videoView.removeView(playerView);
                    videoView.removeView(livePlayerRtcMixStreamVideoContainer);
                    videoView.removeView(screenshotIV);
                    videoView.removeView(audioModeView);
                    videoView.removeView(coverImageView);
                    videoView.removeView(logoView);
                    videoView.removeView(loadingView);
                    videoView.removeView(noStreamView);
                    videoView.removeView(stopStreamView);

                    flLivePlayerSwitchView.addView(playerView);
                    flLivePlayerSwitchView.addView(livePlayerRtcMixStreamVideoContainer);
                    flLivePlayerSwitchView.addView(screenshotIV);
                    flLivePlayerSwitchView.addView(audioModeView);
                    flLivePlayerSwitchView.addView(coverImageView);
                    flLivePlayerSwitchView.addView(logoView);
                    flLivePlayerSwitchView.addView(loadingView);
                    flLivePlayerSwitchView.addView(noStreamView);
                    flLivePlayerSwitchView.addView(stopStreamView);
                }
            }

            @Override
            protected void onSwitchElsewhereAfter() {
                View childOfAnchor;
                try {
                    childOfAnchor = playerSwitchAnchor.getSwitchView();
                } catch (IllegalAccessException e) {
                    PLVCommonLog.exception(e);
                    return;
                }


                if (childOfAnchor == floatPPTView) {
                    isPPTMode = true;
                } else {
                    isPPTMode = false;
                }
                updatePlayerGesture();
                if (floatPPTView != null) {
                    floatPPTView.notifyPPTModeStatus(isPPTMode);
                }
                onTurnPageLayoutChange(isPPTMode);
                setupPlayerLocation();
            }

            @Override
            protected void onSwitchBackAfter() {
                View childOfAnchor;
                try {
                    childOfAnchor = playerSwitchAnchor.getSwitchView();
                } catch (IllegalAccessException e) {
                    PLVCommonLog.exception(e);
                    return;
                }
                PLVCommonLog.d(TAG, "onSwitchBackAfter-> childOfAnchor= " + childOfAnchor);
                //主屏幕的switch view anchor内的switch view可能是播放器，PPT，连麦item。只有当他是播放器时，
                //才处理播放器的switch逻辑
                if (childOfAnchor == flLivePlayerSwitchView) {
                    flLivePlayerSwitchView.removeAllViews();
                    videoView.addView(playerView, 0);
                    videoView.addView(livePlayerRtcMixStreamVideoContainer);
                    videoView.addView(screenshotIV);
                    videoView.addView(audioModeView);
                    videoView.addView(coverImageView);
                    videoView.addView(logoView);
                    videoView.addView(loadingView);
                    videoView.addView(noStreamView);
                    videoView.addView(stopStreamView);
                }


                if (childOfAnchor == floatPPTView) {
                    isPPTMode = true;
                } else {
                    isPPTMode = false;
                }
                updatePlayerGesture();
                if (floatPPTView != null) {
                    floatPPTView.notifyPPTModeStatus(isPPTMode);
                }
                onTurnPageLayoutChange(isPPTMode);
                setupPlayerLocation();
            }
        });
    }

    private void initNetworkTipsLayout() {
        networkTipsView.setOnClickChangeNormalLatencyListener(new PLVLWNetworkTipsView.OnClickChangeNormalLatencyListener() {
            @Override
            public void onClickChangeNormalLatency() {
                PLVLWLiveVideoLayout.this.isLowLatency = false;
                livePlayerPresenter.startPlay(false);
                if (onViewActionListener != null) {
                    onViewActionListener.onWatchLowLatency(false);
                }
            }
        });
    }

    private void initFloatingPlayer() {
        floatingWindow = PLVDependManager.onScope(getContext()).get(PLVLWFloatingWindow.class);
        floatingWindow.bindContentView(playerSwitchAnchor);

        PLVFloatingPlayerManager.getInstance().getFloatingViewShowState()
                .observe((LifecycleOwner) getContext(), new Observer<Boolean>() {
                    @Override
                    public void onChanged(@Nullable Boolean isShowingBoolean) {
                        final boolean isShowing = isShowingBoolean != null && isShowingBoolean;
                        livePlayerFloatingPlayingPlaceholderTv.setVisibility(isShowing ? View.VISIBLE : View.GONE);
                    }
                });
    }

    private void observeLinkMicStatus(IPLVLivePlayerContract.ILivePlayerPresenter presenter) {
        presenter.getData().getLinkMicState().observe((LifecycleOwner) getContext(), new Observer<Pair<Boolean, Boolean>>() {
            @Override
            public void onChanged(@Nullable Pair<Boolean /*openLinkMic*/, Boolean /*audioLinkMic*/> pair) {
                if (pair == null || pair.first == null) {
                    return;
                }
                updateWhenLinkMicOpenStatusChanged(pair.first);
            }
        });
    }

    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="对外API - 实现父类定义的common方法">
    @Override
    public String tag() {
        return "live_video";
    }

    @Override
    public void onInit(@NonNull IPLVLiveRoomDataManager liveRoomDataManager) {
        isLowLatency = PLVLinkMicConfig.getInstance(liveRoomDataManager.getConfig().getChannelId()).isLowLatencyWatchEnabled();
        floatingWindow.setLiveRoomData(liveRoomDataManager);

        initWithLiveRoomData(liveRoomDataManager);
        observeLiveRoomData();
        observeChatMessage();

        livePlayerPresenter = new PLVLivePlayerPresenter(liveRoomDataManager);
        livePlayerPresenter.registerView(livePlayerView);
        livePlayerPresenter.init();
        livePlayerPresenter.setAllowOpenAdHead(isAllowOpenAdhead);
        observeLinkMicStatus(livePlayerPresenter);

        mediaController.setLivePlayerPresenter(livePlayerPresenter);
        mediaController.init(liveRoomDataManager);

        if (danmuSettingLayout != null) {
            danmuSettingLayout.setChannelId(liveRoomDataManager.getConfig().getChannelId());
        }

        liveRoomDataManager.getLayoutHost().registerBackPressedHandler(this, PLVLayoutHost.BACK_PRIORITY_MEDIA_ORIENTATION);
    }

    @Override
    public void onRelease() {
        destroy();

        liveRoomDataManager.getLayoutHost().unregisterBackPressedHandler(this);
    }

    private void initWithLiveRoomData(IPLVLiveRoomDataManager liveRoomDataManager) {
        mediaController.setServerEnablePptTurnPage(
                PLVChannelFeatureManager.onChannel(liveRoomDataManager.getConfig().getChannelId())
                        .isFeatureSupport(PLVChannelFeature.LIVE_PPT_ENABLE_TURN_PAGE)
        );
        mediaController.setShowOnlineCount(
                PLVChannelFeatureManager.onChannel(liveRoomDataManager.getConfig().getChannelId())
                        .isFeatureSupport(PLVChannelFeature.LIVE_SHOW_VIEWER_LIST)
        );
    }

    @Override
    public void startPlay() {
        post(new Runnable() {
            @Override
            public void run() {
                livePlayerPresenter.startPlay(isLowLatency);
                if (onViewActionListener != null) {
                    onViewActionListener.onWatchLowLatency(isLowLatency);
                }
                networkTipsView.setIsLowLatency(isLowLatency);
            }
        });
    }

    @Override
    public void pause() {
        livePlayerPresenter.pause();
    }

    @Override
    public void resume() {
        livePlayerPresenter.resume();
    }

    @Override
    public void changePlayPause() {
        mediaController.changePlayPause();
    }

    @Override
    public void stop() {
        livePlayerPresenter.stop();
    }

    @Override
    public boolean isPlaying() {
        return livePlayerPresenter.isPlaying();
    }

    @Override
    public boolean isSubVideoViewShow() {
        return livePlayerPresenter.isSubVideoViewShow();
    }

    @Override
    public String getSubVideoViewHerf() {
        return livePlayerPresenter.getSubVideoViewHerf();
    }

    @Override
    public boolean isFullScreenStyle() {
        return isFullScreenStyle;
    }

    @Override
    public void setVolume(int volume) {
        livePlayerPresenter.setVolume(volume);
    }

    @Override
    public int getVolume() {
        return livePlayerPresenter.getVolume();
    }

    @Override
    public void sendDanmaku(CharSequence message) {
        danmuController.sendDanmaku(message);
    }

    @Override
    public void updateOnClickCloseFloatingView() {
        mediaController.show();
        mediaController.updateOnClickCloseFloatingView();
    }

    @Override
    public PLVSwitchViewAnchorLayout getPlayerSwitchView() {
        return playerSwitchAnchor;
    }

    @Override
    public PLVPlayerLogoView getLogoView() {
        return logoView;
    }

    @Override
    public void setChatIsDisplayEnabled(boolean isDisplayEnabled) {
        mediaController.setChatIsDisplayEnabled(isDisplayEnabled);
    }

    @Override
    public void setChatMessageFilterType(PLVLWChatMessageFilterType filterType) {
        chatMessageFilterType = filterType;
    }

    @Override
    public void setOnViewActionListener(OnViewActionListener listener) {
        this.onViewActionListener = listener;
    }

    @Override
    public void addOnPlayerStateListener(IPLVOnDataChangedListener<PLVPlayerState> listener) {
        livePlayerPresenter.getData().getPlayerState().observe((LifecycleOwner) getContext(), listener);
    }

    @Override
    public void addOnPPTShowStateListener(IPLVOnDataChangedListener<Boolean> listener) {
        livePlayerPresenter.getData().getPPTShowState().observe((LifecycleOwner) getContext(), listener);
    }

    @Override
    public boolean hideController() {
        boolean isShowing = mediaController.isShowing();
        mediaController.hide();
        return isShowing;
    }

    @Override
    public void showController() {
        mediaController.show();
    }

    @Override
    public void notifyOnReplyMessage(PLVChatQuoteVO chatQuoteVO) {
        if (ScreenUtils.isLandscape()) {
            landscapeMessageSender.openMessageSender();
        }
    }

    @Override
    public void setMarqueeView(IPLVMarqueeView marqueeView) {
        this.marqueeView = marqueeView;
    }

    @Override
    public void setFloatPPTView(IPLVLWPPTView floatPPTView) {
        this.floatPPTView = floatPPTView;
        floatPPTView.setLCPPTGestureListener(new IPLVPPTWebViewListener.OnPLVLCPPTGestureListener() {
            @Override
            public void onSingleTap() {
                if (mediaController != null) {
                    if (mediaController.isShowing()) {
                        mediaController.hide();
                    } else {
                        mediaController.show();
                    }
                }
            }
        });
    }

    @Override
    public void updatePlayCenterView() {
        if (onViewActionListener != null && onViewActionListener.isPlayRtcAsMixStream()) {
            if (onViewActionListener.isRtcMixStreamPlaying()) {
                hidePlayCenterView();
            } else {
                showPlayCenterView();
            }
        } else {
            if (!isPlaying() && !isSubVideoViewShow() && livePlayerPresenter.isInPlaybackState()) {
                showPlayCenterView();
            } else {
                hidePlayCenterView();
            }
        }
    }

    private void hidePlayCenterView() {
        playCenterView.setVisibility(GONE);
    }

    private void showPlayCenterView() {
        if (!isSubVideoViewShow() && !isJoinLinkMic && !isJoinRTC) {
            playCenterView.setVisibility(VISIBLE);
        }
    }

    @Override
    public boolean onBackPressed() {
        if (ScreenUtils.isLandscape()) {
            PLVOrientationManager.getInstance().setPortrait((Activity) getContext());
            return true;
        }
        return false;
    }

    private void destroy() {
        if (livePlayerPresenter != null) {
            livePlayerPresenter.destroy();
        }

        if (danmuWrapper != null) {
            danmuWrapper.release();
        }

        if (danmuController != null) {
            danmuController.release();
        }

        if (landscapeMessageSender != null) {
            landscapeMessageSender.dismiss();
        }

        stopLiveCountDown();
    }
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="对外API - 实现父类定义的live方法">
    @Override
    public IPLVLivePlayerContract.ILivePlayerPresenter getLivePlayerPresenter() {
        return livePlayerPresenter;
    }

    @Override
    public void updateViewerCount(long viewerCount) {
        mediaController.updateViewerCount(viewerCount);
    }

    @Override
    public void updateViewOnlineCount(int onlineCount) {
        mediaController.updateViewerOnlineCount(onlineCount);
    }

    @Override
    public void updatePPTStatusChange(PLVPPTStatus plvpptStatus) {
        mediaController.updatePPTStatusChange(plvpptStatus);
    }

    @Override
    public void onPaintEditText(PLVPPTPaintStatus paintStatus) {
        new PLVLWPPTInputWidget(getContext())
                .setContent(paintStatus)
                .setOnViewActionListener(new PLVLWPPTInputWidget.OnViewActionListener() {
                    @Override
                    public void onFinishChangeTextContent(String content) {
                        if (onViewActionListener != null) {
                            onViewActionListener.onFinishChangeTextContent(content);
                        }
                    }
                })
                .show(this);
    }

    @Override
    public boolean isInPaintMode() {
        return liveMarkToolControllerLayout.isInPaintMode();
    }

    @Nullable
    @Override
    public ViewGroup getRtcMixStreamContainer() {
        return livePlayerRtcMixStreamVideoContainer;
    }

    @Override
    public void updateWhenStartRtcWatch(int linkMicLayoutLandscapeWidth) {
        isJoinRTC = true;
        landscapeMarginRightForLinkMicLayout = linkMicLayoutLandscapeWidth;

        mediaController.updateWhenJoinRtc(liveRoomDataManager.isSupportRTC());

        if (liveRoomDataManager.isSupportRTC()) {
            //如果支持RTC，连麦时停止播放器播放，使用rtc视频流+rtc音频流
            stop();
        } else {
            //如果不支持RTC，连麦时静音播放器，使用播放器的cdn视频流+rtc音频流
            livePlayerPresenter.setPlayerVolume(0);
        }
        //禁用播放器手势
        updatePlayerGesture();

        mediaController.show();

        if (PLVScreenUtils.isPortrait(getContext())) {
            setPortrait();
        } else {
            setLandscape();
        }
        hidePlayCenterView();
    }

    @Override
    public void updateWhenLinkMicOpenStatusChanged(boolean isOpen) {
        mediaController.updateWhenLinkMicOpenOrClose(isOpen);
    }

    @Override
    public void updateWhenLeaveRtcWatch() {
        isJoinRTC = false;
        landscapeMarginRightForLinkMicLayout = 0;

        mediaController.updateWhenLeaveRtc();

        if (liveRoomDataManager.isSupportRTC() && livePlayerPresenter.getData().getPlayerState().getValue() == PLVPlayerState.PREPARED) {
            startPlay();
        }
        //恢复播放器手势
        updatePlayerGesture();
        //恢复播放器音量
        livePlayerPresenter.setPlayerVolume(100);

        if (PLVScreenUtils.isPortrait(getContext())) {
            setPortrait();
        } else {
            setLandscape();
        }
    }

    @Override
    public void updateWhenRequestJoinLinkMic(boolean requestJoin) {
        mediaController.updateWhenRequestJoinLinkMic(requestJoin);
    }

    @Override
    public void updateWhenJoinLinkMic() {
        isJoinLinkMic = true;
        videoView.setIsLinkMic(true);
        mediaController.updateWhenJoinLinkMic(liveRoomDataManager.isSupportRTC());
        networkTipsView.setIsLinkMic(true);
        hidePlayCenterView();
    }

    @Override
    public void updateWhenLeaveLinkMic() {
        isJoinLinkMic = false;
        videoView.setIsLinkMic(false);
        mediaController.updateWhenLeaveLinkMic();
        networkTipsView.setIsLinkMic(true);
        if (liveMarkToolControllerLayout.isInPaintMode()) {
            liveMarkToolControllerLayout.exitPaintMode();
        }
    }

    @Override
    public void acceptNetworkQuality(PLVLinkMicConstant.NetworkQuality quality) {
        networkTipsView.acceptNetworkQuality(quality);
    }

    @Override
    public void notifyRTCPrepared() {
        videoView.rtcPrepared();
    }

    @Override
    public void addOnLinkMicStateListener(IPLVOnDataChangedListener<Pair<Boolean, Boolean>> listener) {
        livePlayerPresenter.getData().getLinkMicState().observe((LifecycleOwner) getContext(), listener);
    }

    @Override
    public void addOnSeiDataListener(IPLVOnDataChangedListener<Long> listener) {
        livePlayerPresenter.getData().getSeiData().observe((LifecycleOwner) getContext(), listener);
    }

    @Override
    public void setOnRTCPlayEventListener(IPolyvLiveListenerEvent.OnRTCPlayEventListener listener) {
        videoView.setOnRTCPlayEventListener(listener);
    }

    @Override
    public void setShowLandscapeRTCLayout() {
        isShowLandscapeRTCLayout = true;
        if (isLandscape) {
            //如果此时就是横屏，那么显示RTC layout
            showLandscapeRTCLayout(true);
        } else {
            //如果此时是竖屏，那么不做操作，等到旋转到横屏的时候再预留右边距
            PLVCommonLog.d(TAG, "PLVLWLiveMediaLayout.setShowLandscapeRTCLayout-->isLandscape=false. We'll wait for portrait to show landscape rtc layout");
        }
    }

    @Override
    public void setHideLandscapeRTCLayout() {
        isShowLandscapeRTCLayout = false;
        if (isLandscape) {
            //如果此时是横屏，那么隐藏RTC layout
            showLandscapeRTCLayout(false);
        } else {
            //如果此时是竖屏，右边距已经是0了，那么不做操作。
            PLVCommonLog.d(TAG, "PLVLWLiveMediaLayout.setHideLandscapeRTCLayout-->isLandscape=false. We do noting when it is portrait");
        }
    }

    @Override
    public void onTurnPageLayoutChange(boolean toShow) {
        mediaController.setTurnPageLayoutStatus(toShow);
    }

    @Override
    public void notifyMediaLayoutPosition(boolean isInLinkMicList) {
        if (liveMarkToolControllerLayout.isInPaintMode() && isInLinkMicList) {
            liveMarkToolControllerLayout.exitPaintMode();
        }
    }

    @Override
    public int getMediaPlayMode() {
        return livePlayerPresenter.getMediaPlayMode();
    }

    @Override
    public void changeMediaPlayMode(int mediaPlayMode) {
        livePlayerPresenter.changeMediaPlayMode(mediaPlayMode);
    }

    @Override
    public int getBitratePos() {
        return livePlayerPresenter.getBitratePos();
    }

    @Override
    public List<PolyvDefinitionVO> getBitrateVO() {
        return livePlayerPresenter.getBitrateVO();
    }

    @Override
    public void changeBitRate(int bitratePos) {
        livePlayerPresenter.changeBitRate(bitratePos);
    }

    @Override
    public int getLinesPos() {
        return livePlayerPresenter.getLinesPos();
    }

    @Override
    public int getLinesCount() {
        return livePlayerPresenter.getLinesCount();
    }

    @Override
    public void changeLines(int linesPos) {
        livePlayerPresenter.changeLines(linesPos);
    }

    @Override
    public boolean isCurrentLowLatencyMode() {
        return this.isLowLatency;
    }

    @Override
    public void switchLowLatencyMode(boolean isLowLatencyMode) {
        if (this.isLowLatency == isLowLatencyMode) {
            return;
        }
        this.isLowLatency = isLowLatencyMode;
        startPlay();
        if (this.isLowLatency) {
            PLVELogsService.getInstance().addStaticsLog(PLVPlayerElog.class, PLVPlayerElog.Event.SWITCH_TO_NO_DELAY, " isLowLatency: " + this.isLowLatency);
        } else {
            PLVELogsService.getInstance().addStaticsLog(PLVPlayerElog.class, PLVPlayerElog.Event.SWITCH_TO_DELAY, " isLowLatency: " + this.isLowLatency);
        }
    }

    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="对外API - 实现父类定义的playback方法，空实现">
    @Override
    public IPLVPlaybackPlayerContract.IPlaybackPlayerPresenter getPlaybackPlayerPresenter() {
        return null;
    }

    @Override
    public int getDuration() {
        return 0;
    }

    @Override
    public int getVideoCurrentPosition() {
        return 0;
    }

    @Override
    public void seekTo(int progress, int max) {

    }

    @Override
    public void setSpeed(float speed) {

    }

    @Override
    public float getSpeed() {
        return 0;
    }

    @Override
    public void setPPTView(IPolyvPPTView pptView) {

    }

    @Override
    public void addOnPlayInfoVOListener(IPLVOnDataChangedListener<PLVPlayInfoVO> listener) {

    }

    @Override
    public void addOnSeekCompleteListener(IPLVOnDataChangedListener<Integer> listener) {

    }

    @Override
    public void updatePlayBackVideVid(String vid) {

    }

    @Override
    public void updatePlayBackVideVidAndPlay(String vid, String fileId) {

    }

    @Override
    public String getSessionId() {
        return null;
    }

    @Override
    public String getFileId() {
        return null;
    }

    @Override
    public void setChatPlaybackEnabled(boolean isChatPlaybackEnabled, boolean isLiveType) {

    }
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="播放器 - MVP模式的view实现">
    private IPLVLivePlayerContract.ILivePlayerView livePlayerView = new PLVAbsLivePlayerView() {
        @Override
        public PolyvLiveVideoView getLiveVideoView() {
            return videoView;
        }

        @Override
        public PolyvAuxiliaryVideoview getSubVideoView() {
            return subVideoView;
        }

        @Override
        public View getBufferingIndicator() {
            return loadingView;
        }

        @Override
        public View getNoStreamIndicator() {
            return noStreamView;
        }

        @Override
        public View getPlayErrorIndicator() {
            return playErrorView;
        }

        @Override
        public PLVPlayerLogoView getLogo() {
            return logoView;
        }

        @Override
        public IPLVMarqueeView getMarqueeView() {
            return marqueeView;
        }

        @Override
        public IPLVWatermarkView getWatermarkView() {
            return watermarkView;
        }

        @Override
        public void onSubVideoViewLoadImage(String imageUrl, ImageView imageView) {
            PLVImageLoader.getInstance().loadImage(subVideoView.getContext(), imageUrl, imageView);
            ViewGroup.LayoutParams lp = imageView.getLayoutParams();
            lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
            lp.height = ViewGroup.LayoutParams.MATCH_PARENT;
            imageView.setLayoutParams(lp);
        }

        @Override
        public void onSubVideoViewClick(boolean mainPlayerIsPlaying) {
            super.onSubVideoViewClick(mainPlayerIsPlaying);

            if (!mainPlayerIsPlaying) {
                mediaController.updateWhenSubVideoViewClick(mainPlayerIsPlaying);
                if (mediaController.isShowing()) {
                    mediaController.hide();
                } else {
                    mediaController.show();
                }
            }
        }

        @Override
        public void onSubVideoViewCountDown(boolean isOpenAdHead, int totalTime, int remainTime, int adStage) {
            if (isOpenAdHead) {
                llAuxiliaryCountDown.setVisibility(VISIBLE);
                tvCountDown.setText(PLVAppUtils.formatString(R.string.plv_player_advertising_count_down, remainTime + ""));
            }
        }

        @Override
        public void onSubVideoViewVisiblityChanged(boolean isOpenAdHead, boolean isShow) {
            if (isOpenAdHead) {
                if (!isShow) {
                    llAuxiliaryCountDown.setVisibility(GONE);
                }
            } else {
                llAuxiliaryCountDown.setVisibility(GONE);
            }
        }

        @Override
        public void onPlayError(PolyvPlayError error, String tips) {
            super.onPlayError(error, tips);
            PLVPlayErrorMessageUtils.showOnPlayError(playErrorView, error, liveRoomDataManager.getConfig().isLive());
            PLVCommonLog.e(TAG, tips);
        }

        @Override
        public void onLoadSlow(int loadedTime, boolean isBufferEvent) {
            super.onLoadSlow(loadedTime, isBufferEvent);
            PLVPlayErrorMessageUtils.showOnLoadSlow(playErrorView, liveRoomDataManager.getConfig().isLive());
        }

        @Override
        public void onNoLiveAtPresent() {
            super.onNoLiveAtPresent();
            ToastUtils.showShort(R.string.plv_player_toast_no_live);
            hidePlayCenterView();
        }

        @Override
        public void onLiveStop() {
            super.onLiveStop();
            hidePlayCenterView();
        }

        @Override
        public void onLiveEnd() {
            super.onLiveEnd();
            PLVCommonLog.i(TAG, "onLiveEnd: ");
            startLiveTimeCountDown(liveStartTime);
            hidePlayCenterView();
        }

        @Override
        public void onPrepared(int mediaPlayMode) {
            super.onPrepared(mediaPlayMode);
            int[] size = PLVVideoSizeUtils.getVideoWH(videoView);
            if (size[0] > 0 && size[1] > 0) {
                liveRoomDataManager.getLayoutHost().videoSize.postValue(size);
            }
            isFullScreenStyle = size[1] > size[0] && liveRoomDataManager.getLiveScene() == PLVLiveScene.PORTRAIT;
            updatePlayerGesture();
            mediaController.updateWhenIsFullScreenStyle(isFullScreenStyle);
            if (isFullScreenStyle) {
                // 满屏样式不显示弹幕
                onServerDanmuOpen(false);
                // 满屏样式不能切换为全屏
                PLVOrientationManager.getInstance().setPortrait((Activity) getContext());
                PLVOrientationManager.getInstance().lockOrientation();
            }
            setupPlayerLocation();
            hideScreenShotView();
            stopLiveCountDown();
            mediaController.updateWhenVideoViewPrepared();
            mediaController.show();
        }

        @Override
        public void onRestartPlay() {
            super.onRestartPlay();
            showScreenShotView();
        }

        @Override
        public boolean onLightChanged(int changeValue, boolean isEnd) {
            lightTipsView.setLightPercent(changeValue, isEnd);
            return true;
        }

        @Override
        public boolean onVolumeChanged(int changeValue, boolean isEnd) {
            volumeTipsView.setVolumePercent(changeValue, isEnd);
            return true;
        }

        @Override
        public void onServerDanmuOpen(boolean isServerDanmuOpen) {
            super.onServerDanmuOpen(isServerDanmuOpen);
            danmuWrapper.setOnServerDanmuOpen(isServerDanmuOpen);
        }

        @Override
        public void onServerDanmuSpeed(int speed) {
            super.onServerDanmuSpeed(speed);
            if (danmuSettingLayout != null) {
                danmuSettingLayout.setDanmuSpeedOnServer(speed);
            }
        }

        @Override
        public void onShowPPTView(int visible) {
            super.onShowPPTView(visible);
            mediaController.setServerEnablePPT(visible == View.VISIBLE);
        }

        @Override
        public boolean onNetworkRecover() {
            //如果加入了连麦，那么断网重连后，不让播放器内部自动拉流播放
            return isJoinRTC;
        }

        @Override
        public void onOnlyAudio(boolean isOnlyAudio) {
            super.onOnlyAudio(isOnlyAudio);
            mediaController.updateWhenOnlyAudio(isOnlyAudio);
        }

        @Override
        public void onLowLatencyNetworkQuality(int networkQuality) {
            if (PLVPlayerConstant.NetQuality.isNoConnection(networkQuality)) {
                networkTipsView.acceptNetworkQuality(PLVLinkMicConstant.NetworkQuality.DISCONNECT);
            } else if (PLVPlayerConstant.NetQuality.isNetPoor(networkQuality)) {
                networkTipsView.acceptNetworkQuality(PLVLinkMicConstant.NetworkQuality.VERY_BAD);
            } else if (PLVPlayerConstant.NetQuality.isNetMiddleOrWorse(networkQuality)) {
                networkTipsView.acceptNetworkQuality(PLVLinkMicConstant.NetworkQuality.POOR);
            } else {
                networkTipsView.acceptNetworkQuality(PLVLinkMicConstant.NetworkQuality.GOOD);
            }
        }

        @Override
        public void updatePlayInfo(com.easefun.polyv.livecommon.module.modules.player.live.presenter.data.PLVPlayInfoVO playInfoVO) {
            updatePlayCenterView();
        }

        @Override
        public void onDoubleClick() {
            super.onDoubleClick();
            mediaController.changePlayPause();
        }
    };
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="播放器 - 截图view显示、隐藏">
    private void hideScreenShotView() {
        screenshotIV.setVisibility(GONE);
    }

    private void showScreenShotView() {
        Bitmap screenshot = livePlayerPresenter.screenshot();
        screenshotIV.setImageBitmap(screenshot);
        screenshotIV.setVisibility(VISIBLE);
    }
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="播放器 - 横屏RTC布局显示、隐藏---通过控制播放器右边距">
    private void showLandscapeRTCLayout(boolean show) {
        MarginLayoutParams switchAnchorLp = (MarginLayoutParams) playerSwitchAnchor.getLayoutParams();
        switchAnchorLp.width = ViewGroup.LayoutParams.MATCH_PARENT;
        switchAnchorLp.height = ViewGroup.LayoutParams.MATCH_PARENT;
        switchAnchorLp.rightMargin = show ? landscapeMarginRightForLinkMicLayout : 0;
        playerSwitchAnchor.setLayoutParams(switchAnchorLp);

        MarginLayoutParams networkTipsLp = (MarginLayoutParams) networkTipsView.getLayoutParams();
        networkTipsLp.rightMargin = show ? landscapeMarginRightForLinkMicLayout : 0;
        networkTipsView.setLayoutParams(networkTipsLp);

        MarginLayoutParams markToolControllerLp = (MarginLayoutParams) liveMarkToolControllerLayout.getLayoutParams();
        markToolControllerLp.rightMargin = show ? landscapeMarginRightForLinkMicLayout : 0;
        liveMarkToolControllerLayout.setLayoutParams(markToolControllerLp);
    }
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="播放器 - 直播倒计时开始、停止">
    private void startLiveTimeCountDown(String startTime) {
        this.liveStartTime = startTime;
        //2019/08/01 12:22:00

        if (TextUtils.isEmpty(startTime)) {
            timeCountDownTv.setVisibility(View.GONE);
            return;
        }

        //解析时间
        DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.getDefault());
        long startTimeMillis = TimeUtils.string2Millis(startTime, dateFormat);
        long timeSpanMillis = startTimeMillis - System.currentTimeMillis();

        //初始化计时器
        startTimeCountDown = new CountDownTimer(timeSpanMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                String timeText = PLVAppUtils.formatString(R.string.plv_player_start_live_count_down, TimeUtils.toCountDownTime(millisUntilFinished));
                timeCountDownTv.setText(timeText);
                timeCountDownTv.setVisibility(View.VISIBLE);
            }

            @Override
            public void onFinish() {
                timeCountDownTv.setVisibility(View.GONE);
            }
        };
        startTimeCountDown.start();
    }

    private void stopLiveCountDown() {
        if (startTimeCountDown != null) {
            startTimeCountDown.cancel();
        }
        if (timeCountDownTv != null) {
            timeCountDownTv.setVisibility(GONE);
        }
    }
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="播放器 - 封面图更新显示">

    /**
     * 更新封面图显示，仅限三分屏场景，已开启仅音频模式{@link #isOnlyAudio=true}下使用
     */
    private void updateCoverImage(boolean isOnlyAudio, String coverImage) {
        if (!isOnlyAudio) {
            coverImageView.setVisibility(INVISIBLE);
            return;
        }

        if (TextUtils.isEmpty(coverImage)) {
            coverImage = DEFAULT_COVER_IMAGE;
        }

        if (coverImage.startsWith("//")) {
            coverImage = "https:" + coverImage;
        }

        coverImageView.setVisibility(VISIBLE);
        PLVImageLoader.getInstance().loadImage(coverImage, coverImageView);

    }
    // </editor-fold >

    // <editor-fold defaultstate="collapsed" desc="旋转处理">
    @Override
    protected void onConfigurationChanged(Configuration newConfig) {
        if (newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            setLandscape();
            isLandscape = true;
        } else {
            setPortrait();
            isLandscape = false;
        }
    }

    private void setLandscape() {
        //videoLayout root
        MarginLayoutParams vlp = (MarginLayoutParams) getLayoutParams();
        vlp.width = ViewGroup.LayoutParams.MATCH_PARENT;
        vlp.height = ViewGroup.LayoutParams.MATCH_PARENT;
        setLayoutParams(vlp);
        //switch anchor
        if (isJoinRTC && isClickShowSubTab && isShowLandscapeRTCLayout) {
            //如果加入连麦，并且右下角点击的是显示连麦，那么给连麦布局预留右边距
            showLandscapeRTCLayout(true);
        } else {
            //否则不预留右边距
            showLandscapeRTCLayout(false);
        }
    }

    private void setPortrait() {
        //videoLayout root
        MarginLayoutParams vlp = (MarginLayoutParams) getLayoutParams();
        vlp.width = ViewGroup.LayoutParams.MATCH_PARENT;
        //获取高度不要用videoLayout.getWidth()来计算，因为此时宽度并不是全屏的，还有右边的margin占了。
        int portraitWidth = Math.min(ScreenUtils.getScreenHeight(), ScreenUtils.getScreenWidth());
        vlp.height = (int) (portraitWidth / RATIO_WH);
        setLayoutParams(vlp);

        //switch anchor
        MarginLayoutParams switchAnchorLp = (MarginLayoutParams) playerSwitchAnchor.getLayoutParams();
        switchAnchorLp.width = ViewGroup.LayoutParams.MATCH_PARENT;
        //获取高度不要用videoLayout.getWidth()来计算，因为此时宽度并不是全屏的，还有右边的margin占了。
        switchAnchorLp.height = (int) (portraitWidth / RATIO_WH);
        switchAnchorLp.rightMargin = 0;
        playerSwitchAnchor.setLayoutParams(switchAnchorLp);

        // network tips
        MarginLayoutParams networkTipsLp = (MarginLayoutParams) networkTipsView.getLayoutParams();
        networkTipsLp.rightMargin = 0;
        networkTipsView.setLayoutParams(networkTipsLp);
    }
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="数据监听 - 监听直播详情信息、功能开关数据">
    private void observeLiveRoomData() {
        //监听 直播间数据管理器对象中的直播详情数据变化
        liveRoomDataManager.getClassDetailVO().observe((LifecycleOwner) getContext(), new Observer<PLVStatefulData<PolyvLiveClassDetailVO>>() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onChanged(@Nullable PLVStatefulData<PolyvLiveClassDetailVO> liveClassDetailVO) {
                liveRoomDataManager.getClassDetailVO().removeObserver(this);
                if (liveClassDetailVO == null || !liveClassDetailVO.isSuccess()) {
                    return;
                }
                PolyvLiveClassDetailVO liveClassDetail = liveClassDetailVO.getData();
                if (liveClassDetail == null || liveClassDetail.getData() == null) {
                    return;
                }
                //从接口获取到的当前是否正在直播状态，如果当前不在直播并且设置了倒计时则显示倒计时
                if (!liveClassDetail.getData().isLiveStatus()) {
                    String startTime = liveClassDetail.getData().getStartTime();
                    //startTime为空表示没设置直播开始时间
                    if (!StringUtils.isEmpty(startTime)) {
                        startLiveTimeCountDown(startTime);
                    }
                }
                //设置视频名称
                mediaController.setVideoName(liveClassDetail.getData().getName());
                //更新封面图
                coverImage = liveClassDetail.getData().getSplashImg();
                updateCoverImage(isOnlyAudio, coverImage);
            }
        });

        //监听 直播间是否是仅音频模式
        liveRoomDataManager.getIsOnlyAudioEnabled().observe((LifecycleOwner) getContext(), new Observer<Boolean>() {
            @Override
            public void onChanged(@Nullable Boolean onlyAudio) {
                if (onlyAudio == null) {
                    onlyAudio = false;
                }
                isOnlyAudio = onlyAudio;
                //更新封面图
                updateCoverImage(isOnlyAudio, coverImage);
            }
        });

        //订阅积分打赏开关
        liveRoomDataManager.getPointRewardEnableData().observe((LifecycleOwner) getContext(), new Observer<PLVStatefulData<Boolean>>() {
            @Override
            public void onChanged(@Nullable PLVStatefulData<Boolean> booleanPLVStatefulData) {
                liveRoomDataManager.getPointRewardEnableData().removeObserver(this);
                if (mediaController != null) {
                    mediaController.updateRewardView(booleanPLVStatefulData.getData());
                }

            }
        });

        //监听 播放器位置
        liveRoomDataManager.getLayoutHost().playerLocation.observe((LifecycleOwner) getContext(), new Observer<int[]>() {
            @Override
            public void onChanged(@Nullable final int[] ints) {
                if (ints == null) {
                    return;
                }
                //更新播放器位置
                post(new Runnable() {
                    @Override
                    public void run() {
                        playerLocation = ints;
                        setVisibility(View.VISIBLE);
                        setupPlayerLocation();
                    }
                });
            }
        });

        liveRoomDataManager.getLayoutHost().isLinkMicLayoutVisible.observe((LifecycleOwner) getContext(), new Observer<Boolean>() {
            @Override
            public void onChanged(@Nullable Boolean isVisible) {
                isLinkMicLayoutVisible = isVisible != null && isVisible;
                setupPlayerLocation();
            }
        });

        liveRoomDataManager.getLayoutHost().isTeacherInMainScreen.observe((LifecycleOwner) getContext(), new Observer<Boolean>() {
            @Override
            public void onChanged(@Nullable Boolean aBoolean) {
                if (aBoolean != null && isTeacherInMainScreen != aBoolean) {
                    isTeacherInMainScreen = aBoolean;
                    setupPlayerLocation();
                }
            }
        });
        liveRoomDataManager.getLayoutHost().submitDanmu.observe((LifecycleOwner) getContext(), new Observer<Pair<CharSequence, Boolean>>() {

            @Override
            public void onChanged(@Nullable Pair<CharSequence, Boolean> charSequenceBooleanPair) {
                if (charSequenceBooleanPair == null) {
                    return;
                }
                CharSequence charSequence = charSequenceBooleanPair.first;
                boolean isSpecialType = charSequenceBooleanPair.second;
                if (chatMessageFilterType == null || PLVLWChatMessageFilterType.SHOW_TEACHER != chatMessageFilterType || isSpecialType) {
                    sendDanmaku(charSequence);
                }
            }
        });
    }

    private void observeChatMessage() {
        PLVChatroomPresenter chatroomPresenter = liveRoomDataManager.usePresenter(PLVChatroomPresenter.class);
        chatroomPresenter.getData().getSpeakMessageData().observe((LifecycleOwner) getContext(), new Observer<Pair<CharSequence, Boolean>>() {
            @Override
            public void onChanged(@Nullable Pair<CharSequence, Boolean> charSequenceBooleanPair) {
                if (charSequenceBooleanPair == null) {
                    return;
                }
                CharSequence charSequence = charSequenceBooleanPair.first;
                boolean isSpecialType = charSequenceBooleanPair.second;
                if (chatMessageFilterType == null || PLVLWChatMessageFilterType.SHOW_TEACHER != chatMessageFilterType || isSpecialType) {
                    sendDanmaku(charSequence);
                }
            }
        });
    }
    // </editor-fold>

    // <editor-folder defaultstate="collapsed" desc="内部API">
    private void updatePlayerGesture() {
        boolean needGestureDetector = !isJoinRTC && !isInPaintMode && !isPPTMode && !isFullScreenStyle;
        livePlayerPresenter.setNeedGestureDetector(needGestureDetector);
        setOnClickListener(needGestureDetector ? null : new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mediaController != null) {
                    if (mediaController.isShowing()) {
                        mediaController.hide();
                    } else {
                        mediaController.show();
                    }
                }
            }
        });
    }

    private void setupPlayerLocation() {
        if (playerLocation == null) {
            return;
        }
        boolean placeHolderViewInMainScreen = (isPlaceHolderViewInMainScreen & 1 << 1) != 0 || (isPlaceHolderViewInMainScreen & 1 << 2) != 0 || (isPlaceHolderViewInMainScreen & 1 << 3) != 0;
        int[] ints = Arrays.copyOf(playerLocation, playerLocation.length);
        if (isFullScreenStyle && !isPPTMode) {
            if (isLinkMicLayoutVisible) {
                if (isTeacherInMainScreen) {
                    ints[3] = LayoutParams.MATCH_PARENT;
                }
            } else if (!placeHolderViewInMainScreen) {
                ints[1] = 0;
                ints[3] = LayoutParams.MATCH_PARENT;
            }
        }
        PLVLayoutHost.setupViewLocation(PLVLWLiveVideoLayout.this, ints);
        PLVLayoutHost.setupViewLocation((View) marqueeView, ints);
        if (playerSwitchAnchor.getLayoutParams() != null) {
            playerSwitchAnchor.getLayoutParams().width = LayoutParams.MATCH_PARENT;
            playerSwitchAnchor.getLayoutParams().height = LayoutParams.MATCH_PARENT;
        }
    }
    // </editor-folder>
}
