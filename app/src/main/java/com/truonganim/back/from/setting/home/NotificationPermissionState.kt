package com.truonganim.back.from.setting.home

/**
 * Trạng thái quyền notification trên màn hình.
 */
sealed class NotificationPermissionState {
    /** Đã cấp quyền (hoặc API < 33 không cần request) */
    data object Granted : NotificationPermissionState()

    /** Chưa cấp */
    data object Denied : NotificationPermissionState()
}
