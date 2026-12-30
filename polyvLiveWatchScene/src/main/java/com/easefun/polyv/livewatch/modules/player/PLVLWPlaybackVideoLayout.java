package com.easefun.polyv.livewatch.modules.player;

import static com.plv.foundationsdk.utils.PLVTimeUnit.seconds;

import android.app.Activity;
import android.arch.lifecycle.Lifecycle;
import android.arch.lifecycle.LifecycleObserver;
import android.arch.lifecycle.LifecycleOwner;
import android.arch.lifecycle.Observer;
import android.arch.lifecycle.OnLifecycleEvent;
import android.content.Context;
import android.content.res.Configuration;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentTransaction;
import android.support.v7.app.AppCompatActivity;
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
import com.easefun.polyv.livecommon.module.config.PLVLiveScene;
import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager;
import com.easefun.polyv.livecommon.module.data.PLVStatefulData;
import com.easefun.polyv.livecommon.module.modules.chapter.viewmodel.PLVPlaybackChapterViewModel;
import com.easefun.polyv.livecommon.module.modules.chatroom.presenter.PLVChatroomPresenter;
import com.easefun.polyv.livecommon.module.modules.marquee.IPLVMarqueeView;
import com.easefun.polyv.livecommon.module.modules.player.PLVPlayErrorMessageUtils;
import com.easefun.polyv.livecommon.module.modules.player.PLVPlayerState;
import com.easefun.polyv.livecommon.module.modules.player.floating.PLVFloatingPlayerManager;
import com.easefun.polyv.livecommon.module.modules.player.live.contract.IPLVLivePlayerContract;
import com.easefun.polyv.livecommon.module.modules.player.playback.contract.IPLVPlaybackPlayerContract;
import com.easefun.polyv.livecommon.module.modules.player.playback.prsenter.PLVPlaybackPlayerPresenter;
import com.easefun.polyv.livecommon.module.modules.player.playback.prsenter.data.PLVPlayInfoVO;
import com.easefun.polyv.livecommon.module.modules.player.playback.view.PLVAbsPlaybackPlayerView;
import com.easefun.polyv.livecommon.module.modules.watermark.IPLVWatermarkView;
import com.easefun.polyv.livecommon.module.modules.watermark.PLVWatermarkView;
import com.easefun.polyv.livecommon.module.utils.PLVScreenshotHelper;
import com.easefun.polyv.livecommon.module.utils.PLVVideoSizeUtils;
import com.easefun.polyv.livecommon.module.utils.layout.PLVFrameLayout;
import com.easefun.polyv.livecommon.module.utils.layout.PLVLayoutHost;
import com.easefun.polyv.livecommon.module.utils.listener.IPLVOnDataChangedListener;
import com.easefun.polyv.livecommon.module.utils.rotaion.PLVOrientationManager;
import com.easefun.polyv.livecommon.ui.util.PLVViewUtil;
import com.easefun.polyv.livecommon.ui.widget.PLVPlaceHolderView;
import com.easefun.polyv.livecommon.ui.widget.PLVPlayerLogoView;
import com.easefun.polyv.livecommon.ui.widget.PLVPlayerRetryLayout;
import com.easefun.polyv.livecommon.ui.widget.PLVSwitchViewAnchorLayout;
import com.easefun.polyv.livecommon.ui.widget.roundview.PLVRoundRectLayout;
import com.easefun.polyv.livescenes.model.PolyvChatFunctionSwitchVO;
import com.easefun.polyv.livescenes.playback.video.PolyvPlaybackVideoView;
import com.easefun.polyv.livescenes.video.api.IPolyvLiveListenerEvent;
import com.easefun.polyv.livewatch.R;
import com.easefun.polyv.livewatch.modules.chatroom.content.fragment.PLVLWChatMessageFilterType;
import com.easefun.polyv.livewatch.modules.player.controller.IPLVLWPlaybackMediaController;
import com.easefun.polyv.livewatch.modules.player.danmu.IPLVLWDanmuController;
import com.easefun.polyv.livewatch.modules.player.danmu.IPLVLWLandscapeMessageSender;
import com.easefun.polyv.livewatch.modules.player.danmu.PLVLWDanmuFragment;
import com.easefun.polyv.livewatch.modules.player.danmu.PLVLWDanmuSettingLayout;
import com.easefun.polyv.livewatch.modules.player.danmu.PLVLWDanmuWrapper;
import com.easefun.polyv.livewatch.modules.player.danmu.PLVLWLandscapeMessageSendPanel;
import com.easefun.polyv.livewatch.modules.player.floating.PLVLWFloatingWindow;
import com.easefun.polyv.livewatch.modules.player.widget.PLVLWLightTipsView;
import com.easefun.polyv.livewatch.modules.player.widget.PLVLWProgressTipsView;
import com.easefun.polyv.livewatch.modules.player.widget.PLVLWVideoLoadingLayout;
import com.easefun.polyv.livewatch.modules.player.widget.PLVLWVolumeTipsView;
import com.easefun.polyv.livewatch.modules.ppt.IPLVLWPPTView;
import com.plv.business.api.common.ppt.IPLVPPTWebViewListener;
import com.plv.foundationsdk.component.di.PLVDependManager;
import com.plv.foundationsdk.component.livedata.Event;
import com.plv.foundationsdk.log.PLVCommonLog;
import com.plv.foundationsdk.utils.PLVAppUtils;
import com.plv.foundationsdk.utils.PLVTimeUtils;
import com.plv.linkmic.PLVLinkMicConstant;
import com.plv.livescenes.document.model.PLVPPTPaintStatus;
import com.plv.livescenes.document.model.PLVPPTStatus;
import com.plv.socket.event.chat.PLVChatQuoteVO;
import com.plv.thirdpart.blankj.utilcode.util.ConvertUtils;
import com.plv.thirdpart.blankj.utilcode.util.ScreenUtils;
import com.plv.thirdpart.blankj.utilcode.util.ToastUtils;

