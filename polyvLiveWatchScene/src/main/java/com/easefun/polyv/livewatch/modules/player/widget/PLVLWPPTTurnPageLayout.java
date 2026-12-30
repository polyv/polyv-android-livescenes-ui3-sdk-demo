package com.easefun.polyv.livewatch.modules.player.widget;

import android.content.Context;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.easefun.polyv.livecommon.ui.widget.PLVTriangleIndicateTextView;
import com.easefun.polyv.livewatch.R;
import com.plv.livescenes.document.model.PLVPPTStatus;

/**
 * ppt翻页控件
 */
public class PLVLWPPTTurnPageLayout extends RelativeLayout implements View.OnClickListener {

    public static final String PPT_TURN_PAGE_PREVIOUS = "gotoPreviousStep";
    public static final String PPT_TURN_PAGE_NEXT = "gotoNextStep";
    public static final String PPT_TURN_PAGE_GO_BACK = "pptBtnBack";

    private PLVTriangleIndicateTextView pptTurnPageTipTv;
    private LinearLayout pptTurnPageLayout;
    private ImageView pptTurnPagePreviousIv;
    private TextView pptTurnPageProgressTv;
    private ImageView pptTurnPageNextIv;

    //当前页
    private int currentPage = 0;
    //最大页
    private int maxPage;
    //讲师操作工的最大页面
    private int teacherMaxPage;

    private int autoId = -1;

    private boolean isPreviousClickFlag = false;

    private OnPPTTurnPageListener onPPTTurnPageListener;

    public PLVLWPPTTurnPageLayout(@NonNull Context context) {
        this(context, null);
    }

    public PLVLWPPTTurnPageLayout(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public PLVLWPPTTurnPageLayout(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        LayoutInflater.from(getContext()).inflate(R.layout.plvlw_ppt_turn_page_layout, this);

        pptTurnPageTipTv = (PLVTriangleIndicateTextView) findViewById(R.id.plvlw_ppt_turn_page_tip_tv);
        pptTurnPageLayout = (LinearLayout) findViewById(R.id.plvlw_ppt_turn_page_layout);
        pptTurnPagePreviousIv = (ImageView) findViewById(R.id.plvlw_ppt_turn_page_previous_iv);
        pptTurnPageProgressTv = (TextView) findViewById(R.id.plvlw_ppt_turn_page_progress_tv);
        pptTurnPageNextIv = (ImageView) findViewById(R.id.plvlw_ppt_turn_page_next_iv);

        pptTurnPageProgressTv.setOnClickListener(this);
        pptTurnPagePreviousIv.setOnClickListener(this);
        pptTurnPageNextIv.setOnClickListener(this);

        pptTurnPagePreviousIv.setSelected(true);
        pptTurnPageNextIv.setSelected(true);
    }


    // <editor-fold defaultstate="collapsed" desc="对外接口">


    public void setOnPPTTurnPageListener(OnPPTTurnPageListener onPPTTurnPageListener) {
        this.onPPTTurnPageListener = onPPTTurnPageListener;
    }

    public void initPageData(@NonNull PLVPPTStatus plvpptStatus){
        if(plvpptStatus != null && plvpptStatus.getMaxTeacherOp() != null){
            PLVPPTStatus.MaxTeacherOp maxTeacherOp = plvpptStatus.getMaxTeacherOp();
            teacherMaxPage = maxTeacherOp.getPageId();
            currentPage = teacherMaxPage;
            maxPage = plvpptStatus.getTotal();

            updateStep();

        }


    }

    public void updatePageData(PLVPPTStatus plvpptStatus){
        if(plvpptStatus != null && plvpptStatus.getMaxTeacherOp() != null){
            PLVPPTStatus.MaxTeacherOp maxTeacherOp = plvpptStatus.getMaxTeacherOp();
            teacherMaxPage = maxTeacherOp.getPageId();
            if(autoId != plvpptStatus.getAutoId()){
                maxPage = plvpptStatus.getTotal();
                currentPage = plvpptStatus.getPageId();
            }
            updateStep();
        }
    }

    public void gotoPreviousStep(){
        //提示回到当前页
        if(!isPreviousClickFlag){
            pptTurnPageTipTv.setVisibility(View.VISIBLE);
            isPreviousClickFlag = true;
        } else {
            pptTurnPageTipTv.setVisibility(View.INVISIBLE);
        }
        currentPage--;
        if(pptTurnPagePreviousIv.isSelected() && onPPTTurnPageListener != null){
            onPPTTurnPageListener.onPPTTurnPage(PPT_TURN_PAGE_PREVIOUS);
        }
    }

    public void gotoNextStep(){
        if(currentPage >= teacherMaxPage){
            //不允许翻页超过讲师曾经翻过的最大页
            return;
        }
        //提示回到当前页
        if(!isPreviousClickFlag){
            pptTurnPageTipTv.setVisibility(View.VISIBLE);
            isPreviousClickFlag = true;
        } else {
            pptTurnPageTipTv.setVisibility(View.INVISIBLE);
        }
        currentPage++;
        if(pptTurnPageNextIv.isSelected() && onPPTTurnPageListener != null){
            onPPTTurnPageListener.onPPTTurnPage(PPT_TURN_PAGE_NEXT);
        }
    }

    public void goBackTeacherPage(){
        pptTurnPageTipTv.setVisibility(View.INVISIBLE);
        if(onPPTTurnPageListener != null){
            onPPTTurnPageListener.onPPTTurnPage(PPT_TURN_PAGE_GO_BACK);
        }
    }


    // </editor-fold >

    private void updateStep(){

        int page = currentPage + 1;
        if(page <= 1){
            pptTurnPagePreviousIv.setSelected(false);
            currentPage = 0;
        } else {
            pptTurnPagePreviousIv.setSelected(true);
        }

        if (currentPage >= teacherMaxPage){
            pptTurnPageNextIv.setSelected(false);
            currentPage = teacherMaxPage;
        } else {
            pptTurnPageNextIv.setSelected(true);
        }

        pptTurnPageProgressTv.setText(String.format("%s/%s", page, Math.max(page, maxPage)));
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.plvlw_ppt_turn_page_previous_iv) {
            gotoPreviousStep();
        } else if (view.getId() == R.id.plvlw_ppt_turn_page_next_iv){
            gotoNextStep();
        } else if (view.getId() == R.id.plvlw_ppt_turn_page_progress_tv){
            goBackTeacherPage();
        }
    }

    /**
     * PPT翻页回调
     */
    public interface OnPPTTurnPageListener {
        /**
         * PPT翻页回调
         * @param type 翻页类型（gotoPreviousStep、gotoNextStep、pptBtnBack）
         */
        void onPPTTurnPage(String type);
    }

}
