package com.example.volumelock

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_NEED_ADMIN = "need_admin"
        private const val REQ_NOTIF = 100
    }

    private lateinit var statusText: TextView
    private lateinit var adminBtn: Button
    private lateinit var serviceBtn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        statusText = findViewById(R.id.status_text)
        adminBtn = findViewById(R.id.btn_admin)
        serviceBtn = findViewById(R.id.btn_service)

        ensureNotificationPermission()

        adminBtn.setOnClickListener { requestAdmin() }
        serviceBtn.setOnClickListener {
            ForegroundService.start(this)
            Toast.makeText(this, "通知栏快捷控制已开启", Toast.LENGTH_SHORT).show()
            refreshStatus()
        }

        if (intent.getBooleanExtra(EXTRA_NEED_ADMIN, false)) {
            Toast.makeText(this, "请先授权设备管理员以使用锁屏", Toast.LENGTH_LONG).show()
            requestAdmin()
        }
    }

    override fun onResume() {
        super.onResume()
        // 授权页返回后刷新状态
        ForegroundService.start(this)
        refreshStatus()
    }

    private fun ensureNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this, android.Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(
                    arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), REQ_NOTIF
                )
            }
        }
    }

    private fun adminComponent(): ComponentName =
        ComponentName(this, LockAdminReceiver::class.java)

    private fun isAdminActive(): Boolean {
        val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        return dpm.isAdminActive(adminComponent())
    }

    private fun requestAdmin() {
        val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        if (dpm.isAdminActive(adminComponent())) {
            Toast.makeText(this, "设备管理员已授权", Toast.LENGTH_SHORT).show()
            refreshStatus()
            return
        }
        val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
            putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent())
            putExtra(
                DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                "授权后即可在通知栏一键锁屏；仅用于锁屏，不会擦除设备数据。"
            )
        }
        startActivity(intent)
    }

    private fun refreshStatus() {
        val audio = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val cur = audio.getStreamVolume(AudioManager.STREAM_MUSIC)
        val adminOk = isAdminActive()

        statusText.text = buildString {
            appendLine("设备管理员（锁屏）：${if (adminOk) "已授权 ✓" else "未授权 ✗"}")
            appendLine("当前媒体音量：$cur / $max")
            appendLine("")
            appendLine("通知栏按钮：音量- ｜ 锁屏 ｜ 音量+")
            appendLine("提示：首次使用请先点“授权锁屏”，再开启通知栏服务。")
        }
        adminBtn.text = if (adminOk) "已授权锁屏权限" else "授权锁屏权限"
    }
}