import java.util.Arrays;
import java.util.List;

/**
 * 直播观看场景下的回放播放器布局，实现 IPLVLWVideoLayout 接口
 */
public class PLVLWPlaybackVideoLayout extends PLVFrameLayout implements IPLVLWVideoLayout, LifecycleObserver {
    // <editor-fold defaultstate="collapsed" desc="变量">
    private static final String TAG = PLVLWPlaybackVideoLayout.class.getSimpleName();
    private static final float RATIO_WH = 16f / 9;//播放器竖屏宽高使用16:9比例
    private static final int MAX_RETRY_COUNT = 3;//断网重连重试次数
    private static final boolean AUTO_PAUSE_WHEN_ENTER_BACKGROUND = false;//进入后台自动暂停

    //是否允许播放片头广告
    private boolean isAllowOpenAdhead = true;
    //直播间数据管理器
    private IPLVLiveRoomDataManager liveRoomDataManager;

    //播放器渲染视图view
    private PolyvPlaybackVideoView videoView;
    private View playerView;
    //controller
    private IPLVLWPlaybackMediaController mediaController;
    //播放失败时显示的view
    private PLVPlaceHolderView noStreamView;
    //可自定义提示的播放失败/加载缓慢显示的占位View
    private PLVPlaceHolderView playErrorView;
    //Switch View
    private FrameLayout flPlayerSwitchViewParent;
    private PLVSwitchViewAnchorLayout switchAnchorPlayer;
    //子播放器渲染视图view
    private PolyvAuxiliaryVideoview subVideoView;
    //倒计时
    private LinearLayout llAuxiliaryCountDown;
    private TextView tvCountDown;
    private TextView playbackPlayerFloatingPlayingPlaceholderTv;
    // Logo
    private PLVPlayerLogoView logoView;
    //载入状态指示器
    private PLVLWVideoLoadingLayout loadingLayout;
    private PLVPlayerRetryLayout playerRetryLayout;
    // tips view
    private PLVLWLightTipsView lightTipsView;
    private PLVLWVolumeTipsView volumeTipsView;
    private PLVLWProgressTipsView progressTipsView;
    private PLVRoundRectLayout playbackAutoContinueSeekTimeHintLayout;
    private TextView playbackAutoContinueSeekTimeTv;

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

    //水印
    private PLVWatermarkView watermarkView = null;

    //播放控制按钮
    private ImageView playCenterView;

    //播放器presenter
    private IPLVPlaybackPlayerContract.IPlaybackPlayerPresenter playbackPlayerPresenter;
    private PLVLWFloatingWindow floatingWindow;
    private PLVPlaybackChapterViewModel playbackChapterViewModel;
    //listener
    private IPLVLWVideoLayout.OnViewActionListener onViewActionListener;

