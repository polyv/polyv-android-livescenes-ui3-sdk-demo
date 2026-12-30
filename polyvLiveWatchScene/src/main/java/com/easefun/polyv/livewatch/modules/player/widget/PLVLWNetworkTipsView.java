package com.easefun.polyv.livewatch.modules.player.widget;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import com.easefun.polyv.livecommon.ui.widget.PLVRoundRectGradientTextView;
import com.easefun.polyv.livecommon.ui.widget.roundview.PLVRoundRectLayout;
import com.easefun.polyv.livewatch.R;
import com.plv.linkmic.PLVLinkMicConstant;

import java.util.concurrent.TimeUnit;

/**
 * @author suhongtao
 */

public class PLVLWNetworkTipsView extends FrameLayout implements View.OnClickListener {

    private PLVRoundRectGradientTextView livePlayerNetworkNotGoodTipsTv;
    private TextView livePlayerNetworkChangeLatencyTv;
    private ImageView livePlayerNetworkCloseBadTipsIv;
    private PLVRoundRectLayout livePlayerNetworkChangeLatencyTipsLayout;

    private OnClickChangeNormalLatencyListener onClickChangeNormalLatencyListener;

    private boolean isLinkMic = false;
    private boolean isLowLatency;

    private PLVLinkMicConstant.NetworkQuality lastQuality = PLVLinkMicConstant.NetworkQuality.UNKNOWN;
    private int qualityCount = 0;
    private boolean hasShowNotGoodTips = false;
    private boolean hasShowChangeLatencyTips = false;

    private static final int HANDLER_MESSAGE_HIDE_CHANGE_LATENCY_TIPS = 1;
    private static final int HANDLER_MESSAGE_HIDE_NET_NOT_GOOD_TIPS = 2;
    private final Handler mainHandler = new Handler(Looper.getMainLooper()) {

        @Override
        public void handleMessage(Message msg) {
            if (msg.what == HANDLER_MESSAGE_HIDE_CHANGE_LATENCY_TIPS) {
                livePlayerNetworkChangeLatencyTipsLayout.setVisibility(GONE);
            } else if (msg.what == HANDLER_MESSAGE_HIDE_NET_NOT_GOOD_TIPS) {
                livePlayerNetworkNotGoodTipsTv.setVisibility(GONE);
            }
        }

    };

    public PLVLWNetworkTipsView(@NonNull Context context) {
        this(context, null);
    }

    public PLVLWNetworkTipsView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public PLVLWNetworkTipsView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView();
    }

    private void initView() {
        LayoutInflater.from(getContext()).inflate(R.layout.plvlw_live_player_network_tips_layout, this);

        livePlayerNetworkNotGoodTipsTv = findViewById(R.id.plvlw_live_player_network_not_good_tips_tv);
        livePlayerNetworkChangeLatencyTv = findViewById(R.id.plvlw_live_player_network_change_latency_tv);
        livePlayerNetworkCloseBadTipsIv = findViewById(R.id.plvlw_live_player_network_close_bad_tips_iv);
        livePlayerNetworkChangeLatencyTipsLayout = findViewById(R.id.plvlw_live_player_network_change_latency_tips_layout);

        livePlayerNetworkChangeLatencyTv.setOnClickListener(this);
        livePlayerNetworkCloseBadTipsIv.setOnClickListener(this);

        hide();
    }

    public void acceptNetworkQuality(PLVLinkMicConstant.NetworkQuality quality) {
        if (lastQuality != quality) {
            lastQuality = quality;
            qualityCount = 1;
            return;
        }
        qualityCount++;
        if (qualityCount >= 3) {
            tryShow();
        }
    }

    public void setIsLinkMic(boolean isLinkMic) {
        this.isLinkMic = isLinkMic;
    }

    public void setIsLowLatency(boolean isLowLatency) {
        if (this.isLowLatency != isLowLatency) {
            reset();
        }
        this.isLowLatency = isLowLatency;
    }

    public void reset() {
        lastQuality = PLVLinkMicConstant.NetworkQuality.UNKNOWN;
        qualityCount = 0;
        hasShowNotGoodTips = false;
        hasShowChangeLatencyTips = false;
        hide();
    }

    public void setOnClickChangeNormalLatencyListener(OnClickChangeNormalLatencyListener onClickChangeNormalLatencyListener) {
        this.onClickChangeNormalLatencyListener = onClickChangeNormalLatencyListener;
    }

    private void tryShow() {
        if (lastQuality == PLVLinkMicConstant.NetworkQuality.UNKNOWN) {
            return;
        }

        if (lastQuality == PLVLinkMicConstant.NetworkQuality.DISCONNECT) {
            tryShowNetNotGoodTips();
        } else if (lastQuality == PLVLinkMicConstant.NetworkQuality.VERY_BAD) {
            tryShowChangeLatencyTips();
        } else if (lastQuality.worseThan(PLVLinkMicConstant.NetworkQuality.GOOD)) {
            tryShowNetNotGoodTips();
        }
    }

    private void tryShowNetNotGoodTips() {
        if (hasShowNotGoodTips || isLinkMic) {
            return;
        }
        mainHandler.removeMessages(HANDLER_MESSAGE_HIDE_NET_NOT_GOOD_TIPS);
        livePlayerNetworkNotGoodTipsTv.setVisibility(View.VISIBLE);
        mainHandler.sendEmptyMessageDelayed(HANDLER_MESSAGE_HIDE_NET_NOT_GOOD_TIPS, TimeUnit.SECONDS.toMillis(3));
        hasShowNotGoodTips = true;
    }

    private void tryShowChangeLatencyTips() {
        if (hasShowChangeLatencyTips || isLinkMic || !isLowLatency) {
            return;
        }
        mainHandler.removeMessages(HANDLER_MESSAGE_HIDE_CHANGE_LATENCY_TIPS);
        livePlayerNetworkChangeLatencyTipsLayout.setVisibility(View.VISIBLE);
        mainHandler.sendEmptyMessageDelayed(HANDLER_MESSAGE_HIDE_CHANGE_LATENCY_TIPS, TimeUnit.SECONDS.toMillis(3));
        hasShowChangeLatencyTips = true;
    }

    private void hide() {
        livePlayerNetworkNotGoodTipsTv.setVisibility(View.GONE);
        livePlayerNetworkChangeLatencyTipsLayout.setVisibility(View.GONE);
        mainHandler.removeMessages(HANDLER_MESSAGE_HIDE_CHANGE_LATENCY_TIPS);
        mainHandler.removeMessages(HANDLER_MESSAGE_HIDE_NET_NOT_GOOD_TIPS);
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == livePlayerNetworkCloseBadTipsIv.getId()) {
            hide();
        } else if (v.getId() == livePlayerNetworkChangeLatencyTv.getId()) {
            if (onClickChangeNormalLatencyListener != null) {
                onClickChangeNormalLatencyListener.onClickChangeNormalLatency();
            }
        }
    }

    public interface OnClickChangeNormalLatencyListener {
        void onClickChangeNormalLatency();
    }

}
