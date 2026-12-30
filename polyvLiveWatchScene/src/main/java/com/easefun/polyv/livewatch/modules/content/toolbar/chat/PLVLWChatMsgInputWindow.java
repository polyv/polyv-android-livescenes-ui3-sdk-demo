package com.easefun.polyv.livewatch.modules.content.toolbar.chat;

import android.Manifest;
import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v7.app.AlertDialog;
import android.support.v7.widget.GridLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewStub;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.easefun.polyv.livecommon.module.modules.chatroom.holder.PLVChatMessageBaseViewHolder;
import com.easefun.polyv.livecommon.module.modules.chatroom.presenter.PLVChatroomPresenter;
import com.easefun.polyv.livecommon.module.utils.PLVToast;
import com.easefun.polyv.livecommon.module.utils.imageloader.PLVImageLoader;
import com.easefun.polyv.livecommon.module.utils.imageloader.glide.PLVImageUtils;
import com.easefun.polyv.livecommon.module.utils.span.PLVFaceManager;
import com.easefun.polyv.livecommon.module.utils.span.PLVTextFaceLoader;
import com.easefun.polyv.livecommon.ui.widget.PLVImagePreviewPopupWindow;
import com.easefun.polyv.livecommon.ui.window.PLVInputWindow;
import com.easefun.polyv.livescenes.chatroom.send.img.PolyvSendChatImageHelper;
import com.easefun.polyv.livescenes.chatroom.send.img.PolyvSendLocalImgEvent;
import com.easefun.polyv.livescenes.model.PLVEmotionImageVO;
import com.easefun.polyv.livewatch.R;
import com.easefun.polyv.livewatch.modules.content.toolbar.chat.adapter.PLVLWEmojiListAdapter;
import com.easefun.polyv.livewatch.modules.content.toolbar.chat.adapter.PLVLWEmotionPersonalListAdapter;
import com.easefun.polyv.livewatch.modules.content.toolbar.chat.utils.PLVLWChatroomUtils;
import com.plv.foundationsdk.permission.PLVFastPermission;
import com.plv.foundationsdk.permission.PLVOnPermissionCallback;
import com.plv.foundationsdk.utils.PLVScreenUtils;
import com.plv.thirdpart.blankj.utilcode.util.ConvertUtils;
import com.plv.thirdpart.blankj.utilcode.util.ScreenUtils;
import com.plv.thirdpart.blankj.utilcode.util.ToastUtils;
import com.plv.thirdpart.blankj.utilcode.util.Utils;

import java.util.ArrayList;
import java.util.List;

/**
 * 聊天信息输入窗口
 */
public class PLVLWChatMsgInputWindow extends PLVInputWindow implements View.OnClickListener {
    // <editor-fold defaultstate="collapsed" desc="变量">
    private static final int REQUEST_SELECT_IMG = 0x01;//选择图片请求标志
    public static final String OPEN_EMOJI_PANEL = "open_emoji_panel";
    public static final String ANSWER_USER_NAME = "answer_user_name";
    public static final String ANSWER_USER_CONTENT = "answer_user_content";
    public static final String ANSWER_USER_IMG_URL = "answer_user_img_url";
    public static final String ANSWER_USER_IMG_WIDTH = "answer_user_img_width";
    public static final String ANSWER_USER_IMG_HEIGHT = "answer_user_img_height";

    //params
    private boolean openEmojiPanel;
    private String answerUserName;
    private String answerUserContent;
    private String answerUserImgUrl;
    private double answerUserImgWidth;
    private double answerUserImgHeight;

    private boolean isInitEmotion = false;


