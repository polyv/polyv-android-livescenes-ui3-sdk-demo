package com.easefun.polyv.livewatch.modules.linkmic;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.arch.lifecycle.LifecycleOwner;
import android.arch.lifecycle.Observer;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.Configuration;
import android.media.AudioManager;
import android.support.annotation.IntDef;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.constraint.ConstraintLayout;
import android.support.v7.app.AlertDialog;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.SimpleItemAnimator;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager;
import com.easefun.polyv.livecommon.module.data.PLVStatefulData;
import com.easefun.polyv.livecommon.module.modules.linkmic.contract.IPLVLinkMicContract;
import com.easefun.polyv.livecommon.module.modules.linkmic.model.PLVLinkMicItemDataBean;
import com.easefun.polyv.livecommon.module.modules.linkmic.model.PLVLinkMicListShowMode;
import com.easefun.polyv.livecommon.module.modules.linkmic.presenter.PLVLinkMicPresenter;
import com.easefun.polyv.livecommon.module.modules.linkmic.presenter.PLVViewerLinkMicState;
import com.easefun.polyv.livecommon.module.utils.PLVForegroundService;
import com.easefun.polyv.livecommon.module.utils.PLVNotchUtils;
import com.easefun.polyv.livecommon.module.utils.PLVToast;
import com.easefun.polyv.livecommon.module.utils.PLVViewSwitcher;
import com.easefun.polyv.livecommon.module.utils.layout.PLVFrameLayout;
import com.easefun.polyv.livecommon.ui.widget.PLVPlayerLogoView;
import com.easefun.polyv.livecommon.ui.widget.PLVSwitchViewAnchorLayout;
import com.easefun.polyv.livescenes.model.PolyvLiveClassDetailVO;
import com.easefun.polyv.livewatch.R;
import com.easefun.polyv.livewatch.modules.linkmic.adapter.PLVLWLinkMicListAdapter;
import com.easefun.polyv.livewatch.modules.linkmic.handler.PLVLWRtcMixStreamHandler;
import com.easefun.polyv.livewatch.modules.linkmic.widget.PLVLWLinkMicInvitationLayout;
import com.easefun.polyv.livewatch.modules.linkmic.widget.PLVLWLinkMicRvLandscapeItemDecoration;
import com.easefun.polyv.livewatch.modules.linkmic.widget.PLVLWSeparateLinkMicView;
import com.easefun.polyv.livewatch.modules.player.floating.PLVLWFloatingWindow;
import com.plv.foundationsdk.component.di.PLVDependManager;
import com.plv.foundationsdk.log.PLVCommonLog;
import com.plv.foundationsdk.permission.PLVFastPermission;
import com.plv.foundationsdk.utils.PLVAppUtils;
import com.plv.foundationsdk.utils.PLVScreenUtils;
import com.plv.foundationsdk.utils.PLVSugarUtil;
import com.plv.linkmic.PLVLinkMicConstant;
import com.plv.livescenes.access.PLVChannelFeature;
import com.plv.livescenes.access.PLVChannelFeatureManager;
import com.plv.livescenes.config.PLVLiveChannelType;
import com.plv.livescenes.linkmic.manager.PLVLinkMicConfig;
import com.plv.livescenes.model.PLVLiveClassDetailVO;
import com.plv.thirdpart.blankj.utilcode.util.ToastUtils;
import com.plv.thirdpart.blankj.utilcode.util.Utils;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

/**
 * date: 2020/7/16
 * author: hwj
 * description: 连麦布局实现
 */
public class PLVLWLinkMicLayout extends PLVFrameLayout implements IPLVLinkMicContract.IPLVLinkMicView, IPLVLWLinkMicLayout {

    // <editor-fold defaultstate="collapsed" desc="变量">
    private static final String TAG = PLVLWLinkMicLayout.class.getSimpleName();

    // 连麦权限请求失败错误码
    private static final int ERROR_PERMISSION_DENIED = 1060501;

    //尺寸
    private static final int DP_LAND_LINK_MIC_LIST_MARGIN_LEFT = 8;
    private static final int DP_LAND_LINK_MIC_LIST_MARGIN_RIGHT = 34;
    private static final int DP_LAND_SPEAKING_USER_VIEW_MARGIN_RIGHT_TO_LINK_MIC_LIST = 24;

    // 连麦时单独显示自己的摄像头
    private static boolean enableSeparateLinkMicLayout = true;

    //滑动提示状态：不可见，由于连麦列表数目还不够
    private static final int TRY_SCROLL_VIEW_STATE_INVISIBLE_BY_LACK = 0;
    //滑动提示状态：可见
    private static final int TRY_SCROLL_VIEW_STATE_VISIBLE = 1;
    //滑动提示状态：不可见，由于已经滑动了
    private static final int TRY_SCROLL_VIEW_STATE_INVISIBLE_BY_SCROLLED = 2;

    //是否都使用横屏推流分辨率
    private static final boolean USE_LANDSCAPE_RESOLUTION = true;

    //Presenter
    public IPLVLinkMicContract.IPLVLinkMicPresenter linkMicPresenter;

    //View
    private final PLVLWLinkMicControlBarGroup linkMicControlBar = new PLVLWLinkMicControlBarGroup();
    private FrameLayout flMediaLinkMicRoot;
    private RecyclerView rvLinkMicList;
    private LinearLayout llTryScrollTip;
    private LinearLayout llSpeakingUsers;
    private TextView tvSpeakingUsersText;
    @Nullable
    private PLVLWSeparateLinkMicView separateLinkmicView;
    private final PLVLWLinkMicInvitationLayout linkMicInvitationLayout = new PLVLWLinkMicInvitationLayout(getContext());
    //连麦列表适配器
    private PLVLWLinkMicListAdapter linkMicListAdapter;
    private PLVLWLinkMicRvLandscapeItemDecoration landscapeItemDecoration = new PLVLWLinkMicRvLandscapeItemDecoration();

    //纯视频频道连麦时，讲师的位置切换器
    private PLVViewSwitcher teacherLocationViewSwitcher;

    private final List<Runnable> onUserJoinPendingTask = new LinkedList<>();

    private PLVLWRtcMixStreamHandler rtcMixStreamHandler;

    //Listener
    private OnPLVLinkMicLayoutListener onPLVLinkMicLayoutListener;
    private RecyclerView.OnScrollListener onScrollTryScrollTipListener;

    //media区是否显示在连麦列表
    private boolean isMediaShowInLinkMicList = false;
    //media在连麦列表中对应item的连麦id
    @Nullable
    private String mediaInLinkMicListLinkMicId;
    private String lastClickInMainScreenLinkMicId;
    //当前滑动提示状态
    @TryScrollViewStateType
    private int curTryScrollViewState = TRY_SCROLL_VIEW_STATE_INVISIBLE_BY_LACK;
    private PLVLiveChannelType liveChannelType;
    private String channelId;
    private boolean isShowLandscapeLayout = false;

    //当前是否是横屏
    private boolean curIsLandscape = false;
    //横屏时的宽度
    private int landscapeWidth = 0;

    private PLVLWFloatingWindow floatingWindow;
    // </editor-fold>

    // <editor-folder defaultstate="collapsed" desc="静态方法">
    public static void enableSeparateLinkMicLayout(boolean showMyselfSeparately) {
        enableSeparateLinkMicLayout = showMyselfSeparately;
    }

    public static boolean isEnableSeparateLinkMicLayout() {
        return enableSeparateLinkMicLayout;
    }
    // </editor-folder>

    // <editor-fold defaultstate="collapsed" desc="构造器">
    public PLVLWLinkMicLayout(@NonNull Context context) {
        this(context, null);
    }

