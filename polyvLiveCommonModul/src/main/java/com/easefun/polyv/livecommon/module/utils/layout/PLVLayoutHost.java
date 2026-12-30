package com.easefun.polyv.livecommon.module.utils.layout;

import android.arch.lifecycle.LifecycleOwner;
import android.arch.lifecycle.MutableLiveData;
import android.content.Context;
import android.content.Intent;
import android.util.Pair;
import android.util.SparseArray;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class PLVLayoutHost {
    private final List<IPLVBaseLayout> layouts = new CopyOnWriteArrayList<>();
    private final SparseArray<BackPressedHandler> handlers = new SparseArray<>();
    private Context context;
    // 播放器位置
    public MutableLiveData<int[]> playerLocation;
    // 视频宽高
    public MutableLiveData<int[]> videoSize;
    // 横屏控制栏
    public MutableLiveData<View> landscapeControlBar;
    // 控制栏的暂停播放按钮
    public MutableLiveData<View> playPauseButton;
    // 播放暂停按钮点击
    public MutableLiveData<View> playPauseButtonClick;
    // 刷新按钮点击
    public MutableLiveData<View> refreshButtonClick;
    // 连麦布局显隐状态
    public MutableLiveData<Boolean> isLinkMicLayoutVisible;
    // 连麦讲师是否在主屏
    public MutableLiveData<Boolean> isTeacherInMainScreen;
    // 回放列表呼出按钮是否应该显示
    public MutableLiveData<Boolean> isShowPlaybackListButton;
    // 呼出回放列表
    public MutableLiveData<Object> showPlaybackListLayout;
    // 提交弹幕
    public MutableLiveData<Pair<CharSequence, Boolean>> submitDanmu;

    public static void setupViewLocation(View view, int[] ints) {
        if (view == null || view.getLayoutParams() == null || ints == null) return;
        ViewGroup.MarginLayoutParams vlp = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
        vlp.width = ints[2];
        vlp.height = ints[3];
        vlp.topMargin = ints[1];
        view.setLayoutParams(vlp);
    }

    public void init(Context context) {
        this.context = context;

        playerLocation = new MutableLiveData<>();
        videoSize = new MutableLiveData<>();
        landscapeControlBar = new MutableLiveData<>();
        playPauseButton = new MutableLiveData<>();
        playPauseButtonClick = new MutableLiveData<>();
        refreshButtonClick = new MutableLiveData<>();
        isLinkMicLayoutVisible = new MutableLiveData<>();
        isTeacherInMainScreen = new MutableLiveData<>();
        isShowPlaybackListButton = new MutableLiveData<>();
        showPlaybackListLayout = new MutableLiveData<>();
        submitDanmu = new MutableLiveData<>();
    }

    public void reset() {
        playerLocation.removeObservers((LifecycleOwner) context);
        videoSize.removeObservers((LifecycleOwner) context);
        landscapeControlBar.removeObservers((LifecycleOwner) context);
        playPauseButton.removeObservers((LifecycleOwner) context);
        playPauseButtonClick.removeObservers((LifecycleOwner) context);
        refreshButtonClick.removeObservers((LifecycleOwner) context);
        isLinkMicLayoutVisible.removeObservers((LifecycleOwner) context);
        isTeacherInMainScreen.removeObservers((LifecycleOwner) context);
        isShowPlaybackListButton.removeObservers((LifecycleOwner) context);
        showPlaybackListLayout.removeObservers((LifecycleOwner) context);
        submitDanmu.removeObservers((LifecycleOwner) context);

        init(context);
    }

    public void addLayout(IPLVBaseLayout layout) {
        if (layout != null && !layouts.contains(layout)) {
            layouts.add(layout);
        }
    }

    public void onLayoutAction(IPLVLayoutAction action) {
        for (IPLVBaseLayout layout : layouts) {
            layout.onLayoutAction(action);
        }
    }

    public void onSuperTouchEvent(MotionEvent e) {
        if (e == null) return;
        for (IPLVBaseLayout layout : layouts) {
            layout.onSuperTouchEvent(e);
        }
    }

    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        for (IPLVBaseLayout layout : layouts) {
            layout.onActivityResult(requestCode, resultCode, data);
        }
    }

    public void release() {
        reset();
        for (IPLVBaseLayout layout : layouts) {
            layout.onRelease();
        }
    }

    public IPLVBaseLayout findLayout(String tag) {
        for (IPLVBaseLayout layout : layouts) {
            if (layout.tag() != null && layout.tag().equals(tag)) {
                return layout;
            }
        }
        return null;
    }

    // <editor-folder defaultstate="collapsed" desc="返回监听拦截">
    public static final int BACK_PRIORITY_TAB_CONTENT = 5000;
    public static final int BACK_PRIORITY_MEDIA_ORIENTATION = 6000;
    public static final int BACK_PRIORITY_CHAT_IMAGE_PREVIEW = 7000;
    public static final int BACK_PRIORITY_POPOVER = 10000;

    public interface BackPressedHandler {
        boolean onBackPressed();
    }

    public void registerBackPressedHandler(BackPressedHandler handler, int priority) {
        handlers.put(priority, handler);
    }

    public void unregisterBackPressedHandler(BackPressedHandler handler) {
        for (int i = handlers.size() - 1; i >= 0; i--) {
            if (handlers.get(i) == handler) {
                handlers.remove(i);
            }
        }
    }

    public boolean onBackPressed() {
        for (int i = handlers.size() - 1; i >= 0; i--) {
            final BackPressedHandler handler = handlers.get(handlers.keyAt(i));
            if (handler != null && handler.onBackPressed()) {
                return true;
            }
        }
        return false;
    }
    // </editor-folder>
}
