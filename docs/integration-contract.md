# 与 Tyranor-Next 的接入契约

> 两端各持一份常量：本仓库 [YurisHostContract.kt](../app/src/main/java/com/tyranor/next/yuris/YurisHostContract.kt)，
> Tyranor-Next 侧新增 `YurisHostContract`。值必须逐字相同；改动两端同步提交。

## 1. 启动链路

```text
Tyranor-Next 扫描到 YU-RIS 目录（EngineType.YURIS）
  → 用户点启动
  → 显式组件启动 com.tyranor.next.yuris/.YurisLaunchActivity
  → 宿主校验参数与存储权限
  → 宿主启动 MainActivity
  → nativeInitJson(data_root, save_root, …) → tick / 上屏 / 输入
  → 游戏结束或用户退出 → 宿主 finish() → 回到 Tyranor
```

翻译导出走同一入口的第二个动作（不启动游戏）：

```text
Tyranor-Next 选择保存位置
  → 显式组件启动 ACTION_EXPORT_TRANSLATION + GAME_DIR
  → 宿主在后台调用 nativeExportText(gameDir, <game>/tyranor/export, "translate-json", "auto", "")
  → setResult(RESULT_OK, EXTRA_EXPORT_PATH) / RESULT_CANCELED + EXTRA_EXPORT_ERROR
  → 主 App 把 translate.json 复制到用户选择的 SAF 位置
```

宿主不注册 `MAIN` / `LAUNCHER`，正常退出后任务栈里没有宿主入口页。

## 2. Intent 契约

| 项 | 值 |
| --- | --- |
| `applicationId` | `com.tyranor.next.yuris` |
| 入口 Activity | `com.tyranor.next.yuris.YurisLaunchActivity`（`exported=true`） |
| Action | `com.tyranor.next.yuris.action.RUN`（启动游戏）/ `...action.EXPORT_TRANSLATION`（导出翻译） |
| `com.tyranor.next.yuris.extra.GAME_DIR` | String，游戏根绝对路径，必填 |
| `com.tyranor.next.yuris.extra.TITLE` | String，显示名，可选 |
| `com.tyranor.next.yuris.extra.SETTINGS` | String，扁平 JSON，可选 |
| `com.tyranor.next.yuris.extra.EXPORT_PATH` | String，导出成功时回传的 `translate.json` 绝对路径；**协议约定其位于 `<GAME_DIR>/tyranor/export/` 内**，主 App 侧按此校验后才复制 |
| `com.tyranor.next.yuris.extra.EXPORT_ERROR` | String，导出失败时回传的错误摘要 |

校验规则：

- `GAME_DIR` 必须是绝对路径；不接受相对路径、`..`、SAF URI；
- 目录必须存在且可读；不存在时宿主提示并结束；
- `SETTINGS` 只解析白名单键，非法枚举回落默认值，未知键忽略；
- 宿主不接收存档路径、按键映射、画面参数；这些由 `SETTINGS` 或内核默认值决定。

## 3. `SETTINGS` 字段

字段名与宿主 `YurisSettings` 一致；多数键直接映射到 yuris-kernel 的 run-config。`font_file` 是宿主可读的共享存储原始路径，由宿主 `FontStore` 复制进私有目录后交给内核；`translate` 仅保留旧版兼容。

| 键 | 类型 / 可选值 | 默认 | 去向 |
| --- | --- | --- | --- |
| `fps` | int，30–120 | `60` | 内核 `fps` |
| `backend` | `wgpu` / `soft` | `wgpu` | 内核 `backend`；`soft` 时 GPU 接口不生效 |
| `gpu_backend` | `auto` / `gles` / `vulkan` | `auto` | 内核 `gpu_backend`（仅 `backend=wgpu`） |
| `movie_backend` | `auto` / `media` / `ffmpeg` / `builtin` | `auto` | 内核 `movie_backend`；`media` = 系统媒体硬解，`ffmpeg` = 内置 FFmpeg 软解，`builtin` = 内置 MPEG-1 |
| `save_codec` | `auto` / `zlib` / `snappy` | `auto` | 内核 `save_codec`；`auto` 时不下发该键 |
| `patch` | `auto` / `original` / `gbk` / `big5` / `cp949` / `cp1252` / `tunnel` / `utf8` | `auto` | 内核 `patch` |
| `font_file` | String，宿主可读的共享存储字体绝对路径 | 空 | 由 `FontStore` 复制进宿主私有目录后传给内核 `font_file`；空 = 不指定 |
| `compat_mode` | `auto` / `strict` / `loose` | `auto` | 内核 `compat_mode` |
| `font_lock` | bool | `true` | 内核 `font_lock`（所选字体覆盖存档/脚本字体） |
| `use_bundled_font` | bool | `true` | 宿主侧：`font_file` 为空且为 `true` 时使用内置字体（霞鹜文楷等宽 Lite Regular，从 assets 解到宿主私有目录）；`false` 时不下发字体 |
| `translate` | String，`translate.json` 的绝对路径（旧版兼容） | 空 | 内核 `translate`；当前主 App 不再下发 |
| `show_fps` | bool | `true` | 宿主浮层 |
| `show_version` | bool | `true` | 宿主浮层 |
| `bilinear_scale` | bool | `true` | 内核 `bilinear_scale` |
| `font_fallback` | bool | `false` | 内核 `font_fallback` |
| `prefetch` | bool | `false` | 内核 `prefetch` |
| `snapshot_defer` | bool | `false` | 内核 `snapshot_defer` |
| `debug_log` | bool | `false` | 内核 `log_file` + `log_level=verbose`（写入 `<GAME_DIR>/debug/yu-kernel.jsonl`） |
| `mouse_mode` | bool | `false` | 宿主侧：`true` 时保留光标，不在一帧后清到 `(-1,-1)` |
| `audio` | bool | `true` | 内核 `audio` |