    public PLVLWLinkMicLayout(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public PLVLWLinkMicLayout(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (liveRoomDataManager.getLayoutHost().isLinkMicLayoutVisible != null) {
            Boolean value = liveRoomDataManager.getLayoutHost().isLinkMicLayoutVisible.getValue();
            boolean newValue = h > 0 && linkMicListAdapter.getItemCount() >= 1;
            if (Boolean.TRUE.equals(value) != newValue) {
                liveRoomDataManager.getLayoutHost().isLinkMicLayoutVisible.postValue(newValue);
            }
        }
    }
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="初始化View">
    private void initView() {
        LayoutInflater.from(getContext()).inflate(R.layout.plvlw_linkmic_media_layout, this, true);
        flMediaLinkMicRoot = findViewById(R.id.plvlw_linkmic_fl_media_linkmic_root);
        rvLinkMicList = findViewById(R.id.plvlw_link_mic_rv_linkmic_list);
        llTryScrollTip = findViewById(R.id.plvlw_link_mic_ll_try_scroll_tip);
        llSpeakingUsers = findViewById(R.id.plvlw_linkmic_ll_speaking_users);
        tvSpeakingUsersText = findViewById(R.id.plvlw_linkmic_tv_speaking_users_text);

        //init RecyclerView
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getContext(), RecyclerView.HORIZONTAL, false);
        rvLinkMicList.setLayoutManager(linearLayoutManager);
        rvLinkMicList.addItemDecoration(landscapeItemDecoration);
        //禁用RecyclerView默认动画
        rvLinkMicList.getItemAnimator().setAddDuration(0);
        rvLinkMicList.getItemAnimator().setChangeDuration(0);
        rvLinkMicList.getItemAnimator().setMoveDuration(0);
        rvLinkMicList.getItemAnimator().setRemoveDuration(0);
        RecyclerView.ItemAnimator rvAnimator = rvLinkMicList.getItemAnimator();
        if (rvAnimator instanceof SimpleItemAnimator) {
            ((SimpleItemAnimator) rvAnimator).setSupportsChangeAnimations(false);
        }

        //init adapter
        linkMicListAdapter = new PLVLWLinkMicListAdapter(rvLinkMicList, linearLayoutManager, enableSeparateLinkMicLayout, new PLVLWLinkMicListAdapter.OnPLVLinkMicAdapterCallback() {
            @Override
            public View createLinkMicRenderView() {
                return linkMicPresenter.createRenderView(Utils.getApp());
            }

            @Override
            public void setupRenderView(View renderView, String linkMicId) {
                linkMicPresenter.setupRenderView(renderView, linkMicId);
            }

            @Override
            public void releaseRenderView(View renderView) {
                linkMicPresenter.releaseRenderView(renderView);
            }

            @Override
            public void muteAudioVideo(String linkMicId, boolean mute) {
                linkMicPresenter.muteAudio(linkMicId, mute);
                linkMicPresenter.muteVideo(linkMicId, mute);
            }

            @Override
            public void muteAllAudioVideo(boolean mute) {
                linkMicPresenter.muteAllAudio(mute);
                linkMicPresenter.muteAllVideo(mute);
            }

            @Override
            public void onClickItemListener(int pos, @Nullable PLVSwitchViewAnchorLayout switchViewHasMedia, PLVSwitchViewAnchorLayout switchViewGoMainScreen, String linkMicId) {
                if (onPLVLinkMicLayoutListener != null) {
                    if (switchViewHasMedia == null) {
                        if (linkMicId != null) {
                            if (linkMicId.equals(linkMicPresenter.getMainTeacherLinkMicId())) {
                                if (teacherLocationViewSwitcher != null && !teacherLocationViewSwitcher.isViewSwitched()) {
                                    onPLVLinkMicLayoutListener.onCheckLinkMicItemSwitcher();
                                    onPLVLinkMicLayoutListener.onChangeTeacherLocation(teacherLocationViewSwitcher, switchViewGoMainScreen);
                                }
                            } else {
                                if (teacherLocationViewSwitcher != null && teacherLocationViewSwitcher.isViewSwitched()) {
                                    teacherLocationViewSwitcher.switchView();
                                    //连麦列表没有media，那么切换一次就够了
                                    onPLVLinkMicLayoutListener.onCheckLinkMicItemSwitcher();
                                    onPLVLinkMicLayoutListener.onClickSwitchWithMediaOnce(switchViewGoMainScreen);
                                } else {
                                    //连麦列表没有media，那么切换一次就够了
                                    onPLVLinkMicLayoutListener.onCheckLinkMicItemSwitcher();
                                    onPLVLinkMicLayoutListener.onClickSwitchWithMediaOnce(switchViewGoMainScreen);
                                }
                            }
                        }
                    } else if (switchViewHasMedia == switchViewGoMainScreen) {
                        //连麦列表有media，但是刚好点击的就是PPT的item，因此还是切换一次就够了
                        onPLVLinkMicLayoutListener.onClickSwitchWithMediaOnce(switchViewGoMainScreen);
                    } else {
                        //连麦列表有media，且点击的不是media的item，那么就需要切两次
                        onPLVLinkMicLayoutListener.onClickSwitchWithMediaTwice(switchViewHasMedia, switchViewGoMainScreen);
                    }
                }
                if (switchViewHasMedia == switchViewGoMainScreen) {
                    //media被切回到主屏幕
                    isMediaShowInLinkMicList = false;
                    setMediaInLinkMicListLinkMicId(null);
                } else if (linkMicListAdapter.getInvisibleItemLinkMicId() == null) {
                    //media切到连麦
                    isMediaShowInLinkMicList = true;
                    setMediaInLinkMicListLinkMicId(String.valueOf(switchViewGoMainScreen.getTag(R.id.plvlw_tag_link_mic_id)));
                }
                if (switchViewHasMedia != switchViewGoMainScreen) {
                    lastClickInMainScreenLinkMicId = linkMicId;
                }
            }

            @Override
            public void onLinkMicItemShowSeparateChanged(PLVLinkMicItemDataBean linkMicItemDataBean) {
                if (separateLinkmicView != null) {
                    separateLinkmicView.updateLinkMicShowSeparateChanged(linkMicItemDataBean);
                }
            }
        });

        linkMicInvitationLayout.setOnViewActionListener(new PLVLWLinkMicInvitationLayout.OnViewActionListener() {
            @Override
            public void answerLinkMicInvitation(boolean accept, int cancelBy, boolean openCamera, boolean openMicrophone) {
                linkMicPresenter.answerLinkMicInvitation(accept, cancelBy == PLVLWLinkMicInvitationLayout.CANCEL_BY_TIMEOUT, openCamera, openMicrophone);
            }

            @Override
            public void asyncGetAcceptInvitationLeftTimeInSecond(PLVSugarUtil.Consumer<Integer> callback) {
                linkMicPresenter.getJoinAnswerTimeLeft(callback);
            }
        });

        //init方向
        curIsLandscape = PLVScreenUtils.isLandscape(getContext());

        floatingWindow = PLVDependManager.onScope(getContext()).get(PLVLWFloatingWindow.class);
    }

    private void setupMixStreamHandler() {
        rtcMixStreamHandler = new PLVLWRtcMixStreamHandler(
                linkMicPresenter,
                new PLVLWRtcMixStreamHandler.OnHandlerCallbackListener() {
                    @Nullable
                    @Override
                    public ViewGroup onRequireMixStreamContainer() {
                        if (onPLVLinkMicLayoutListener == null) {
                            return null;
                        }
                        return onPLVLinkMicLayoutListener.onRequireMixStreamVideoContainer();
                    }
                },
                channelId);
    }
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="初始化连麦控制条">
    private void initLinkMicControlBar(IPLVLWLinkMicControlBar linkMicControlBar) {
        if (linkMicControlBar == null) {
            PLVCommonLog.exception(new Throwable("linkMicController == null"));
            return;
        }
        this.linkMicControlBar.addControlBar(linkMicControlBar);
        linkMicControlBar.init(liveRoomDataManager);
        //监听连麦控制器的各种点击事件
        linkMicControlBar.setOnPLCLinkMicControlBarListener(new IPLVLWLinkMicControlBar.OnPLCLinkMicControlBarListener() {
            @Override
            public void onClickRingUpLinkMic() {
                PLVLWLinkMicLayout.this.linkMicControlBar.setRequestingJoinLinkMic();
                linkMicPresenter.requestJoinLinkMic();
                if (onPLVLinkMicLayoutListener != null) {
                    onPLVLinkMicLayoutListener.onRequestJoinLinkMic();
                }
            }

            @Override
            public void onClickRingOffLinkMic() {
                PLVLWLinkMicLayout.this.linkMicControlBar.setLeaveLinkMic();
                if (linkMicPresenter.isJoinLinkMic()) {
                    linkMicPresenter.leaveLinkMic();
                } else {
                    linkMicPresenter.cancelRequestJoinLinkMic();
                    if (onPLVLinkMicLayoutListener != null) {
                        onPLVLinkMicLayoutListener.onCancelRequestJoinLinkMic();
                    }
                }
            }

            @Override
            public void onClickCameraOpenOrClose(boolean toClose) {
                linkMicPresenter.muteVideo(toClose);
            }

            @Override
            public void onClickCameraFrontOfBack(boolean toFront) {
                linkMicPresenter.switchCamera();
            }

            @Override
            public void onClickMicroPhoneOpenOrClose(boolean toClose) {
                linkMicPresenter.muteAudio(toClose);
            }
        });
    }

