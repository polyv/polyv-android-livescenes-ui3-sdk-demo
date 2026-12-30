package com.easefun.polyv.livewatch.modules.content.toolbar.chat

import android.Manifest
import android.app.Activity
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.support.v4.app.Fragment
import android.support.v4.app.FragmentActivity
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import com.easefun.polyv.livecommon.module.modules.chatroom.presenter.PLVChatroomPresenter
import com.easefun.polyv.livecommon.module.utils.imageloader.glide.PLVImageUtils
import com.easefun.polyv.livecommon.module.utils.layout.PLVFrameLayout
import com.easefun.polyv.livecommon.ui.widget.menudrawer.Position
import com.easefun.polyv.livescenes.chatroom.send.img.PolyvSendLocalImgEvent
import com.easefun.polyv.livewatch.R
import com.easefun.polyv.livewatch.scenes.coroutineScope
import com.easefun.polyv.livewatch.scenes.hidePopupMenu
import com.easefun.polyv.livewatch.scenes.showPopupMenu
import com.easefun.polyv.livewatch.ui.widget.PLVLWToast
import com.plv.foundationsdk.log.PLVCommonLog
import com.plv.foundationsdk.permission.PLVFastPermission
import com.plv.foundationsdk.permission.PLVOnPermissionCallback
import com.plv.foundationsdk.utils.PLVAppUtils
import com.plv.livescenes.chatroom.send.img.PLVSendChatImageHelper
import kotlinx.coroutines.launch
import net.polyv.android.common.libs.lang.graphic.dp
import java.io.File
import kotlin.coroutines.suspendCoroutine

/**
 * @author Hoshiiro
 */
class PLVLWChatSelectImagePopupMenu @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PLVFrameLayout(context, attrs, defStyleAttr), View.OnClickListener {

    private val chatSelectImageOpenCameraTv by lazy { findViewById<TextView>(R.id.plvlw_chat_select_image_open_camera_tv) }
    private val chatSelectImageOpenAlbumTv by lazy { findViewById<TextView>(R.id.plvlw_chat_select_image_open_album_tv) }
    private val chatSelectImageCancelTv by lazy { findViewById<TextView>(R.id.plvlw_chat_select_image_cancel_tv) }

    init {
        LayoutInflater.from(context).inflate(R.layout.plvlw_chat_select_image_popup_menu_layout, this)
        chatSelectImageOpenCameraTv.setOnClickListener(this)
        chatSelectImageOpenAlbumTv.setOnClickListener(this)
        chatSelectImageCancelTv.setOnClickListener(this)
    }

    fun show() {
        context.showPopupMenu(this, Position.BOTTOM, 153.dp().px())
    }

    fun hide() {
        context.hidePopupMenu(this)
    }

    override fun onClick(v: View?) {
        val id = v?.id ?: return
        when (id) {
            chatSelectImageOpenCameraTv.id -> onTakePhoto()
            chatSelectImageOpenAlbumTv.id -> onSelectImage()
            chatSelectImageCancelTv.id -> hide()
        }
    }

    private fun onTakePhoto() {
        liveRoomDataManager ?: return
        context.coroutineScope.launch {
            runCatching { PLVLWChatTakePhotoFragment.launch(context) }
                .onSuccess { file ->
                    val chatroomPresenter = liveRoomDataManager.usePresenter(PLVChatroomPresenter::class.java)
                    chatroomPresenter.sendChatImage(PolyvSendLocalImgEvent().apply {
                        imageFilePath = file.absolutePath
                        val wh = PLVSendChatImageHelper.getPictureWh(file.absolutePath)
                        width = wh[0]
                        height = wh[1]
                    })
                    hide()
                }
                .onFailure { exception ->
                    PLVCommonLog.exception(exception)
                    if (exception.message != null) {
                        PLVLWToast.Builder.create(context)
                            .setText(exception.message)
                            .show()
                    }
                }
        }
    }

    private fun onSelectImage() {
        liveRoomDataManager ?: return
        context.coroutineScope.launch {
            runCatching { PLVLWChatSelectImageFragment.launch(context) }
                .onSuccess { file ->
                    val chatroomPresenter = liveRoomDataManager.usePresenter(PLVChatroomPresenter::class.java)
                    chatroomPresenter.sendChatImage(PolyvSendLocalImgEvent().apply {
                        imageFilePath = file.absolutePath
                        val wh = PLVSendChatImageHelper.getPictureWh(file.absolutePath)
                        width = wh[0]
                        height = wh[1]
                    })
                    hide()
                }
                .onFailure { exception ->
                    PLVCommonLog.exception(exception)
                    if (exception.message != null) {
                        PLVLWToast.Builder.create(context)
                            .setText(exception.message)
                            .show()
                    }
                }
        }
    }

}

