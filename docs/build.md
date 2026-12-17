# 构建与验收

## 1. 前置

| 项 | 版本 |
| --- | --- |
| JDK | 17（AGP 8.13 要求） |
| Android SDK | Platform 36、Build-Tools 36.x |
| Gradle | 8.14.3（wrapper 已带） |
| ABI | `arm64-v8a`、`x86_64` |

`local.properties` 指向本机 SDK（不要提交）：

```properties
sdk.dir=E:/Software/Android
```

## 2. 取引擎 so

宿主不重新编译 Rust；`libyu_host_android.so` 与 `libc++_shared.so` 来自 yuris-kernel（v0.6.1 起 Serica 静态链入宿主 so，不再单独分发 `libserica.so`）。

```bash
# 本地内核检出（已执行过 tools/android/build.sh）
tools/fetch-engine.sh ../yuris-kernel

# 或从内核 Release 下载（会按 source-lock.json 校验 SHA-256）
tools/fetch-engine.sh --release v0.6.2
```

产物落到：

```text
app/src/main/jniLibs/
├── arm64-v8a/libyu_host_android.so
├── arm64-v8a/libc++_shared.so
├── x86_64/libyu_host_android.so
└── x86_64/libc++_shared.so
```

`.so` 已在 `.gitignore` 中；发布包由 CI / 本地从内核产物填充，不随仓库提交。

## 3. 编译

```bash
./gradlew :app:assembleDebug
./gradlew :app:assembleRelease
```

- Debug：`app/build/outputs/apk/debug/app-debug.apk`
- Release：`app/build/outputs/apk/release/app-release.apk`

当前项目没有 AndroidX / Compose 依赖，宿主壳只依赖平台 API 与 Kotlin stdlib。

### 离线构建

本机 Gradle 缓存已按 `settings.gradle.kts` 的腾讯云镜像命中；首次构建网络受限时：

```bash
./gradlew :app:assembleDebug --offline
```

如果只缺 `com.android.tools.build:aapt2`，可临时指定 SDK 自带的 aapt2：

```bash
./gradlew :app:assembleDebug \
  -Pandroid.aapt2FromMavenOverride="$ANDROID_HOME/build-tools/36.0.0/aapt2.exe"
```

## 4. 签名与发布

发布签名沿用组织内其它宿主的环境变量：

| 变量 | 含义 |
| --- | --- |
| `YURIS_KEYSTORE_FILE` | keystore 路径 |
| `YURIS_KEYSTORE_PASSWORD` | keystore 密码 |
| `YURIS_KEY_ALIAS` | key alias |
| `YURIS_KEY_PASSWORD` | key 密码 |

四个变量齐全时 `release` 用正式签名；否则回落 debug 签名（仅本地调试，不可分发）。

发布约定：

- 标签：`yuris-host-<version>`；
- 资产名：`Tyranor-Next-YU-RIS.apk`（固定地址，主 App 的 `installUrl` 直接指向它）；
- 每次发布递增 `versionCode` 与 `versionName`（`gradle/libs.versions.toml`）；
- 同名标签存在时拒绝覆盖。

### CI 发版

- `.github/workflows/build.yml`：push / PR 编译 debug；构建前按 `engine/source-lock.json` 取固定版本 so，产物可直接安装。
- `.github/workflows/release.yml`：推送 `yuris-host-*` 标签或手动运行。读取 `gradle/libs.versions.toml` 的版本 → 下载并校验 so → 正式签名打包 → 校验包名、无桌面入口、两 ABI、非 debug 签名 → 以 `Tyranor-Next-YU-RIS.apk` 发布 latest Release。Release 正文为一句：`YU-RIS host APK <version> (versionCode N), commit <宿主 commit>. Kernel yuris-kernel <release> (<kernel commit>).`
- 标签必须与 `versionName` 一致（如 `yuris-host-0.1.1`）；同名 Release 已存在时拒绝覆盖。
- 仓库 secrets：`YURIS_KEYSTORE_BASE64`（keystore 的 base64）、`YURIS_KEYSTORE_PASSWORD`、`YURIS_KEY_ALIAS`、`YURIS_KEY_PASSWORD`。缺任意一个发版直接失败，不会回落到 debug 签名。
- 组织若把 Actions 默认权限设为只读（`SIRENA-Core` 当前如此），额外添加 `RELEASE_TOKEN`：fine-grained PAT，仅授权本仓库，`Contents: Read and write`。`release.yml` 优先用它创建 Release；未配置时回落 `GITHUB_TOKEN`。
- 发版后同步主 App 的 `YurisHostContract.VERSION_CODE`（`minimumVersionCode`）。

## 5. 验收

### 5.1 静态

```bash
"$ANDROID_HOME/build-tools/36.0.0/aapt2.exe" dump badging app/build/outputs/apk/debug/app-debug.apk
```

确认：

- `package: name='com.tyranor.next.yuris'`；
- `minSdkVersion:'24'`、`targetSdkVersion:'36'`；
- 只有 `MANAGE_EXTERNAL_STORAGE` 与 `maxSdkVersion=29` 的读写权限；
- 没有 `LAUNCHER` 入口。

### 5.2 协议

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.tyranor.next.yuris/.YurisLaunchActivity \
  -a com.tyranor.next.yuris.action.RUN \
  --es com.tyranor.next.yuris.extra.GAME_DIR /sdcard/Games/<game> \
  --es com.tyranor.next.yuris.extra.TITLE '<game>' \
  --es com.tyranor.next.yuris.extra.SETTINGS '{"fps":60,"backend":"wgpu"}'
```

### 5.3 真机

至少覆盖：

| 场景 | 预期 |
| --- | --- |
| 首次启动未授权 | 跳「所有文件访问」，授权后继续；拒绝则提示并结束 |
| BETA 4 主线样本 | 首帧出现、对话可点、存档写入 `<GAME_DIR>/save` |
| 5xx 样本（如有） | 记录实际进度；未通过不算回归 |
| 切后台再回来 | 会话保留，不重新启动游戏 |
| 退出游戏 | 回到 Tyranor，任务栈无宿主入口页 |
| 模拟器 | `x86_64` so 可加载；wgpu 失败时 soft 回退可出帧 |

验收记录写进 PR：设备型号、Android 版本、内核标签 / 提交、游戏名、结果与未测项。

## 6. 已知限制

- 宿主骨架尚未接真机样本；CI 只验证壳可编译。
- wgpu 初始化失败当前只回退到 Bitmap 呈现（同一进程），不自动重启为 `soft` 后端。
- 虚拟光标、状态浮层、每游戏设置页尚未实现。
- `screenOrientation="sensorLandscape"`：竖屏 YU-RIS 游戏需要另行评估。
