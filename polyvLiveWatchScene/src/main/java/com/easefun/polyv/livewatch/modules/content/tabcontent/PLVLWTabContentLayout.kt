package com.easefun.polyv.livewatch.modules.content.tabcontent

import android.arch.lifecycle.LifecycleOwner
import android.arch.lifecycle.Observer
import android.content.Context
import android.support.v4.app.Fragment
import android.support.v4.app.FragmentStatePagerAdapter
import android.support.v4.view.ViewPager
import android.support.v7.app.AppCompatActivity
import android.util.AttributeSet
import android.view.View
import com.easefun.polyv.livecommon.module.config.PLVLiveScene
import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager
import com.easefun.polyv.livecommon.module.data.PLVStatefulData
import com.easefun.polyv.livecommon.module.modules.commodity.viewmodel.PLVCommodityViewModel
import com.easefun.polyv.livecommon.module.modules.previous.contract.IPLVPreviousPlaybackContract.IPreviousPlaybackPresenter
import com.easefun.polyv.livecommon.module.modules.previous.presenter.PLVPreviousPlaybackPresenter
import com.easefun.polyv.livecommon.module.utils.layout.PLVFrameLayout
import com.easefun.polyv.livecommon.module.utils.layout.PLVLayoutHost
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
import com.easefun.polyv.livescenes.model.PolyvLiveClassDetailVO
import com.easefun.polyv.livewatch.R
import com.easefun.polyv.livewatch.R.string
import com.easefun.polyv.livewatch.modules.chatroom.PLVLWChatroomFragment
import com.easefun.polyv.livewatch.modules.chatroom.content.fragment.PLVLWChatMessageFilterType
import com.easefun.polyv.livewatch.modules.content.tabcontent.member.PLVLWMemberListPortFragment
import com.easefun.polyv.livewatch.modules.previous.PLVLWChapterFragment
import com.easefun.polyv.livewatch.modules.previous.PLVLWPreviousChapterLayout
import com.easefun.polyv.livewatch.modules.previous.PLVLWPreviousFragment
import com.plv.foundationsdk.component.di.PLVDependManager
import com.plv.foundationsdk.utils.PLVAppUtils
import com.plv.livescenes.access.PLVChannelFeature
import com.plv.livescenes.access.PLVChannelFeatureManager
import com.plv.livescenes.config.PLVLiveChannelType.PPT
import com.plv.livescenes.model.PLVLiveClassDetailVO
import com.plv.livescenes.playback.video.PLVPlaybackListType.VOD
import com.plv.socket.event.PLVBaseEvent
import com.plv.socket.event.chat.PLVTAnswerEvent
import com.plv.socket.event.interact.PLVShowLotteryEvent
import com.plv.socket.event.interact.PLVShowPushCardEvent
import com.plv.socket.event.redpack.PLVRedPaperEvent
import com.plv.thirdpart.blankj.utilcode.util.ConvertUtils
import com.plv.thirdpart.blankj.utilcode.util.NetworkUtils

class PLVLWTabContentLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVFrameLayout(context, attrs, defStyleAttr) {
    private val tabIndicator by lazy { findViewById<PLVMagicIndicator>(R.id.plvlw_tab_indicator) }
    private val tabViewPager by lazy { findViewById<ViewPager>(R.id.plvlw_tab_view_pager) }
    private val tabViewList = mutableListOf<Fragment>()
    private val tabTitleList = mutableListOf<String>()
    private var onViewActionListener: OnViewActionListener? = null
    private var hasChatTab = false
    private var chatTabName: String? = null

    private val previousChapterLayout by lazy { PLVLWPreviousChapterLayout(context) }
    var previousPlaybackPresenter: IPreviousPlaybackPresenter? = null

    init {
        inflate(context, R.layout.plvlw_tab_content_layout, this)
        initViewPager()
    }

