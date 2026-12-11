package com.halaalradio.app.media

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.view.Gravity
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.bumptech.glide.Glide
import org.json.JSONArray
import org.json.JSONObject

object BreakingNewsHelper {

    data class BreakingItem(
        val title: String,
        val link: String,
        val date: String = "",
        val imageUrl: String = "",
        val isUrgent: Boolean = true
    )

    private const val PREFS = "halaal_breaking_news_prefs"
    private const val KEY_TITLE = "breaking_title"
    private const val KEY_LINK = "breaking_link"
    private const val KEY_DATE = "breaking_date"
    private const val KEY_IMAGE = "breaking_image"
    private const val KEY_ITEMS_JSON = "breaking_items_json"

    private const val ROTATION_INTERVAL_MS = 60_000L // Daqiiqaa tokko tokkotti (1 minute)

    private val rotationHandler = Handler(Looper.getMainLooper())
    private var rotationRunnable: Runnable? = null
    private var currentRotationIndex = 0
    private var isRotationRunning = false

    fun saveBreakingNews(context: Context, item: BloggerNewsHelper.MediaFeedItem?) {
        if (item == null) return
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_TITLE, item.title)
            .putString(KEY_LINK, item.link)
            .putString(KEY_DATE, item.date)
            .putString(KEY_IMAGE, item.imageUrl)
            .apply()

