package com.halaalradio.app.qiblaa

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.SweepGradient
import android.view.View
import android.view.animation.LinearInterpolator
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

class QiblaAnimatedViews(
    private val context: Context,
    private val ui: QiblaUiFactory
) {

    open inner class AnimatedRingFrame(
        private val rainbow: Boolean
    ) : FrameLayout(context) {

        private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val rect = RectF()
        private val path = Path()

        private var rotation = 0f
        private var animator: ValueAnimator? = null

        init {
            setWillNotDraw(false)
            setLayerType(View.LAYER_TYPE_SOFTWARE, null)
            clipChildren = false
            clipToPadding = false
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            if (width <= 0 || height <= 0) return

            val stroke = if (rainbow) ui.dp(4).toFloat() else ui.dp(3).toFloat()
            val inset = stroke + ui.dp(3).toFloat()
            rect.set(inset, inset, width - inset, height - inset)
            if (rect.width() <= 0 || rect.height() <= 0) return

            val colors = if (rainbow) {
                intArrayOf(
                    Color.parseColor("#00E5FF"),
                    Color.parseColor("#00FF91"),
                    Color.parseColor("#E8C568"),
                    Color.parseColor("#FF4FD8"),
                    Color.parseColor("#6A5CFF"),
                    Color.parseColor("#00E5FF")
                )
            } else {
                intArrayOf(
                    Color.parseColor("#D9B45B"),
                    Color.parseColor("#FFF0A6"),
                    Color.parseColor("#0A8F5B"),
                    Color.parseColor("#E8C568"),
                    Color.parseColor("#D9B45B")
                )
            }

            val shader = SweepGradient(width / 2f, height / 2f, colors, null)
            val matrix = Matrix().apply {
                setRotate(rotation, width / 2f, height / 2f)
            }
            shader.setLocalMatrix(matrix)

            borderPaint.apply {
                style = Paint.Style.STROKE
                strokeWidth = stroke
                this.shader = shader
                strokeCap = Paint.Cap.ROUND
                setShadowLayer(
                    if (rainbow) ui.dp(9).toFloat() else ui.dp(6).toFloat(),
                    0f,
                    0f,
                    if (rainbow) Color.CYAN else ui.brightGold
                )
            }

            path.reset()
            path.addRoundRect(rect, ui.dp(22).toFloat(), ui.dp(22).toFloat(), Path.Direction.CW)
            canvas.drawPath(path, borderPaint)

            borderPaint.clearShadowLayer()
            borderPaint.shader = null
        }

        private fun startAnimation() {
            if (animator?.isRunning == true) return
            animator = ValueAnimator.ofFloat(0f, 360f).apply {
                duration = if (rainbow) 4500L else 6500L
                repeatCount = ValueAnimator.INFINITE
                interpolator = LinearInterpolator()
                addUpdateListener {
                    rotation = it.animatedValue as Float
                    invalidate()
                }
                start()
            }
        }

        private fun stopAnimation() {
            animator?.cancel()
            animator = null
        }

        override fun onAttachedToWindow() {
            super.onAttachedToWindow()
            startAnimation()
        }

        override fun onDetachedFromWindow() {
            stopAnimation()
            super.onDetachedFromWindow()
        }
    }

    inner class RainbowGlowView : AnimatedRingFrame(true)

    inner class AnimatedPrayerBorder : AnimatedRingFrame(false)

    fun animatedContainer(
        child: View,
        rainbow: Boolean = false,
        fixedHeight: Int? = null
    ): FrameLayout {
        val frame = if (rainbow) RainbowGlowView() else AnimatedPrayerBorder()
        frame.setBackgroundColor(Color.TRANSPARENT)

        val childParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ).apply {
            val margin = ui.dp(if (rainbow) 8 else 4)
            setMargins(margin, margin, margin, margin)
        }

        frame.addView(child, childParams)

        frame.layoutParams = if (fixedHeight != null) {
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, fixedHeight)
        } else {
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        return frame
    }

    fun animate3DText(view: TextView) {
        view.setShadowLayer(
            ui.dp(5).toFloat(),
            0f,
            ui.dp(2).toFloat(),
            Color.argb(110, 0, 0, 0)
        )

        var animator: ValueAnimator? = null

        view.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(v: View) {
                if (animator?.isRunning == true) return

                animator = ValueAnimator.ofFloat(0.97f, 1.035f).apply {
                    duration = 1400L
                    repeatCount = ValueAnimator.INFINITE
                    repeatMode = ValueAnimator.REVERSE
                    interpolator = LinearInterpolator()
                    addUpdateListener {
                        val scale = it.animatedValue as Float
                        view.scaleX = scale
                        view.scaleY = scale
                        view.setShadowLayer(
                            ui.dp(7).toFloat(),
                            0f,
                            ui.dp(3).toFloat(),
                            Color.argb(130, 217, 180, 91)
                        )
                    }
                    start()
                }
            }

            override fun onViewDetachedFromWindow(v: View) {
                animator?.cancel()
                animator = null
                view.scaleX = 1f
                view.scaleY = 1f
            }
        })
    }
}
