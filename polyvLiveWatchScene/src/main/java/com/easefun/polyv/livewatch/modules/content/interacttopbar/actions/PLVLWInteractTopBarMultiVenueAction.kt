package com.easefun.polyv.livewatch.modules.content.interacttopbar.actions

import androidx.lifecycle.LifecycleOwner
import android.content.Context
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager
import com.easefun.polyv.livecommon.module.modules.venue.enums.PLVVenueStatusEnum
import com.easefun.polyv.livecommon.module.modules.venue.viewmodel.PLVMultiVenueViewModel
import com.easefun.polyv.livecommon.module.utils.PLVLanguageUtil
import com.easefun.polyv.livecommon.module.utils.imageloader.PLVImageLoader
import com.easefun.polyv.livecommon.module.utils.layout.PLVFrameLayout
import com.easefun.polyv.livecommon.ui.widget.PLVOrientationSensibleLinearLayout
import com.easefun.polyv.livecommon.ui.widget.PLVRoundRectGradientTextView
import com.easefun.polyv.livecommon.ui.widget.menudrawer.Position
import com.easefun.polyv.livecommon.ui.widget.roundview.PLVRoundRectConstraintLayout
import com.easefun.polyv.livewatch.R
import com.easefun.polyv.livewatch.scenes.coroutineScope
import com.easefun.polyv.livewatch.scenes.showPopupMenu
import com.plv.foundationsdk.component.di.PLVDependManager
import com.plv.foundationsdk.component.livedata.waitFirst
import com.plv.livescenes.chatroom.event.PLVEventHelper
import com.plv.livescenes.feature.venues.model.PLVVenueDataVO
import com.plv.livescenes.feature.venues.model.PLVVenueStatusVO
import com.plv.livescenes.model.PLVLiveClassDetailVO.DataBean.MultiMeetingSettingBean
import com.plv.thirdpart.blankj.utilcode.util.ConvertUtils
import com.plv.thirdpart.blankj.utilcode.util.ScreenUtils
import com.plv.thirdpart.blankj.utilcode.util.StringUtils
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * @author Hoshiiro
 */
class PLVLWInteractTopBarMultiVenueAction @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVLWInteractTopBarAction(context, attrs, defStyleAttr) {

    private val multiVenueLayout by lazy { PLVLWInteractTopBarMultiVenueLayout(context) }

    override fun iconResource() = R.drawable.plvlw_interact_top_bar_multi_venue_icon

    override fun titleResource() = R.string.plv_multi_venue_title

    override fun onInit(liveRoomDataManager: IPLVLiveRoomDataManager) {
        multiVenueLayout.init(liveRoomDataManager)
        context.coroutineScope.launch {
            val multiVenueData = liveRoomDataManager.classDetailVO.waitFirst()?.data?.data?.multiMeetingSetting
            if (multiVenueData != null && multiVenueData.isMultiMeetingEnable) {
                multiVenueLayout.initMultiVenueData(multiVenueData)
                visibility = View.VISIBLE
            } else {
                visibility = View.GONE
            }
        }
    }

    override fun onClick(v: View?) {
        multiVenueLayout.show()
    }

}

class PLVLWInteractTopBarMultiVenueLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVFrameLayout(context, attrs, defStyleAttr) {

    private val interactTopBarMultiVenueLayoutRoot by lazy { findViewById<ConstraintLayout>(R.id.plvlw_interact_top_bar_multi_venue_layout_root) }
    private val interactTopBarMultiVenueTitle by lazy { findViewById<TextView>(R.id.plvlw_interact_top_bar_multi_venue_title) }
    private val interactTopBarMultiVenueCountLayout by lazy { findViewById<PLVOrientationSensibleLinearLayout>(R.id.plvlw_interact_top_bar_multi_venue_count_layout) }
    private val interactTopBarMultiVenueCountLabel by lazy { findViewById<TextView>(R.id.plvlw_interact_top_bar_multi_venue_count_label) }
    private val interactTopBarMultiVenueCountTv by lazy { findViewById<TextView>(R.id.plvlw_interact_top_bar_multi_venue_count_tv) }
    private val interactTopBarMultiVenueRv by lazy { findViewById<RecyclerView>(R.id.plvlw_interact_top_bar_multi_venue_rv) }

    private lateinit var viewModel: PLVMultiVenueViewModel
    private val adapter = MultiVenueAdapter()

    init {
        LayoutInflater.from(context).inflate(R.layout.plvlw_interact_top_bar_multi_venue_layout, this)
        interactTopBarMultiVenueRv.adapter = adapter
        interactTopBarMultiVenueRv.layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
    }

    override fun onInit(liveRoomDataManager: IPLVLiveRoomDataManager) {
        viewModel = PLVDependManager.onScope(context).get(PLVMultiVenueViewModel::class.java)
        adapter.currentChannelId = liveRoomDataManager.config.channelId
        adapter.onClickChangeVenue = {
            viewModel.setOnRequestLaunchOtherVenue(
                it.channelId.toString(),
                it.liveStatus == PLVVenueStatusEnum.playback.name
            )
        }
    }