    //view
    private ImageView plvlwChatroomSelEmojiIv;
    private ImageView plvlwChatroomSelImgIv;
    private EditText plvlwChatroomChatMsgInputEt;
    private RecyclerView plvlwChatroomEmojiRv;
    private ImageView plvlwChatroomMsgDeleteIv;
    private ViewGroup plvlwEmojiListLayout;
    private RelativeLayout plvlwChatroomAnswerLy;
    private TextView plvlwChatroomAnswerUserContentTv;
    private ImageView plvlwChatroomAnswerUserImgIv;
    private TextView plvlwChatroomCloseAnswerWindowTv;
    private ImageView plvlwEmojiTabEmojiIv;
    private ImageView plvlwEmojiTabPersonalIv;
    private RecyclerView emojiPersonalRv;
    @Nullable
    private TextView plvlwChatroomChatMsgSendTvLand;
    @Nullable
    private TextView chatroomChatMsgSendTvPort;
    private RecyclerView chatRecentUsedEmojiRv;
    private ImageView chatInputQuizIcon;
    private View chatInputQuizSplit;
    //个性化表情预览弹窗
    private PLVImagePreviewPopupWindow emotionPreviewWindow;

    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="生命周期">
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initParams();
        initView();
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_SELECT_IMG && resultCode == Activity.RESULT_OK) {
            final Uri selectedUri = data.getData();
            if (selectedUri != null) {
                sendImg(PLVImageUtils.transformUriToFilePath(this, selectedUri));
            } else {
                PLVToast.Builder.context(this)
                        .setText(R.string.plv_chat_cannot_retrieve_selected_image)
                        .build()
                        .show();

            }
        }
    }
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="初始化参数">
    private void initParams() {
        Intent intent = getIntent();
        openEmojiPanel = intent.getBooleanExtra(OPEN_EMOJI_PANEL, false);
        answerUserName = intent.getStringExtra(ANSWER_USER_NAME);
        answerUserContent = intent.getStringExtra(ANSWER_USER_CONTENT);
        answerUserImgUrl = intent.getStringExtra(ANSWER_USER_IMG_URL);
        answerUserImgWidth = intent.getDoubleExtra(ANSWER_USER_IMG_WIDTH, 0);
        answerUserImgHeight = intent.getDoubleExtra(ANSWER_USER_IMG_HEIGHT, 0);
        if (answerUserImgWidth == 0) {
            answerUserImgWidth = ConvertUtils.dp2px(40);
        }
        if (answerUserImgHeight == 0) {
            answerUserImgHeight = ConvertUtils.dp2px(40);
        }
    }
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="初始化view">

    private void inflateView() {
        ViewStub chatMsgInputViewStub;
        if (PLVScreenUtils.isPortrait(this)) {
            chatMsgInputViewStub = findViewById(R.id.plvlw_chatroom_chat_msg_input_layout_port_view_stub);
        } else {
            chatMsgInputViewStub = findViewById(R.id.plvlw_chatroom_chat_msg_input_layout_land_view_stub);
        }
        chatMsgInputViewStub.inflate();
    }

    private void initView() {
        plvlwChatroomSelEmojiIv = findViewById(R.id.plvlw_chatroom_sel_emoji_iv);
        plvlwChatroomSelImgIv = findViewById(R.id.plvlw_chatroom_sel_img_iv);
        plvlwChatroomChatMsgInputEt = findViewById(R.id.plvlw_chatroom_chat_msg_input_et);
        plvlwChatroomEmojiRv = findViewById(R.id.emoji_rv);
        plvlwChatroomMsgDeleteIv = findViewById(R.id.delete_msg_iv);
        plvlwEmojiListLayout = findViewById(R.id.plvlw_emoji_list_layout);
        plvlwChatroomAnswerLy = findViewById(R.id.plvlw_chatroom_answer_ly);
        plvlwChatroomAnswerUserContentTv = findViewById(R.id.plvlw_chatroom_answer_user_content_tv);
        plvlwChatroomAnswerUserImgIv = findViewById(R.id.plvlw_chatroom_answer_user_img_iv);
        plvlwChatroomCloseAnswerWindowTv = findViewById(R.id.plvlw_chatroom_close_answer_window_tv);
        plvlwEmojiTabEmojiIv = findViewById(R.id.plvlw_emoji_tab_emoji_iv);
        plvlwEmojiTabPersonalIv = findViewById(R.id.plvlw_emoji_tab_personal_iv);
        emojiPersonalRv = findViewById(R.id.emoji_personal_rv);
        plvlwChatroomChatMsgSendTvLand = findViewById(R.id.plvlw_chatroom_chat_msg_send_tv_land);
        chatroomChatMsgSendTvPort = findViewById(R.id.plvlw_chatroom_chat_msg_send_tv_port);
        chatRecentUsedEmojiRv = findViewById(R.id.plvlw_chat_recent_used_emoji_rv);
        chatInputQuizIcon = findViewById(R.id.plvlw_chat_input_quiz_icon);
        chatInputQuizSplit = findViewById(R.id.plvlw_chat_input_quiz_split);

        emotionPreviewWindow = new PLVImagePreviewPopupWindow(this);

        plvlwEmojiTabEmojiIv.setOnClickListener(this);
        plvlwEmojiTabPersonalIv.setOnClickListener(this);
        plvlwChatroomSelEmojiIv.setOnClickListener(this);
        plvlwChatroomSelImgIv.setOnClickListener(this);
        plvlwChatroomMsgDeleteIv.setOnClickListener(this);
        if (chatroomChatMsgSendTvPort != null) {
            chatroomChatMsgSendTvPort.setOnClickListener(this);
        }
        plvlwChatroomCloseAnswerWindowTv.setOnClickListener(this);
        if (plvlwChatroomChatMsgSendTvLand != null) {
            plvlwChatroomChatMsgSendTvLand.setOnClickListener(this);
        }

        plvlwChatroomChatMsgInputEt.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEND) {
                    postMsgWithAnswer();
                    return true;
                }
                return false;
            }
        });

        //初始化表情布局
        initEmojiList();
        initRecentUsedEmojiList();
        //添加弹层按钮和布局
        addPopupButton(plvlwChatroomSelEmojiIv);
        addPopupLayout(plvlwEmojiListLayout);
        //初始化回复布局
        if (!TextUtils.isEmpty(answerUserContent)) {
            plvlwChatroomAnswerLy.setVisibility(View.VISIBLE);
            SpannableStringBuilder nickSpan = new SpannableStringBuilder(answerUserName + "：");
            CharSequence charSequenceContent = PLVTextFaceLoader.messageToSpan(PLVChatroomPresenter.convertSpecialString(answerUserContent), ConvertUtils.dp2px(12), Utils.getApp());
            plvlwChatroomAnswerUserContentTv.setText(nickSpan.append(charSequenceContent));
        } else if (!TextUtils.isEmpty(answerUserImgUrl)) {
            plvlwChatroomAnswerLy.setVisibility(View.VISIBLE);
            plvlwChatroomAnswerUserImgIv.setVisibility(View.VISIBLE);
            plvlwChatroomAnswerUserContentTv.setText(answerUserName + "：");
            PLVChatMessageBaseViewHolder.fitChatImgWH((int) answerUserImgWidth, (int) answerUserImgHeight, plvlwChatroomAnswerUserImgIv, 40, 0);
            PLVImageLoader.getInstance().loadImage(answerUserImgUrl, plvlwChatroomAnswerUserImgIv);
        } else {
            plvlwChatroomAnswerLy.setVisibility(View.GONE);
        }

        initQuizIcon();

        if (openEmojiPanel) {
            plvlwChatroomSelEmojiIv.performClick();
        }
    }

    private void initEmojiList() {
        plvlwChatroomEmojiRv.setHasFixedSize(true);
        if (ScreenUtils.isPortrait()) {
            GridLayoutManager gridLayoutManager = new GridLayoutManager(plvlwChatroomEmojiRv.getContext(), 7, GridLayoutManager.VERTICAL, false);
            plvlwChatroomEmojiRv.setLayoutManager(gridLayoutManager);
            ViewGroup.LayoutParams layoutParams = plvlwEmojiListLayout.getLayoutParams();
            layoutParams.height = ConvertUtils.dp2px(323);
            plvlwEmojiListLayout.setPadding(0, 0, 0, 0);
            plvlwEmojiListLayout.setLayoutParams(layoutParams);
        } else {
            GridLayoutManager gridLayoutManager = new GridLayoutManager(plvlwChatroomEmojiRv.getContext(), 14, GridLayoutManager.VERTICAL, false);
            plvlwChatroomEmojiRv.setLayoutManager(gridLayoutManager);
            ViewGroup.LayoutParams layoutParams = plvlwEmojiListLayout.getLayoutParams();
            layoutParams.height = ConvertUtils.dp2px(179);
            plvlwEmojiListLayout.setPadding(ConvertUtils.dp2px(60), 0, ConvertUtils.dp2px(60), 0);
            plvlwEmojiListLayout.setLayoutParams(layoutParams);
        }
        plvlwChatroomEmojiRv.addItemDecoration(new RecyclerView.ItemDecoration() {
            @Override
            public void getItemOffsets(Rect outRect, View view, RecyclerView parent, RecyclerView.State state) {
                outRect.bottom = ConvertUtils.dp2px(16);
            }
        });
        PLVLWEmojiListAdapter emojiListAdapter = new PLVLWEmojiListAdapter();
        emojiListAdapter.setOnViewActionListener(new PLVLWEmojiListAdapter.OnViewActionListener() {
            @Override
            public void onEmojiViewClick(String emoKey) {
                boolean canInputMessage = (inputListener instanceof MessageSendListener) && ((MessageSendListener) inputListener).canInputMessage();
                if (!canInputMessage) {
                    return;
                }
                PLVLWChatroomUtils.appendEmo(emoKey, plvlwChatroomChatMsgInputEt);
                PLVLWChatroomUtils.onEmojiUsed(emoKey);
            }
        });
        plvlwChatroomEmojiRv.setAdapter(emojiListAdapter);
    }

    private void initRecentUsedEmojiList() {
        chatRecentUsedEmojiRv.setHasFixedSize(true);
        PLVLWEmojiListAdapter emojiListAdapter = new PLVLWEmojiListAdapter();
        if (ScreenUtils.isPortrait()) {
            GridLayoutManager gridLayoutManager = new GridLayoutManager(plvlwChatroomEmojiRv.getContext(), 7, GridLayoutManager.VERTICAL, false);
            chatRecentUsedEmojiRv.setLayoutManager(gridLayoutManager);
            PLVLWChatroomUtils.updateRecentUsedEmoji(emojiListAdapter, 7);
        } else {
            GridLayoutManager gridLayoutManager = new GridLayoutManager(plvlwChatroomEmojiRv.getContext(), 14, GridLayoutManager.VERTICAL, false);
            chatRecentUsedEmojiRv.setLayoutManager(gridLayoutManager);
            PLVLWChatroomUtils.updateRecentUsedEmoji(emojiListAdapter, 14);
        }
        emojiListAdapter.setOnViewActionListener(new PLVLWEmojiListAdapter.OnViewActionListener() {
            @Override
            public void onEmojiViewClick(String emoKey) {
                boolean canInputMessage = (inputListener instanceof MessageSendListener) && ((MessageSendListener) inputListener).canInputMessage();
                if (!canInputMessage) {
                    return;
                }
                PLVLWChatroomUtils.appendEmo(emoKey, plvlwChatroomChatMsgInputEt);
                PLVLWChatroomUtils.onEmojiUsed(emoKey);
            }
        });
        chatRecentUsedEmojiRv.setAdapter(emojiListAdapter);
    }

    private void initQuizIcon() {
        final Runnable updateQuizIcon = new Runnable() {
            @Override
            public void run() {
                final boolean showQuizIcon = inputListener instanceof MessageSendListener && ((MessageSendListener) inputListener).isShowQuizIcon();
                final boolean quizIconSelected = inputListener instanceof MessageSendListener && ((MessageSendListener) inputListener).isQuizIconSelected();
                final String hint = inputListener instanceof MessageSendListener ? ((MessageSendListener) inputListener).getChatInputHint() : null;
                chatInputQuizIcon.setVisibility(showQuizIcon ? View.VISIBLE : View.GONE);
                chatInputQuizSplit.setVisibility(showQuizIcon ? View.VISIBLE : View.GONE);
                chatInputQuizIcon.setSelected(quizIconSelected);
                plvlwChatroomChatMsgInputEt.setHint(hint);
                if (quizIconSelected) {
                    plvlwChatroomSelImgIv.setVisibility(View.GONE);
                    plvlwEmojiTabPersonalIv.setVisibility(View.GONE);
                    changeEmojiTab(true);
                } else {
                    plvlwChatroomSelImgIv.setVisibility(View.VISIBLE);
                    plvlwEmojiTabPersonalIv.setVisibility(View.VISIBLE);
                }
            }
        };
        updateQuizIcon.run();
        chatInputQuizIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (inputListener instanceof MessageSendListener) {
                    boolean toSelectQuizTab = !chatInputQuizIcon.isSelected();
                    ((MessageSendListener) inputListener).onChangeQuizTab(toSelectQuizTab);
                    if (!toSelectQuizTab) {
                        boolean canInputMessage = (inputListener instanceof MessageSendListener) && ((MessageSendListener) inputListener).canInputMessage();
                        if (!canInputMessage) {
                            plvlwChatroomChatMsgInputEt.setTag(plvlwChatroomChatMsgInputEt.getText());
                            plvlwChatroomChatMsgInputEt.setText("");
                            plvlwChatroomChatMsgInputEt.setEnabled(false);
                        }
                    } else {
                        if (plvlwChatroomChatMsgInputEt.getTag() != null) {
                            plvlwChatroomChatMsgInputEt.setText((CharSequence) plvlwChatroomChatMsgInputEt.getTag());
                        }
                        plvlwChatroomChatMsgInputEt.setEnabled(true);
                    }
                    updateQuizIcon.run();
                }
            }
        });
    }
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="内部API - 实现父类PLVInputWindow定义的方法">

    @Override
    public void setContentView(int layoutResID) {
        super.setContentView(layoutResID);
        inflateView();
    }

    @Override
    public boolean firstShowInput() {
        return true;
    }

    @Override
    public int layoutId() {
        return R.layout.plvlw_chatroom_chat_msg_input_window;
    }

    @Override
    public int bgViewId() {
        return R.id.plvlw_chatroom_chat_input_bg;
    }

    @Override
    public int inputViewId() {
        return R.id.plvlw_chatroom_chat_msg_input_et;
    }
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="聊天室 - 选择图片发送">
    private void requestSelectImg() {
        ArrayList<String> permissions = new ArrayList<>(1);
        permissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
        PLVFastPermission.getInstance()
                .start(this, permissions, new PLVOnPermissionCallback() {
                    @Override
                    public void onAllGranted() {
                        selectImg();
                    }

                    @Override
                    public void onPartialGranted(ArrayList<String> grantedPermissions, ArrayList<String> deniedPermissions, ArrayList<String> deniedForeverP) {
                        if (deniedForeverP.size() > 0) {
                            showRequestPermissionDialog(getString(R.string.plv_chat_send_img_error_tip_permission_denied));
                        } else {
                            PLVToast.Builder.context(PLVLWChatMsgInputWindow.this)
                                    .setText(R.string.plv_chat_send_img_error_tip_permission_cancel)
                                    .build()
                                    .show();
                        }
                    }
                });
    }

    private void selectImg() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(Intent.createChooser(intent, getString(R.string.plv_chat_chooser_sel_img)), REQUEST_SELECT_IMG);
    }

    private void showRequestPermissionDialog(String message) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.plv_common_dialog_tip)
                .setMessage(message)
                .setPositiveButton(R.string.plv_common_dialog_confirm, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        PLVFastPermission.getInstance().jump2Settings(PLVLWChatMsgInputWindow.this);
                    }
                })
                .setNegativeButton(R.string.plv_common_dialog_cancel, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                    }
                }).setCancelable(false).show();
    }

    private void sendImg(String picturePath) {
        PolyvSendLocalImgEvent sendLocalImgEvent = new PolyvSendLocalImgEvent();
        sendLocalImgEvent.setImageFilePath(picturePath);
        int[] pictureWh = PolyvSendChatImageHelper.getPictureWh(picturePath);
        sendLocalImgEvent.setWidth(pictureWh[0]);
        sendLocalImgEvent.setHeight(pictureWh[1]);

        if (inputListener instanceof MessageSendListener) {
            ((MessageSendListener) inputListener).onSendImg(sendLocalImgEvent);
        }
        requestClose();
    }
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="聊天室 - 提交信息">
    private void postMsgWithAnswer() {
        boolean canInputMessage = (inputListener instanceof MessageSendListener) && ((MessageSendListener) inputListener).canInputMessage();
        if (!canInputMessage) {
            return;
        }
        if (plvlwChatroomAnswerLy.getVisibility() != View.VISIBLE) {
            postMsg();
        } else {
            String message = plvlwChatroomChatMsgInputEt.getText().toString();
            if (message.trim().length() == 0) {
                ToastUtils.showLong(R.string.plv_chat_toast_send_text_empty);
            } else {
                boolean sendResult = true;
                if (inputListener instanceof MessageSendListener) {
                    sendResult = ((MessageSendListener) inputListener).onSendQuoteMsg(message);
                }
                if (sendResult) {
                    plvlwChatroomChatMsgInputEt.setText("");
                    requestClose();
                }
            }
        }
    }
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="点击事件">
    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.plvlw_chatroom_sel_emoji_iv) {
            togglePopupLayout(plvlwChatroomSelEmojiIv, plvlwEmojiListLayout);
        } else if (id == R.id.delete_msg_iv) {
            PLVLWChatroomUtils.deleteEmoText(plvlwChatroomChatMsgInputEt);
        } else if (id == R.id.plvlw_chatroom_chat_msg_send_tv_land
                || id == R.id.plvlw_chatroom_chat_msg_send_tv_port) {
            postMsgWithAnswer();
        } else if (id == R.id.plvlw_chatroom_sel_img_iv) {
            boolean canInputMessage = (inputListener instanceof MessageSendListener) && ((MessageSendListener) inputListener).canInputMessage();
            if (!canInputMessage) {
                return;
            }
            if (inputListener != null) {
                ((MessageSendListener) inputListener).onRequestSelectImage();
            }
            requestClose();
        } else if (id == R.id.plvlw_chatroom_close_answer_window_tv) {
            plvlwChatroomAnswerLy.setVisibility(View.GONE);
            ((MessageSendListener) inputListener).onCloseQuote();
        } else if (id == R.id.plvlw_emoji_tab_emoji_iv) {
            changeEmojiTab(true);
        } else if (id == R.id.plvlw_emoji_tab_personal_iv) {
            changeEmojiTab(false);
        }
    }
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="表情">
    private void initEmotionTab() {
        final List<PLVEmotionImageVO.EmotionImage> emotionList = PLVFaceManager.getInstance().getEmotionList();
        if (isInitEmotion || emotionList.isEmpty()) {
            return;
        }
        PLVLWChatroomUtils.initEmojiPersonalList(emojiPersonalRv, 5, emotionList, new PLVLWEmotionPersonalListAdapter.OnViewActionListener() {
            @Override
            public void onEmotionViewClick(PLVEmotionImageVO.EmotionImage emotionImage) {
                boolean canInputMessage = (inputListener instanceof MessageSendListener) && ((MessageSendListener) inputListener).canInputMessage();
                if (!canInputMessage) {
                    return;
                }
                //发送图片表情
                boolean sendResult = true;
                if (inputListener instanceof MessageSendListener) {
                    sendResult = ((MessageSendListener) inputListener).onSendEmotion(emotionImage.getId());
                }
                if (sendResult) {
                    requestClose();
                } else {
                    ToastUtils.showShort(R.string.plv_chat_emotion_send_fail);
                }
            }

            @Override
            public void onEmotionViewLongClick(PLVEmotionImageVO.EmotionImage emotionImage, View view) {
                emotionPreviewWindow.showInTopCenter(emotionImage.getUrl(), view);
            }
        });
        isInitEmotion = true;
    }


    private void changeEmojiTab(boolean isEmoji) {
        initEmotionTab();
        plvlwEmojiTabEmojiIv.setSelected(isEmoji);
        plvlwEmojiTabPersonalIv.setSelected(isEmoji);
        int selectColor = getResources().getColor(R.color.plvlw_chat_input_emoji_tab_selected_background);
        int unSelectColor = getResources().getColor(R.color.plvlw_chat_input_emoji_tab_layout_background);
        plvlwEmojiTabEmojiIv.setBackgroundColor(isEmoji ? selectColor : unSelectColor);
        plvlwEmojiTabPersonalIv.setBackgroundColor(isEmoji ? unSelectColor : selectColor);
        //切换rv的表情库
        if (isEmoji) {
            //显示emoji表情库
            plvlwChatroomEmojiRv.setVisibility(View.VISIBLE);
            plvlwChatroomMsgDeleteIv.setVisibility(View.VISIBLE);
            emojiPersonalRv.setVisibility(View.INVISIBLE);
        } else {
            //显示个性表情包
            plvlwChatroomEmojiRv.setVisibility(View.INVISIBLE);
            plvlwChatroomMsgDeleteIv.setVisibility(View.INVISIBLE);
            emojiPersonalRv.setVisibility(View.VISIBLE);
        }
    }
    // </editor-fold >

    // <editor-fold defaultstate="collapsed" desc="内部类 - 信息发送监听器">
    public interface MessageSendListener extends InputListener {
        void onSendImg(PolyvSendLocalImgEvent imgEvent);

        void onRequestSelectImage();

        boolean onSendQuoteMsg(String message);

        /**
         * 发送个性表情
         */
        boolean onSendEmotion(String emotionId);

        boolean isShowQuizIcon();

        boolean isQuizIconSelected();

        String getChatInputHint();

        boolean canInputMessage();

        void onChangeQuizTab(boolean toSelectQuizTab);

        void onCloseQuote();
    }
    // </editor-fold>
}
