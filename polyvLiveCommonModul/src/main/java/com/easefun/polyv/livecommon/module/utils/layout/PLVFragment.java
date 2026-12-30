package com.easefun.polyv.livecommon.module.utils.layout;

import android.support.annotation.NonNull;
import android.view.MotionEvent;

import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager;
import com.easefun.polyv.livecommon.ui.window.PLVBaseFragment;

public class PLVFragment extends PLVBaseFragment implements IPLVBaseLayout {
    protected IPLVLiveRoomDataManager liveRoomDataManager;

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
    public void onRelease() {

    }

    @Override
    public boolean onBackPressed() {
        return false;
    }
}
