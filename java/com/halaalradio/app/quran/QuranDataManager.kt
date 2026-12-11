
package com.halaalradio.app.quran

import android.content.Context
import com.halaalradio.app.quran.Tafsiira.Tafsiira
import org.json.JSONObject
import java.io.File

data class QuranAyah(
    val surah: Int,
    val ayah: Int,
    val arabic: String,
    val meaning: String,
    val tafsir: String
)

object QuranDataManager {

    private const val BASE_URL =
        "https://raw.githubusercontent.com/halaalradio/Islamicschool/main/"

    private const val IMAGE_EXTENSION = "png"
    private const val TOTAL_PAGES = 604
    private const val DATA_SUBDIR = "quran_data"

    // JSON lama hin jiru; quran_data.json qofa fayyadama.
    val REMOTE_JSON_FILES = listOf("quran_data.json")

    private var loaded = false

    private val warnings = mutableListOf<String>()
    private val arabicAyahs = mutableMapOf<String, String>()
    private val meanings = mutableMapOf<String, String>()
    private val tafsirs = mutableMapOf<String, String>()
    private val surahNames = mutableMapOf<Int, String>()
    private val allAyahs = mutableListOf<QuranAyah>()

    private fun key(surah: Int, ayah: Int): String =
        "$surah:$ayah"

    fun getTotalPages(): Int = TOTAL_PAGES

    fun getPageImageUrl(page: Int): String {
        val safePage = page.coerceIn(1, TOTAL_PAGES)
        return "$BASE_URL$safePage.$IMAGE_EXTENSION"
    }

    fun getWarnings(): List<String> = warnings.toList()

    fun getDataDirectory(context: Context): File =
        File(context.filesDir, DATA_SUBDIR).apply {
            if (!exists()) mkdirs()
        }

    fun getLocalJsonFile(
        context: Context,
        fileName: String
    ): File {
        return if (fileName == "quran_data.json") {
            Tafsiira.getLocalFile(context)
        } else {
            File(getDataDirectory(context), fileName)
        }
    }

    fun getRemoteJsonUrl(fileName: String): String {
        return if (fileName == "quran_data.json") {
            "https://raw.githubusercontent.com/halaalradio/halaalislamicschool/main/quran_data.json"
        } else {
            ""
        }
    }

    fun getTafsirRemoteUrl(): String =
        getRemoteJsonUrl("quran_data.json")

    fun areAllJsonDownloaded(context: Context): Boolean =
        Tafsiira.isDownloaded(context)

    fun getDownloadedJsonCount(context: Context): Int =
        if (Tafsiira.isDownloaded(context)) 1 else 0

    fun deleteDownloadedJsonFiles(context: Context): Boolean {
        val deleted = Tafsiira.clearCache(context)
        invalidate()
        return deleted
    }

    fun downloadSingleJsonBlocking(
        context: Context,
        fileName: String
    ): Boolean {
        if (fileName != "quran_data.json") return false
        val success = Tafsiira.downloadBlocking(context)
        if (success) invalidate(context)
        return success
    }

    fun downloadAllJsonBlocking(
        context: Context,
        onProgress: ((Int, Int, String) -> Unit)? = null
    ): Int {
        onProgress?.invoke(0, 1, "quran_data.json")

        val success = Tafsiira.downloadBlocking(context)

        if (success) {
            invalidate(context)
            onProgress?.invoke(1, 1, "quran_data.json")
            return 1
        }

        return 0
    }

    private fun clearData() {
        warnings.clear()
        arabicAyahs.clear()
        meanings.clear()
        tafsirs.clear()
        surahNames.clear()
        allAyahs.clear()
    }

    private fun loadUnifiedData(context: Context) {
        val surahs = Tafsiira.getAllSurahs(context)

        for (surah in surahs) {
            if (surah.name.isNotBlank()) {
                surahNames[surah.number] = surah.name
            }

            for (ayah in surah.ayahs) {
                val k = key(surah.number, ayah.number)

                if (ayah.arabic.isNotBlank()) {
                    arabicAyahs[k] = ayah.arabic
                }

                if (ayah.oromo.isNotBlank()) {
                    meanings[k] = ayah.oromo
                }

                if (ayah.tafsir.isNotBlank()) {
                    tafsirs[k] = ayah.tafsir
                }
            }
        }
    }

