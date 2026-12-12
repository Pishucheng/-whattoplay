# 这把玩什么（whattoplay）

一个离线的「对局禁选查询」小工具：先选出这一局被禁掉的两个阵营，再列出还能玩的打法，并附上每套打法的配图。

- **不联网、不申请权限、不收集任何信息**，所有数据只存在手机本地
- 内置 9 套打法（名称取自配图标题，第二行是「不能禁用的阵营」）
- 支持自己新增打法、选配图、点开看大图，以及跨设备导出/导入备份

## 下载安装（安卓）

**推荐装最新版** [`whattoplay-v1.3.apk`](./whattoplay-v1.3.apk)（约 3.4MB）。

1. 把 APK 传到安卓手机（微信文件传输助手、数据线、网盘都行）
2. 点开安装，系统提示「未知来源」时允许一次
3. 桌面出现「这把玩什么」图标即可使用

要求 Android 5.0（API 21）及以上。**只支持安卓，iPhone 装不了**，苹果手机请用下面的网页版。

### 历史版本

四个包签名相同，可以互相覆盖安装，数据保留。除非要排查问题，一般直接用 v1.3。

| 版本 | 文件 | 说明 |
|---|---|---|
| **v1.3** | [whattoplay-v1.3.apk](./whattoplay-v1.3.apk) | 关闭双指缩放，与老版 App 行为一致；选图、导入、导出均正常 |
| v1.2 | [whattoplay-v1.2.apk](./whattoplay-v1.2.apk) | 修复「添加图片 / 导入备份」点不开文件选择；App 内可正常导出备份 |
| v1.1 | [whattoplay-v1.1.apk](./whattoplay-v1.1.apk) | 改为沉浸式状态栏（透明、背景铺到顶端）；**选图点了没反应** |
| v1.0 | [whattoplay-v1.0.apk](./whattoplay-v1.0.apk) | 首个版本，顶部是系统默认白条；**选图点了没反应** |

## 网页版（iPhone / 电脑）

https://aa068ae448eb2a44c.app.workbuddy.host/?sharecode=L6VPZFX7UQ

用 Safari 打开 → 分享 → 「添加到主屏幕」，就能像 App 一样用，配图和数据都在本机。

## 怎么用

1. 首页点选两个被禁的阵营（也可以只选一个）
2. 点「看看能玩什么」→ 分成「可以玩」和「不能玩」两组
3. 「不能玩」会写明原因，例如「因为 三分、大河 被禁」
4. 点卡片右侧缩略图可以看完整大图，点图放大，返回键只关图、不退页

「我的打法」页可以新增、编辑、删除自己的打法：

- 新增时可以勾选「不能禁用的阵营」，并加一张配图（会自动压缩后存在本机）
- **导出备份 / 导入备份**：导出一个 `.json`，换手机时导入即可，图片一起带走
- 内置的 9 套在导入时不会被覆盖，避免网页版（相对路径）和离线版（内嵌图）互相覆盖导致裂图

## 数据存在哪

打法存在**当前浏览器的 localStorage**（App 内则是 WebView 的存储）里，没有服务器也没有账号，因此：

- 同一台手机、同一个浏览器：一直都在
- 换手机、换浏览器、清缓存：需要先「导出备份」再「导入备份」
- 「添加到主屏幕」和 Safari 是两套独立存储，互相看不到

## 仓库结构

```
whattoplay-v1.2.apk     已签名的安装包
android/               原生工程（WebView 壳，把网页打包进 assets）
  AndroidManifest.xml   包名 com.whattoplay.app，版本 1.2，minSdk 21 / target 34
  src/                  MainActivity.java（唯一的 Java 文件）
  res/                  图标与主题
  assets/index.html     内嵌的离线网页（图片已 base64 内嵌，单文件可独立运行）
  build.sh              一条命令出包：aapt2 → javac → d8 → zipalign → apksigner
  keystore.jks          自签名证书（口令 whattoplay），用于保持覆盖安装
web/                    网页源码，便于改完重新打包
  index.html
  img/                  9 套打法的配图（1000px 大图 + 240px 缩略图）
```

## 自己构建

依赖 JDK 17+ 与 Android SDK（build-tools 34.0.0、platforms/android-34）：

```bash
cd android
ANDROID_SDK_ROOT=/path/to/android-sdk bash build.sh
# 产物：build/whattoplay.apk
```

`assets/index.html` 需要是「图片已内嵌」的单文件版本。从 `web/` 内的源码重新生成的办法：把 `"img/pN.jpg"`、`"img/pNt.jpg"` 这些相对路径替换成对应的 `data:image/jpeg;base64,...`，并去掉 `<link rel="manifest">` 与 `<link rel="apple-touch-icon">`（离线打开时无意义）。

## 签名说明

`keystore.jks` 是自签名证书（alias `whattoplay`，口令 `whattoplay`，有效期 10000 天）。放在仓库里是为了让任何人重新构建出的 APK 都能**覆盖安装**到已装的版本上。它只是一个本地小工具的自签名证书，没有上架任何应用商店。

## 关于 App 里的文件选择

v1.2 起 WebView 接管了 `onShowFileChooser`，点「添加图片」「导入备份」会弹出系统文件/相册选择器；「导出备份」通过 `window.AndroidApp.saveBackup` 走原生「保存到」。v1.1 及更早版本点了没反应，就是因为缺这部分。

## 免责

纯本地工具，与任何游戏官方无关，不含游戏资源，仅记录个人整理的打法与截图。
