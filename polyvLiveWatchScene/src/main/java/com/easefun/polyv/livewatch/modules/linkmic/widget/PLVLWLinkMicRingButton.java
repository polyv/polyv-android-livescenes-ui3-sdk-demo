package com.easefun.polyv.livewatch.modules.linkmic.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;

import com.easefun.polyv.livecommon.ui.widget.PLVNoConsumeTouchEventButton;
import com.easefun.polyv.livewatch.R;

/**
 * date: 2020/8/17
 * author: HWilliamgo
 * description: 连麦话筒按钮
 */
public class PLVLWLinkMicRingButton extends PLVNoConsumeTouchEventButton {

    // <editor-fold defaultstate="collapsed" desc="变量">
    private static final int STATE_RING_UP = 0;
    private static final int STATE_RING_OFF = 2;
    private static final int STATE_RING_SETTING = 3;

    private OnLinkMicRingButtonClickListener onLinkMicRingButtonClickListener;

    private int state;
// </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="构造器">
    public PLVLWLinkMicRingButton(Context context) {
        this(context, null);
    }

    public PLVLWLinkMicRingButton(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public PLVLWLinkMicRingButton(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView();
    }
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="初始化">
    private void initView() {
        setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (onLinkMicRingButtonClickListener != null) {
                    switch (state) {
                        case STATE_RING_UP:
                            onLinkMicRingButtonClickListener.onClickRingUp();
                            break;
                        case STATE_RING_OFF:
                            onLinkMicRingButtonClickListener.onClickRingOff();
                            break;
                        case STATE_RING_SETTING:
                            onLinkMicRingButtonClickListener.onClickRingSetting();
                            break;
                        default:
                            break;
                    }
                }
            }
        });
    }

// </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="API">

    public void setOnLinkMicRingButtonClickListener(OnLinkMicRingButtonClickListener onLinkMicRingButtonClickListener) {
        this.onLinkMicRingButtonClickListener = onLinkMicRingButtonClickListener;
    }

    public void setRingUpState() {
        state = STATE_RING_UP;
        setBackgroundResource(R.drawable.plvlw_linkmic_iv_ring_up);
    }

    public void setRingOffState() {
        state = STATE_RING_OFF;
        setBackgroundResource(R.drawable.plvlw_linkmic_iv_ring_off);
    }

    public void setRingSettingState() {
        state = STATE_RING_SETTING;
        setBackgroundResource(R.drawable.plvlw_linkmic_ring_setting);
    }
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="接口定义">
    public interface OnLinkMicRingButtonClickListener {
        //点击拨打上麦
        void onClickRingUp();

        //点击挂断下麦
        void onClickRingOff();

        //点击设置
        void onClickRingSetting();
    }
    // </editor-fold>
}
