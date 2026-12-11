package com.halaalradio.app.qiblaa

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView

class QiblaUiFactory(private val context: Context) {

    val gold = Color.parseColor("#D9B45B")
    val brightGold = Color.parseColor("#E8C568")
    val softGoldBg = Color.parseColor("#FBF2D6")
    val darkGoldText = Color.parseColor("#7A5600")
    val darkGreen = Color.parseColor("#063D2B")
    val midGreen = Color.parseColor("#0A573C")
    val green = Color.parseColor("#087044")
    val softGreenBanner = Color.parseColor("#D6EED8")
    val cream = Color.parseColor("#FFFDF5")
    val textDark = Color.parseColor("#164B35")

    fun dp(value: Int): Int = QiblaUtils.dp(context, value)

    fun loadBackgroundBitmap(): Bitmap? {
        return try {
            context.assets.open("qibla/qibla_bg/qibla_bg.jpg").use { stream ->
                val original = BitmapFactory.decodeStream(stream)
                if (original != null) {
                    val cropHeight = (original.height * 0.72f)
                        .toInt()
                        .coerceAtMost(original.height)
                    Bitmap.createBitmap(original, 0, 0, original.width, cropHeight)
                } else {
                    null
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    fun roundedBorderDrawable(
        fillColor: Int,
        strokeColor: Int,
        strokeWidthDp: Int,
        radiusDp: Int
    ): GradientDrawable = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        setColor(fillColor)
        setStroke(dp(strokeWidthDp), strokeColor)
        cornerRadius = dp(radiusDp).toFloat()
    }

    fun gradientDrawable(
        colors: IntArray,
        radiusDp: Int,
        strokeColor: Int = Color.TRANSPARENT,
        strokeWidthDp: Int = 0
    ): GradientDrawable = GradientDrawable(
        GradientDrawable.Orientation.TL_BR,
        colors
    ).apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = dp(radiusDp).toFloat()
        if (strokeWidthDp > 0) {
            setStroke(dp(strokeWidthDp), strokeColor)
        }
    }

    fun makeCard(): LinearLayout = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(10), dp(9), dp(10), dp(10))
        background = roundedBorderDrawable(cream, gold, 2, 20)
        elevation = dp(4).toFloat()
    }

    fun pillHeader(text: String): TextView = QiblaUtils.textView(
        context,
        text,
        15f,
        Color.WHITE,
        true
    ).apply {
        gravity = Gravity.CENTER
        background = gradientDrawable(
            intArrayOf(midGreen, darkGreen),
            18,
            brightGold,
            1
        )
        elevation = dp(4).toFloat()
        setPadding(dp(14), dp(6), dp(14), dp(6))
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            gravity = Gravity.CENTER_HORIZONTAL
        }
    }

    fun verticalDivider(): View = View(context).apply {
        setBackgroundColor(gold)
    }
}
