package com.example.volumelock

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat

/**
 * 常驻通知栏服务：通知上直接提供 音量- / 一键锁屏 / 音量+ 三个操作。
 */
class ForegroundService : Service() {

    companion object {
        const val CHANNEL_ID = "volume_lock_channel"
        const val NOTIF_ID = 1001

        const val ACTION_VOL_UP = "com.example.volumelock.ACTION_VOL_UP"
        const val ACTION_VOL_DOWN = "com.example.volumelock.ACTION_VOL_DOWN"
        const val ACTION_LOCK = "com.example.volumelock.ACTION_LOCK"
        const val ACTION_REFRESH = "com.example.volumelock.ACTION_REFRESH"

        /** 供外部（Activity / Receiver）启动并刷新通知 */
        fun start(context: Context, action: String? = null) {
            val intent = Intent(context, ForegroundService::class.java)
            if (action != null) intent.action = action
            androidx.core.content.ContextCompat.startForegroundService(context, intent)
        }
    }

    private lateinit var audioManager: AudioManager

    override fun onCreate() {
        super.onCreate()
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NOTIF_ID, buildNotification())
        return START_STICKY // 被系统杀掉后自动重建
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "音量与锁屏快捷控制",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "常驻通知，可直接调节音量并一键锁屏"
                setShowBadge(false)
            }
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val cur = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        val percent = if (max > 0) (cur * 100 / max) else 0

        val reducePi = pendingIntent(ACTION_VOL_DOWN, 1)
        val lockPi = pendingIntent(ACTION_LOCK, 2)
        val upPi = pendingIntent(ACTION_VOL_UP, 3)

        // 点通知本体打开 App
        val openPi = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_action_lock)
            .setContentTitle("快捷控制")
            .setContentText("媒体音量 $cur / $max（$percent%）")
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOnlyAlertOnce(true)
            .setOngoing(true)            // 用户不能手动划掉
            .setShowBadge(false)
            .setProgress(max, cur, false)
            .setContentIntent(openPi)
            // 顺序：音量-  锁屏  音量+
            .addAction(R.drawable.ic_action_minus, "音量-", reducePi)
            .addAction(R.drawable.ic_action_lock, "锁屏", lockPi)
            .addAction(R.drawable.ic_action_plus, "音量+", upPi)
            .build()
    }

    private fun pendingIntent(action: String, requestCode: Int): PendingIntent {
        val intent = Intent(this, ControlReceiver::class.java).apply { this.action = action }
        return PendingIntent.getBroadcast(
            this, requestCode, intent,
            PendingIntent.FLAG_IMMUTABLE
        )
    }

    /** 音量改变后由 Receiver 调用，刷新通知上的进度条与文字 */
    fun refresh() {
        val nm = getSystemService(NotificationManager::class.java)
        nm.notify(NOTIF_ID, buildNotification())
    }
}
