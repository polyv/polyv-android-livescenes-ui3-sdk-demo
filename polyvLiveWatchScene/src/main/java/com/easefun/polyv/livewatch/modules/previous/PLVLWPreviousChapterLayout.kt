package com.easefun.polyv.livewatch.modules.previous

import android.content.Context
import android.content.res.Configuration
import androidx.fragment.app.Fragment
import androidx.viewpager.widget.ViewPager
import androidx.appcompat.app.AppCompatActivity
import android.util.AttributeSet
import android.widget.FrameLayout
import android.widget.ImageView
import com.easefun.polyv.livecommon.ui.widget.itemview.adapter.PLVViewPagerAdapter
import com.easefun.polyv.livecommon.ui.widget.magicindicator.PLVMagicIndicator
import com.easefun.polyv.livecommon.ui.widget.magicindicator.PLVViewPagerHelper
import com.easefun.polyv.livecommon.ui.widget.magicindicator.buildins.commonnavigator.PLVCommonNavigator
import com.easefun.polyv.livecommon.ui.widget.magicindicator.buildins.commonnavigator.abs.IPLVPagerIndicator
import com.easefun.polyv.livecommon.ui.widget.magicindicator.buildins.commonnavigator.abs.IPLVPagerTitleView
import com.easefun.polyv.livecommon.ui.widget.magicindicator.buildins.commonnavigator.abs.PLVCommonNavigatorAdapter
import com.easefun.polyv.livecommon.ui.widget.magicindicator.buildins.commonnavigator.indicators.PLVLinePagerIndicator
import com.easefun.polyv.livecommon.ui.widget.magicindicator.buildins.commonnavigator.titles.PLVColorTransitionPagerTitleView
import com.easefun.polyv.livecommon.ui.widget.magicindicator.buildins.commonnavigator.titles.PLVSimplePagerTitleView
import com.easefun.polyv.livecommon.ui.widget.menudrawer.PLVMenuDrawer
import com.easefun.polyv.livecommon.ui.widget.menudrawer.Position
import com.easefun.polyv.livewatch.R
import com.easefun.polyv.livewatch.scenes.hidePopupMenu
import com.easefun.polyv.livewatch.scenes.showPopupMenu
import com.plv.thirdpart.blankj.utilcode.util.ConvertUtils
import com.plv.thirdpart.blankj.utilcode.util.ScreenUtils

class PLVLWPreviousChapterLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {
    private val closeIv by lazy { findViewById<ImageView>(R.id.plvlw_previous_close_iv) }
    private val tabIndicator by lazy { findViewById<PLVMagicIndicator>(R.id.plvlw_previous_tab_indicator) }
    private val tabViewPager by lazy { findViewById<ViewPager>(R.id.plvlw_previous_tab_view_pager) }
    private val tabViewList = mutableListOf<Fragment>()
    private val tabTitleList = mutableListOf<String>()

    init {
        inflate(context, R.layout.plvlw_previous_chapter_layout, this)
        closeIv.setOnClickListener {
            hide()
        }
        initViewPager()
    }

    override fun onConfigurationChanged(newConfig: Configuration?) {
        super.onConfigurationChanged(newConfig)
        hide()
    }

    private fun initViewPager() {
        tabViewPager.offscreenPageLimit = Int.MAX_VALUE shr 1
        tabViewPager.adapter = PLVViewPagerAdapter((context as AppCompatActivity).supportFragmentManager, tabViewList)
        val commonNavigator = PLVCommonNavigator(context)
        commonNavigator.adapter = object : PLVCommonNavigatorAdapter() {
            override fun getCount(): Int {
                return tabTitleList.size
            }

            override fun getTitleView(context: Context, index: Int): IPLVPagerTitleView? {
                if (tabTitleList.isEmpty() || tabTitleList.size < index + 1) {
                    return null
                }
                val simplePagerTitleView: PLVSimplePagerTitleView = PLVColorTransitionPagerTitleView(context)
                simplePagerTitleView.setPadding(ConvertUtils.dp2px(16f), 0, ConvertUtils.dp2px(16f), 0)
                simplePagerTitleView.normalColor = context.resources.getColor(R.color.plvlw_neutral_light_black_60)
                simplePagerTitleView.selectedColor = context.resources.getColor(R.color.plvlw_neutral_light_black_80)
                simplePagerTitleView.text = tabTitleList[index]
                simplePagerTitleView.textSize = 14f
                simplePagerTitleView.setOnClickListener { tabViewPager.currentItem = index }
                return simplePagerTitleView
            }

            override fun getIndicator(context: Context): IPLVPagerIndicator {
                val linePagerIndicator = PLVLinePagerIndicator(context)
                linePagerIndicator.mode = PLVLinePagerIndicator.MODE_WRAP_CONTENT
                linePagerIndicator.lineHeight = ConvertUtils.dp2px(2f).toFloat()
                linePagerIndicator.xOffset = ConvertUtils.dp2px(2f).toFloat()
                linePagerIndicator.yOffset = ConvertUtils.dp2px(6f).toFloat()
                linePagerIndicator.roundRadius = ConvertUtils.dp2px(1f).toFloat()
                linePagerIndicator.setColors(context.resources.getColor(R.color.plvlw_theme_bg_blue))
                return linePagerIndicator
            }
        }
        tabIndicator.navigator = commonNavigator
        PLVViewPagerHelper.bind(tabIndicator, tabViewPager)
    }

    fun hasTab(): Boolean {
        return tabViewList.size > 0
    }

    fun addTab(fragment: Fragment, tabName: String) {
        tabTitleList.add(tabName)
        tabViewList.add(fragment)
        refresh()
    }

    private fun refresh() {
        tabViewPager.adapter?.notifyDataSetChanged()
        tabIndicator.navigator.notifyDataSetChanged()
    }

    fun show() {
        val position = if (ScreenUtils.isPortrait()) Position.BOTTOM else Position.RIGHT
        val size = if (ScreenUtils.isPortrait()) ConvertUtils.dp2px(482F) else ScreenUtils.getScreenWidth().coerceAtMost(ScreenUtils.getScreenHeight())
        if (ScreenUtils.isPortrait()) {
            getChildAt(0).setBackgroundResource(R.drawable.plvlw_common_popup_background_port)
        } else {
            getChildAt(0).setBackgroundResource(R.drawable.plvlw_common_popup_background_land)
        }
        context.showPopupMenu(this, position, size)
    }

    fun hide() {
        context.hidePopupMenu(this)
    }
}