    override fun onInit(liveRoomDataManager: IPLVLiveRoomDataManager) {
        if (!NetworkUtils.isConnected()) {
            tryAddOfflineDescTabForPlaybackCache()
        }
        observeLiveDetail()
        observeShowPlaybackList()

        liveRoomDataManager.layoutHost.registerBackPressedHandler(this, PLVLayoutHost.BACK_PRIORITY_TAB_CONTENT)
    }

    override fun onRelease() {
        liveRoomDataManager.layoutHost.unregisterBackPressedHandler(this)
    }

    override fun onBackPressed(): Boolean {
        if ((tabViewPager.adapter?.count ?: 0) > 1) {
            return when (val selFragment = (tabViewPager.adapter as FragmentStatePagerAdapter).getItem(tabViewPager.currentItem)) {
                is PLVLWIFrameFragment -> selFragment.onBackPressed()
                is PLVLWChatroomFragment -> selFragment.onBackPressed()
                is PLVLWDescFragment -> selFragment.onBackPressed()
                is PLVLWTextFragment -> selFragment.onBackPressed()
                else -> false
            }
        }
        return super.onBackPressed()
    }

    fun setOnViewActionListener(onViewActionListener: OnViewActionListener) {
        this.onViewActionListener = onViewActionListener
    }

    fun changeQuizTab(toSelectQuizTab: Boolean) {
        tabViewList.forEach {
            if (it is PLVLWChatroomFragment) {
                it.changeQuizTab(toSelectQuizTab)
            }
        }
    }

    fun setChatMessageFilterType(filterType: PLVLWChatMessageFilterType) {
        tabViewList.forEach {
            if (it is PLVLWChatroomFragment) {
                it.setMessageFilterType(filterType)
            }
        }
    }

    fun getChatMessageFilterType(): PLVLWChatMessageFilterType {
        return tabViewList.filterIsInstance<PLVLWChatroomFragment>().firstOrNull()?.getMessageFilterType()
            ?: PLVLWChatMessageFilterType.SHOW_ALL
    }

