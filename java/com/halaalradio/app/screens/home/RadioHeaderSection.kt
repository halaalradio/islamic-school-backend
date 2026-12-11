package com.halaalradio.app.screens.home

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Outline
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.view.animation.LinearInterpolator
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.halaalradio.app.R

object RadioHeaderSection {

    data class Result(
        val view: View,
        val btnMenu: ImageButton,
        val animatedMenuContainer: LinearLayout,
        val imgBanner: ImageView,
        val onAirView: ImageView,
        val tvRadioStatus: TextView,
        val btnRadioToggle: TextView,
        val tvRadioTitle: TextView,
        val tvHeaderTitle: TextView,
        val tvHeaderSubtitle: TextView
    )

    private fun loadAssetDrawable(context: Context, assetPath: String): Drawable? {
        return try {
            context.assets.open(assetPath).use { stream ->
                val bitmap = BitmapFactory.decodeStream(stream) ?: return null
                BitmapDrawable(context.resources, bitmap)
            }
        } catch (_: Exception) {
            null
        }
    }

    fun create(context: Context): Result {

        val gold = Color.rgb(255, 218, 55)
        val green = Color.rgb(0, 43, 27)
        val darkGreen = Color.rgb(0, 61, 38)
        val midGreen = Color.rgb(0, 105, 61)
        val brightGreen = Color.rgb(0, 145, 78)

        // ROOT FRAME
        val root = FrameLayout(context).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(
                    green,
                    darkGreen,
                    Color.rgb(0, 75, 45),
                    green
                )
            ).apply {
                cornerRadius = dp(context, 24).toFloat()
                setStroke(dp(context, 1), gold)
            }

