package com.tyranor.next.yuris

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import org.yuris.kernel.NativeHost
import java.io.File

/**
 * Tyranor-Next 的唯一入口。
 *
 * <p>只做四件事：校验 Intent 协议、确保真实路径存储权限、校验游戏目录、把目录
 * 交给 [MainActivity]。不注册桌面图标，交棒后立即 `finish()`，正常退出游戏
 * 会直接回到 Tyranor，而不是停在一个空壳页面。
 */
class YurisLaunchActivity : Activity() {
    private var gameDir: String? = null
    private var settingsJson: String? = null
    private var exportMode = false
    private var askedStorage = false
    private var leftForSettingsPage = false
    private var dispatched = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (intent?.action == YurisHostContract.ACTION_EXPORT_TRANSLATION) {
            exportMode = true
            if (!acceptIntent(intent)) return
            if (hasStorageAccess()) {
                exportTranslation()
            } else {
                requestStorage()
            }
            return
        }
        if (!acceptIntent(intent)) return
        if (hasStorageAccess()) {
            launchGame()
        } else {
            requestStorage()
        }
    }

    override fun onPause() {
        super.onPause()
        // 去系统「所有文件访问」页时记下来；onResume 只有确实离开过才判失败，
        // 避免 onCreate 后的第一次 onResume 误报。
        if (!dispatched && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            leftForSettingsPage = true
        }
    }

    override fun onResume() {
        super.onResume()
        if (dispatched || !leftForSettingsPage) return
        leftForSettingsPage = false
        if (hasStorageAccess()) {
            if (exportMode) exportTranslation() else launchGame()
        } else {
            fail(getString(R.string.launch_storage_required))
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray,
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode != REQUEST_STORAGE || dispatched) return
        if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            if (exportMode) exportTranslation() else launchGame()
        } else {
            fail(getString(R.string.launch_storage_required))
        }
    }

    private fun acceptIntent(intent: Intent?): Boolean {
        if (intent == null) {
            fail(getString(R.string.launch_missing_game_dir))
            return false
        }
        val action = intent.action
        if (action != null && action != YurisHostContract.ACTION_RUN) {
            Log.w(TAG, "unexpected action: $action")
        }
        val folder = intent.getStringExtra(YurisHostContract.EXTRA_GAME_DIR)?.trim().orEmpty()
        if (folder.isEmpty()) {
            fail(getString(R.string.launch_missing_game_dir))
            return false
        }
        val dir = File(folder)
        if (!dir.isAbsolute) {
            fail(getString(R.string.launch_relative_game_dir))
            return false
        }
        gameDir = dir.absolutePath
        settingsJson = intent.getStringExtra(YurisHostContract.EXTRA_SETTINGS)
        return true
    }

    private fun hasStorageAccess(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) ==
                PackageManager.PERMISSION_GRANTED
        }

    private fun requestStorage() {
        if (askedStorage) {
            fail(getString(R.string.launch_storage_required))
            return
        }
        askedStorage = true
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val appSettings = Intent(
                Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                Uri.parse("package:$packageName"),
            )
            try {
                startActivity(appSettings)
            } catch (_: Exception) {
                startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))
            }
        } else {
            requestPermissions(
                arrayOf(
                    Manifest.permission.READ_EXTERNAL_STORAGE,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE,
                ),
                REQUEST_STORAGE,
            )
        }
    }

    private fun launchGame() {
        val folder = gameDir ?: run {
            fail(getString(R.string.launch_missing_game_dir))
            return
        }
        val dir = File(folder)
        if (!dir.isDirectory) {
            fail(getString(R.string.launch_missing_game_dir_on_disk, folder))
            return
        }
        val settings = YurisSettings.fromJson(settingsJson)
        val saveDir = File(dir, "save").apply { mkdirs() }
        dispatched = true
        // 直接复用内核第三方模块的游戏页（MainActivity）：触屏、鼠标模式切换、HUD、
        // 启动进度与 DIALOG 都在那里，宿主只做协议参数映射。
        startActivity(
            Intent(this, MainActivity::class.java).apply {
                putExtra(MainActivity.EXTRA_GAME_DIR, dir.absolutePath)
                putExtra(MainActivity.EXTRA_SAVE_DIR, saveDir.absolutePath)
                putExtra(MainActivity.EXTRA_BACKEND, settings.backend)
                putExtra(MainActivity.EXTRA_GPU_BACKEND, settings.gpuBackend)
                putExtra(MainActivity.EXTRA_MOVIE_BACKEND, settings.movieBackend)
                putExtra(MainActivity.EXTRA_MOUSE_MODE, settings.mouseMode)
                putExtra(MainActivity.EXTRA_FPS, settings.fps)
                putExtra(MainActivity.EXTRA_PATCH, settings.patch)
                putExtra(MainActivity.EXTRA_COMPAT_MODE, settings.compatMode)
                putExtra(MainActivity.EXTRA_FONT_LOCK, settings.fontLock)
                putExtra(MainActivity.EXTRA_USE_BUNDLED_FONT, settings.useBundledFont)
                putExtra(MainActivity.EXTRA_BILINEAR_SCALE, settings.bilinearScale)
                putExtra(MainActivity.EXTRA_FONT_FALLBACK, settings.fontFallback)
                putExtra(MainActivity.EXTRA_DEBUG_LOG, settings.debugLog)
                putExtra(MainActivity.EXTRA_SHOW_HUD, settings.showFps)
                putExtra(MainActivity.EXTRA_VERSION_BADGE, settings.showVersion)
                putExtra(MainActivity.EXTRA_PREFETCH, settings.prefetch)
                putExtra(MainActivity.EXTRA_SNAPSHOT_DEFER, settings.snapshotDefer)
                if (settings.saveCodec != "auto") {
                    putExtra(MainActivity.EXTRA_SAVE_CODEC, settings.saveCodec)
                }
                if (settings.translateFile.isNotBlank()) {
                    putExtra(MainActivity.EXTRA_TRANSLATE, settings.translateFile)
                }
                if (settings.fontFile.isNotBlank()) {
                    putExtra(MainActivity.EXTRA_FONT_PATH, settings.fontFile)
                }
                if (!settings.audio) {
                    putExtra("audio", false)
                }
            },
        )
        finish()
    }

    /** 无界面导出 translate.json：纯文件 IO，放后台线程；结果通过 setResult 回传。 */
    private fun exportTranslation() {
        val folder = gameDir ?: run {
            fail(getString(R.string.launch_missing_game_dir), YurisHostContract.EXPORT_ERROR_NO_GAME_DIR)
            return
        }
        val dir = File(folder)
        if (!dir.isDirectory) {
            fail(
                getString(R.string.launch_missing_game_dir_on_disk, folder),
                YurisHostContract.EXPORT_ERROR_NO_GAME_DIR,
            )
            return
        }
        val outDir = File(dir, "tyranor/export").apply { mkdirs() }
        dispatched = true
        Thread({
            val reply = try {
                NativeHost.nativeExportText(
                    dir.absolutePath,
                    outDir.absolutePath,
                    "translate-json",
                    "auto",
                    "",
                )
            } catch (error: Throwable) {
                "ERR: ${error.message ?: error.javaClass.simpleName}"
            }
            runOnUiThread {
                val result = Intent()
                if (reply.startsWith("OK:")) {
                    result.putExtra(
                        YurisHostContract.EXTRA_EXPORT_PATH,
                        File(outDir, "translate.json").absolutePath,
                    )
                    setResult(RESULT_OK, result)
                } else {
                    // 错误码给用户文案映射用；内核原文只进 EXTRA_EXPORT_DETAIL 供日志。
                    result.putExtra(YurisHostContract.EXTRA_EXPORT_ERROR, YurisHostContract.EXPORT_ERROR_ENGINE)
                    result.putExtra(YurisHostContract.EXTRA_EXPORT_DETAIL, reply)
                    setResult(RESULT_CANCELED, result)
                }
                finish()
            }
        }, "yu-translate-export").start()
    }

    private fun fail(message: String, code: String = YurisHostContract.EXPORT_ERROR_INTERNAL) {
        Log.e(TAG, message)
        dispatched = true
        if (exportMode) {
            setResult(
                RESULT_CANCELED,
                Intent()
                    .putExtra(YurisHostContract.EXTRA_EXPORT_ERROR, code)
                    .putExtra(YurisHostContract.EXTRA_EXPORT_DETAIL, message),
            )
        }
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        finish()
    }

    private companion object {
        const val TAG = "yu-yuris-launch"
        const val REQUEST_STORAGE = 1001
    }
}
