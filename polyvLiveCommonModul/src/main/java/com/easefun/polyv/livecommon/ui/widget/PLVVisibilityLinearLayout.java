package com.easefun.polyv.livecommon.ui.widget;

import android.content.Context;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.view.View;
import android.widget.LinearLayout;

public class PLVVisibilityLinearLayout extends LinearLayout {
    private OnVisibilityListener onVisibilityListener;

    public PLVVisibilityLinearLayout(Context context) {
        super(context);
    }

    public PLVVisibilityLinearLayout(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public PLVVisibilityLinearLayout(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    public void setVisibility(int visibility) {
        super.setVisibility(visibility);
        if (onVisibilityListener != null) {
            onVisibilityListener.onVisibilityChanged(visibility == View.VISIBLE);
        }
    }

    public void setOnVisibilityListener(OnVisibilityListener onVisibilityListener) {
        this.onVisibilityListener = onVisibilityListener;
    }

    public interface OnVisibilityListener {
        void onVisibilityChanged(boolean isVisible);
    }
}
