package com.tick.app.android.data

import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import android.os.Environment
import java.io.File

/**
 * 跨卸载持久化存储。
 *
 * Android 的应用私有目录（默认 Room 数据库位置）会在卸载时被系统删除。
 * 本对象在获得「所有文件访问」(MANAGE_EXTERNAL_STORAGE) 后，把数据库放到公共目录
 * `Documents/Tick`，该目录不随卸载删除，重装后再次授权即可恢复数据。
 *
 * 未授权时自动回退到应用私有目录，功能不受影响（但卸载会丢数据）。
 */
object PersistentStorage {

    const val DB_NAME = "tick.db"
    private const val DIR_NAME = "Tick"

    /** Android 11(R) 起才支持 MANAGE_EXTERNAL_STORAGE。 */
    fun isSupported(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R

    /** 是否已获得所有文件访问权限。 */
    fun hasAccess(): Boolean =
        isSupported() && Environment.isExternalStorageManager()

    /** 公共持久化目录：Documents/Tick。 */
    @Suppress("DEPRECATION")
    fun publicDir(): File =
        File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), DIR_NAME)

    /** 确保公共目录存在且确实可写（用探针文件验证，避免权限假阳性）。 */
    fun ensureDir(): Boolean = try {
        val dir = publicDir()
        if (!dir.exists() && !dir.mkdirs()) {
            false
        } else {
            val probe = File(dir, ".tick_probe")
            probe.writeText("ok")
            probe.delete()
            true
        }
    } catch (e: Exception) {
        false
    }

    /**
     * 返回指向公共目录的 Context 包装器，使 Room 把数据库文件建在 `Documents/Tick` 下。
     * 若公共库尚不存在但私有库已有数据，会先把私有库（含 WAL/SHM）复制过去，避免首次启用丢数据。
     */
    fun externalContext(app: Context): Context {
        val dir = publicDir()
        migrateInternalToPublicIfNeeded(app)
        return ExternalFilePathContext(app, dir)
    }

    private fun migrateInternalToPublicIfNeeded(app: Context) {
        val externalDb = File(publicDir(), DB_NAME)
        if (externalDb.exists()) return
        val internalDb = app.getDatabasePath(DB_NAME)
        if (!internalDb.exists()) return
        // 连同 WAL / SHM / journal 一起复制，保证已提交但未 checkpoint 的数据不丢失
        listOf("", "-wal", "-shm", "-journal").forEach { suffix ->
            val src = File(internalDb.path + suffix)
            if (src.exists()) {
                runCatching { src.copyTo(File(externalDb.path + suffix), overwrite = true) }
            }
        }
    }

    /** 把数据库路径重定向到指定目录。 */
    private class ExternalFilePathContext(
        base: Context,
        private val dbDir: File
    ) : ContextWrapper(base) {

        // Room 内部会调用 applicationContext，必须返回自身以保留路径重定向
        override fun getApplicationContext(): Context = this

        override fun getDatabasePath(name: String): File = File(dbDir, name)
    }
}
