# 更新日志

## v1.2.10

### 新增

- **iOS 平台骨架（播放端）**：`flutter create --platforms=ios` 生成 `ios/` 工程，
  `Info.plist` 加麦克风 / 本地网络权限说明。iOS 系统不提供普通电话监听能力，
  因此只做「播放端」：双机联动播放端 / TTS / ASR / 话术名单 / Live2D（待验证）
- **CI 加 iOS 构建 job**（`macos-latest` + `flutter build ios --no-codesign`）：
  仓库转 public 后 macOS runner 免费，用于持续验证 iOS 编译
- **TTS 合成语言可切换**（中文 / 英文 / 日文）：优先级 设置 > 模型目录`lang.txt` > 默认 zh
- **运行日志按天落盘**：`<数据根>/logs/prompt_link_<日期>.log`，保留 7 天；
  日志卡片右上角加导出按钮。native 崩溃后内存日志会丢，落盘后仍可查
- **局域网协议层测试**：`test/lan_link_test.dart`，12 个用例（编解码往返 /
  非法输入 / 老版本兼容），测试总数 91 → 103

### 修复

- **VITS / Matcha 合成语音闪退**（小米 15 Pro）：上次只给 Kokoro 加了前置校验，
  VITS / Matcha 缺 `espeak-ng-data` 或 `lexicon` 时同样会被 sherpa 的 `exit(-1)` 杀进程；
  改为三种架构统一校验（缺字段返回 null + 明确原因，绝不调 native）
- **`flutter_live2d` 改成 path 依赖**（`plugins/flutter_live2d`）：
  补丁打在自己的仓库里，不再依赖 pub cache —— 否则每次 `pub get` 重装 / 清缓存 /
  换机器 / CI 构建都可能丢补丁，表现为 Android 原生数字人白屏
- **AGP 9 适配**：`com.android.library` 版本声明补进 `pluginManagement`、
  插件 `build.gradle.kts` 迁移新 DSL（`kotlinOptions` → `kotlin { compilerOptions }`、
  `packagingOptions` → `packaging`、删 `sourceSets.java.srcDirs`）、
  `extensions.configure` 显式构造 `Action`（Kotlin 2.4 不再自动 SAM 转换）
- **`tool/patch_live2d_plugin.dart` 路径解析**：`rootUri` 相对 `.dart_tool/`，
  之前用项目根拼接 → 找不到 `plugins/flutter_live2d` → 回退 pub cache（CI 上会 `exit 1`）

### 变更

- **底部弹窗样式统一**：新增 `showAppSheet()` / `AppSheetTitle()`（圆角 20 / 白底 /
  标题 15 w700 / 水平内边距 20），8 处 `showModalBottomSheet` 收敛，删掉各自重复的
  `showDragHandle`
- **`--split-per-abi` 拆 ABI**：单包 144MB → arm64-v8a 59MB（手机/平板只用这个）
- **Windows 构建的 `nuget` 提示**：`flutter_live2d_windows` 的 `example` 下 240MB
  `ephemeral` 已清理；`.gitignore` 补 `android/build/`、`plugins/*/android/build/`、
  `plugins/*/android/.gradle/`

### 工程

- **Flutter 3.50.1 → 3.50.3**（Dart 3.14.3）；CI 三处 `flutter-version` 同步
- **CI 加 `release-ios` job**（5 个 job：ci / release-android / release-windows /
  release-ios / publish）；`publish` 的 `needs` 包含 iOS
- 清理误提交的构建产物（`android/build/reports/problems/problems-report.html`、0 字节 `arm64-v8a`）
- `.vscode/settings.json` 关掉 Gradle for Java 扩展的自动扫描（消除误报的错误）

## v1.2.9

### 修复

- **Kokoro 模型合成语音闪退**：`kokoro-multi-lang-v1_1` 包里没有 `lang.txt`，
  `detectModel()` 填的 `lang` 是空串；sherpa-onnx 内部按 `lang` 拼 `lexicon-<lang>.txt`
  （拼成 `lexicon-.txt`），`fopen` 失败后空指针解引用 → SIGSEGV，进程被杀。
  现在 `lang` 缺失时默认 `zh`，`lexicon` 按语言精确匹配
  （`lexicon-zh.txt` → `lexicon-*-en.txt` → 任意 `lexicon*.txt`）。
  另外 `_ensureTts()` 加了前置校验：Kokoro 缺 `model` / `voices` / `tokens` /
  `espeak-ng-data` 时**直接返回 null**（sherpa 的 `Validate()` 用 `exit(-1)`，
  Dart 的 try/catch 拦不住），界面会显示具体缺哪个文件
