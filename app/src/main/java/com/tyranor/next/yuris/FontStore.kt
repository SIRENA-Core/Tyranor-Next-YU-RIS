package com.tyranor.next.yuris

import android.content.Context
import android.util.Log
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest

/**
 * 导入字体复制进宿主私有目录（与内核壳 `StoragePaths.importFont` 同口径）。
 *
 * 内核只读宿主沙盒内的稳定副本：来源路径（游戏目录裸路径）在不同 ROM /
 * 存储授权状态下可读性不一致，复制后与存储授权、ROM 版本无关。
 * 同名同内容直接复用（换游戏复用同一字体不产生新文件）；同名不同内容才加
 * `-<sha256前8>` 后缀，显示名尽量保持原文件名。
 */
object FontStore {
    private const val TAG = "yu-yuris-font"

    /** 字体体积上限（防止误选超大文件把私有目录打满）；与内核壳一致。 */
    private const val MAX_FONT_BYTES = 64L * 1024 * 1024

    /** 副本文件名的可读名长度上限（码点），为哈希后缀留出字节余量。 */
    private const val MAX_BASE_CODE_POINTS = 60

    /** 内置默认字体（霞鹜文楷等宽 Lite Regular，SIL OFL 1.1）；与 assets/fonts/OFL.txt 同包分发。 */
    private const val BUNDLED_ASSET = "fonts/LXGWWenKaiMonoLite-Regular.ttf"
    private const val BUNDLED_FILE = "LXGWWenKaiMonoLite-Regular.ttf"
    private const val BUNDLED_SHA256 = "fcdac2729fab750009af0046b23c5bb6f3a351658adb76ef6f28fdf57037d1c2"

    /**
     * 源字体文件 → 私有副本绝对路径；源不是字体或复制失败返回 null（调用方回落源路径）。
     */
    @JvmStatic
    fun importFont(context: Context, sourcePath: String): String? {
        val src = File(sourcePath)
        if (!src.isFile) {
            Log.w(TAG, "font-import: rejected, source missing path=$sourcePath")
            return null
        }
        if (src.length() > MAX_FONT_BYTES) {
            Log.w(TAG, "font-import: rejected, too large (> $MAX_FONT_BYTES) path=$sourcePath")
            return null
        }
        val dir = File(context.filesDir, "fonts")
        if (!dir.isDirectory && !dir.mkdirs()) {
            Log.w(TAG, "font-import: rejected, cannot create ${dir.absolutePath}")
            return null
        }
        val base = sanitizeBase(src.name)
        val digest = MessageDigest.getInstance("SHA-256")
        var head = ByteArray(0)
        var total = 0L
        val tmp = try {
            File.createTempFile("import-", ".tmp", dir)
        } catch (error: Exception) {
            Log.w(TAG, "font-import: cannot create temp file in ${dir.absolutePath}", error)
            return null
        }
        try {
            src.inputStream().use { stream ->
                FileOutputStream(tmp).use { out ->
                    val buf = ByteArray(64 * 1024)
                    while (true) {
                        val n = stream.read(buf)
                        if (n < 0) break
                        if (total + n > MAX_FONT_BYTES) {
                            Log.w(TAG, "font-import: rejected, too large (> $MAX_FONT_BYTES) path=$sourcePath")
                            return null
                        }
                        if (head.size < 4) {
                            head += buf.copyOfRange(0, minOf(n, 4 - head.size))
                        }
                        total += n
                        digest.update(buf, 0, n)
                        out.write(buf, 0, n)
                    }
                }
            }
            if (total == 0L) {
                Log.w(TAG, "font-import: rejected, empty file path=$sourcePath")
                return null
            }
            val ext = fontExtension(head)
            if (ext == null) {
                Log.w(TAG, "font-import: rejected, not sfnt/ttc head=${hex(head)} path=$sourcePath")
                return null
            }
            val sha = digest.digest().joinToString("") { "%02x".format(it) }
            val short = sha.take(8)
            var dst = File(dir, "$base$ext")
            var reused = sameFont(dst, total, sha)
            if (!reused) {
                if (dst.exists()) {
                    Log.i(TAG, "font-import: name collision with different content: ${dst.name}")
                    dst = File(dir, "$base-$short$ext")
                }
                reused = sameFont(dst, total, sha)
                if (!reused) {
                    if (dst.exists()) dst.delete()
                    if (!tmp.renameTo(dst)) {
                        Log.w(TAG, "font-import: rename failed, copying instead -> ${dst.absolutePath}")
                        tmp.copyTo(dst, overwrite = true)
                    }
                }
            }
            Log.i(
                TAG,
                "font-import: success source=$sourcePath path=${dst.absolutePath}" +
                    " size=${dst.length()} reused=$reused readable=${dst.canRead()}",
            )
            return dst.absolutePath
        } catch (error: Exception) {
            Log.w(TAG, "font-import: exception source=$sourcePath", error)
            return null
        } finally {
            tmp.delete()
        }
    }

