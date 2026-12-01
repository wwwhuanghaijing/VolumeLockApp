package com.example.volumelock

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast

/**
 * 设备管理员接收器：系统通过它授予一键锁屏权限。
 */
class LockAdminReceiver : DeviceAdminReceiver() {

    override fun onEnabled(context: Context, intent: Intent) {
        Toast.makeText(context, "已授权，可使用一键锁屏", Toast.LENGTH_SHORT).show()
    }

    override fun onDisableRequested(context: Context, intent: Intent): CharSequence {
        return "取消授权后，通知栏将无法一键锁屏"
    }

    override fun onDisabled(context: Context, intent: Intent) {
        Toast.makeText(context, "已取消设备管理员授权", Toast.LENGTH_SHORT).show()
    }
}