- **live2d 贴图加载异常 / 构建报错**：`pubspec.yaml` 还声明着 `mark` / `natori` /
  `rice` / `wanko` 四个模型目录，但文件已删 → `flutter build` 报
  `unable to find directory entry`，选中这些模型时贴图必然空。
  已移除这 13 行声明（模型列表是运行时扫 AssetManifest 得到的，UI 自动不再列出）

### 变更

- **Flutter 3.47.8 → 3.50.1**（Dart 3.13.7 → **3.14.0**，DevTools 2.61.0）
- **迁移到 `material_ui`**：Flutter 3.50 起 `package:flutter/material.dart` 已废弃
  （Material 从 SDK 拆成独立包）。新增依赖 `material_ui ^1.11.1`，
  21 个文件的 import 换成 `package:material_ui/material_ui.dart`，API 完全兼容
- **AGP 9.1.0 → 9.1.1**：Flutter 3.50.1 的最低要求
- **live2d 资源不压缩**：`androidResources.noCompress` 加入
  `moc3 / model3.json / motion3.json / physics3.json / exp3.json / pose3.json / cdi3.json / png`
  —— Cubism 走 `AAssetManager` 读这些文件，压缩后要先解压到内存，`openFd(mmap)` 对压缩资源还会失败
- 移除 4 个未使用的模型后，Windows 包 37.6 → **31.3 MB**，APK 149.7 → **144.2 MB**

### 工程

- **Actions 只在打 `v*` 标签时触发**：日常 push / PR 不再消耗分钟数；
  `ci`（analyze + test）作为发版前的质量门禁，`release-*` 都 `needs: ci`
- **ci job 瘦身**：12 步 → 7 步（约 10 分钟 → 3~4 分钟）。analyze / test 是纯 Dart，
  不需要 NDK / CMake / Gradle，去掉了装 SDK、清磁盘、构建 Debug APK 等步骤
- **削减 Actions storage**（Free 配额只有 500MB）：
  关掉 Flutter SDK 缓存（1GB+/份 × 2 平台）和 Gradle 缓存，
  artifact 保留 7 天 → **1 天**，并在 `publish` 末尾用 `GITHUB_TOKEN` 删掉本次运行的临时 artifact
- `flutter analyze --no-fatal-infos`：Flutter 3.50 起 info 级也会让退出码变 1
  （迁移到 material_ui 后当前是 0 issue，保留该参数防以后新增的 info 卡住发布）
- CI 的 `flutter-version` 同步为 `3.50.1`；「切换到官方依赖源」补了华为云镜像的 sed

## v1.2.8

### 新增

- **局域网连接改为「扫描并选择设备」**：不再自动连接（同一 Wi-Fi 下多台设备都在跑本应用时
  会连到别人那台，多个播放端也会抢同一个拨号端）。点「扫描设备」列出 **15 秒内有心跳**的设备
  （名字 + 角色），由你手动挑；列表随心跳实时刷新，空列表会给出排查提示
- **一个拨号端只接一个播放端**：已连着别的播放端时回 `busy` 并拒绝，日志写明被谁占用；
  没开拨号端时也回 `busy`，不再让对方白等 15 次重试
- **关掉角色自动断开**：关「播放端」/ 关「拨号端」/ 手动点断开时广播 `bye`（带 `deviceId`），
  对端立刻清状态 —— 否则对方还以为连着，接通时照旧往这边播
- **双角色 = 本机闭环**：同时开拨号端与播放端时，接通后**只本机播**、不广播、也不接受外部连接
  （不回应设备查询，别人的扫描列表里不会出现本机）。独立的「单机自测」开关已移除 ——
  这个组合覆盖了它的全部作用，用法写在「使用要点」第 8 条
- **连接失败有明确反馈**：点设备后显示转圈；5 秒没收到回应给出原因（对方没开拨号端 /
  已被其他播放端占用 / 不在同一 Wi-Fi）；「本机角色」卡片里显示已连接的对端设备名
  （顶部快捷条空间小，长名字会被省略号截断）