    private fun buildAyahs() {
        allAyahs.clear()

        val sorted = arabicAyahs.keys.sortedWith(
            compareBy<String> {
                it.substringBefore(":").toIntOrNull() ?: 0
            }.thenBy {
                it.substringAfter(":").toIntOrNull() ?: 0
            }
        )

        for (k in sorted) {
            val parts = k.split(":")
            if (parts.size != 2) continue

            val s = parts[0].toIntOrNull() ?: continue
            val a = parts[1].toIntOrNull() ?: continue

            allAyahs.add(
                QuranAyah(
                    surah = s,
                    ayah = a,
                    arabic = arabicAyahs[k] ?: "",
                    meaning = meanings[k] ?: "",
                    tafsir = tafsirs[k] ?: ""
                )
            )
        }
    }

    @Synchronized
    fun invalidate(context: Context? = null) {
        loaded = false
        clearData()

        if (context != null) {
            load(context)
        }
    }

    @Synchronized
    fun load(context: Context) {
        if (loaded) return

        clearData()

        try {
            loadUnifiedData(context)
            buildAyahs()
            loaded = allAyahs.isNotEmpty()

            if (!loaded) {
                warnings.add(
                    "quran_data.json keessatti data Qur'aanaa hin argamne."
                )
            }
        } catch (e: Exception) {
            warnings.add(
                "Qur'aana fe'uu keessatti dogoggora: ${e.message}"
            )
            loaded = false
        }
    }

    fun hasData(context: Context): Boolean {
        load(context)
        return allAyahs.isNotEmpty()
    }

    fun getAllAyahs(context: Context): List<QuranAyah> {
        load(context)
        return allAyahs.toList()
    }

    fun getAyah(
        context: Context,
        surah: Int,
        ayah: Int
    ): QuranAyah? {
        load(context)

        val k = key(surah, ayah)
        val arabic = arabicAyahs[k] ?: ""
        val meaning = meanings[k] ?: ""
        val tafsir = tafsirs[k] ?: ""

        if (
            arabic.isBlank() &&
            meaning.isBlank() &&
            tafsir.isBlank()
        ) return null

        return QuranAyah(
            surah,
            ayah,
            arabic,
            meaning,
            tafsir
        )
    }

    fun getAyahsForSurah(
        context: Context,
        surah: Int
    ): List<QuranAyah> {
        load(context)
        return allAyahs.filter { it.surah == surah }
    }

    fun getSurahName(context: Context, surah: Int): String {
        load(context)
        return surahNames[surah] ?: "Suuraa $surah"
    }

    fun getMeaning(
        context: Context,
        surah: Int,
        ayah: Int
    ): String {
        load(context)
        return meanings[key(surah, ayah)] ?: ""
    }

    fun getTafsir(
        context: Context,
        surah: Int,
        ayah: Int
    ): String {
        load(context)
        return tafsirs[key(surah, ayah)] ?: ""
    }

    fun getTafsirCount(context: Context): Int {
        load(context)
        return tafsirs.size
    }

    fun hasTafsir(
        context: Context,
        surah: Int,
        ayah: Int
    ): Boolean {
        load(context)
        return tafsirs[key(surah, ayah)]?.isNotBlank() == true
    }

    fun getMeaningCount(context: Context): Int {
        load(context)
        return meanings.size
    }

    fun getArabicAyahCount(context: Context): Int {
        load(context)
        return arabicAyahs.size
    }

    fun getMissingMeaningCount(context: Context): Int {
        load(context)
        return arabicAyahs.keys.count {
            meanings[it].isNullOrBlank()
        }
    }

    fun getMissingTafsirCount(context: Context): Int {
        load(context)
        return arabicAyahs.keys.count {
            tafsirs[it].isNullOrBlank()
        }
    }

    @Synchronized
    fun refreshTafsir(context: Context) {
        loaded = false
        clearData()
        Tafsiira.invalidate()
        load(context)
    }
}