    private void observeLinkMicQueueOrder() {
        linkMicPresenter.getLinkMicRequestQueueOrder().observe((LifecycleOwner) getContext(), new Observer<Integer>() {
            @Override
            public void onChanged(@Nullable Integer orderIndex) {
                if (orderIndex == null) {
                    return;
                }
                if (PLVChannelFeatureManager.onChannel(liveRoomDataManager.getConfig().getChannelId())
                        .isFeatureSupport(PLVChannelFeature.LIVE_LINK_MIC_SHOW_REQUEST_ORDER)) {
                    linkMicControlBar.updateLinkMicQueueOrder(orderIndex);
                }
            }
        });
    }
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="对外API - 外部直接调用的方法">
    @Override
    public void onRelease() {
        destroy();
    }

    @Override
    public void setupControlBar(IPLVLWLinkMicControlBar linkMicControlBar) {
        if (linkMicPresenter == null) {
            liveChannelType = liveRoomDataManager.getConfig().getChannelType();
            channelId = liveRoomDataManager.getConfig().getChannelId();
            linkMicPresenter = new PLVLinkMicPresenter(liveRoomDataManager, this);
            linkMicListAdapter.setLiveRoomDataManager(liveRoomDataManager);
            setupMixStreamHandler();
            updatePushResolution(curIsLandscape);
            observeOnAudioState(liveRoomDataManager);
            observeLinkMicQueueOrder();
        }
        initLinkMicControlBar(linkMicControlBar);
    }

    @Override
    public void setupSeparateLinkMicView(PLVLWSeparateLinkMicView separateLinkMicView) {
        this.separateLinkmicView = separateLinkMicView;
        separateLinkmicView.setOnViewActionListener(new PLVLWSeparateLinkMicView.OnViewActionListener() {
            @Override
            public View createLinkMicRenderView() {
                View renderView = linkMicPresenter.createTextureRenderView(PLVAppUtils.getApp());
                if (renderView == null) {
                    renderView = linkMicPresenter.createRenderView(PLVAppUtils.getApp());
                }
                return renderView;
            }

            @Override
            public void setupRenderView(View view, String linkMicId) {
                linkMicPresenter.setupRenderView(view, linkMicId);
            }

            @Override
            public void releaseRenderView(View view) {
                linkMicPresenter.releaseRenderView(view);
            }
        });
    }

    private void destroy() {
        if (separateLinkmicView != null) {
            separateLinkmicView.updateLinkMicShowSeparateChanged(null);
        }
        linkMicPresenter.destroy();
        linkMicInvitationLayout.destroy();
    }

    @Override
    public void showAll() {
        PLVCommonLog.d(TAG, "show");
        showLinkMicList();
        showControlBar();
    }

    @Override
    public void hideAll() {
        PLVCommonLog.d(TAG, "hide");
        hideLinkMicList();
        linkMicControlBar.hide();
    }

    @Override
    public void hideLinkMicList() {
        PLVCommonLog.d(TAG, "hideOnlyLinkMicList");
        linkMicListAdapter.hideAllRenderView();
        //在最后用post调用自身的隐藏，好让子View的一些布局操作能得到执行。
        post(new Runnable() {
            @Override
            public void run() {
                setVisibility(GONE);
                liveRoomDataManager.getLayoutHost().isLinkMicLayoutVisible.postValue(false);
            }
        });
    }

    @Override
    public void showLinkMicList() {
        post(new Runnable() {
            @Override
            public void run() {
                setVisibility(VISIBLE);
                if (getHeight() > 0) {
                    liveRoomDataManager.getLayoutHost().isLinkMicLayoutVisible.postValue(linkMicListAdapter.getItemCount() >= 1);
                }
            }
        });
        linkMicListAdapter.showAllRenderView();
        //可能在隐藏连麦列表的时候，连麦列表的控件发生了UI改变，但是由于连麦列表不可见，所以没有做出布局改变，
        // 那么在显示连麦列表的时候，主动更新整个连麦列表的UI。
        linkMicListAdapter.updateAllItem();
    }

    @Override
    public void hideControlBar() {
        PLVCommonLog.d(TAG, "hide");
        //横屏的情况下，才将连麦控制条隐藏
        if (linkMicControlBar != null && curIsLandscape) {
            linkMicControlBar.hide();
        }
    }

    @Override
    public void showControlBar() {
//        if (linkMicControlBar != null) {
//            linkMicControlBar.show();
//        }
    }

    @Override
    public void pause() {
        linkMicListAdapter.pauseAllRenderView();
        if (rtcMixStreamHandler.isPlayRtcAsMixStream()) {
            rtcMixStreamHandler.stop();
        }
    }

    @Override
    public void resume() {
        linkMicListAdapter.resumeAllRenderView();
        if (rtcMixStreamHandler.isPlayRtcAsMixStream()) {
            rtcMixStreamHandler.start();
        }
    }

    @Override
    public boolean isPausing() {
        if (rtcMixStreamHandler.isPlayRtcAsMixStream()) {
            return !rtcMixStreamHandler.isPlaying();
        } else {
            return linkMicListAdapter.isPausing();
        }
    }

    @Override
    public void setIsTeacherOpenLinkMic(boolean isTeacherOpenLinkMic) {
        linkMicControlBar.setIsTeacherOpenLinkMic(isTeacherOpenLinkMic);
        linkMicPresenter.setIsTeacherOpenLinkMic(isTeacherOpenLinkMic);
    }


    @Override
    public void setIsAudio(boolean isAudioLinkMic) {
        if (separateLinkmicView != null) {
            separateLinkmicView.setIsAudio(isAudioLinkMic);
        }
        linkMicControlBar.setAudioState(isAudioLinkMic);
        linkMicPresenter.setIsAudioLinkMic(isAudioLinkMic);
    }

    @Override
    public boolean isJoinChannel() {
        return linkMicPresenter.isJoinChannel();
    }

    @Override
    public boolean isJoinLinkMic() {
        return linkMicPresenter.isJoinLinkMic();
    }

    @Override
    public boolean isPlayRtcAsMixStream() {
        return rtcMixStreamHandler.isPlayRtcAsMixStream();
    }

    @Override
    public boolean isMediaShowInLinkMicList() {
        return isMediaShowInLinkMicList;
    }

    @Override
    public void switchMediaToMainScreen() {
        if (isMediaShowInLinkMicList) {
            performClickInLinkMicListItem(getMediaViewIndexInLinkMicList());
        }
    }

    @Override
    public void notifySwitchedPptToMainScreenOnJoinChannel() {
        PLVSwitchViewAnchorLayout firstScreenSwitchView = linkMicListAdapter.getFirstScreenSwitchView();
        if (firstScreenSwitchView != null) {
            // 加入连麦后，PPT切换到主屏幕，再把PPT切到连麦列表，第一画面切到主屏幕
            onSwitchPPTViewLocation(false);
        } else {
            onUserJoinPendingTask.add(new Runnable() {
                @Override
                public void run() {
                    post(new Runnable() {
                        @Override
                        public void run() {
                            onSwitchPPTViewLocation(false);
                        }
                    });
                }
            });
        }
    }

    @Override
    public int getMediaViewIndexInLinkMicList() {
        return linkMicListAdapter.getMediaViewIndexInLinkMicList();
    }