- **接通后发系统通知**：标题直接写明结果，不用点开 ——
  `已通知播放端` / `已广播（未连接）` / `播报可能未送达` / `播报未发送` / `已本机播报`
- **桌面端接入系统通知**：收到播报指令时弹「正在播报 · <客户标签> · 来自 <设备名>」，
  窗口最小化也能看到；应用内浮层与系统 Toast 各承担不同场景（浮层窗口内立刻可见、
  Toast 进通知中心）
- **手动推送开场白到播放端**：「播报」页音频卡片「发送到播放端」（走 TCP 单播，
  协议 `[4 字节长度][内容]`，端口 = UDP 端口 + 1）、文本卡片「发送文本到播放端」；
  对方收到后**自动设为它的开场白**，音色统一，不用在播放端再配一遍
- **开场白音频保留原后缀**：导入 mp3 / m4a 时存成 `opening_audio.mp3` / `.m4a`，
  文件名就能看出格式（以前一律存成 `.wav`，内容其实是原格式，靠内容嗅探能播但看不出来）
- **Windows 设备名**：桌面端默认设备名取 `Platform.localHostname`（计算机名）；
  Android 保持「系统设备名 · 认证型号」
- **悬浮数字人操作栏加「立即播报」**，并加大按钮间隔（弧形半径系数 0.20 → 0.28）
- **话术输入框加拆句提示**：说明用 `。！？` 或换行分句，提词器的「上一步 / 下一步」
  才有逐句跳转的目标（整段不打标点只会算一句）
- **双栏液态玻璃视觉**：两栏顶部 / 底部统一玻璃材质与尺寸，标题统一 15 / w700，
  AppBar 与页面同底色，状态栏图标改深色

### 变更

- 「开场白音频」卡片：清除改为**文件名后的红色 ×**（不再占一整行文字按钮）
- 删除「数字人复位」（设置页按钮 + 提示条按钮 + `resetAvatarPosition()`）
- 「立即播报」的无音频提示只在**本机要播**时出现（桌面端 / 双角色）；只当拨号端不再被拦 ——
  音频在播放端那台，这边只发播报指令
- 悬浮数字人操作栏与本体更紧凑：`barGap` 8 → **-4**（月牙压住角色边缘，视觉上是「包住」
  而不是「并排」）、`barWidth` 84 → 70、点击区 46 → 42、角色盒最小宽 232 → 208
- Android 默认渲染引擎改为**原生**（`prompt_avatar_backend_v` 迁移老用户一次；
  之后手动切换会写入版本标记，不再被覆盖）
- 「使用要点」从「日志」页移到「连接」页最上方

### 修复

- **一次播报弹两条系统通知**：UDP 广播在多网卡机器（Wi-Fi + 有线 + 虚拟网卡）上会被收多次，
  同一条 `answered` 处理多遍 —— 语音有打断机制听不出来，通知会叠成两条。
  按「发送方 + 类型 + 时间戳」做指纹去重，通知层再加 2 秒兜底
- 接收开场白文本后界面输入框不刷新（`TextEditingController` 只在 `initState` 同步过一次）
- 白底 AppBar 上标题和按钮不可见（主题把 `foregroundColor` / `titleTextStyle` 都设成白色，
  原本是配蓝底用的）
- 手机状态栏文字看不清（AppBar 完全透明时图标沿用默认白色，压在同色浅底上）
- 各页标题与左栏不一致（`titleTextStyle` 是新建的 `TextStyle`，不继承 `ThemeData.fontFamily`，
  中文回退到 Roboto 的 fallback）
- Windows 字体不清晰（显式指定 UI 字体 + 提高文字对比度）
- ASR 导入失败时给出具体原因（并补判定单测）

### 工程

- **Flutter 3.47.7 → 3.47.8**（Dart 3.13.5 → 3.13.7），CI 三处 `flutter-version` 同步
- **Gradle 9.3.1 → 9.8.2**；`gradle-wrapper` 走华为云 `-all` 包
  （国内镜像只同步 `-all`，`-bin` 全部 404）；CI 会把腾讯 / 华为镜像换回官方源
- JDK 固定 **Temurin 21**（`flutter config --jdk-dir`），与 CI 一致
- `analysis_options.yaml` 排除 `plugins/**`：新分析器会扫到 `flutter_live2d` 的 example 工程，
  报 73 条与本项目无关的错误
