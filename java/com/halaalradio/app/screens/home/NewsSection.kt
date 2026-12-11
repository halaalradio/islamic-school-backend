package com.halaalradio.app.screens.home

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.animation.LinearInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.halaalradio.app.R
import com.halaalradio.app.media.BloggerNewsHelper
import com.halaalradio.app.media.BreakingNewsHelper

object NewsSection {

    data class Result(
        val view: View,
        val imgHeaderNewsBanner: ImageView,
        val tvHeaderNewsTitle: TextView,
        val tvHeaderNewsDesc: TextView,
        val tvLiveIndicator: TextView,
        val tvBreakingBadge: TextView,
        val tvLatestNews: TextView,
        val tvImageCategory: TextView,
        val tickerRow: View
    )

    // PALETTE AKKA SUURAA 1FFAA (DRAWER LIGHT + DARK EMERALD HEADER + GOLD ACCENT)
    private val headerEmerald = Color.rgb(4, 39, 26)
    private val cardLight = Color.rgb(248, 250, 249)
    private val surfaceWhite = Color.WHITE
    private val selectedPillLight = Color.rgb(214, 236, 224)
    private val tickerLight = Color.rgb(244, 249, 246)

    private val gold = Color.rgb(212, 175, 55)
    private val goldBright = Color.rgb(255, 218, 55)
    private val inkDark = Color.rgb(12, 42, 28)
    private val inkMuted = Color.rgb(75, 95, 86)
    private val headerSubText = Color.rgb(215, 232, 222)

    private val liveRed = Color.rgb(210, 32, 44)
    private val breakingRed = Color.rgb(140, 18, 28)

    // Halluuwwan sarara marquee irratti socho'an (Color gedduu / ifaa)
    private val marqueeRainbowColors = intArrayOf(
        Color.rgb(255, 215, 45),   // Warqee ifaa
        Color.rgb(0, 210, 130),    // Magariisa ifaa
        Color.rgb(0, 185, 255),    // Cuqulisaa ifaa
        Color.rgb(255, 75, 130),   // Diimaa-pinkii ifaa
        Color.rgb(255, 145, 30),   // Burtukaana ifaa
        Color.rgb(255, 215, 45)    // Deebi'ee warqee
    )

    fun create(
        context: Context,
        language: String = "om"
    ): Result {

        // =====================================
        // 1. MAIN NEWS CARD
        // =====================================

        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL

            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                setColor(cardLight)
                cornerRadius = dp(context, 20f).toFloat()
                setStroke(
                    dp(context, 1.5f),
                    gold
                )
            }

