package com.truonganim.back.from.setting.home

/**
 * Trạng thái quyền notification trên màn hình.
 */
sealed class NotificationPermissionState {
    /** Đã cấp quyền (hoặc API < 33 không cần request) */
    data object Granted : NotificationPermissionState()

    /** Chưa cấp, có thể gọi request permission (popup) */
    data object DeniedCanRequest : NotificationPermissionState()

    /** Chưa cấp, nên mở Settings (user đã từ chối / Don't ask again) */
    data object DeniedOpenSettings : NotificationPermissionState()
}