    fun initMultiVenueData(multiVenueData: MultiMeetingSettingBean) {
        val channelId = liveRoomDataManager.config.channelId
        val mainVenueId = multiVenueData.mainChannelId.toString()
        adapter.mainVenueId = mainVenueId
        viewModel.getMultipleVenueData(channelId, mainVenueId)
        viewModel.updateVenueStatusList(mainVenueId)
        viewModel.venueListLiveData.observe(context as LifecycleOwner) {
            adapter.updateList(it ?: emptyList())
            interactTopBarMultiVenueCountTv.text = adapter.itemCount.toString()
        }
        viewModel.venueStatusLiveData.observe(context as LifecycleOwner) {
            adapter.updateStatus(it ?: emptyList())
        }
    }

    fun show() {
        if (ScreenUtils.isPortrait()) {
            interactTopBarMultiVenueLayoutRoot.setBackgroundResource(R.drawable.plvlw_common_popup_background_port)
            context.showPopupMenu(this, Position.BOTTOM, ConvertUtils.dp2px(482F))
        } else {
            interactTopBarMultiVenueLayoutRoot.setBackgroundResource(R.drawable.plvlw_common_popup_background_land)
            context.showPopupMenu(this, Position.END, ConvertUtils.dp2px(375F))
        }
    }

}

private class MultiVenueAdapter : RecyclerView.Adapter<MultiVenueViewHolder>() {

    private val venueList = mutableListOf<PLVVenueDataVO>()

    var currentChannelId: String? = null
    var mainVenueId: String? = null
    var onClickChangeVenue: (PLVVenueDataVO) -> Unit = {}

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MultiVenueViewHolder {
        return MultiVenueViewHolder(parent)
    }

    override fun getItemCount() = venueList.size

    override fun onBindViewHolder(holder: MultiVenueViewHolder, position: Int) {
        holder.currentChannelId = this.currentChannelId
        holder.mainVenueId = this.mainVenueId
        holder.onClickChangeVenue = {
            onClickChangeVenue(it)
        }
        holder.bind(venueList[position], position)
    }

    fun updateList(venueList: List<PLVVenueDataVO>) {
        this.venueList.clear()
        this.venueList.addAll(venueList)
        notifyDataSetChanged()
    }

    fun updateStatus(statusList: List<PLVVenueStatusVO>) {
        statusList.forEach { status ->
            val venueData = venueList.find { it.channelId == status.channelId } ?: return@forEach
            venueData.liveStatus = status.liveStatus
            venueData.liveStatusDesc = status.liveStatusDesc
        }
        notifyDataSetChanged()
    }

}

private const val DEFAULT_COVER_IMAGE = "https://s1.videocc.net/default-img/channel/default-splash.png"

