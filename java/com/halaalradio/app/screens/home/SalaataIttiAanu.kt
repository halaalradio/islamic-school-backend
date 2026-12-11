package com.halaalradio.app.screens.home

import android.content.Context
import android.graphics.Color
import android.graphics.Outline
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.ViewOutlineProvider
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object SalaataIttiAanu {

    data class Result(
        val view: View,
        val tvNextPrayerLabel: TextView,
        val tvNextPrayer: TextView,
        val tvRemaining: TextView,
        val ivBackground: ImageView
    )

    private val GOLD = Color.rgb(255, 210, 63)         // #FFD23F
    private val DEEP_EMERALD = Color.rgb(4, 39, 26)    // #04271A
    private val CARD_BG = Color.rgb(8, 58, 38)         // #083A26
    private val CARD_BORDER = Color.rgb(212, 175, 55)  // #D4AF37
    private val SOFT_MINT = Color.rgb(215, 232, 222)   // #D7E8DE

    private val handler = Handler(Looper.getMainLooper())

    private var updater: Runnable? = null
    private var activeResult: Result? = null

    fun create(
        context: Context,
        backgroundDrawable: Drawable? = null
    ): Result {

        val radiusPx = dp(context, 18).toFloat()

        val box = FrameLayout(context).apply {

            elevation = dp(context, 6).toFloat()

            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(
                    DEEP_EMERALD,
                    CARD_BG,
                    Color.rgb(12, 74, 48)
                )
            ).apply {
                cornerRadius = radiusPx
                setStroke(
                    dp(context, 1.5f).toInt(),
                    CARD_BORDER
                )
            }

            outlineProvider = object : ViewOutlineProvider() {
                override fun getOutline(
                    view: View,
                    outline: Outline
                ) {
                    outline.setRoundRect(
                        0,
                        0,
                        view.width,
                        view.height,
                        radiusPx
                    )
                }
            }

            clipToOutline = true
        }

        // BACKGROUND IMAGE
        val bgImage = ImageView(context).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP

            if (backgroundDrawable != null) {
                setImageDrawable(backgroundDrawable)
            }
        }

        box.addView(
            bgImage,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        // EMERALD OVERLAY FOR CLEAR TEXT CONTRAST
        val scrim = View(context).apply {
            setBackgroundColor(
                Color.argb(155, 4, 39, 26)
            )
        }

        box.addView(
            scrim,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        val textColumn = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL

            gravity = Gravity.CENTER_VERTICAL or Gravity.END

            setPadding(
                dp(context, 10),
                dp(context, 10),
                dp(context, 14),
                dp(context, 10)
            )
        }

        val title = TextView(context).apply {
            text = "🕌 SALAATA ITTI AANU"
            textSize = 11f
            setTextColor(SOFT_MINT)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.END
            maxLines = 2
            setShadowLayer(
                6f,
                0f,
                1f,
                DEEP_EMERALD
            )
        }

        val prayer = TextView(context).apply {
            text = "--:--"
            textSize = 16f
            setTextColor(GOLD)

            typeface = Typeface.create(
                "sans-serif",
                Typeface.BOLD
            )

            gravity = Gravity.END
            maxLines = 2

            setShadowLayer(
                8f,
                0f,
                1f,
                DEEP_EMERALD
            )
        }

        val remaining = TextView(context).apply {
            text = "Yeroo hafte: --:--:--"
            textSize = 11.5f
            setTextColor(Color.WHITE)

            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.END
            maxLines = 1

            setShadowLayer(
                6f,
                0f,
                1f,
                DEEP_EMERALD
            )
        }

        textColumn.addView(title)

        textColumn.addView(
            prayer,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(context, 5)
                bottomMargin = dp(context, 5)
            }
        )

        textColumn.addView(remaining)

        box.addView(
            textColumn,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        return Result(
            view = box,
            tvNextPrayerLabel = title,
            tvNextPrayer = prayer,
            tvRemaining = remaining,
            ivBackground = bgImage
        )
    }

    fun updateRemainingOnly(
        result: Result,
        targetTime: String,
        prayerName: String? = null
    ) {
        stop()

        activeResult = result

        val targetSeconds = parseToSecondsOfDay(targetTime)
        if (targetSeconds == null) {
            result.tvRemaining.text = "Yeroo hafte: --:--:--"
            return
        }

        if (!prayerName.isNullOrBlank()) {
            result.tvNextPrayer.text = "$prayerName — ${formatTime(targetTime)}"
        }

        val task = object : Runnable {
            override fun run() {
                if (activeResult !== result) {
                    return
                }

                showRemainingOnly(result, targetSeconds)

                handler.postDelayed(this, 1000L)
            }
        }

        updater = task
        task.run()
    }

    private fun showRemainingOnly(
        result: Result,
        targetSecondsOfDay: Int
    ) {
        val now = Calendar.getInstance()
        val currentSeconds =
            now.get(Calendar.HOUR_OF_DAY) * 3600 +
                now.get(Calendar.MINUTE) * 60 +
                now.get(Calendar.SECOND)

        val secondsLeft = if (targetSecondsOfDay > currentSeconds) {
            targetSecondsOfDay - currentSeconds
        } else {
            (24 * 3600 - currentSeconds) + targetSecondsOfDay
        }

        val hoursLeft = secondsLeft / 3600
        val minutesLeft = (secondsLeft % 3600) / 60
        val secondsRemaining = secondsLeft % 60

        result.tvRemaining.text = String.format(
            Locale.getDefault(),
            "Yeroo hafte: %02d:%02d:%02d",
            hoursLeft,
            minutesLeft,
            secondsRemaining
        )
    }

    private fun parseToSecondsOfDay(
        rawTime: String
    ): Int? {
        val clean = rawTime.trim()

        val amPmFormats = listOf(
            SimpleDateFormat("hh:mm a", Locale.US),
            SimpleDateFormat("h:mm a", Locale.US)
        )

        for (fmt in amPmFormats) {
            try {
                fmt.isLenient = false
                val parsed = fmt.parse(clean.uppercase(Locale.US))
                if (parsed != null) {
                    val cal = Calendar.getInstance().apply {
                        time = parsed
                    }
                    return cal.get(Calendar.HOUR_OF_DAY) * 3600 +
                        cal.get(Calendar.MINUTE) * 60
                }
            } catch (_: Exception) {
            }
        }

        val parts = clean.split(":")
        if (parts.size == 2) {
            val hour = parts[0].toIntOrNull() ?: return null
            val minute = parts[1].toIntOrNull() ?: return null
            if (hour in 0..23 && minute in 0..59) {
                return hour * 3600 + minute * 60
            }
        }

        return null
    }

    private fun formatTime(
        rawTime: String
    ): String {
        val sec = parseToSecondsOfDay(rawTime) ?: return rawTime
        val hour24 = sec / 3600
        val minute = (sec % 3600) / 60

        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour24)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
        }

        return SimpleDateFormat("hh:mm a", Locale.getDefault()).format(cal.time)
    }

    fun stop() {
        updater?.let {
            handler.removeCallbacks(it)
        }

        updater = null
        activeResult = null
    }

    private fun dp(
        context: Context,
        value: Int
    ): Int {
        return (value * context.resources.displayMetrics.density).toInt()
    }

    private fun dp(
        context: Context,
        value: Float
    ): Float {
        return value * context.resources.displayMetrics.density
    }
}
