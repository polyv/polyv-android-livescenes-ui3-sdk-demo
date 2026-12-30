package com.easefun.polyv.livewatch.modules.player.floating;

import android.support.annotation.NonNull;

import com.plv.foundationsdk.component.di.PLVDependModule;

/**
 * @author Hoshiiro
 */
public class PLVLWFloatingWindowModule extends PLVDependModule {

    public static final PLVLWFloatingWindowModule instance = new PLVLWFloatingWindowModule();

    {
        provide(new LazyProvider<PLVLWFloatingWindow>() {
            @NonNull
            @Override
            public PLVLWFloatingWindow onProvide() {
                return new PLVLWFloatingWindow();
            }
        });
    }

}
