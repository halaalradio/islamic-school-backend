
package com.halaalradio.app.quran.Tafsiira

import android.content.Context
import android.os.Handler
import android.os.Looper
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets
import java.util.concurrent.Executors

data class QuranAyah(
    val number: Int,
    val arabic: String,
    val oromo: String,
    val tafsir: String = ""
)

data class QuranSurah(
    val number: Int,
    val name: String,
    val ayahs: List<QuranAyah>
)

object Tafsiira {

    private const val CACHE_FILE = "quran_data.json"

    private const val DATA_URL =
        "https://raw.githubusercontent.com/halaalradio/halaalislamicschool/main/quran_data.json"

    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    @Volatile
    private var surahList: List<QuranSurah> = emptyList()

    @Volatile
    private var loaded = false

    fun getLocalFile(context: Context): File =
        File(context.applicationContext.filesDir, CACHE_FILE)

    private fun parseJson(json: String): List<QuranSurah> {
        val root = JSONObject(json)
        val array = root.getJSONArray("surahs")
        val result = mutableListOf<QuranSurah>()

        for (i in 0 until array.length()) {
            val surahObject = array.getJSONObject(i)
            val number = surahObject.getInt("number")
            val name = surahObject.optString("name", "")
            val ayahArray = surahObject.getJSONArray("ayahs")
            val ayahs = mutableListOf<QuranAyah>()

            for (j in 0 until ayahArray.length()) {
                val item = ayahArray.getJSONObject(j)

                ayahs.add(
                    QuranAyah(
                        number = item.getInt("number"),
                        arabic = item.optString("text", ""),
                        oromo = item.optString("oromo", ""),
                        tafsir = item.optString("tafsir", "")
                    )
                )
            }

            result.add(
                QuranSurah(
                    number = number,
                    name = name,
                    ayahs = ayahs
                )
            )
        }

        if (result.isEmpty()) {
            throw Exception("Qur'aana keessaa suuraawwan hin argamne.")
        }

        return result.sortedBy { it.number }
    }

    @Synchronized
    private fun setJson(json: String) {
        surahList = parseJson(json)
        loaded = surahList.isNotEmpty()
    }

    @Synchronized
    fun invalidate() {
        surahList = emptyList()
        loaded = false
    }

    fun isDownloaded(context: Context): Boolean {
        val file = getLocalFile(context)
        if (!file.exists() || file.length() <= 0L) return false

        return try {
            parseJson(file.readText(StandardCharsets.UTF_8))
            true
        } catch (_: Exception) {
            false
        }
    }

    fun clearCache(context: Context): Boolean {
        val file = getLocalFile(context)
        val deleted = !file.exists() || file.delete()
        invalidate()
        return deleted
    }

    private fun downloadJson(): String {
        val connection = URL(DATA_URL)
            .openConnection() as HttpURLConnection

        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 20000
            connection.readTimeout = 30000
            connection.instanceFollowRedirects = true
            connection.setRequestProperty(
                "User-Agent",
                "HalaalRadio-Android"
            )

            val response = connection.responseCode

            if (response != HttpURLConnection.HTTP_OK) {
                throw Exception("GitHub HTTP error: $response")
            }

            return connection.inputStream
                .bufferedReader(StandardCharsets.UTF_8)
                .use { it.readText() }

        } finally {
            connection.disconnect()
        }
    }

    private fun saveJson(context: Context, json: String) {
        val file = getLocalFile(context)
        val temp = File(file.parentFile, "$CACHE_FILE.tmp")

        temp.writeText(json, StandardCharsets.UTF_8)

        if (!temp.renameTo(file)) {
            temp.copyTo(file, overwrite = true)
            temp.delete()
        }
    }

    // QuranDownloadManager irraa waamama.
    fun downloadBlocking(context: Context): Boolean {
        return try {
            val appContext = context.applicationContext
            val json = downloadJson()
            val parsed = parseJson(json)

            saveJson(appContext, json)

            synchronized(this) {
                surahList = parsed
                loaded = true
            }

            true
        } catch (_: Exception) {
            false
        }
    }

    // Cache local ykn assets keessaa data dubbisa.
    @Synchronized
    fun loadLocal(context: Context): Boolean {
        if (loaded && surahList.isNotEmpty()) return true

        val appContext = context.applicationContext
        val file = getLocalFile(appContext)

        try {
            if (file.exists() && file.length() > 0L) {
                setJson(file.readText(StandardCharsets.UTF_8))
                return loaded
            }
        } catch (_: Exception) {
            file.delete()
        }

        try {
            val json = appContext.assets.open(CACHE_FILE)
                .bufferedReader(StandardCharsets.UTF_8)
                .use { it.readText() }

            setJson(json)
            return loaded
        } catch (_: Exception) {
            return false
        }
    }

    fun load(
        context: Context,
        onResult: (Boolean, String) -> Unit
    ) {
        if (loaded && surahList.isNotEmpty()) {
            mainHandler.post {
                onResult(true, "Qur'aanni duraan fe'ameera.")
            }
            return
        }

        val appContext = context.applicationContext

        executor.execute {
            try {
                if (loadLocal(appContext)) {
                    mainHandler.post {
                        onResult(
                            true,
                            "Qur'aanni local irraa fe'ameera."
                        )
                    }
                    return@execute
                }

                val json = downloadJson()
                val parsed = parseJson(json)

                saveJson(appContext, json)

                synchronized(this) {
                    surahList = parsed
                    loaded = true
                }

                mainHandler.post {
                    onResult(
                        true,
                        "Qur'aanni GitHub irraa buufamee kuufameera."
                    )
                }

            } catch (e: Exception) {
                mainHandler.post {
                    onResult(
                        false,
                        e.message ?: "Qur'aana fe'uu hin dandeenye."
                    )
                }
            }
        }
    }

    fun getAllSurahs(context: Context): List<QuranSurah> {
        loadLocal(context)
        return surahList
    }

    fun getAllSurahs(): List<QuranSurah> = surahList

    fun getAllTafsiira(context: Context): Map<String, String> {
        val result = mutableMapOf<String, String>()

        for (surah in getAllSurahs(context)) {
            for (ayah in surah.ayahs) {
                if (ayah.tafsir.isNotBlank()) {
                    result["${surah.number}:${ayah.number}"] =
                        ayah.tafsir
                }
            }
        }

        return result
    }

    fun getSurah(surahNumber: Int): QuranSurah? =
        surahList.firstOrNull { it.number == surahNumber }

    fun getAyah(
        surahNumber: Int,
        ayahNumber: Int
    ): QuranAyah? =
        getSurah(surahNumber)
            ?.ayahs
            ?.firstOrNull { it.number == ayahNumber }

    fun getAyahCount(surahNumber: Int): Int =
        getSurah(surahNumber)?.ayahs?.size ?: 0

    fun isLoaded(): Boolean = loaded
}