class PLVLWChatTakePhotoFragment : Fragment() {

    companion object {
        private const val REQUEST_CODE_TAKE_PHOTO = 101

        suspend fun launch(context: Context): File = suspendCoroutine { continuation ->
            val fragment = PLVLWChatTakePhotoFragment()
            fragment.callback = { continuation.resumeWith(it) }
            (context as FragmentActivity).supportFragmentManager.beginTransaction()
                .add(fragment, PLVLWChatTakePhotoFragment::class.java.name)
                .commit()
        }
    }

    var callback: ((Result<File>) -> Unit)? = null
    var outputUri: Uri? = null

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)

        val permissions = listOf(Manifest.permission.CAMERA)
        PLVFastPermission.getInstance().start(context as Activity, permissions, object : PLVOnPermissionCallback {
            override fun onAllGranted() {
                openCamera()
            }

            override fun onPartialGranted(
                grantedPermissions: ArrayList<String>?,
                deniedPermissions: ArrayList<String>?,
                deniedForeverP: ArrayList<String>?
            ) {
                val message = if (deniedForeverP.isNullOrEmpty()) {
                    PLVAppUtils.getString(R.string.plv_chat_open_camera_error_tip_permission_cancel)
                } else {
                    PLVAppUtils.getString(R.string.plv_chat_open_camera_error_tip_permission_denied)
                }
                val exception = SelectImageCallbackException(
                    message,
                    !deniedForeverP.isNullOrEmpty()
                )
                callback?.invoke(Result.failure(exception))
                removeFragment()
            }
        })
    }

    private fun openCamera() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        val fileName = "${System.currentTimeMillis()}.jpg"
        outputUri = context!!.contentResolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            })
        if (outputUri == null) {
            removeFragment()
            callback?.invoke(Result.failure(SelectImageCallbackException("Resolve output uri failed.")))
            return
        }
        intent.putExtra(MediaStore.EXTRA_OUTPUT, outputUri)
        intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        startActivityForResult(intent, REQUEST_CODE_TAKE_PHOTO)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode != REQUEST_CODE_TAKE_PHOTO) {
            return
        }

        if (resultCode == Activity.RESULT_OK) {
            callback?.invoke(runCatching { File(PLVImageUtils.transformUriToFilePath(context, outputUri)!!) })
        } else {
            callback?.invoke(Result.failure(SelectImageCallbackException()))
        }

        removeFragment()
    }

    private fun removeFragment() {
        fragmentManager?.beginTransaction()?.remove(this)?.commit()
    }

}

class PLVLWChatSelectImageFragment : Fragment() {

    companion object {
        private const val REQUEST_CODE_SELECT_IMAGE = 102

        suspend fun launch(context: Context): File = suspendCoroutine { continuation ->
            val fragment = PLVLWChatSelectImageFragment()
            fragment.callback = { continuation.resumeWith(it) }
            (context as FragmentActivity).supportFragmentManager.beginTransaction()
                .add(fragment, PLVLWChatSelectImageFragment::class.java.name)
                .commit()
        }
    }

    var callback: ((Result<File>) -> Unit)? = null

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        selectImg()
    }

    private fun selectImg() {
        val intent = Intent().apply {
            type = "image/*"
            action = Intent.ACTION_GET_CONTENT
            addCategory(Intent.CATEGORY_OPENABLE)
        }
        startActivityForResult(
            Intent.createChooser(intent, getString(R.string.plv_chat_chooser_sel_img)),
            REQUEST_CODE_SELECT_IMAGE
        )
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode != REQUEST_CODE_SELECT_IMAGE) {
            return
        }

        if (resultCode == Activity.RESULT_OK) {
            val uri = data?.data
            if (uri != null) {
                callback?.invoke(runCatching { File(PLVImageUtils.transformUriToFilePath(context, uri)!!) })
            } else {
                callback?.invoke(Result.failure(SelectImageCallbackException(getString(R.string.plv_chat_cannot_retrieve_selected_image))))
            }
        } else {
            callback?.invoke(Result.failure(SelectImageCallbackException()))
        }

        removeFragment()
    }

    private fun removeFragment() {
        fragmentManager?.beginTransaction()?.remove(this)?.commit()
    }

}

private class SelectImageCallbackException(
    message: String? = null,
    val isPermissionDeniedForever: Boolean = false
) : Exception(message)