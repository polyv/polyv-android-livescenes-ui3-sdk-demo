package com.easefun.polyv.livewatch.modules.commodity;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.support.annotation.Nullable;

import com.easefun.polyv.livecommon.module.modules.player.floating.PLVFloatingPlayerConfig;
import com.easefun.polyv.livecommon.ui.window.PLVSimpleWebViewActivity;
import com.easefun.polyv.livewatch.modules.player.floating.PLVLWFloatingWindow;
import com.plv.foundationsdk.component.di.PLVDependManager;

/**
 * 商品详情页
 */
public class PLVLWCommodityDetailActivity extends PLVSimpleWebViewActivity {

    private static final String EXTRA_COMMODITY_DETAIL_URL = "commodityDetailUrl";
    private String commodityDetailUrl;

    private static PLVLWFloatingWindow floatingWindow;
    private boolean showFlag = false;

    public static void start(Context context, String commodityDetailUrl) {
        initFloatingWindow(context);
        Intent intent = new Intent(context, PLVLWCommodityDetailActivity.class);
        intent.putExtra(EXTRA_COMMODITY_DETAIL_URL, commodityDetailUrl);
        context.startActivity(intent);
    }

    private static void initFloatingWindow(Context context) {
        floatingWindow = PLVDependManager.onScope(context).get(PLVLWFloatingWindow.class);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        initData();
        super.onCreate(savedInstanceState);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (!PLVFloatingPlayerConfig.isAutoFloatingWhenGoHome() || !showFlag) {
            showFlag = true;
            floatingWindow.showByCommodityPage(true);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (!PLVFloatingPlayerConfig.isAutoFloatingWhenGoHome()) {
            floatingWindow.showByCommodityPage(false);
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        floatingWindow = null;
    }

    private void initData() {
        Intent intent = getIntent();
        commodityDetailUrl = intent.getStringExtra(EXTRA_COMMODITY_DETAIL_URL);
    }

    @Override
    protected boolean isLoadUrl() {
        return true;
    }

    @Override
    protected String urlOrHtmlText() {
        return commodityDetailUrl;
    }

    @Override
    protected boolean isUseActionView() {
        return false;
    }

}
