package com.truonganim.back.from.setting.home

import android.app.Activity
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.truonganim.back.from.setting.permission.NotificationPermissionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val permissionManager = NotificationPermissionManager(application.applicationContext)

    private val _permissionState = MutableStateFlow<NotificationPermissionState>(NotificationPermissionState.Denied)
    val permissionState: StateFlow<NotificationPermissionState> = _permissionState.asStateFlow()

    /** Cập nhật trạng thái quyền. Gọi khi vào màn hình hoặc sau khi từ Settings/request quay lại. */
    fun refreshPermissionState(activity: Activity?) {
        _permissionState.update {
            if (permissionManager.isGranted()) NotificationPermissionState.Granted else NotificationPermissionState.Denied
        }
    }

    /** Gọi sau khi Activity nhận kết quả từ permission request (granted/denied). */
    fun onPermissionResult(granted: Boolean) {
        _permissionState.value = if (granted) NotificationPermissionState.Granted else NotificationPermissionState.Denied
    }

    private var permissionWatcherCancel: (() -> Unit)? = null

    /**
     * Mở Cài đặt thông báo. Nếu truyền [onPermissionGranted], khi user bật quyền tại Settings
     * sẽ gọi callback (vd. để tự động đưa app lên trước). Gọi [cancelPermissionWatching] khi Activity destroy.
     */
    fun openNotificationSettings(activity: Activity?, onPermissionGranted: (() -> Unit)? = null) {
        permissionWatcherCancel?.invoke()
        permissionWatcherCancel = null
        if (activity != null && onPermissionGranted != null) {
            permissionWatcherCancel = permissionManager.startWatchingForPermission(onGranted = onPermissionGranted)
        }
        permissionManager.openNotificationSettings()
    }

    fun cancelPermissionWatching() {
        permissionWatcherCancel?.invoke()
        permissionWatcherCancel = null
        permissionManager.stopWatchingForPermission()
    }
}
