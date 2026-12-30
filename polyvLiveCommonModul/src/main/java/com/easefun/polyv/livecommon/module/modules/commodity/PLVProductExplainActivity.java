package com.easefun.polyv.livecommon.module.modules.commodity;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.ImageView;

import com.easefun.polyv.livecommon.R;
import com.easefun.polyv.livecommon.module.utils.PLVLanguageUtil;
import com.easefun.polyv.livecommon.ui.window.PLVBaseActivity;
import com.plv.foundationsdk.PLVChannelKey;
import com.plv.foundationsdk.rx.PLVRxBus;
import com.plv.livescenes.feature.pagemenu.product.PLVProductExplainWebView;

import net.plv.android.jsbridge.BridgeHandler;
import net.plv.android.jsbridge.CallBackFunction;

public class PLVProductExplainActivity extends PLVBaseActivity {
    private static final String EXTRA_PRODUCT_ID = "productId";
    private static final String EXTRA_APP_PARAMS = "appParams";
    private static final String EXTRA_CHANNEL_KEY = "channelKey";
    private PLVProductExplainWebView productExplainWebView;
    private ImageView backIv;
    private PLVChannelKey channelKey;

    public static void start(Context context, int productId, String appParams, PLVChannelKey channelKey) {
        PLVRxBus.get(channelKey).post(new PLVProductExplainEvent(true));
        Intent intent = new Intent(context, PLVProductExplainActivity.class);
        intent.putExtra(EXTRA_PRODUCT_ID, productId);
        intent.putExtra(EXTRA_APP_PARAMS, appParams);
        intent.putExtra(EXTRA_CHANNEL_KEY, channelKey);
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.plv_product_explain_layout);
        channelKey = getIntent().getParcelableExtra(EXTRA_CHANNEL_KEY);
        initView();
    }

    @Override
    public void finish() {
        PLVRxBus.get(channelKey).post(new PLVProductExplainEvent(false));
        super.finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (productExplainWebView != null) {
            productExplainWebView.removeAllViews();
            ViewParent viewParent = productExplainWebView.getParent();
            if (viewParent instanceof ViewGroup) {
                ViewGroup viewGroup = (ViewGroup) viewParent;
                viewGroup.removeView(productExplainWebView);
            }
            productExplainWebView.destroy();
            productExplainWebView = null;
        }
    }

    private void initView() {
        int productId = getIntent().getIntExtra(EXTRA_PRODUCT_ID, 0);
        final String appParams = getIntent().getStringExtra(EXTRA_APP_PARAMS);
        productExplainWebView = findViewById(R.id.plv_product_explain_web);
        productExplainWebView.initWebView(channelKey);
        productExplainWebView.setProductId(productId);
        productExplainWebView.setLang(PLVLanguageUtil.isENLanguage() ? PLVProductExplainWebView.LANG_EN : PLVProductExplainWebView.LANG_ZH);
        productExplainWebView.setOnNeedUpdateNativeAppParamsInfoHandler(new BridgeHandler() {
                    @Override
                    public void handler(String s, CallBackFunction callBackFunction) {
                        callBackFunction.onCallBack(appParams);
                    }
                })
                .setOnReceiverEventBackToLiveHandler(new BridgeHandler() {
                    @Override
                    public void handler(String s, CallBackFunction callBackFunction) {
                        finish();
                    }
                });
        productExplainWebView.loadWeb();

        backIv = findViewById(R.id.plv_back_iv);
        backIv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    public static class PLVProductExplainEvent {
        public boolean isShow;

        public PLVProductExplainEvent(boolean isShow) {
            this.isShow = isShow;
        }
    }
}
