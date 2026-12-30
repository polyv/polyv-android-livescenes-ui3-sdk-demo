package com.easefun.polyv.livewatch.modules.player.danmu;


import com.easefun.polyv.livewatch.R;
import com.plv.foundationsdk.utils.PLVAppUtils;

import org.jetbrains.annotations.NotNull;

public enum PLVLWDanmuSpeedType {
    DANMU_SLOWER("",340,0) {
        @Override
        public String getSpeedType() {
            return PLVAppUtils.getString(R.string.plv_danmu_speed_slower);
        }
    },
    DANMU_SLOW("",270,1) {
        @Override
        public String getSpeedType() {
            return PLVAppUtils.getString(R.string.plv_danmu_speed_slow);
        }
    },
    DANMU_NORMAL("",200,2) {
        @Override
        public String getSpeedType() {
            return PLVAppUtils.getString(R.string.plv_danmu_speed_normal);
        }
    },
    DANMU_QUICK("",140,3) {
        @Override
        public String getSpeedType() {
            return PLVAppUtils.getString(R.string.plv_danmu_speed_quick);
        }
    },
    DANMU_FAST("",60,4) {
        @Override
        public String getSpeedType() {
            return PLVAppUtils.getString(R.string.plv_danmu_speed_fast);
        }
    };

    private final String speedType;
    public final int speed;
    public final int level;
    PLVLWDanmuSpeedType(
            String speedType,
            int speed,
            int level
    ){
        this.speedType = speedType;
        this.speed = speed;
        this.level = level;
    }

    public String getSpeedType() {
        return speedType;
    }

    @NotNull
    public static PLVLWDanmuSpeedType matchBySpeed(@NotNull int speed){
        PLVLWDanmuSpeedType speedType = DANMU_FAST;
        for (PLVLWDanmuSpeedType value : values()) {
            if(speed <= value.speed){
                speedType = value;
            } else {
                break;
            }
        }
        return speedType;
    }

    @NotNull
    public static PLVLWDanmuSpeedType matchByLevel(@NotNull int level){
        PLVLWDanmuSpeedType speedType = DANMU_NORMAL;
        for (PLVLWDanmuSpeedType value : values()) {
            if(level == value.level){
                return value;
            }
        }
        return speedType;
    }
}
