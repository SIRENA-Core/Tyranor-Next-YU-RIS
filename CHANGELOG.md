# 变更记录

格式参照 Keep a Changelog；版本号与发布标签 `yuris-host-<version>` 对应。

## [0.2.5] - 2026-12-17

### Changed

- 内核升级到 **yuris-kernel v0.6.2**（commit `28eb8a3`）：修复 5xx 商业族存档缩略图块布局统一为 V555、历史屏幕复制的存档缩略图改用命令时刻冻结快照；修正 5xx 立绘 COPY2 源矩形与透明遮罩 ONMOUSE 命中。
- `source-lock` 同步 v0.6.2 的 commit 与 so 资产 sha256 / 大小。
- 宿主 versionCode 升至 18。
- 协议键未变；主 App 无需更新。

## [0.2.4] - 2026-12-16

### Changed

- 内核升级到 **yuris-kernel v0.6.1**（最终提交 `6771bf4`）：接入 E-mote 运行时与音频低延迟优化，Android 宿主 so 恢复自带全部依赖；Serica 静态链入 `libyu_host_android.so`，不再需要单独打包 `libserica.so`。
- 同步 v0.6.1 壳交互：新增右上角悬浮控制条（边缘滑出、自动收起、系统手势排除）与局内 INFO 开关；左下角版本角标沿用 `YU-RIS <模块版本>` / `engine <YU-RIS 版本>` 英文两行文案并降低透明度。
- `source-lock` 同步重推资产的 commit、sha256 与大小；取库脚本会清理旧版遗留的 `libserica.so` 并校验依赖。
- 宿主 versionCode 升至 17。

## [0.2.3] - 2026-12-15

### Added

- 宿主内置默认字体 **霞鹜文楷等宽 Lite Regular**（SIL OFL 1.1，`assets/fonts/` 随包附 `OFL.txt`）：主 App 未传入 `font_file` 且 `use_bundled_font`（默认 `true`）开启时，解到宿主私有目录后交给内核。
- 新增 `use_bundled_font` 协议开关（默认开）；用户传入字体始终优先。
- 宿主 versionCode 升至 16。

## [0.2.2] - 2026-12-13

### Changed

- 内核仍为 **yuris-kernel v0.6.0**，重建 tag 移至新提交 `df9d702a`：收紧移动端 limits，GLES 文本改用像素探针兜底，Android 自动 GPU 后端改回 **GLES 优先**。
- `source-lock` 同步新 commit 与重推资产的 sha256 / 大小。
- 宿主 versionCode 升至 15。
- 协议键未变；主 App 无需更新。

## [0.2.1] - 2026-12-12

### Changed

- 内核升级到 **yuris-kernel v0.6.0**（commit `44a0f45`）：Meta18 索引条目后的 4×entryCount 遗留块兼容、0x4d 窗口宽松模式补读、SJISCODE 官方构建指纹修复 Big5 占位点、跨层文字快照与隐藏缓冲层文字修复、旧 yscfg 的 V500 布局裁决、translate.json v2 等。
- `source-lock` 同步 v0.6.0 的 commit 与 so 资产 sha256 / 大小。
- 宿主 versionCode 升至 14。
- 协议键未变；主 App 无需更新。

## [0.2.0] - 2026-12-11

### Added

- 转发 Tyranor-Next 下发的 `compat_mode`（auto / strict / loose）与 `font_lock`（强制字体）到内核；旧宿主忽略这两个键，主 App 同步把最低宿主版本抬到 13。
- 宿主 versionCode 升至 13。

## [0.1.9] - 2026-12-07

### Changed

- 内核仍为 **yuris-kernel v0.5.9**，发布 tag 再次移至新提交 `8b48cf11`（含字体导入与诊断提交）：Android 自动 GPU 后端改为 **Vulkan 优先**，规避 GLES 文本管线失败；补全字体文件加载 / 选择结果日志（`yu-font`）。
- **壳侧跟随内核新字体方案**：启动时把 Tyranor-Next 下发的字体复制进宿主私有目录 `filesDir/fonts/`，内核只读沙盒内稳定副本（sfnt/TTC 头校验、64 MB 上限、临时文件原子改名、同名同内容复用；同名不同内容加 `-<sha256前8>` 后缀）。复制失败回落源路径并记录日志，内核仍会显式报「字体读取失败」，不静默换字体。
- `source-lock` 同步新 commit 与重推资产的 sha256 / 大小。
- 宿主 versionCode 升至 12。
- 主 App 无需更新：协议键未变（`font_file` 语义不变，仅路径指向宿主私有副本）。

