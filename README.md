# 这把玩什么阵容（whattoplay）

一个离线的「对局禁选查询」小工具：先选出这一局被禁掉的两个阵营，再列出还能玩的打法，并附上每套打法的配图。

- **不联网、不申请权限、不收集任何信息**，所有数据只存在手机本地
- 内置 17 套打法（名称取自配图标题，第二行是「不能禁用的阵营」）
- 支持自己新增打法、选配图、点开看大图，以及跨设备导出/导入备份

## 两种实现

安卓端有两个版本，功能一样，底层不同：

| | 原生版 v2.6 | WebView 版 v1.9 |
|---|---|---|
| 界面 | Java + 原生控件（和原版 App 同一套技术） | 网页装在 WebView 里 |
| 体积 | 4.9MB | 4.5MB |
| 双指缩放 | 首页/列表无缩放；**看大图页支持双指捏合、拖动、双击** | 页面整体缩放已禁用；看大图页同样支持捏合/双击（canvas 渲染，iOS 下不会黑白闪） |
| 适合 | **推荐**，手感最接近老版 | 想随时改界面时更方便（改 HTML 即可） |

两个包名、签名都相同，可以互相覆盖安装。

## 下载安装（安卓）

**推荐装原生版** [`whattoplay-v2.6.apk`](./whattoplay-v2.6.apk)（约 4.9MB）。

1. 把 APK 传到安卓手机（微信文件传输助手、数据线、网盘都行）
2. 点开安装，系统提示「未知来源」时允许一次
3. 桌面出现「这把玩什么阵容」图标即可使用（图标下名字过长时系统会截断显示，不影响使用）

要求 Android 5.0（API 21）及以上。**只支持安卓，iPhone 装不了**，苹果手机请用下面的网页版。

### 历史版本

所有包签名相同，可以互相覆盖安装。注意 **v2.0 起是原生实现，和 WebView 版的数据不互通**（切换后按内置 17 套重新开始，自己的打法用「导出/导入备份」搬过去）。

| 版本 | 文件 | 说明 |
|---|---|---|
| **v2.6** | [whattoplay-v2.6.apk](./whattoplay-v2.6.apk) | 「日落海·泳池派对」更名为「明先生·泳池派对」；修复内嵌版存不下数据（localStorage 5MB 配额） |
| v2.5 | [whattoplay-v2.5.apk](./whattoplay-v2.5.apk) | 再增 4 套（阿离·伞狄仁杰、阿离·伞猫、日落海·泳池派对、小妲己·药瓶流），共 17 套 |
| v2.4 | [whattoplay-v2.4.apk](./whattoplay-v2.4.apk) | 新增 4 套打法（班叔·奶瓶流、孙小宾·三分倒转、姜导·古币镜、明先生·山鬼召唤流），共 13 套 |
| v2.3 | [whattoplay-v2.3.apk](./whattoplay-v2.3.apk) | 改名「这把玩什么阵容」；功能与 v2.2 相同 |
| v2.2 | [whattoplay-v2.2.apk](./whattoplay-v2.2.apk) | 看大图支持双指捏合缩放、放大后拖动、双击快速放大/还原 |
| v2.1 | [whattoplay-v2.1.apk](./whattoplay-v2.1.apk) | 修两个 bug：点「看看能玩什么」闪退、「＋ 新增打法」按钮白底白字看不见 |
| v2.0 | [whattoplay-v2.0-native.apk](./whattoplay-v2.0-native.apk) | 原生重写：无 WebView、无页面缩放，界面参数照老版（92dp 格子、22dp 圆角、底部面板）；**点结果闪退** |
| v1.9 | [whattoplay-v1.9.apk](./whattoplay-v1.9.apk) | WebView 版：没配图的条目显示「无图」占位，不再像加载失败 |
| v1.8 | [whattoplay-v1.8.apk](./whattoplay-v1.8.apk) | WebView 版：修复老数据里 img/ 相对路径导致缩略图空白 |
| v1.7 | [whattoplay-v1.7.apk](./whattoplay-v1.7.apk) | WebView 版：改名 + 修复存储超限 |
| v1.6 | [whattoplay-v1.6.apk](./whattoplay-v1.6.apk) | WebView 版同步 17 套打法 |
| v1.5 | [whattoplay-v1.5.apk](./whattoplay-v1.5.apk) | WebView 版同步 13 套打法 |
| v1.4 | [whattoplay-v1.4.apk](./whattoplay-v1.4.apk) | WebView 版改名「这把玩什么阵容」 |
| v1.3 | [whattoplay-v1.3.apk](./whattoplay-v1.3.apk) | WebView 版：关闭双指缩放；选图、导入、导出均正常 |
| v1.2 | [whattoplay-v1.2.apk](./whattoplay-v1.2.apk) | 修复「添加图片 / 导入备份」点不开文件选择；App 内可正常导出备份 |
| v1.1 | [whattoplay-v1.1.apk](./whattoplay-v1.1.apk) | 改为沉浸式状态栏（透明、背景铺到顶端）；**选图点了没反应** |
| v1.0 | [whattoplay-v1.0.apk](./whattoplay-v1.0.apk) | 首个版本，顶部是系统默认白条；**选图点了没反应** |

