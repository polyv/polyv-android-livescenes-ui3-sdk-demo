package com.easefun.polyv.livewatch.modules.linkmic.widget;

import android.graphics.Rect;
import androidx.recyclerview.widget.RecyclerView;
import android.view.View;

import com.plv.foundationsdk.utils.PLVScreenUtils;

/**
 * date: 2020/8/27
 * author: HWilliamgo
 * description: 横屏连麦列表的ItemDecoration
 */
public class PLVLWLinkMicRvLandscapeItemDecoration extends RecyclerView.ItemDecoration {

    // <editor-fold defaultstate="collapsed" desc="变量">
    //距离底部的偏移量
    private int bottomOffset = 0;
    //距离顶部的偏移量
    private int topOffset = 0;
    //距离左侧的偏移量
    private int leftOffset = 0;
    //距离右侧的偏移量
    private int rightOffset = 0;
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="设置横竖屏">
    public void setLandscape() {
        topOffset = PLVScreenUtils.dip2px(8);
        bottomOffset = 0;
        rightOffset = 0;
        leftOffset = 0;
    }

    public void setPortrait() {
        topOffset = 0;
        bottomOffset = PLVScreenUtils.dip2px(8);
        rightOffset = 0;
        leftOffset = PLVScreenUtils.dip2px(8);
    }
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="RecyclerView.ItemDecoration接口实现">
    @Override
    public void getItemOffsets(Rect outRect, View view, RecyclerView parent, RecyclerView.State state) {
        //普通直播讲师item不可见；三分屏讲师item可见；
        //根据item可见性设置分割线
        if(view.getVisibility() == View.VISIBLE) {
            outRect.bottom = bottomOffset;
            outRect.top = topOffset;
            outRect.right = rightOffset;
            outRect.left = leftOffset;
        }
    }
    // </editor-fold>

}
