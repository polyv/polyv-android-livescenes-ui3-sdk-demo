package com.easefun.polyv.livewatch.ui.listener;

import android.support.annotation.Nullable;
import android.view.GestureDetector;
import android.view.MotionEvent;

public interface PLVOnGestureListener extends GestureDetector.OnGestureListener {

    @Override
    boolean onDown(@Nullable MotionEvent e);

    @Override
    void onShowPress(@Nullable MotionEvent e);

    @Override
    boolean onSingleTapUp(@Nullable MotionEvent e);

    @Override
    boolean onScroll(@Nullable MotionEvent e1, @Nullable MotionEvent e2, float distanceX, float distanceY);

    @Override
    void onLongPress(@Nullable MotionEvent e);

    @Override
    boolean onFling(@Nullable MotionEvent e1, @Nullable MotionEvent e2, float velocityX, float velocityY);
}