    @Override
    public void performClickInLinkMicListItem(final int index) {
        RecyclerView.ViewHolder viewHolder = rvLinkMicList.findViewHolderForAdapterPosition(index);
        if (viewHolder != null) {//连续多次提交时，由于adapter的item的onclick里触发了notifyDataSetChanged，可能会导致后面获取到的viewHolder为null
            viewHolder.itemView.performClick();
        }
    }

    @Override
    public void performClickInLinkMicListItem(String linkMicId) {
        rvLinkMicList.post(new Runnable() {
            @Override
            public void run() {
                RecyclerView.ViewHolder viewHolder = linkMicListAdapter.findViewHolderByUid(linkMicId);
                if (viewHolder != null) {//连续多次提交时，由于adapter的item的onclick里触发了notifyDataSetChanged，可能会导致后面获取到的viewHolder为null
                    viewHolder.itemView.performClick();
                }
            }
        });
    }

    @Override
    public void updateAllLinkMicList() {
        linkMicListAdapter.updateAllItem();
    }

    @Override
    public void setOnPLVLinkMicLayoutListener(OnPLVLinkMicLayoutListener onPLVLinkMicLayoutListener) {
        this.onPLVLinkMicLayoutListener = onPLVLinkMicLayoutListener;
    }


    @Override
    public int getLandscapeWidth() {
        return landscapeWidth;
    }

    @Override
    public void setLiveStart() {
        linkMicPresenter.setLiveStart();
    }

    @Override
    public void setLiveEnd() {
        linkMicPresenter.setLiveEnd();
    }

    @Override
    public void setWatchLowLatency(boolean watchLowLatency) {
        if (PLVLinkMicConfig.getInstance(channelId).isLowLatencyPureRtcWatch() || PLVLinkMicConfig.getInstance(channelId).isLowLatencyMixRtcWatch()) {
            linkMicPresenter.setWatchRtc(watchLowLatency);
        }
    }

    @Override
    public void setLogoView(PLVPlayerLogoView plvPlayerLogoView) {
        linkMicListAdapter.setPlvPlayerLogoView(plvPlayerLogoView);
    }

    @Override
    public void onRTCPrepared() {
        onPLVLinkMicLayoutListener.onRTCPrepared();
    }

    @Override
    public void updateFirstScreenChanged(String firstScreenLinkMicId, int oldPos, int newPos) {
        linkMicListAdapter.setFirstScreenLinkMicId(firstScreenLinkMicId);
        if (oldPos > 0) {
            linkMicListAdapter.updateUserMuteVideo(oldPos, firstScreenLinkMicId);
        }
        if (newPos > 0) {
            linkMicListAdapter.updateUserMuteVideo(newPos, firstScreenLinkMicId);
        }
    }

    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="IPLVLinkMicContract.IPLVLinkMicView实现">

