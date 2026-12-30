package com.easefun.polyv.livecommon.module.data;

import android.arch.lifecycle.LifecycleOwner;
import android.arch.lifecycle.MutableLiveData;
import android.content.Context;

import com.easefun.polyv.livecommon.module.modules.player.live.enums.PLVLiveStateEnum;

public class PLVLiveModuleData {
    private Context context;
    // 观看热度数
    public MutableLiveData<Long> viewerCountData;
    // 播放器状态
    public MutableLiveData<PLVLiveStateEnum> playerState;
    // seek完成
    public MutableLiveData<Integer> seekComplete;

    public void init(Context context) {
        this.context = context;

        viewerCountData = new MutableLiveData<>();
        playerState = new MutableLiveData<>();
        seekComplete = new MutableLiveData<>();
    }

    public void reset() {
        viewerCountData.removeObservers((LifecycleOwner) context);
        playerState.removeObservers((LifecycleOwner) context);
        seekComplete.removeObservers((LifecycleOwner) context);

        init(context);
    }
}