            clipToOutline = true
            elevation = dp(context, 6f).toFloat()
        }

        // =====================================
        // 2. PROFESSIONAL CHANNEL HEADER
        // =====================================

        val topHeader = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL

            setBackgroundColor(headerEmerald)

            setPadding(
                dp(context, 13),
                dp(context, 10),
                dp(context, 13),
                dp(context, 10)
            )
        }

        val channelBadge = TextView(context).apply {
            text = "HALAAL MEDIA"
            textSize = 11f
            setTextColor(headerEmerald)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER

            background = rounded(
                goldBright,
                16f,
                context
            )

            setPadding(
                dp(context, 10),
                dp(context, 5),
                dp(context, 10),
                dp(context, 5)
            )

            letterSpacing = 0.04f
            includeFontPadding = false
        }

        val channelName = TextView(context).apply {
            text = "WORLD NEWS"
            textSize = 10f
            setTextColor(headerSubText)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            letterSpacing = 0.08f
            includeFontPadding = false
        }

        val liveIndicator = TextView(context).apply {
            text = "● LIVE"
            textSize = 11f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER

            background = rounded(
                liveRed,
                18f,
                context
            )

            setPadding(
                dp(context, 11),
                dp(context, 6),
                dp(context, 11),
                dp(context, 6)
            )

            includeFontPadding = false
        }

        topHeader.addView(channelBadge)
        topHeader.addView(View(context), LinearLayout.LayoutParams(0, 1, 1f))
        topHeader.addView(channelName)
        topHeader.addView(View(context), LinearLayout.LayoutParams(dp(context, 10), 1))
        topHeader.addView(liveIndicator)

        // =====================================
        // 3. LARGE NEWS IMAGE
        // =====================================

        val bannerFrame = FrameLayout(context).apply {
            setBackgroundColor(Color.rgb(228, 235, 231))
        }

        val banner = ImageView(context).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            setImageResource(R.drawable.halaal_media_breaking_logo)
            contentDescription = "Halaal Media News Image"
        }

        bannerFrame.addView(
            banner,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                dp(context, 185)
            )
        )

        val imageGradient = View(context).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(
                    Color.TRANSPARENT,
                    Color.argb(180, 4, 39, 26)
                )
            )
        }

        bannerFrame.addView(
            imageGradient,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                dp(context, 76),
                Gravity.BOTTOM
            )
        )

        val imageCategory = TextView(context).apply {
            text = "GLOBAL NEWS  |  HALAAL MEDIA"
            textSize = 9.5f
            setTextColor(inkDark)
            typeface = Typeface.DEFAULT_BOLD
            letterSpacing = 0.06f

            setPadding(
                dp(context, 11),
                dp(context, 5),
                dp(context, 11),
                dp(context, 5)
            )

            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                setColor(selectedPillLight)
                cornerRadius = dp(context, 16f).toFloat()
                setStroke(dp(context, 1), gold)
            }
        }

        bannerFrame.addView(
            imageCategory,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM or Gravity.START
            ).apply {
                setMargins(dp(context, 12), 0, 0, dp(context, 12))
            }
        )

        // =====================================
        // 4. NEWS TEXT SECTION
        // =====================================

        val textBlock = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(surfaceWhite)
            setPadding(
                dp(context, 15),
                dp(context, 13),
                dp(context, 15),
                dp(context, 12)
            )
        }

        val newsCategory = TextView(context).apply {
            text = "LATEST NEWS  •  ODUU HAARAA"
            textSize = 9.5f
            setTextColor(headerEmerald)
            typeface = Typeface.DEFAULT_BOLD
            letterSpacing = 0.07f
            includeFontPadding = false
        }

        val title = TextView(context).apply {
            text = "ODUU AMMEE HALAAL MEDIA"
            textSize = 18.5f
            setTextColor(inkDark)
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            gravity = Gravity.START
            maxLines = 3
            ellipsize = TextUtils.TruncateAt.END
            includeFontPadding = true
            setLineSpacing(dp(context, 2).toFloat(), 1.04f)
            setPadding(0, dp(context, 7), 0, dp(context, 5))
        }

        val description = TextView(context).apply {
            text = "Oduu fi odeeffannoo haaraa addunyaa, Afrikaa fi hawaasa Islaamaa."
            textSize = 13f
            setTextColor(inkMuted)
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            gravity = Gravity.START
            maxLines = 3
            ellipsize = TextUtils.TruncateAt.END
            includeFontPadding = false
            setLineSpacing(dp(context, 3).toFloat(), 1.05f)
        }

        val divider = View(context).apply {
            setBackgroundColor(Color.argb(120, 212, 175, 55))
        }

        val newsFooter = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(context, 11), 0, 0)
        }

        val source = TextView(context).apply {
            text = "HALAAL RADIO FM"
            textSize = 9.5f
            setTextColor(headerEmerald)
            typeface = Typeface.DEFAULT_BOLD
            includeFontPadding = false
        }

        val newsLabel = TextView(context).apply {
            text = "NEWSROOM"
            textSize = 9f
            setTextColor(inkMuted)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.END
            includeFontPadding = false
        }

        newsFooter.addView(source)
        newsFooter.addView(View(context), LinearLayout.LayoutParams(0, 1, 1f))
        newsFooter.addView(newsLabel)

        textBlock.addView(newsCategory)
        textBlock.addView(
            title,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )
        textBlock.addView(description)
        textBlock.addView(
            divider,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(context, 1)
            ).apply {
                topMargin = dp(context, 10)
            }
        )
        textBlock.addView(newsFooter)

        // =====================================
        // 5. BREAKING NEWS TICKER (ANIMATED MULTI-COLOR BORDER)
        // =====================================

        val tickerOuterWrapper = FrameLayout(context).apply {
            setBackgroundColor(cardLight)
            setPadding(
                dp(context, 10),
                dp(context, 8),
                dp(context, 10),
                dp(context, 10)
            )
        }

        val animatedBorderDrawable = AnimatedMultiColorBorderDrawable(
            fillColor = tickerLight,
            colors = marqueeRainbowColors,
            cornerRadiusPx = dp(context, 14f).toFloat(),
            strokeWidthPx = dp(context, 2.2f).toFloat()
        )

        val tickerRow = object : LinearLayout(context) {
            private var animator: ValueAnimator? = null

            init {
                orientation = HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = animatedBorderDrawable
                setPadding(
                    dp(context, 10),
                    dp(context, 8),
                    dp(context, 10),
                    dp(context, 8)
                )
            }

            override fun onAttachedToWindow() {
                super.onAttachedToWindow()
                startBorderAnimation()
            }

            override fun onDetachedFromWindow() {
                super.onDetachedFromWindow()
                animator?.cancel()
                animator = null
            }

            private fun startBorderAnimation() {
                animator?.cancel()
                animator = ValueAnimator.ofFloat(0f, 1f).apply {
                    duration = 2800L
                    repeatCount = ValueAnimator.INFINITE
                    repeatMode = ValueAnimator.RESTART
                    interpolator = LinearInterpolator()
                    addUpdateListener { anim ->
                        animatedBorderDrawable.setPhase(anim.animatedValue as Float)
                    }
                    start()
                }
            }
        }

        val breakingTag = TextView(context).apply {
            text = breakingLabel(language)
            textSize = 10f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                setColor(breakingRed)
                cornerRadius = dp(context, 12f).toFloat()
                setStroke(dp(context, 1), liveRed)
            }
            setPadding(dp(context, 9), dp(context, 5), dp(context, 9), dp(context, 5))
            includeFontPadding = false
        }

        val ticker = TextView(context).apply {
            text = "ODUU AMMEE HALAAL MEDIA"
            textSize = 12f
            setTextColor(inkDark)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER_VERTICAL
            isSingleLine = true
            ellipsize = TextUtils.TruncateAt.MARQUEE
            marqueeRepeatLimit = -1
            isSelected = true
            setHorizontallyScrolling(true)
            setPadding(dp(context, 10), 0, 0, 0)
        }

        tickerRow.addView(breakingTag)
        tickerRow.addView(
            ticker,
            LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        )

        tickerOuterWrapper.addView(
            tickerRow,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            )
        )

        // =====================================
        // 6. ASSEMBLE ALL SECTIONS
        // =====================================

        container.addView(topHeader)
        container.addView(bannerFrame)
        container.addView(textBlock)
        container.addView(tickerOuterWrapper)

        val result = Result(
            view = container,
            imgHeaderNewsBanner = banner,
            tvHeaderNewsTitle = title,
            tvHeaderNewsDesc = description,
            tvLiveIndicator = liveIndicator,
            tvBreakingBadge = breakingTag,
            tvLatestNews = ticker,
            tvImageCategory = imageCategory,
            tickerRow = tickerOuterWrapper
        )

        // Restore previously saved breaking news into Global News card + keep bottom ticker visible
        val savedBreaking = BreakingNewsHelper.getBreakingNews(context)
        if (savedBreaking != null && savedBreaking.title.isNotBlank()) {
            val initialFeedItem = BloggerNewsHelper.MediaFeedItem(
                title = savedBreaking.title,
                link = savedBreaking.link,
                date = savedBreaking.date
            )
            bindBreakingNews(
                context = context,
                result = result,
                latestItem = initialFeedItem,
                language = language,
                persist = false,
                hideBottomTicker = false
            )
        }

        return result
    }

    // =====================================
    // ANIMATED MULTI-COLOR BORDER DRAWABLE
    // =====================================

    private class AnimatedMultiColorBorderDrawable(
        private val fillColor: Int,
        private val colors: IntArray,
        private val cornerRadiusPx: Float,
        private val strokeWidthPx: Float
    ) : Drawable() {

        private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = fillColor
        }

        private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = strokeWidthPx
        }

        private val rectF = RectF()
        private var phase: Float = 0f

        fun setPhase(newPhase: Float) {
            phase = newPhase
            invalidateSelf()
        }

        override fun draw(canvas: Canvas) {
            val inset = strokeWidthPx / 2f
            rectF.set(
                bounds.left + inset,
                bounds.top + inset,
                bounds.right - inset,
                bounds.bottom - inset
            )

            // 1. Background keessaa (marquee background)
            canvas.drawRoundRect(rectF, cornerRadiusPx, cornerRadiusPx, fillPaint)

            // 2. Sarara naannawaa halluu hedduu / ifaa socho'u
            val width = rectF.width().coerceAtLeast(1f)
            val shift = phase * width * 2f
            strokePaint.shader = LinearGradient(
                rectF.left - width + shift,
                rectF.top,
                rectF.right + shift,
                rectF.bottom,
                colors,
                null,
                Shader.TileMode.MIRROR
            )

            canvas.drawRoundRect(rectF, cornerRadiusPx, cornerRadiusPx, strokePaint)
        }

        override fun setAlpha(alpha: Int) {
            fillPaint.alpha = alpha
            strokePaint.alpha = alpha
            invalidateSelf()
        }

        override fun setColorFilter(colorFilter: ColorFilter?) {
            fillPaint.colorFilter = colorFilter
            strokePaint.colorFilter = colorFilter
            invalidateSelf()
        }

        @Deprecated("Deprecated in Java")
        override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
    }

    // =====================================
    // UPDATE BREAKING NEWS -> GLOBAL NEWS CARD + TICKER
    // =====================================

    fun bindBreakingNews(
        context: Context,
        result: Result,
        latestItem: BloggerNewsHelper.MediaFeedItem?,
        language: String,
        persist: Boolean = true,
        hideBottomTicker: Boolean = false
    ) {
        val label = breakingLabel(language)
        result.tvBreakingBadge.text = label

        if (latestItem != null && latestItem.title.isNotBlank()) {
            if (persist) {
                BreakingNewsHelper.saveBreakingNews(context, latestItem)
            }

            // 1. Mataduree Global News irratti mul'isi
            result.tvHeaderNewsTitle.text = latestItem.title

            // 2. Cuunfaa / guyyaa description irratti mul'isi
            val readMoreText = when (language) {
                "ar" -> "اضغط لقراءة التفاصيل"
                "en" -> "Tap to read full report"
                else -> "Gadi fageenyaan dubbisuuf as cuqaasaa"
            }
            result.tvHeaderNewsDesc.text = if (latestItem.date.isNotBlank()) {
                "$readMoreText • ${latestItem.date}"
            } else {
                readMoreText
            }

            // 3. Label suuraa Global News irratti "HATATTAMAA | GLOBAL NEWS" akka mul'atu godhi
            result.tvImageCategory.text = "$label  |  GLOBAL NEWS"

            // 4. Ticker deemaa gadii mul'isuu ykn dhoksuu
            if (hideBottomTicker) {
                result.tickerRow.visibility = View.GONE
            } else {
                result.tickerRow.visibility = View.VISIBLE
                result.tvLatestNews.isSelected = true
                BreakingNewsHelper.bindBreakingTicker(
                    result.tvLatestNews,
                    latestItem,
                    language
                )
            }
        }
    }

    // =====================================
    // LANGUAGE SUPPORT
    // =====================================

    private fun breakingLabel(
        language: String
    ): String = when (language) {
        "ar" -> "عاجل"
        "en" -> "BREAKING"
        else -> "HATATTAMAA"
    }

    // =====================================
    // DESIGN HELPERS
    // =====================================

    private fun rounded(
        color: Int,
        radius: Float,
        context: Context
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(context, radius).toFloat()
        }
    }

    private fun dp(context: Context, value: Int): Int {
        return (value * context.resources.displayMetrics.density).toInt()
    }

    private fun dp(context: Context, value: Float): Int {
        return (value * context.resources.displayMetrics.density).toInt()
    }
}
