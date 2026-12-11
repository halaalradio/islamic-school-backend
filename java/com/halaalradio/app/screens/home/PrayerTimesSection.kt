
package com.halaalradio.app.screens.home

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.view.animation.LinearInterpolator
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object PrayerTimesSection {

    data class Result(
        val view: View,
        val tvPrayerTimesTitle: TextView,
        val tvPrayerSubhii: TextView,
        val tvPrayerZuhrii: TextView,
        val tvPrayerAsrii: TextView,
        val tvPrayerMaghrib: TextView,
        val tvPrayerIshaa: TextView,
        val tvPrayerSubhiiLabel: TextView,
        val tvPrayerZuhriiLabel: TextView,
        val tvPrayerAsriiLabel: TextView,
        val tvPrayerMaghribLabel: TextView,
        val tvPrayerIshaaLabel: TextView
    )

    private val GOLD = Color.rgb(255, 218, 55)
    private val WHITE = Color.WHITE
    private val GREEN = Color.rgb(0, 75, 50)

    private val RAINBOW = intArrayOf(
        Color.RED,
        Color.MAGENTA,
        Color.BLUE,
        Color.CYAN,
        Color.GREEN,
        Color.YELLOW,
        Color.RED
    )

    // ======================================
    // CREATE PRAYER TIMES SECTION
    // ======================================

    fun create(context: Context): Result {

        val root = LinearLayout(context).apply {

            orientation = LinearLayout.VERTICAL

            setPadding(
                dp(context, 9),
                dp(context, 12),
                dp(context, 9),
                dp(context, 12)
            )

            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.rgb(0, 55, 40),
                    Color.rgb(0, 35, 45),
                    Color.rgb(0, 45, 35)
                )
            ).apply {

                cornerRadius = dp(context, 23).toFloat()

                setStroke(
                    dp(context, 1),
                    GOLD
                )
            }

            elevation = dp(context, 9).toFloat()
        }

        // TITLE

        val title = TextView(context).apply {

            text = "🕋 YEROOWWAN SALAATAA"

            textSize = 18f

            setTextColor(GOLD)

            typeface = Typeface.DEFAULT_BOLD

            gravity = Gravity.CENTER

            setPadding(
                dp(context, 3),
                dp(context, 9),
                dp(context, 3),
                dp(context, 15)
            )

            setShadowLayer(
                dp(context, 8).toFloat(),
                0f,
                0f,
                GOLD
            )
        }

        root.addView(
            title,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        // LOAD BACKGROUND IMAGE

        val prayerBitmap = try {

            context.assets.open(
                "card_salaat_bg/card_salaat_bg.jpg"
            ).use { stream ->

                BitmapFactory.decodeStream(stream)
            }

        } catch (_: Exception) {

            null
        }

        // FIVE PRAYER CIRCLES

        val row = LinearLayout(context).apply {

            orientation = LinearLayout.HORIZONTAL

            gravity = Gravity.CENTER
        }

        val names = listOf(
            "Subhii",
            "Zuhrii",
            "Asrii",
            "Maghrib",
            "Ishaa"
        )

        val labels = mutableListOf<TextView>()
        val times = mutableListOf<TextView>()

        names.forEach { name ->

            // CIRCULAR CARD

            val circle = FrameLayout(context).apply {

                background = CircleRainbowDrawable(
                    dp(context, 2),
                    RAINBOW
                ).also {

                    it.startAnimation()
                }

                elevation = dp(context, 9).toFloat()
            }

            // IMAGE

            val image = ImageView(context).apply {

                scaleType = ImageView.ScaleType.CENTER_CROP

                background = GradientDrawable().apply {

                    shape = GradientDrawable.OVAL

                    setColor(GREEN)
                }

                clipToOutline = true

                if (prayerBitmap != null) {

                    setImageBitmap(prayerBitmap)
                }
            }

            circle.addView(
                image,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                ).apply {

                    setMargins(
                        dp(context, 4),
                        dp(context, 4),
                        dp(context, 4),
                        dp(context, 4)
                    )
                }
            )

            // DARK OVERLAY

            val overlay = View(context).apply {

                background = GradientDrawable().apply {

                    shape = GradientDrawable.OVAL

                    setColor(0xAA003B2C.toInt())
                }
            }

            circle.addView(
                overlay,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                ).apply {

                    setMargins(
                        dp(context, 4),
                        dp(context, 4),
                        dp(context, 4),
                        dp(context, 4)
                    )
                }
            )

            // TEXT CONTENT

            val content = LinearLayout(context).apply {

                orientation = LinearLayout.VERTICAL

                gravity = Gravity.CENTER

                setPadding(
                    dp(context, 2),
                    dp(context, 3),
                    dp(context, 2),
                    dp(context, 3)
                )
            }

            val label = TextView(context).apply {

                text = name

                textSize = 10.5f

                setTextColor(WHITE)

                typeface = Typeface.DEFAULT_BOLD

                gravity = Gravity.CENTER

                setShadowLayer(
                    dp(context, 5).toFloat(),
                    0f,
                    0f,
                    Color.CYAN
                )
            }

            val time = TextView(context).apply {

                text = "--:--"

                textSize = 11.5f

                setTextColor(GOLD)

                typeface = Typeface.DEFAULT_BOLD

                gravity = Gravity.CENTER

                setPadding(
                    0,
                    dp(context, 6),
                    0,
                    0
                )

                setShadowLayer(
                    dp(context, 5).toFloat(),
                    0f,
                    0f,
                    GOLD
                )
            }

            content.addView(label)
            content.addView(time)

            circle.addView(
                content,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            )

            // ADD CIRCLE

            row.addView(
                circle,
                LinearLayout.LayoutParams(
                    0,
                    dp(context, 76),
                    1f
                ).apply {

                    setMargins(
                        dp(context, 2),
                        dp(context, 3),
                        dp(context, 2),
                        dp(context, 3)
                    )
                }
            )

            labels.add(label)
            times.add(time)
        }

        root.addView(
            row,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        return Result(
            root,
            title,

            times[0],
            times[1],
            times[2],
            times[3],
            times[4],

            labels[0],
            labels[1],
            labels[2],
            labels[3],
            labels[4]
        )
    }

    // ======================================
    // CONNECT PRAYER TIMES TO COUNTDOWN
    // ======================================

    fun bindNextPrayerCountdown(
        context: Context,
        prayers: Result,
        nextPrayer: SalaataIttiAanu.Result
    ) {

        val prayerViews = listOf(
            prayers.tvPrayerSubhii,
            prayers.tvPrayerZuhrii,
            prayers.tvPrayerAsrii,
            prayers.tvPrayerMaghrib,
            prayers.tvPrayerIshaa
        )

        // UPDATE WHEN PRAYER TIME CHANGES

        prayerViews.forEach { textView ->

            textView.addTextChangedListener(
                object : TextWatcher {

                    override fun beforeTextChanged(
                        s: CharSequence?,
                        start: Int,
                        count: Int,
                        after: Int
                    ) {
                    }

                    override fun onTextChanged(
                        s: CharSequence?,
                        start: Int,
                        before: Int,
                        count: Int
                    ) {
                    }

                    override fun afterTextChanged(
                        s: Editable?
                    ) {

                        refreshNextPrayer(
                            context,
                            prayers,
                            nextPrayer
                        )
                    }
                }
            )
        }

        // INITIAL UPDATE

        refreshNextPrayer(
            context,
            prayers,
            nextPrayer
        )
    }

    // ======================================
    // AUTOMATICALLY SELECT NEXT PRAYER
    // ======================================

    fun refreshNextPrayer(
        context: Context,
        prayers: Result,
        nextPrayer: SalaataIttiAanu.Result
    ) {

        val prayerList = listOf(

            "Subhii" to prayers.tvPrayerSubhii.text.toString(),

            "Zuhrii" to prayers.tvPrayerZuhrii.text.toString(),

            "Asrii" to prayers.tvPrayerAsrii.text.toString(),

            "Maghrib" to prayers.tvPrayerMaghrib.text.toString(),

            "Ishaa" to prayers.tvPrayerIshaa.text.toString()
        )

        val now = Calendar.getInstance()

        val currentSeconds =
            now.get(Calendar.HOUR_OF_DAY) * 3600 +
            now.get(Calendar.MINUTE) * 60 +
            now.get(Calendar.SECOND)

        val validPrayers = prayerList.mapNotNull { item ->

            val seconds = parsePrayerTime(item.second)

            if (seconds != null) {

                Triple(
                    item.first,
                    item.second,
                    seconds
                )

            } else {

                null
            }
        }

        if (validPrayers.isEmpty()) {

            nextPrayer.tvRemaining.text =
                "Yeroo salaataa hin argamne"

            nextPrayer.tvNextPrayer.text = "--:--"

            return
        }

        // FIND THE NEXT PRAYER

        val upcomingPrayer = validPrayers.firstOrNull {

            it.third > currentSeconds

        } ?: validPrayers.first()

        // PREPARE TARGET DATE

        val targetCalendar = Calendar.getInstance().apply {

            set(Calendar.HOUR_OF_DAY, upcomingPrayer.third / 3600)

            set(
                Calendar.MINUTE,
                (upcomingPrayer.third % 3600) / 60
            )

            set(Calendar.SECOND, 0)

            set(Calendar.MILLISECOND, 0)
        }

        // IF ALL PRAYERS HAVE PASSED,
        // SELECT TOMORROW'S FIRST PRAYER.

        if (upcomingPrayer.third <= currentSeconds) {

            targetCalendar.add(
                Calendar.DAY_OF_YEAR,
                1
            )
        }

        val targetTime = SimpleDateFormat(
            "HH:mm",
            Locale.US
        ).format(targetCalendar.time)

        // START COUNTDOWN

        SalaataIttiAanu.updateRemainingOnly(
            result = nextPrayer,
            targetTime = targetTime,
            prayerName = upcomingPrayer.first
        )

        android.util.Log.d(
            "PrayerTimesSection",
            "Next prayer: ${upcomingPrayer.first} at $targetTime"
        )
    }

    // ======================================
    // PARSE PRAYER TIME
    // SUPPORT AM/PM AND 24-HOUR
    // ======================================

    private fun parsePrayerTime(rawTime: String): Int? {

        val clean = rawTime
            .trim()
            .uppercase(Locale.US)

        if (
            clean.isBlank() ||
            clean == "--:--" ||
            clean.contains("NULL")
        ) {
            return null
        }

        val formats = listOf(
            "hh:mm a",
            "h:mm a",
            "HH:mm",
            "H:mm",
            "hh:mm:ss a",
            "HH:mm:ss"
        )

        for (pattern in formats) {

            try {

                val formatter = SimpleDateFormat(
                    pattern,
                    Locale.US
                ).apply {

                    isLenient = false
                }

                val parsed = formatter.parse(clean)

                if (parsed != null) {

                    val calendar = Calendar.getInstance().apply {

                        time = parsed
                    }

                    return (
                        calendar.get(Calendar.HOUR_OF_DAY) * 3600 +
                        calendar.get(Calendar.MINUTE) * 60
                    )
                }

            } catch (_: Exception) {

                // TRY NEXT FORMAT
            }
        }

        android.util.Log.e(
            "PrayerTimesSection",
            "Invalid prayer time: $rawTime"
        )

        return null
    }

    // ======================================
    // ANIMATED CIRCULAR RGB BORDER
    // ======================================

    private class CircleRainbowDrawable(
        private val strokeWidth: Int,
        private val colors: IntArray
    ) : GradientDrawable() {

        private val paint = Paint(
            Paint.ANTI_ALIAS_FLAG
        )

        private val matrix = Matrix()

        private var rotation = 0f

        private val animator =
            ValueAnimator.ofFloat(0f, 360f).apply {

                duration = 4000L

                repeatCount = ValueAnimator.INFINITE

                interpolator = LinearInterpolator()

                addUpdateListener {

                    rotation = it.animatedValue as Float

                    invalidateSelf()
                }
            }

        fun startAnimation() {

            if (!animator.isStarted) {

                animator.start()
            }
        }

        override fun draw(canvas: Canvas) {

            val b = bounds

            if (b.isEmpty) return

            val centerX = b.exactCenterX()
            val centerY = b.exactCenterY()

            val radius = (
                minOf(b.width(), b.height()) / 2f
            ) - strokeWidth

            val shader = SweepGradient(
                centerX,
                centerY,
                colors,
                null
            )

            matrix.setRotate(
                rotation,
                centerX,
                centerY
            )

            shader.setLocalMatrix(matrix)

            paint.shader = shader

            paint.style = Paint.Style.STROKE

            paint.strokeWidth = strokeWidth.toFloat()

            paint.strokeCap = Paint.Cap.ROUND

            paint.setShadowLayer(
                10f,
                0f,
                0f,
                Color.CYAN
            )

            canvas.drawCircle(
                centerX,
                centerY,
                radius,
                paint
            )

            paint.clearShadowLayer()

            paint.shader = null
        }

        override fun setAlpha(alpha: Int) {

            paint.alpha = alpha

            invalidateSelf()
        }

        override fun setColorFilter(
            colorFilter: ColorFilter?
        ) {

            paint.colorFilter = colorFilter

            invalidateSelf()
        }

        @Deprecated("Deprecated in Android")
        override fun getOpacity(): Int {

            return PixelFormat.TRANSLUCENT
        }
    }

    // ======================================
    // DP
    // ======================================

    private fun dp(
        context: Context,
        value: Int
    ): Int {

        return (
            value * context.resources.displayMetrics.density
        ).toInt()
    }
}
