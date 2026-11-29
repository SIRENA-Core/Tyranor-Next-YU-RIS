# CONTEXT · 术语表

本仓库只收与 YU-RIS 宿主相关的项目特有术语；通用 Android / Kotlin 概念不入表。

| 术语 | 含义 |
| --- | --- |
| YU-RIS | Firstia 开发的视觉小说引擎，日文名「ユーリス」。官方英文写法全大写，仓库与文档统一写 `YU-RIS`。 |
| BETA 2 / BETA 3 / BETA 4 | 官方三条版本主线；BETA 4（0.450–0.495）是当前主线，BETA 3（0.276–0.292）自内核 v0.5.5 起标记为可用，BETA 2（0.255）仍在适配中。 |
| 5xx | YU-RIS 官方商业分支（0.500–0.555），自内核 v0.5.5 起标记为可用；与 BETA 2/3/4 共用命令表族但封包与表布局不同。 |
| yuris-kernel | YU-RIS 引擎的 Rust 重实现，作者 NotFaceGUI，GPL-3.0-or-later；宿主只通过 JNI 消费其运行库。 |
| SIRENA-Core | Tyranor-Next 及其外置宿主模块所在的 GitHub 组织；本仓库的维护方。 |
| YPF | YU-RIS 的资源封包格式（`.ypf`）；含 0.255–0.495 与 5xx 两种布局。 |
| YBN | `ysbin/` 下的编译表 / 脚本容器（`ysc`、`ysl`、`ysv`、`yst_list`、`yse`、`yst`、`yscfg` 等）。 |
| YSCM | 命令表层：按游戏 `ysc` 表以**名字**识别语句。 |
| YSTB | 执行单元（命令组）；PC 为组下标。 |
| 散盘 | 未打包的工程形态：根级 `data/`、`ysbin/`、`cg/` 等目录。 |
| 数据入口 | 内核 `Project::discover` 判定的游戏根：根 `*.ypf`、`pac/*.ypf`、`data/` 布局或根级散盘。 |
| 增量层 | `update1..9.ypf`，按序叠加到基础包之上的更新包。 |
| 会话 | 内核在渲染线程 thread-local 中持有的运行状态；`nativeInitJson` 建立，`nativeShutdown` 释放。 |
| 宿主 | 本仓库的 Android APK：接收 Tyranor-Next 的 Intent，驱动 so 并呈现画面。 |
| 外置引擎 | Tyranor-Next 通过显式包名 / Action 拉起的独立 APK，与内置引擎模块相对。 |
| 对拍 | 与官方引擎的可观测行为做差异比对；不是普通 diff / golden 测试的同义词。 |
| GAME_KEY | Tyranor-Next 为每个游戏目录计算的稳定键；宿主可选接收，用于隔离每游戏数据。 |
