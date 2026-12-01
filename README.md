# 音量锁屏快捷控（Android）

常驻通知栏的小工具，通知栏上直接完成 **音量+ / 音量- / 一键锁屏**，无需打开 App。

## 功能

- 常驻通知栏（前台服务，划不掉），通知上三个按钮：`音量-` `锁屏` `音量+`
- 音量调节走系统 `AudioManager`，通知内进度条实时显示当前媒体音量
- 一键锁屏走系统设备管理员 `DevicePolicyManager.lockNow()`，**只申请锁屏策略，不申请擦除数据权限**
- 服务 `START_STICKY`，被系统回收后自动重建

## 工程结构

```
VolumeLockApp/
├── settings.gradle.kts / build.gradle.kts / gradle.properties
├── app/
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/volumelock/
│       │   ├── MainActivity.kt        # 授权引导、状态展示、启动服务
│       │   ├── ForegroundService.kt    # 常驻通知 + 通知按钮构建
│       │   ├── ControlReceiver.kt      # 接收通知按钮：音量±、锁屏
│       │   └── LockAdminReceiver.kt    # 设备管理员接收器
│       └── res/                        # 布局、图标、设备管理员策略
```

## 编译安装

### 方式一：Android Studio（推荐）
1. Android Studio（Giraffe / Hedgehog 及以上）→ `Open` 选择本目录 `VolumeLockApp`
2. 等待 Gradle 同步（首次会自动下载 wrapper 与依赖）
3. 连接手机（开启 USB 调试）→ 点 Run，或菜单 `Build → Build APK(s)`，产物在 `app/build/outputs/apk/`

### 方式二：命令行（本机已装 Gradle 8.2+ 与 JDK 17）
```bash
gradle assembleDebug
# APK：app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## 首次使用步骤

1. 安装后打开 App
2. 点 **「授权锁屏权限」**，在系统弹窗里激活设备管理员（仅锁屏，不擦数据）
3. 点 **「开启通知栏快捷控制」**，通知栏出现常驻通知
4. 下拉通知栏即可直接点按钮调音量、锁屏
5. Android 13+ 首次会弹通知权限，允许即可；若通知被折叠，长按通知开启“允许通知”

## 厂商系统保活注意（小米 / 澎湃 / MIUI）

通知栏服务被系统杀掉后按钮会失效，建议在系统设置里：
- 允许本 App **自启动**
- 省电 / 电池策略设为 **无限制 / 不限制后台**
- 通知权限保持开启，关闭“锁屏通知清理”类限制

## 可自定义项

- **调节的音量类型**：代码里统一用 `AudioManager.STREAM_MUSIC`（媒体音量）。
  改成 `STREAM_RING`（铃声）、`STREAM_ALARM`（闹钟）、`STREAM_NOTIFICATION`（通知音）即可，
  涉及位置：`ForegroundService.buildNotification()`、`ControlReceiver.onReceive()`。
- 通知按钮顺序 / 文案：`ForegroundService.buildNotification()` 里的 `addAction(...)`。

## 权限说明

| 权限 | 用途 |
| --- | --- |
| `POST_NOTIFICATIONS` | Android 13+ 显示通知 |
| `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_SPECIAL_USE` | 常驻前台服务 |
| 设备管理员 `force-lock` | 一键锁屏（不含擦除数据策略） |
