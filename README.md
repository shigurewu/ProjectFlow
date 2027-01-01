<p align="center"><img src="docs/images/logo.png" width="104" alt="Project Flow" /></p>

# Project Flow

Project Flow 原名 Flux，是一款非官方 Android 贴吧客户端，基于 [FluxTie](https://github.com/makise2060/FluxTie) 和 [TiebaLite](https://github.com/huanchengfly/tieba-post) 开发。

[下载最新版本](https://github.com/shigurewu/ProjectFlow/releases/latest) · [更新日志](CHANGELOG.md) · [反馈问题](https://github.com/shigurewu/ProjectFlow/issues)

![Project Flow 2.0.0 双主题与动效图解](docs/images/ProjectFlow-motion.png)

[下载动效演示](https://github.com/shigurewu/ProjectFlow/releases/download/v2.0.0/ProjectFlow-motion.html) · [查看高清图](https://github.com/shigurewu/ProjectFlow/releases/download/v2.0.0/ProjectFlow-motion.png)

用浏览器打开下载的 HTML，即可离线观看 Pixel 卡片展开、Glass 视差滑动和底栏切换。上方为模拟器截图，下方为动效示意。

## 从 Flux 升级

正式版沿用 Flux 的包名 `com.shigurewu.flux` 和签名。请从[最新发布页](https://github.com/shigurewu/ProjectFlow/releases/latest)下载 `ProjectFlow-v<版本号>.apk`，直接覆盖安装，无需卸载 Flux。

2.0.0 为旧版更新器额外提供了同一安装包的 Flux 副本。后续版本只发布 Project Flow 安装包。如果旧版 Flux 找不到更新，请手动从上方链接下载。

此前单独安装的 Project Flow 1.0.x 测试版使用另一个包名，能与正式版共存。账号、浏览记录和设置不会从测试版自动迁移。

## 选择界面

在「设置 → 外观与主题」里选择 Pixel 或 Glass。两套界面都支持浅色和深色模式。

- **Pixel** 使用 Material 3 配色，支持跟随壁纸取色。
- **Glass** 使用透明控件和边缘高光。Android 13 以下使用半透明底色和描边。
- **底栏与导航** 支持默认、左手和右手布局，可设置滚动时自动隐藏。

浏览评论时，回复筛选栏保持吸顶。回到一楼正文后，顶栏会重新展开。私信支持表情输入。

## 私信记录

发布版 2.0.0 只显示本地记录。当前开发版进入会话时先读取最近 30 条，向上滚动可以继续加载。翻看旧消息时，点右下角的新消息提示即可回到最新位置。

开发版在本地记录顶部提供「尝试同步服务端历史消息」。能否取回更早的记录取决于服务端响应。同步失败时仍可浏览本地记录，请勿为重试而卸载或清除应用数据。

## 本地构建

最低支持 Android 6.0。自行构建时请使用自己的签名，私钥和签名配置不要提交到仓库。

| 工具 | 版本 |
|---|---|
| JDK | 17 |
| Gradle | 9.7.1（仓库自带 wrapper） |
| Android SDK | compileSdk 37，build-tools 36.0.0 |
| Kotlin | 2.3.x |

```bash
# 1. 准备 local.properties（不要提交）
echo "sdk.dir=/path/to/android-sdk" > local.properties

# 2. 准备签名（不要提交）
cat > keystore.properties <<'EOF'
keystore.file=your.jks
keystore.password=******
keystore.key.alias=your_alias
keystore.key.password=******
EOF

# 3. 构建
./gradlew :app:assembleRelease
```

正式版只生成并发布 `app/build/outputs/apk/release/ProjectFlow-v<版本号>.apk`，不再复制为 `Flux-v*.apk`。发布前请核对包名与签名证书，确保与上一正式版一致。

## 上游与许可

感谢 [makise2060/FluxTie](https://github.com/makise2060/FluxTie)、[huanchengfly/tieba-post](https://github.com/huanchengfly/tieba-post) 的作者和贡献者。项目沿用 [GPL-3.0](LICENSE)，版权和修改说明见 [NOTICE](NOTICE)。

本项目与百度和贴吧官方无关。第三方接口可能变化，使用第三方客户端可能导致账号受限，请自行评估风险。
