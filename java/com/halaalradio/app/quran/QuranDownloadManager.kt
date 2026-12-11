
package com.halaalradio.app.quran

import android.content.Context
import android.graphics.BitmapFactory
import android.util.Log
import com.halaalradio.app.quran.Tafsiira.Tafsiira
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

object QuranDownloadManager {

    private const val TAG = "QuranDownloadManager"
    private const val TOTAL_PAGES = 604
    private const val SUBDIR_NAME = "quran_pages"
    private const val CONCURRENT_DOWNLOADS = 6
    private const val BUFFER_SIZE = 64 * 1024
    private const val MAX_RETRIES = 3

    @Volatile
    var lastError: String? = null
        private set

    data class DownloadProgress(
        val currentPage: Int,
        val totalPages: Int,
        val downloadedCount: Int,
        val failedCount: Int,
        val downloadedBytes: Long = 0L
    )

    fun getPagesDirectory(context: Context): File =
        File(context.filesDir, SUBDIR_NAME).apply {
            if (!exists()) mkdirs()
        }

    fun getPageFile(context: Context, page: Int): File {
        val safePage = page.coerceIn(1, TOTAL_PAGES)
        return File(getPagesDirectory(context), "$safePage.png")
    }

    private fun isValidImageFile(file: File): Boolean {
        if (!file.exists() || file.length() <= 100L) return false

        return try {
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }

            BitmapFactory.decodeFile(file.absolutePath, options)
            options.outWidth > 0 && options.outHeight > 0
        } catch (_: Exception) {
            false
        }
    }

    fun isPageDownloaded(context: Context, page: Int): Boolean =
        isValidImageFile(getPageFile(context, page))

    fun getDownloadedCount(context: Context): Int {
        var count = 0
        for (page in 1..TOTAL_PAGES) {
            if (isPageDownloaded(context, page)) count++
        }
        return count
    }

    fun getDownloadedBytes(context: Context): Long {
        var total = 0L
        for (page in 1..TOTAL_PAGES) {
            val file = getPageFile(context, page)
            if (file.exists() && file.length() > 100L) {
                total += file.length()
            }
        }
        return total
    }

    fun isAllDownloaded(context: Context): Boolean =
        getDownloadedCount(context) >= TOTAL_PAGES

    fun deleteAllDownloaded(context: Context): Boolean {
        val dir = getPagesDirectory(context)
        return !dir.exists() || dir.deleteRecursively()
    }

    // ---------------- TAFSIIRA ----------------

    fun isTafsiiraDownloaded(context: Context): Boolean =
        Tafsiira.isDownloaded(context)

    fun deleteTafsiiraDownloaded(context: Context): Boolean {
        val deleted = Tafsiira.clearCache(context)
        QuranDataManager.refreshTafsir(context)
        return deleted
    }

    suspend fun downloadTafsiira(
        context: Context,
        forceOverwrite: Boolean = false
    ): Boolean = withContext(Dispatchers.IO) {

        val appContext = context.applicationContext
        val targetFile = Tafsiira.getLocalFile(appContext)

        if (
            !forceOverwrite &&
            targetFile.exists() &&
            targetFile.length() > 0L &&
            Tafsiira.isDownloaded(appContext)
        ) {
            Tafsiira.invalidate()

            withContext(Dispatchers.Main) {
                QuranDataManager.refreshTafsir(appContext)
            }

            return@withContext true
        }

        val success = Tafsiira.downloadBlocking(appContext)

        if (success) {
            withContext(Dispatchers.Main) {
                QuranDataManager.refreshTafsir(appContext)
            }
        }

        success
    }

    // ---------------- SINGLE PAGE DOWNLOAD ----------------

    suspend fun downloadPage(
        context: Context,
        page: Int,
        forceOverwrite: Boolean = false
    ): Boolean = withContext(Dispatchers.IO) {

        val appContext = context.applicationContext
        val safePage = page.coerceIn(1, TOTAL_PAGES)
        val targetFile = getPageFile(appContext, safePage)

        if (!forceOverwrite && isValidImageFile(targetFile)) {
            lastError = null
            return@withContext true
        }

        if (targetFile.exists() && !isValidImageFile(targetFile)) {
            targetFile.delete()
        }

        val urlString = QuranDataManager.getPageImageUrl(safePage)
        val dir = getPagesDirectory(appContext)
        val tempFile = File(dir, "$safePage.png.tmp")

        for (attempt in 1..MAX_RETRIES) {
            tempFile.delete()
            var connection: HttpURLConnection? = null

            try {
                connection = (URL(urlString)
                    .openConnection() as HttpURLConnection).apply {
                    connectTimeout = 20000
                    readTimeout = 30000
                    instanceFollowRedirects = true
                    requestMethod = "GET"
                    setRequestProperty(
                        "User-Agent",
                        "Mozilla/5.0 HalaalRadio-Android"
                    )
                    setRequestProperty(
                        "Accept",
                        "image/png,image/jpeg,image/*,*/*"
                    )
                    useCaches = false
                }

                val response = connection.responseCode

                if (response != HttpURLConnection.HTTP_OK) {
                    lastError = "HTTP $response (page $safePage)"
                    Log.w(TAG, lastError!!)

                    if (attempt < MAX_RETRIES) {
                        delay(400L * attempt)
                        continue
                    }

                    return@withContext false
                }

                connection.inputStream.use { input ->
                    FileOutputStream(tempFile).use { output ->
                        val buffer = ByteArray(BUFFER_SIZE)

                        while (true) {
                            val count = input.read(buffer)
                            if (count == -1) break
                            output.write(buffer, 0, count)
                        }

                        output.flush()
                    }
                }

                if (!isValidImageFile(tempFile)) {
                    lastError =
                        "Faayilli suuraa sirrii miti: page $safePage"

                    tempFile.delete()

                    if (attempt < MAX_RETRIES) {
                        delay(400L * attempt)
                        continue
                    }

                    return@withContext false
                }

                if (targetFile.exists()) targetFile.delete()

                if (!tempFile.renameTo(targetFile)) {
                    tempFile.copyTo(targetFile, overwrite = true)
                    tempFile.delete()
                }

                lastError = null
                return@withContext true

            } catch (e: Exception) {
                tempFile.delete()

                lastError =
                    "${e.javaClass.simpleName}: ${e.message} (page $safePage)"

                Log.w(TAG, lastError ?: "Download error")

                if (attempt < MAX_RETRIES) {
                    delay(500L * attempt)
                }
            } finally {
                connection?.disconnect()
            }
        }

        false
    }

    // ---------------- DOWNLOAD ALL 604 PAGES ----------------

    suspend fun downloadAllPages(
        context: Context,
        startPage: Int = 1,
        endPage: Int = TOTAL_PAGES,
        onProgress: suspend (DownloadProgress) -> Unit = {}
    ): Pair<Int, Int> = withContext(Dispatchers.IO) {

        val appContext = context.applicationContext
        val from = startPage.coerceIn(1, TOTAL_PAGES)
        val to = endPage.coerceIn(from, TOTAL_PAGES)
        val total = to - from + 1

        getPagesDirectory(appContext)

        val downloaded = AtomicInteger(0)
        val failed = AtomicInteger(0)
        val processed = AtomicInteger(0)
        val totalBytes = AtomicLong(getDownloadedBytes(appContext))

        val semaphore = Semaphore(CONCURRENT_DOWNLOADS)

        coroutineScope {
            val tasks = (from..to).map { page ->
                async(Dispatchers.IO) {
                    semaphore.withPermit {
                        val success = downloadPage(
                            appContext,
                            page,
                            forceOverwrite = false
                        )

                        if (success) {
                            downloaded.incrementAndGet()
                            val file = getPageFile(appContext, page)
                            if (file.exists()) {
                                totalBytes.addAndGet(file.length())
                            }
                        } else {
                            failed.incrementAndGet()
                        }

                        val done = processed.incrementAndGet()

                        withContext(Dispatchers.Main) {
                            onProgress(
                                DownloadProgress(
                                    currentPage = page,
                                    totalPages = total,
                                    downloadedCount = downloaded.get(),
                                    failedCount = failed.get(),
                                    downloadedBytes = totalBytes.get()
                                )
                            )
                        }
                    }
                }
            }

            tasks.awaitAll()
        }

        downloaded.get() to failed.get()
    }
}
