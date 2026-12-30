package com.easefun.polyv.livewatch.modules.content.toolbar.moresetting.actions

import android.app.Activity
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager
import com.easefun.polyv.livecommon.module.utils.PLVLanguageUtil
import com.easefun.polyv.livecommon.module.utils.layout.PLVFrameLayout
import com.easefun.polyv.livecommon.ui.widget.menudrawer.Position
import com.easefun.polyv.livewatch.R
import com.easefun.polyv.livewatch.scenes.hidePopupMenu
import com.easefun.polyv.livewatch.scenes.showPopupMenu
import com.plv.thirdpart.blankj.utilcode.util.ConvertUtils
import com.plv.thirdpart.blankj.utilcode.util.ScreenUtils

/**
 * @author Hoshiiro
 */
class PLVLWMoreSwitchLanguageAction @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVLWMoreSettingAction(context, attrs, defStyleAttr) {

    private val switchLanguageLayout by lazy { PLVLWMoreSwitchLanguageLayout(context) }

    override fun iconResource(): Int = R.drawable.plvlw_more_switch_language_icon

    override fun titleResource(): Int = R.string.plv_live_language_switch

    override fun onInit(liveRoomDataManager: IPLVLiveRoomDataManager) {
        switchLanguageLayout.init(liveRoomDataManager)
    }

    override fun onClick(v: View?) {
        switchLanguageLayout.show()
    }

}

class PLVLWMoreSwitchLanguageLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVFrameLayout(context, attrs, defStyleAttr) {

    private val moreSwitchLanguageTitleTv by lazy { findViewById<TextView>(R.id.plvlw_more_switch_language_title_tv) }
    private val moreSwitchLanguageZhHans by lazy { findViewById<TextView>(R.id.plvlw_more_switch_language_zh_hans) }
    private val moreSwitchLanguageZhHant by lazy { findViewById<TextView>(R.id.plvlw_more_switch_language_zh_hant) }
    private val moreSwitchLanguageJp by lazy { findViewById<TextView>(R.id.plvlw_more_switch_language_jp) }
    private val moreSwitchLanguageKo by lazy { findViewById<TextView>(R.id.plvlw_more_switch_language_ko) }
    private val moreSwitchLanguageEn by lazy { findViewById<TextView>(R.id.plvlw_more_switch_language_en) }

    init {
        LayoutInflater.from(context).inflate(R.layout.plvlw_more_switch_language_layout, this)
        moreSwitchLanguageZhHans.initLanguage(PLVLanguageUtil.LANGUAGE_CHINESE_SIMPLIFIED)
        moreSwitchLanguageZhHant.initLanguage(PLVLanguageUtil.LANGUAGE_CHINESE_TRADITIONAL)
        moreSwitchLanguageJp.initLanguage(PLVLanguageUtil.LANGUAGE_JAPANESE)
        moreSwitchLanguageKo.initLanguage(PLVLanguageUtil.LANGUAGE_KOREAN)
        moreSwitchLanguageEn.initLanguage(PLVLanguageUtil.LANGUAGE_EN)
    }

    private fun TextView.initLanguage(language: Int) {
        this@initLanguage.isSelected = PLVLanguageUtil.isEqualsLanguage(language)
        this@initLanguage.setOnClickListener { switchLanguage(language) }
    }

    fun show() {
        if (ScreenUtils.isPortrait()) {
            getChildAt(0).setBackgroundResource(R.drawable.plvlw_common_popup_background_port)
            context.showPopupMenu(this, Position.BOTTOM, ConvertUtils.dp2px(400F))
        } else {
            getChildAt(0).setBackgroundResource(R.drawable.plvlw_common_popup_background_land)
            context.showPopupMenu(this, Position.END, ConvertUtils.dp2px(375F))
        }
    }

    private fun switchLanguage(language: Int) {
        if (PLVLanguageUtil.isEqualsLanguage(language)) {
            context.hidePopupMenu(this)
            return
        }
        PLVLanguageUtil.recreateWithLanguage(liveRoomDataManager.config.channelId, language, context as Activity)
    }

}