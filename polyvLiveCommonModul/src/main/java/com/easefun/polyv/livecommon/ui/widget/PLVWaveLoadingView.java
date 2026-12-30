package com.easefun.polyv.livecommon.ui.widget;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.support.annotation.ColorInt;
import android.util.AttributeSet;
import android.view.View;

import com.easefun.polyv.livecommon.R;
import com.plv.thirdpart.blankj.utilcode.util.ConvertUtils;

import java.util.ArrayList;
import java.util.List;

public class PLVWaveLoadingView extends View {
    private static final int DEFAULT_COUNT = 3;
    private static final float DEFAULT_PADDING_DP = 2f;
    private static final float BAR_WIDTH_DP = 1f;

    private Paint mPaint;
    private int mBarCount = DEFAULT_COUNT;
    private float mPadding;
    private float mBarWidth;
    private List<ValueAnimator> mAnimators = new ArrayList<>();
    private RectF mRectF = new RectF();

    public PLVWaveLoadingView(Context context) {
        this(context, null);
    }

    public PLVWaveLoadingView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context, attrs);
    }

    private void init(Context context, AttributeSet attrs) {
        // 初始化默认值
        mPadding = ConvertUtils.dp2px(DEFAULT_PADDING_DP);
        mBarWidth = ConvertUtils.dp2px(BAR_WIDTH_DP);
        int paintColor = Color.BLACK;

        // 处理自定义属性
        if (attrs != null) {
            TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.PLVWaveLoadingView);
            paintColor = a.getColor(R.styleable.PLVWaveLoadingView_barColor, Color.BLACK);
            mPadding = a.getDimension(R.styleable.PLVWaveLoadingView_barPadding, mPadding);
            mBarCount = a.getInteger(R.styleable.PLVWaveLoadingView_barCount, DEFAULT_COUNT);
            a.recycle();
        }

        // 初始化画笔
        mPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        mPaint.setColor(paintColor);
        mPaint.setStyle(Paint.Style.FILL);
        mPaint.setStrokeCap(Paint.Cap.ROUND);
    }

    public void setColor(@ColorInt int color) {
        mPaint.setColor(color);
        invalidate();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        setupAnimators();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        clearAnimators();
    }

    private void setupAnimators() {
        clearAnimators();
        for (int i = 0; i < mBarCount; i++) {
            ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
            animator.setDuration(1000);
            animator.setRepeatCount(ValueAnimator.INFINITE);
            animator.setRepeatMode(ValueAnimator.REVERSE);

            animator.addUpdateListener(animation -> invalidate());
            animator.start();
            mAnimators.add(animator);
        }
    }

    private void clearAnimators() {
        for (ValueAnimator animator : mAnimators) {
            animator.cancel();
        }
        mAnimators.clear();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float totalWidth = getWidth() - getPaddingLeft() - getPaddingRight();
        float totalHeight = getHeight() - getPaddingTop() - getPaddingBottom();

        float baseBottom = getPaddingTop() + totalHeight - mPadding;
        float maxBarHeight = totalHeight - 2 * mPadding;
        float minBarHeight = maxBarHeight * 0.3f;

        float spacing = (totalWidth - mBarCount * mBarWidth) / (mBarCount + 1);

        for (int i = 0; i < mBarCount; i++) {
            float progress = mAnimators.get(i).getAnimatedFraction();
            boolean isOdd = (i % 2 == 1);
            float animatedHeight;
            if (isOdd) {
                animatedHeight = 0.7f * (1 - progress) + 0.3f;
            } else {
                animatedHeight = 0.7f * progress + 0.3f;
            }

            float barHeight = maxBarHeight * animatedHeight;
            barHeight = Math.max(barHeight, minBarHeight);

            float top = baseBottom - barHeight;
            float left = getPaddingLeft() + spacing * (i + 1) + mBarWidth * i;
            float right = left + mBarWidth;

            float cornerRadius = mBarWidth / 2;
            mRectF.set(left, top, right, baseBottom);
            canvas.drawRoundRect(
                    mRectF,
                    cornerRadius,
                    cornerRadius,
                    mPaint
            );
        }
    }
}