    // 漂浮窗内的pptView
    private IPLVLWPPTView floatPPTView;
    private boolean isPPTMode;
    //是否满屏样式，当竖屏模版且视频高>宽，即为满屏样式
    private boolean isFullScreenStyle;
    private int isPlaceHolderViewInMainScreen = 0;
    //内容层的播放器位置
    private int[] playerLocation;
    private PLVPlayInfoVO playInfoVO;
    private PLVLWChatMessageFilterType chatMessageFilterType;

    private boolean pausingOnEnterBackground = false;
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="构造器">
    public PLVLWPlaybackVideoLayout(@NonNull Context context) {
        this(context, null);
    }

    public PLVLWPlaybackVideoLayout(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public PLVLWPlaybackVideoLayout(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        if (context instanceof LifecycleOwner) {
            ((LifecycleOwner) context).getLifecycle().addObserver(this);
        }

        initView();
    }
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="生命周期">

    @OnLifecycleEvent(Lifecycle.Event.ON_RESUME)
    public void onResume() {
        if (pausingOnEnterBackground) {
            resume();
        }
        pausingOnEnterBackground = false;
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_PAUSE)
    public void onPause() {
        if (AUTO_PAUSE_WHEN_ENTER_BACKGROUND && isPlaying()) {
            pausingOnEnterBackground = true;
            pause();
        }
    }

    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="初始化view">
    private void initView() {
        setVisibility(View.INVISIBLE);
        LayoutInflater.from(getContext()).inflate(R.layout.plvlw_playback_player_layout, this, true);
        videoView = findViewById(R.id.plvlw_playback_video_view);
        subVideoView = findViewById(R.id.plvlw_playback_sub_video_view);
        playerView = videoView.findViewById(PolyvBaseVideoView.IJK_VIDEO_ID);
        mediaController = findViewById(R.id.plvlw_playback_media_controller);
        noStreamView = findViewById(R.id.plvlw_no_stream_ly);
        playErrorView = findViewById(R.id.plvlw_play_error_ly);
        logoView = findViewById(R.id.plvlw_playback_logo_view);
        loadingLayout = findViewById(R.id.plvlw_playback_loading_layout);
        playerRetryLayout = findViewById(R.id.plvlw_playback_player_retry_layout);
        lightTipsView = findViewById(R.id.plvlw_playback_tipsview_light);
        volumeTipsView = findViewById(R.id.plvlw_playback_tipsview_volume);
        progressTipsView = findViewById(R.id.plvlw_playback_tipsview_progress);

        flPlayerSwitchViewParent = findViewById(R.id.plvlw_playback_switch_layout_parent);
        switchAnchorPlayer = findViewById(R.id.plvlw_playback_switch_layout_anchor);

        tvCountDown = findViewById(R.id.plvlw_playback_auxiliary_tv_count_down);
        playbackPlayerFloatingPlayingPlaceholderTv = findViewById(R.id.plvlw_playback_player_floating_playing_placeholder_tv);
        llAuxiliaryCountDown = findViewById(R.id.plvlw_playback_auxiliary_controller_ll_tips);
        llAuxiliaryCountDown.setVisibility(GONE);
        watermarkView = findViewById(R.id.plvlw_playback_watermark_view);
        playbackAutoContinueSeekTimeHintLayout = findViewById(R.id.plvlw_playback_auto_continue_seek_time_hint_layout);
        playbackAutoContinueSeekTimeTv = findViewById(R.id.plvlw_playback_auto_continue_seek_time_tv);

        playCenterView = findViewById(R.id.plvlw_play_center);
        hidePlayCenterView();
        playCenterView.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                resume();
            }
        });

        initViewModel();
        initVideoView();
        initPlayErrorView();
        initDanmuView();
        initMediaController();
        initLoadingView();
        initRetryView();
        initSwitchView();

        initFloatingPlayer();
        observePlaybackChapterSeekEvent();
    }

    private void initViewModel() {
        playbackChapterViewModel = PLVDependManager.onScope(getContext()).get(PLVPlaybackChapterViewModel.class);
    }

    private void initVideoView() {
        //设置允许断网重连
        videoView.enableRetry(true);
        videoView.setMaxRetryCount(MAX_RETRY_COUNT);
        //设置noStreamView
        noStreamView.setPlaceHolderImg(R.drawable.plv_bg_player_error_ic);
        noStreamView.setPlaceHolderText(getResources().getString(R.string.plv_player_video_playback_no_stream));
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

        videoView.setSubVideoView(subVideoView);
        videoView.setMediaController(mediaController);
        videoView.setNoStreamIndicator(noStreamView);
        videoView.setPlayerBufferingIndicator(loadingLayout);
        videoView.disableScreenCAP((Activity) getContext(), PLVScreenshotHelper.DISABLE_SCREEN_CAP); // 防录屏开关，true为开启
    }

    private void initPlayErrorView() {
        playErrorView.setPlaceHolderImg(R.drawable.plv_bg_player_error_ic);
        playErrorView.setOnRefreshViewClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                playbackPlayerPresenter.startPlay();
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
        fragmentTransaction.add(R.id.plvlw_playback_danmu_ly, (Fragment) danmuController, "danmuFragment").commitAllowingStateLoss();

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

    private void initMediaController() {
        mediaController.setOnViewActionListener(new IPLVLWPlaybackMediaController.OnViewActionListener() {
            @Override
            public void onStartSendMessageAction() {
                landscapeMessageSender.openMessageSender();
            }

            @Override
            public void onClickShowOrHideSubTab(boolean toShow) {
                if (onViewActionListener != null) {
                    onViewActionListener.onClickShowOrHideSubTab(toShow);
                }
            }

            @Override
            public void onSendLikesAction() {
                if (onViewActionListener != null) {
                    onViewActionListener.onSendLikesAction();
                }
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
        });
    }

    private void initLoadingView() {
        loadingLayout.bindVideoView(videoView);
    }

    private void initRetryView() {
        playerRetryLayout.setOnClickPlayerRetryListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if(playbackPlayerPresenter != null){
                    playbackPlayerPresenter.startPlay();
                }
            }
        });
    }

    private void initSwitchView() {
        switchAnchorPlayer.setOnSwitchListener(new PLVSwitchViewAnchorLayout.IPLVSwitchViewAnchorLayoutListener() {
            @Override
            protected void onSwitchElsewhereBefore() {
                super.onSwitchElsewhereBefore();
                View childOfAnchor = switchAnchorPlayer.getChildAt(0);
                if (childOfAnchor == flPlayerSwitchViewParent) {
                    videoView.removeView(playerView);
                    videoView.removeView(logoView);

                    flPlayerSwitchViewParent.addView(playerView);
                    flPlayerSwitchViewParent.addView(logoView);
                }
            }

            @Override
            protected void onSwitchElsewhereAfter() {
                View childOfAnchor;
                try {
                    childOfAnchor = switchAnchorPlayer.getSwitchView();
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
                mediaController.updateWhenIsPPTMode(isPPTMode);
                setupPlayerLocation();
            }

            @Override
            protected void onSwitchBackAfter() {
                super.onSwitchBackAfter();
                View childOfAnchor = switchAnchorPlayer.getChildAt(0);
                if (childOfAnchor == flPlayerSwitchViewParent) {
                    flPlayerSwitchViewParent.removeAllViews();
                    videoView.addView(playerView, 0);
                    videoView.addView(logoView);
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
                mediaController.updateWhenIsPPTMode(isPPTMode);
                setupPlayerLocation();
            }
        });
    }

    private void initFloatingPlayer() {
        floatingWindow = PLVDependManager.onScope(getContext()).get(PLVLWFloatingWindow.class);
        floatingWindow.bindContentView(switchAnchorPlayer);

        PLVFloatingPlayerManager.getInstance().getFloatingViewShowState()
                .observe((LifecycleOwner) getContext(), new Observer<Boolean>() {
                    @Override
                    public void onChanged(@Nullable Boolean isShowingBoolean) {
                        final boolean isShowing = isShowingBoolean != null && isShowingBoolean;
                        playbackPlayerFloatingPlayingPlaceholderTv.setVisibility(isShowing ? View.VISIBLE : View.GONE);
                    }
                });
    }

    private void observePlaybackChapterSeekEvent() {
        playbackChapterViewModel.getSeekToChapterLiveData()
                .observe((LifecycleOwner) getContext(), new Observer<Event<Integer>>() {
                    @Override
                    public void onChanged(@Nullable Event<Integer> seekEvent) {
                        final Integer seekPosition = Event.unwrap(seekEvent);
                        if (seekPosition == null) {
                            return;
                        }
                        seekTo(seekPosition * 1000, getDuration());
                    }
                });
    }
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="对外API - 实现父类定义的common方法">
    @Override
    public String tag() {
        return "playback_video";
    }

    @Override
    public void onInit(@NonNull IPLVLiveRoomDataManager liveRoomDataManager) {
        this.liveRoomDataManager = liveRoomDataManager;
        floatingWindow.setLiveRoomData(liveRoomDataManager);

        observeLiveRoomData();

        playbackPlayerPresenter = new PLVPlaybackPlayerPresenter(liveRoomDataManager);
        playbackPlayerPresenter.registerView(playbackPlayerView);
        playbackPlayerPresenter.init();
        playbackPlayerPresenter.setAllowOpenAdHead(isAllowOpenAdhead);
        mediaController.setPlaybackPlayerPresenter(playbackPlayerPresenter);
        mediaController.init(liveRoomDataManager);

        if(danmuSettingLayout != null){
            danmuSettingLayout.setChannelId(liveRoomDataManager.getConfig().getChannelId());
        }

        liveRoomDataManager.getLayoutHost().registerBackPressedHandler(this, PLVLayoutHost.BACK_PRIORITY_MEDIA_ORIENTATION);
    }

    @Override
    public void onRelease() {
        destroy();

        liveRoomDataManager.getLayoutHost().unregisterBackPressedHandler(this);
    }

    @Override
    public void startPlay() {
        playbackPlayerPresenter.startPlay();
    }

    @Override
    public void pause() {
        playbackPlayerPresenter.pause();
    }

    @Override
    public void resume() {
        playbackPlayerPresenter.resume();
    }

    @Override
    public void changePlayPause() {
        mediaController.playOrPause();
    }

    @Override
    public void stop() {
        playbackPlayerPresenter.stop();
    }

    @Override
    public boolean isPlaying() {
        return playbackPlayerPresenter.isPlaying();
    }

    @Override
    public boolean isSubVideoViewShow() {
        return playbackPlayerPresenter.isSubVideoViewShow();
    }

    @Override
    public String getSubVideoViewHerf() {
        return playbackPlayerPresenter.getSubVideoViewHerf();
    }

    @Override
    public boolean isFullScreenStyle() {
        return isFullScreenStyle;
    }

    @Override
    public void setVolume(int volume) {
        playbackPlayerPresenter.setVolume(volume);
    }

    @Override
    public int getVolume() {
        return playbackPlayerPresenter.getVolume();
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
    public IPLVLivePlayerContract.ILivePlayerPresenter getLivePlayerPresenter() {
        return null;
    }

    @Override
    public void updateViewerCount(long viewerCount) {
        mediaController.updateViewerCount(viewerCount);
    }

    @Override
    public PLVSwitchViewAnchorLayout getPlayerSwitchView() {
        return switchAnchorPlayer;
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
    public void setOnViewActionListener(IPLVLWVideoLayout.OnViewActionListener listener) {
        this.onViewActionListener = listener;
    }

    @Override
    public void addOnPlayerStateListener(IPLVOnDataChangedListener<PLVPlayerState> listener) {
        playbackPlayerPresenter.getData().getPlayerState().observe((LifecycleOwner) getContext(), listener);
    }

    @Override
    public void addOnPPTShowStateListener(IPLVOnDataChangedListener<Boolean> listener) {
        playbackPlayerPresenter.getData().getPPTShowState().observe((LifecycleOwner) getContext(), listener);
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
        landscapeMessageSender.openMessageSender();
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
        if (playInfoVO != null && playbackPlayerPresenter.isInPlaybackState()
                && !playInfoVO.isPlaying()) {
            showPlayCenterView();
        } else {
            hidePlayCenterView();
        }
    }

    private void hidePlayCenterView() {
        playCenterView.setVisibility(GONE);
    }

    private void showPlayCenterView() {
        if (!isSubVideoViewShow()) {
            playCenterView.setVisibility(VISIBLE);
        }
    }

    @Override
    public boolean onBackPressed() {
        if (mediaController.onBackPressed()) {
            return true;
        }
        if (ScreenUtils.isLandscape()) {
            PLVOrientationManager.getInstance().setPortrait((Activity) getContext());
            return true;
        }
        return false;
    }

    private void destroy() {
        if (playbackPlayerPresenter != null) {
            playbackPlayerPresenter.destroy();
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
    }
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="对外API - 实现父类定义的live方法，空实现">
    @Override
    public void updateViewOnlineCount(int onlineCount) {

    }

    @Override
    public void updatePPTStatusChange(PLVPPTStatus plvpptStatus) {

    }

    @Nullable
    @Override
    public ViewGroup getRtcMixStreamContainer() {
        return null;
    }

    @Override
    public void updateWhenStartRtcWatch(int linkMicLayoutLandscapeWidth) {

    }

    @Override
    public void updateWhenLeaveRtcWatch() {

    }

    @Override
    public void updateWhenLinkMicOpenStatusChanged(boolean isOpen) {

    }

    @Override
    public void updateWhenRequestJoinLinkMic(boolean requestJoin) {

    }

    @Override
    public void notifyRTCPrepared() {

    }

    @Override
    public void updateWhenJoinLinkMic() {

    }

    @Override
    public void updateWhenLeaveLinkMic() {

    }

    @Override
    public void acceptNetworkQuality(PLVLinkMicConstant.NetworkQuality quality) {

    }

    @Override
    public void addOnLinkMicStateListener(IPLVOnDataChangedListener<Pair<Boolean, Boolean>> listener) {

    }

    @Override
    public void addOnSeiDataListener(IPLVOnDataChangedListener<Long> listener) {

    }

    @Override
    public void setOnRTCPlayEventListener(IPolyvLiveListenerEvent.OnRTCPlayEventListener listener) {

    }

    @Override
    public void setShowLandscapeRTCLayout() {

    }

    @Override
    public void setHideLandscapeRTCLayout() {

    }

    @Override
    public void onTurnPageLayoutChange(boolean toShow) {

    }

    @Override
    public void onPaintEditText(PLVPPTPaintStatus paintStatus) {

    }

    @Override
    public boolean isInPaintMode() {
        return false;
    }

    @Override
    public void notifyMediaLayoutPosition(boolean isInLinkMicList) {

    }

    @Override
    public int getMediaPlayMode() {
        return 0;
    }

    @Override
    public void changeMediaPlayMode(int mediaPlayMode) {

    }

    @Override
    public int getBitratePos() {
        return 0;
    }

    @Override
    public List<PolyvDefinitionVO> getBitrateVO() {
        return null;
    }

    @Override
    public void changeBitRate(int bitratePos) {

    }

    @Override
    public int getLinesPos() {
        return 0;
    }

    @Override
    public int getLinesCount() {
        return 0;
    }

    @Override
    public void changeLines(int linesPos) {

    }

    @Override
    public boolean isCurrentLowLatencyMode() {
        return false;
    }

    @Override
    public void switchLowLatencyMode(boolean isLowLatencyMode) {

    }

    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="对外API - 实现父类定义的playback方法">
    @Override
    public IPLVPlaybackPlayerContract.IPlaybackPlayerPresenter getPlaybackPlayerPresenter() {
        return playbackPlayerPresenter;
    }

    @Override
    public int getDuration() {
        return playbackPlayerPresenter.getDuration();
    }

    @Override
    public int getVideoCurrentPosition() {
        return playbackPlayerPresenter.getVideoCurrentPosition();
    }

    @Override
    public void seekTo(int progress, int max) {
        playbackPlayerPresenter.seekTo(progress, max);
    }

    @Override
    public void setSpeed(float speed) {
        playbackPlayerPresenter.setSpeed(speed);
    }

    @Override
    public float getSpeed() {
        return playbackPlayerPresenter.getSpeed();
    }

    @Override
    public void setPPTView(IPolyvPPTView pptView) {
        playbackPlayerPresenter.bindPPTView(pptView);
    }

    @Override
    public void addOnPlayInfoVOListener(IPLVOnDataChangedListener<PLVPlayInfoVO> listener) {
        playbackPlayerPresenter.getData().getPlayInfoVO().observe((LifecycleOwner) getContext(), listener);
    }

    @Override
    public void addOnSeekCompleteListener(IPLVOnDataChangedListener<Integer> listener) {
        playbackPlayerPresenter.getData().getSeekCompleteVO().observe((LifecycleOwner) getContext(), listener);
    }

    @Override
    public void updatePlayBackVideVid(String vid) {
        playbackPlayerPresenter.setPlayerVid(vid);
    }

    @Override
    public void updatePlayBackVideVidAndPlay(String vid, String fileId) {
        playbackPlayerPresenter.setPlayerVidAndPlay(vid, fileId);
    }

    @Override
    public String getSessionId() {
        return playbackPlayerPresenter.getSessionId();
    }

    @Override
    public String getFileId() {
        return playbackPlayerPresenter.getFileId();
    }

    @Override
    public void setChatPlaybackEnabled(boolean isChatPlaybackEnabled, boolean isLiveType) {
        mediaController.setChatPlaybackEnabled(isChatPlaybackEnabled, isLiveType);
    }
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="播放器 - MVP模式的view实现">
    private IPLVPlaybackPlayerContract.IPlaybackPlayerView playbackPlayerView = new PLVAbsPlaybackPlayerView() {
        @Override
        public void setPresenter(@NonNull IPLVPlaybackPlayerContract.IPlaybackPlayerPresenter presenter) {
            super.setPresenter(presenter);
            playbackPlayerPresenter = presenter;
        }

        @Override
        public PolyvPlaybackVideoView getPlaybackVideoView() {
            return videoView;
        }

        @Override
        public PolyvAuxiliaryVideoview getSubVideoView() {
            return subVideoView;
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
        public View getBufferingIndicator() {
            return super.getBufferingIndicator();
        }

        @Override
        public View getRetryLayout(){
            return null;
        }

        @Override
        public PLVPlayerLogoView getLogo() {
            return logoView;
        }

        @Override
        public IPLVMarqueeView getMarqueeView(){
            return marqueeView;
        }

        @Override
        public IPLVWatermarkView getWatermarkView() {
            return watermarkView;
        }

        @Override
        public void onPrepared() {
            super.onPrepared();
            PLVCommonLog.d(TAG, "PLVLWPlaybackVideoLayout.onPreparing");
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
            mediaController.show();
            danmuController.clear();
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
        public void onBufferStart() {
            super.onBufferStart();
            PLVCommonLog.i(TAG, "开始缓冲");// no need i18n
        }

        @Override
        public void onBufferEnd() {
            super.onBufferEnd();
            PLVCommonLog.i(TAG, "缓冲结束");// no need i18n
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
        public boolean onProgressChanged(int seekTime, int totalTime, boolean isEnd, boolean isRightSwipe) {
            progressTipsView.setProgressPercent(seekTime, totalTime, isEnd, isRightSwipe);
            mediaController.show();
            return true;
        }

        @Override
        public void onAutoContinuePlaySeeked(int seekTo) {
            playbackAutoContinueSeekTimeTv.setText(PLVTimeUtils.generateTime(seekTo));
            PLVViewUtil.showViewForDuration(playbackAutoContinueSeekTimeHintLayout, seconds(3).toMillis());
        }

        @Override
        public void updatePlayInfo(PLVPlayInfoVO playInfoVO) {
            PLVLWPlaybackVideoLayout.this.playInfoVO = playInfoVO;
            updatePlayCenterView();
        }

        @Override
        public void onDoubleClick() {
            super.onDoubleClick();
            mediaController.playOrPause();
        }

        @Override
        public void onServerDanmuOpen(boolean isServerDanmuOpen) {
            super.onServerDanmuOpen(isServerDanmuOpen);
            danmuWrapper.setOnServerDanmuOpen(isServerDanmuOpen);
        }

        @Override
        public void onServerDanmuSpeed(int speed){
            super.onServerDanmuSpeed(speed);
            if(danmuSettingLayout != null){
                danmuSettingLayout.setDanmuSpeedOnServer(speed);
            }
        }

        @Override
        public void onShowPPTView(int visible) {
            super.onShowPPTView(visible);
            mediaController.setServerEnablePPT(visible == View.VISIBLE);
        }
    };
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="旋转处理">
    @Override
    protected void onConfigurationChanged(Configuration newConfig) {
        if (newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            setLandscape();
        } else {
            setPortrait();
        }
    }

    private void setLandscape() {
        //videoLayout root
        MarginLayoutParams vlp = (MarginLayoutParams) getLayoutParams();
        vlp.width = ViewGroup.LayoutParams.MATCH_PARENT;
        vlp.height = ViewGroup.LayoutParams.MATCH_PARENT;
        setLayoutParams(vlp);

        final MarginLayoutParams seekTimeHintLayoutLp = (MarginLayoutParams) playbackAutoContinueSeekTimeHintLayout.getLayoutParams();
        seekTimeHintLayoutLp.bottomMargin = ConvertUtils.dp2px(92);
        playbackAutoContinueSeekTimeHintLayout.setLayoutParams(seekTimeHintLayoutLp);
    }

    private void setPortrait() {
        //videoLayout root
        MarginLayoutParams vlp = (MarginLayoutParams) getLayoutParams();
        vlp.width = ViewGroup.LayoutParams.MATCH_PARENT;
        //获取高度不要用videoLayout.getWidth()来计算，因为此时宽度并不是全屏的，还有右边的margin占了。
        int portraitWidth = Math.min(ScreenUtils.getScreenHeight(), ScreenUtils.getScreenWidth());
        vlp.height = (int) (portraitWidth / RATIO_WH);
        setLayoutParams(vlp);

        final MarginLayoutParams seekTimeHintLayoutLp = (MarginLayoutParams) playbackAutoContinueSeekTimeHintLayout.getLayoutParams();
        seekTimeHintLayoutLp.bottomMargin = ConvertUtils.dp2px(44);
        playbackAutoContinueSeekTimeHintLayout.setLayoutParams(seekTimeHintLayoutLp);
    }
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="数据监听 - 监听直播详情信息、功能开关数据">
    private void observeLiveRoomData() {
        //监听 直播间数据管理器对象中的功能开关数据
        liveRoomDataManager.getFunctionSwitchVO().observe(((LifecycleOwner) getContext()), new Observer<PLVStatefulData<PolyvChatFunctionSwitchVO>>() {
            @Override
            public void onChanged(@Nullable PLVStatefulData<PolyvChatFunctionSwitchVO> chatFunctionSwitchStateData) {
                liveRoomDataManager.getFunctionSwitchVO().removeObserver(this);
                if (chatFunctionSwitchStateData == null || !chatFunctionSwitchStateData.isSuccess()) {
                    return;
                }
                PolyvChatFunctionSwitchVO functionSwitchVO = chatFunctionSwitchStateData.getData();
                if (functionSwitchVO == null || functionSwitchVO.getData() == null) {
                    return;
                }
                List<PolyvChatFunctionSwitchVO.DataBean> dataBeanList = functionSwitchVO.getData();
                if (dataBeanList == null) {
                    return;
                }
                for (PolyvChatFunctionSwitchVO.DataBean dataBean : dataBeanList) {
                    boolean isSwitchEnabled = dataBean.isEnabled();
                    switch (dataBean.getType()) {
                        //送花/点赞开关
                        case PolyvChatFunctionSwitchVO.TYPE_SEND_FLOWERS_ENABLED:
                            mediaController.setOnLikesSwitchEnabled(isSwitchEnabled);
                            break;
                        default:
                            break;
                    }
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
    // </editor-fold>

    private void updatePlayerGesture() {
        playbackPlayerPresenter.setNeedGestureDetector(!isPPTMode && !isFullScreenStyle);
    }

    private void setupPlayerLocation() {
        if (playerLocation == null) {
            return;
        }
        boolean placeHolderViewInMainScreen = (isPlaceHolderViewInMainScreen & 1 << 1) != 0 || (isPlaceHolderViewInMainScreen & 1 << 2) != 0 || (isPlaceHolderViewInMainScreen & 1 << 3) != 0;
        int[] ints = Arrays.copyOf(playerLocation, playerLocation.length);
        if (isFullScreenStyle && !isPPTMode) {
            if (!placeHolderViewInMainScreen) {
                ints[1] = 0;
                ints[3] = LayoutParams.MATCH_PARENT;
            }
        }
        PLVLayoutHost.setupViewLocation(PLVLWPlaybackVideoLayout.this, ints);
        PLVLayoutHost.setupViewLocation((View) marqueeView, ints);
    }
}
