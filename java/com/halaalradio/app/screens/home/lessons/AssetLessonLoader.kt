package com.halaalradio.app.screens.home.lessons

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object AssetLessonLoader {

    data class LoadedLesson(
        val title: String,
        val body: String
    )

    private val cardFileMap: Map<String, List<String>> = mapOf(
        "taharah" to listOf("taharah_data.json"),
        "wudu" to listOf("wudu_data.json"),
        "wuduu" to listOf("wudu_data.json"),
        "salaata" to listOf("salaata_data.json"),
        "zikr" to listOf("zikri.json"),
        "zikrii" to listOf("zikri.json"),
        "gaa'ila" to listOf("husband_issues.json", "wife_issues.json", "mahri.json"),
        "gaaila" to listOf("husband_issues.json", "wife_issues.json", "mahri.json"),
        "aqiidaa" to listOf("aqiidaa_islaamaa.json")
    )

    fun loadForTileText(context: Context, tileText: String, index: Int): LoadedLesson {
        val normalized = tileText.lowercase()

        // Kaardii Zakaa / Herrega Zakaa yoo ta'e salaata_data.json irratti hin kufin
        if (normalized.contains("zakaa") || normalized.contains("herrega")) {
            val zakaaFromAsset = parseAssetJsonIfExists(context, "zakaa_data.json")
            if (zakaaFromAsset.isNotBlank()) {
                return LoadedLesson("Zakaa (Herrega Zakaa)", zakaaFromAsset)
            }
            return LoadedLesson(
                "Zakaa (Herrega Zakaa)",
                "Herrega Zakaa (Zakaa Calculator) asitti qindaa'uu danda'a.\n\n" +
                "• Qabeenya waggaa guute (Nisaab gahu) irraa 2.5% (1/40) herrega.\n" +
                "• Maallaqa harkaa/baankii, warqee, meetii fi daldalaaf."
            )
        }

        val matchedFiles = cardFileMap.entries.firstOrNull { (key, _) ->
            normalized.contains(key)
        }?.value

        if (matchedFiles != null) {
            val combined = StringBuilder()
            for (fileName in matchedFiles) {
                val parsed = parseAssetJsonIfExists(context, fileName)
                if (parsed.isNotBlank()) {
                    if (combined.isNotEmpty()) combined.append("\n\n────────────────────\n\n")
                    if (matchedFiles.size > 1) {
                        combined.append("📌 ${formatFileTitle(fileName)}\n\n")
                    }
                    combined.append(parsed)
                }
            }
            if (combined.isNotBlank()) {
                val cleanTitle = extractCleanTitle(tileText, index)
                return LoadedLesson(cleanTitle, combined.toString())
            }
        }

        val fallbackTitle = extractCleanTitle(tileText, index)
        return LoadedLesson(
            fallbackTitle,
            "Qabiyyeen JSON \"$fallbackTitle\" hin argamne."
        )
    }

    private fun parseAssetJsonIfExists(context: Context, fileName: String): String {
        return try {
            val raw = context.assets.open(fileName).bufferedReader().use { it.readText() }.trim()
            if (raw.isEmpty()) return ""
            when {
                raw.startsWith("{") -> formatJsonObject(JSONObject(raw), 0)
                raw.startsWith("[") -> formatJsonArray(JSONArray(raw), 0)
                else -> raw
            }
        } catch (_: Exception) {
            ""
        }
    }

    private fun formatJsonObject(obj: JSONObject, indent: Int): String {
        val sb = StringBuilder()
        val pad = "  ".repeat(indent)
        val keys = obj.keys()

        while (keys.hasNext()) {
            val key = keys.next()
            val value = obj.opt(key)
            val label = formatKeyLabel(key)

            when (value) {
                null, JSONObject.NULL -> Unit
                is JSONObject -> {
                    val inner = formatJsonObject(value, indent + 1)
                    if (inner.isNotBlank()) {
                        if (sb.isNotEmpty()) sb.append("\n\n")
                        sb.append("$pad• $label:\n$inner")
                    }
                }
                is JSONArray -> {
                    val inner = formatJsonArray(value, indent + 1)
                    if (inner.isNotBlank()) {
                        if (sb.isNotEmpty()) sb.append("\n\n")
                        sb.append("$pad• $label:\n$inner")
                    }
                }
                else -> {
                    val textVal = value.toString().trim()
                    if (textVal.isNotEmpty()) {
                        if (sb.isNotEmpty()) sb.append("\n")
                        if (isTitleKey(key)) {
                            sb.append("$pad**$textVal**")
                        } else {
                            sb.append("$pad• $label: $textVal")
                        }
                    }
                }
            }
        }
        return sb.toString()
    }

    private fun formatJsonArray(arr: JSONArray, indent: Int): String {
        val sb = StringBuilder()
        val pad = "  ".repeat(indent)

        for (i in 0 until arr.length()) {
            val item = arr.opt(i)
            when (item) {
                null, JSONObject.NULL -> Unit
                is JSONObject -> {
                    val formatted = formatJsonObject(item, indent + 1)
                    if (formatted.isNotBlank()) {
                        if (sb.isNotEmpty()) sb.append("\n\n")
                        sb.append("$pad${i + 1}. \n$formatted")
                    }
                }
                is JSONArray -> {
                    val formatted = formatJsonArray(item, indent + 1)
                    if (formatted.isNotBlank()) {
                        if (sb.isNotEmpty()) sb.append("\n")
                        sb.append(formatted)
                    }
                }
                else -> {
                    val textVal = item.toString().trim()
                    if (textVal.isNotEmpty()) {
                        if (sb.isNotEmpty()) sb.append("\n")
                        sb.append("$pad• $textVal")
                    }
                }
            }
        }
        return sb.toString()
    }

    private fun isTitleKey(key: String): Boolean {
        val k = key.lowercase()
        return k == "title" || k == "name" || k == "mata_duree" || k == "heading"
    }

    private fun formatKeyLabel(key: String): String {
        return key.replace("_", " ")
            .replace("-", " ")
            .split(" ")
            .filter { it.isNotBlank() }
            .joinToString(" ") { part ->
                part.replaceFirstChar { ch -> if (ch.isLowerCase()) ch.titlecase() else ch.toString() }
            }
    }

    private fun formatFileTitle(fileName: String): String {
        return fileName.removeSuffix(".json")
            .replace("_", " ")
            .split(" ")
            .filter { it.isNotBlank() }
            .joinToString(" ") { part ->
                part.replaceFirstChar { ch -> if (ch.isLowerCase()) ch.titlecase() else ch.toString() }
            }
    }

    private fun extractCleanTitle(rawText: String, index: Int): String {
        val cleaned = rawText
            .replace(Regex("[\\p{So}\\p{Cn}]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        return if (cleaned.isNotBlank()) cleaned else "Barnoota ${index + 1}"
    }
}
