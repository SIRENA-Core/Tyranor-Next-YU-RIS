# Tyranor Next YU-RIS

Tyranor-Next 的 **YU-RIS（ユーリス）** 外置宿主 APK。独立安装，由 Tyranor-Next 通过显式 Intent 启动；引擎内核复用 [yuris-kernel](https://github.com/NotFaceGUI/yuris-kernel) 的 `libyu_host_android.so`，本仓库负责协议入口、存储权限、画面呈现、输入、DIALOG 与翻译模板导出。

| | |
| --- | --- |
| 引擎 | **YU-RIS**（ユーリス），开发商 [Firstia](https://yu-ris.net/) |
| 维护 | [SIRENA-Core](https://github.com/SIRENA-Core)（Tyranor-Next 外置模块） |
| 宿主包名 | `com.tyranor.next.yuris` |
| 入口 Action | `com.tyranor.next.yuris.action.RUN` |
| 内核 | [yuris-kernel](https://github.com/NotFaceGUI/yuris-kernel)（Rust，作者 NotFaceGUI），固定版本见 [`engine/source-lock.json`](engine/source-lock.json) |
| ABI | `arm64-v8a`（真机）、`x86_64`（模拟器） |
| 系统要求 | Android 7.0+（minSdk 24），目标 SDK 36 |
| 许可 | GPL-3.0-or-later（与内核一致） |
| 状态 | 宿主 APK：协议、权限、游戏页、软/硬上屏与 DIALOG 已落地并通过编译；内核已有真机证据，**宿主侧尚未接真机游戏样本验收** |

## 与 Tyranor-Next 的契约

宿主不注册桌面图标，只暴露一个 `exported` 入口；所有字段按不可信输入校验。

| 项 | 值 |
| --- | --- |
| 包名 / `applicationId` | `com.tyranor.next.yuris` |
| 入口 Activity | `com.tyranor.next.yuris.YurisLaunchActivity` |
| Action | `com.tyranor.next.yuris.action.RUN` |
| `EXTRA_GAME_DIR` | 游戏根目录绝对路径（必填） |
| `EXTRA_TITLE` | 游戏显示名（可选） |
| `EXTRA_SETTINGS` | 扁平 JSON 运行配置（可选） |

完整字段、设置键与主 App 侧接入清单见 [`docs/integration-contract.md`](docs/integration-contract.md)。

宿主内置默认字体 **霞鹜文楷等宽 Lite Regular**（`assets/fonts/LXGWWenKaiMonoLite-Regular.ttf`，SIL OFL 1.1，许可证见同目录 `OFL.txt`）；仅在主 App 未传 `font_file` 且 `use_bundled_font`（默认 `true`）开启时使用，用户字体优先。

## 支持的引擎范围

范围以 yuris-kernel 的可观测行为为准，本仓库不另立兼容口径。

| 系列 | 版本 | 状态 |
| --- | --- | --- |
| BETA 2 | 0.255（0.55） | 适配中：系统变量表已入册，YSTB V2 缺真实样本 |
| BETA 3 | 0.276–0.292 | 可用（内核 v0.5.5 起）：0.292 已有 91 命令 / 482 系统变量 |
| BETA 4 | **0.450–0.495（主线）** | 可用：0.450 / 0.460 / 0.470 / 0.480 / 0.490 抽样实机通过，0.481 / 0.486 / 0.494 / 0.495 实机验收 |
| 5xx | 0.500–0.555（官方商业分支） | 可用（内核 v0.5.5 起）：v500 封包可读，v554 / v555 七表与剧本链已实测 |

文件形态：

- 封包 `.ypf`（0.255–0.495：LenEncNot 索引、逐字节取反名、zlib 条目；0.495 名字键 `0xFF` + MurmurHash2 索引）；
- 商业 5xx `.ypf`（Meta22 布局、明文 zlib、xxh32 载荷校验）；
- 挂载 `pac/*.ypf` 与 `update1..9.ypf` 增量层，伪装成 `.ypf` 的 MPEG-PS 按魔数跳过；
- 表 / 脚本 `ysbin/ysc.ybn`、`ysl.ybn`、`ysv.ybn`、`yst_list.ybn`、`yse.ybn`、`yst.ybn`、`yscfg.ybn`；
- 文本编码路线（v0.5.3 起）：日文 CP932 / GBK / Big5 / CP949 / CP1252 / UTF-8 / SJIS 隧道；
- 散盘 `data/` 布局与根级 `ysbin/`、`cg/` 等工程形态。

细节与未实现项见 [`docs/engine-scope.md`](docs/engine-scope.md)。

## 仓库结构

```text
Tyranor-Next-YU-RIS/
├── app/                         宿主 APK（Kotlin；JNI 绑定用 Java）
│   └── src/main/java/
│       ├── com/tyranor/next/yuris/   入口、设置模型、内核游戏页（MainActivity/DialogPresenter/I18n）
│       └── org/yuris/kernel/         NativeHost（类名由 so 导出符号固定）
├── engine/source-lock.json      锁定的内核提交 / 发布产物
├── tools/fetch-engine.sh        从内核检出或发布包填充 jniLibs
├── docs/                        引擎范围、接入契约、构建与验收
├── AGENTS.md                    本仓库开发规范
└── CONTEXT.md                   领域术语
```

## 构建

前置：JDK 17、Android SDK 36、Gradle 8.14.3（wrapper 已带）。

```bash
# 1. 取引擎 so（二选一）
tools/fetch-engine.sh ../yuris-kernel          # 本地内核检出
tools/fetch-engine.sh --release v0.5.5         # 从内核 Release 下载

# 2. 编译
./gradlew :app:assembleDebug
```

产物：`app/build/outputs/apk/debug/app-debug.apk`。安装后用 adb 模拟 Tyranor 的启动：

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.tyranor.next.yuris/.YurisLaunchActivity \
  -a com.tyranor.next.yuris.action.RUN \
  --es com.tyranor.next.yuris.extra.GAME_DIR /sdcard/Games/<game> \
  --es com.tyranor.next.yuris.extra.TITLE <game>
```

首次启动按提示授予「所有文件访问」；内核按真实路径读写，无法消费 SAF URI。

## 开发状态与下一步

已落地：

- Intent 协议与参数校验、`MANAGE_EXTERNAL_STORAGE` / 旧存储模型权限流；
- `TextureView` 单一渲染线程、wgpu 零拷贝上屏、soft 后端 Bitmap 回退；
- letterbox 触摸映射、按下 / 抬起排队与抬手指后延迟清光标；
- 内核 DIALOG 快照呈现与回答（含输入框、默认按钮、取消语义）；
- 挂起 / 恢复、销毁请求与后台线程回收；
- 宿主 APK 图标（自适应图标：引擎图铺满背景、前景居中，含 monochrome 主题图标与全密度回退）；
- 游戏页直接复用 yuris-kernel 第三方模块（触屏、鼠标模式切换、HUD、DIALOG、启动进度）；
- 无界面 `translate.json` 导出入口，供主 App 的单游戏翻译使用；
- 主 App 侧 `YurisExternalEngineModule` 注册与引擎页入口；
- YU-RIS 全局设置页（16 项）与单游戏逐项覆盖；翻译按单游戏管理（导出 / 导入 / 开启）。

待办：

- 宿主真机样本验收（至少覆盖 BETA 4 主线各小版本与一个 5xx 样本）；
- 状态浮层（按需）。

## 归属与许可

- 宿主仓库：[`SIRENA-Core/Tyranor-Next-YU-RIS`](https://github.com/SIRENA-Core/Tyranor-Next-YU-RIS)，作为 Tyranor-Next 的外置模块维护。
- 内核：[`NotFaceGUI/yuris-kernel`](https://github.com/NotFaceGUI/yuris-kernel)，作者 NotFaceGUI；本仓库只消费其 `libyu_host_android.so` 等预编译运行库，不复制内核源码。
- 游戏页：`MainActivity` / `DialogPresenter` / `I18n` 与 `assets/i18n` 取自 yuris-kernel 的 Android 第三方模块。
- YU-RIS 引擎与名称归其开发商 **Firstia**；本项目与 Firstia 无隶属关系，仅用于运行用户自有的游戏数据。
- 本仓库与 `libyu_host_android.so` 均为 **GPL-3.0-or-later**。仓库不包含官方引擎代码、游戏数据或存档；引擎行为以官方引擎的可观测结果为唯一真值。第三方组件见 [`NOTICE.md`](NOTICE.md)。
