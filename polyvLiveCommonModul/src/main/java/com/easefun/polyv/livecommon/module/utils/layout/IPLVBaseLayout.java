package com.easefun.polyv.livecommon.module.utils.layout;

import android.content.Intent;
import android.support.annotation.NonNull;
import android.view.MotionEvent;

import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager;

public interface IPLVBaseLayout extends PLVLayoutHost.BackPressedHandler {
    String tag();

    void init(@NonNull IPLVLiveRoomDataManager liveRoomDataManager);

    void onInit(@NonNull IPLVLiveRoomDataManager liveRoomDataManager);

    void onLayoutAction(@NonNull IPLVLayoutAction action);

    void onSuperTouchEvent(@NonNull MotionEvent e);

    void onActivityResult(int requestCode, int resultCode, Intent data);

    void onRelease();
}
