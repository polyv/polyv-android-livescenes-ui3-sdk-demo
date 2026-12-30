package com.easefun.polyv.livewatch.modules.content.tabcontent;

import android.arch.lifecycle.Observer;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.easefun.polyv.livecommon.module.modules.player.live.enums.PLVLiveStateEnum;
import com.easefun.polyv.livecommon.module.modules.player.playback.model.datasource.database.entity.PLVPlaybackCacheVideoVO;
import com.easefun.polyv.livecommon.module.modules.player.playback.model.enums.PLVPlaybackCacheDownloadStatusEnum;
import com.easefun.polyv.livecommon.module.modules.player.playback.prsenter.PLVPlaybackCacheVideoViewModel;
import com.easefun.polyv.livecommon.ui.window.PLVBaseFragment;
import com.easefun.polyv.livewatch.R;
import com.plv.foundationsdk.component.di.PLVDependManager;

/**
 * @author Hoshiiro
 */
public class PLVLWDescOfflineFragment extends PLVBaseFragment {

    private PLVPlaybackCacheVideoViewModel playbackCacheVideoViewModel;

    private View rootView;
    private RelativeLayout parentLy;
    private RelativeLayout topLy;
    private ImageView liveCoverIv;
    private TextView titleTv;
    private TextView statusTv;
    private View splitView;

    private boolean isCachedPlaybackVideo;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        if (rootView != null) {
            return rootView;
        }
        rootView = inflater.inflate(R.layout.plvlw_desc_offline_layout, null);
        initView();
        return rootView;
    }

    private void initView() {
        findView();
        initViewModel();
        observeCacheVideo();
    }

    private void initViewModel() {
        playbackCacheVideoViewModel = PLVDependManager.onScope(getContext()).get(PLVPlaybackCacheVideoViewModel.class);
    }

    private void findView() {
        parentLy = rootView.findViewById(R.id.plvlw_parent_ly);
        topLy = rootView.findViewById(R.id.plvlw_top_ly);
        liveCoverIv = rootView.findViewById(R.id.plvlw_live_cover_iv);
        titleTv = rootView.findViewById(R.id.plvlw_title_tv);
        statusTv = rootView.findViewById(R.id.plvlw_status_tv);
        splitView = rootView.findViewById(R.id.plvlw_split_view);
    }

    private void observeCacheVideo() {
        playbackCacheVideoViewModel.getPlaybackCacheUpdateLiveData()
                .observe(this, new Observer<PLVPlaybackCacheVideoVO>() {
                    @Override
                    public void onChanged(@Nullable PLVPlaybackCacheVideoVO playbackCacheVideoVO) {
                        if (playbackCacheVideoVO == null) {
                            return;
                        }
                        titleTv.setText(playbackCacheVideoVO.getTitle());
                        isCachedPlaybackVideo = playbackCacheVideoVO.getDownloadStatusEnum() == PLVPlaybackCacheDownloadStatusEnum.DOWNLOADED;
                        updateLiveStatus();
                    }
                });
    }

    private void updateLiveStatus() {
        final PLVLiveStateEnum liveStateEnum = isCachedPlaybackVideo ? PLVLiveStateEnum.PLAYBACK_CACHED : PLVLiveStateEnum.PLAYBACK;
        statusTv.setText(liveStateEnum.getDescription());
        statusTv.setCompoundDrawablesWithIntrinsicBounds(R.drawable.plvlw_play_status_blue, 0, 0, 0);
        statusTv.setTextColor(getResources().getColor(R.color.plvlw_theme_bg_blue));
        statusTv.setBackgroundColor(R.drawable.plvlw_desc_bg_status_blue_10);
    }

}