    /**
     * 宿主内置默认字体：把 assets 里的字体解到私有 `files/fonts/`，返回绝对路径。
     * 与用户传入的字体分开存放；已存在且哈希一致时直接复用，失败返回 null。
     */
    @JvmStatic
    fun bundledFont(context: Context): String? {
        val dir = File(context.filesDir, "fonts")
        if (!dir.isDirectory && !dir.mkdirs()) {
            Log.w(TAG, "font-bundled: cannot create ${dir.absolutePath}")
            return null
        }
        val dst = File(dir, BUNDLED_FILE)
        if (dst.isFile && sha256Of(dst) == BUNDLED_SHA256) {
            return dst.absolutePath
        }
        val tmp = try {
            File.createTempFile("bundled-", ".tmp", dir)
        } catch (error: Exception) {
            Log.w(TAG, "font-bundled: cannot create temp file in ${dir.absolutePath}", error)
            return null
        }
        try {
            val digest = MessageDigest.getInstance("SHA-256")
            var head = ByteArray(0)
            var total = 0L
            var valid = true
            context.assets.open(BUNDLED_ASSET).use { input ->
                FileOutputStream(tmp).use { out ->
                    val buf = ByteArray(64 * 1024)
                    while (true) {
                        val n = input.read(buf)
                        if (n < 0) break
                        total += n
                        if (total > MAX_FONT_BYTES) {
                            valid = false
                            break
                        }
                        if (head.size < 4) {
                            head += buf.copyOfRange(0, minOf(n, 4 - head.size))
                        }
                        digest.update(buf, 0, n)
                        out.write(buf, 0, n)
                    }
                }
            }
            val ext = fontExtension(head)
            val sha = digest.digest().joinToString("") { "%02x".format(it) }
            if (!valid || ext != ".ttf" || sha != BUNDLED_SHA256) {
                Log.w(TAG, "font-bundled: rejected asset ext=$ext size=$total sha=$sha")
                return null
            }
            if (dst.exists()) dst.delete()
            if (!tmp.renameTo(dst)) tmp.copyTo(dst, overwrite = true)
            Log.i(TAG, "font-bundled: ready path=${dst.absolutePath} size=$total")
            return dst.absolutePath
        } catch (error: Exception) {
            Log.w(TAG, "font-bundled: failed to extract", error)
            return null
        } finally {
            tmp.delete()
        }
    }

    /** 原始文件名 → 可读副本基础名：只替换文件系统非法字符，中文/日文字体名原样保留。 */
    private fun sanitizeBase(display: String): String {
        val raw = display.substringBeforeLast('.', display)
        val cleaned = buildString {
            for (ch in raw) {
                append(if (ch.isISOControl() || ch in "/\\:*?\"<>|") '_' else ch)
            }
        }
            .trim()
            .trim('.', ' ')
            .ifEmpty { "font" }
        val count = cleaned.codePointCount(0, cleaned.length)
        if (count <= MAX_BASE_CODE_POINTS) return cleaned
        return cleaned.substring(0, cleaned.offsetByCodePoints(0, MAX_BASE_CODE_POINTS))
    }

    /** 字体文件头 → 规范扩展名；不是 sfnt/TTC 返回 null。 */
    private fun fontExtension(head: ByteArray): String? {
        if (head.size < 4) return null
        val tag = String(head, Charsets.ISO_8859_1)
        return when {
            head[0] == 0.toByte() && head[1] == 1.toByte() &&
                head[2] == 0.toByte() && head[3] == 0.toByte() -> ".ttf"
            tag == "true" || tag == "typ1" -> ".ttf"
            tag == "OTTO" -> ".otf"
            tag == "ttcf" -> ".ttc"
            else -> null
        }
    }

    /** 已有副本与传入字节同内容（长度 + 全量 SHA-256）。 */
    private fun sameFont(file: File, size: Long, sha: String): Boolean =
        file.isFile && file.length() == size && sha256Of(file) == sha

    private fun sha256Of(file: File): String? = try {
        val md = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buf = ByteArray(64 * 1024)
            while (true) {
                val n = input.read(buf)
                if (n < 0) break
                md.update(buf, 0, n)
            }
        }
        md.digest().joinToString("") { "%02x".format(it) }
    } catch (_: Exception) {
        null
    }

    private fun hex(bytes: ByteArray): String = bytes.joinToString("") { "%02x".format(it) }
}