        upsertItemIntoStoredList(prefs, item)
    }

    fun saveBreakingNewsList(context: Context, items: List<BloggerNewsHelper.MediaFeedItem>) {
        val validItems = items.filter { it.title.isNotBlank() }
        if (validItems.isEmpty()) return

        val jsonArray = JSONArray()
        for (item in validItems) {
            jsonArray.put(
                JSONObject().apply {
                    put("title", item.title)
                    put("link", item.link)
                    put("date", item.date)
                    put("imageUrl", item.imageUrl)
                }
            )
        }

        val first = validItems.first()
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_TITLE, first.title)
            .putString(KEY_LINK, first.link)
            .putString(KEY_DATE, first.date)
            .putString(KEY_IMAGE, first.imageUrl)
            .putString(KEY_ITEMS_JSON, jsonArray.toString())
            .apply()
    }

    private fun upsertItemIntoStoredList(
        prefs: android.content.SharedPreferences,
        newItem: BloggerNewsHelper.MediaFeedItem
    ) {
        if (newItem.title.isBlank()) return
        val existing = getBreakingNewsListFromPrefs(prefs).toMutableList()
        val matchIndex = existing.indexOfFirst {
            (it.link.isNotBlank() && it.link == newItem.link) || it.title == newItem.title
        }
        if (matchIndex >= 0) {
            existing[matchIndex] = newItem
        } else {
            existing.add(0, newItem)
        }
        val trimmed = existing.take(15)
        val arr = JSONArray()
        for (item in trimmed) {
            arr.put(
                JSONObject().apply {
                    put("title", item.title)
                    put("link", item.link)
                    put("date", item.date)
                    put("imageUrl", item.imageUrl)
                }
            )
        }
        prefs.edit().putString(KEY_ITEMS_JSON, arr.toString()).apply()
    }

    private fun getBreakingNewsListFromPrefs(
        prefs: android.content.SharedPreferences
    ): List<BloggerNewsHelper.MediaFeedItem> {
        val rawJson = prefs.getString(KEY_ITEMS_JSON, null) ?: return emptyList()
        return try {
            val arr = JSONArray(rawJson)
            val list = mutableListOf<BloggerNewsHelper.MediaFeedItem>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val title = obj.optString("title", "")
                if (title.isBlank()) continue
                list.add(
                    BloggerNewsHelper.MediaFeedItem(
                        title = title,
                        link = obj.optString("link", ""),
                        date = obj.optString("date", ""),
                        imageUrl = obj.optString("imageUrl", "")
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun getBreakingNewsList(context: Context): List<BloggerNewsHelper.MediaFeedItem> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val stored = getBreakingNewsListFromPrefs(prefs)
        if (stored.isNotEmpty()) return stored

        val single = getBreakingNews(context) ?: return emptyList()
        return listOf(
            BloggerNewsHelper.MediaFeedItem(
                title = single.title,
                link = single.link,
                date = single.date,
                imageUrl = single.imageUrl
            )
        )
    }

    fun getBreakingNews(context: Context): BreakingItem? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val title = prefs.getString(KEY_TITLE, "") ?: ""
        val link = prefs.getString(KEY_LINK, "") ?: ""
        val date = prefs.getString(KEY_DATE, "") ?: ""
        val imageUrl = prefs.getString(KEY_IMAGE, "") ?: ""
        if (title.isBlank()) return null
        return BreakingItem(
            title = title,
            link = link,
            date = date,
            imageUrl = imageUrl,
            isUrgent = true
        )
    }

    /**
     * Oduu suuraa wajjin dhiyaattu daqiiqaa tokko tokkotti (60,000 ms)
     * ofumaan akka jijjiiramtu jalqabsiisa.
     */
    fun startAutoRotation(
        context: Context,
        itemsProvider: (() -> List<BloggerNewsHelper.MediaFeedItem>)? = null,
        intervalMillis: Long = ROTATION_INTERVAL_MS,
        onItemChanged: (BloggerNewsHelper.MediaFeedItem) -> Unit
    ) {
        stopAutoRotation()

        val appContext = context.applicationContext
        val initialList = (itemsProvider?.invoke() ?: getBreakingNewsList(appContext))
            .filter { it.title.isNotBlank() }

        if (initialList.isEmpty()) return

        currentRotationIndex = currentRotationIndex.coerceIn(0, initialList.lastIndex)
        onItemChanged(initialList[currentRotationIndex])

        if (initialList.size <= 1) return

        isRotationRunning = true
        val runnable = object : Runnable {
            override fun run() {
                if (!isRotationRunning) return
                val latestList = (itemsProvider?.invoke() ?: getBreakingNewsList(appContext))
                    .filter { it.title.isNotBlank() }
                if (latestList.size > 1) {
                    currentRotationIndex = (currentRotationIndex + 1) % latestList.size
                    val nextItem = latestList[currentRotationIndex]
                    onItemChanged(nextItem)
                }
                rotationHandler.postDelayed(this, intervalMillis)
            }
        }
        rotationRunnable = runnable
        rotationHandler.postDelayed(runnable, intervalMillis)
    }

    fun stopAutoRotation() {
        isRotationRunning = false
        rotationRunnable?.let { rotationHandler.removeCallbacks(it) }
        rotationRunnable = null
    }

    fun openBreakingNews(
        context: Context,
        item: BloggerNewsHelper.MediaFeedItem?,
        language: String = "om"
    ) {
        if (item != null && item.link.isNotBlank()) {
            BloggerNewsHelper.openMediaUrl(context, item.link)
        } else {
            val saved = getBreakingNews(context)
            if (saved != null && saved.link.isNotBlank()) {
                BloggerNewsHelper.openMediaUrl(context, saved.link)
            } else {
                BloggerNewsHelper.showNewsDialog(context, language)
            }
        }
    }

    fun attachNewsImageClick(
        imageView: ImageView,
        item: BloggerNewsHelper.MediaFeedItem? = null,
        language: String = "om"
    ) {
        imageView.isClickable = true
        imageView.isFocusable = true
        imageView.setOnClickListener {
            val targetItem = item ?: getBreakingNews(imageView.context)?.let { saved ->
                BloggerNewsHelper.MediaFeedItem(
                    title = saved.title,
                    link = saved.link,
                    date = saved.date,
                    imageUrl = saved.imageUrl
                )
            } ?: BloggerNewsHelper.getLatestNews(imageView.context)
            openBreakingNews(imageView.context, targetItem, language)
        }
    }

    fun bindBreakingTicker(
        textView: TextView,
        item: BloggerNewsHelper.MediaFeedItem?,
        language: String
    ) {
        val prefix = when (language) {
            "ar" -> "🚨 عاجل: "
            "en" -> "🚨 BREAKING: "
            else -> "🚨 ODUU HATATTAMAA: "
        }
        val fallback = when (language) {
            "ar" -> "لا توجد أخبار عاجلة حالياً"
            "en" -> "No breaking news right now"
            else -> "Oduu hatattamaa haaraan hin jiru"
        }

        val displayText = if (item != null && item.title.isNotBlank()) {
            "$prefix${item.title}     •     "
        } else {
            fallback
        }

        textView.apply {
            text = displayText
            setTextColor(Color.rgb(12, 42, 28))
            setSingleLine(true)
            ellipsize = TextUtils.TruncateAt.MARQUEE
            isFocusable = true
            isFocusableInTouchMode = true
            isSelected = true
            marqueeRepeatLimit = -1
            setHorizontallyScrolling(true)
        }
    }

    fun buildBreakingBanner(
        context: Context,
        item: BloggerNewsHelper.MediaFeedItem,
        language: String,
        onClick: ((BloggerNewsHelper.MediaFeedItem) -> Unit)? = null
    ): LinearLayout {
        val density = context.resources.displayMetrics.density
        fun dp(v: Int): Int = (v * density).toInt()

        val badgeText = when (language) {
            "ar" -> "🚨 عاجل"
            "en" -> "🚨 BREAKING"
            else -> "🚨 HATATTAMAA"
        }

        return LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(10), dp(12), dp(10))
            background = GradientDrawable().apply {
                setColor(Color.rgb(92, 16, 16))
                cornerRadius = dp(12).toFloat()
                setStroke((1.5f * density).toInt(), Color.rgb(255, 218, 55))
            }

            if (item.imageUrl.isNotBlank()) {
                val imgThumb = ImageView(context).apply {
                    scaleType = ImageView.ScaleType.CENTER_CROP
                    Glide.with(context)
                        .load(item.imageUrl)
                        .centerCrop()
                        .into(this)
                }
                addView(
                    imgThumb,
                    LinearLayout.LayoutParams(dp(54), dp(42)).apply {
                        marginEnd = dp(8)
                    }
                )
            }

            val tvBadge = TextView(context).apply {
                text = badgeText
                textSize = 11.5f
                setTextColor(Color.rgb(255, 218, 55))
                typeface = Typeface.DEFAULT_BOLD
                setPadding(dp(8), dp(4), dp(8), dp(4))
                background = GradientDrawable().apply {
                    setColor(Color.rgb(45, 6, 6))
                    cornerRadius = dp(8).toFloat()
                }
            }

            val tvTitle = TextView(context).apply {
                text = item.title
                textSize = 13.5f
                setTextColor(Color.WHITE)
                typeface = Typeface.DEFAULT_BOLD
                maxLines = 2
                ellipsize = TextUtils.TruncateAt.END
            }

            addView(tvBadge)
            addView(
                tvTitle,
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                    marginStart = dp(10)
                }
            )

            setOnClickListener {
                if (onClick != null) {
                    onClick(item)
                } else {
                    openBreakingNews(context, item, language)
                }
            }
        }
    }
}
