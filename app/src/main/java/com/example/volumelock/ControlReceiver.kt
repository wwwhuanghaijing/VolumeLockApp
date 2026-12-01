package com.example.volumelock

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Build
import android.widget.Toast
import androidx.core.content.ContextCompat

/**
 * 接收通知栏按钮点击：音量+ / 音量- / 一键锁屏。
 */
class ControlReceiver : android.content.BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

        when (intent.action) {
            ForegroundService.ACTION_VOL_UP -> {
                audio.adjustStreamVolume(
                    AudioManager.STREAM_MUSIC,
                    AudioManager.ADJUST_RAISE,
                    0 // 不弹出系统音量条，进度在通知里体现
                )
                refreshNotification(context)
            }

            ForegroundService.ACTION_VOL_DOWN -> {
                audio.adjustStreamVolume(
                    AudioManager.STREAM_MUSIC,
                    AudioManager.ADJUST_LOWER,
                    0
                )
                refreshNotification(context)
            }

            ForegroundService.ACTION_LOCK -> lockNow(context)
        }
    }

    private fun refreshNotification(context: Context) {
        ForegroundService.start(context, ForegroundService.ACTION_REFRESH)
    }

    private fun lockNow(context: Context) {
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val admin = ComponentName(context, LockAdminReceiver::class.java)

        if (dpm.isAdminActive(admin)) {
            dpm.lockNow()
        } else {
            // 未授权设备管理员：拉回 App 引导授权
            val open = Intent(context, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                putExtra(MainActivity.EXTRA_NEED_ADMIN, true)
            }
            context.startActivity(open)
            Toast.makeText(context, "请先在 App 内授权“设备管理员”后才能锁屏", Toast.LENGTH_LONG).show()
        }
    }
}
