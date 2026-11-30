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

    /**
     * 宿主自身的 versionCode，随每次发版递增。
     *
     * <p>Tyranor-Next 侧另有一个同名常量，语义是「接受的最低宿主版本」，
     * 只在协议破坏性变更时抬高，两者不要求同值。
     */
    const val VERSION_CODE = 5

    const val ACTION_RUN = "com.tyranor.next.yuris.action.RUN"

    /** 无界面导出翻译模板；结果通过 [EXTRA_EXPORT_PATH] / [EXTRA_EXPORT_ERROR] 回传。 */
    const val ACTION_EXPORT_TRANSLATION = "com.tyranor.next.yuris.action.EXPORT_TRANSLATION"

    /** 宿主入口 Activity 的完整类名；主 App 用显式组件启动导出动作。 */
    const val LAUNCH_ACTIVITY = "com.tyranor.next.yuris.YurisLaunchActivity"

    /** 游戏根目录绝对路径（必填）。 */
    const val EXTRA_GAME_DIR = "com.tyranor.next.yuris.extra.GAME_DIR"

    /** 游戏显示名（可选）。 */
    const val EXTRA_TITLE = "com.tyranor.next.yuris.extra.TITLE"

    /** 扁平 JSON 运行配置（可选），字段见 `docs/integration-contract.md` §3。 */
    const val EXTRA_SETTINGS = "com.tyranor.next.yuris.extra.SETTINGS"

    /** 导出成功时回传的 `translate.json` 绝对路径。 */
    const val EXTRA_EXPORT_PATH = "com.tyranor.next.yuris.extra.EXPORT_PATH"

    /** 导出失败时回传的错误码（[EXPORT_ERROR_*] 之一；未知值按 [EXPORT_ERROR_INTERNAL] 处理）。 */
    const val EXTRA_EXPORT_ERROR = "com.tyranor.next.yuris.extra.EXPORT_ERROR"

    /** 导出失败时回传的底层错误详情，仅供日志，不是用户文案。 */
    const val EXTRA_EXPORT_DETAIL = "com.tyranor.next.yuris.extra.EXPORT_DETAIL"

    /** 游戏目录缺失或已不存在。 */
    const val EXPORT_ERROR_NO_GAME_DIR = "no_game_dir"

    /** 内核拒绝导出（`nativeExportText` 返回非 OK，例如没有可导出的文本表）。 */
    const val EXPORT_ERROR_ENGINE = "engine"

    /** 导出过程中抛出异常。 */
    const val EXPORT_ERROR_INTERNAL = "internal"
}