- 依赖随 Dart 3.13.7 升级 11 个间接包（`code_assets` / `hooks` / `record_use` / `vector_math` 等）
- Windows 构建需要 `nuget.exe`：`audioplayers_windows` 的 CMake 用它还原 WIL 包，
  `find_program` 命中 PATH 就跳过 FetchContent 下载

## v1.2.7

### 新增

- **开场白支持麦克风录制**：卡片上「用麦克风录制」→ 弹窗里「开始录音」（显示计时，`停止并保存`），
  录完自动设为播报音频。录 **16kHz 单声道 wav**（播放和离线识别都能直接读），
  落盘复用「导入音频」那条链路（`TtsSynthesizer.openingAudioFile()`），旧的被覆盖
- **端侧 TTS 支持多种模型架构**（`TtsArch`）：不再写死 VITS，按模型目录里的**文件特征**判定 ——
  有 `vocoder.onnx` → Matcha、有 `voices.bin` → Kokoro、其余 → VITS。
  于是 **Kokoro**（中/英/日/法/西等 8 种语言，音质明显更好）、**Matcha**（中英混读）都能直接导入
- **ASR 也做架构自适应**（`AsrArch`）：原来只判断目录名含 `sense`、其他一律按 paraformer，
  导致 zipformer（transducer）和 whisper 的模型导入了也用不起来。现在按文件特征识别
  **transducer**（encoder + decoder + joiner）/ **whisper** / **senseVoice** / **paraformer** 四种
- **TTS / ASR 可下载模型清单**：App 内「模型下载」「下载模型」入口改成弹窗列表，
  点条目**直接下载模型包**（`.tar.bz2` 直链），底部保留「查看全部模型」；README 里也有完整表格
- **两端都支持「模型大小」调节**：以前这个滑杆只对 WebView 生效，现在原生后端也接了
  （Android 走 `__zoom__` 特殊参数、Windows 走插件 channel），模型加载完成后补发
- **Windows 原生渲染支持多实例**：分栏和全屏页各用独立实例（自己的渲染线程 + GL 上下文 + 纹理），
  一方 dispose 不再销毁另一方
- **桌面端分栏改为左右各占一半**：原来左栏是窗口宽度的 2/5 并 clamp 到 260~640px，
  窗口变宽时左侧显得偏窄；现在两边都用 `Expanded` 均分

### 修复

- **Windows 分栏切换渲染后端时报错/崩溃**：三处「释放不彻底就建新实例」——
  WebView2 的 dispose 用 `unawaited`（原生控件 + 独立 GPU 进程还在释放中就去建 GL 上下文）、
  插件 controller 的 dispose 同样是 `unawaited` 且释放后仍会调 channel、
  `loadModel` 存在两条并发路径
- **Windows 原生后端多次切换后 `create` 报 `PlatformException`**：纹理释放是 use-after-free
  （`UnregisterTexture(id, nullptr)` 之后立刻 reset）、renderer 插件级复用且 `Start` 失败不回滚
  （残留「存在但没跑」的实例 → 越切越坏）、`Start` 失败时纹理泄漏；
  另外新增 `WaitReady`，GL 上下文建不起来时**明确报错**而不是静默空白
- **Windows 窗口放大卡死闪退**：`resize` 会重新分配帧缓冲，而引擎取帧拿到的是内部缓冲的**裸指针**，
  重新分配后就是 use-after-free；改成持锁拷贝到自己的暂存区
- **换模型后原生渲染尺寸不对（mao 小几倍）**：本体边界**没绑定模型** —— 它是相对**该模型的 canvas**
  算的，不同模型 canvas 尺寸差很多；现在边界记在模型名下，换模型即失效并退回 canvas 适配。
  同时两端原生适配不再用 drawable 顶点外框（含背景/遮罩，量不准）
- **演示模式与左栏数字人冲突**：`suppressAvatar` 只有浮动数字人在检查，左栏漏了 →
  两个实例并存互相顶掉（表现为左栏变窄 / 空白 / 消失）
- **原生 `create` 返回空时不再静默**：以前仍然置 `_created = true`，于是数字人区域一直纯白、
  既没画面也没提示；现在会明确报错
