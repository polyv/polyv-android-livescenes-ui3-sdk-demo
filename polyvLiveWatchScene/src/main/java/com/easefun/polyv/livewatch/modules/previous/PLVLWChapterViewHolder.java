package com.easefun.polyv.livewatch.modules.previous;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.easefun.polyv.livecommon.ui.widget.itemview.PLVBaseViewData;
import com.easefun.polyv.livecommon.ui.widget.itemview.holder.PLVBaseViewHolder;
import com.easefun.polyv.livewatch.R;
import com.plv.livescenes.previous.model.PLVChapterDataVO;

/**
 * Author:lzj
 * Time:2021/12/29
 * Description: 章节的ViewHolder
 */
public class PLVLWChapterViewHolder extends PLVBaseViewHolder<PLVBaseViewData, PLVLWChapterAdapter> {

    // <editor-fold defaultstate="collapsed" desc="变量">
    private PLVChapterDataVO chapterDataVO;
    private View chapterStatusIm;
    private TextView chapterStatusTv;
    private TextView titleTv;
    private TextView timeTv;

    private boolean isPopupTheme = false;
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="构造方法">
    public PLVLWChapterViewHolder(View itemView, PLVLWChapterAdapter adapter, boolean isPopupTheme) {
        super(itemView, adapter);
        chapterStatusIm = findViewById(R.id.plvlw_chapter_item_status_im);
        chapterStatusTv = findViewById(R.id.plvlw_chapter_item_status_tv);
        titleTv = findViewById(R.id.plvlw_chapter_item_title_tv);
        timeTv = findViewById(R.id.plvlw_chapter_item_time_tv);
        this.isPopupTheme = isPopupTheme;
    }
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="数据处理">
    @Override
    public void processData(PLVBaseViewData data, final int position) {
        super.processData(data, position);
        chapterDataVO = (PLVChapterDataVO) data.getData();
        if (adapter.getCurrentPosition() == position) {
            chapterStatusIm.setVisibility(View.VISIBLE);
            chapterStatusTv.setVisibility(View.INVISIBLE);
            timeTv.setTextColor(itemView.getResources().getColor(R.color.plvlw_theme_bg_blue));
            titleTv.setTextColor(itemView.getResources().getColor(R.color.plvlw_theme_bg_blue));
        } else {
            chapterStatusIm.setVisibility(View.INVISIBLE);
            chapterStatusTv.setVisibility(View.VISIBLE);
            timeTv.setTextColor(itemView.getResources().getColor(isPopupTheme ? R.color.plvlw_neutral_light_black_40 : R.color.plvlw_neutral_dark_white_40));
            titleTv.setTextColor(itemView.getResources().getColor(isPopupTheme ? R.color.plvlw_neutral_light_black : R.color.plvlw_neutral_dark_white));
        }
        chapterStatusTv.setText((position + 1) <= 9 ? "0" + (position + 1) : (position + 1) + "");
        chapterStatusTv.setTextColor(itemView.getResources().getColor(isPopupTheme ? R.color.plvlw_neutral_light_black_40 : R.color.plvlw_neutral_dark_white_40));
        timeTv.setText(timeFormat(String.valueOf(chapterDataVO.getTimeStamp())));
        titleTv.setText(chapterDataVO.getTitle());
        itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                adapter.callChangeVideoSeekClick(chapterDataVO.getTimeStamp(), position);
            }
        });
    }
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="内部方法">

    /**
     * 格式化时间 66s -> 00:01:06
     *
     * @param timeStamp 时间
     * @return
     */
    private String timeFormat(String timeStamp) {
        int time = Integer.parseInt(timeStamp);
        int second = time % 60;
        int min = time / 60 % 60;
        int hour = time / 3600;
        String s = String.format("%02d", second);
        String m = String.format("%02d", min);
        String h = String.format("%02d", hour);
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append(h);
        stringBuffer.append(":");
        stringBuffer.append(m);
        stringBuffer.append(":");
        stringBuffer.append(s);
        return stringBuffer.toString();
    }
    // </editor-fold>
}