    @Override
    public void onLinkMicError(int errorCode, Throwable throwable) {
        PLVCommonLog.exception(throwable);
        if (errorCode == ERROR_PERMISSION_DENIED) {
            new AlertDialog.Builder(getContext()).setTitle(R.string.plv_common_dialog_tip)
                    .setMessage(R.string.plv_linkmic_error_tip_permission_denied)
                    .setPositiveButton(R.string.plv_common_dialog_confirm, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            PLVFastPermission.getInstance().jump2Settings(getContext());
                        }
                    })
                    .setNegativeButton(R.string.plv_common_dialog_cancel, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            Toast.makeText(getContext(), R.string.plv_linkmic_error_tip_permission_cancel, Toast.LENGTH_SHORT).show();
                        }
                    }).setCancelable(false).show();
        } else {
            ToastUtils.showShort(getResources().getString(R.string.plv_linkmic_toast_error) + errorCode);
        }
    }

    @Override
    public void onTeacherOpenLinkMic() {
        //教师打开连麦
        linkMicControlBar.setAudioState(linkMicPresenter.getIsAudioLinkMic());
        linkMicControlBar.setIsTeacherOpenLinkMic(true);
        if (onPLVLinkMicLayoutListener != null) {
            onPLVLinkMicLayoutListener.onChannelLinkMicOpenStatusChanged(true);
        }
    }

    @Override
    public void onTeacherCloseLinkMic() {
        //教师关闭连麦
        linkMicControlBar.setIsTeacherOpenLinkMic(false);
        if (onPLVLinkMicLayoutListener != null) {
            onPLVLinkMicLayoutListener.onChannelLinkMicOpenStatusChanged(false);
        }
    }

    @Override
    public void onTeacherAllowJoin() {
        PLVCommonLog.d(TAG, "onTeacherAllowJoin");
    }

    @Override
    public void onLinkMicStateChanged(PLVViewerLinkMicState oldState, PLVViewerLinkMicState newState) {
        linkMicInvitationLayout.setIsOnlyAudio(linkMicPresenter.getIsAudioLinkMic());
        linkMicInvitationLayout.updateDeviceOpenState(linkMicPresenter.isEnableLocalAudio(), linkMicPresenter.isEnableLocalVideo());
        linkMicInvitationLayout.onLinkMicStateChanged(oldState, newState);
    }

    @Override
    public void onJoinChannelTimeout() {
        ToastUtils.showShort(PLVAppUtils.getString(R.string.plv_linkmic_join_channel_time_out));
    }

    @Override
    public void onLinkMicMemberReachLimit() {
        PLVToast.Builder.context(getContext()).setText(PLVAppUtils.getString(R.string.plv_linkmic_dialog_reach_the_interact_num_limit_2)).show();
        linkMicControlBar.onLinkMicMemberReachLimit();
    }

    @Override
    public void onPrepareLinkMicList(String linkMicUid, PLVLinkMicListShowMode linkMicListShowMode, List<PLVLinkMicItemDataBean> linkMicList) {
        PLVCommonLog.d(TAG, "PLVLinkMicLayout.onBeforeJoinChannel");
        liveRoomDataManager.getLayoutHost().isLinkMicLayoutVisible.postValue(linkMicListAdapter.getItemCount() >= 1);
        //初始化连麦适配器，准备添加连麦观众
        linkMicListAdapter.setDataList(linkMicList);
        linkMicListAdapter.setListShowMode(linkMicListShowMode);
        linkMicListAdapter.setMyLinkMicId(linkMicUid);
        if (separateLinkmicView != null) {
            separateLinkmicView.setMyLinkMicId(linkMicUid);
        }

        rvLinkMicList.setAdapter(linkMicListAdapter);

        //如果是刘海屏，则有横屏右边距；如果不是刘海屏，则横屏右边距为0
        int marginRight = PLVNotchUtils.hasNotchInScreen((Activity) getContext()) ? PLVScreenUtils.dip2px(DP_LAND_LINK_MIC_LIST_MARGIN_RIGHT) : 0;
        landscapeWidth = linkMicListAdapter.getItemWidth() + PLVScreenUtils.dip2px(DP_LAND_LINK_MIC_LIST_MARGIN_LEFT) + marginRight;
        //有可能横屏之后上麦的，所以上麦后要根据当前的屏幕方向再做一次变换。
        if (PLVScreenUtils.isPortrait(getContext())) {
            onPortrait();
        } else {
            onLandscape();
        }
        //设置正在发言View的右偏移
        MarginLayoutParams lpOfSpeakingUsers = (MarginLayoutParams) llSpeakingUsers.getLayoutParams();
        lpOfSpeakingUsers.rightMargin = landscapeWidth + PLVScreenUtils.dip2px(DP_LAND_SPEAKING_USER_VIEW_MARGIN_RIGHT_TO_LINK_MIC_LIST);
        llSpeakingUsers.setLayoutParams(lpOfSpeakingUsers);

        linkMicControlBar.updateIsAudioWidth(linkMicPresenter.getIsAudioLinkMic());

        initShouldShowLandscapeRTCLayout();
    }

    @Override
    public void onStartRtcWatch() {
        //启动前台服务
        Activity activity = (Activity) getContext();
        PLVForegroundService.startForegroundService(activity.getClass(), "直播观看", R.drawable.plvlw_ic_launcher);
        activity.setVolumeControlStream(AudioManager.STREAM_VOICE_CALL);

        rtcMixStreamHandler.onStartRtcWatch();
        if (onPLVLinkMicLayoutListener != null) {
            onPLVLinkMicLayoutListener.onStartRtcWatch();
        }
    }

    @Override
    public void onStopRtcWatch() {
        //停止前台服务
        PLVForegroundService.stopForegroundService();
        Activity activity = (Activity) getContext();
        activity.setVolumeControlStream(AudioManager.USE_DEFAULT_STREAM_TYPE);

        rtcMixStreamHandler.onStopRtcWatch();
        if (onPLVLinkMicLayoutListener != null) {
            onPLVLinkMicLayoutListener.onStopRtcWatch();
        }
    }

    @Override
    public void onStartPureRtcWatch() {
        curTryScrollViewState = TRY_SCROLL_VIEW_STATE_INVISIBLE_BY_LACK;
        //显示连麦根布局
        flMediaLinkMicRoot.setKeepScreenOn(true);
        flMediaLinkMicRoot.setVisibility(VISIBLE);
        //更新连麦列表
        linkMicListAdapter.updateAllItem();
        //启动前台服务
        Activity activity = (Activity) getContext();
        PLVForegroundService.startForegroundService(activity.getClass(), PLVAppUtils.getString(R.string.plvlw_watch_scene_name), R.drawable.plvlw_ic_launcher);

        rtcMixStreamHandler.onStartPureRtcWatch();
        if (onPLVLinkMicLayoutListener != null) {
            onPLVLinkMicLayoutListener.onStartPureRtcWatch();
        }
        isMediaShowInLinkMicList = false;
    }

    @Override
    public void onStopPureRtcWatch() {
        //将连麦列表和主屏幕区域的media分离，各自回到各自的位置
        //这里实际存在3种情况：
        //1. 纯视频且支持RTC：将隐藏在连麦列表的media区域切回主屏幕。
        //2. 纯视频且不支持RTC：将连麦列表的media区域的播放器切回到主屏幕。
        //3. 三分屏：将连麦列表的media区域的PPT切回到主屏幕。
        if (linkMicPresenter.isAloneChannelTypeSupportRTC()) {
            //如果是纯视频并且支持RTC的频道

            //把之前切换到连麦列表讲师位置的media(video)切回主屏
            if (teacherLocationViewSwitcher != null && teacherLocationViewSwitcher.isViewSwitched()) {
                teacherLocationViewSwitcher.switchView();
            } else {
                if (onPLVLinkMicLayoutListener != null) {
                    onPLVLinkMicLayoutListener.onCheckLinkMicItemSwitcher();
                }
                PLVCommonLog.exception(new Exception("teacherLocationViewSwitcher should not be null"));
            }
        } else {
            //如果是：1. 三分屏频道；2. 纯视频且不支持RTC的频道

            //如果media此时还在连麦列表，则将media从连麦列表切回到主屏幕
            if (isMediaShowInLinkMicList && linkMicListAdapter.getSwitchViewHasMedia() != null) {
                if (onPLVLinkMicLayoutListener != null) {
                    onPLVLinkMicLayoutListener.onClickSwitchWithMediaOnce(linkMicListAdapter.getSwitchViewHasMedia());
                }
            }
        }

        //连麦列表清空
        linkMicListAdapter.updateAllItem();
        linkMicListAdapter.releaseView();
        rvLinkMicList.removeAllViews();
        tryShowOrHideLandscapeRTCLayout(false);
        //隐藏连麦根布局
        flMediaLinkMicRoot.setVisibility(GONE);
        flMediaLinkMicRoot.setKeepScreenOn(false);
        //隐藏向左滑动试试
        llTryScrollTip.setVisibility(GONE);
        //清空连麦场次状态数据
        isMediaShowInLinkMicList = false;
        teacherLocationViewSwitcher = null;
        setMediaInLinkMicListLinkMicId(null);

        rtcMixStreamHandler.onStopPureRtcWatch();
        //回调离开连麦
        if (onPLVLinkMicLayoutListener != null) {
            onPLVLinkMicLayoutListener.onStopPureRtcWatch();
        }
    }

    @Override
    public void onChangeListShowMode(PLVLinkMicListShowMode linkMicListShowMode) {
        linkMicListAdapter.setListShowMode(linkMicListShowMode);
    }

    @Override
    public void onJoinLinkMic() {
        //我，加入频道成功
        PLVCommonLog.d(TAG, "onJoinLinkMic");
        ToastUtils.showShort(PLVAppUtils.getString(R.string.plv_linkmic_join_channel_success));
        // 连麦时不允许小窗播放
        floatingWindow.showByUser(false);
        // 连麦成功不再暂停rtc观看
        resume();
        //更新连麦控制器
        //无延迟观看时，需要在上麦的时候再设置连麦类型
        linkMicControlBar.updateIsAudioWidth(linkMicPresenter.getIsAudioLinkMic());
        linkMicControlBar.setJoinLinkMicSuccess();
        if (onPLVLinkMicLayoutListener != null) {
            onPLVLinkMicLayoutListener.onJoinLinkMic();
        }
        tryShowOrHideLandscapeRTCLayout(true);
    }

    @Override
    public void onLeaveLinkMic() {
        //我，离开频道
        liveRoomDataManager.getLayoutHost().isLinkMicLayoutVisible.postValue(false);
        //更新连麦控制器
        linkMicControlBar.setLeaveLinkMic();
        if (onPLVLinkMicLayoutListener != null) {
            onPLVLinkMicLayoutListener.onLeaveLinkMic();
        }
    }

    @Override
    public void onUsersJoin(List<String> uids) {
        linkMicListAdapter.updateAllItem();

        if (curTryScrollViewState == TRY_SCROLL_VIEW_STATE_INVISIBLE_BY_LACK
                && linkMicListAdapter.getItemCount() > PLVLWLinkMicListAdapter.HORIZONTAL_VISIBLE_COUNT
                && getRvScrolledXOffset() == 0) {

            if (onScrollTryScrollTipListener == null) {
                onScrollTryScrollTipListener = new RecyclerView.OnScrollListener() {
                    @Override
                    public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                        if (dx > 0) {
                            curTryScrollViewState = TRY_SCROLL_VIEW_STATE_INVISIBLE_BY_SCROLLED;
                            llTryScrollTip.setVisibility(GONE);
                            rvLinkMicList.removeOnScrollListener(this);
                        }
                    }
                };
            }

            curTryScrollViewState = TRY_SCROLL_VIEW_STATE_VISIBLE;
            if (!curIsLandscape) {
                llTryScrollTip.setVisibility(VISIBLE);
            }
            rvLinkMicList.addOnScrollListener(onScrollTryScrollTipListener);
        }

        tryShowOrHideLandscapeRTCLayout(true);

        Iterator<Runnable> pendingTaskIterator = onUserJoinPendingTask.iterator();
        while (pendingTaskIterator.hasNext()) {
            pendingTaskIterator.next().run();
            pendingTaskIterator.remove();
        }
    }

    @Override
    public void onUsersLeave(List<String> uids) {
        //如果media还在连麦列表，连麦列表的用户离开后
        if (isMediaShowInLinkMicList) {
            if (getMediaViewIndexInLinkMicList() != -1) {
                for (String uid : uids) {
                    if (mediaInLinkMicListLinkMicId != null && mediaInLinkMicListLinkMicId.equals(uid)) {
                        //如果用户离开的位置刚好在media的位置，则将media切回主屏
                        final int mediaIndex = getMediaViewIndexInLinkMicList();
                        RecyclerView.ViewHolder viewHolder = rvLinkMicList.findViewHolderForAdapterPosition(mediaIndex);
                        if (viewHolder != null) {
                            viewHolder.itemView.performClick();
                        }
                        break;
                    }
                }
            } else {
                // 只剩自己和讲师时，把讲师切回主画面
                if (enableSeparateLinkMicLayout && linkMicListAdapter.getDataListFiltered().size() == 1) {
                    postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            RecyclerView.ViewHolder viewHolder = rvLinkMicList.findViewHolderForAdapterPosition(0);
                            if (viewHolder != null) {
                                viewHolder.itemView.performClick();
                            }
                        }
                    }, 500);
                }
            }
        }

        // 纯视频场景 讲师离开连麦 将连麦视图与播放器视图切换回原位
        if (liveChannelType == PLVLiveChannelType.ALONE) {
            final String mainTeacherLinkMicId = linkMicPresenter.getMainTeacherLinkMicId();
            if (mainTeacherLinkMicId != null && uids.contains(mainTeacherLinkMicId)) {
                if (teacherLocationViewSwitcher != null && teacherLocationViewSwitcher.isViewSwitched()) {
                    teacherLocationViewSwitcher.switchView();
                    linkMicListAdapter.setHasNotifyTeacherViewHolderBind(false);
                }
            } else {
                for (String uid : uids) {
                    if (lastClickInMainScreenLinkMicId != null && lastClickInMainScreenLinkMicId.equals(uid)) {
                        if (teacherLocationViewSwitcher != null && !teacherLocationViewSwitcher.isViewSwitched()) {
                            postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    RecyclerView.ViewHolder viewHolder = linkMicListAdapter.findViewHolderByUid(mainTeacherLinkMicId);
                                    if (viewHolder != null) {
                                        viewHolder.itemView.performClick();
                                    }
                                }
                            }, 500);
                        }
                        break;
                    }
                }
                // 只剩自己和讲师时，把讲师切回主画面
                if (enableSeparateLinkMicLayout && linkMicListAdapter.getDataListFiltered().size() == 1) {
                    if (teacherLocationViewSwitcher != null && !teacherLocationViewSwitcher.isViewSwitched()) {
                        postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                RecyclerView.ViewHolder viewHolder = linkMicListAdapter.findViewHolderByUid(mainTeacherLinkMicId);
                                if (viewHolder != null) {
                                    viewHolder.itemView.performClick();
                                }
                            }
                        }, 500);
                    }
                }
            }
        }

        linkMicListAdapter.updateAllItem();

        if (curTryScrollViewState == TRY_SCROLL_VIEW_STATE_VISIBLE
                && linkMicListAdapter.getItemCount() <= PLVLWLinkMicListAdapter.HORIZONTAL_VISIBLE_COUNT) {
            curTryScrollViewState = TRY_SCROLL_VIEW_STATE_INVISIBLE_BY_LACK;
            llTryScrollTip.setVisibility(GONE);
            if (onScrollTryScrollTipListener != null) {
                rvLinkMicList.removeOnScrollListener(onScrollTryScrollTipListener);
            }
        }

        tryShowOrHideLandscapeRTCLayout(false);
    }

    @Override
    public void onTeacherHangupMe() {
        ToastUtils.showShort(PLVAppUtils.getString(R.string.plv_linkmic_teacher_hangup_me));
    }

    @Override
    public void onNotInLinkMicList() {
        ToastUtils.showShort(PLVAppUtils.getString(R.string.plv_linkmic_reconnect_timeout_please_try_again));
        linkMicPresenter.leaveLinkMic();
    }


    @Override
    public void onUserMuteVideo(String uid, boolean mute, int pos) {
        //用户关闭视频
        linkMicListAdapter.updateUserMuteVideo(pos, uid);
        if (uid.equals(linkMicPresenter.getLinkMicId())) {
            linkMicControlBar.setCameraOpenOrClose(!mute);
        }
        if (separateLinkmicView != null) {
            separateLinkmicView.updateBindingProperties(uid);
        }
    }

    @Override
    public void onUserMuteAudio(String uid, boolean mute, int pos) {
        //用户关闭音频
        linkMicListAdapter.updateVolumeChanged();
        if (uid.equals(linkMicPresenter.getLinkMicId())) {
            linkMicControlBar.setMicrophoneOpenOrClose(!mute);
        }
        if (separateLinkmicView != null) {
            separateLinkmicView.updateBindingProperties(uid);
        }
    }

    @Override
    public void onLocalUserMicVolumeChanged() {
        linkMicListAdapter.updateVolumeChanged();
        if (separateLinkmicView != null) {
            separateLinkmicView.updateBindingProperties(null);
        }
    }

    @Override
    public void onRemoteUserVolumeChanged(List<PLVLinkMicItemDataBean> linkMicList) {
        linkMicListAdapter.updateVolumeChanged();
        //横屏时才显示正在发言
        if (PLVScreenUtils.isLandscape(getContext())) {
            //筛选正在发言的用户
            PLVLinkMicItemDataBean curSpeakingUser = null;
            boolean moreThanOneUserSpeaking = false;
            for (PLVLinkMicItemDataBean plvLinkMicItemDataBean : linkMicList) {
                if (plvLinkMicItemDataBean.getLinkMicId().equals(linkMicPresenter.getLinkMicId())) {
                    continue;
                }
                if (plvLinkMicItemDataBean.getCurVolume() != 0) {
                    if (curSpeakingUser == null) {
                        curSpeakingUser = plvLinkMicItemDataBean;
                    } else {
                        moreThanOneUserSpeaking = true;
                        break;
                    }
                }
            }
            if (curSpeakingUser != null) {
                //设置正在发言的用户的昵称，包括字样：'...' 和 '等'
                String userNick = curSpeakingUser.getNick();
                StringBuilder userNickSBuilder = new StringBuilder();
                if (userNick.length() > 8) {
                    userNickSBuilder.append(userNick, 0, 8);
                } else {
                    userNickSBuilder.append(userNick);
                }

                if (moreThanOneUserSpeaking) {
                    userNickSBuilder.append(PLVAppUtils.getString(R.string.plv_linkmic_more_than_one_user_speaking));
                }
                tvSpeakingUsersText.setText(userNickSBuilder.toString());
                llSpeakingUsers.setVisibility(VISIBLE);
            } else {
                //当前没有用户在发言，则隐藏
                llSpeakingUsers.setVisibility(GONE);
            }
        }
        if (separateLinkmicView != null) {
            separateLinkmicView.updateBindingProperties(null);
        }
    }

    @Override
    public void onNetQuality(PLVLinkMicConstant.NetworkQuality quality) {
        linkMicListAdapter.updateNetQuality(quality);
        if (onPLVLinkMicLayoutListener != null) {
            onPLVLinkMicLayoutListener.onNetworkQuality(quality);
        }
        if (separateLinkmicView != null) {
            separateLinkmicView.updateLocalLinkMicNetworkQuality(quality);
        }
    }

    @Override
    public void onVideoSizeChanged(String uid, int width, int height) {
    }

    @Override
    public void onSwitchFirstScreen(String linkMicId) {
        linkMicListAdapter.updateAllItem();
    }

    @Override
    public void onAdjustTeacherLocation(final String linkMicId, final int teacherPos, boolean isNeedSwitchToMain, final Runnable onAdjustFinished) {
        if (isNeedSwitchToMain) {
            linkMicListAdapter.setTeacherViewHolderBindListener(new PLVLWLinkMicListAdapter.OnTeacherSwitchViewBindListener() {
                @Override
                public void onTeacherSwitchViewBind(PLVSwitchViewAnchorLayout teacherSwitchView) {
                    linkMicListAdapter.setInvisibleItemLinkMicId(linkMicId);
                    if (onPLVLinkMicLayoutListener != null) {
                        teacherLocationViewSwitcher = new PLVViewSwitcher();
                        onPLVLinkMicLayoutListener.onChangeTeacherLocation(teacherLocationViewSwitcher, teacherSwitchView);
                        onAdjustFinished.run();
                    }
                    rvLinkMicList.post(new Runnable() {
                        @Override
                        public void run() {
                            linkMicListAdapter.updateInvisibleItem(linkMicId);
                        }
                    });
                }
            });
        } else {
            linkMicListAdapter.updateInvisibleItem(linkMicId);
            onAdjustFinished.run();
        }
    }

    @Override
    public void onSwitchPPTViewLocation(boolean toMainScreen) {
        PLVSwitchViewAnchorLayout firstScreenSwitchView = linkMicListAdapter.getFirstScreenSwitchView();
        //如果当前连麦列表为空，则返回
        if (firstScreenSwitchView == null) {
            return;
        }
        if (onPLVLinkMicLayoutListener != null && onPLVLinkMicLayoutListener.isInPaintMode()) {
            // 画笔模式不响应
            return;
        }
        if (isMediaShowInLinkMicList && linkMicListAdapter.getSwitchViewHasMedia() != null) {
            //ppt此时在连麦列表

            if (linkMicListAdapter.getSwitchViewHasMedia() == firstScreenSwitchView) {
                //当ppt在第一画面
                if (!toMainScreen) {
                    return;
                }
                if (onPLVLinkMicLayoutListener != null) {
                    onPLVLinkMicLayoutListener.onClickSwitchWithMediaOnce(linkMicListAdapter.getSwitchViewHasMedia());
                    linkMicListAdapter.setSwitchViewHasMedia(null);
                }
            } else {
                //当ppt不在第一画面
                if (onPLVLinkMicLayoutListener != null) {
                    onPLVLinkMicLayoutListener.onClickSwitchWithMediaTwice(linkMicListAdapter.getSwitchViewHasMedia(), firstScreenSwitchView);
                    linkMicListAdapter.setSwitchViewHasMedia(firstScreenSwitchView);
                }
            }

        } else {
            //ppt此时在主屏幕
            //如果PPT要切换到主屏幕，返回。
            if (toMainScreen) {
                return;
            }
            //将ppt和连麦列表第一画面切换
            if (onPLVLinkMicLayoutListener != null) {
                onPLVLinkMicLayoutListener.onClickSwitchWithMediaOnce(firstScreenSwitchView);
                linkMicListAdapter.setSwitchViewHasMedia(firstScreenSwitchView);
            }
        }

        isMediaShowInLinkMicList = !toMainScreen;
        setMediaInLinkMicListLinkMicId(isMediaShowInLinkMicList ? String.valueOf(firstScreenSwitchView.getTag(R.id.plvlw_tag_link_mic_id)) : null);
        linkMicListAdapter.updateAllItem();
    }

    @Override
    public void onUpdateLinkMicType(boolean isAudio) {
        linkMicInvitationLayout.setIsOnlyAudio(isAudio);
    }

    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="set、get">
    private void setMediaInLinkMicListLinkMicId(String linkMicId) {
        this.mediaInLinkMicListLinkMicId = linkMicId;
        if (linkMicListAdapter != null) {
            linkMicListAdapter.setMediaInLinkMicListLinkMicId(linkMicId);
        }
    }
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="横竖屏切换">
    @Override
    protected void onConfigurationChanged(Configuration newConfig) {
        if (newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            //切到横屏
            PLVCommonLog.d(TAG, "onConfigurationChanged->landscape");
            if (!curIsLandscape) {
                onLandscape();
            }
            curIsLandscape = true;
        } else if (newConfig.orientation == Configuration.ORIENTATION_PORTRAIT) {
            //切到竖屏
            PLVCommonLog.d(TAG, "onConfigurationChanged->portrait");

            if (curIsLandscape) {
                onPortrait();
            }
            curIsLandscape = false;
        }
    }

    //转到横屏
    @SuppressLint("RtlHardcoded")
    private void onLandscape() {
        updatePushResolution(true);
        //root
        ConstraintLayout.LayoutParams lpOfRoot = (ConstraintLayout.LayoutParams) getLayoutParams();
        lpOfRoot.topToBottom = ConstraintLayout.LayoutParams.UNSET;
        lpOfRoot.topToTop = ConstraintLayout.LayoutParams.PARENT_ID;
        lpOfRoot.bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID;
        lpOfRoot.bottomToTop = ConstraintLayout.LayoutParams.UNSET;
        lpOfRoot.width = LayoutParams.MATCH_PARENT;
        lpOfRoot.height = ConstraintLayout.LayoutParams.MATCH_CONSTRAINT;
        lpOfRoot.rightToRight = ConstraintLayout.LayoutParams.PARENT_ID;
        setLayoutParams(lpOfRoot);

        //rvRoot
        showOrHideLandscapeLayout(isShowLandscapeLayout);

        //rv
        LayoutParams lpOfRv = (LayoutParams) rvLinkMicList.getLayoutParams();
        lpOfRv.gravity = Gravity.LEFT;
        lpOfRv.leftMargin = PLVScreenUtils.dip2px(DP_LAND_LINK_MIC_LIST_MARGIN_LEFT);
        rvLinkMicList.setLayoutParams(lpOfRv);
        //设置vertical排列
        LinearLayoutManager llm = new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false);
        rvLinkMicList.setLayoutManager(llm);
        linkMicListAdapter.setLinearLayoutManager(llm);
        //设置横屏item间隙
        landscapeItemDecoration.setLandscape();
        //设置item显示圆角
        linkMicListAdapter.setShowRoundRect(true);

        //横屏隐藏滑动提示View
        llTryScrollTip.setVisibility(GONE);

        //正在发言
        if (isJoinChannel()) {
            llSpeakingUsers.setVisibility(VISIBLE);
        } else {
            llSpeakingUsers.setVisibility(GONE);
        }
    }

    //转到竖屏
    @SuppressLint("RtlHardcoded")
    private void onPortrait() {
        updatePushResolution(false);
        //root
        ConstraintLayout.LayoutParams lpOfRoot = (ConstraintLayout.LayoutParams) getLayoutParams();
        lpOfRoot.width = LayoutParams.MATCH_PARENT;
        lpOfRoot.height = LayoutParams.WRAP_CONTENT;
        lpOfRoot.topToBottom = ConstraintLayout.LayoutParams.UNSET;
        lpOfRoot.topToTop = ConstraintLayout.LayoutParams.UNSET;
        lpOfRoot.bottomToBottom = ConstraintLayout.LayoutParams.UNSET;
        lpOfRoot.bottomToTop = R.id.plvlw_video_viewstub;
        setLayoutParams(lpOfRoot);

        //rvRoot
        LayoutParams lpOfRvRoot = (LayoutParams) flMediaLinkMicRoot.getLayoutParams();
        lpOfRvRoot.width = ViewGroup.LayoutParams.MATCH_PARENT;
        lpOfRvRoot.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        lpOfRvRoot.gravity = Gravity.LEFT;
        flMediaLinkMicRoot.setLayoutParams(lpOfRvRoot);

        //rv
        LayoutParams lpOfRv = (LayoutParams) rvLinkMicList.getLayoutParams();
        lpOfRv.leftMargin = 0;
        rvLinkMicList.setLayoutParams(lpOfRv);
        //设置horizontal排列
        LinearLayoutManager llm = new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false);
        rvLinkMicList.setLayoutManager(llm);
        linkMicListAdapter.setLinearLayoutManager(llm);
        //移除横屏item间隙
        landscapeItemDecoration.setPortrait();
        //item显示圆角
        linkMicListAdapter.setShowRoundRect(true);

        //正在发言
        llSpeakingUsers.setVisibility(GONE);

        //因为横屏时，连麦控制条是随着播放器皮肤一起显示和隐藏的，可能隐藏了，但是竖屏的时候连麦控制条要一直保持显示。
        //竖屏时，如果讲师打开了连麦，就显示连麦控制条
        if (linkMicPresenter.isTeacherOpenLinkMic()) {
            linkMicControlBar.show();
        }
    }

    private void updatePushResolution(boolean isLandscape) {
        if (linkMicPresenter != null) {
            linkMicPresenter.setPushPictureResolutionType(isLandscape || USE_LANDSCAPE_RESOLUTION ?
                    PLVLinkMicConstant.PushPictureResolution.RESOLUTION_LANDSCAPE :
                    PLVLinkMicConstant.PushPictureResolution.RESOLUTION_PORTRAIT);
        }
    }
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="RecyclerView相关">
    private int getRvScrolledXOffset() {
        LinearLayoutManager layoutManager = (LinearLayoutManager) rvLinkMicList.getLayoutManager();
        int position = layoutManager.findFirstVisibleItemPosition();
        View firstVisiableChildView = layoutManager.findViewByPosition(position);
        if (firstVisiableChildView == null) {
            return 0;
        }
        int itemWidth = firstVisiableChildView.getWidth();
        return (position) * itemWidth - firstVisiableChildView.getLeft();
    }
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="操作横屏RTC列表">
    //横屏RTC列表 - 初始化显示或隐藏
    private void initShouldShowLandscapeRTCLayout() {
        switch (liveChannelType) {
            case PPT:
                //三分屏下，由于有PPT，因此横屏总是显示RTC列表
                changeShowOrHideLandscapeLayoutState(true);
                break;
            case ALONE:
                //纯视频下，初始化时RTC列表没人，因此隐藏横屏RTC列表
                changeShowOrHideLandscapeLayoutState(false);
                break;
        }
    }

    //横屏RTC列表 - 显示或隐藏
    private void tryShowOrHideLandscapeRTCLayout(boolean show) {
        if (show) {
            //纯视频下，如果不止讲师一个人，那么显示横屏RTC列表
            if (liveChannelType == PLVLiveChannelType.ALONE && linkMicPresenter.getRTCListSize() > 1) {
                changeShowOrHideLandscapeLayoutState(true);
            }
        } else {
            //纯视频下，如果只有讲师一个人，那么隐藏横屏RTC列表
            if (liveChannelType == PLVLiveChannelType.ALONE && linkMicPresenter.getRTCListSize() <= 1) {
                changeShowOrHideLandscapeLayoutState(false);
            }
        }
    }

    //横屏RTC列表 - 设置layout params
    private void showOrHideLandscapeLayout(boolean show) {
        //rvRoot
        LayoutParams lpOfRvRoot = (LayoutParams) flMediaLinkMicRoot.getLayoutParams();
        lpOfRvRoot.width = show ? landscapeWidth : 0;
        lpOfRvRoot.height = ViewGroup.LayoutParams.MATCH_PARENT;
        lpOfRvRoot.gravity = Gravity.RIGHT;
        flMediaLinkMicRoot.setLayoutParams(lpOfRvRoot);
    }

    //横屏RTC列表 - 回调和改变状态
    private void changeShowOrHideLandscapeLayoutState(boolean show) {
        onPLVLinkMicLayoutListener.onShowLandscapeRTCLayout(show);
        //只有横屏的时候才去调用，竖屏的时候不要再调用了。
        if (curIsLandscape) {
            showOrHideLandscapeLayout(show);
        }
        isShowLandscapeLayout = show;
    }


