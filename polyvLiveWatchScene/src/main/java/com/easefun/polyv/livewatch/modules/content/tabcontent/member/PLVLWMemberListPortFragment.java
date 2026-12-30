package com.easefun.polyv.livewatch.modules.content.tabcontent.member;

import static com.plv.foundationsdk.utils.PLVTimeUnit.minutes;

import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager;
import com.easefun.polyv.livecommon.module.modules.chatroom.presenter.PLVChatroomPresenter;
import com.easefun.polyv.livecommon.module.modules.chatroom.view.PLVAbsChatroomView;
import com.easefun.polyv.livecommon.ui.window.PLVBaseFragment;
import com.easefun.polyv.livewatch.R;
import com.easefun.polyv.livewatch.modules.content.tabcontent.member.adapter.PLVLWMemberListAdapter;
import com.plv.foundationsdk.rx.PLVTimer;
import com.plv.livescenes.model.PLVLiveViewerListVO;

import java.util.List;

import io.reactivex.disposables.Disposable;
import io.reactivex.functions.Consumer;

/**
 * @author Hoshiiro
 */
public class PLVLWMemberListPortFragment extends PLVBaseFragment {

    private TextView pageMenuMemberListRuleTv;
    private RecyclerView pageMenuMemberListRv;

    @Nullable
    private PLVLWMemberListRuleDescriptionLayout ruleDescriptionLayout;

    private final PLVLWMemberListAdapter memberListAdapter = new PLVLWMemberListAdapter();

    private boolean isVisibleToUser = false;
    @Nullable
    private IPLVLiveRoomDataManager liveRoomDataManager;
    private Disposable updateViewerListDisposable = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.plvlw_member_list_port_fragment, null);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        pageMenuMemberListRuleTv = findViewById(R.id.plvlw_page_menu_member_list_rule_tv);
        pageMenuMemberListRv = findViewById(R.id.plvlw_page_menu_member_list_rv);
        ruleDescriptionLayout = new PLVLWMemberListRuleDescriptionLayout(view.getContext());

        pageMenuMemberListRv.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        pageMenuMemberListRv.setAdapter(memberListAdapter);

        pageMenuMemberListRuleTv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (ruleDescriptionLayout != null) {
                    ruleDescriptionLayout.show();
                }
            }
        });
    }

    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(isVisibleToUser);
        this.isVisibleToUser = isVisibleToUser;
        if (isVisibleToUser && updateViewerListDisposable == null) {
            startUpdateViewerList();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        ruleDescriptionLayout = null;
        stopUpdateViewerList();
    }

    public void init(IPLVLiveRoomDataManager liveRoomDataManager) {
        this.liveRoomDataManager = liveRoomDataManager;
        if (liveRoomDataManager != null) {
            observeLiveViewerListUpdated(liveRoomDataManager);
        }
    }

    private void observeLiveViewerListUpdated(@NonNull IPLVLiveRoomDataManager liveRoomDataManager) {
        liveRoomDataManager.usePresenter(PLVChatroomPresenter.class).registerView(new PLVAbsChatroomView() {
            @Override
            public void onLiveViewerListUpdate(List<PLVLiveViewerListVO.Data.LiveViewer> liveViewerList) {
                memberListAdapter.updateList(liveViewerList);
            }
        });
    }

    private void startUpdateViewerList() {
        stopUpdateViewerList();
        updateViewerListDisposable = PLVTimer.timer((int) minutes(1).toMillis(), new Consumer<Long>() {
            @Override
            public void accept(Long aLong) throws Exception {
                if (!isVisibleToUser) {
                    stopUpdateViewerList();
                    return;
                }
                if (liveRoomDataManager != null) {
                    liveRoomDataManager.usePresenter(PLVChatroomPresenter.class).requestUpdateLiveViewerList();
                }
            }
        });
    }

    private void stopUpdateViewerList() {
        if (updateViewerListDisposable != null) {
            updateViewerListDisposable.dispose();
        }
        updateViewerListDisposable = null;
    }

}
