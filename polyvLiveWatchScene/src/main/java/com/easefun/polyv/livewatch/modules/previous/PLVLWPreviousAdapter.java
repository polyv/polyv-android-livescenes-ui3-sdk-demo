package com.easefun.polyv.livewatch.modules.previous;

import android.support.annotation.NonNull;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import com.easefun.polyv.livecommon.module.modules.previous.customview.PLVPreviousAdapter;
import com.easefun.polyv.livecommon.ui.widget.itemview.PLVBaseViewData;
import com.easefun.polyv.livewatch.R;

/**
 * 往期列表适配器
 */
public class PLVLWPreviousAdapter extends PLVPreviousAdapter<PLVBaseViewData, PLVLWPreviousViewHolder> {
    private boolean isPopupTheme;

    @NonNull
    @Override
    public PLVLWPreviousViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        return new PLVLWPreviousViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.plvlw_playback_previous_list_item, viewGroup, false), this, isPopupTheme);
    }

    public void setPopupTheme(boolean popupTheme) {
        this.isPopupTheme = popupTheme;
    }
}
