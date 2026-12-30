package com.easefun.polyv.livewatch.modules.content.tabcontent

import com.easefun.polyv.livecommon.ui.window.PLVSimpleWebViewFragment

class PLVLWIFrameFragment : PLVSimpleWebViewFragment() {
    var content: String = ""
    override fun isLoadUrl(): Boolean {
        return true
    }

    override fun urlOrHtmlText(): String? {
        return content
    }

    override fun isUseActionView(): Boolean {
        return false //isLoadUrl true need use false, or else go to default browser
    }
}