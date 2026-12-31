package com.easefun.polyv.livewatch.modules.chatroom.content

import android.content.Context
import androidx.viewpager.widget.ViewPager
import androidx.appcompat.app.AppCompatActivity
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager
import com.easefun.polyv.livecommon.module.utils.layout.PLVFrameLayout
import com.easefun.polyv.livecommon.ui.widget.PLVSimpleViewPager
import com.easefun.polyv.livecommon.ui.widget.itemview.adapter.PLVViewPagerAdapter
import com.easefun.polyv.livewatch.R
import com.easefun.polyv.livewatch.modules.chatroom.content.fragment.PLVLWChatContentLiveFragment
import com.easefun.polyv.livewatch.modules.chatroom.content.fragment.PLVLWChatContentQuizFragment
import com.easefun.polyv.livewatch.modules.chatroom.content.fragment.PLVLWChatMessageFilterType
import com.easefun.polyv.livewatch.modules.chatroom.widget.PLVLWChatTabIndicatorLayout
import com.plv.socket.event.PLVBaseEvent
import com.plv.socket.event.chat.PLVTAnswerEvent
import com.plv.socket.event.redpack.PLVRedPaperEvent

/**
 * @author Hoshiiro
 */
private const val TAG = "PLVLWChatContentLayout"

class PLVLWChatContentLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVFrameLayout(context, attrs, defStyleAttr) {

    private val chatContentViewPager by lazy { findViewById<PLVSimpleViewPager>(R.id.plvlw_chat_content_view_pager) }
    private val chatTabIndicatorLayout by lazy { findViewById<PLVLWChatTabIndicatorLayout>(R.id.plvlw_chat_tab_indicator_layout) }

    private var liveChatFragment: PLVLWChatContentLiveFragment? = null
    private var quizFragment: PLVLWChatContentQuizFragment? = null

    private var onViewActionListener: OnViewActionListener? = null

    private var hasChatTab = false
    private var hasQuizTab = false
    private var lastWidth: Int = 0

    init {
        LayoutInflater.from(context).inflate(R.layout.plvlw_chat_content_layout, this)
    }

    fun initChatTabs(hasChatTab: Boolean, hasQuizTab: Boolean) {
        this.hasChatTab = hasChatTab
        this.hasQuizTab = hasQuizTab
    }

    override fun onInit(liveRoomDataManager: IPLVLiveRoomDataManager) {
        if (liveRoomDataManager.config.isLive) {
            if (hasChatTab) {
                initLiveChatFragment()
            }
            if (hasQuizTab) {
                initQuizFragment()
            }
        } else {
            if (hasChatTab) {
                initLiveChatFragment()
            }
            if (hasQuizTab) {
                initQuizFragment()
            }
        }

        initViewPager()
    }

    private fun initLiveChatFragment() {
        liveChatFragment = PLVLWChatContentLiveFragment()
        liveChatFragment?.init(liveRoomDataManager)
        liveChatFragment?.setOnViewActionListener(object : PLVLWChatContentLiveFragment.OnViewActionListener {
            override fun onReceiveRedPaper(event: PLVRedPaperEvent) {
                onViewActionListener?.onReceiveRedPaper(event)
            }

            override fun onOpenRewardLayout() {
                onViewActionListener?.onOpenRewardLayout()
            }

            override fun onShowAnnouncement() {
                onViewActionListener?.onShowAnnouncement()
            }

            override fun onReplyMessage(event: PLVBaseEvent) {
                onViewActionListener?.onReplyMessage(event)
            }

            override fun getVideoCurrentPosition(): Int {
                return onViewActionListener?.getVideoCurrentPosition() ?: 0
            }
        })
    }

    private fun initQuizFragment() {
        quizFragment = PLVLWChatContentQuizFragment()
        quizFragment?.init(liveRoomDataManager)
        quizFragment?.setOnViewActionListener(object : PLVLWChatContentQuizFragment.OnViewActionListener {
            override fun onQuizNewMessage(answerEvent: PLVTAnswerEvent) {
                onViewActionListener?.onQuizNewMessage(answerEvent)
            }
        })
    }

    private fun initViewPager() {
        chatContentViewPager.offscreenPageLimit = Int.MAX_VALUE shr 1
        val adapter = PLVViewPagerAdapter(
            (context as AppCompatActivity).supportFragmentManager,
            listOfNotNull(liveChatFragment, quizFragment)
        )
        chatContentViewPager.adapter = adapter
        if (adapter.count > 1) {
            chatTabIndicatorLayout.bindViewPager(chatContentViewPager)
        } else {
            chatTabIndicatorLayout.visibility = View.GONE
        }

        callbackQuizTabState()
        chatContentViewPager.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
            override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {

            }

            override fun onPageSelected(position: Int) {
                callbackQuizTabState()
            }

            override fun onPageScrollStateChanged(state: Int) {

            }
        })
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        if (lastWidth != width) {
            lastWidth = width
            // rv force measure child when width changed
            liveChatFragment?.setLayoutManagerMeasureCacheEnabled(false)
            quizFragment?.setLayoutManagerMeasureCacheEnabled(false)
        }
        super.onLayout(changed, left, top, right, bottom)
        liveChatFragment?.setLayoutManagerMeasureCacheEnabled(true)
        quizFragment?.setLayoutManagerMeasureCacheEnabled(true)
    }

    fun setOnViewActionListener(onViewActionListener: OnViewActionListener) {
        this.onViewActionListener = onViewActionListener
        callbackQuizTabState()
    }

    fun changeQuizTab(toSelectQuizTab: Boolean) {
        val adapter = chatContentViewPager.adapter as? PLVViewPagerAdapter ?: return
        val index = adapter.fragments.indexOfFirst {
            val isQuizTab = it is PLVLWChatContentQuizFragment
            toSelectQuizTab == isQuizTab
        }
        if (index >= 0) {
            chatContentViewPager.setCurrentItem(index, true)
        }
    }

    fun setMessageFilterType(filterType: PLVLWChatMessageFilterType) {
        liveChatFragment?.chatMessageFilterType = filterType
    }

    fun getMessageFilterType(): PLVLWChatMessageFilterType {
        return liveChatFragment?.chatMessageFilterType ?: PLVLWChatMessageFilterType.SHOW_ALL
    }

    private fun callbackQuizTabState() {
        val adapter = chatContentViewPager.adapter as? PLVViewPagerAdapter ?: return
        val index = chatContentViewPager.currentItem
        if (index < 0 || index >= adapter.count) {
            return
        }
        val isQuizTab = adapter.getItem(index) is PLVLWChatContentQuizFragment
        onViewActionListener?.onChatQuizTabStateChanged(hasChatTab, hasQuizTab, isQuizTab)
    }

    interface OnViewActionListener {
        fun onReceiveRedPaper(event: PLVRedPaperEvent)
        fun onOpenRewardLayout()
        fun onChatQuizTabStateChanged(hasChatTab: Boolean, hasQuizTab: Boolean, isSelectQuizTab: Boolean)
        fun onQuizNewMessage(answerEvent: PLVTAnswerEvent)
        fun onShowAnnouncement()
        fun onReplyMessage(event: PLVBaseEvent)
        fun getVideoCurrentPosition(): Int
    }

}