- **连点「切换模型」叠出多个弹窗**：`ModelPickerSheet` 加静态守卫（所有入口共用一处），
  `AppToast` 也加了去重（新 toast 顶掉旧的）

### 变更

- **Windows 默认渲染后端改为「原生」**：WebView2 会常驻 `msedgewebview2.exe`
  （浏览器进程 + GPU 进程 + 渲染进程），内存占用明显高于原生；原生是外部纹理，同进程合成
- **Windows 上不再提供「演示模式」入口**：全屏页要再创建一个数字人实例，和左栏并存时
  两者互相影响（实测演示页一直纯白）；与其留一个「点了就空白」的入口，直接隐藏。其他平台保留
- **WebView 页面渲染限制 30fps**：PIXI 默认 60，数字人动作 30fps 够用，CPU/GPU 占用减半
- **Android `minSdk` 21 → 24**（Android 7.0）：麦克风录制用的 `record` 插件要求 24+
- **原生后端的「贴边缩成小人」仍未启用**：走 Cubism 官方的「按 canvas 适配 + 允许裁切」，
  贴边时裁剪露出中央那一段（模型可见、比例正确）。C++ 侧的 `__render_scale__` / `__fit_*`
  通道都保留着，理清缩放与居中的关系后可再打开

## v1.2.6

### 修复

- **「不复制」路线加兜底**：桌面端只有在**确认 app 自带资源真的可用**
  （`index.html` 存在且至少有一个 `.model3.json`）时才省掉复制；否则**自动退化回复制**。
  宁可多占 20MB，也不能让用户加载不到模型 —— 上一版就是漏了 Windows 原生后端这条
  消费路径才出问题，这类「发行包布局一变就会读不到」的风险必须有兜底

## v1.2.5

### 修复

- **Windows 加载不到默认模型（v1.2.4 引入的回归）**：v1.2.4 让桌面端不再复制内置资源，
  改为直接读 app 自带的 `flutter_assets`；当时只给 **HTTP 服务**和**模型列表**加了回退，
  **漏了 Windows 原生渲染后端** —— 它不走 HTTP，而是把模型目录路径直接交给插件按文件加载
  （贴图 / moc3 都是插件自己读）。内置模型已从 userdata 移除，于是原生后端找不到文件。
  新增 `Live2dService.resolveModelDir()` 统一解析（**先 userdata，再 app 自带资源**），
  让原生后端与 HTTP 服务走同一套规则

## v1.2.4

### 新增

