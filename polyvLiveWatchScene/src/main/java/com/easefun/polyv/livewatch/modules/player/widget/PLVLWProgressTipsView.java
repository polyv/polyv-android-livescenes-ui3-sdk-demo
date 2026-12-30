package com.easefun.polyv.livewatch.modules.player.widget;

import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import com.easefun.polyv.livewatch.R;
import com.plv.foundationsdk.utils.PLVTimeUtils;


public class PLVLWProgressTipsView extends FrameLayout {
    //progressView
    private View view;
    private TextView tvProgress;

    public PLVLWProgressTipsView(Context context) {
        this(context, null);
    }

    public PLVLWProgressTipsView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public PLVLWProgressTipsView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.view = LayoutInflater.from(context).inflate(R.layout.plvlw_tips_view_progress, this);
        initView();
    }

    private void initView() {
        hide();
        tvProgress = view.findViewById(R.id.plvlw_tv_progress);
    }

    public void hide() {
        setVisibility(View.GONE);
    }

    public void delayHide() {
        handler.removeMessages(View.GONE);
        handler.sendEmptyMessageDelayed(View.GONE, 300);
    }

    private Handler handler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            if (msg.what == View.GONE)
                setVisibility(View.GONE);
        }
    };

    public void setProgressPercent(int fastForwardPos, int totaltime, boolean slideEnd, boolean isRightSwipe) {
        handler.removeMessages(View.GONE);
        if (slideEnd) {
            handler.sendEmptyMessageDelayed(View.GONE, 300);
        } else {
            setVisibility(View.VISIBLE);
            if (fastForwardPos < 0)
                fastForwardPos = 0;
            if (fastForwardPos > totaltime)
                fastForwardPos = totaltime;
            String fastPos = PLVTimeUtils.generateTime(fastForwardPos, true);
            String totalPos = PLVTimeUtils.generateTime(totaltime, true);
            SpannableStringBuilder builder = new SpannableStringBuilder(fastPos + " / " + totalPos);
            builder.setSpan(new ForegroundColorSpan(getResources().getColor(R.color.plvlw_neutral_dark_white)),0,fastPos.length(), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
            tvProgress.setText(builder);
        }
    }
}
