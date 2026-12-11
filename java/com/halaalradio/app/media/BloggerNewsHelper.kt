
package com.halaalradio.app.media

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.browser.customtabs.CustomTabColorSchemeParams
import androidx.browser.customtabs.CustomTabsIntent
import com.bumptech.glide.Glide
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

object BloggerNewsHelper {

    data class MediaFeedItem(
        val title: String,
        val link: String,
        val date: String = "",
        val imageUrl: String = ""
    )

    // =========================================
    // HALAAL MEDIA PROFESSIONAL NEWS THEME
    // =========================================

    private val darkGreen = Color.rgb(0, 35, 24)
    private val cardGreen = Color.rgb(0, 53, 36)
    private val headerGreen = Color.rgb(0, 75, 49)
    private val lightGreen = Color.rgb(9, 91, 61)
    private val tickerGreen = Color.rgb(0, 27, 19)

    private val gold = Color.rgb(255, 215, 55)
    private val cream = Color.rgb(255, 250, 232)
    private val muted = Color.rgb(194, 214, 201)

    private val red = Color.rgb(215, 30, 42)
    private val darkRed = Color.rgb(115, 12, 20)

    private const val BLOG_URL =
        "https://halaalmedia.blogspot.com/feeds/posts/default?alt=json"

    private const val PREFS = "halaal_news_cache"
    private const val CACHE_KEY = "cached_news"

    private val executor = Executors.newSingleThreadExecutor()

    @Volatile
    private var cachedNewsItems: List<MediaFeedItem> = emptyList()

    private var refreshHandler: Handler? = null
    private var refreshRunnable: Runnable? = null

    // =========================================
    // DESIGN HELPERS
    // =========================================

    private fun dp(context: Context, value: Int): Int {
        return (
            value * context.resources.displayMetrics.density
        ).toInt()
    }

