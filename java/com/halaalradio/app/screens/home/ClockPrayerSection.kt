package com.halaalradio.app.screens.home

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.view.animation.LinearInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ClockPrayerSection {

    data class Result(
        val view: View,
        val tvClock: TextView,
        val tvDate: TextView,
        val tvLocation: TextView,
        val ivMiniAvatar: ImageView
    )

    private val gold = Color.rgb(255, 210, 63)       // #FFD23F
    private val goldSoft = Color.rgb(255, 232, 130)
    private val deepEmerald = Color.rgb(4, 39, 26)   // #04271A
    private val innerGreen = Color.rgb(10, 58, 36)   // #0A3824
    private val softMint = Color.rgb(215, 232, 222)  // #D7E8DE
    private val warmPeach = Color.rgb(255, 214, 153)

    private val handler = Handler(Looper.getMainLooper())

    fun create(
        context: Context,
        miniAvatarDrawable: Drawable? = null,
        backgroundDrawable: Drawable? = null
    ): Result {

        val circleSize = dp(context, 136)

        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }

        val clockBox = FrameLayout(context).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    innerGreen,
                    deepEmerald,
                    Color.rgb(8, 52, 34)
                )
            ).apply {
                shape = GradientDrawable.OVAL
                setStroke(dp(context, 1), Color.rgb(55, 118, 86))
            }

            elevation = dp(context, 7).toFloat()

            outlineProvider = object : ViewOutlineProvider() {
                override fun getOutline(
                    view: View,
                    outline: Outline
                ) {
                    outline.setOval(
                        0, 0, view.width, view.height
                    )
                }
            }

            clipToOutline = true
        }

        // CLOCK BACKGROUND IMAGE
        val backgroundImage = ImageView(context).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            backgroundDrawable?.let {
                setImageDrawable(it)
            }
        }

        clockBox.addView(
            backgroundImage,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        // DARK EMERALD OVERLAY FOR HIGH CONTRAST
        val scrim = View(context).apply {
            setBackgroundColor(Color.argb(140, 4, 39, 26))
        }

        clockBox.addView(
            scrim,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        val clockContent = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(
                dp(context, 8),
                dp(context, 8),
                dp(context, 8),
                dp(context, 8)
            )
        }

        val title = TextView(context).apply {
            text = "YEROO AMMAA"
            textSize = 9f
            setTextColor(softMint)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            maxLines = 1
            setShadowLayer(5f, 0f, 1f, deepEmerald)
        }

        val clock = TextView(context).apply {
            text = "00:00:00 AM"
            textSize = 15f
            setTextColor(gold)
            gravity = Gravity.CENTER
            typeface = Typeface.create(
                Typeface.MONOSPACE,
                Typeface.BOLD
            )
            maxLines = 1
            setShadowLayer(6f, 0f, 1f, deepEmerald)
        }

        val date = TextView(context).apply {
            textSize = 9f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            maxLines = 1
            setShadowLayer(4f, 0f, 1f, deepEmerald)
        }

        val location = TextView(context).apply {
            text = "📍 Adaamaa, Ethiopia"
            textSize = 8f
            setTextColor(warmPeach)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            maxLines = 1
            setShadowLayer(4f, 0f, 1f, deepEmerald)
        }

        // OWNER PORTRAIT
        val miniAvatar = ImageView(context).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP

            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.rgb(18, 72, 46))
                setStroke(dp(context, 1.5f).toInt(), gold)
            }

            if (miniAvatarDrawable != null) {
                setImageDrawable(miniAvatarDrawable)
            }

            outlineProvider = object : ViewOutlineProvider() {
                override fun getOutline(
                    view: View,
                    outline: Outline
                ) {
                    outline.setOval(
                        0, 0, view.width, view.height
                    )
                }
            }

            clipToOutline = true
        }

        clockContent.addView(title)

        clockContent.addView(
            clock,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(context, 3)
                bottomMargin = dp(context, 3)
            }
        )

        clockContent.addView(date)

        clockContent.addView(
            location,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(context, 2)
            }
        )

        clockContent.addView(
            miniAvatar,
            LinearLayout.LayoutParams(
                dp(context, 22),
                dp(context, 22)
            ).apply {
                topMargin = dp(context, 4)
            }
        )

        clockBox.addView(
            clockContent,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        // ANIMATED GOLD & EMERALD RING BORDER
        clockBox.addView(
            GoldEmeraldBorderView(context),
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        root.addView(
            clockBox,
            LinearLayout.LayoutParams(
                circleSize,
                circleSize
            )
        )

        val timeFormat = SimpleDateFormat(
            "hh:mm:ss a",
            Locale.getDefault()
        )

        val dateFormat = SimpleDateFormat(
            "EEE, dd MMM yyyy",
            Locale.getDefault()
        )

        val clockUpdater = object : Runnable {
            override fun run() {
                val now = Date()

                clock.text = timeFormat.format(now)
                date.text = dateFormat.format(now)

                handler.postDelayed(this, 1000L)
            }
        }

        root.addOnAttachStateChangeListener(
            object : View.OnAttachStateChangeListener {
                override fun onViewAttachedToWindow(v: View) {
                    handler.removeCallbacks(clockUpdater)
                    clockUpdater.run()
                }

                override fun onViewDetachedFromWindow(v: View) {
                    handler.removeCallbacks(clockUpdater)
                }
            }
        )

        return Result(
            view = root,
            tvClock = clock,
            tvDate = date,
            tvLocation = location,
            ivMiniAvatar = miniAvatar
        )
    }

    private class GoldEmeraldBorderView(
        context: Context
    ) : View(context) {

        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val rect = RectF()
        private val matrix = Matrix()

        private val stroke = dp(context, 2.5f)

        private val colors = intArrayOf(
            gold,
            goldSoft,
            Color.rgb(52, 185, 118),
            gold,
            Color.rgb(212, 175, 55),
            Color.rgb(120, 220, 165),
            gold
        )

        private val shader = SweepGradient(
            0f,
            0f,
            colors,
            null
        )

        private var rotation = 0f

        private val animator = ValueAnimator.ofFloat(
            0f,
            360f
        ).apply {
            duration = 4800L
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()

            addUpdateListener {
                rotation = it.animatedValue as Float
                invalidate()
            }
        }

        init {
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = stroke
            paint.shader = shader

            setLayerType(
                LAYER_TYPE_SOFTWARE,
                null
            )

            isClickable = false
        }

        override fun onAttachedToWindow() {
            super.onAttachedToWindow()

            if (!animator.isStarted) {
                animator.start()
            }
        }

        override fun onDetachedFromWindow() {
            animator.cancel()
            super.onDetachedFromWindow()
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)

            val inset = stroke / 2f + dp(context, 1)

            rect.set(
                inset,
                inset,
                width.toFloat() - inset,
                height.toFloat() - inset
            )

            matrix.setRotate(
                rotation,
                width / 2f,
                height / 2f
            )

            shader.setLocalMatrix(matrix)

            canvas.drawOval(rect, paint)
        }
    }

    private fun dp(
        context: Context,
        value: Int
    ): Int {
        return (
            value * context.resources.displayMetrics.density
        ).toInt()
    }

    private fun dp(
        context: Context,
        value: Float
    ): Float {
        return value * context.resources.displayMetrics.density
    }
}
