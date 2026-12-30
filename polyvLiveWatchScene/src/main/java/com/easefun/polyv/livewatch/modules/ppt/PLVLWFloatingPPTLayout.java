package com.easefun.polyv.livewatch.modules.ppt;

import android.annotation.SuppressLint;
import android.arch.lifecycle.LifecycleOwner;
import android.arch.lifecycle.Observer;
import android.content.Context;
import android.content.res.Configuration;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.easefun.polyv.livecommon.module.config.PLVLiveScene;
import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager;
import com.easefun.polyv.livecommon.module.modules.ppt.contract.IPLVLiveFloatingContract;
import com.easefun.polyv.livecommon.module.modules.ppt.presenter.PLVLiveFloatingPresenter;
import com.easefun.polyv.livecommon.module.utils.layout.PLVFrameLayout;
import com.easefun.polyv.livecommon.ui.widget.PLVSwitchViewAnchorLayout;
import com.easefun.polyv.livecommon.ui.widget.PLVTouchFloatingView;
import com.easefun.polyv.livecommon.ui.widget.roundview.PLVRoundRectLayout;
import com.easefun.polyv.livewatch.R;
import com.plv.foundationsdk.PLVChannelKey;
import com.plv.foundationsdk.log.PLVCommonLog;
import com.plv.foundationsdk.utils.PLVScreenUtils;
import com.plv.livescenes.linkmic.manager.PLVLinkMicConfig;
import com.plv.thirdpart.blankj.utilcode.util.ScreenUtils;

/**
 * date: 2020/8/6
 * author: hwj
 * description: 悬浮PPT布局，包裹着[PLVLWPPTView]，并将其变成可悬浮移动的小窗
 */
public class PLVLWFloatingPPTLayout extends PLVFrameLayout implements IPLVLiveFloatingContract.IPLVLiveFloatingView, IPLVLWFloatingPPTLayout {

    // <editor-fold defaultstate="collapsed" desc="变量">
    private static final String TAG = PLVLWFloatingPPTLayout.class.getSimpleName();

    //悬浮窗竖屏尺寸
    private static final int DP_FLOATING_PPT_WIDTH_PORT = 176; // 横向
    private static final int DP_FLOATING_PPT_HEIGHT_PORT = 100; // 横向
    private static final int DP_FLOATING_PPT_WIDTH_PORT_VER = 90; // 竖向
    private static final int DP_FLOATING_PPT_HEIGHT_PORT_VER = 120; // 竖向
    //悬浮窗横屏尺寸
    private static final int DP_FLOATING_PPT_WIDTH_LAND = 202; // 横向
    private static final int DP_FLOATING_PPT_HEIGHT_LAND = 114; // 横向
    private static final int DP_FLOATING_PPT_WIDTH_LAND_VER = 102; // 竖向
    private static final int DP_FLOATING_PPT_HEIGHT_LAND_VER = 136; // 竖向
    //初始化位置->竖屏margin top
    private static final int DP_ORIGIN_MARGIN_TOP_PORTRAIT = 373;
    //初始化位置->横屏margin top
    private static final int DP_ORIGIN_MARGIN_TOP_LANDSCAPE = 16;
    //初始化位置->横屏margin right
    private static final int DP_ORIGIN_MARGIN_RIGHT_LANDSCAPE = 16;

    /**** View ****/
    //ppt
    private IPLVLWPPTView pptView;
    //悬浮窗  [PLVTouchFloatingView]是在他的父布局中可以移动，因此他的父布局要铺满全屏
    private PLVTouchFloatingView floatingView;
    //讲师名字
    private TextView tvTeacherName;
    //侧边按钮
    private ImageView ivSide;
    //要切换出去的SwitchView
    private PLVSwitchViewAnchorLayout switchViewAnchorLayout;
    private PLVRoundRectLayout floatingContainer;
    private ViewGroup floatingContent;
    private ViewGroup floatingController;
    private ImageView floatingFullIv;
    private ImageView playPauseIv;
    private ImageView refreshIv;
    private ImageView changeLocationIv;
    private ImageView micIv;

    private int playPauseButtonVisibility = View.VISIBLE;