    private fun rounded(
        context: Context,
        color: Int,
        radius: Int = 12,
        strokeColor: Int = Color.TRANSPARENT,
        strokeWidth: Int = 0
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(context, radius).toFloat()

            if (strokeWidth > 0) {
                setStroke(dp(context, strokeWidth), strokeColor)
            }
        }
    }

    private fun gradient(
        context: Context,
        colors: IntArray,
        radius: Int = 16,
        strokeColor: Int = Color.TRANSPARENT
    ): GradientDrawable {
        return GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            colors
        ).apply {
            cornerRadius = dp(context, radius).toFloat()

            if (strokeColor != Color.TRANSPARENT) {
                setStroke(dp(context, 1), strokeColor)
            }
        }
    }

    private fun makeText(
        context: Context,
        text: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ): TextView {
        return TextView(context).apply {
            this.text = text
            textSize = size
            setTextColor(color)

            typeface = if (bold) {
                Typeface.create("sans-serif", Typeface.BOLD)
            } else {
                Typeface.create("sans-serif", Typeface.NORMAL)
            }

            includeFontPadding = true
        }
    }

    private fun space(
        context: Context,
        height: Int
    ): View {
        return View(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                1,
                dp(context, height)
            )
        }
    }

    private fun addDivider(
        context: Context,
        parent: LinearLayout
    ) {
        parent.addView(
            View(context).apply {
                setBackgroundColor(
                    Color.argb(75, 255, 215, 55)
                )
            },
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(context, 1)
            )
        )
    }

    private fun loadNewsImage(
        context: Context,
        imageView: ImageView,
        imageUrl: String
    ) {
        if (imageUrl.isBlank()) {
            imageView.setImageDrawable(null)
            imageView.setBackground(
                gradient(
                    context,
                    intArrayOf(headerGreen, darkGreen),
                    10
                )
            )
            return
        }

        Glide.with(context)
            .load(imageUrl)
            .centerCrop()
            .placeholder(
                rounded(context, headerGreen, 10)
            )
            .error(
                rounded(context, darkGreen, 10)
            )
            .into(imageView)
    }

    private fun formatDate(date: String): String {
        if (date.isBlank()) return "HALAAL MEDIA"

        return try {
            date.take(10)
        } catch (_: Exception) {
            date
        }
    }

    private fun languageText(
        language: String,
        om: String,
        en: String,
        ar: String
    ): String {
        return when (language) {
            "ar" -> ar
            "en" -> en
            else -> om
        }
    }

    // =========================================
    // 1. SAVE NEWS CACHE
    // =========================================

    private fun saveCache(context: Context) {
        try {
            val array = JSONArray()

            cachedNewsItems.forEach { item ->
                val obj = JSONObject().apply {
                    put("title", item.title)
                    put("link", item.link)
                    put("date", item.date)
                    put("imageUrl", item.imageUrl)
                }

                array.put(obj)
            }

            context.getSharedPreferences(
                PREFS,
                Context.MODE_PRIVATE
            ).edit()
                .putString(CACHE_KEY, array.toString())
                .apply()

            if (cachedNewsItems.isNotEmpty()) {
                BreakingNewsHelper.saveBreakingNews(
                    context,
                    cachedNewsItems.first()
                )
            }

        } catch (e: Exception) {
            Log.e("BloggerNews", "Cache save error", e)
        }
    }

    // =========================================
    // 2. LOAD OFFLINE CACHE
    // =========================================

    private fun loadCache(context: Context) {
        try {
            val json = context.getSharedPreferences(
                PREFS,
                Context.MODE_PRIVATE
            ).getString(CACHE_KEY, null) ?: return

            val array = JSONArray(json)
            val list = mutableListOf<MediaFeedItem>()

            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)

                list.add(
                    MediaFeedItem(
                        title = obj.optString("title"),
                        link = obj.optString("link"),
                        date = obj.optString("date"),
                        imageUrl = obj.optString("imageUrl")
                    )
                )
            }

            cachedNewsItems = list

        } catch (e: Exception) {
            Log.e("BloggerNews", "Cache load error", e)
        }
    }

    // =========================================
    // 3. FETCH BLOGGER NEWS
    // =========================================

    private fun fetchFromBlogger(): List<MediaFeedItem> {

        val connection =
            URL(BLOG_URL).openConnection() as HttpURLConnection

        return try {

            connection.requestMethod = "GET"
            connection.connectTimeout = 10000
            connection.readTimeout = 10000

            connection.setRequestProperty(
                "User-Agent",
                "Mozilla/5.0 (Android) HalaalRadioFM/1.0"
            )

            if (
                connection.responseCode !=
                HttpURLConnection.HTTP_OK
            ) {
                return emptyList()
            }

            val jsonString = connection.inputStream
                .bufferedReader()
                .use { it.readText() }

            val root = JSONObject(jsonString)
            val feed = root.getJSONObject("feed")

            val entries = feed.optJSONArray("entry")
                ?: return emptyList()

            val result = mutableListOf<MediaFeedItem>()

            for (i in 0 until entries.length()) {

                val entry = entries.getJSONObject(i)

                val title = entry.optJSONObject("title")
                    ?.optString("\$t") ?: ""

                var link = ""

                val links = entry.optJSONArray("link")

                if (links != null) {
                    for (j in 0 until links.length()) {

                        val obj = links.getJSONObject(j)

                        if (obj.optString("rel") == "alternate") {
                            link = obj.optString("href")
                            break
                        }
                    }
                }

                val content =
                    entry.optJSONObject("content")
                        ?.optString("\$t")
                        ?: entry.optJSONObject("summary")
                            ?.optString("\$t")
                        ?: ""

                val imageUrl = Regex(
                    """<img[^>]+src=["']([^"']+)["'][^>]*>""",
                    RegexOption.IGNORE_CASE
                ).find(content)?.groupValues?.get(1) ?: ""

                val date = entry.optJSONObject("published")
                    ?.optString("\$t") ?: ""

                if (
                    title.isNotBlank() &&
                    link.isNotBlank()
                ) {
                    result.add(
                        MediaFeedItem(
                            title = title,
                            link = link,
                            date = date,
                            imageUrl = imageUrl
                        )
                    )
                }
            }

            result

        } finally {
            connection.disconnect()
        }
    }

    // =========================================
    // 4. GET LATEST NEWS
    // =========================================

    fun getLatestNews(
        context: Context
    ): MediaFeedItem? {

        if (cachedNewsItems.isEmpty()) {
            loadCache(context)
        }

        return cachedNewsItems.firstOrNull()
    }

    fun getAllNews(
        context: Context
    ): List<MediaFeedItem> {

        if (cachedNewsItems.isEmpty()) {
            loadCache(context)
        }

        return cachedNewsItems
    }

    // =========================================
    // 5. FETCH AND UPDATE NEWS TICKER
    // =========================================

    fun fetchNews(
        tvLatestNews: TextView,
        language: String,
        onLoaded: (() -> Unit)? = null
    ) {

        val context = tvLatestNews.context.applicationContext

        if (cachedNewsItems.isEmpty()) {
            loadCache(context)
        }

        updateMarquee(tvLatestNews, language)

        onLoaded?.invoke()

        executor.execute {

            try {

                val result = fetchFromBlogger()

                if (result.isNotEmpty()) {
                    cachedNewsItems = result
                    saveCache(context)
                }

                tvLatestNews.post {

                    updateMarquee(
                        tvLatestNews,
                        language
                    )

                    onLoaded?.invoke()
                }

            } catch (e: Exception) {

                Log.e(
                    "BloggerNews",
                    "News refresh failed",
                    e
                )

                tvLatestNews.post {
                    updateMarquee(
                        tvLatestNews,
                        language
                    )

                    onLoaded?.invoke()
                }
            }
        }
    }

    private fun updateMarquee(
        textView: TextView,
        language: String
    ) {

        val fallback = languageText(
            language,
            "🔴 Oduu haaraa Halaal Media",
            "🔴 Latest Halaal Media News",
            "🔴 آخر أخبار حلال ميديا"
        )

        val text = if (cachedNewsItems.isNotEmpty()) {

            cachedNewsItems.joinToString("     •     ") {
                "🔴 ${it.title}"
            }

        } else {
            fallback
        }

        textView.apply {

            this.text = "$text     •     "

            setSingleLine(true)

            ellipsize = TextUtils.TruncateAt.MARQUEE

            isFocusable = true
            isFocusableInTouchMode = true
            isSelected = true

            marqueeRepeatLimit = -1

            setHorizontallyScrolling(true)
        }
    }

    // =========================================
    // 6. AUTOMATIC NEWS REFRESH
    // =========================================

    fun startAutoRefresh(
        tvLatestNews: TextView,
        language: String,
        onRefreshed: (() -> Unit)? = null
    ) {

        stopAutoRefresh()

        val handler = Handler(Looper.getMainLooper())

        val runnable = object : Runnable {

            override fun run() {

                fetchNews(tvLatestNews, language) {
                    onRefreshed?.invoke()
                }

                handler.postDelayed(
                    this,
                    15 * 60 * 1000L
                )
            }
        }

        refreshHandler = handler
        refreshRunnable = runnable

        handler.post(runnable)
    }

    fun stopAutoRefresh() {

        refreshRunnable?.let {
            refreshHandler?.removeCallbacks(it)
        }

        refreshRunnable = null
        refreshHandler = null
    }

    // =========================================
    // 7. OPEN NEWS IN BROWSER
    // =========================================

    fun openMediaUrl(
        context: Context,
        url: String
    ) {

        if (url.isBlank()) {

            Toast.makeText(
                context,
                "Link kana banuun hin danda'amne.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        try {

            val colorScheme =
                CustomTabColorSchemeParams.Builder()
                    .setToolbarColor(headerGreen)
                    .build()

            val customTabs =
                CustomTabsIntent.Builder()
                    .setDefaultColorSchemeParams(colorScheme)
                    .setShowTitle(true)
                    .build()

            customTabs.launchUrl(
                context,
                Uri.parse(url)
            )

        } catch (_: Exception) {

            try {

                context.startActivity(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse(url)
                    ).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                )

            } catch (_: Exception) {

                Toast.makeText(
                    context,
                    "Link kana banuun hin danda'amne.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    // =========================================
    // 8. PROFESSIONAL FULL ARTICLE VIEW
    // =========================================

    fun showLargeArticleView(
        context: Context,
        item: MediaFeedItem,
        language: String = "om"
    ) {

        val rootLayout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(darkGreen)
        }

        // TOP BAR

        val topBar = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL

            setPadding(
                dp(context, 12),
                dp(context, 12),
                dp(context, 12),
                dp(context, 12)
            )

            background = gradient(
                context,
                intArrayOf(headerGreen, darkGreen),
                0
            )
        }

        val btnBack = TextView(context).apply {
            text = "‹"
            textSize = 34f
            setTextColor(cream)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER

            setPadding(
                dp(context, 8),
                0,
                dp(context, 8),
                0
            )
        }

        val headerCol = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }

        val siteTitle = makeText(
            context,
            "HALAAL MEDIA",
            15f,
            cream,
            true
        )

        val siteSubtitle = makeText(
            context,
            languageText(
                language,
                "ODUU GUUTUU",
                "FULL NEWS ARTICLE",
                "تفاصيل الخبر"
            ),
            9f,
            gold,
            true
        )

        headerCol.addView(siteTitle)
        headerCol.addView(siteSubtitle)

        val btnOpenBrowser = TextView(context).apply {

            text = languageText(
                language,
                "BANI ↗",
                "OPEN ↗",
                "فتح ↗"
            )

            textSize = 11f
            setTextColor(darkGreen)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER

            background = rounded(
                context,
                gold,
                8
            )

            setPadding(
                dp(context, 11),
                dp(context, 8),
                dp(context, 11),
                dp(context, 8)
            )
        }

        topBar.addView(btnBack)

        topBar.addView(
            headerCol,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )

        topBar.addView(btnOpenBrowser)

        // SCROLL AREA

        val scroll = ScrollView(context).apply {
            isFillViewport = true
            setBackgroundColor(darkGreen)
        }

        val contentCol = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL

            setPadding(
                dp(context, 15),
                dp(context, 15),
                dp(context, 15),
                dp(context, 30)
            )
        }

        // ARTICLE CARD

        val articleCard = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL

            background = gradient(
                context,
                intArrayOf(cardGreen, darkGreen),
                17,
                Color.rgb(111, 105, 46)
            )

            setPadding(
                dp(context, 12),
                dp(context, 12),
                dp(context, 12),
                dp(context, 16)
            )
        }

        // CATEGORY

        val category = TextView(context).apply {
            text = "●  HALAAL MEDIA  •  NEWS"
            textSize = 10f
            setTextColor(gold)
            typeface = Typeface.DEFAULT_BOLD
            letterSpacing = 0.06f

            setPadding(
                0,
                0,
                0,
                dp(context, 10)
            )
        }

        // HERO IMAGE

        val imageFrame = FrameLayout(context).apply {
            background = rounded(
                context,
                headerGreen,
                12
            )
            clipToOutline = true
        }

        val heroImage = ImageView(context).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            setBackgroundColor(headerGreen)
            contentDescription = item.title
        }

        imageFrame.addView(
            heroImage,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                dp(context, 225)
            )
        )

        loadNewsImage(
            context,
            heroImage,
            item.imageUrl
        )

        // BREAKING LABEL

        val badge = TextView(context).apply {
            text = languageText(
                language,
                "ODUU HAARAA",
                "LATEST NEWS",
                "أحدث الأخبار"
            )

            textSize = 9f
            setTextColor(cream)
            typeface = Typeface.DEFAULT_BOLD

            background = rounded(
                context,
                red,
                5
            )

            setPadding(
                dp(context, 9),
                dp(context, 5),
                dp(context, 9),
                dp(context, 5)
            )
        }

        // ARTICLE TITLE

        val bigTitle = makeText(
            context,
            item.title,
            23f,
            gold,
            true
        ).apply {

            setPadding(
                0,
                dp(context, 15),
                0,
                dp(context, 10)
            )

            setLineSpacing(
                dp(context, 3).toFloat(),
                1.05f
            )
        }

        // DATE

        val dateText = makeText(
            context,
            "◷  ${formatDate(item.date)}   •   HALAAL MEDIA",
            11f,
            muted,
            true
        ).apply {
            setPadding(
                0,
                0,
                0,
                dp(context, 13)
            )
        }

        // ARTICLE INFORMATION

        val articleInfo = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL

            background = rounded(
                context,
                Color.rgb(0, 70, 47),
                10
            )

            setPadding(
                dp(context, 12),
                dp(context, 12),
                dp(context, 12),
                dp(context, 12)
            )
        }

        val infoTitle = makeText(
            context,
            languageText(
                language,
                "WAA'EE ODUU KANAA",
                "ABOUT THIS NEWS",
                "حول هذا الخبر"
            ),
            11f,
            gold,
            true
        )

        val infoDescription = makeText(
            context,
            languageText(
                language,
                "Oduu kana guutummaatti dubbisuuf button BANI jedhu tuqi. Odeeffannoon bal'aan fi maddi oduu marsariitii Halaal Media irratti argama.",
                "Open the original Halaal Media article to read the complete report and its source.",
                "افتح المقال الأصلي لقراءة الخبر كاملاً ومصدره."
            ),
            13f,
            cream
        ).apply {
            setLineSpacing(
                dp(context, 4).toFloat(),
                1.05f
            )
        }

        articleInfo.addView(infoTitle)
        articleInfo.addView(space(context, 7))
        articleInfo.addView(infoDescription)

        // OPEN ARTICLE BUTTON

        val openButton = TextView(context).apply {
            text = languageText(
                language,
                "ODEEFFANNOO GUUTUU DUBBISI  ↗",
                "READ FULL ARTICLE  ↗",
                "اقرأ الخبر كاملاً  ↗"
            )

            textSize = 13f
            setTextColor(darkGreen)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER

            background = rounded(
                context,
                gold,
                10
            )

            setPadding(
                dp(context, 15),
                dp(context, 14),
                dp(context, 15),
                dp(context, 14)
            )
        }

        articleCard.addView(category)

        articleCard.addView(imageFrame)

        articleCard.addView(space(context, 10))

        articleCard.addView(badge)

        articleCard.addView(bigTitle)

        articleCard.addView(dateText)

        articleCard.addView(articleInfo)

        articleCard.addView(space(context, 13))

        articleCard.addView(openButton)

        contentCol.addView(articleCard)

        contentCol.addView(space(context, 20))

        // RELATED NEWS SECTION

        val relatedHeader = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val relatedTitle = makeText(
            context,
            languageText(
                language,
                "ODUUWWAN BIROO",
                "RELATED NEWS",
                "أخبار أخرى"
            ),
            16f,
            gold,
            true
        )

        val relatedLine = View(context).apply {
            setBackgroundColor(
                Color.argb(130, 255, 215, 55)
            )
        }

        relatedHeader.addView(relatedTitle)

        relatedHeader.addView(
            relatedLine,
            LinearLayout.LayoutParams(0, dp(context, 1), 1f).apply {
                marginStart = dp(context, 12)
            }
        )

        contentCol.addView(relatedHeader)
        contentCol.addView(space(context, 12))

        val otherItems = cachedNewsItems
            .filter { it.link != item.link }
            .take(5)

        otherItems.forEach { other ->

            val row = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL

                background = rounded(
                    context,
                    cardGreen,
                    11
                )

                setPadding(
                    dp(context, 9),
                    dp(context, 9),
                    dp(context, 9),
                    dp(context, 9)
                )

                isClickable = true
                setOnClickListener {
                    showLargeArticleView(
                        context,
                        other,
                        language
                    )
                }
            }

            val thumb = ImageView(context).apply {
                scaleType = ImageView.ScaleType.CENTER_CROP
                background = rounded(
                    context,
                    headerGreen,
                    8
                )
            }

            loadNewsImage(
                context,
                thumb,
                other.imageUrl
            )

            val infoCol = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(
                    dp(context, 12),
                    0,
                    0,
                    0
                )
            }

            val otherTitle = makeText(
                context,
                other.title,
                14f,
                cream,
                true
            ).apply {
                maxLines = 3
                ellipsize = TextUtils.TruncateAt.END
            }

            val otherDate = makeText(
                context,
                formatDate(other.date),
                10f,
                muted
            )

            infoCol.addView(otherTitle)
            infoCol.addView(space(context, 5))
            infoCol.addView(otherDate)

            row.addView(
                thumb,
                LinearLayout.LayoutParams(
                    dp(context, 105),
                    dp(context, 75)
                )
            )

            row.addView(
                infoCol,
                LinearLayout.LayoutParams(
                    0,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    1f
                )
            )

            contentCol.addView(row)
            contentCol.addView(space(context, 9))
        }

        // FOOTER

        val footer = TextView(context).apply {
            text = "HALAAL RADIO FM\nSAGALEE HALAALAA • SAGALEE HAWAASAA"
            textSize = 10f
            setTextColor(gold)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER

            setPadding(
                0,
                dp(context, 20),
                0,
                dp(context, 12)
            )
        }

        contentCol.addView(footer)

        scroll.addView(contentCol)

        rootLayout.addView(topBar)

        rootLayout.addView(
            scroll,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        val dialog = AlertDialog.Builder(
            context,
            android.R.style.Theme_Material_Light_NoActionBar_Fullscreen
        )
            .setView(rootLayout)
            .create()

        btnBack.setOnClickListener {
            dialog.dismiss()
        }

        btnOpenBrowser.setOnClickListener {
            openMediaUrl(context, item.link)
        }

        openButton.setOnClickListener {
            openMediaUrl(context, item.link)
        }

        heroImage.setOnClickListener {
            openMediaUrl(context, item.link)
        }

        dialog.show()

        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )

        dialog.window?.statusBarColor = darkGreen
        dialog.window?.navigationBarColor = darkGreen
    }

    // =========================================
    // 9. PROFESSIONAL NEWS LIST
    // =========================================

    fun showNewsDialog(
        context: Context,
        language: String
    ) {

        if (cachedNewsItems.isEmpty()) {
            loadCache(context)
        }

        if (cachedNewsItems.isEmpty()) {

            val emptyMsg = languageText(
                language,
                "Oduun hin jiru ykn internetiin rakkoo qaba.",
                "No news available. Please check your internet connection.",
                "لا توجد أخبار حالياً أو تحقق من الاتصال بالإنترنت."
            )

            Toast.makeText(
                context,
                emptyMsg,
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        // MAIN CONTAINER

        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(darkGreen)
        }

        // =====================================
        // NEWS HEADER
        // =====================================

        val headerRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL

            background = gradient(
                context,
                intArrayOf(headerGreen, darkGreen),
                0
            )

            setPadding(
                dp(context, 15),
                dp(context, 14),
                dp(context, 15),
                dp(context, 14)
            )
        }

        val headerCol = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
        }

        val header = makeText(
            context,
            "HALAAL MEDIA",
            19f,
            cream,
            true
        )

        val headerSub = makeText(
            context,
            languageText(
                language,
                "ODUU HAARAA ADDUNYAA",
                "INTERNATIONAL NEWS",
                "الأخبار العالمية"
            ),
            10f,
            gold,
            true
        )

        headerCol.addView(header)
        headerCol.addView(space(context, 3))
        headerCol.addView(headerSub)

        val btnClose = TextView(context).apply {
            text = "✕"
            textSize = 17f
            setTextColor(cream)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER

            background = rounded(
                context,
                cardGreen,
                10,
                gold,
                1
            )

            setPadding(
                dp(context, 12),
                dp(context, 9),
                dp(context, 12),
                dp(context, 9)
            )
        }

        headerRow.addView(
            headerCol,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )

        headerRow.addView(btnClose)

        // =====================================
        // BREAKING STRIP
        // =====================================

        val breakingStrip = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(darkRed)

            setPadding(
                dp(context, 12),
                dp(context, 8),
                dp(context, 12),
                dp(context, 8)
            )
        }

        val breakingBadge = TextView(context).apply {
            text = languageText(
                language,
                "● HATATTAMAA",
                "● BREAKING NEWS",
                "● عاجل"
            )

            textSize = 10f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        }

        val breakingDescription = makeText(
            context,
            languageText(
                language,
                "  •  Oduu haaraa Halaal Media",
                "  •  Halaal Media Latest Updates",
                "  •  آخر تحديثات حلال ميديا"
            ),
            10f,
            cream
        )

        breakingStrip.addView(breakingBadge)
        breakingStrip.addView(breakingDescription)

        // =====================================
        // FEATURED NEWS
        // =====================================

        val latestItem = cachedNewsItems.first()

        val listItems = cachedNewsItems
            .filter { it.link != latestItem.link }

        val featuredCard = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL

            background = gradient(
                context,
                intArrayOf(cardGreen, darkGreen),
                15,
                Color.rgb(155, 128, 42)
            )

            setPadding(
                dp(context, 11),
                dp(context, 11),
                dp(context, 11),
                dp(context, 13)
            )

            isClickable = true

            setOnClickListener {
                showLargeArticleView(
                    context,
                    latestItem,
                    language
                )
            }
        }

        val featuredBadge = TextView(context).apply {
            text = languageText(
                language,
                "★  ODUU HAARAA",
                "★  FEATURED NEWS",
                "★  الخبر المميز"
            )

            textSize = 11f
            setTextColor(gold)
            typeface = Typeface.DEFAULT_BOLD

            setPadding(
                0,
                0,
                0,
                dp(context, 9)
            )
        }

        val featuredFrame = FrameLayout(context).apply {
            background = rounded(
                context,
                headerGreen,
                11
            )
            clipToOutline = true
        }

        val featuredImage = ImageView(context).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            setBackgroundColor(headerGreen)
            contentDescription = latestItem.title
        }

        featuredFrame.addView(
            featuredImage,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                dp(context, 185)
            )
        )

        loadNewsImage(
            context,
            featuredImage,
            latestItem.imageUrl
        )

        val featuredTitle = makeText(
            context,
            latestItem.title,
            18f,
            gold,
            true
        ).apply {
            maxLines = 3
            ellipsize = TextUtils.TruncateAt.END

            setPadding(
                0,
                dp(context, 10),
                0,
                dp(context, 5)
            )

            setLineSpacing(
                dp(context, 2).toFloat(),
                1.04f
            )
        }

        val featuredMeta = makeText(
            context,
            "◷  ${formatDate(latestItem.date)}   •   HALAAL MEDIA",
            10f,
            muted,
            true
        )

        val readMore = TextView(context).apply {
            text = languageText(
                language,
                "ODUU GUUTUU DUBBISI  →",
                "READ FULL STORY  →",
                "اقرأ الخبر كاملاً  →"
            )

            textSize = 11f
            setTextColor(darkGreen)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER

            background = rounded(
                context,
                gold,
                7
            )

            setPadding(
                dp(context, 12),
                dp(context, 9),
                dp(context, 12),
                dp(context, 9)
            )
        }

        featuredCard.addView(featuredBadge)
        featuredCard.addView(featuredFrame)
        featuredCard.addView(featuredTitle)
        featuredCard.addView(featuredMeta)
        featuredCard.addView(space(context, 12))
        featuredCard.addView(readMore)

        readMore.setOnClickListener {
            showLargeArticleView(
                context,
                latestItem,
                language
            )
        }

        // =====================================
        // LIST HEADER
        // =====================================

        val listSectionHeader = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL

            setPadding(
                dp(context, 13),
                dp(context, 14),
                dp(context, 13),
                dp(context, 8)
            )
        }

        val listTitle = makeText(
            context,
            languageText(
                language,
                "ODUUWWAN BIROO",
                "MORE HEADLINES",
                "أخبار أخرى"
            ),
            14f,
            gold,
            true
        )

        val countLabel = makeText(
            context,
            "${listItems.size} NEWS",
            10f,
            muted,
            true
        )

        listSectionHeader.addView(
            listTitle,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )

        listSectionHeader.addView(countLabel)

        // =====================================
        // LIST VIEW
        // =====================================

        val listView = ListView(context).apply {
            divider = null
            dividerHeight = dp(context, 1)

            setBackgroundColor(darkGreen)

            setPadding(
                dp(context, 10),
                dp(context, 3),
                dp(context, 10),
                dp(context, 15)
            )

            clipToPadding = false
        }

        // FEATURED WRAPPER

        val featuredWrapper = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL

            setPadding(
                dp(context, 10),
                dp(context, 12),
                dp(context, 10),
                dp(context, 4)
            )

            setBackgroundColor(darkGreen)

            addView(featuredCard)

            addView(listSectionHeader)
        }

        listView.addHeaderView(
            featuredWrapper,
            null,
            false
        )

        // =====================================
        // NEWS ADAPTER
        // =====================================

        val adapter = object : BaseAdapter() {

            override fun getCount(): Int {
                return listItems.size
            }

            override fun getItem(position: Int): MediaFeedItem {
                return listItems[position]
            }

            override fun getItemId(position: Int): Long {
                return position.toLong()
            }

            override fun getView(
                position: Int,
                convertView: View?,
                parent: ViewGroup?
            ): View {

                val item = getItem(position)

                val card = LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL

                    background = rounded(
                        context,
                        cardGreen,
                        11
                    )

                    setPadding(
                        dp(context, 9),
                        dp(context, 9),
                        dp(context, 9),
                        dp(context, 9)
                    )

                    isClickable = true
                }

                val imageFrame = FrameLayout(context).apply {
                    background = rounded(
                        context,
                        headerGreen,
                        8
                    )
                    clipToOutline = true
                }

                val imageView = ImageView(context).apply {
                    scaleType = ImageView.ScaleType.CENTER_CROP
                    setBackgroundColor(headerGreen)
                    contentDescription = item.title
                }

                imageFrame.addView(
                    imageView,
                    FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT
                    )
                )

                loadNewsImage(
                    context,
                    imageView,
                    item.imageUrl
                )

                val infoCol = LinearLayout(context).apply {
                    orientation = LinearLayout.VERTICAL

                    setPadding(
                        dp(context, 11),
                        dp(context, 2),
                        dp(context, 2),
                        dp(context, 2)
                    )
                }

                val smallCategory = makeText(
                    context,
                    "HALAAL MEDIA",
                    9f,
                    gold,
                    true
                )

                val titleView = makeText(
                    context,
                    item.title,
                    14f,
                    cream,
                    true
                ).apply {
                    maxLines = 3
                    ellipsize = TextUtils.TruncateAt.END

                    setLineSpacing(
                        dp(context, 2).toFloat(),
                        1.02f
                    )
                }

                val dateView = makeText(
                    context,
                    "◷  ${formatDate(item.date)}",
                    10f,
                    muted
                )

                infoCol.addView(smallCategory)
                infoCol.addView(space(context, 4))
                infoCol.addView(titleView)
                infoCol.addView(space(context, 5))
                infoCol.addView(dateView)

                card.addView(
                    imageFrame,
                    LinearLayout.LayoutParams(
                        dp(context, 105),
                        dp(context, 76)
                    )
                )

                card.addView(
                    infoCol,
                    LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        1f
                    )
                )

                return card
            }
        }

        listView.adapter = adapter

        // =====================================
        // ASSEMBLE NEWS SCREEN
        // =====================================

        container.addView(headerRow)
        container.addView(breakingStrip)

        container.addView(
            listView,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        // =====================================
        // DIALOG
        // =====================================

        val dialog = AlertDialog.Builder(
            context,
            android.R.style.Theme_Material_Light_NoActionBar_Fullscreen
        )
            .setView(container)
            .create()

        btnClose.setOnClickListener {
            dialog.dismiss()
        }

        listView.setOnItemClickListener {
            _, _, position, _ ->

            val headerCount = listView.headerViewsCount

            val index = position - headerCount

            if (index in listItems.indices) {

                showLargeArticleView(
                    context,
                    listItems[index],
                    language
                )
            }
        }

        dialog.show()

        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )

        dialog.window?.statusBarColor = darkGreen
        dialog.window?.navigationBarColor = darkGreen
    }
}