## [0.1.8] - 2026-12-07

### Changed

- 内核仍为 **yuris-kernel v0.5.9**，发布 tag 再次移至新提交 `b7bbc18`：支持 UniversalInjectorFramework 数据层，非 CP932 补丁自动缺字回退；`source-lock` 同步新 commit 与重推资产的 sha256 / 大小。
- 宿主 versionCode 升至 11。
- 无壳侧改动：`YurisSettings` 与 JNI 契约保持原样；主 App 无需更新。

## [0.1.7] - 2026-12-06

### Changed

- 内核仍为 **yuris-kernel v0.5.9**，发布 tag 再次移至修复提交 `8211bb6`：兼容 zlib 头加裸 deflate 无 Adler 尾的 v500 包；`source-lock` 同步新 commit 与重推资产的 sha256 / 大小。
- 宿主 versionCode 升至 10。
- 无壳侧改动：`YurisSettings` 与 JNI 契约保持原样；主 App 无需更新。

## [0.1.6] - 2026-12-06

### Changed

- 内核仍为 **yuris-kernel v0.5.9**，发布 tag 已移至修复提交 `3b0fe74`：零条目 YPF 按合法空挂载，不再拒绝 `pac/config.ypf`；`source-lock` 同步新 commit 与重推资产的 sha256 / 大小。
- 宿主 versionCode 升至 9。
- 无壳侧改动：`YurisSettings` 与 JNI 契约保持原样；主 App 无需更新。

## [0.1.5] - 2026-12-05

### Changed

- 引擎内核升至 **yuris-kernel v0.5.9**（commit `da50d48`）：官方 0.474 HD 构建的 MATH3D 位置缩放（1.28 = 1024/800）改为按官方 exe 构建指纹自动识别——未下发 `math3d_scale` 时命中指纹即自动生效，其它构建维持 1.0，同一构建族免配置；新增跨平台 `math3d_scale` 参数（「3D 缩放系数」，可显式覆盖）；修复 GO 跳转后 IF/LOOP 块深度未按引擎语义重置。
- 新增的 `math3d_scale` 宿主壳本轮未透传，按内核自动识别生效；主 App 侧 UI 计划 0.6.0 统一接入。
- 宿主 versionCode 升至 8。
- 无壳侧改动：`YurisSettings` 与 JNI 契约保持原样；主 App 无需更新（协议最低要求维持 v0.5.5）。

## [0.1.4] - 2026-12-02

### Changed

- 引擎内核升至 **yuris-kernel v0.5.8**（commit `45d73f4`，含 v0.5.7 全部改动）：修复 OP 音画同步与片头音频延迟（影片解复用与解码改按流队列，音频喂包按自身水位独立）、修复 ASF 播放与 OP 爆音卡顿；VFS 目录枚举改底层优先合并，修复读档 FILENO 指向别的剧本；影片音频环扩到 10.9 秒容纳启动突发。
- 数据兼容模式缺省生效（内核 `compat_mode` 缺省 `auto`）：先严格校验启动、失败自动宽松重试，未重算索引哈希的第三方补丁包不再启动失败。
- 内核新增「数据兼容模式」（`compat_mode`：auto | strict | loose）与「强制字体」开关（`font_lock`，缺省开）：本轮宿主壳未透传，均按内核缺省生效；主 App 侧 UI 下个版本统一接入。
- 宿主 versionCode 升至 7。
- 无壳侧改动：`YurisSettings` 与 JNI 契约保持原样；主 App 无需更新（协议最低要求维持 v0.5.5）。

## [0.1.3] - 2026-11-30

### Changed

- 翻译导出失败改回传类型化错误码（`no_game_dir` / `engine` / `internal`），与主 App 侧的错误码映射对齐；内核或底层原始错误详情改经新增的 `EXTRA_EXPORT_DETAIL` 回传，仅供日志、不再直接展示给用户。
- 删除两端都没实现的 `EXTRA_GAME_KEY` 死声明，契约文档与术语表同步。
- 内核 tag 维持 **yuris-kernel v0.5.6**，但发布资产已随内核侧问题修复重推（`source-lock` 同步新哈希与 commit `70adf3a`）；宿主 versionCode 升至 6。

