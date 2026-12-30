package com.easefun.polyv.livecommon.module.utils;

import static com.plv.foundationsdk.utils.PLVAppUtils.postToMainThread;
import static com.plv.foundationsdk.utils.PLVSugarUtil.requireNotNull;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.support.annotation.ColorInt;
import android.support.annotation.DrawableRes;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.annotation.StringRes;
import android.support.v7.widget.AppCompatImageView;
import android.support.v7.widget.AppCompatTextView;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.easefun.polyv.livecommon.ui.widget.PLVOrientationSensibleLinearLayout;
import com.easefun.polyv.livecommon.ui.widget.magicindicator.buildins.PLVUIUtil;
import com.plv.foundationsdk.utils.PLVAppUtils;
import com.plv.foundationsdk.utils.PLVFormatUtils;
import com.plv.foundationsdk.utils.PLVSugarUtil;
import com.plv.thirdpart.blankj.utilcode.util.ConvertUtils;

/**
 * @author suhongtao
 */
public class PLVToast {

    private static Toast lastShowToast = null;

    private ToastParam param;

    private Toast toast;

    private PLVToast(ToastParam param) {
        this.param = param;
        postToMainThread(new Runnable() {
            @Override
            public void run() {
                initToast();
            }
        });
    }

    private void initToast() {
        toast = new Toast(param.context);
        toast.setGravity(param.gravity, param.offsetX, param.offsetY);
        toast.setDuration(param.showDuration);

        final PLVOrientationSensibleLinearLayout linearLayout = new PLVOrientationSensibleLinearLayout(param.context);
        int horizontalPadding = PLVUIUtil.dip2px(param.context, 16);
        int verticalPadding = PLVUIUtil.dip2px(param.context, 10);
        linearLayout.setOrientation(LinearLayout.HORIZONTAL);
        linearLayout.setGravity(Gravity.CENTER);
        linearLayout.setPadding(horizontalPadding, verticalPadding, horizontalPadding, verticalPadding);

        final TextView textView = new AppCompatTextView(param.context);
        textView.setMinWidth(param.minWidth);
        textView.setMaxWidth(param.maxWidth);
        textView.setHeight(ViewGroup.LayoutParams.WRAP_CONTENT);
        textView.setMaxLines(4);
        textView.setEllipsize(TextUtils.TruncateAt.END);
        textView.setText(param.text);
        textView.setTextColor(param.textColor);

        if (param.drawableResId != 0) {
            textView.setPadding(PLVUIUtil.dip2px(param.context, 8), 0, 0, 0);

            ImageView imageView = new AppCompatImageView(param.context);
            imageView.setImageResource(param.drawableResId);

            linearLayout.addView(imageView);
            linearLayout.addView(textView);
        } else {
            linearLayout.addView(textView);
        }

        linearLayout.post(new Runnable() {
            @Override
            public void run() {
                GradientDrawable gradientDrawable = new GradientDrawable();
                gradientDrawable.setColor(param.backgroundColor);
                if (textView.getLayout() == null || textView.getLayout().getLineCount() > 1) {
                    gradientDrawable.setCornerRadius(param.cornerRadiusMultiLine);
                } else {
                    gradientDrawable.setCornerRadius(param.cornerRadiusSingleLine);
                }
                linearLayout.setBackground(gradientDrawable);
            }
        });
        linearLayout.setOnPortrait(new Runnable() {
            @Override
            public void run() {
                if (param.onOrientationChanged != null) {
                    param.onOrientationChanged.accept(PLVToast.this);
                }
            }
        });
        linearLayout.setOnLandscape(new Runnable() {
            @Override
            public void run() {
                if (param.onOrientationChanged != null) {
                    param.onOrientationChanged.accept(PLVToast.this);
                }
            }
        });

        toast.setView(linearLayout);
    }

    public void show() {
        postToMainThread(new Runnable() {
            @Override
            public void run() {
                if (lastShowToast != null) {
                    lastShowToast.cancel();
                }
                if (toast != null) {
                    toast.show();
                }
                lastShowToast = toast;
            }
        });
    }

    public void cancel() {
        postToMainThread(new Runnable() {
            @Override
            public void run() {
                if (toast != null) {
                    toast.cancel();
                    toast = null;
                }
            }
        });
    }

    private static class ToastParam {
        private Context context;
        private CharSequence text;
        @ColorInt
        private int textColor = PLVFormatUtils.parseColor("#F0F1F5");
        @ColorInt
        private int backgroundColor = PLVFormatUtils.parseColor("#991B202D");
        @DrawableRes
        private int drawableResId;
        private int showDuration = Toast.LENGTH_SHORT;
        private int gravity = Gravity.CENTER;
        private int offsetX = 0;
        private int offsetY = 0;
        private int cornerRadiusSingleLine = ConvertUtils.dp2px(20);
        private int cornerRadiusMultiLine = ConvertUtils.dp2px(8);
        private int minWidth = ViewGroup.LayoutParams.WRAP_CONTENT;
        private int maxWidth = ConvertUtils.dp2px(228F);
        @Nullable
        private PLVSugarUtil.Consumer<PLVToast> onOrientationChanged = null;
    }

    public static class Builder {
        private final ToastParam param = new ToastParam();

        protected Builder() {
        }

        @NonNull
        public static Builder create() {
            return context(requireNotNull(PLVAppUtils.getApp()));
        }

        @NonNull
        public static Builder context(@NonNull Context context) {
            return new Builder().setContext(context);
        }

        public Builder setContext(@NonNull Context context) {
            param.context = context.getApplicationContext();
            return this;
        }

        public Builder setText(CharSequence text) {
            if (text == null) {
                param.text = "";
            } else {
                param.text = text;
            }
            return this;
        }

        public Builder setText(@StringRes int stringResId) {
            param.text = PLVAppUtils.getString(stringResId);
            return this;
        }

        public Builder setTextColor(@ColorInt int textColor) {
            param.textColor = textColor;
            return this;
        }

        public Builder setBackgroundColor(@ColorInt int backgroundColor) {
            param.backgroundColor = backgroundColor;
            return this;
        }

        public Builder setDrawable(@DrawableRes int drawableResId) {
            param.drawableResId = drawableResId;
            return this;
        }

        public Builder shortDuration() {
            param.showDuration = Toast.LENGTH_SHORT;
            return this;
        }

        public Builder longDuration() {
            param.showDuration = Toast.LENGTH_LONG;
            return this;
        }

        public Builder setGravity(int gravity) {
            param.gravity = gravity;
            return this;
        }

        public Builder setOffsetX(int offsetX) {
            param.offsetX = offsetX;
            return this;
        }

        public Builder setOffsetY(int offsetY) {
            param.offsetY = offsetY;
            return this;
        }

        public Builder setCornerRadiusSingleLine(int cornerRadiusSingleLine) {
            param.cornerRadiusSingleLine = cornerRadiusSingleLine;
            return this;
        }

        public Builder setCornerRadiusMultiLine(int cornerRadiusMultiLine) {
            param.cornerRadiusMultiLine = cornerRadiusMultiLine;
            return this;
        }

        public Builder setMinWidth(int minWidth) {
            param.minWidth = minWidth;
            return this;
        }

        public Builder setMaxWidth(int maxWidth) {
            param.maxWidth = maxWidth;
            return this;
        }

        public Builder setOnOrientationChanged(PLVSugarUtil.Consumer<PLVToast> onOrientationChanged) {
            param.onOrientationChanged = onOrientationChanged;
            return this;
        }

        public PLVToast build() {
            return new PLVToast(param);
        }

        public void show() {
            build().show();
        }
    }
}
