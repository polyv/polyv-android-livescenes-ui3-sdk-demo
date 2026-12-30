# 保利威 Android 多场景 Demo · UI 3.0

示例提供**手机开播**和**云直播观看**两个入口，使用保利威 Android 多场景 SDK UI 3.0。观看端支持直播和回放，可跟随频道配置或手动选择横屏、竖屏模板。

| 场景 | 模块 | 主要页面 |
| --- | --- | --- |
| 三分屏开播 | `polyvLiveStreamerScene` | [PLVLSLiveStreamerActivity](polyvLiveStreamerScene/src/main/java/com/easefun/polyv/livestreamer/scenes/PLVLSLiveStreamerActivity.java) |
| 纯视频开播 | `polyvStreamerAloneScene` | [PLVSAStreamerAloneActivity](polyvStreamerAloneScene/src/main/java/com/easefun/polyv/streameralone/scenes/PLVSAStreamerAloneActivity.java) |
| 横屏、竖屏直播与回放 | `polyvLiveWatchScene` | [PLVLWWatchActivity](polyvLiveWatchScene/src/main/java/com/easefun/polyv/livewatch/scenes/PLVLWWatchActivity.kt) |

应用首页 [PLVEntranceActivity](demo/src/main/java/com/easefun/polyv/livedemo/PLVEntranceActivity.java) 和登录页位于 `demo` 模块。公共业务逻辑、通用 UI 组件和 [SDK 依赖配置](polyvLiveCommonModul/build.gradle) 位于 `polyvLiveCommonModul` 模块。

## 打开工程

1. 使用 Android Studio 打开包含 `settings.gradle` 的仓库根目录。
2. 在 SDK Manager 中安装 Android SDK Platform 33，将 Gradle JDK 设为 JDK 11。工程使用 Gradle Wrapper 7.3.3 和 Android Gradle Plugin 4.2.2。
3. 等待 Gradle 同步完成，选择 `demo` 运行配置，连接已开启 USB 调试的 Android 5.0（API 21）或更高版本设备，点击运行。

## 真机体验

### 手机开播

进入「手机开播」，输入频道号和开播密码。昵称可留空，登录后使用后台配置的讲师昵称。阅读并同意相关协议后登录，按提示授予麦克风、摄像头等权限。

[开播登录页](demo/src/main/java/com/easefun/polyv/livedemo/PLVLoginStreamerActivity.java) 根据频道类型进入三分屏或纯视频开播页。

### 云直播观看

进入「云直播观看」，在[观看登录页](demo/src/main/java/com/easefun/polyv/livedemo/PLVLoginWatcherActivity.java)选择直播或回放，填写测试账号的 App ID、App Secret、用户 ID 和频道号。

- **直播**：登录后进入对应频道的直播间。
- **回放**：填写视频 ID 可直接播放指定视频。留空时按频道配置和列表选项加载视频列表。
- **观看模板**：默认跟随频道配置。要对比同一频道的两种布局，可分别选择「横屏模板」和「竖屏模板」登录。

### 预填观看参数（可选）

如需反复调试，可在仓库根目录的 `local.properties` 中追加以下配置，保留已有的 `sdk.dir`。按需填写直播或回放对应的一组参数，重新构建后登录页会自动填入。

```properties
# 直播
LiveAppId=
LiveAppSecert=
LiveUserId=
LiveChannelId=

# 回放
PlaybackAppId=
PlaybackAppSecert=
PlaybackUserId=
PlaybackChannelId=
PlaybackVideoId=
```

注意，`LiveAppSecert` 和 `PlaybackAppSecert` 中的 `Secert` 与[参数加载脚本](demo/polyv_loadparams.gradle)一致，改成 `Secret` 将无法读取。

> 预填参数会在构建时写入应用。请仅使用测试账号，不要提交含密钥的配置文件或分发含真实密钥的 APK。生产环境请在服务端管理密钥，并使用自己的签名证书。

## 命令行构建

在仓库根目录执行以下命令。构建无需连接设备，安装时请连接已授权调试的设备。

```sh
# 构建 Debug APK
./gradlew :demo:assembleDebug

# 构建并安装到设备
./gradlew :demo:installDebug
```

Debug APK 位于 `demo/build/outputs/apk/debug/demo-debug.apk`。Debug 构建使用 Android 默认调试签名。执行 `./gradlew :demo:assembleRelease` 可生成未签名的 Release APK，安装前请使用自己的证书签名。

版本变更见 [CHANGELOG.md](CHANGELOG.md)。
