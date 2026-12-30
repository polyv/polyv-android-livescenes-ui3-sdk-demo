package com.easefun.polyv.livecommon.module.utils.layout;

import android.content.Context;
import android.content.Intent;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.widget.FrameLayout;

import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager;

public class PLVFrameLayout extends FrameLayout implements IPLVBaseLayout {
    protected IPLVLiveRoomDataManager liveRoomDataManager;

    public PLVFrameLayout(@NonNull Context context) {
        super(context);
    }

    public PLVFrameLayout(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public PLVFrameLayout(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    public String tag() {
        return null;
    }

    @Override
    public void init(@NonNull IPLVLiveRoomDataManager liveRoomDataManager) {
        this.liveRoomDataManager = liveRoomDataManager;
        liveRoomDataManager.getLayoutHost().addLayout(this);
        onInit(liveRoomDataManager);
    }

    @Override
    public void onInit(@NonNull IPLVLiveRoomDataManager liveRoomDataManager) {
    }

    @Override
    public void onLayoutAction(@NonNull IPLVLayoutAction action) {

    }

    @Override
    public void onSuperTouchEvent(@NonNull MotionEvent e) {

    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {

    }

    @Override
    public void onRelease() {
    }

    @Override
    public boolean onBackPressed() {
        return false;
    }
}