## 网页版（iPhone / 电脑）

https://aa068ae448eb2a44c.app.workbuddy.host/?sharecode=L6VPZFX7UQ

用 Safari 打开 → 分享 → 「添加到主屏幕」，就能像 App 一样用，配图和数据都在本机。

### 看图页为什么用 canvas 渲染

点缩略图进的大图页，是用 `<canvas>` 按屏幕尺寸逐帧重绘的，而不是给 `<img>` 套一个 `transform: scale()`。

之前用 `transform` 缩放时，iOS 上放大/缩小会出现黑白闪烁。原因是 GPU 纹理有尺寸上限：打法图原始 1000×2021，放大 2 倍后合成层就接近 4096px，正好撞上限，Safari 会反复重建纹理，重建的那几帧图层是空的，露出底下的颜色——黑来自图片背景、白来自页面背景，看起来就是一闪一闪。停手后尺寸不再变化，纹理稳定，所以「缩放完成就没了」。

现在 canvas 的像素尺寸固定为「舞台尺寸 × 设备像素比」（手机上约 1098×2226），永远只有屏幕那么大，放大多少倍都不变；每次手势变化只重绘屏幕上可见的那一块，多帧事件用 `requestAnimationFrame` 合并。

手势行为和原生版一致：双指捏合以两指中心为焦点连续缩放、放大后单指拖动且到边即止、双击在「适应屏幕 / 2.5 倍」间切换（260ms 缓动）、松手越界自动回弹。这个能力只在大图页内生效，首页和列表页仍然没有任何缩放。

## 微信小程序版

源码在 [`miniprogram/`](./miniprogram)，用微信开发者工具导入即可运行，纯本地存储、无需服务器与域名备案。

发布流程（备案是前置条件，没备案无法上架）：

1. 注册小程序账号（个人主体可），拿到 AppID
2. 后台完成**微信认证**（30 元/年）
3. 后台 → 设置 → 小程序备案 → 提交，等工信部短信核验，1-20 个工作日
4. 服务类目选 **工具 → 效率**；「用户隐私保护指引」勾选**相册、摄像头**（不勾选选图会失败）
5. 开发者工具「上传」→ 后台「提交审核」→ 通过后「发布」

详见 [`miniprogram/README.md`](./miniprogram/README.md)。

## 内置打法（17 套）

| 棋手 | 打法 | 不能禁用的阵营 |
|---|---|---|
| 庄小鱼 | 无阵营 | — |
| 班叔 | 万爆守约 | 河洛、日落海 |
| 昭君 | 九五至尊 | 三分、大河 |
| 班叔 | 药瓶流 | 逐鹿 |
| 太乙 | 盘古坐飞机 | 建木 |
| 姜导 | 激发周瑜 | 三分、大河 |
| 嫦小娥 | 建木双C | 建木 |
| 阿离 | 伞妲己 | 河洛、建木 |
| 香香 | 低价建木 | 建木 |
| 班叔 | 奶瓶流 | 三分、逐鹿、大河 |
| 孙小宾 | 三分倒转 | 三分、日落海 |
| 姜导 | 古币镜 | 河洛、逐鹿 |
| 明先生 | 山鬼召唤流 | 三分、建木 |
| 阿离 | 伞狄仁杰 | 河洛 |
| 阿离 | 伞猫 | 河洛、三分 |
| 明先生 | 泳池派对 | 日落海、大河、逐鹿 |
| 小妲己 | 药瓶流 | 逐鹿 |

规则是「只要其中任意一个被禁，这套就不能玩」。「不能禁用的阵营」有三个的（班叔·奶瓶流），被禁掉任意一个就进「这把不能玩」。

## 在线地址（两个，内容相同）

| 地址 | 托管 | 说明 |
|---|---|---|
| https://pishucheng.github.io/-whattoplay/ | GitHub Pages | 永久免费、无期限；国内偶尔较慢 |
| https://aa068ae448eb2a44c.app.workbuddy.host/?sharecode=L6VPZFX7UQ | WorkBuddy 平台托管 | 国内速度快；发布配置为 5 年有效期 |

GitHub Pages 从 `docs/` 目录发布（`docs/` 内容与 `web/` 相同，改完网页记得两处都同步）。

## 内嵌版为什么不把配图存进 localStorage

单文件离线版（`这把玩什么阵容-离线版.html`）和 WebView 版把 17 张图 base64 内嵌在页面里。如果整份列表原样写进 `localStorage`，数据接近 6MB，超过浏览器 5MB 配额，`setItem` 抛 `QuotaExceededError` 被静默吞掉——表现就是「自己加的打法一刷新就没了」。

