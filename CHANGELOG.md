# 变更记录

格式参照 Keep a Changelog；版本号与发布标签 `yuris-host-<version>` 对应。

## [0.1.0] - 2026-11-27

### Changed

- 引擎内核升至 **yuris-kernel v0.5.3**（commit `9d90954`）：文本编码路线新增 CP949 / CP1252 / UTF-8。
- 游戏页改为直接复用 yuris-kernel 第三方模块的 `MainActivity` / `DialogPresenter` / `I18n`：触屏、鼠标模式切换（虚拟光标）、HUD、版本角标、DIALOG 与启动进度随之上齐；版本角标显示宿主版本 + 内核版本。移除简化的 `YurisGameActivity` / `YurisDialogPresenter`。
- 帧率上限改为 30–120；FPS 与引擎版本浮层默认开启。
- 字体与翻译文件改为文件选择；运行时翻译开启后才显示「翻译文件」参数。
- 设置页移除底部说明文本。
- 应用名去掉分隔点，版本号统一为 0.1.0；启动图标改为自适应图标（背景铺满、前景居中，含 Android 13 monochrome 主题图标与 mdpi–xxxhdpi 常规 / 圆形回退）。

### Fixed

- `save_codec=auto` 不再下发给内核（内核只接受 `zlib|snappy`，`auto` 的语义是省略该键）。

### Added

- 仓库骨架：Gradle 8.14.3 / AGP 8.13.0 / Kotlin 2.3.20，`compileSdk 36`、`minSdk 24`。
- Tyranor-Next 启动契约：`com.tyranor.next.yuris` / `...action.RUN`，`GAME_DIR`、`TITLE`、`GAME_KEY`、`SETTINGS`。
- `YurisLaunchActivity`：协议校验、`MANAGE_EXTERNAL_STORAGE` 与旧存储模型权限流、目录校验。
- `YurisSettings`：扁平 JSON 白名单解析与 `nativeInitJson` 配置拼装。
- `org.yuris.kernel.NativeHost`：按 so 固定符号名的最小 JNI 声明。
- 文档：引擎范围、接入契约、构建与验收；锁定 yuris-kernel 产物。
- CI：`build.yml` 编译 debug（自动取固定版本 so）；`release.yml` 在 `yuris-host-*` 标签或手动触发时正式签名打包、校验 APK 并发布固定资产名 `Tyranor-Next-YU-RIS.apk`。
