package com.easefun.polyv.livewatch.modules.content.teacherinfo

import android.app.Activity
import android.arch.lifecycle.LifecycleOwner
import android.arch.lifecycle.Observer
import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import com.easefun.polyv.livecommon.module.data.IPLVLiveRoomDataManager
import com.easefun.polyv.livecommon.module.data.PLVStatefulData
import com.easefun.polyv.livecommon.module.utils.imageloader.PLVImageLoader
import com.easefun.polyv.livecommon.module.utils.layout.PLVFrameLayout
import com.easefun.polyv.livecommon.module.utils.rotaion.PLVOrientationManager
import com.easefun.polyv.livescenes.model.PolyvLiveClassDetailVO
import com.easefun.polyv.livewatch.R
import com.easefun.polyv.livewatch.R.string
import com.plv.thirdpart.blankj.utilcode.util.ScreenUtils
import com.plv.thirdpart.blankj.utilcode.util.StringUtils

class PLVLWTeacherInfoLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVFrameLayout(context, attrs, defStyleAttr) {
    private val backIv: ImageView by lazy { findViewById<ImageView>(R.id.plvlw_back_iv) }
    private val infoLayout: ViewGroup by lazy { findViewById<ViewGroup>(R.id.plvlw_info_layout) }
    private val avatarIv: ImageView by lazy { findViewById<ImageView>(R.id.plvlw_avatar_iv) }
    private val nameTv: TextView by lazy { findViewById<TextView>(R.id.plvlw_name_tv) }
    private val watchCountTv: TextView by lazy { findViewById<TextView>(R.id.plvlw_watch_count_tv) }

    init {
        inflate(context, R.layout.plvlw_teacher_info_layout, this)
    }

    override fun tag(): String {
        return "teacher_info"
    }

    override fun onInit(liveRoomDataManager: IPLVLiveRoomDataManager) {
        backIv.setOnClickListener {
            if (ScreenUtils.isLandscape()) {
                PLVOrientationManager.getInstance().setPortrait(context as Activity)
            } else {
                (context as Activity).finish()
            }
        }
        observe()
    }

    private fun observe() {
        liveRoomDataManager.classDetailVO.observe(context as LifecycleOwner, object : Observer<PLVStatefulData<PolyvLiveClassDetailVO>> {
            override fun onChanged(data: PLVStatefulData<PolyvLiveClassDetailVO>?) {
                liveRoomDataManager.classDetailVO.removeObserver(this)
                val classDetailVO = data?.data
                classDetailVO?.data.let {
                    infoLayout.visibility = View.VISIBLE
                    PLVImageLoader.getInstance().loadImage(context, it?.coverImage, avatarIv)
                    nameTv.text = it?.publisher
                }
            }
        })
        liveRoomDataManager.liveModuleData.viewerCountData.observe(context as LifecycleOwner, Observer {
            val likesString = StringUtils.toKString(it ?: 0)
            watchCountTv.text = resources.getString(string.plvlw_live_room_watch_count, likesString)
        })
    }
}