现在配图集中放在页面里的 `window.__EMB__` 表，`localStorage` 里只存 `emb:p16` 这样的短标记，整份数据约 2KB；读取时再和 `__EMB__` 对上。

老数据里存的 `img/p6.jpg` 这类相对路径在单文件版里必然 404（没有 `img/` 目录），读取时会自动换成内嵌图并落盘，所以升级后旧条目也会显示配图。导出备份时会把标记还原成真图，换手机导入后配图照旧。

改完网页重新生成单文件版：`python3 web/build_offline.py`（要求 `img/` 里 1000px 大图齐全）。

## 怎么用

1. 首页点选两个被禁的阵营（也可以只选一个）
2. 点「看看能玩什么」→ 分成「可以玩」和「不能玩」两组
3. 「不能玩」会写明原因，例如「因为 三分、大河 被禁」
4. 点卡片右侧缩略图看完整大图：双指捏合缩放、放大后单指拖动、双击在「适应屏幕/2.5 倍」间切换；返回键只关图、不退页

「我的打法」页可以新增、编辑、删除自己的打法：

- 新增时可以勾选「不能禁用的阵营」，并加一张配图（会自动压缩后存在本机）
- **导出备份 / 导入备份**：导出一个 `.json`，换手机时导入即可，图片一起带走
- 内置的 17 套在导入时不会被覆盖，避免网页版（相对路径）和离线版（内嵌图）互相覆盖导致裂图

## 数据存在哪

打法存在**当前浏览器的 localStorage**（App 内则是 WebView 的存储）里，没有服务器也没有账号，因此：

- 同一台手机、同一个浏览器：一直都在
- 换手机、换浏览器、清缓存：需要先「导出备份」再「导入备份」
- 「添加到主屏幕」和 Safari 是两套独立存储，互相看不到

## 仓库结构

```
whattoplay-v2.6.apk          原生版安装包（推荐）
native/                      原生版工程：Java + XML 布局，无 WebView
  src/com/whattoplay/app/    MainActivity / ManageActivity / ResultSheet /
                             StrategyEditDialog / ViewerActivity / FlowLayout
                             + data（Store）、model（Faction/Strategy）、util（Ui/Img）
  res/layout/                9 个布局文件，参数对齐原版 App
  res/drawable-nodpi/        9 张大图 + 9 张缩略图
  build.sh                   一条命令出包
whattoplay-v1.9.apk          WebView 版安装包
android/               原生工程（WebView 壳，把网页打包进 assets）
  AndroidManifest.xml   包名 com.whattoplay.app，版本 1.2，minSdk 21 / target 34
  src/                  MainActivity.java（唯一的 Java 文件）
  res/                  图标与主题
  assets/index.html     内嵌的离线网页（图片已 base64 内嵌，单文件可独立运行）
  build.sh              一条命令出包：aapt2 → javac → d8 → zipalign → apksigner
  keystore.jks          自签名证书（口令 whattoplay），用于保持覆盖安装
web/                    网页源码，便于改完重新打包
  index.html
  img/                  17 套打法的配图（1000px 大图 + 240px 缩略图）
miniprogram/            微信小程序版（微信开发者工具导入即可）
  app.js / app.json / app.wxss
  pages/index/          首页：选 2 个被禁阵营 → 结果面板
  pages/manage/         我的打法：增删改、选图
  utils/data.js         阵营、内置打法、存储、筛选逻辑
  images/               内置 9 套配图（720px，共约 1.4MB；小程序已停用，未跟进新增打法）
```

## 自己构建

依赖 JDK 17+ 与 Android SDK（build-tools 34.0.0、platforms/android-34）。

原生版（推荐）：

```bash
cd native
ANDROID_SDK_ROOT=/path/to/android-sdk bash build.sh
# 产物：build/whattoplay.apk
```

WebView 版：

```bash
cd android
ANDROID_SDK_ROOT=/path/to/android-sdk bash build.sh
```

`assets/index.html` 需要是「图片已内嵌」的单文件版本。从 `web/` 内的源码重新生成的办法：把 `"img/pN.jpg"`、`"img/pNt.jpg"` 这些相对路径替换成对应的 `data:image/jpeg;base64,...`，并去掉 `<link rel="manifest">` 与 `<link rel="apple-touch-icon">`（离线打开时无意义）。

## 签名说明

`keystore.jks` 是自签名证书（alias `whattoplay`，口令 `whattoplay`，有效期 10000 天）。放在仓库里是为了让任何人重新构建出的 APK 都能**覆盖安装**到已装的版本上。它只是一个本地小工具的自签名证书，没有上架任何应用商店。

## 关于 App 里的文件选择

v1.2 起 WebView 接管了 `onShowFileChooser`，点「添加图片」「导入备份」会弹出系统文件/相册选择器；「导出备份」通过 `window.AndroidApp.saveBackup` 走原生「保存到」。v1.1 及更早版本点了没反应，就是因为缺这部分。

## 免责

纯本地工具，与任何游戏官方无关，不含游戏资源，仅记录个人整理的打法与截图。
