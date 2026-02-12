package com.truonganim.back.from.setting.permission

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.core.content.ContextCompat
import androidx.core.content.PermissionChecker

/**
 * Quản lý quyền notification (POST_NOTIFICATIONS từ Android 13 / API 33).
 * - Kiểm tra trạng thái quyền
 * - Kiểm tra có thể hiện dialog request hay phải mở Settings
 * - Mở màn hình cài đặt notification của app
 * - Theo dõi khi user bật quyền từ Settings (polling, vì ContentObserver không dùng được cho runtime permission)
 */
class NotificationPermissionManager(private val context: Context) {

    val permission = android.Manifest.permission.POST_NOTIFICATIONS

    private val handler = Handler(Looper.getMainLooper())
    private var watchRunnable: Runnable? = null

    /**
     * Trên API < 33, notification không cần runtime permission nên coi như đã cấp.
     */
    fun isGranted(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return true
        }
        return ContextCompat.checkSelfPermission(context, permission) == PermissionChecker.PERMISSION_GRANTED
    }

    /**
     * Có nên hiện rationale (và có thể gọi request permission popup) hay không.
     * Trả về false khi user đã chọn "Don't ask again" / từ chối vĩnh viễn -> nên mở Settings.
     */
    fun shouldShowRequestRationale(activity: Activity): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return false
        }
        return androidx.core.app.ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)
    }

    /**
     * Mở màn hình cài đặt notification của app (khi không thể request bằng popup nữa).
     */
    fun openNotificationSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } else {
            @Suppress("DEPRECATION")
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }

    /**
     * Có cần xử lý runtime permission hay không (API 33+).
     */
    fun isNotificationPermissionRequired(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    /**
     * Bắt đầu theo dõi quyền (polling mỗi [pollIntervalMs]). Khi phát hiện đã cấp quyền thì gọi [onGranted].
     * Gọi [cancel] khi không cần theo dõi nữa (vd: Activity destroy).
     */
    fun startWatchingForPermission(
        pollIntervalMs: Long = 500L,
        onGranted: () -> Unit
    ): () -> Unit {
        stopWatchingForPermission()
        val runnable = object : Runnable {
            override fun run() {
                if (isGranted()) {
                    stopWatchingForPermission()
                    onGranted()
                } else {
                    handler.postDelayed(this, pollIntervalMs)
                }
            }
        }
        watchRunnable = runnable
        handler.postDelayed(runnable, pollIntervalMs)
        return { stopWatchingForPermission() }
    }

    fun stopWatchingForPermission() {
        watchRunnable?.let { handler.removeCallbacks(it) }
        watchRunnable = null
    }
}