private class MultiVenueViewHolder(
    parent: ViewGroup
) : RecyclerView.ViewHolder(
    LayoutInflater.from(parent.context).inflate(R.layout.plvlw_interact_top_bar_multi_venue_item, parent, false)
) {

    private val multiVenueItemCoverLayout by lazy { findViewById<PLVRoundRectConstraintLayout>(R.id.plvlw_multi_venue_item_cover_layout) }
    private val multiVenueItemCoverIv by lazy { findViewById<ImageView>(R.id.plvlw_multi_venue_item_cover_iv) }
    private val multiVenueItemCoverSelectedStroke by lazy { findViewById<View>(R.id.plvlw_multi_venue_item_cover_selected_stroke) }
    private val multiVenueItemCoverOverlay by lazy { findViewById<PLVRoundRectConstraintLayout>(R.id.plvlw_multi_venue_item_cover_overlay) }
    private val multiVenueItemCoverOverlayPlayingIv by lazy { findViewById<ImageView>(R.id.plvlw_multi_venue_item_cover_overlay_playing_iv) }
    private val multiVenueItemCoverOverlayPlayStatusTv by lazy { findViewById<TextView>(R.id.plvlw_multi_venue_item_cover_overlay_play_status_tv) }
    private val multiVenueItemCoverIndexTv by lazy { findViewById<PLVRoundRectGradientTextView>(R.id.plvlw_multi_venue_item_cover_index_tv) }
    private val multiVenueItemCoverLiveStatusTv by lazy { findViewById<PLVRoundRectGradientTextView>(R.id.plvlw_multi_venue_item_cover_live_status_tv) }
    private val multiVenueItemDescLayoutPort by lazy { findViewById<PLVOrientationSensibleLinearLayout>(R.id.plvlw_multi_venue_item_desc_layout_port) }
    private val multiVenueItemTitleTvPort by lazy { findViewById<TextView>(R.id.plvlw_multi_venue_item_title_tv_port) }
    private val multiVenueItemDescTvPort by lazy { findViewById<TextView>(R.id.plvlw_multi_venue_item_desc_tv_port) }
    private val multiVenueItemDescLayoutLand by lazy { findViewById<PLVOrientationSensibleLinearLayout>(R.id.plvlw_multi_venue_item_desc_layout_land) }
    private val multiVenueItemTitleTvLand by lazy { findViewById<TextView>(R.id.plvlw_multi_venue_item_title_tv_land) }

    var currentChannelId: String? = null
    var mainVenueId: String? = null
    var onClickChangeVenue: (PLVVenueDataVO) -> Unit = {}

    var item: PLVVenueDataVO? = null

    init {
        itemView.setOnClickListener {
            item?.let { onClickChangeVenue(it) }
        }
    }

    fun bind(item: PLVVenueDataVO, position: Int) {
        this.item = item
        val isCurrentChannel = currentChannelId == item.channelId.toString()
        val isMainVenue = mainVenueId == item.channelId.toString()
        val status = runCatching { PLVVenueStatusEnum.valueOf(item.liveStatus) }.getOrDefault(PLVVenueStatusEnum.DEFAULT_STATUS)
        val coverImage = PLVEventHelper.fixChatPic(item.splashImg).takeIf { !it.isNullOrEmpty() } ?: DEFAULT_COVER_IMAGE

        PLVImageLoader.getInstance().loadImage(coverImage, multiVenueItemCoverIv)
        multiVenueItemCoverSelectedStroke.visibility = if (isCurrentChannel) View.VISIBLE else View.GONE
        multiVenueItemCoverOverlay.visibility = if (isCurrentChannel) View.VISIBLE else View.GONE
        if (status in listOf(PLVVenueStatusEnum.live, PLVVenueStatusEnum.playback)) {
            multiVenueItemCoverOverlayPlayingIv.visibility = View.VISIBLE
            multiVenueItemCoverOverlayPlayStatusTv.setText(R.string.plv_multi_venue_select_status_playing)
        } else {
            multiVenueItemCoverOverlayPlayingIv.visibility = View.GONE
            multiVenueItemCoverOverlayPlayStatusTv.setText(R.string.plv_multi_venue_select_status_no_start)
        }
        multiVenueItemCoverIndexTv.text = (position + 1).toString()
        multiVenueItemCoverLiveStatusTv.text = status.statusDesc
        multiVenueItemCoverLiveStatusTv.updateBackgroundColor(
            when (status) {
                PLVVenueStatusEnum.live -> itemView.context.resources.getColor(R.color.plvlw_interact_top_bar_multi_venue_item_status_live_bg)
                PLVVenueStatusEnum.end -> itemView.context.resources.getColor(R.color.plvlw_interact_top_bar_multi_venue_item_status_end_bg)
                else -> itemView.context.resources.getColor(R.color.plvlw_interact_top_bar_multi_venue_item_status_not_start_bg)
            }
        )
        val venueTitle = if (isMainVenue) {
            "${itemView.context.getString(R.string.plv_multi_venue_main_title)}${item.multiMeetingName}"
        } else {
            item.multiMeetingName
        }
        multiVenueItemTitleTvPort.text = venueTitle
        multiVenueItemTitleTvLand.text = venueTitle
        val venueTitleTextColor = if (isCurrentChannel) {
            itemView.context.resources.getColor(R.color.plvlw_interact_top_bar_multi_venue_item_title_selected)
        } else {
            itemView.context.resources.getColor(R.color.plvlw_interact_top_bar_multi_venue_item_title_not_selected)
        }
        multiVenueItemTitleTvPort.setTextColor(venueTitleTextColor)
        multiVenueItemTitleTvLand.setTextColor(venueTitleTextColor)
        val startTimeText = formatStartTime(item.startTime)
        val startTimeField = if (startTimeText != null) {
            itemView.resources.getString(R.string.plvlw_interact_top_bar_multi_venue_start_time, startTimeText)
        } else null
        val viewsCountField = itemView.resources.getString(
            R.string.plvlw_interact_top_bar_multi_venue_view_count,
            item.pv.toReadableString()
        )
        multiVenueItemDescTvPort.text = listOfNotNull(startTimeField, viewsCountField).joinToString(" | ")
        multiVenueItemDescTvPort.setTextColor(
            if (isCurrentChannel) {
                itemView.context.resources.getColor(R.color.plvlw_interact_top_bar_multi_venue_item_desc_selected)
            } else {
                itemView.context.resources.getColor(R.color.plvlw_interact_top_bar_multi_venue_item_desc_not_selected)
            }
        )
    }

    fun <T : View> findViewById(id: Int): T = itemView.findViewById(id)

    private fun formatStartTime(time: Long): String? {
        if (time <= 0) return null
        val sdf = SimpleDateFormat("yyyy.MM.dd", Locale.getDefault())
        val date = Date(time)
        return sdf.format(date)
    }

    private fun Long.toReadableString(): String {
        return if (PLVLanguageUtil.isENLanguage()) {
            StringUtils.toKString(this)
        } else {
            if (this >= 10000) {
                String.format(Locale.getDefault(), "%.1f", this.toDouble() / 10000) + "万"
            } else {
                toString()
            }
        }
    }

}