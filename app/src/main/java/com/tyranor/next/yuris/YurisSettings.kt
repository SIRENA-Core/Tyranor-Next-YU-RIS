package com.tyranor.next.yuris

import org.json.JSONException
import org.json.JSONObject
import java.io.File

/**
 * Tyranor-Next 下发的扁平 JSON 配置。
 *
 * <p>键名与 Tyranor-Next 的 `buildSettingsJson` 一一对应。`font_file` 是宿主可读的共享存储
 * 原始路径，由宿主 `FontStore` 复制进私有目录后交给内核；`translate` 仅保留旧版兼容，
 * 当前主 App 不再下发。未知键忽略，非法枚举回落默认值。
 */
internal data class YurisSettings(
    val backend: String = "wgpu",
    val fps: Int = 60,
    val gpuBackend: String = "auto",
    val movieBackend: String = "auto",
    val saveCodec: String = "auto",
    val patch: String = "auto",
    val compatMode: String = "auto",
    val fontLock: Boolean = true,
    val useBundledFont: Boolean = true,
    val fontFile: String = "",
    val translateFile: String = "",
    val showFps: Boolean = true,
    val showVersion: Boolean = true,
    val bilinearScale: Boolean = true,
    val fontFallback: Boolean = false,
    val prefetch: Boolean = false,
    val snapshotDefer: Boolean = false,
    val debugLog: Boolean = false,
    val mouseMode: Boolean = false,
    val audio: Boolean = true,
) {
    /** 拼 `nativeInitJson` 的启动配置；键集合以 yuris-kernel 的 `NATIVE_API.md` 为准。 */
    fun toNativeConfig(gameDir: String, saveDir: String): String {
        val config = JSONObject()
            .put("data_root", gameDir)
            .put("save_root", saveDir)
            .put("backend", backend)
            .put("fps", fps.coerceIn(FPS_MIN, FPS_MAX))
            .put("gpu_backend", gpuBackend)
            .put("movie_backend", movieBackend)
            .put("patch", patch)
            .put("compat_mode", compatMode)
            .put("font_lock", fontLock)
            .put("bilinear_scale", bilinearScale)
            .put("font_fallback", fontFallback)
            .put("prefetch", prefetch)
            .put("snapshot_defer", snapshotDefer)
            .put("audio", audio)

        // 内核的 save_codec 只接受 zlib|snappy；auto 的语义就是“省略该键，由内核判定”。
        if (saveCodec != "auto") {
            config.put("save_codec", saveCodec)
        }
        if (fontFile.isNotBlank()) {
            config.put("font_file", fontFile)
        }
        if (translateFile.isNotBlank()) {
            config.put("translate", translateFile)
        }
        if (debugLog) {
            config.put("log_file", File(gameDir, "debug/yu-kernel.jsonl").absolutePath)
            config.put("log_level", "verbose")
        }
        return config.toString()
    }

    companion object {
        const val FPS_MIN = 30
        const val FPS_MAX = 120
        private val DEFAULTS = YurisSettings()

        fun fromJson(raw: String?): YurisSettings {
            if (raw.isNullOrBlank()) return DEFAULTS
            return try {
                fromJsonObject(JSONObject(raw))
            } catch (_: JSONException) {
                DEFAULTS
            }
        }

        private fun fromJsonObject(json: JSONObject): YurisSettings = YurisSettings(
            backend = oneOf(json.optString("backend", "wgpu"), "wgpu", "soft"),
            fps = json.optInt("fps", 60).coerceIn(FPS_MIN, FPS_MAX),
            gpuBackend = oneOf(json.optString("gpu_backend", "auto"), "auto", "gles", "vulkan"),
            movieBackend = oneOf(
                json.optString("movie_backend", "auto"),
                "auto", "media", "ffmpeg", "builtin",
            ),
            saveCodec = oneOf(json.optString("save_codec", "auto"), "auto", "zlib", "snappy"),
            patch = oneOf(
                json.optString("patch", "auto"),
                "auto", "original", "gbk", "big5", "cp949", "cp1252", "tunnel", "utf8",
            ),
            compatMode = oneOf(json.optString("compat_mode", "auto"), "auto", "strict", "loose"),
            fontLock = json.optBoolean("font_lock", true),
            useBundledFont = json.optBoolean("use_bundled_font", true),
            fontFile = json.optString("font_file", "").trim(),
            translateFile = json.optString("translate", "").trim(),
            showFps = json.optBoolean("show_fps", true),
            showVersion = json.optBoolean("show_version", true),
            bilinearScale = json.optBoolean("bilinear_scale", true),
            fontFallback = json.optBoolean("font_fallback", false),
            prefetch = json.optBoolean("prefetch", false),
            snapshotDefer = json.optBoolean("snapshot_defer", false),
            debugLog = json.optBoolean("debug_log", false),
            mouseMode = json.optBoolean("mouse_mode", false),
            audio = json.optBoolean("audio", true),
        )

        private fun oneOf(value: String, vararg allowed: String): String =
            allowed.firstOrNull { it == value } ?: allowed.first()
    }
}
