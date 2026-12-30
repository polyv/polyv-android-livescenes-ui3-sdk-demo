package com.easefun.polyv.livewatch.ui.listener;

import android.support.annotation.Nullable;
import android.view.GestureDetector;
import android.view.MotionEvent;

public interface PLVOnDoubleTapListener extends GestureDetector.OnDoubleTapListener {

    @Override
    boolean onSingleTapConfirmed(@Nullable MotionEvent e);

    @Override
    boolean onDoubleTap(@Nullable MotionEvent e);

    @Override
    boolean onDoubleTapEvent(@Nullable MotionEvent e);
}
