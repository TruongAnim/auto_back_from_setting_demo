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

    private val _permissionState = MutableStateFlow<NotificationPermissionState>(NotificationPermissionState.DeniedCanRequest)
    val permissionState: StateFlow<NotificationPermissionState> = _permissionState.asStateFlow()

    /**
     * Cập nhật trạng thái quyền. Gọi khi vào màn hình hoặc sau khi từ Settings/request quay lại.
     * [activity] dùng để biết có thể hiện dialog request hay phải mở Settings.
     */
    fun refreshPermissionState(activity: Activity?) {
        _permissionState.update {
            when {
                permissionManager.isGranted() -> NotificationPermissionState.Granted
                activity != null && permissionManager.shouldShowRequestRationale(activity) -> NotificationPermissionState.DeniedCanRequest
                else -> NotificationPermissionState.DeniedOpenSettings
            }
        }
    }

    /**
     * Gọi sau khi Activity nhận kết quả từ permission request (granted/denied).
     */
    fun onPermissionResult(granted: Boolean) {
        if (granted) {
            _permissionState.value = NotificationPermissionState.Granted
        } else {
            _permissionState.value = NotificationPermissionState.DeniedOpenSettings
        }
    }

    fun openNotificationSettings() {
        permissionManager.openNotificationSettings()
    }
}
