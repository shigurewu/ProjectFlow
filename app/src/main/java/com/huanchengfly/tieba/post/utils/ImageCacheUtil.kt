package com.huanchengfly.tieba.post.utils

import android.content.Context
import android.os.Looper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.github.panpf.sketch.sketch
import java.io.File
import java.math.BigDecimal
import java.math.RoundingMode

/**
 * 图片缓存工具类
 * Created by Trojx on 2016/10/10 0010.
 */
object ImageCacheUtil {
    const val DEFAULT_DISK_CACHE_DIR = "image_manager_disk_cache"

    fun clearImageMemoryCache(context: Context) {
        if (Looper.myLooper() == Looper.getMainLooper()) context.sketch.memoryCache.clear()
    }

    private fun directories(context: Context) = imageCacheRoots(context.cacheDir, context.externalCacheDir)

    suspend fun clearImageAllCache(context: Context): Boolean {
        val app = context.applicationContext
        val memoryOk = withContext(Dispatchers.Main.immediate) {
            runCatching { clearImageMemoryCache(app) }.isSuccess
        }
        return withContext(Dispatchers.IO) {
            val downloadsOk = runCatching { app.sketch.downloadCache.clear() }.isSuccess
            val resultsOk = runCatching { app.sketch.resultCache.clear() }.isSuccess
            val legacyOk = runCatching { clearImageDirectories(directories(app)) }.getOrDefault(false)
            memoryOk && downloadsOk && resultsOk && legacyOk
        }
    }

    fun getCacheSize(context: Context): String = runCatching {
        val sketch = context.sketch
        val size = sketch.downloadCache.size + sketch.resultCache.size + imageDirectoryBytes(directories(context))
        getFormatSize(size.toDouble())
    }.getOrDefault("")

    fun getFormatSize(size: Double): String {
        val kiloByte = size / 1024
        if (kiloByte < 1) {
            return size.toString() + "B"
        }
        val megaByte = kiloByte / 1024
        if (megaByte < 1) {
            val result1 = BigDecimal(java.lang.Double.toString(kiloByte))
            return result1.setScale(2, RoundingMode.HALF_UP).toPlainString() + "KB"
        }
        val gigaByte = megaByte / 1024
        if (gigaByte < 1) {
            val result2 = BigDecimal(java.lang.Double.toString(megaByte))
            return result2.setScale(2, RoundingMode.HALF_UP).toPlainString() + "MB"
        }
        val teraBytes = gigaByte / 1024
        if (teraBytes < 1) {
            val result3 = BigDecimal(java.lang.Double.toString(gigaByte))
            return result3.setScale(2, RoundingMode.HALF_UP).toPlainString() + "GB"
        }
        val result4 = BigDecimal(teraBytes)
        return result4.setScale(2, RoundingMode.HALF_UP).toPlainString() + "TB"
    }
}

internal fun imageCacheRoots(internal: File, external: File?): List<File> = listOfNotNull(
    File(internal, ImageCacheUtil.DEFAULT_DISK_CACHE_DIR),
    external?.let { File(it, ImageCacheUtil.DEFAULT_DISK_CACHE_DIR) },
    File(internal, ".shareTemp"),
).distinct()

// The old image cache and temporary shares have their own directories. Leave parent
// directories, unrelated files, and the targets of symlinks untouched.
private fun File.isLink() = File(parentFile!!.canonicalFile, name) != canonicalFile

private fun File.children() = listFiles() ?: throw java.io.IOException("Cannot read cache directory")

internal fun imageDirectoryBytes(roots: List<File>): Long = roots.sumOf {
    when {
        it.isLink() -> 0L
        it.isDirectory -> imageDirectoryBytes(it.children().toList())
        else -> it.length()
    }
}

internal fun clearImageDirectories(roots: List<File>): Boolean {
    fun clear(directory: File): Boolean {
        var ok = true
        for (file in directory.children()) {
            if (!file.isLink() && file.isDirectory && !clear(file)) ok = false
            if (!file.delete() && file.exists()) ok = false
        }
        return ok
    }
    var ok = true
    for (root in roots) {
        if (root.exists() && (root.isLink() || !root.isDirectory || !clear(root))) ok = false
    }
    return ok
}
