package com.tyranor.next.yuris

/**
 * 宿主与 Tyranor-Next 之间的 Intent 协议。
 *
 * <p>Tyranor-Next 侧需要一份<b>同值常量</b>（`YurisHostContract`）；两边改动必须同步，
 * 否则表现为“能安装、点启动没反应”。协议约定见 `docs/integration-contract.md`。
 */
object YurisHostContract {
    /** 宿主 APK 的 applicationId，也是 Tyranor-Next 判断“已安装”的依据。 */
    const val PACKAGE = "com.tyranor.next.yuris"

    /** 宿主 versionCode；Tyranor-Next 的 `minimumVersionCode` 取这个值。 */
    const val VERSION_CODE = 4

    const val ACTION_RUN = "com.tyranor.next.yuris.action.RUN"

    /** 无界面导出翻译模板；结果通过 [EXTRA_EXPORT_PATH] / [EXTRA_EXPORT_ERROR] 回传。 */
    const val ACTION_EXPORT_TRANSLATION = "com.tyranor.next.yuris.action.EXPORT_TRANSLATION"

    /** 宿主入口 Activity 的完整类名；主 App 用显式组件启动导出动作。 */
    const val LAUNCH_ACTIVITY = "com.tyranor.next.yuris.YurisLaunchActivity"

    /** 游戏根目录绝对路径（必填）。 */
    const val EXTRA_GAME_DIR = "com.tyranor.next.yuris.extra.GAME_DIR"

    /** 游戏显示名（可选）。 */
    const val EXTRA_TITLE = "com.tyranor.next.yuris.extra.TITLE"

    /**
     * 每游戏稳定键（可选）：`SHA-256(canonicalDir)` 的小写十六进制。
     * 宿主只用它隔离未来的每游戏数据；当前存档仍写在游戏目录的 `save/`。
     */
    const val EXTRA_GAME_KEY = "com.tyranor.next.yuris.extra.GAME_KEY"

    /** 扁平 JSON 运行配置（可选），字段见 `docs/integration-contract.md` §3。 */
    const val EXTRA_SETTINGS = "com.tyranor.next.yuris.extra.SETTINGS"

    /** 导出成功时回传的 `translate.json` 绝对路径。 */
    const val EXTRA_EXPORT_PATH = "com.tyranor.next.yuris.extra.EXPORT_PATH"

    /** 导出失败时回传的错误摘要。 */
    const val EXTRA_EXPORT_ERROR = "com.tyranor.next.yuris.extra.EXPORT_ERROR"
}