## [0.1.2] - 2026-11-29

### Changed

- 引擎内核升至 **yuris-kernel v0.5.6**（commit `c38e6f8`）：修复开启「调试日志」后日志文件仍只记 warn（`log_level` 现在真正决定文件门槛，`quiet` 只压 logcat）；日志文件打不开时降级继续启动而不是拒绝启动；补齐影片音轨选轨与静音判定的自证日志，修复影片音频音量与采样率对照；修复 SAVE 写盘后块快照未释放、包内路径逐字节归一、目录枚举顺序导致的读档 FILENO 指向另一剧本。
- 宿主 versionCode 升至 5。
- 无壳侧改动：0.5.6 未新增或改名 `RunConfig` 键，`YurisSettings` 与 JNI 契约保持原样。

## [0.1.1] - 2026-11-29

### Changed

- 引擎内核升至 **yuris-kernel v0.5.5**（commit `c7a8114`）：Android 外置播放接入 FFmpeg 软解（WMV/VC-1、AVI、FLV、MPEG-PS/TS 等系统不支持的格式），补齐桌面与安卓影片音频；新增 0.263/0.289/0.290 商业样本启动、存档交换与缩略图；修复读档缩略图拉伸与存档路径校验。
- `movie_backend` 选项改为 `auto` / `media` / `ffmpeg` / `builtin`：`media` 只走系统媒体硬解，`ffmpeg` 强制内置 FFmpeg 软解，二者在宿主 JSON 层映射为引擎 `external` 路由；旧的 `external` 归一为 `auto`。
- 宿主 versionCode 升至 4。

## [0.1.0] - 2026-11-27

### Changed

- 引擎内核升至 **yuris-kernel v0.5.4**（commit `5baf606`）：字形链逐字降级修复、图像加工写回后的文本合成缓存失效修复。
- 游戏页改为直接复用 yuris-kernel 第三方模块的 `MainActivity` / `DialogPresenter` / `I18n`：触屏、鼠标模式切换（虚拟光标）、HUD、版本角标、DIALOG 与启动进度随之上齐；版本角标显示宿主版本 + 内核版本。移除简化的 `YurisGameActivity` / `YurisDialogPresenter`。
- 帧率上限改为 30–120；FPS 与引擎版本浮层默认开启。
- 字体改为文件选择；翻译改为按单游戏管理：单游戏设置可导出 `translate.json` 模板、导入翻译文件并开启翻译，不再作为全局项。
- 设置页移除底部说明文本。
- 应用名去掉分隔点，版本号统一为 0.1.0；启动图标改为自适应图标（背景铺满、前景居中，含 Android 13 monochrome 主题图标与 mdpi–xxxhdpi 常规 / 圆形回退）。

### Fixed

- `save_codec=auto` 不再下发给内核（内核只接受 `zlib|snappy`，`auto` 的语义是省略该键）。

### Added

- 仓库骨架：Gradle 8.14.3 / AGP 8.13.0 / Kotlin 2.3.20，`compileSdk 36`、`minSdk 24`。
- Tyranor-Next 启动契约：`com.tyranor.next.yuris` / `...action.RUN`，`GAME_DIR`、`TITLE`、`GAME_KEY`、`SETTINGS`。
- `YurisLaunchActivity`：协议校验、`MANAGE_EXTERNAL_STORAGE` 与旧存储模型权限流、目录校验；新增 `ACTION_EXPORT_TRANSLATION`，后台调用 `NativeHost.nativeExportText` 导出 `translate.json` 并回传路径。
- `YurisSettings`：扁平 JSON 白名单解析与 `nativeInitJson` 配置拼装。
- `org.yuris.kernel.NativeHost`：按 so 固定符号名的最小 JNI 声明。
- 文档：引擎范围、接入契约、构建与验收；锁定 yuris-kernel 产物。
- CI：`build.yml` 编译 debug（自动取固定版本 so）；`release.yml` 在 `yuris-host-*` 标签或手动触发时正式签名打包、校验 APK 并发布固定资产名 `Tyranor-Next-YU-RIS.apk`。