    //服务端的ppt开关
    private boolean isServerEnablePPT = false;
    // 是否正在无延迟观看
    private boolean isLowLatencyWatch;

    //Listener
    private OnClickListener onFloatingViewClickListener;
    private IPLVOnClickCloseFloatingView onClickCloseListener;

    //Presenter
    private IPLVLiveFloatingContract.IPLVLiveFloatingPresenter presenter;

    private boolean isPPTChannelType;
    private PLVChannelKey channelKey;
    private String channelId;
    // 是否竖向视频
    private boolean isVertical = false;
    private boolean isPackUp = false;
    private int videoWidth;
    private int videoHeight;
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="构造器">
    public PLVLWFloatingPPTLayout(@NonNull Context context) {
        this(context, null);
    }

    public PLVLWFloatingPPTLayout(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public PLVLWFloatingPPTLayout(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView();
    }

    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="初始化View">

    //初始化View
    private void initView() {
        //add View
        LayoutInflater.from(getContext()).inflate(R.layout.plvlw_ppt_floating_layout, this, true);
        //find view
        pptView = findViewById(R.id.plvlw_ppt_ppt_view);
        floatingView = findViewById(R.id.plvlw_ppt_floating_view);
        switchViewAnchorLayout = findViewById(R.id.plvlw_ppt_switch_view_anchor);
        tvTeacherName = findViewById(R.id.plvlw_ppt_teacher_name);
        ivSide = findViewById(R.id.plvlw_ppt_iv_side);
        floatingContainer = findViewById(R.id.plvlw_ppt_floating_container);
        floatingContent = findViewById(R.id.plvlw_ppt_floating_content);
        floatingController = findViewById(R.id.plvlw_ppt_floating_controller);
        floatingFullIv = findViewById(R.id.plvlw_ppt_floating_full);
        playPauseIv = findViewById(R.id.plvlw_ppt_iv_play_pause);
        refreshIv = findViewById(R.id.plvlw_ppt_iv_refresh);
        changeLocationIv = findViewById(R.id.plvlw_ppt_iv_change_location);
        micIv = findViewById(R.id.plvlw_ppt_mic_iv);

        //设置初始化位置
        int screenWidth = Math.min(ScreenUtils.getScreenWidth(), ScreenUtils.getScreenHeight());
        int screenHeight = Math.max(ScreenUtils.getScreenWidth(), ScreenUtils.getScreenHeight());
        floatingView.setInitLocation(
                screenWidth - PLVScreenUtils.dip2px(DP_FLOATING_PPT_WIDTH_PORT),
                PLVScreenUtils.dip2px(DP_ORIGIN_MARGIN_TOP_PORTRAIT),
                screenHeight - PLVScreenUtils.dip2px(DP_FLOATING_PPT_WIDTH_LAND) - PLVScreenUtils.dip2px(DP_ORIGIN_MARGIN_RIGHT_LANDSCAPE),
                PLVScreenUtils.dip2px(DP_ORIGIN_MARGIN_TOP_LANDSCAPE)
        );
        floatingView.setIsInterceptTouchEvent(false);
        //设置点击监听器
        setClickListener();
    }

    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="初始化数据">
    //初始化数据
    private void initData() {
        presenter = new PLVLiveFloatingPresenter();
        presenter.init(this, channelKey);
    }
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="对外API - 外部直接调用的方法">
    @Override
    public String tag() {
        return "floating_ppt";
    }

    @Override
    public void onInit(@NonNull IPLVLiveRoomDataManager liveRoomDataManager) {
        isPPTChannelType = liveRoomDataManager.getConfig().isPPTChannelType();
        channelKey = liveRoomDataManager.getConfig().getChannelKey();
        channelId = liveRoomDataManager.getConfig().getChannelId();
        isLowLatencyWatch = PLVLinkMicConfig.getInstance(channelId).isLowLatencyWatchEnabled();

        //设置初始化屏幕方向
        isVertical = liveRoomDataManager.getLiveScene() == PLVLiveScene.PORTRAIT;
        if (ScreenUtils.isLandscape()) {
            setLandscape();
        } else {
            setPortrait();
        }

        initData();
        pptView.init(liveRoomDataManager);
        observe();
    }

    @Override
    public void onRelease() {
        destroy();
    }

    @Override
    public void setServerEnablePPT(boolean enable) {
        isServerEnablePPT = enable;
        if (enable) {
            show();
        } else {
            hide();
        }
    }

    @Override
    public void setIsLowLatencyWatch(boolean isLowLatencyWatch) {
        this.isLowLatencyWatch = isLowLatencyWatch;
        if (getPPTView() != null) {
            getPPTView().setIsLowLatencyWatch(isLowLatencyWatch);
        }
    }

    @Override
    public void show() {
        PLVCommonLog.d(TAG, "show");
        final boolean isRtcWatching = PLVLinkMicConfig.getInstance(channelId).isLowLatencyPureRtcWatch() && isLowLatencyWatch;
        if (isServerEnablePPT && !isRtcWatching && isPPTChannelType) {
            setVisibility(VISIBLE);
        }
    }

    @Override
    public void hide() {
        PLVCommonLog.d(TAG, "hide");
        setVisibility(GONE);
    }

    @Override
    public boolean isPPTInFloatingLayout() {
        return floatingView.findViewById(R.id.plvlw_ppt_ppt_view) != null;
    }

    @Override
    public IPLVLWPPTView getPPTView() {
        if (pptView == null) {
            PLVCommonLog.w(TAG, "getPPTView return null");
        }
        return pptView;
    }

    @Override
    public void setOnFloatingViewClickListener(OnClickListener li) {
        this.onFloatingViewClickListener = li;
    }

    @Override
    public void setOnClickCloseListener(IPLVOnClickCloseFloatingView onClickCloseListener) {
        this.onClickCloseListener = onClickCloseListener;
    }

    @Override
    public PLVSwitchViewAnchorLayout getPPTSwitchView() {
        return switchViewAnchorLayout;
    }

    private void destroy() {
        presenter.destroy();
        pptView.destroy();
    }
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="IPLVLiveFloatingView实现">
    @Override
    public void updateTeacherInfo(String actor, String nick) {
//        String name = actor + "-" + nick;
//        tvTeacherName.setText(name);
    }
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="处理屏幕旋转">
    @Override
    protected void onConfigurationChanged(final Configuration newConfig) {
        // 延迟100毫秒执行，避免在横竖屏切换时浮窗位置不正确
        postDelayed(new Runnable() {
            @Override
            public void run() {
                if (newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE) {
                    setLandscape();
                } else {
                    setPortrait();
                }
            }
        }, 100);
    }

    private void setLandscape() {
        ViewGroup.LayoutParams lpOfFloating = floatingView.getLayoutParams();
        lpOfFloating.width = PLVScreenUtils.dip2px(isVertical ? DP_FLOATING_PPT_WIDTH_LAND_VER : DP_FLOATING_PPT_WIDTH_LAND);
        lpOfFloating.height = PLVScreenUtils.dip2px(isVertical ? DP_FLOATING_PPT_HEIGHT_LAND_VER: DP_FLOATING_PPT_HEIGHT_LAND);
        if (!isPPTInFloatingLayout()) {
            if (videoWidth > 0 && videoHeight > 0) {
                float videoAspectRatio = (float) videoWidth / videoHeight;
                float currentAspectRatio = (float) lpOfFloating.width / lpOfFloating.height;
                if (Math.abs(videoAspectRatio - currentAspectRatio) > 0.01f) {
                    lpOfFloating.height = (int) (lpOfFloating.width / videoAspectRatio);
                }
            }
        }
        floatingView.setLayoutParams(lpOfFloating);
        floatingView.checkAlign();
        if (isPackUp) {
            packUp();
        }
    }

    private void setPortrait() {
        ViewGroup.LayoutParams lpOfFloating = floatingView.getLayoutParams();
        lpOfFloating.width = PLVScreenUtils.dip2px(isVertical ? DP_FLOATING_PPT_WIDTH_PORT_VER : DP_FLOATING_PPT_WIDTH_PORT);
        lpOfFloating.height = PLVScreenUtils.dip2px(isVertical ? DP_FLOATING_PPT_HEIGHT_PORT_VER : DP_FLOATING_PPT_HEIGHT_PORT);
        if (!isPPTInFloatingLayout()) {
            if (videoWidth > 0 && videoHeight > 0) {
                float videoAspectRatio = (float) videoWidth / videoHeight;
                float currentInverseAspectRatio = (float) lpOfFloating.height / lpOfFloating.width;
                float videoInverseAspectRatio = 1f / videoAspectRatio;
                if (Math.abs(videoInverseAspectRatio - currentInverseAspectRatio) > 0.01f) {
                    lpOfFloating.width = (int) (lpOfFloating.height * videoAspectRatio);
                }
            }
        }
        floatingView.setLayoutParams(lpOfFloating);
        floatingView.checkAlign();
        if (isPackUp) {
            packUp();
        }
    }

    private void setPackUp() {
        ViewGroup.LayoutParams lpOfFloating = floatingView.getLayoutParams();
        lpOfFloating.width = PLVScreenUtils.dip2px(18);
        floatingView.setLayoutParams(lpOfFloating);
    }

    private void packUp() {
        this.isPackUp = true;
        floatingContainer.setRoundMode(PLVRoundRectLayout.MODE_LEFT);
        floatingContainer.setBackgroundResource(R.drawable.plvlw_ppt_floating_ly_bg);
        floatingContent.setVisibility(View.GONE);
        floatingFullIv.setVisibility(View.VISIBLE);
        setPackUp();
        floatingView.packUp();
    }

    private void recover() {
        this.isPackUp = false;
        floatingContainer.setRoundMode(PLVRoundRectLayout.MODE_ALL);
        floatingContainer.setBackgroundColor(getResources().getColor(R.color.plvlw_neutral_light_black));
        floatingContent.setVisibility(View.VISIBLE);
        floatingFullIv.setVisibility(View.GONE);
        if (ScreenUtils.isPortrait()) {
            setPortrait();
        } else {
            setLandscape();
        }
        floatingView.recover();
    }
// </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="onClick">
    @SuppressLint("ClickableViewAccessibility")
    private void setClickListener() {
        ivSide.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                packUp();
            }
        });

        switchViewAnchorLayout.setOnSwitchListener(new PLVSwitchViewAnchorLayout.IPLVSwitchViewAnchorLayoutListener() {
            @Override
            protected void onSwitchBackAfter() {
                View childOfAnchor;
                try {
                    childOfAnchor = switchViewAnchorLayout.getSwitchView();
                } catch (IllegalAccessException e) {
                    PLVCommonLog.exception(e);
                    return;
                }
                if (childOfAnchor == pptView) {
                    if (changeLocationIv.getVisibility() == VISIBLE) {
                        clickedPPTController();
                    } else {
                        defaultPPTController();
                    }
                    if (ScreenUtils.isPortrait()) {
                        setPortrait();
                    } else {
                        setLandscape();
                    }
                }
            }

            @Override
            protected void onSwitchElsewhereAfter() {
                View childOfAnchor;
                try {
                    childOfAnchor = switchViewAnchorLayout.getSwitchView();
                } catch (IllegalAccessException e) {
                    PLVCommonLog.exception(e);
                    return;
                }
                if (childOfAnchor != pptView) {
                    if (changeLocationIv.getVisibility() == VISIBLE) {
                        clickedVideoController();
                    } else {
                        defaultVideoController();
                    }
                    if (ScreenUtils.isPortrait()) {
                        setPortrait();
                    } else {
                        setLandscape();
                    }
                }
            }
        });

        playPauseIv.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                liveRoomDataManager.getLayoutHost().playPauseButtonClick.postValue(v);
            }
        });

        refreshIv.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                liveRoomDataManager.getLayoutHost().refreshButtonClick.postValue(v);
            }
        });

        changeLocationIv.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (onFloatingViewClickListener != null) {
                    onFloatingViewClickListener.onClick(floatingView);
                }
            }
        });

        //设置悬浮窗点击事件监听器，让外界监听悬浮窗的点击事件。注意，不可设置OnClickListener，否则将拦截事件，导致PPT收不到事件，无法做出画笔动作。
        final GestureDetector gestureDetector = new GestureDetector(getContext(), new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onSingleTapUp(MotionEvent e) {
                if (floatingFullIv.getVisibility() == VISIBLE) {
                    recover();
                } else {
                    if (isPPTInFloatingLayout()) {
                        if (changeLocationIv.getVisibility() == VISIBLE) {
                            defaultPPTController();
                        } else {
                            clickedPPTController();
                        }
                    } else {
                        if (changeLocationIv.getVisibility() == VISIBLE) {
                            defaultVideoController();
                        } else {
                            clickedVideoController();
                        }
                    }
                }
                return true;
            }
        });
        floatingView.setOnTouchListener(new OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                gestureDetector.onTouchEvent(event);
                return false;
            }
        });
    }
    // </editor-fold>

    // <editor-folder defaultstate="collapsed" desc="内部方法">
    private void defaultPPTController() {
        hideController();
    }

    private void hideController() {
        for (int i = 0; i < floatingController.getChildCount(); i++) {
            View child = floatingController.getChildAt(i);
            child.setVisibility(View.GONE);
        }
    }

    private void clickedPPTController() {
        for (int i = 0; i < floatingController.getChildCount(); i++) {
            View child = floatingController.getChildAt(i);
            if (child == ivSide || child == changeLocationIv) {
                child.setVisibility(View.VISIBLE);
            } else {
                child.setVisibility(View.GONE);
            }
        }
    }

    private void defaultVideoController() {
        for (int i = 0; i < floatingController.getChildCount(); i++) {
            View child = floatingController.getChildAt(i);
            if (child == micIv || child == tvTeacherName) {
                if (liveRoomDataManager.getConfig().isLive()) {
                    child.setVisibility(View.VISIBLE);
                } else {
                    child.setVisibility(View.GONE);
                }
            } else {
                child.setVisibility(View.GONE);
            }
        }
    }

    private void clickedVideoController() {
        for (int i = 0; i < floatingController.getChildCount(); i++) {
            View child = floatingController.getChildAt(i);
            if (child == micIv || child == tvTeacherName) {
                child.setVisibility(View.GONE);
            } else if (child == playPauseIv) {
                child.setVisibility(playPauseButtonVisibility);
            } else {
                if (switchViewAnchorLayout.getWidth() < switchViewAnchorLayout.getHeight() || !liveRoomDataManager.getConfig().isLive()) {
                    if (child == refreshIv) {
                        child.setVisibility(View.GONE);
                        continue;
                    }
                }
                child.setVisibility(View.VISIBLE);
            }
        }
    }

    private void observe() {
        liveRoomDataManager.getLayoutHost().playPauseButton.observe((LifecycleOwner) getContext(), new Observer<View>() {
            @Override
            public void onChanged(@Nullable View view) {
                if (view != null) {
                    playPauseButtonVisibility = view.getVisibility();
                    if (changeLocationIv.getVisibility() == View.VISIBLE && !isPPTInFloatingLayout()) {
                        playPauseIv.setVisibility(playPauseButtonVisibility);
                    }
                    playPauseIv.setSelected(view.isSelected());
                }
            }
        });
        liveRoomDataManager.getLayoutHost().videoSize.observe((LifecycleOwner) getContext(), new Observer<int[]>() {
            @Override
            public void onChanged(@Nullable int[] ints) {
                if (ints != null && ints.length > 1) {
                    PLVLWFloatingPPTLayout.this.isVertical = ints[1] > ints[0];
                    videoWidth = ints[0];
                    videoHeight = ints[1];
                    if (ScreenUtils.isPortrait()) {
                        setPortrait();
                    } else {
                        setLandscape();
                    }
                    // 更新刷新按钮
                    post(new Runnable() {
                        @Override
                        public void run() {
                            if (!isPPTInFloatingLayout()) {
                                if (changeLocationIv.getVisibility() == VISIBLE) {
                                    clickedVideoController();
                                }
                            }
                        }
                    });
                }
            }
        });
    }
    // </editor-folder>
}
