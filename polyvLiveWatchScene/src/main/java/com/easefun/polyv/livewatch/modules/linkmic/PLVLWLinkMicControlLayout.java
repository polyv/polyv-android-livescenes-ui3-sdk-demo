package com.easefun.polyv.livewatch.modules.linkmic;

import android.app.Dialog;
import android.arch.lifecycle.GenericLifecycleObserver;
import android.arch.lifecycle.Lifecycle;
import android.arch.lifecycle.LifecycleOwner;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.ConnectivityManager;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.design.widget.BottomSheetBehavior;
import android.support.design.widget.BottomSheetDialog;
import android.support.v7.app.AppCompatActivity;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager;
import com.easefun.polyv.livecommon.module.data.PLVStatefulData;
import com.easefun.polyv.livecommon.module.modules.player.floating.PLVFloatingPlayerManager;
import com.easefun.polyv.livecommon.module.utils.PLVDialogFactory;
import com.easefun.polyv.livecommon.module.utils.PLVToast;
import com.easefun.polyv.livecommon.module.utils.imageloader.PLVImageLoader;
import com.easefun.polyv.livescenes.model.PolyvLiveClassDetailVO;
import com.easefun.polyv.livewatch.R;
import com.easefun.polyv.livewatch.modules.player.floating.PLVLWFloatingWindow;
import com.plv.foundationsdk.component.di.PLVDependManager;
import com.plv.foundationsdk.log.PLVCommonLog;
import com.plv.foundationsdk.utils.PLVNetworkUtils;
import com.plv.linkmic.log.IPLVLinkMicTraceLogSender;
import com.plv.linkmic.log.PLVLinkMicTraceLogSender;
import com.plv.livescenes.log.linkmic.PLVLinkMicELog;
import com.plv.thirdpart.blankj.utilcode.util.ConvertUtils;


public class PLVLWLinkMicControlLayout extends FrameLayout implements IPLVLWLinkMicControlBar {
    // <editor-folder defaultstate="collapsed" desc="变量">
    private static final String TAG = PLVLWLinkMicControlLayout.class.getSimpleName();
    private static final int STATE_RING_UP = 0;
    private static final int STATE_RING_OFF = 2;
    private static final int STATE_RING_JOINING = 3;

    private ImageView statusIv;
    private ActionDialog actionDialog;
    private JoiningDialog joiningDialog;
    private JoinedDialog joinedDialog;

    private IPLVLiveRoomDataManager liveRoomDataManager;

    private int ivState;

    private PLVLWLinkMicControlState state = PLVLWLinkMicControlState.STATE_TEACHER_LINK_MIC_CLOSE;

    private boolean isCameraOpen = false;
    private boolean isCameraFront = true;
    private boolean isMicrophoneOpen = true;
    private boolean isAudioState = false;
    private boolean isTeacherOpenLinkMic = false;

    //Listener
    private OnPLCLinkMicControlBarListener onPLCLinkMicControlBarListener;

    //网络连接广播接收器
    private BroadcastReceiver receiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (TextUtils.isEmpty(action)) {
                return;
            }
            if (!action.equals(ConnectivityManager.CONNECTIVITY_ACTION)) {
                return;
            }