    private fun initViewPager() {
        tabViewPager.offscreenPageLimit = Int.MAX_VALUE shr 1
        tabViewPager.adapter = PLVViewPagerAdapter((context as AppCompatActivity).supportFragmentManager, tabViewList)
        tabViewPager.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
            override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {

            }

            override fun onPageSelected(position: Int) {
                onViewActionListener?.onSelectedTabChanged(position, tabViewList[position])
            }

            override fun onPageScrollStateChanged(state: Int) {

            }
        })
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
                simplePagerTitleView.normalColor = context.resources.getColor(R.color.plvlw_neutral_dark_white_60)
                simplePagerTitleView.selectedColor = context.resources.getColor(R.color.plvlw_neutral_dark_white)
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
                linePagerIndicator.yOffset = ConvertUtils.dp2px(3f).toFloat()
                linePagerIndicator.roundRadius = ConvertUtils.dp2px(1f).toFloat()
                linePagerIndicator.setColors(context.resources.getColor(R.color.plvlw_theme_bg_blue))
                return linePagerIndicator
            }
        }
        tabIndicator.navigator = commonNavigator
        PLVViewPagerHelper.bind(tabIndicator, tabViewPager)
    }

    private fun refreshTab() {
        // 横屏模版且只有聊天室一个tab时 || 竖屏模版，不显示tab标题
        if (PLVLiveScene.LANDSCAPE == liveRoomDataManager.liveScene) {
            if (hasChatTab && tabViewList.size == 1) {
                tabTitleList.clear()
                tabIndicator.visibility = View.GONE
            } else if (hasChatTab && tabViewList.size != tabTitleList.size) {
                tabTitleList.add(0, chatTabName!!)
                tabIndicator.visibility = View.VISIBLE
            }
        } else {
            tabTitleList.clear()
            tabIndicator.visibility = View.GONE
        }
        tabViewPager.adapter?.notifyDataSetChanged()
        tabIndicator.navigator.notifyDataSetChanged()
        if (tabViewPager.currentItem >= tabViewList.size && (tabViewPager.adapter?.count ?: 0) > 0) {
            tabViewPager.currentItem = 0
            tabIndicator.onPageSelected(0)
        }
        if (tabViewPager.currentItem < tabViewList.size) {
            onViewActionListener?.onSelectedTabChanged(tabViewPager.currentItem, tabViewList[tabViewPager.currentItem])
        } else {
            onViewActionListener?.onSelectedTabChanged(-1, null)
        }
    }

    private fun tryAddOfflineDescTabForPlaybackCache() {
        if (PLVLiveScene.LANDSCAPE != liveRoomDataManager.liveScene) return
        if (liveRoomDataManager.config.isLive || tabTitleList.isNotEmpty() || tabViewList.isNotEmpty()) return
        val descOfflineFragment = PLVLWDescOfflineFragment()
        tabTitleList.add(PLVAppUtils.getString(string.plv_live_intro_2))
        tabViewList.add(descOfflineFragment)
        refreshTab()
    }

    private fun addDescTab(liveClassDetail: PolyvLiveClassDetailVO, tabName: String) {
        if (PLVLiveScene.LANDSCAPE != liveRoomDataManager.liveScene) return
        tabTitleList.add(tabName)
        val descFragment = PLVLWDescFragment()
        descFragment.classDetailVO = liveClassDetail
        descFragment.init(liveRoomDataManager)
        tabViewList.add(descFragment)
    }

    private fun addChatTab(hasChatMenu: Boolean, hasQuizMenu: Boolean, chatTabIndex: Int) {
        if (!hasChatMenu && !hasQuizMenu) return
        hasChatTab = true
        val index = chatTabIndex.coerceAtMost(tabViewList.size)
        tabTitleList.add(index, chatTabName ?: "")
        val chatroomFragment = PLVLWChatroomFragment()
        chatroomFragment.hasChatMenu = hasChatMenu
        chatroomFragment.hasQuizMenu = hasQuizMenu
        chatroomFragment.init(liveRoomDataManager)
        chatroomFragment.setOnViewActionListener(object : PLVLWChatroomFragment.OnViewActionListener {
            override fun onReceiveRedPaper(event: PLVRedPaperEvent) {
                onViewActionListener?.onReceiveRedPaper(event)
            }

            override fun onOpenRewardLayout() {
                onViewActionListener?.onOpenRewardLayout()
            }

            override fun onChatQuizTabStateChanged(hasChatTab: Boolean, hasQuizTab: Boolean, isSelectQuizTab: Boolean) {
                onViewActionListener?.onChatQuizTabStateChanged(hasChatTab, hasQuizTab, isSelectQuizTab)
            }

            override fun onQuizNewMessage(answerEvent: PLVTAnswerEvent) {
                onViewActionListener?.onQuizNewMessage(answerEvent)
            }

            override fun onShowAnnouncement() {
                onViewActionListener?.onShowAnnouncement()
            }

            override fun onShowCardPush(event: PLVShowPushCardEvent) {
                onViewActionListener?.onShowCardPush(event)
            }

            override fun onShowLottery(event: PLVShowLotteryEvent) {
                onViewActionListener?.onShowLottery(event)
            }

            override fun onShowQuestionnaire() {
                onViewActionListener?.onShowQuestionnaire()
            }

            override fun onReplyMessage(event: PLVBaseEvent) {
                onViewActionListener?.onReplyMessage(event)
            }

            override fun getVideoCurrentPosition(): Int {
                return onViewActionListener?.getVideoCurrentPosition() ?: 0
            }
        })
        tabViewList.add(index, chatroomFragment)
    }

    private fun addMemberListTab(tabName: String) {
        if (PLVLiveScene.LANDSCAPE != liveRoomDataManager.liveScene) return
        if (!liveRoomDataManager.config.isLive) return
        tabTitleList.add(tabName)
        val memberListFragment = PLVLWMemberListPortFragment()
        memberListFragment.init(liveRoomDataManager)
        tabViewList.add(memberListFragment)
    }

    private fun addTextTab(tabName: String, content: String) {
        if (PLVLiveScene.LANDSCAPE != liveRoomDataManager.liveScene) return
        tabTitleList.add(tabName)
        val textFragment = PLVLWTextFragment()
        textFragment.content = content
        tabViewList.add(textFragment)
    }

    private fun addIFrameTab(tabName: String, content: String) {
        if (PLVLiveScene.LANDSCAPE != liveRoomDataManager.liveScene) return
        tabTitleList.add(tabName)
        val iframeFragment = PLVLWIFrameFragment()
        iframeFragment.content = content
        tabViewList.add(iframeFragment)
    }

    private fun addTuWenTab(tabName: String) {
        if (PLVLiveScene.LANDSCAPE != liveRoomDataManager.liveScene) return
        tabTitleList.add(tabName)
        val tuWenFragment = PLVLWTuWenFragment()
        tuWenFragment.init(liveRoomDataManager)
        tabViewList.add(tuWenFragment)
    }

    private fun addQATab(tabName: String) {
        if (PLVLiveScene.LANDSCAPE != liveRoomDataManager.liveScene) return
        tabTitleList.add(tabName)
        val qaFragment = PLVLWQAFragment()
        qaFragment.init(liveRoomDataManager)
        tabViewList.add(qaFragment)
    }

    private fun addChapterTab(hasChapterMenu: Boolean, tabName: String) {
        if (!hasChapterMenu) return
        val chapterFragment = PLVLWChapterFragment()
        chapterFragment.init(PLVLiveScene.LANDSCAPE != liveRoomDataManager.liveScene)
        if (PLVLiveScene.LANDSCAPE != liveRoomDataManager.liveScene) {
            previousChapterLayout.addTab(chapterFragment, tabName)
            liveRoomDataManager.layoutHost.isShowPlaybackListButton.postValue(true)
        } else {
            tabTitleList.add(tabName)
            tabViewList.add(chapterFragment)
        }
    }

    private fun addPreviousTab(hasPreviousMenu: Boolean, tabName: String) {
        if (!hasPreviousMenu) return
        val previousFragment = PLVLWPreviousFragment()
        previousPlaybackPresenter = PLVPreviousPlaybackPresenter(liveRoomDataManager)
        previousFragment.init(previousPlaybackPresenter, context, PLVLiveScene.LANDSCAPE != liveRoomDataManager.liveScene)
        if (PLVLiveScene.LANDSCAPE != liveRoomDataManager.liveScene) {
            previousChapterLayout.addTab(previousFragment, tabName)
            liveRoomDataManager.layoutHost.isShowPlaybackListButton.postValue(true)
        } else {
            tabTitleList.add(tabName)
            tabViewList.add(previousFragment)
        }
        observePrevious()
    }

    private fun observePrevious() {
        // 监听vid的变更
        previousPlaybackPresenter?.data?.playbackVideoVidData?.observe((context as LifecycleOwner), Observer { vid ->
            if (vid?.first.isNullOrEmpty()) {
                return@Observer
            }
            onViewActionListener?.onChangeVideoVidAction(vid?.first ?: "", vid?.second ?: "")
        })

        // 监听进度的变更
        previousPlaybackPresenter?.data?.playBackVidoSeekData?.observe((context as LifecycleOwner), Observer { position ->
            if (position == null) {
                return@Observer
            }
            onViewActionListener?.onSeekToAction(position)
        })
    }

    private fun observeLiveDetail() {
        liveRoomDataManager.classDetailVO.observe(context as LifecycleOwner, object : Observer<PLVStatefulData<PolyvLiveClassDetailVO>> {
            override fun onChanged(data: PLVStatefulData<PolyvLiveClassDetailVO>?) {
                liveRoomDataManager.classDetailVO.removeObserver(this)
                if (data?.data?.data == null) {
                    tryAddOfflineDescTabForPlaybackCache()
                    return
                }
                var hasChatMenu = false
                var hasQuizMenu = false
                var hasPreviousMenu = liveRoomDataManager.config.videoListType == VOD
                        && !liveRoomDataManager.config.isLive
                        && liveRoomDataManager.config.vid.isEmpty()
                var previousTabName = PLVAppUtils.getString(string.plv_previous_title)
                val hasChapterTMenu = with(data.data.data) {
                    !liveRoomDataManager.config.isLive
                            && liveRoomDataManager.config.channelType == PPT
                            && "Y" == sectionEnabled
                            && (isHasPlayback || recordFileSimpleModel != null)
                }
                val chapterTabName = resources.getString(string.tab_chapter)
                var chatTabIndex = 1
                var index = -1
                var isAddedMemberListTab = false
                data.data.data.channelMenus?.forEach {
                    if (it == null) return
                    index++
                    when (it.menuType) {
                        PLVLiveClassDetailVO.MENUTYPE_DESC -> addDescTab(data.data, it.name)
                        PLVLiveClassDetailVO.MENUTYPE_CHAT -> {
                            hasChatMenu = it.isDisplayEnabled
                            chatTabName = it.name
                            chatTabIndex = index.coerceAtMost(1)
                        }

                        PLVLiveClassDetailVO.MENUTYPE_QUIZ -> hasQuizMenu = true
                        PLVLiveClassDetailVO.MENUTYPE_TEXT -> addTextTab(it.name, it.content)
                        PLVLiveClassDetailVO.MENUTYPE_IFRAME -> addIFrameTab(it.name, it.content)
                        PLVLiveClassDetailVO.MENUTYPE_TUWEN -> addTuWenTab(it.name)
                        PLVLiveClassDetailVO.MENUTYPE_QA -> addQATab(it.name)
                        PLVLiveClassDetailVO.MENUTYPE_PREVIOUS -> {
                            hasPreviousMenu = hasPreviousMenu || (!liveRoomDataManager.config.isLive && liveRoomDataManager.config.vid.isEmpty())
                            previousTabName = it.name
                        }
                        PLVLiveClassDetailVO.MENUTYPE_BUY -> {
                            PLVDependManager.onScope(context).get(PLVCommodityViewModel::class.java)
                                .notifyHasProductLayout(true)
                        }
                        PLVLiveClassDetailVO.MENUTYPE_MEMBERS -> {
                            addMemberListTab(it.name)
                            isAddedMemberListTab = true
                        }
                    }
                }
                if (PLVChannelFeatureManager.onChannel(liveRoomDataManager.config.channelId)
                        .isFeatureSupport(PLVChannelFeature.LIVE_SHOW_VIEWER_LIST) && !isAddedMemberListTab
                ) {
                    addMemberListTab(context.getString(string.plv_sdk_live_menu_name_members))
                }
                addChatTab(hasChatMenu, hasQuizMenu, chatTabIndex)
                addPreviousTab(hasPreviousMenu, previousTabName)
                addChapterTab(hasChapterTMenu, chapterTabName)
                refreshTab()
            }
        })
    }

    private fun observeShowPlaybackList() {
        liveRoomDataManager.layoutHost.showPlaybackListLayout.observe(context as LifecycleOwner, Observer {
            if (it == null) {
                return@Observer
            }
            if (previousChapterLayout.hasTab()) previousChapterLayout.show()
        })
    }

    interface OnViewActionListener {
        fun onSelectedTabChanged(position: Int, fragment: Fragment?)
        fun onReceiveRedPaper(event: PLVRedPaperEvent)
        fun onOpenRewardLayout()
        fun onChatQuizTabStateChanged(hasChatTab: Boolean, hasQuizTab: Boolean, isSelectQuizTab: Boolean)
        fun onQuizNewMessage(answerEvent: PLVTAnswerEvent)
        fun onShowAnnouncement()
        fun onChangeVideoVidAction(vid: String, fileId: String)
        fun onSeekToAction(progress: Int)
        fun onShowCardPush(event: PLVShowPushCardEvent)
        fun onShowLottery(event: PLVShowLotteryEvent)
        fun onShowQuestionnaire()
        fun onReplyMessage(event: PLVBaseEvent)
        fun getVideoCurrentPosition(): Int
    }
}