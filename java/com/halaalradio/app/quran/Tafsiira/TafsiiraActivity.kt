
package com.halaalradio.app.quran.Tafsiira

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class TafsiiraActivity : Activity() {

    private val green = Color.rgb(0, 85, 62)
    private val darkGreen = Color.rgb(0, 58, 43)
    private val gold = Color.rgb(212, 175, 55)
    private val cream = Color.rgb(250, 247, 237)
    private val white = Color.WHITE
    private val textDark = Color.rgb(40, 45, 40)
    private val grey = Color.rgb(110, 110, 110)

    private lateinit var mainLayout: LinearLayout
    private lateinit var contentLayout: LinearLayout
    private lateinit var scrollView: ScrollView
    private lateinit var statusText: TextView
    private lateinit var progressBar: ProgressBar

    private var currentSurah = 1
    private var currentAyahIndex = 0
    private var surahList: List<QuranSurah> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        createScreen()
        loadQuran()
    }

    private fun createScreen() {
        mainLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(cream)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        // HEADER
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(16), dp(15), dp(16), dp(15))
            background = roundedBackground(darkGreen, 0)
        }

        val title = TextView(this).apply {
            text = "القرآن الكريم"
            textSize = 27f
            setTextColor(gold)
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
        }

        val subtitle = TextView(this).apply {
            text = "QUR'AANA KABAJAMAA"
            textSize = 16f
            setTextColor(white)
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
        }

        val description = TextView(this).apply {
            text = "Dubbisa Qur'aanaa fi Hiika Afaan Oromoo"
            textSize = 13f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        header.addView(title)
        header.addView(subtitle)
        header.addView(description)

        mainLayout.addView(
            header,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        // STATUS
        val statusContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(8), dp(12), dp(8))
        }

        progressBar = ProgressBar(this).apply {
            visibility = View.GONE
        }

        statusText = TextView(this).apply {
            text = "Qur'aana fe'aa jira..."
            textSize = 12f
            setTextColor(grey)
            setPadding(dp(8), 0, 0, 0)
        }

        statusContainer.addView(progressBar)
        statusContainer.addView(statusText)

        mainLayout.addView(statusContainer)

        // SCROLL CONTENT
        scrollView = ScrollView(this).apply {
            isFillViewport = true
            isVerticalScrollBarEnabled = false
        }

        contentLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(5), dp(12), dp(20))
        }

        scrollView.addView(contentLayout)

        mainLayout.addView(
            scrollView,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        // FOOTER
        val footer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(8), dp(8), dp(8))
            setBackgroundColor(darkGreen)
        }

        val footerText = TextView(this).apply {
            text = "Halaal Radio • Qur'aana fi Hiika Oromoo"
            textSize = 11f
            setTextColor(gold)
            gravity = Gravity.CENTER
        }

        footer.addView(
            footerText,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        mainLayout.addView(footer)

        setContentView(mainLayout)
    }

    private fun loadQuran() {
        progressBar.visibility = View.VISIBLE
        statusText.text = "Qur'aana fe'aa jira..."

        contentLayout.removeAllViews()

        val loading = TextView(this).apply {
            text = "Qur'aana eeggadhu..."
            textSize = 17f
            setTextColor(green)
            gravity = Gravity.CENTER
            setPadding(dp(10), dp(40), dp(10), dp(40))
        }

        contentLayout.addView(loading)

        Tafsiira.load(this) { success, message ->

            progressBar.visibility = View.GONE
            statusText.text = message

            if (success) {
                surahList = Tafsiira.getAllSurahs()

                if (surahList.isEmpty()) {
                    showError("Data Qur'aanaa hin argamne.")
                } else {
                    showSurahList()
                }
            } else {
                showError(message)
            }
        }
    }

    private fun showError(message: String) {
        contentLayout.removeAllViews()

        val error = TextView(this).apply {
            text = "Qur'aana fe'uun hin danda'amne.\n\n$message"
            textSize = 16f
            setTextColor(Color.RED)
            gravity = Gravity.CENTER
            setPadding(dp(15), dp(30), dp(15), dp(20))
        }

        contentLayout.addView(error)

        val retryButton = makeButton("Irra deebi'i", green) {
            loadQuran()
        }

        contentLayout.addView(retryButton)
    }

    // ---------------- SURAH LIST ----------------

    private fun showSurahList() {
        contentLayout.removeAllViews()

        val heading = TextView(this).apply {
            text = "Suuraawwan Qur'aanaa"
            textSize = 21f
            setTextColor(darkGreen)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(15))
        }

        contentLayout.addView(heading)

        val info = TextView(this).apply {
            text = "Suuraa dubbisuu barbaaddu filadhu"
            textSize = 13f
            setTextColor(grey)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(12))
        }

        contentLayout.addView(info)

        val actionRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        val refreshButton = makeButton("Haaromsi", green) {
            refreshQuran()
        }

        val downloadButton = makeButton("Data fe'i", darkGreen) {
            downloadQuran()
        }

        actionRow.addView(
            refreshButton,
            LinearLayout.LayoutParams(0, dp(45), 1f).apply {
                setMargins(dp(3), 0, dp(3), 0)
            }
        )

        actionRow.addView(
            downloadButton,
            LinearLayout.LayoutParams(0, dp(45), 1f).apply {
                setMargins(dp(3), 0, dp(3), 0)
            }
        )

        contentLayout.addView(actionRow)

        val grid = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(15), 0, 0)
        }

        val rows = surahList.chunked(2)

        for (rowSurahs in rows) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }

            for (surah in rowSurahs) {
                val card = createSurahCard(surah)

                row.addView(
                    card,
                    LinearLayout.LayoutParams(
                        0,
                        dp(100),
                        1f
                    ).apply {
                        setMargins(dp(4), dp(4), dp(4), dp(4))
                    }
                )
            }

            if (rowSurahs.size == 1) {
                row.addView(
                    View(this),
                    LinearLayout.LayoutParams(0, dp(100), 1f)
                )
            }

            grid.addView(row)
        }

        contentLayout.addView(grid)

        scrollView.post {
            scrollView.scrollTo(0, 0)
        }
    }

    private fun createSurahCard(surah: QuranSurah): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(5), dp(8), dp(5), dp(8))
            background = roundedBackground(white, 12)
            elevation = dp(2).toFloat()
            isClickable = true
            isFocusable = true
            setOnClickListener {
                currentSurah = surah.number
                currentAyahIndex = 0
                showSurahReader()
            }
        }

        val number = TextView(this).apply {
            text = surah.number.toString()
            textSize = 13f
            setTextColor(gold)
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
        }

        val arabicName = TextView(this).apply {
            text = surah.name
            textSize = 19f
            setTextColor(green)
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
        }

        val ayahCount = TextView(this).apply {
            text = "${surah.ayahs.size} Aayata"
            textSize = 11f
            setTextColor(grey)
            gravity = Gravity.CENTER
        }

        card.addView(number)
        card.addView(arabicName)
        card.addView(ayahCount)

        return card
    }

    // ---------------- SURAH READER ----------------

    private fun showSurahReader() {
        val surah = surahList.firstOrNull {
            it.number == currentSurah
        }

        if (surah == null || surah.ayahs.isEmpty()) {
            showError("Suuraa kana keessatti aayanni hin argamne.")
            return
        }

        currentAyahIndex = currentAyahIndex.coerceIn(
            0,
            surah.ayahs.lastIndex
        )

        contentLayout.removeAllViews()

        val backButton = makeButton("← Gara Suuraawwanitti deebi'i", darkGreen) {
            showSurahList()
        }

        contentLayout.addView(backButton)

        val heading = TextView(this).apply {
            text = "سورة ${surah.name}"
            textSize = 25f
            setTextColor(green)
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(5), dp(22), dp(5), dp(8))
        }

        contentLayout.addView(heading)

        val surahInfo = TextView(this).apply {
            text = "Suuraa ${surah.number} • Aayata ${surah.ayahs.size}"
            textSize = 13f
            setTextColor(grey)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(15))
        }

        contentLayout.addView(surahInfo)

        val ayah = surah.ayahs[currentAyahIndex]

        val ayahNumber = TextView(this).apply {
            text = "Aayata ${ayah.number}"
            textSize = 15f
            setTextColor(gold)
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(8), 0, dp(12))
        }

        contentLayout.addView(ayahNumber)

        // ARABIC TEXT CARD
        val arabicCard = createContentCard()

        val arabicLabel = makeLabel("QUR'AANA ARABIFFAA")

        val arabicText = TextView(this).apply {
            text = ayah.arabic
            textSize = 27f
            setTextColor(darkGreen)
            gravity = Gravity.CENTER
            textDirection = View.TEXT_DIRECTION_RTL
            typeface = Typeface.create(
                "serif",
                Typeface.NORMAL
            )
            setLineSpacing(dp(10).toFloat(), 1.1f)
            setPadding(dp(8), dp(18), dp(8), dp(18))
        }

        arabicCard.addView(arabicLabel)
        arabicCard.addView(arabicText)

        contentLayout.addView(arabicCard)

        // OROMO MEANING CARD
        val meaningCard = createContentCard()

        val meaningLabel = makeLabel("HIIKA AFAAN OROMOO")

        val meaningText = TextView(this).apply {
            text = if (ayah.oromo.isNotBlank()) {
                ayah.oromo
            } else {
                "Hiikni aayata kanaa hin jiru."
            }

            textSize = 17f
            setTextColor(textDark)
            gravity = Gravity.START
            setLineSpacing(dp(5).toFloat(), 1.15f)
            setPadding(dp(8), dp(12), dp(8), dp(12))
        }

        meaningCard.addView(meaningLabel)
        meaningCard.addView(meaningText)

        contentLayout.addView(meaningCard)

        // TAFSIR CARD
        if (ayah.tafsir.isNotBlank()) {
            val tafsirCard = createContentCard()

            val tafsirLabel = makeLabel("TAFSIIRA")

            val tafsirText = TextView(this).apply {
                text = ayah.tafsir
                textSize = 16f
                setTextColor(textDark)
                gravity = Gravity.START
                setLineSpacing(dp(5).toFloat(), 1.15f)
                setPadding(dp(8), dp(12), dp(8), dp(12))
            }

            tafsirCard.addView(tafsirLabel)
            tafsirCard.addView(tafsirText)

            contentLayout.addView(tafsirCard)
        }

        // NAVIGATION
        val navigation = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(15), 0, dp(15))
        }

        val previousButton = makeButton("← Duraa", green) {
            moveAyah(-1)
        }

        val nextButton = makeButton("Itti aanu →", green) {
            moveAyah(1)
        }

        previousButton.isEnabled =
            currentAyahIndex > 0 ||
            currentSurah > (surahList.minOfOrNull { it.number } ?: 1)

        nextButton.isEnabled =
            currentAyahIndex < surah.ayahs.lastIndex ||
            currentSurah < (surahList.maxOfOrNull { it.number } ?: 114)

        navigation.addView(
            previousButton,
            LinearLayout.LayoutParams(0, dp(48), 1f).apply {
                setMargins(dp(4), 0, dp(4), 0)
            }
        )

        navigation.addView(
            nextButton,
            LinearLayout.LayoutParams(0, dp(48), 1f).apply {
                setMargins(dp(4), 0, dp(4), 0)
            }
        )

        contentLayout.addView(navigation)

        val counter = TextView(this).apply {
            text = "${currentAyahIndex + 1} / ${surah.ayahs.size}"
            textSize = 13f
            setTextColor(grey)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(15))
        }

        contentLayout.addView(counter)

        statusText.text =
            "Suuraa ${surah.number} • Aayata ${ayah.number}"

        scrollView.post {
            scrollView.scrollTo(0, 0)
        }
    }

    private fun moveAyah(direction: Int) {
        val current = surahList.firstOrNull {
            it.number == currentSurah
        } ?: return

        val newIndex = currentAyahIndex + direction

        if (newIndex in current.ayahs.indices) {
            currentAyahIndex = newIndex
            showSurahReader()
            return
        }

        val currentPosition = surahList.indexOfFirst {
            it.number == currentSurah
        }

        val nextPosition = currentPosition + direction

        if (nextPosition !in surahList.indices) {
            Toast.makeText(
                this,
                "Aayata dabalataa hin jiru.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val nextSurah = surahList[nextPosition]

        if (nextSurah.ayahs.isEmpty()) {
            Toast.makeText(
                this,
                "Suuraa itti aanu keessatti aayanni hin jiru.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        currentSurah = nextSurah.number

        currentAyahIndex = if (direction > 0) {
            0
        } else {
            nextSurah.ayahs.lastIndex
        }

        showSurahReader()
    }

    // ---------------- REFRESH ----------------

    private fun refreshQuran() {
        progressBar.visibility = View.VISIBLE
        statusText.text = "Data haaromsaa jira..."

        contentLayout.removeAllViews()

        Thread {
            val deleted = Tafsiira.clearCache(this)

            runOnUiThread {
                if (deleted) {
                    surahList = emptyList()
                    loadQuran()
                } else {
                    progressBar.visibility = View.GONE
                    statusText.text = "Cache haquun hin danda'amne."
                    Toast.makeText(
                        this,
                        "Data duraanii haquun hin danda'amne.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }.start()
    }

    // ---------------- DOWNLOAD ----------------

    private fun downloadQuran() {
        progressBar.visibility = View.VISIBLE
        statusText.text = "Qur'aana GitHub irraa buusaa jira..."

        contentLayout.removeAllViews()

        Tafsiira.clearCache(this)

        Tafsiira.load(this) { success, message ->
            progressBar.visibility = View.GONE
            statusText.text = message

            if (success) {
                surahList = Tafsiira.getAllSurahs()
                showSurahList()

                Toast.makeText(
                    this,
                    "Qur'aanni buufameera.",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                showError(message)
            }
        }
    }

    // ---------------- UI HELPERS ----------------

    private fun createContentCard(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(14), dp(14), dp(14))
            background = roundedBackground(white, 13)
            elevation = dp(2).toFloat()

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, dp(6), 0, dp(8))
            }
        }
    }

    private fun makeLabel(value: String): TextView {
        return TextView(this).apply {
            text = value
            textSize = 13f
            setTextColor(green)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, dp(5), 0, dp(5))
        }
    }

    private fun makeButton(
        label: String,
        color: Int,
        action: () -> Unit
    ): Button {
        return Button(this).apply {
            text = label
            textSize = 12f
            setTextColor(white)
            isAllCaps = false
            background = roundedBackground(color, 10)
            setPadding(dp(8), dp(5), dp(8), dp(5))
            setOnClickListener {
                action()
            }
        }
    }

    private fun roundedBackground(
        color: Int,
        radius: Int
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            if (color == white) {
                setStroke(dp(1), Color.rgb(230, 225, 210))
            }
        }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