未列出的键不下发。新增键时同步：本仓库 `YurisSettings`、Tyranor-Next 的设置模型与本表。

## 4. 存档

- 内核默认写 `<GAME_DIR>/save`；宿主显式传 `save_root = <GAME_DIR>/save`。
- Tyranor-Next 现有 `GameSaveManager` 已把 YU-RIS 的存档位置定义为 `<root>/save`（可纳入统一存档管理与 WebDAV 同步），两边一致。
- 宿主不接管、不备份内核私有数据；用户删除游戏目录会同时删除存档。

## 5. 版本与更新

| 项 | 值 |
| --- | --- |
| 宿主 `versionCode` | 13（0.2.0，转发 `compat_mode` / `font_lock`；内核仍为 v0.5.9） |
| 最低接受版本 | 主 App 同版同步把 `minimumVersionCode` 抬到 13：旧宿主虽然能启动，但会静默忽略这两个键 |
| 发布标签 | `yuris-host-<version>` |
| 资产名 | `Tyranor-Next-YU-RIS.apk`（固定地址） |
| 更新源 | `ExternalEngineReleaseSource("SIRENA-Core/Tyranor-Next-YU-RIS", "yuris-host-")` |

发布标签与 `engine/source-lock.json` 的内核版本必须同时递增；不得用旧宿主配新内核契约。

## 6. 主 App 侧接入（已实现）

Tyranor-Next 已接入原生宿主模块；本节记录接线点，便于后续维护与核对。

| 项 | 位置 |
| --- | --- |
| 引擎类型 | `core/engine/EngineType.kt` 的 `EngineType.YURIS("YU-RIS", "YR")` |
| 扫描 | `core/game/scan/EngineScanner.kt`（复用现有 YU-RIS 识别，75–96 置信度） |
| 模块 | `core/engine/external/YurisExternalEngineModule.kt`（协议键 `YurisHostContract`） |
| 注册 | `ExternalEngineModuleRegistry.modules` |
| 启动 | `EngineLauncher` 在 Winlator 分流前跳过“已有外置模块”的引擎；YURIS 走外置模块，CatSystem2 / PC 仍走 Winlator |
| 全局设置 | `EngineSettingsKind.YURIS` → `ui/settings/YurisSettingsScreen.kt` |
| 设置模型 | `EngineSettingsStore.Yuris`（18 项，`yuris_*` 键） |
| 单游戏覆盖 | `PerGameSettingsStore.F_YURIS_*` + `EffectiveEngineSettings.mergeYuris`；翻译的开关与文件只在单游戏覆盖中维护 |
| 翻译导出 | `ui/settings/PerGameSettingsScreen.kt` → `YurisTranslationFiles.exportIntent` → 宿主 `ACTION_EXPORT_TRANSLATION` |
| 存档 | `<root>/save`（`GameSaveManager` 既有逻辑不变） |

维护约定：

1. 协议键只改 `YurisHostContract`，两端同步提交；不要散落 package/action/extra 字符串。
2. 新增设置键时同步：宿主 `YurisSettings`、主 App `EngineSettingsStore.Yuris` / `PerGameSettingsStore.F_YURIS_*` / `GameOverridePartitions` / 三语文案 / 本表。
3. 启动路由若未来增加“Winlator 回退”或每游戏选择，必须在 `EngineLauncher` 显式表达；当前行为是宿主优先，未安装或版本过低时提示安装/更新，不静默回退。
4. 文案：`external_yuris_module_name` 与 `engine_settings_yuris_*` 已在中 / 日 / 英三份 `strings.xml` 同步。
5. 扫描：复用现有 YU-RIS 识别，不新增特征；模块只负责启动与设置。

## 7. 与通用运行时模块的关系

yuris-kernel 仓库自带 `YURIS_APK_CHANNEL=tyranor-module` 构建渠道，产出 `com.tyranor.runtime.yuris.kernel` 的**第三方运行时模块**（`com.tyranor.runtime.*` 前缀，主 App 自动发现、默认关闭、扫描后显示 `Plugin`）。

两种形态并存：

| | 通用运行时模块 | 本仓库（原生外置宿主） |
| --- | --- | --- |
| 发现方式 | `com.tyranor.runtime.*` 前缀 + `LAUNCH` action | 主 App 注册的 `ExternalEngineModule` |
| 引擎显示 | `Plugin` | `YU-RIS` |
| 扫描 | 模块 `tyranor_runtime.json` 声明 | 复用主 App 的 YU-RIS 识别 |
| 设置 | 模块声明，主 App 通用渲染 | 主 App 引擎设置页 |
| 升级 | 模块自行发版 | `ExternalEngineUpdateChecker` |
| 适用 | 快速验证 / 不接入主 App | 正式发行 |

两者可以同时安装，但同一游戏只会绑定其中一个模块；切换形态需要重新扫描，不会自动迁移。

## 8. 手动联调

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.tyranor.next.yuris/.YurisLaunchActivity \
  -a com.tyranor.next.yuris.action.RUN \
  --es com.tyranor.next.yuris.extra.GAME_DIR /sdcard/Games/<game> \
  --es com.tyranor.next.yuris.extra.TITLE '<game>' \
  --es com.tyranor.next.yuris.extra.SETTINGS '{"fps":60,"backend":"wgpu"}'
```

验收时同时看：

- 宿主是否正确请求「所有文件访问」并在授权后继续；
- 首帧是否出现、触摸点击是否落在按钮上、抬手指后光标是否清掉；
- 退出游戏是否回到 Tyranor，任务栈是否残留宿主入口页；
- 切后台再回来是否重新初始化会话（不应重启游戏）。
