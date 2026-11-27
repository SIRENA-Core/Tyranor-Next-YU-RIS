# 引擎产物锁

本目录不存放源码或二进制，只记录宿主依赖的 `yuris-kernel` 版本。

- [`source-lock.json`](source-lock.json)：锁定的内核仓库、发布标签、提交、发布资产与 SHA-256。
- 取产物：`tools/fetch-engine.sh ../yuris-kernel`（本地检出）或 `tools/fetch-engine.sh --release v0.5.3`（GitHub Release）。

## 升级流程

1. 在 yuris-kernel 完成发版，记录标签与提交。
2. 更新 `source-lock.json`：`release`、`commit`、`commitDate`、`releaseAssetSha256`、`releaseAssetSize`。
3. `tools/fetch-engine.sh --release <tag>` 重新填充 `app/src/main/jniLibs/`。
4. `./gradlew :app:assembleDebug`，在真机跑通至少一个 BETA 4 主线样本。
5. 更新 `CHANGELOG.md`，提交时在 PR 里附设备、Android 版本、内核标签与游戏名。

不要把 `.so` 提交进仓库：宿主仓库只保存锁文件，二进制由脚本从内核发布产物获取。