            if (PLVNetworkUtils.isConnected(context)) {
                PLVCommonLog.d(TAG, "net work connected");
            } else {
                PLVCommonLog.d(TAG, "net work disconnected");
                onNetworkDisconnected();
            }
        }
    };
    // </editor-folder>

    // <editor-folder defaultstate="collapsed" desc="初始化">
    public PLVLWLinkMicControlLayout(@NonNull Context context) {
        this(context, null);
    }

    public PLVLWLinkMicControlLayout(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public PLVLWLinkMicControlLayout(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView();
        initBroadcastReceiver(context);
    }

    private void initView() {
        LayoutInflater.from(getContext()).inflate(R.layout.plvlw_linkmic_control_layout, this, true);
        statusIv = findViewById(R.id.plvlw_linkmic_control_status_iv);
        actionDialog = new ActionDialog(getContext());
        joiningDialog = new JoiningDialog(getContext());
        joinedDialog = new JoinedDialog(getContext());
        setClickListener();
    }

    private void initBroadcastReceiver(final Context context) {
        context.registerReceiver(receiver, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
        if (context instanceof AppCompatActivity) {
            AppCompatActivity activity = (AppCompatActivity) context;
            activity.getLifecycle().addObserver(new GenericLifecycleObserver() {
                @Override
                public void onStateChanged(LifecycleOwner lifecycleOwner, Lifecycle.Event event) {
                    if (event.equals(Lifecycle.Event.ON_DESTROY)) {
                        context.unregisterReceiver(receiver);
                    }
                }
            });
        } else {
            PLVCommonLog.e(TAG, "context not instance of AppCompatActivity, in danger of leak broadcast receiver");
        }
    }
    // </editor-folder>

    // <editor-folder defaultstate="collapsed" desc="API">
    @Override
    public void init(IPLVLiveRoomDataManager liveRoomDataManager) {
        this.liveRoomDataManager = liveRoomDataManager;
    }

    @Override
    public void setOnPLCLinkMicControlBarListener(OnPLCLinkMicControlBarListener onPLCLinkMicControlBarListener) {
        this.onPLCLinkMicControlBarListener = onPLCLinkMicControlBarListener;
    }

    @Override
    public void setIsTeacherOpenLinkMic(boolean isTeacherOpenLinkMic) {
        PLVCommonLog.d(TAG, "setIsTeacherOpenLinkMic: " + isTeacherOpenLinkMic);
        this.isTeacherOpenLinkMic = isTeacherOpenLinkMic;
        if (isJoinLinkMic()) {
            return;
        }
        if (isTeacherOpenLinkMic) {
            if (state != PLVLWLinkMicControlState.STATE_TEACHER_LINK_MIC_CLOSE) {
                return;
            }
            state = PLVLWLinkMicControlState.STATE_TEACHER_LINK_MIC_OPEN;

            //设置竖屏UI
            setRingUpState();

            show();
        } else {
            if (state == PLVLWLinkMicControlState.STATE_TEACHER_LINK_MIC_CLOSE) {
                return;
            }
            state = PLVLWLinkMicControlState.STATE_TEACHER_LINK_MIC_CLOSE;
            hide();
        }

        if (isTeacherOpenLinkMic) {
            updateIsAudioWidth(false);
        }
    }

    @Override
    public void setCameraOpenOrClose(boolean toOpen) {
        setBtnCameraOpenState(toOpen);
    }

    @Override
    public void setMicrophoneOpenOrClose(boolean toOpen) {
        setBtnMicrophoneOpenState(toOpen);
    }

    @Override
    public void setJoinLinkMicSuccess() {
        state = PLVLWLinkMicControlState.STATE_JOIN_LINK_MIC_SUCCESS;
        isCameraOpen = false;
        isCameraFront = true;
        isMicrophoneOpen = true;

        show();

        setRingOffState();
    }

    public void setRequestingJoinLinkMic() {
        state = PLVLWLinkMicControlState.STATE_REQUESTING_JOIN_LINK_MIC;
        setRingJoiningState();
        show();
    }

    @Override
    public void setLeaveLinkMic() {
        isCameraOpen = false;
        isCameraFront = true;
        isMicrophoneOpen = true;

        setRingUpState();

        if (state != PLVLWLinkMicControlState.STATE_TEACHER_LINK_MIC_CLOSE) {
            state = PLVLWLinkMicControlState.STATE_TEACHER_LINK_MIC_OPEN;
            if (isTeacherOpenLinkMic) {
                updateIsAudioWidth(false);
            }
        }

        if (!isTeacherOpenLinkMic) {
            setIsTeacherOpenLinkMic(false);
        }
    }

    @Override
    public void updateIsAudioWidth(boolean isAudio) {
        if (isAudio) {
            ((ViewGroup) joinedDialog.ivCamera.getParent()).setVisibility(GONE);
            ((ViewGroup) joinedDialog.ivCameraFrontBack.getParent()).setVisibility(GONE);
        } else {
            ((ViewGroup) joinedDialog.ivCamera.getParent()).setVisibility(VISIBLE);
            ((ViewGroup) joinedDialog.ivCameraFrontBack.getParent()).setVisibility(VISIBLE);
        }
    }

    @Override
    public void setAudioState(boolean isAudio) {
        isAudioState = isAudio;
    }

    @Override
    public void updateLinkMicQueueOrder(int orderIndex) {

    }

    @Override
    public void onLinkMicMemberReachLimit() {
        joiningDialog.performCancelButtonClick();
    }

    @Override
    public void show() {
        PLVCommonLog.d(TAG, "show");
        setVisibility(VISIBLE);
    }

    @Override
    public void hide() {
        PLVCommonLog.d(TAG, "hide");
        setVisibility(GONE);
        actionDialog.mDialog.dismiss();
        joiningDialog.mDialog.dismiss();
    }
    // </editor-folder>

    // <editor-fold defaultstate="collapsed" desc="处理点击事件">
    private void setClickListener() {
        //设置按钮
        statusIv.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                switch (ivState) {
                    case STATE_RING_UP:
                        onClickRingUp();
                        break;
                    case STATE_RING_OFF:
                        onClickRingOff();
                        break;
                    case STATE_RING_JOINING:
                        onClickRingJoining();
                        break;
                    default:
                        break;
                }
            }

            private void onClickRingUp() {
                actionDialog.show(new OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (!PLVNetworkUtils.isConnected(getContext())) {
                            PLVCommonLog.w(TAG, "net work not available");
                            return;
                        }
                        if (toastWhenFloatingPlayerShowing()) {
                            return;
                        }
                        setRingJoiningState();

                        state = PLVLWLinkMicControlState.STATE_REQUESTING_JOIN_LINK_MIC;

                        // 连麦时不允许小窗播放
                        PLVDependManager.onScope(getContext()).get(PLVLWFloatingWindow.class).showByUser(false);

                        if (onPLCLinkMicControlBarListener != null) {
                            onPLCLinkMicControlBarListener.onClickRingUpLinkMic();
                        }

                        joiningDialog.show(new OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                ringOff();
                            }
                        });
                    }
                });
            }

            private void onClickRingOff() {
                joinedDialog.show(new OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showHangOffDialog();
                    }
                });
            }

            private void ringOff() {
                IPLVLinkMicTraceLogSender iplvLinkMicTraceLogSender = new PLVLinkMicTraceLogSender();
                iplvLinkMicTraceLogSender.setLogModuleClass(PLVLinkMicELog.class);
                if (state.equals(PLVLWLinkMicControlState.STATE_REQUESTING_JOIN_LINK_MIC)) {
                    iplvLinkMicTraceLogSender.submitTraceLog(PLVLinkMicELog.LinkMicTraceLogEvent.USER_CANCEL_LINK_MIC, "waitingUserDidCancelLinkMic，state为" + state);// no need i18n
                } else {
                    iplvLinkMicTraceLogSender.submitTraceLog(PLVLinkMicELog.LinkMicTraceLogEvent.USER_CLOSE_LINK_MIC, "joinedUserDidCloseLinkMic，state为" + state);// no need i18n
                }
                handleRingOff();
            }

            private void onClickRingJoining() {
                joiningDialog.show(new OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        ringOff();
                    }
                });
            }

            private void showHangOffDialog() {
                final Dialog dialog = new Dialog(getContext());
                View view = LayoutInflater.from(getContext()).inflate(R.layout.plvlw_linkmic_hang_off_dialog, null);
                dialog.setContentView(view);
                Button btnCancel = view.findViewById(R.id.btn_cancel);
                Button btnConfirm = view.findViewById(R.id.btn_confirm);
                btnCancel.setOnClickListener(v -> dialog.dismiss());
                btnConfirm.setOnClickListener(v -> {
                    ringOff();
                    dialog.dismiss();
                });
                if (dialog.getWindow() != null) {
                    dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                    WindowManager.LayoutParams lp = dialog.getWindow().getAttributes();
                    lp.width = ConvertUtils.dp2px(260);
                    lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
                    dialog.getWindow().setAttributes(lp);
                }
                dialog.show();
            }
        });
    }

    private void setBtnCameraOpenState(boolean toOpen) {
        isCameraOpen = toOpen;
        joinedDialog.setBtnCameraOpenState(toOpen);
    }

    private void setBtnMicrophoneOpenState(boolean toOpen) {
        isMicrophoneOpen = toOpen;
        joinedDialog.setBtnMicrophoneOpenState(toOpen);
    }

    private void setRingUpState() {
        ivState = STATE_RING_UP;
        statusIv.setImageResource(R.drawable.plvlw_linkmic_phone_ic);
        joinedDialog.mDialog.dismiss();
    }

    private void setRingOffState() {
        ivState = STATE_RING_OFF;
        PLVImageLoader.getInstance().loadGifImage(getContext(), R.drawable.plvlw_linkmic_control_joined, statusIv);
        actionDialog.mDialog.dismiss();
        joiningDialog.mDialog.dismiss();
    }

    private void setRingJoiningState() {
        ivState = STATE_RING_JOINING;
        PLVImageLoader.getInstance().loadGifImage(getContext(), R.drawable.plvlw_linkmic_control_connecting, statusIv);
    }

    //处理点击事件：挂断
    private void handleRingOff() {
        setLeaveLinkMic();
        if (onPLCLinkMicControlBarListener != null) {
            onPLCLinkMicControlBarListener.onClickRingOffLinkMic();
        }
    }

    private boolean toastWhenFloatingPlayerShowing() {
        if (PLVFloatingPlayerManager.getInstance().isFloatingWindowShowing()) {
            PLVToast.Builder.context(getContext())
                    .setText(R.string.plv_linkmic_floating_player_showing_tips)
                    .show();
            return true;
        }
        return false;
    }
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="处理断网">
    private void onNetworkDisconnected() {
        //如果断网时正在请求连麦，那么取消当前请求
        if (state == PLVLWLinkMicControlState.STATE_REQUESTING_JOIN_LINK_MIC) {
            handleRingOff();
        }
    }
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="内部类 - 连麦控制条状态">

    /**
     * 连麦状态
     */
    private enum PLVLWLinkMicControlState {
        /**
         * 讲师关闭连麦
         */
        STATE_TEACHER_LINK_MIC_CLOSE,

        /**
         * 讲师开启连麦
         */
        STATE_TEACHER_LINK_MIC_OPEN,

        /**
         * 请求加入连麦
         */
        STATE_REQUESTING_JOIN_LINK_MIC,

        /**
         * 加入连麦成功
         */
        STATE_JOIN_LINK_MIC_SUCCESS,
    }

    private boolean isJoinLinkMic() {
        return state == PLVLWLinkMicControlState.STATE_JOIN_LINK_MIC_SUCCESS;
    }

    /**
     * BottomSheet 默认的自动 peekHeight 在横屏下会非常小，导致内容较高的连麦弹窗被裁切。
     * 显示后按内容高度展开，竖屏行为保持不变，横屏也能完整展示。
     */
    private void showExpandedBottomSheet(BottomSheetDialog dialog) {
        dialog.show();
        final View bottomSheet = dialog.findViewById(android.support.design.R.id.design_bottom_sheet);
        if (bottomSheet == null) {
            return;
        }
        final BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(bottomSheet);
        behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
        bottomSheet.post(new Runnable() {
            @Override
            public void run() {
                behavior.setPeekHeight(bottomSheet.getHeight());
                behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
            }
        });
    }

    // </editor-fold>

    public class ActionDialog {
        private BottomSheetDialog mDialog;
        private OnClickListener requestListener;

        public ActionDialog(Context context) {
            mDialog = new BottomSheetDialog(context);

            View view = LayoutInflater.from(context).inflate(R.layout.plvlw_linkmic_action_layout, null);

            Button btnAction = (Button) view.findViewById(R.id.btn_action_request);
            btnAction.setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (requestListener != null) {
                        requestListener.onClick(v);
                    }
                    mDialog.dismiss();
                }
            });
            Button btnCancel = (Button) view.findViewById(R.id.btn_action_cancel);
            btnCancel.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    mDialog.dismiss();
                }
            });

            mDialog.setContentView(view);

            try {
                View parent = (View) view.getParent();
                parent.setBackgroundColor(Color.TRANSPARENT);
            } catch (Exception e) {
            }

        }

        public void show(OnClickListener requestListener) {
            this.requestListener = requestListener;
            showExpandedBottomSheet(mDialog);
        }
    }

    public class JoiningDialog {
        private BottomSheetDialog mDialog;
        private ImageView ivViewerAvatar;
        private ImageView ivTeacherAvatar;
        private Button btnCancel;
        private OnClickListener cancelListener;

        public JoiningDialog(Context context) {
            mDialog = new BottomSheetDialog(context);

            View view = LayoutInflater.from(context).inflate(R.layout.plvlw_linkmic_joining_layout, null);

            ImageView ivDots = (ImageView) view.findViewById(R.id.ivDots);
            ImageView ivClose = (ImageView) view.findViewById(R.id.ivClose);
            btnCancel = (Button) view.findViewById(R.id.btnCancel);
            ivViewerAvatar = (ImageView) view.findViewById(R.id.iv_viewer_avatar);
            ivTeacherAvatar = (ImageView) view.findViewById(R.id.iv_teacher_avatar);

            PLVImageLoader.getInstance().loadGifImage(context, R.drawable.plvlw_linkmic_requesting_anim, ivDots);
            ivClose.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    mDialog.dismiss();
                }
            });

            btnCancel.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (cancelListener != null) {
                        cancelListener.onClick(v);
                    }
                    mDialog.dismiss();
                }
            });

            mDialog.setContentView(view);

            try {
                View parent = (View) view.getParent();
                parent.setBackgroundColor(Color.TRANSPARENT);
            } catch (Exception e) {
            }
        }

        public void performCancelButtonClick() {
            btnCancel.performClick();
        }

        public void show(OnClickListener cancelListener) {
            this.cancelListener = cancelListener;
            if (liveRoomDataManager != null) {
                PLVStatefulData<PolyvLiveClassDetailVO> value = liveRoomDataManager.getClassDetailVO().getValue();
                if (value != null && value.isSuccess() && value.getData() != null && value.getData().getData() != null) {
                    PLVImageLoader.getInstance().loadImage(getContext(), value.getData().getData().getCoverImage(), ivTeacherAvatar);
                }
                if (!TextUtils.isEmpty(liveRoomDataManager.getConfig().getUser().getViewerAvatar())) {
                    PLVImageLoader.getInstance().loadImage(getContext(), liveRoomDataManager.getConfig().getUser().getViewerAvatar(), ivViewerAvatar);
                }
            }
            showExpandedBottomSheet(mDialog);
        }
    }

    public class JoinedDialog {
        private BottomSheetDialog mDialog;
        private ImageView ivCameraFrontBack;
        private ImageView ivCamera;
        private ImageView ivMic;
        private TextView tvCamera;
        private TextView tvMic;
        private OnClickListener hangUpListener;

        public JoinedDialog(Context context) {
            mDialog = new BottomSheetDialog(context);
            View view = LayoutInflater.from(context).inflate(R.layout.plvlw_linkmic_joined_layout, null);

            ivCameraFrontBack = view.findViewById(R.id.iv_camera_front_back_icon);
            ivCamera = view.findViewById(R.id.iv_camera_icon);
            ivMic = view.findViewById(R.id.iv_mic_icon);
            tvCamera = view.findViewById(R.id.tv_camera_label);
            tvMic = view.findViewById(R.id.tv_mic_label);

            //前后摄像头
            ((ViewGroup) ivCameraFrontBack.getParent()).setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    isCameraFront = !isCameraFront;
                    if (onPLCLinkMicControlBarListener != null) {
                        onPLCLinkMicControlBarListener.onClickCameraFrontOfBack(isCameraFront);
                    }
                }
            });
            //摄像头开关
            ((ViewGroup) ivCamera.getParent()).setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    setBtnCameraOpenState(!isCameraOpen);
                    if (onPLCLinkMicControlBarListener != null) {
                        onPLCLinkMicControlBarListener.onClickCameraOpenOrClose(!isCameraOpen);
                    }
                }
            });
            //麦克风开关
            ((ViewGroup) ivMic.getParent()).setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    setBtnMicrophoneOpenState(!isMicrophoneOpen);
                    if (onPLCLinkMicControlBarListener != null) {
                        onPLCLinkMicControlBarListener.onClickMicroPhoneOpenOrClose(!isMicrophoneOpen);
                    }
                }
            });

            view.findViewById(R.id.ll_hangup).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (hangUpListener != null) {
                        hangUpListener.onClick(v);
                    }
                    mDialog.dismiss();
                }
            });

            mDialog.setContentView(view);

            try {
                View parent = (View) view.getParent();
                parent.setBackgroundColor(Color.TRANSPARENT);
            } catch (Exception e) {
            }
        }

        public void show(OnClickListener hangUpListener) {
            this.hangUpListener = hangUpListener;
            setBtnCameraOpenState(isCameraOpen);
            setBtnMicrophoneOpenState(isMicrophoneOpen);
            showExpandedBottomSheet(mDialog);
        }

        private void setBtnCameraOpenState(boolean toOpen) {
            isCameraOpen = toOpen;
            PLVCommonLog.d(TAG, "setBtnCameraOpenState->" + toOpen);
            if (isCameraOpen) {
                ivCamera.setImageResource(R.drawable.plvlw_linkmic_camera_state_open);
                tvCamera.setText(R.string.plv_linkmic_camera_mute_3);
                ((ViewGroup) ivCameraFrontBack.getParent()).setEnabled(true);
                ((ViewGroup) ivCameraFrontBack.getParent()).setAlpha(1f);
            } else {
                ivCamera.setImageResource(R.drawable.plvlw_linkmic_camera_state_close);
                tvCamera.setText(R.string.plv_linkmic_camera_unmute_3);
                ((ViewGroup) ivCameraFrontBack.getParent()).setEnabled(false);
                ((ViewGroup) ivCameraFrontBack.getParent()).setAlpha(0.3f);
            }
        }

        private void setBtnMicrophoneOpenState(boolean toOpen) {
            isMicrophoneOpen = toOpen;
            PLVCommonLog.d(TAG, "setBtnMicrophoneOpenState->" + toOpen);
            if (isMicrophoneOpen) {
                ivMic.setImageResource(R.drawable.plvlw_linkmic_microphone_state_open);
                tvMic.setText(R.string.plv_linkmic_microphone_mute_3);
            } else {
                ivMic.setImageResource(R.drawable.plvlw_linkmic_microphone_state_close);
                tvMic.setText(R.string.plv_linkmic_microphone_unmute_3);
            }
        }
    }
}
