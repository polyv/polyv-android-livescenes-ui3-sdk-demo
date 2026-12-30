package com.easefun.polyv.livewatch.modules.player.danmu;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.content.Context;
import android.support.annotation.NonNull;
import android.view.View;

import com.easefun.polyv.livecommon.module.utils.rotaion.PLVOrientationManager;
import com.plv.thirdpart.blankj.utilcode.util.ScreenUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 弹幕包装器
 * <p>
 * DanmuController可见性：1.由横竖屏结合开发者竖屏开关决定。2.用户点击Danmu按钮决定
 * Danmu按钮可见性：由服务端开关决定。
 */
public class PLVLWDanmuWrapper {
    //弹幕按钮是否被打开
    boolean isDanmuToggleOpen = true;
    //弹幕竖屏开关(竖屏是否显示弹幕)
    boolean isEnableDanmuInPortrait = true;
    //弹幕在服务端的开关
    boolean isServerDanmuOpen = false;

    //弹幕控制器
    IPLVLWDanmuController danmuController;
    //anchorView
    View anchorView;
    //横屏弹幕开关按钮
    List<View> danmuSwitchLandViews = new ArrayList<>();
    //横屏弹幕设置
    List<View> danmuSettingLandViews = new ArrayList<>();


    //页面方向改变监听器
    PLVOrientationManager.OnConfigurationChangedListener onConfigurationChangedListener;

    public PLVLWDanmuWrapper(@NonNull final View anchorView) {
        this.anchorView = anchorView;
        this.onConfigurationChangedListener = new PLVOrientationManager.OnConfigurationChangedListener() {
            @Override
            public void onCall(Context context, boolean isLandscape) {
                if (context == anchorView.getContext()) {
                    postRefreshDanmuStatus();
                }
            }
        };
        PLVOrientationManager.getInstance().addOnConfigurationChangedListener(onConfigurationChangedListener);
    }

    public void setDanmuController(@NonNull IPLVLWDanmuController danmuController) {
        this.danmuController = danmuController;
        init();
    }

    public void addDanmuSwitchLandView(@NonNull View danmuSwitchLandView) {
        if (this.danmuSwitchLandViews.contains(danmuSwitchLandView)) {
            return;
        }
        this.danmuSwitchLandViews.add(danmuSwitchLandView);
        init();
    }

    public void addDanmuSwitchSettingView(@NonNull View danmuSettingLandView) {
        if (this.danmuSettingLandViews.contains(danmuSettingLandView)) {
            return;
        }
        this.danmuSettingLandViews.add(danmuSettingLandView);
    }

    void init() {
        anchorView.post(new Runnable() {
            @Override
            public void run() {
                setupToggleDanmuStatus();
                refreshDanmuStatus();
            }
        });
    }

    public void release() {
        PLVOrientationManager.getInstance().removeOnConfigurationChangedListener(onConfigurationChangedListener);
    }

    // <editor-fold defaultstate="collapsed" desc="弹幕toggle">
    public void toggleDanmu() {
        isDanmuToggleOpen = !isDanmuToggleOpen;
        setupToggleDanmuStatus();
    }

    void setupToggleDanmuStatus() {
        if (danmuSwitchLandViews != null) {
            for (View danmuSwitchLandView : danmuSwitchLandViews) {
                danmuSwitchLandView.setSelected(!isDanmuToggleOpen);//select false -> open
            }
        }
        if (isDanmuToggleOpen && isServerDanmuOpen) {
            if (danmuController != null) {
                danmuController.show();
            }
        } else {
            if (danmuController != null) {
                danmuController.hide();
            }
        }
    }

    // </editor-fold>

    public void setOnServerDanmuOpen(boolean isServerDanmuOpen) {
        this.isServerDanmuOpen = isServerDanmuOpen;
        refreshDanmuStatus();
    }

    /**
     * 在竖屏下也显示弹幕（默认不显示）
     */
    public void enableDanmuInPortrait() {
        isEnableDanmuInPortrait = true;
        refreshDanmuStatus();
    }

    public void postRefreshDanmuStatus() {
        anchorView.post(new Runnable() {
            @Override
            public void run() {
                refreshDanmuStatus();
            }
        });
    }

    public void refreshDanmuStatus() {
        if (isServerDanmuOpen) {
            if (danmuSwitchLandViews != null) {
                for (View danmuSwitchLandView : danmuSwitchLandViews) {
                    danmuSwitchLandView.setVisibility(VISIBLE);
                }
            }
            if(danmuSettingLandViews != null) {
                boolean isSelected = false;
                if (danmuSwitchLandViews != null &&danmuSwitchLandViews.size() > 0) {
                    isSelected = danmuSwitchLandViews.get(0).isSelected();
                }
                for (View danmuSettingLandView : danmuSettingLandViews) {
                    danmuSettingLandView.setVisibility(!isSelected ? View.VISIBLE : View.GONE);
                }
            }
            if (isEnableDanmuInPortrait) {
                if (isDanmuToggleOpen) {
                    if (danmuController != null) {
                        danmuController.show();
                    }
                } else {
                    if (danmuController != null) {
                        danmuController.hide();
                    }
                }
            } else {
                if (ScreenUtils.isPortrait()) {
                    if (danmuController != null) {
                        danmuController.hide();
                    }
                } else {
                    if (isDanmuToggleOpen) {
                        if (danmuController != null) {
                            danmuController.show();
                        }
                    } else {
                        if (danmuController != null) {
                            danmuController.hide();
                        }
                    }
                }
            }
        } else {
            //后台弹幕关闭
            if (danmuController != null) {
                danmuController.hide();
            }
            if (danmuSwitchLandViews != null) {
                for (View danmuSwitchLandView : danmuSwitchLandViews) {
                    danmuSwitchLandView.setVisibility(GONE);
                }
            }
        }
    }


    public void setDanmuSpeed(int speed) {
        if(danmuController != null){
            danmuController.setDanmuSpeed(speed);
        }
    }

    /**
     * 弹幕切换按钮点击回调
     *
     * @param v danmuView
     */
    public void dispatchDanmuSwitchOnClicked(View v) {
        this.toggleDanmu();
    }
}
