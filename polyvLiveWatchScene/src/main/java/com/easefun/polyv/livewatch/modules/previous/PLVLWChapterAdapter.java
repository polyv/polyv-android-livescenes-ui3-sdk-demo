package com.easefun.polyv.livewatch.modules.previous;

import android.support.annotation.NonNull;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import com.easefun.polyv.livecommon.module.modules.chapter.view.PLVChapterAdapter;
import com.easefun.polyv.livecommon.ui.widget.itemview.PLVBaseViewData;
import com.easefun.polyv.livewatch.R;

/**
 * 回放章节列表适配器
 */
public class PLVLWChapterAdapter extends PLVChapterAdapter<PLVBaseViewData, PLVLWChapterViewHolder> {
    private boolean isPopupTheme;

    @NonNull
    @Override
    public PLVLWChapterViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        return new PLVLWChapterViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.plvlw_playback_chapter_list_item, viewGroup, false), this, isPopupTheme);
    }

    public void setPopupTheme(boolean popupTheme) {
        this.isPopupTheme = popupTheme;
    }
}
