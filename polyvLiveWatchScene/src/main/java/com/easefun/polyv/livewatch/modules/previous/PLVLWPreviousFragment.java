package com.easefun.polyv.livewatch.modules.previous;

import android.content.Context;
import android.graphics.Rect;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.easefun.polyv.livecommon.module.modules.previous.contract.IPLVPreviousPlaybackContract;
import com.easefun.polyv.livecommon.module.modules.previous.customview.PLVPreviousAdapter;
import com.easefun.polyv.livecommon.module.modules.previous.customview.PLVPreviousView;
import com.easefun.polyv.livecommon.ui.window.PLVBaseFragment;
import com.easefun.polyv.livewatch.R;
import com.plv.thirdpart.blankj.utilcode.util.ConvertUtils;

/**
 * 回放往期Fragment
 */
public class PLVLWPreviousFragment extends PLVBaseFragment {
    // <editor-fold defaultstate="collapsed" desc="变量">
    //回放视频view
    private PLVPreviousView plvPreviousView;

    //presenter
    private IPLVPreviousPlaybackContract.IPreviousPlaybackPresenter previousPresenter;

    //</editor-fold>

    // <editor-fold defaultstate="collapsed" desc="生命周期">

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.plvlw_playback_previous_fragment, container, false);
        initView();
        return view;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (plvPreviousView != null) {
            plvPreviousView.onDestroy();
            //Fragment销毁的时候移除掉plvPreviousView
            ((ViewGroup) view).removeView(plvPreviousView);
        }
    }

    //</editor-fold>

    // <editor-fold defaultstate="collapsed" desc="初始化view">
    private void initView() {
        //将回放列表view添加进来
        if (plvPreviousView != null) {
            ViewGroup.LayoutParams layoutParams = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            ((ViewGroup) view).addView(plvPreviousView, layoutParams);

        }
    }

    //</editor-fold>

    // <editor-fold defaultstate="collapsed" desc="提供方法">

    /**
     * 初始化-获取presenter来注册
     *
     * @param presenter presenter
     */
    public void init(IPLVPreviousPlaybackContract.IPreviousPlaybackPresenter presenter, Context context, boolean isPopupTheme) {
        this.previousPresenter = presenter;

        PLVPreviousView.Builder builder = new PLVPreviousView.Builder(context);
        //创建PLVPreviousView
        plvPreviousView = builder.create();
        PLVLWPreviousAdapter plvlcPreviousAdapter = new PLVLWPreviousAdapter();
        plvlcPreviousAdapter.setPopupTheme(isPopupTheme);
        plvlcPreviousAdapter.setOnViewActionListener(new PLVPreviousAdapter.OnViewActionListener() {
            @Override
            public void changeVideoVidClick(String vid, String fileId) {
                plvPreviousView.changePlaybackVideoVid(vid, fileId);
            }
        });
        builder.setAdapter(plvlcPreviousAdapter)
                .setRecyclerViewItemDecoration(new RecyclerView.ItemDecoration() {
                    @Override
                    public void getItemOffsets(Rect outRect, View view, RecyclerView parent, RecyclerView.State state) {
                        outRect.left = ConvertUtils.dp2px(16);
                        outRect.top = ConvertUtils.dp2px(16);
                    }
                })
                .setRecyclerViewLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        plvPreviousView.setParams(builder);
        //注册presenter
        if (previousPresenter != null) {
            previousPresenter.registerView(plvPreviousView.getPreviousView());
        }
    }
    //</editor-fold>


}
