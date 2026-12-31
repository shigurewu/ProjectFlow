package com.huanchengfly.tieba.post.update

import android.content.Context
import com.huanchengfly.tieba.post.BuildConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.coroutineContext

/**
 * APK 流式下载：写 external-files/updates/，`.part` 临时文件 + rename，支持取消。
 */
@Singleton
class ApkDownloader @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val updatesDir: File
        get() = File(context.getExternalFilesDir(null) ?: context.filesDir, "updates")

    /**
     * @param onProgress (已读字节, 总字节；总字节 <= 0 表示未知)
     * @return 下载完成的文件
     */
    suspend fun download(asset: ReleaseInfo.ApkAsset, fileName: String, onProgress: (Long, Long) -> Unit): File =
        withContext(Dispatchers.IO) {
            val dir = updatesDir.apply { mkdirs() }
            // 下载前清理旧包与残留（保留本次目标文件，支持复用已下载的安装包）
            dir.listFiles()?.forEach { f ->
                if (f.name != fileName && (f.name.endsWith(".apk") || f.name.endsWith(".part"))) {
                    f.delete()
                }
            }
            val target = File(dir, fileName)
            if (target.matchesAsset(asset, cached = true)) return@withContext target
            val part = File(dir, "$fileName.part")
            val request = Request.Builder()
                .url(asset.url)
                .header("User-Agent", "ProjectFlow/${BuildConfig.VERSION_NAME}")
                .build()
            val call = client.newCall(request)
            try {
                call.execute().use { response ->
                    if (!response.isSuccessful) {
                        throw IOException("HTTP ${response.code}")
                    }
                    val body = response.body
                    val total = asset.size.takeIf { it > 0 } ?: body.contentLength()
                    body.byteStream().use { input ->
                        part.outputStream().use { output ->
                            val buffer = ByteArray(64 * 1024)
                            var readTotal = 0L
                            while (true) {
                                coroutineContext.ensureActive()
                                val read = input.read(buffer)
                                if (read == -1) break
                                output.write(buffer, 0, read)
                                readTotal += read
                                onProgress(readTotal, total)
                            }
                            output.flush()
                        }
                    }
                }
                coroutineContext.ensureActive()
                if (!part.matchesAsset(asset)) throw IOException("Incomplete or mismatched APK")
                coroutineContext.ensureActive()
                if (!part.renameTo(target)) {
                    throw IOException("Failed to rename ${part.name}")
                }
                target
            } catch (t: Throwable) {
                call.cancel()
                part.delete()
                throw t
            }
        }

    /**
     * 启动清理：删除中断残留的 `.part`（进程被杀后不会自动清理）。
     */
    fun cleanupStale() {
        runCatching {
            updatesDir.listFiles()?.forEach { f ->
                if (f.name.endsWith(".part")) {
                    f.delete()
                }
            }
        }
    }
}

/** Call on IO. Without any release metadata only a fresh download is eligible. */
internal fun File.matchesAsset(asset: ReleaseInfo.ApkAsset, cached: Boolean = false): Boolean {
    if (!isFile || length() <= 0 || (asset.size > 0 && asset.size != length())) return false
    val digest = asset.digest?.takeIf { it.isNotBlank() } ?: return !cached || asset.size > 0
    if (!digest.startsWith("sha256:", ignoreCase = true)) return false
    val sha = MessageDigest.getInstance("SHA-256")
    try {
        inputStream().buffered().use { stream ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val count = stream.read(buffer)
                if (count == -1) break
                sha.update(buffer, 0, count)
            }
        }
    } catch (_: IOException) {
        return false
    }
    val actual = sha.digest().joinToString("") { (it.toInt() and 255).toString(16).padStart(2, '0') }
    return actual.equals(digest.substringAfter(':'), ignoreCase = true)
}
