package com.easefun.polyv.livewatch.modules.content.tabcontent

import android.view.ViewGroup
import com.easefun.polyv.livecommon.ui.widget.webview.PLVWebViewContentUtils
import com.easefun.polyv.livecommon.ui.window.PLVSimpleWebViewFragment
import com.plv.foundationsdk.utils.PLVFormatUtils
import com.plv.thirdpart.blankj.utilcode.util.ConvertUtils

class PLVLWTextFragment : PLVSimpleWebViewFragment() {
    var content: String = ""
        set(value) {
            field = PLVWebViewContentUtils.toWebViewContent(value, "#ADADC0")
        }

    override fun getBackgroundColor(): Int {
        return PLVFormatUtils.parseColor("#202127")
    }

    override fun isLoadUrl(): Boolean {
        return false
    }

    override fun urlOrHtmlText(): String? {
        return content
    }

    override fun configLayout(parentLy: ViewGroup) {
        parentLy.setPadding(ConvertUtils.dp2px(16f), 0, ConvertUtils.dp2px(16f), 0)
    }
}