- **Windows 发行包打包脚本 `tool/make_windows_release.ps1`**：一条命令产出
  `call-assistant-<版本>-windows-x64.zip`，解压后**只有一层**
  （`call-assistant-windows-x64\call_assistant.exe`）。
  Flutter 产物在 `build\windows\x64\runner\Release\` 下，直接压缩那一层会把 exe 和十几个 dll
  平铺在 zip 根目录（解压后文件散一地），手动打包又容易多套几层目录；
  脚本统一先把内容搬进 `staging\call-assistant-windows-x64\` 再压缩。
  zip **内**的目录名固定不带版本，版本号只出现在 zip 文件名上 —— 用户解压后得到一个稳定名字

### 优化

- **桌面端内置资源不再重复占用约 20MB**：`assets/live2d/`（7 个内置模型，约 20MB）在
  Android 上必须释放成文件（apk 里的 asset 没有文件路径）；但**桌面端 asset 本来就是实体文件**
  （Windows / Linux 在可执行文件旁的 `data/flutter_assets/`，macOS 在
  `App.framework/.../Resources/flutter_assets/`），现在直接按路径读取，不再复制一份到 userdata。
  userdata 下的 `live2d\` 只留用户导入的模型（`models\`）；旧版本已经复制过的那份
  **首次启动自动回收**（`_removeCopiedBuiltInAssets`）
- **发行包体积从约 120MB 降到 37MB**：打包时排除运行时生成的 `userdata\`
  （实测 82MB，含用户数据、导入的模型和日志）—— 打进发行包既占体积又可能夹带私人数据
- **压缩优先用 7z**：资源里模型文件名带中文，`Compress-Archive` 在某些环境下会乱码；
  没有 7z 时自动退回 `Compress-Archive`

### 变更

- **CI 与本地打包统一**：GitHub Actions 的 `release-windows` 改成调用同一个
  `tool/make_windows_release.ps1`（多传一个 `-OutDir build` 以匹配上传路径），
  不再自己拼 7z 命令 —— 保证 CI 产物和本地打包的目录结构完全一致

## v1.2.3

### 新增

- **Windows 数字人原生渲染后端**：自研仓内插件 `plugins/flutter_live2d_windows`（路径依赖），
  独立 GL 线程（WGL 3.3 + GLEW）+ Cubism Native 离屏渲染 + 外部像素纹理接入 Flutter 合成
  （Windows 不支持平台视图，纹理路线绕开）；复用已修复的 `ApplyViewportFit` 整视口居中 contain。
  设置页/悬浮操作栏的引擎切换在桌面端开放原生选项；渲染循环 30fps + 窗口隐藏/最小化自动停帧
- **应用数据目录统一（`AppPaths`）**：Windows 优先用 **exe 同级 `userdata\`**（绿色便携，不可写时
  自动回退 `%APPDATA%\com.callassistant\call_assistant`），Android 用应用外部 files 目录；
  子目录固定为 `live2d\`（运行时+模型，导入模型在其 `models\`）、`audio\`（开场白）、
  `sherpa\tts|asr\`（离线模型）。旧版本散落在 support/documents 目录的数据启动时**自动迁移**
  （跨卷重命名失败时降级为复制）， prefs 里失效的音频绝对路径自动回退到新固定位置

## v1.2.2

### 新增

- **悬浮操作栏可直接切换模型 / 渲染引擎**：展开数字人后，左侧月牙操作栏新增「切换模型」
  （复用模型选择弹窗，含内置与导入模型）与「切换渲染引擎」（WebView ↔ 原生，图标随当前后端变化；
  平台不支持时提示不切换），无需进设置页

### 修复

- **原生渲染后端（Android）数字人显示不完整 / 贴边腿部被切 / 左右不对称**：`ApplyViewportFit` 之前按 canvas 做 cover（填满视口），
  竖容器下会裁掉角色的头/脚；而贴边收起旧方案靠「把模型缩到窄条 + 贴角 + Flutter 裁角」，
  依赖平台视图出屏溢出的裁剪映射，在 Android 混合合成下**左右贴边不对称、且角色贴到出屏交界线会被裁脚**。
  改为**动态宽高**：贴边时直接把平台视图 resize 到窄条尺寸（widget 树类型保持一致，只 resize 不 remount），
  原生/WebView 均对**整个视口做居中 contain**（按角色本体 drawable 顶点并集，margin 0.92）——
  不再裁角、不依赖出屏溢出，**左右贴边天然对称且身体完整**；不再依赖 WebView 量到的 `__fit_*__`，纯原生后端也能正确适配
- **原生渲染一系列配套问题**：人物纵向拉长（宽度只到 WebView 一半）、比例被压扁、位置/缩放每帧累积、
  贴边只剩下半部分、嘴型完全不动（参数每帧被 `LoadParameters` 重置）、关闭再打开模型加载不回来等均已修复；
  并按模型适配嘴型参数（mao / wanko 等无标准嘴型参数的模型不误驱动）
- **贴边后模型显示不完整、无法点击恢复、话术框被裁**：贴边露出缩小版全身，改为点击本体恢复展开（去掉多余展开按钮）

### 优化

- **拖动数字人不灵敏、易穿透**：本体拖动用的是 `HitTestBehavior.translucent`，会与下层页面的滚动
  在手势竞技场里相争、页面常赢 → 拖动时页面跟着滚、角色不动。改为在角色上叠一层
  `opaque` 拖动热区（赢竞技场、跟手），并把热区宽度收窄到角色本体（两侧透明留白仍可穿透点击）

## v1.2.1

### 新增

- **数字人渲染引擎可切换（WebView / 原生）**：新增基于 Cubism Native SDK + OpenGL ES 的原生后端（`flutter_live2d` 插件 + 本地补丁），默认仍为 WebView；当前平台不支持的后端（如 Windows 上的原生）在设置里直接置灰
- **模型大小可调**：设置页「模型大小」滑杆（0.8~1.8x），并按模型真实宽高比定容器宽度，模型贴着自身轮廓成框

### 修复

- 修复 flutter_live2d 原生渲染空白的两个上游缺陷，原生后端可用
- 放大数字人不再挡脸（超出部分从脚部裁）、关闭再打开模型不再加载不回来、原生后端默认不裁切
- 手机端悬浮数字人排版收紧，修复原生渲染裁成半身

### 优化

- 悬浮数字人改为左侧月亮型弧形操作栏 + 本体可拖动 + 话术框液态玻璃；凹向数字人、关闭按钮红色、话术框与角色对齐

## v1.2.0

### 新增

- **PC 端（Windows）支持**：定位为播放端，数字人改用 `webview_flutter_windows` 独立组件正常渲染；桌面端采用左右分栏布局（左侧数字人 / 右侧主界面）替换浮窗方案
- **开场白音频转文本**：端侧离线语音识别，支持全格式音频
- 名单：双列多行卡片、导出 xlsx、清空所有拨打情况、「拨打情况」列与标记、示例名单含运营商客服号、导入支持 csv / 文件夹
- 用户导入的模型可移除；模型文件夹导入按后缀识别

### 修复

- Windows 数字人背景透明（修复模型周围与贴边露出的灰白条）、界面两侧黑块、立即播报闪退、字体发虚
- 桌面端「切换模型」按钮无反应、左栏溢出、资源目录回退逻辑
- 文件夹导入在 Android 11+ 可用（自建 SAF 目录选择 + 所有文件访问权限）
- 非号码列被误识别为号码列；单列不展示序号列、清空弹窗按钮布局

### 优化

- 长按弹窗高度自适应、确认弹窗统一按钮样式、卡片等高对齐、拨号页卡片重排 + 底部悬浮玻璃按钮

## v1.1.0

双机联动播报 + Live2D 数字人提词。

### 新增

- **双机联动播报**：两台手机同 Wi-Fi，拨号端检测到接通后自动通知播放端朗读开场白
  - 播放端**手动发起连接**拨号端（`query → hello → connect → connected` 握手），日志只在连接/断开时记录
  - **单机自测**：一台手机就能验证整条链路（接通 → 广播 → 朗读 → 口型）
  - 角色开关默认关闭并**持久化**，下次启动按已保存配置初始化服务
  - **打断播报**：快捷条上的「停止」会停本机并广播 `stop` 指令让播放端一起停
- **Live2D 数字人**：浮动在所有页面之上，可拖动、贴边收起（微信通话「最小化」样式）
  - 状态可视化：`待拨号 / 等待接通 / 播报中 / 异常`
  - **提词气泡**：客户名、单位备注、上次拨打时间、按句拆分的话术步骤
  - 说话口型与语音音量严格同步（振幅包络驱动 `ParamMouthOpenY`）
  - 内置 8 个 Live2D 官方样例模型，可切换/导入自备模型
  - 全屏**演示模式**：大尺寸数字人 + 逐句字幕 + 进度条，适合录屏
- **前台保活服务**：拨号端开启时保持进程存活，无障碍授权不会再莫名掉
- **液态玻璃风格**：联动页底部悬浮玻璃导航条、首页悬浮玻璃主按钮
- **居中主题色提示**：替代底部 SnackBar，错误用红色系

### 修复

- 拨号页**不再误判接通**（拨号界面的时钟、以及呼叫中就存在的挂断按钮都不再被当作接通依据）
- 浮窗**点击穿透**：数字人盖在号码上也能正常点号码拨号
- 浮窗文字不再显示成 Flutter fallback 的红字黄下划线
- 演示页不再出现两个数字人重叠

### 其它

- 名单列表**紧凑模式**：行高 120 → 60，一屏可见行数翻倍，可切换详细模式
- 联动页改为「常驻快捷条 + 4 标签页」，核心操作一屏可达
- 端侧语音合成模型下载链接可点击跳转

### 已知限制

- Live2D 样例模型仅限测试/非商业用途，商用请替换自有授权模型
- 数字人只在本机屏幕可见，对方在通话里看不到画面
- Cubism 3 格式的模型（如官方 Ren）无法加载：内置运行时是 Cubism 5 Core，只支持 moc3 v5 及以下
- MIUI/HyperOS 上「强制停止」应用仍会移除无障碍授权（需重新开启）
- 个别 ROM 的系统 TTS 不对第三方开放，建议用开场白音频或端侧合成

---

## v1.0.0

首个正式版：Excel 名单导入、话术模板、端侧 TTS 合成、一键拨号与通话记录。