            clipToOutline = true
        }

        // MAIN CONTENT
        val content = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL

            setPadding(
                dp(context, 8),
                dp(context, 6),
                dp(context, 8),
                dp(context, 6)
            )
        }

        root.addView(
            content,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        // TOP ROW
        val topRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        // MENU BUTTON
        val menuIconDrawable = loadAssetDrawable(context, "radioHeader_icon/menu_icon.jpg")
        val menu = ImageButton(context).apply {
            if (menuIconDrawable != null) {
                setImageDrawable(menuIconDrawable)
                scaleType = ImageView.ScaleType.CENTER_CROP
                setPadding(
                    dp(context, 3),
                    dp(context, 3),
                    dp(context, 3),
                    dp(context, 3)
                )
            } else {
                setImageResource(
                    android.R.drawable.ic_menu_sort_by_size
                )
                setColorFilter(gold)
                scaleType = ImageView.ScaleType.FIT_CENTER
                setPadding(
                    dp(context, 8),
                    dp(context, 8),
                    dp(context, 8),
                    dp(context, 8)
                )
            }

            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(midGreen)
                setStroke(dp(context, 1), gold)
            }

            outlineProvider = object : ViewOutlineProvider() {
                override fun getOutline(view: View, outline: Outline) {
                    outline.setOval(0, 0, view.width, view.height)
                }
            }
            clipToOutline = true

            contentDescription = "Baafata"
        }

        // LOGO FRAME
        val badgeFrame = FrameLayout(context).apply {

            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.WHITE)
                setStroke(dp(context, 2), gold)
            }

            clipToOutline = true
        }

        // RADIO LOGO / ANIMATION IMAGE
        val banner = ImageView(context).apply {

            scaleType = ImageView.ScaleType.CENTER_CROP

            setImageResource(R.drawable.live_animation)

            contentDescription = "Halaal Radio Live"
        }

        badgeFrame.addView(
            banner,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        // CENTER COLUMN
        val centerColumn = LinearLayout(context).apply {

            orientation = LinearLayout.VERTICAL

            gravity = Gravity.CENTER

            setPadding(
                dp(context, 6),
                0,
                dp(context, 6),
                0
            )
        }

        // HEADER TITLE
        val headerTitle = TextView(context).apply {

            text = "🇪🇹 HALAAL RADIO FM"

            textSize = 15f

            setTextColor(
                Color.rgb(255, 249, 224)
            )

            typeface = Typeface.DEFAULT_BOLD

            gravity = Gravity.CENTER

            maxLines = 1
        }

        // RADIO STATUS
        val status = TextView(context).apply {

            text = "🔴 Raadiyoon Cufaa jira"

            textSize = 11.5f

            setTextColor(Color.WHITE)

            typeface = Typeface.DEFAULT_BOLD

            gravity = Gravity.CENTER

            maxLines = 1
        }

        // SUBTITLE
        val headerSubtitle = TextView(context).apply {

            text = "Sagalee Halaalaa • Sagalee Hawaasaa"

            visibility = View.GONE
        }

        // RADIO TITLE
        val radioTitle = TextView(context).apply {

            text = "HALAAL RADIO FM LIVE"

            visibility = View.GONE
        }

        centerColumn.addView(headerTitle)
        centerColumn.addView(status)
        centerColumn.addView(headerSubtitle)
        centerColumn.addView(radioTitle)

        // RADIO PLAY BUTTON
        val toggle = TextView(context).apply {

            text = "▶"

            textSize = 16f

            setTextColor(gold)

            gravity = Gravity.CENTER

            background = GradientDrawable().apply {

                shape = GradientDrawable.OVAL

                setColor(brightGreen)

                setStroke(dp(context, 1), gold)
            }

            isClickable = true
            isFocusable = true

            elevation = dp(context, 5).toFloat()
        }

        // ADD MENU
        topRow.addView(
            menu,
            LinearLayout.LayoutParams(
                dp(context, 40),
                dp(context, 40)
            )
        )

        // ADD LOGO
        topRow.addView(
            badgeFrame,
            LinearLayout.LayoutParams(
                dp(context, 40),
                dp(context, 40)
            ).apply {
                marginStart = dp(context, 6)
            }
        )

        // ADD CENTER TITLE
        topRow.addView(
            centerColumn,
            LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        )

        // ADD PLAY BUTTON
        topRow.addView(
            toggle,
            LinearLayout.LayoutParams(
                dp(context, 40),
                dp(context, 40)
            )
        )

        content.addView(topRow)

        // ANIMATED MENU CONTAINER
        val menuContainer = LinearLayout(context).apply {

            orientation = LinearLayout.VERTICAL

            visibility = View.GONE
        }

        content.addView(menuContainer)

        // =====================================
        // CONTINUOUS SHIMMER LIGHT ANIMATION
        // =====================================

        val shimmer = ShimmerOverlay(context)

        root.addView(
            shimmer,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        return Result(
            view = root,
            btnMenu = menu,
            animatedMenuContainer = menuContainer,
            imgBanner = banner,
            onAirView = banner,
            tvRadioStatus = status,
            btnRadioToggle = toggle,
            tvRadioTitle = radioTitle,
            tvHeaderTitle = headerTitle,
            tvHeaderSubtitle = headerSubtitle
        )
    }

    // =====================================
    // CONTINUOUS MOVING LIGHT EFFECT
    // =====================================

    private class ShimmerOverlay(
        context: Context
    ) : View(context) {

        private val paint = Paint(
            Paint.ANTI_ALIAS_FLAG
        )

        private val matrix = Matrix()

        private var progress = 0f

        private var animator: ValueAnimator? = null

        private var shimmer: LinearGradient? = null

        private val sparklePaint = Paint(
            Paint.ANTI_ALIAS_FLAG
        ).apply {
            style = Paint.Style.FILL
        }

        init {

            isClickable = false
            isFocusable = false

            importantForAccessibility =
                IMPORTANT_FOR_ACCESSIBILITY_NO

            alpha = 1f
        }

        override fun onAttachedToWindow() {

            super.onAttachedToWindow()

            startShimmer()
        }

        override fun onDetachedFromWindow() {

            stopShimmer()

            super.onDetachedFromWindow()
        }

        private fun startShimmer() {

            if (animator?.isRunning == true) return

            animator = ValueAnimator.ofFloat(0f, 1f).apply {

                duration = 2800L

                repeatCount = ValueAnimator.INFINITE

                repeatMode = ValueAnimator.RESTART

                interpolator = LinearInterpolator()

                addUpdateListener {

                    progress = it.animatedValue as Float

                    invalidate()
                }

                start()
            }
        }

        private fun stopShimmer() {

            animator?.cancel()

            animator = null
        }

        override fun onDraw(canvas: Canvas) {

            super.onDraw(canvas)

            val w = width.toFloat()
            val h = height.toFloat()

            if (w <= 0f || h <= 0f) return

            // CREATE DIAGONAL SHIMMER
            if (shimmer == null) {

                shimmer = LinearGradient(
                    0f,
                    0f,
                    w * 0.38f,
                    h,
                    intArrayOf(
                        Color.TRANSPARENT,
                        Color.argb(18, 255, 255, 255),
                        Color.argb(75, 255, 235, 130),
                        Color.argb(110, 255, 255, 255),
                        Color.argb(35, 255, 218, 55),
                        Color.TRANSPARENT
                    ),
                    floatArrayOf(
                        0f,
                        0.28f,
                        0.43f,
                        0.50f,
                        0.60f,
                        1f
                    ),
                    Shader.TileMode.CLAMP
                )

                paint.shader = shimmer
            }

            // MOVE LIGHT FROM LEFT TO RIGHT
            val x = -w + (w * 2.5f * progress)

            matrix.reset()

            matrix.setTranslate(x, 0f)

            shimmer?.setLocalMatrix(matrix)

            paint.shader = shimmer

            canvas.drawRect(
                0f,
                0f,
                w,
                h,
                paint
            )

            // MOVING GOLD SPARKLES
            drawSparkles(canvas, w, h)
        }

        private fun drawSparkles(
            canvas: Canvas,
            w: Float,
            h: Float
        ) {

            val positions = floatArrayOf(
                0.18f,
                0.42f,
                0.67f,
                0.88f
            )

            for (i in positions.indices) {

                val offset =
                    (progress + i * 0.24f) % 1f

                val x = offset * w

                val y =
                    h * positions[i] +
                    kotlin.math.sin(
                        (progress * 6.28f + i).toDouble()
                    ).toFloat() * dp(context, 4)

                val pulse =
                    (0.5f + 0.5f *
                        kotlin.math.sin(
                            (progress * 12.56f + i).toDouble()
                        ).toFloat())

                val radius = dp(context, 1.2f) +
                    dp(context, 1.5f) * pulse

                sparklePaint.color = Color.argb(
                    (pulse * 125).toInt(),
                    255,
                    230,
                    120
                )

                canvas.drawCircle(
                    x,
                    y,
                    radius,
                    sparklePaint
                )
            }
        }
    }

    // =====================================
    // DP HELPERS
    // =====================================

    private fun dp(
        context: Context,
        value: Int
    ): Int {

        return (
            value *
                context.resources.displayMetrics.density
            ).toInt()
    }

    private fun dp(
        context: Context,
        value: Float
    ): Float {

        return value *
            context.resources.displayMetrics.density
    }
}
