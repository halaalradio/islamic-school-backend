
package com.halaalradio.app.screens

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

import com.halaalradio.app.media.BloggerNewsHelper
import com.halaalradio.app.screens.home.ClockPrayerSection
import com.halaalradio.app.screens.home.HomeFooterSection
import com.halaalradio.app.screens.home.MosqueBannerSection
import com.halaalradio.app.screens.home.NewsSection
import com.halaalradio.app.screens.home.PrayerTimesSection
import com.halaalradio.app.screens.home.RadioHeaderSection
import com.halaalradio.app.screens.home.SalaataIttiAanu

class HomeScreen(
    private val context: Context,
    private val language: String = "om"
) {

    private val green = Color.rgb(0, 43, 27)
    private val darkGreen = Color.rgb(0, 61, 38)
    private val gold = Color.rgb(255, 218, 55)
    private val cream = Color.rgb(255, 249, 224)

    lateinit var root: FrameLayout
    lateinit var scrollView: ScrollView

    lateinit var btnMenu: ImageButton
    lateinit var animatedMenuContainer: LinearLayout

    lateinit var imgHeaderNewsBanner: ImageView
    lateinit var tvHeaderNewsTitle: TextView
    lateinit var tvHeaderNewsDesc: TextView

    lateinit var imgBanner: ImageView
    lateinit var onAirView: ImageView
    lateinit var tvRadioStatus: TextView
    lateinit var btnRadioToggle: TextView
    lateinit var tvRadioTitle: TextView

    lateinit var tvClock: TextView
    lateinit var tvDate: TextView
    lateinit var tvLocation: TextView

    lateinit var tvLiveIndicator: TextView
    lateinit var tvBreakingBadge: TextView
    lateinit var tvLatestNews: TextView

    lateinit var tvHeaderTitle: TextView
    lateinit var tvHeaderSubtitle: TextView

    lateinit var tvNextPrayer: TextView
    lateinit var tvNextPrayerLabel: TextView
    lateinit var tvRemaining: TextView

    lateinit var tvPrayerTimesTitle: TextView

    lateinit var tvPrayerSubhii: TextView
    lateinit var tvPrayerZuhrii: TextView
    lateinit var tvPrayerAsrii: TextView
    lateinit var tvPrayerMaghrib: TextView
    lateinit var tvPrayerIshaa: TextView

    lateinit var tvPrayerSubhiiLabel: TextView
    lateinit var tvPrayerZuhriiLabel: TextView
    lateinit var tvPrayerAsriiLabel: TextView
    lateinit var tvPrayerMaghribLabel: TextView
    lateinit var tvPrayerIshaaLabel: TextView

    lateinit var tvFooterTitle: TextView
    lateinit var tvFooterSubtitle: TextView

    lateinit var newsSectionResult: NewsSection.Result

    // ==========================================
    // PRAYER RESULTS
    // ==========================================

    private var nextPrayerResult: SalaataIttiAanu.Result? = null

    private var prayerTimesResult: PrayerTimesSection.Result? = null

    // ==========================================
    // LOAD IMAGES FROM ASSETS
    // ==========================================

    private fun loadAssetDrawable(path: String): Drawable? {

        return try {

            context.assets.open(path).use { stream ->

                val bitmap = BitmapFactory.decodeStream(stream)
                    ?: return null

                BitmapDrawable(context.resources, bitmap)
            }

        } catch (e: Exception) {

            android.util.Log.e(
                "HomeScreen",
                "Asset image not found: $path",
                e
            )

            null
        }
    }

    // ==========================================
    // CREATE HOME SCREEN
    // ==========================================

    fun create(
        onTaharahClick: () -> Unit = {},
        onWuduClick: () -> Unit = {},
        onPrayerGuideClick: () -> Unit = {},
        onZikrClick: () -> Unit = {},
        onPrayerReminderClick: () -> Unit = {},
        onZakatClick: () -> Unit = {},
        onGaailaClick: () -> Unit = {},
        onCalendarClick: () -> Unit = {},
        onAllRadioClick: () -> Unit = {},
        onBooksClick: () -> Unit = {},
        onQiblaClick: () -> Unit = {},
        onGpsClick: () -> Unit = {},
        onSettingsClick: () -> Unit = {}
    ): View {

        // ======================================
        // ROOT BACKGROUND
        // ======================================

        root = FrameLayout(context).apply {

            clipChildren = true
            clipToPadding = true

            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    green,
                    darkGreen,
                    Color.rgb(0, 35, 23)
                )
            )
        }

        // ======================================
        // MAIN SCROLL VIEW
        // ======================================

        scrollView = ScrollView(context).apply {

            isFillViewport = true
            isVerticalScrollBarEnabled = true
            overScrollMode = View.OVER_SCROLL_ALWAYS

            clipToPadding = false

            setPadding(
                0,
                dp(2),
                0,
                dp(76)
            )
        }

        val main = LinearLayout(context).apply {

            orientation = LinearLayout.VERTICAL

            setPadding(
                dp(8),
                dp(4),
                dp(8),
                dp(12)
            )
        }

        scrollView.addView(
            main,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        root.addView(
            scrollView,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        // ======================================
        // 1. RADIO HEADER
        // ======================================

        val radio = RadioHeaderSection.create(context)

        btnMenu = radio.btnMenu
        animatedMenuContainer = radio.animatedMenuContainer

        imgBanner = radio.imgBanner
        onAirView = radio.onAirView

        tvRadioStatus = radio.tvRadioStatus
        btnRadioToggle = radio.btnRadioToggle
        tvRadioTitle = radio.tvRadioTitle

        tvHeaderTitle = radio.tvHeaderTitle
        tvHeaderSubtitle = radio.tvHeaderSubtitle

        compactViewSpacing(
            radio.view,
            padV = dp(4),
            padH = dp(6)
        )

        tvHeaderTitle.textSize = 14f
        tvHeaderSubtitle.textSize = 10f
        tvRadioTitle.textSize = 12f
        tvRadioStatus.textSize = 10f
        btnRadioToggle.textSize = 11f

        // ANIMATED MENU

        val menuView = MainMenuView(context, language)

        val menuController = menuView.attachAnimatedMenu(
            container = animatedMenuContainer,
            onGpsClick = onGpsClick,
            onSettingsClick = onSettingsClick
        )

        animatedMenuContainer.visibility = View.GONE

        btnMenu.setOnClickListener {

            if (menuController.isMenuOpen()) {

                menuController.close()

            } else {

                menuController.open()
            }
        }

        main.addView(
            radio.view,
            matchParams().apply {

                bottomMargin = dp(6)
            }
        )

        // ======================================
        // 2. CLOCK + NEXT PRAYER
        // ======================================

        val clockAndPrayerRow = LinearLayout(context).apply {

            orientation = LinearLayout.HORIZONTAL

            gravity = Gravity.CENTER_VERTICAL

            setPadding(
                dp(2),
                dp(2),
                dp(2),
                dp(2)
            )
        }

        // OWNER PORTRAIT

        val ownerPortrait = loadAssetDrawable(
            "salaata_itti_aanu_bg/halaal_radio_owner_portrait.jpg"
        )

        // CLOCK PORTRAIT

        val clockPortrait = loadAssetDrawable(
            "salaata_itti_aanu_bg/halaal_radio_clock_portrait.jpg"
        )

        // NEXT PRAYER BACKGROUND

        val prayerBackground = loadAssetDrawable(
            "salaata_itti_aanu_bg/salaata_itti_aanu_bg.jpg"
        )

        // CLOCK

        val clock = ClockPrayerSection.create(
            context,
            miniAvatarDrawable = ownerPortrait
        )

        tvClock = clock.tvClock
        tvDate = clock.tvDate
        tvLocation = clock.tvLocation

        // NEXT PRAYER

        val nextPrayer = SalaataIttiAanu.create(
            context,
            backgroundDrawable = prayerBackground
        )

        nextPrayerResult = nextPrayer

        tvNextPrayerLabel = nextPrayer.tvNextPrayerLabel
        tvNextPrayer = nextPrayer.tvNextPrayer
        tvRemaining = nextPrayer.tvRemaining

        val circleSize = dp(140)

        clockAndPrayerRow.addView(
            clock.view,
            LinearLayout.LayoutParams(
                circleSize,
                circleSize
            ).apply {

                marginEnd = dp(6)
            }
        )

        clockAndPrayerRow.addView(
            nextPrayer.view,
            LinearLayout.LayoutParams(
                dp(160),
                circleSize
            )
        )

        main.addView(
            clockAndPrayerRow,
            matchParams().apply {

                bottomMargin = dp(4)
            }
        )

        // ======================================
        // 3. PRAYER TIMES
        // ======================================

        val prayers = PrayerTimesSection.create(context)

        prayerTimesResult = prayers

        tvPrayerTimesTitle = prayers.tvPrayerTimesTitle

        tvPrayerSubhii = prayers.tvPrayerSubhii
        tvPrayerZuhrii = prayers.tvPrayerZuhrii
        tvPrayerAsrii = prayers.tvPrayerAsrii
        tvPrayerMaghrib = prayers.tvPrayerMaghrib
        tvPrayerIshaa = prayers.tvPrayerIshaa

        tvPrayerSubhiiLabel = prayers.tvPrayerSubhiiLabel
        tvPrayerZuhriiLabel = prayers.tvPrayerZuhriiLabel
        tvPrayerAsriiLabel = prayers.tvPrayerAsriiLabel
        tvPrayerMaghribLabel = prayers.tvPrayerMaghribLabel
        tvPrayerIshaaLabel = prayers.tvPrayerIshaaLabel

        compactViewSpacing(
            prayers.view,
            padV = dp(4),
            padH = dp(4)
        )

        tvPrayerTimesTitle.textSize = 11f

        listOf(
            tvPrayerSubhiiLabel,
            tvPrayerZuhriiLabel,
            tvPrayerAsriiLabel,
            tvPrayerMaghribLabel,
            tvPrayerIshaaLabel
        ).forEach {

            it.textSize = 9.5f
        }

        listOf(
            tvPrayerSubhii,
            tvPrayerZuhrii,
            tvPrayerAsrii,
            tvPrayerMaghrib,
            tvPrayerIshaa
        ).forEach {

            it.textSize = 9.5f
        }

        main.addView(
            prayers.view,
            matchParams().apply {

                bottomMargin = dp(6)
            }
        )

        // ======================================
        // CONNECT PRAYER TIMES TO COUNTDOWN
        // ======================================

        PrayerTimesSection.bindNextPrayerCountdown(
            context = context,
            prayers = prayers,
            nextPrayer = nextPrayer
        )

        // ======================================
        // 4. NEWS SECTION
        // ======================================

        val news = NewsSection.create(
            context,
            language
        )

        newsSectionResult = news

        imgHeaderNewsBanner = news.imgHeaderNewsBanner

        tvHeaderNewsTitle = news.tvHeaderNewsTitle
        tvHeaderNewsDesc = news.tvHeaderNewsDesc

        tvLiveIndicator = news.tvLiveIndicator
        tvBreakingBadge = news.tvBreakingBadge
        tvLatestNews = news.tvLatestNews

        if (news.view is LinearLayout) {

            news.view.apply {

                minimumHeight = dp(140)

                gravity = Gravity.TOP
            }
        }

        imgHeaderNewsBanner.layoutParams =
            imgHeaderNewsBanner.layoutParams?.apply {

                height = dp(95)

            } ?: LinearLayout.LayoutParams(

                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(95)
            )

        tvHeaderNewsTitle.apply {

            textSize = 13.5f

            maxLines = 3
        }

        tvHeaderNewsDesc.apply {

            textSize = 11f

            maxLines = 3
        }

        tvLiveIndicator.textSize = 10f
        tvBreakingBadge.textSize = 10f
        tvLatestNews.textSize = 11.5f

        main.addView(
            news.view,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {

                bottomMargin = dp(8)
            }
        )

        // ======================================
        // 5. MOSQUE BANNER
        // ======================================

        val mosqueBanner = MosqueBannerSection.create(
            context
        ).apply {

            visibility = View.GONE
        }

        main.addView(
            mosqueBanner,
            matchParams()
        )

        // ======================================
        // 6. FOOTER
        // ======================================

        val footer = HomeFooterSection.create(
            context
        ) as LinearLayout

        compactViewSpacing(
            footer,
            padV = dp(2),
            padH = dp(4)
        )

        tvFooterTitle =
            if (
                footer.childCount > 0 &&
                footer.getChildAt(0) is TextView
            ) {

                (footer.getChildAt(0) as TextView).apply {

                    textSize = 10f
                }

            } else {

                TextView(context).apply {

                    textSize = 10f

                    setTextColor(gold)
                }
            }

        tvFooterSubtitle =
            if (
                footer.childCount > 1 &&
                footer.getChildAt(1) is TextView
            ) {

                (footer.getChildAt(1) as TextView).apply {

                    textSize = 9f
                }

            } else {

                TextView(context).apply {

                    textSize = 9f

                    setTextColor(cream)
                }
            }

        main.addView(
            footer,
            matchParams()
        )

        return root
    }

    // ==========================================
    // UPDATE NEXT PRAYER COUNTDOWN MANUALLY
    // ==========================================

    fun updateNextPrayerCountdown(
        prayerName: String,
        prayerTime: String
    ) {

        val result = nextPrayerResult ?: return

        SalaataIttiAanu.updateRemainingOnly(
            result = result,
            targetTime = prayerTime,
            prayerName = prayerName
        )
    }

    // ==========================================
    // REFRESH AUTOMATIC NEXT PRAYER
    // ==========================================

    fun refreshNextPrayerCountdown() {

        val prayers = prayerTimesResult ?: return

        val next = nextPrayerResult ?: return

        PrayerTimesSection.refreshNextPrayer(
            context = context,
            prayers = prayers,
            nextPrayer = next
        )
    }

    // ==========================================
    // UPDATE BREAKING NEWS
    // ==========================================

    fun updateBreakingNews(
        latestItem: BloggerNewsHelper.MediaFeedItem?
    ) {

        if (::newsSectionResult.isInitialized) {

            NewsSection.bindBreakingNews(
                context,
                newsSectionResult,
                latestItem,
                language
            )
        }
    }

    // ==========================================
    // STOP COUNTDOWN
    // ==========================================

    fun stopNextPrayerCountdown() {

        SalaataIttiAanu.stop()
    }

    // ==========================================
    // COMPACT VIEW SPACING
    // ==========================================

    private fun compactViewSpacing(
        view: View,
        padV: Int,
        padH: Int
    ) {

        view.setPadding(
            padH,
            padV,
            padH,
            padV
        )

        if (view is ViewGroup) {

            for (i in 0 until view.childCount) {

                val child = view.getChildAt(i)

                val lp = child.layoutParams

                if (lp is ViewGroup.MarginLayoutParams) {

                    if (lp.topMargin > dp(3)) {

                        lp.topMargin = dp(3)
                    }

                    if (lp.bottomMargin > dp(3)) {

                        lp.bottomMargin = dp(3)
                    }

                    child.layoutParams = lp
                }

                if (child is TextView) {

                    val currentSp =
                        child.textSize /
                            context.resources.displayMetrics.scaledDensity

                    if (currentSp > 12f) {

                        child.textSize = currentSp * 0.85f
                    }

                    child.setPadding(
                        child.paddingLeft,
                        minOf(child.paddingTop, dp(2)),
                        child.paddingRight,
                        minOf(child.paddingBottom, dp(2))
                    )
                }
            }
        }
    }

    // ==========================================
    // MATCH PARAMETERS
    // ==========================================

    private fun matchParams(): LinearLayout.LayoutParams {

        return LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    // ==========================================
    // DP
    // ==========================================

    private fun dp(value: Int): Int {

        return (
            value * context.resources.displayMetrics.density
        ).toInt()
    }

    private fun dp(value: Float): Int {

        return (
            value * context.resources.displayMetrics.density
        ).toInt()
    }
}