// </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="内部类 - 注解-TryScrollViewStateType">
    @Retention(RetentionPolicy.SOURCE)
    @IntDef({
            TRY_SCROLL_VIEW_STATE_VISIBLE,
            TRY_SCROLL_VIEW_STATE_INVISIBLE_BY_LACK,
            TRY_SCROLL_VIEW_STATE_INVISIBLE_BY_SCROLLED
    })
    public @interface TryScrollViewStateType {/**/
    }
// </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="数据订阅 - 仅音频模式信息">

    private void observeOnAudioState(final IPLVLiveRoomDataManager liveRoomDataManager) {
        //监听 直播间是否是仅音频模式
        liveRoomDataManager.getIsOnlyAudioEnabled().observe((LifecycleOwner) getContext(), new Observer<Boolean>() {
            @Override
            public void onChanged(@Nullable Boolean onlyAudio) {
                if(onlyAudio == null){
                    onlyAudio = false;
                }
                ArrayList<String> permissions = new ArrayList<>();
                permissions.add(Manifest.permission.RECORD_AUDIO);
                if(!onlyAudio){
                    permissions.add(Manifest.permission.CAMERA);
                }
                linkMicPresenter.resetRequestPermissionList(permissions);
                if(linkMicListAdapter != null){
                    linkMicListAdapter.setOnlyAudio(onlyAudio);
                    linkMicListAdapter.updateTeacherCoverImage();
                }
            }
        });

        //封面图
        liveRoomDataManager.getClassDetailVO().observe((LifecycleOwner) getContext(), new Observer<PLVStatefulData<PolyvLiveClassDetailVO>>() {
            @Override
            public void onChanged(@Nullable PLVStatefulData<PolyvLiveClassDetailVO> polyvLiveClassDetailVOPLVStatefulData) {
                liveRoomDataManager.getClassDetailVO().removeObserver(this);
                if (polyvLiveClassDetailVOPLVStatefulData == null || !polyvLiveClassDetailVOPLVStatefulData.isSuccess()) {
                    return;
                }
                PLVLiveClassDetailVO liveClassDetail = polyvLiveClassDetailVOPLVStatefulData.getData();
                if (liveClassDetail == null || liveClassDetail.getData() == null) {
                    return;
                }

                String coverImage = liveClassDetail.getData().getSplashImg();
                if(linkMicListAdapter != null){
                    linkMicListAdapter.setCoverImage(coverImage);
                    linkMicListAdapter.updateTeacherCoverImage();
                }
            }
        });
    }
    // </editor-fold >

    /**
     * 将同一份连麦状态分发给页面工具栏和横屏播放器工具栏。
     * 两个控制条各自保留点击入口，但状态更新始终同步。
     */
    private static class PLVLWLinkMicControlBarGroup implements IPLVLWLinkMicControlBar {
        private final List<IPLVLWLinkMicControlBar> controlBars = new ArrayList<>();

        void addControlBar(IPLVLWLinkMicControlBar controlBar) {
            if (controlBar != null && !controlBars.contains(controlBar)) {
                controlBars.add(controlBar);
            }
        }

        @Override
        public void init(IPLVLiveRoomDataManager liveRoomDataManager) {
            for (IPLVLWLinkMicControlBar controlBar : controlBars) {
                controlBar.init(liveRoomDataManager);
            }
        }

        @Override
        public void setOnPLCLinkMicControlBarListener(OnPLCLinkMicControlBarListener listener) {
            for (IPLVLWLinkMicControlBar controlBar : controlBars) {
                controlBar.setOnPLCLinkMicControlBarListener(listener);
            }
        }

        @Override
        public void setIsTeacherOpenLinkMic(boolean isTeacherOpenLinkMic) {
            for (IPLVLWLinkMicControlBar controlBar : controlBars) {
                controlBar.setIsTeacherOpenLinkMic(isTeacherOpenLinkMic);
            }
        }

        @Override
        public void setCameraOpenOrClose(boolean toOpen) {
            for (IPLVLWLinkMicControlBar controlBar : controlBars) {
                controlBar.setCameraOpenOrClose(toOpen);
            }
        }

        @Override
        public void setMicrophoneOpenOrClose(boolean toOpen) {
            for (IPLVLWLinkMicControlBar controlBar : controlBars) {
                controlBar.setMicrophoneOpenOrClose(toOpen);
            }
        }

        @Override
        public void setJoinLinkMicSuccess() {
            for (IPLVLWLinkMicControlBar controlBar : controlBars) {
                controlBar.setJoinLinkMicSuccess();
            }
        }

        void setRequestingJoinLinkMic() {
            for (IPLVLWLinkMicControlBar controlBar : controlBars) {
                if (controlBar instanceof PLVLWLinkMicControlLayout) {
                    ((PLVLWLinkMicControlLayout) controlBar).setRequestingJoinLinkMic();
                }
            }
        }

        @Override
        public void setLeaveLinkMic() {
            for (IPLVLWLinkMicControlBar controlBar : controlBars) {
                controlBar.setLeaveLinkMic();
            }
        }

        @Override
        public void updateIsAudioWidth(boolean isAudio) {
            for (IPLVLWLinkMicControlBar controlBar : controlBars) {
                controlBar.updateIsAudioWidth(isAudio);
            }
        }

        @Override
        public void setAudioState(boolean isAudio) {
            for (IPLVLWLinkMicControlBar controlBar : controlBars) {
                controlBar.setAudioState(isAudio);
            }
        }

        @Override
        public void updateLinkMicQueueOrder(int orderIndex) {
            for (IPLVLWLinkMicControlBar controlBar : controlBars) {
                controlBar.updateLinkMicQueueOrder(orderIndex);
            }
        }

        @Override
        public void onLinkMicMemberReachLimit() {
            for (IPLVLWLinkMicControlBar controlBar : controlBars) {
                controlBar.onLinkMicMemberReachLimit();
            }
        }

        @Override
        public void show() {
            for (IPLVLWLinkMicControlBar controlBar : controlBars) {
                controlBar.show();
            }
        }

        @Override
        public void hide() {
            for (IPLVLWLinkMicControlBar controlBar : controlBars) {
                controlBar.hide();
            }
        }
    }
}
