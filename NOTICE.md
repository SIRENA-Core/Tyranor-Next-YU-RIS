# 第三方组件与来源声明

## 引擎运行时

| 组件 | 来源 | 许可 |
| --- | --- | --- |
| `libyu_host_android.so`、`libc++_shared.so` | [yuris-kernel](https://github.com/NotFaceGUI/yuris-kernel)，固定版本见 [`engine/source-lock.json`](engine/source-lock.json) | GPL-3.0-or-later |
| YU-RIS 引擎行为 / 格式知识 | 官方引擎的可观测行为，仓库不包含官方代码 | — |

内核产物由 `tools/fetch-engine.sh` 从内核构建输出或 GitHub Release 获取，不随本仓库提交。

## Android / 构建

| 组件 | 许可 |
| --- | --- |
| Android SDK / Platform APIs | Android SDK License |
| Gradle Wrapper | Apache-2.0 |
| Android Gradle Plugin | Apache-2.0 |
| Kotlin | Apache-2.0 |

## 游戏页

`app/src/main/java/com/tyranor/next/yuris/MainActivity.java`、`DialogPresenter.java`、`I18n.java`、`assets/i18n/` 与弹窗图标取自 [yuris-kernel](https://github.com/NotFaceGUI/yuris-kernel) 的 Android 第三方模块，GPL-3.0-or-later；本仓库只改包名、启动参数映射、版本角标，并在 `YurisLaunchActivity` 增加无界面导出翻译入口。

## 应用图标

`app/src/main/res/drawable-nodpi/ic_launcher_full.png`、`ic_launcher_foreground.png`、`ic_launcher_monochrome.png` 与 `mipmap-*` 下的各密度图标由 Tyranor-Next 的 YU-RIS 引擎卡图 `ic_engine_card_yuris.png` 生成，仅用于标识所运行的引擎。

## 内置字体

| 组件 | 来源 | 许可 |
| --- | --- | --- |
| `LXGWWenKaiMonoLite-Regular.ttf` | [LXGW WenKai Lite](https://github.com/lxgw/LxgwWenKai-Lite) `v1.530`，原样未修改（13,977,916 B，SHA-256 `fcdac2729fab750009af0046b23c5bb6f3a351658adb76ef6f28fdf57037d1c2`） | [SIL Open Font License 1.1](app/src/main/assets/fonts/OFL.txt)；可随软件分发，保留字体名 |

## 游戏数据

本仓库不包含任何游戏文件、存档或汉化补丁；运行时只读取用户指定的游戏目录。
