# Repository Guidelines

本文件是 `Tyranor-Next-YU-RIS` 的开发规范。开始改动前先读 [README.md](README.md)、[CONTEXT.md](CONTEXT.md) 与 [docs/](docs/)。

## 边界与事实源

- **归属**：宿主仓库是 [`SIRENA-Core/Tyranor-Next-YU-RIS`](https://github.com/SIRENA-Core/Tyranor-Next-YU-RIS)，由 SIRENA-Core 维护；内核 [yuris-kernel](https://github.com/NotFaceGUI/yuris-kernel) 的作者是 NotFaceGUI；YU-RIS 引擎与名称归 Firstia，本项目与 Firstia 无隶属关系。
- **本仓库只做宿主**：Intent 协议、存储权限、上屏、输入、DIALOG、翻译模板导出、生命周期。引擎语义（版本、封包、脚本、渲染、存档格式）全部在 [yuris-kernel](https://github.com/NotFaceGUI/yuris-kernel)，这里不复制、不重写、不另立兼容口径。
- **内核产物锁定**：`engine/source-lock.json` 记录提交与发布产物；升级内核必须同时更新该文件、`tools/fetch-engine.sh` 的默认版本与 `docs/build.md` 的验收记录。
- **契约只定义一处**：包名、Action、extra 键集中在 `YurisHostContract.kt`；Tyranor-Next 侧持有一份同值常量，改动必须两边同步提交。
- **JNI 类名不可改**：`libyu_host_android.so` 导出 `Java_org_yuris_kernel_NativeHost_*`，所以绑定类固定为 `org.yuris.kernel.NativeHost`。不要把它挪进 `com.tyranor.next.yuris`，也不要给它加业务逻辑。
- **游戏页来源**：`MainActivity` / `DialogPresenter` / `I18n` 与 `assets/i18n`、弹窗图标取自 yuris-kernel 的第三方模块；升级内核时同步重拷，不要在本仓库另写一套游戏页。宿主只做协议参数映射与版本角标适配。
- **不硬编码游戏 / 版本常量**：命令序号、资源路径、分辨率、默认帧率、字体路径、编码等一律来自游戏工程数据或 Tyranor 下发配置；宿主只做字段白名单与透传。
- **不随仓库提交二进制**：`app/src/main/jniLibs/**/*.so` 由 `tools/fetch-engine.sh` 生成，不入库。

## 目录职责

```text
app/src/main/java/com/tyranor/next/yuris/   宿主：入口、设置、游戏页、DIALOG
app/src/main/java/org/yuris/kernel/         仅 JNI 声明（类名由 so 固定）
app/src/main/res/                           文案与主题（values / values-zh）
docs/                                       范围、契约、构建与验收
engine/                                     内核产物锁
tools/                                      取引擎 so
```

- 新增宿主能力放进 `com.tyranor.next.yuris`，不要往 `org.yuris.kernel` 里加逻辑。
- 页面 / 入口的新文案同步维护 `values/` 与 `values-zh/`；后续需要时再加 `values-ja/`、`values-en/`。
- 文档中的引擎名称统一写 **YU-RIS**（全大写），不要写 `YuRis` / `Yuris` / `Yu-ris`。

## 编码与命名

- 文件 UTF-8 无 BOM；Kotlin 官方风格（四空格缩进），Java 沿用 yuris-kernel 的绑定声明格式。
- 类型用 `PascalCase`，函数 / 属性 `camelCase`，常量 `UPPER_SNAKE_CASE`，包名小写。
- `YurisSettings` 只做已知键的解析与回落；新增设置键要同步 `docs/integration-contract.md` 与主 App 的设置模型。
- 渲染线程契约：除 `nativeSuspend` / `nativeResume` / `nativeShutdown` / `nativeResizeSurface` / `nativePendingDialogs` / `nativeAnswerDialog` 外，native 调用只在 `yu-render` 线程。UI 线程不直接 tick、不直接 copyFrame。
- 不要在 `Activity` 的 `onDestroy` 里 `join` 渲染线程：内核单帧可达数百毫秒，阻塞主线程会 ANR。沿用现有的守护线程回收。

## 构建与验证

```bash
tools/fetch-engine.sh ../yuris-kernel
./gradlew :app:assembleDebug
```

- 最低验证：`:app:assembleDebug` 通过；改动协议或启动路径时，用 README 里的 `adb shell am start` 命令核对入口。
- 真机验收：至少一个 BETA 4 主线样本 + 一个 5xx 样本（如有），记录设备、Android 版本、内核提交 / 发布版本与游戏名。未执行的检查要在 PR 里说明。
- 静态编译通过不等于游戏兼容；不要把“能安装 / 能进 Activity”当作引擎验收。

## 提交与 PR

- 类型前缀小写英文：`feat:`、`fix:`、`refactor(scope):`、`docs:`、`build:`、`chore:`；描述用中文，例如 `feat: 接入 YU-RIS 宿主启动协议`。
- 每个提交聚焦一类修改；协议变更单独成提交并注明两端同步。
- PR 说明问题、最终行为、影响的内核版本 / 游戏样本、验证命令与结果；UI 改动附截图，原生改动附设备与运行库身份。

## 文档同步

- 行为变化更新 `README.md` 与 `docs/`；术语变化更新 `CONTEXT.md`。
- 每次发版更新 `CHANGELOG.md`，并把 `engine/source-lock.json` 与发布标签对应起来。
