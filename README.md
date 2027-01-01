# 飞牛音乐车机版

基于 [QiaoKes/fn-music-tv](https://github.com/QiaoKes/fn-music-tv)（回声台）修改的飞牛音乐第三方客户端，面向 **2025 款领克 03（LYNK OS N，2560×1600）** 车机做了适配。

> 本项目为第三方客户端，与飞牛官方无关。
>
> - **原版项目（原作者）**：[QiaoKes/fn-music-tv](https://github.com/QiaoKes/fn-music-tv)（作者 Tag mig hånden），本仓库的全部基础代码来自该项目。
> - **飞牛音乐车机版**：由 Hydra（GitHub [Freya700](https://github.com/Freya700)）维护。

## 车机版主要改动

- **车机分辨率与密度**：2560×1600 自动使用 400 dpi，可在设置中切换自动 / 系统 / 320 / 400 / 240，不改系统全局密度。
- **统一包名**：`com.trimcar.music`，只保留一个车机版构建，不再提供小八兼容包和原主包。
- **音乐软件身份**：声明 `APP_MUSIC` 分类并提供 MediaLibraryService，系统媒体来源可识别。
- **开机静默启动 + 自动播放**：监听 `BOOT_COMPLETED`，延迟拉起播放服务并恢复上次队列自动播放；使用最低重要性静音通道，不弹横幅通知。
- **媒体通知**：中文环境下把 Media3 通知按钮标题覆盖为「上一首 / 播放 / 暂停 / 下一首」，避免小八桌面媒体条文字换行重叠；支持封面显示。
- **首页**：随机漫游、收藏、最近播放、最近添加、歌单（全部歌单移到最后），最近播放来自 `play-history/list`。
- **码率切换**：设置页和播放页可切换 `原码率 / 标准 192K / 省流 96K`，默认原码率；选择全局生效并沿用到后续歌曲，转码失败自动回退。
- **播放列表**：打开后点击列表外任意区域收起；漫游和普通播放页共用同一全高抽屉，打开时自动收起底部控制栏和进度条。
- **缓存**：封面/资料缓存档位 + 真实音频缓存（Media3 `SimpleCache`，500 MB / 1 GB / 2 GB / 5 GB 可选，LRU 淘汰）。
- **应用信息**：名称「飞牛音乐车机版」、粉色图标，设置页「关于」展示原作者、车机版信息与当前版本；关闭上游自更新。

## 界面预览

> 以下为按 1.1.18 版本界面布局生成的 1024×640 界面预览图（2560×1600 @ 400dpi 车机横屏比例），实际显示效果以真机为准。

| 首页 | 我的 |
| --- | --- |
| ![首页](docs/screenshots/01-home.png) | ![我的](docs/screenshots/02-my.png) |

| 最近播放 | 播放器 · CD 模式 |
| --- | --- |
| ![最近播放](docs/screenshots/03-recent.png) | ![播放器 CD 模式](docs/screenshots/04-player-cd.png) |

| 播放器 · 大海报模式 | 设置 |
| --- | --- |
| ![播放器大海报模式](docs/screenshots/05-player-poster.png) | ![设置](docs/screenshots/06-settings.png) |

<p align="center"><strong>设置 · 关于（飞牛音乐车机版 1.1.18 / 原版作者与领克车机版署名）</strong></p>
<p align="center"><img src="docs/screenshots/07-about.png" alt="设置 · 关于（飞牛音乐车机版 1.1.18，原版作者与领克车机版署名）"></p>

## 下载安装

> **1.1.17 首次切换统一包名时，需要卸载原 App 后安装。**
>
> 车机版包名已统一为 `com.trimcar.music`，与旧版 `com.trim.music`、`com.fnmusic.tv.lynkcar` 都不同。1.1.19 保持统一包名，已安装 1.1.17 或 1.1.18 统一车机版的用户可以直接覆盖升级；仍在旧版小八兼容包或旧主包的用户，需要先卸载原 App 后安装。卸载会清除旧 App 的登录状态和设置。

- [飞牛音乐车机版 1.1.19 Release](https://github.com/Freya700/fn-music-tv-lynkcar/releases/tag/v1.1.19-car)
- [fn-music-car-1.1.19.apk](https://github.com/Freya700/fn-music-tv-lynkcar/releases/download/v1.1.19-car/fn-music-car-1.1.19.apk)

旧 Release `v1.1.17-lynkcar` 中的小八兼容包和旧主包为历史双包版本，不再维护；1.1.17 统一车机版仍可在 `v1.1.17-car` 查看。

## 构建车机版

环境要求：JDK 21、Android SDK 36（platform-36、build-tools 36.0.0）。

```sh
./gradlew :app:assembleSideloadDebug
```

产物位于 `app/build/outputs/apk/sideload/debug/`，当前版本交付文件名为 `fn-music-car-1.1.19.apk`。

## 原作者与致谢

- 原作者仓库：[https://github.com/QiaoKes/fn-music-tv](https://github.com/QiaoKes/fn-music-tv)
- 原作者：Tag mig hånden（[QiaoKes](https://github.com/QiaoKes)）
- 本仓库是基于原版修改的飞牛音乐车机版，遵循原项目 GPL-3.0 协议并保留原作者署名；车机适配改动由 Hydra 完成。

## 许可

沿用原项目 [GNU General Public License v3.0](LICENSE) 开源；分发修改版本时请同样以 GPL-3.0 开源并保留原作者署名。

---

以下为原版「回声台」说明。

<p align="center">
  <img src="docs/assets/logo.svg" width="108" height="108" alt="回声台 Logo">
</p>

<h1 align="center">回声台</h1>

<p align="center">面向 Android TV 与 Android 投影设备，也可侧载至普通安卓车机的飞牛音乐第三方客户端</p>

项目使用 Kotlin、Compose for TV 与 Media3 构建，针对电视大屏、横屏布局、遥控器和
触屏操作进行了适配。

> 本项目为第三方客户端，与飞牛官方无关。使用前请确保已经部署可访问的飞牛音乐服务，
> 并遵守相关服务条款。

## 主要功能

- **电视端原生体验**：适配 Android TV 启动器、横屏显示与 D-pad 遥控器焦点操作。
- **触屏操作**：支持点击导航、卡片和播放控件，也可直接滑动首页、音乐库、列表与设置页面。
- **音乐库浏览**：支持歌单、歌手、专辑和全部歌曲浏览，可进入详情页播放完整列表。
- **随机漫游**：从音乐库持续发现歌曲，并支持上一首、下一首和退出漫游。
- **完整播放队列**：支持列表循环、随机播放、单曲循环与顺序播放。
- **沉浸式播放器**：提供 CD 模式和大海报模式，可在设置中随时切换。
- **歌词显示**：默认在线匹配高置信度的原文与译文，命中结果会缓存；匹配不到或在线源异常时自动使用飞牛歌词，也可在设置中关闭在线匹配。
- **灵活连接 NAS**：支持 HTTP、HTTPS、FNID 自动选路、访问码验证、断网恢复和多服务器、多账号登录历史。
- **本地缓存**：缓存封面与音乐库资料，可设置图片缓存上限并手动清理。

## 爱发电

<a href="https://afdian.com/a/qiaoke" target="_blank">
  <img src="docs/images/support_aifadian.svg" alt="support_aifadian">
</a>

如果这个项目对你有所帮助，欢迎留下 Star 或通过爱发电支持项目。您的每一份认可，都会成为我持续完善体验的动力。

## 安装

### 下载预编译版本

前往 [Releases](https://github.com/QiaoKes/fn-music-tv/releases) 下载最新版通用 APK：

```text
fn-music-tv-<version>-universal.apk
```

通用包包含 `arm64-v8a`、`armeabi-v7a`、`x86` 与 `x86_64`，支持 Android 6.0 及以上
系统。下载后可通过 U 盘、文件管理器或 ADB 安装：

```sh
adb install fn-music-tv-<version>-universal.apk
```

若系统拦截安装，请在设备设置中允许当前文件管理器或安装工具“安装未知应用”。

### 首次登录

登录页中的“NAS 地址或 FNID”支持以下填写方式：

| 连接方式 | 填写示例 | HTTPS 开关 |
| --- | --- | --- |
| 局域网 HTTP | `192.168.1.10:5666` | 关闭 |
| HTTPS 域名 | `nas.example.com` | 打开 |
| 完整 URL | `http://nas.example.com:5666` 或 `https://nas.example.com` | 会根据 URL 自动切换 |
| FNID | `yourfnid` | 无需设置，应用会自动探测直连与中继 |

1. 填写 NAS 地址、域名或 FNID。使用自定义端口时，请把端口一并写入地址。
2. 输入飞牛音乐账号和密码。
3. 如果飞牛 NAS 开启了外网访问码，请在“安全码”中填写该访问码；未启用时留空。
4. 需要下次自动恢复会话时，保留“保持登录”。
5. 选择“登录”，应用会验证访问码和账号，并连接到飞牛音乐服务。

开启“保持登录”后，应用会在系统安全存储中加密保存服务器、账号、密码的 SHA-256 摘要、
安全码和登录 token，不会保存明文密码。历史记录按服务器和账号区分；选择历史账号会直接
登录，行尾可删除单条记录，底部可清除全部记录。

投影仪开机时如果网络尚未就绪，应用会保留登录资料并自动重试，不需要退出应用再进入；
恢复页也可以立即重试或切换到其他账号。

直接填写 `https://` 或 `http://` 前缀时，应用会自动识别协议。仅填写域名或 IP 时，
由 HTTPS 开关决定协议。使用 FNID 时不需要勾选 HTTPS，应用会按局域网地址、外网地址和
飞牛中继的顺序探测可用连接。

访问码不是飞牛账号密码。只有 NAS 开启了访问码保护时才需要填写；如果提示“需要安全码”
或“安全码错误”，请检查飞牛 NAS 中配置的访问码。

## 遥控器与触屏操作

| 按键 | 操作 |
| --- | --- |
| 方向键 | 移动焦点、浏览列表或选择播放器控制项 |
| 确认键 | 打开页面、播放歌曲或执行当前操作 |
| 返回键 | 返回上一级；首页连续按两次退出应用 |

播放页面的控制栏会自动隐藏。按方向键或确认键可再次显示控制项；首页左上角的当前播放入口
可快速返回播放器。

触屏设备可以直接点击导航、歌曲卡片和播放器按钮，并通过横向或纵向滑动浏览内容。滑动列表时
不会误触发卡片点击；遥控器焦点与 D-pad 操作保持不变。

## 从源码构建

环境要求：

- JDK 21
- Android SDK 36
- Android SDK Platform Tools

克隆项目并构建侧载调试包：

```sh
git clone https://github.com/QiaoKes/fn-music-tv.git
cd fn-music-tv
./gradlew :app:assembleSideloadDebug
```

产物位于：

```text
app/build/outputs/apk/sideload/debug/
```

执行完整的本地质量检查：

```sh
./gradlew \
  :core:model:test \
  :core:data:testDebugUnitTest \
  :core:playback:testDebugUnitTest \
  :app:testSideloadDebugUnitTest \
  :app:lintSideloadDebug \
  :app:lintStoreDebug
```

## 项目结构

```text
app/            Android TV 应用、Compose 界面与应用集成
core/model/     音乐库、队列、播放模式等领域模型
core/data/      服务端 API、会话、本地数据库与缓存
core/lyrics/    在线歌词源、候选评分、歌词解析与匹配编排
core/playback/  Media3 播放服务与队列
baselineprofile/ 基准配置生成模块
```

## 兼容性说明

- 通用侧载包可安装在 Android 6.0 及以上的普通安卓车机，使用横屏触控界面运行；当前尚未在
  具体车机上实测，低分辨率屏幕、方向盘按键和车机音频策略可能因设备而异。
- 车机侧载运行不等同于 Android Auto、CarPlay 或经过车厂认证的 Android Automotive 应用；
  Android Automotive OS 是否允许安装和启动普通 APK 取决于车厂系统限制。请勿在驾驶过程中操作。
- 当前客户端不会猜测尚未通过真实 NAS 验证的 CUE/HLS 转码参数；服务端参数未确认时，
  对应歌曲会提示兼容播放暂不可用。
- 不同电视和投影设备对 Android TV feature、音频编码及后台限制的实现可能不同，目前只在vidda c3 pro 与 google 盒子上通过测试

## 特别感谢

- [Accompanist Lyrics Core](https://github.com/6xingyv/Accompanist-Lyrics) 提供 YRC、KRC 等同步歌词格式的解析与统一歌词模型。
- [Accompanist Lyrics UI](https://github.com/6xingyv/Accompanist) 提供逐字高亮、双语展示与自动滚动歌词组件。
- [LDDC](https://github.com/chenmozhijin/LDDC) 提供了多歌词源检索、匹配策略与歌词格式处理方面的实现参考。
- AndroidX、Compose for TV 与 Media3 等开源项目为本项目提供了基础能力。

## 开源许可

本项目采用 [GNU General Public License v3.0](LICENSE) 开源。你可以在 GPL-3.0 条款下
使用、修改和分发本项目；分发修改版本时也需要以 GPL-3.0 开源并提供相应源代码。
