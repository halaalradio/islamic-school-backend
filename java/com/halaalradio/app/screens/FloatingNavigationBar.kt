package com.halaalradio.app.screens

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Outline
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

object FloatingNavigationBar {

    enum class NavTab {
        HOME,
        INFO
    }

    data class NavItem(
        val tab: NavTab,
        val assetFileName: String,
        val fallbackEmoji: String,
        val contentDesc: String
    )

    class Controller(
        val rootContainer: FrameLayout,
        val pillBar: LinearLayout,
        private val itemViews: Map<NavTab, FrameLayout>,
        private val density: Float
    ) {
        private var activeTab: NavTab = NavTab.HOME

        fun setSelected(tab: NavTab, animate: Boolean = true) {
            activeTab = tab

            itemViews.forEach { (itemTab, view) ->
                val isSelected = itemTab == tab

                view.background = GradientDrawable().apply {
                    cornerRadius = 18f * density
                    setColor(
                        if (isSelected) Color.rgb(42, 46, 22)
                        else Color.TRANSPARENT
                    )
                }

                if (animate) {
                    val targetScale = if (isSelected) 1.12f else 1.0f
                    view.animate()
                        .scaleX(targetScale)
                        .scaleY(targetScale)
                        .setDuration(180L)
                        .setInterpolator(OvershootInterpolator(1.2f))
                        .start()
                } else {
                    view.scaleX = if (isSelected) 1.12f else 1.0f
                    view.scaleY = if (isSelected) 1.12f else 1.0f
                }
            }
        }

        fun setVisible(visible: Boolean, animate: Boolean = true) {
            if (visible) {
                rootContainer.visibility = View.VISIBLE
                if (animate) {
                    rootContainer.alpha = 0f
                    rootContainer.translationY = 24f * density
                    rootContainer.animate()
                        .alpha(1f)
                        .translationY(0f)
                        .setDuration(240L)
                        .start()
                } else {
                    rootContainer.alpha = 1f
                    rootContainer.translationY = 0f
                }
            } else {
                if (animate) {
                    rootContainer.animate()
                        .alpha(0f)
                        .translationY(24f * density)
                        .setDuration(180L)
                        .withEndAction {
                            rootContainer.visibility = View.GONE
                        }
                        .start()
                } else {
                    rootContainer.visibility = View.GONE
                }
            }
        }
    }

    private fun loadMenuAssetDrawable(context: Context, fileName: String): Drawable? {
        return try {
            context.assets.open("menu_icon/$fileName").use { stream ->
                val options = BitmapFactory.Options().apply {
                    inSampleSize = 2
                }
                val bitmap = BitmapFactory.decodeStream(stream, null, options) ?: return null
                BitmapDrawable(context.resources, bitmap)
            }
        } catch (_: Exception) {
            null
        }
    }

    fun create(
        context: Context,
        initialTab: NavTab = NavTab.HOME,
        onTabSelected: (NavTab) -> Unit
    ): Controller {
        val density = context.resources.displayMetrics.density
        fun dp(value: Int): Int = (value * density).toInt()

        val rootContainer = FrameLayout(context).apply {
            clipChildren = false
            clipToPadding = false
        }

        val pillBar = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), dp(8), dp(8), dp(8))
            elevation = dp(8).toFloat()
            clipChildren = false
            clipToPadding = false

            background = GradientDrawable().apply {
                setColor(Color.rgb(10, 12, 11))
                cornerRadius = dp(34).toFloat()
                setStroke((1.5f * density).toInt(), Color.rgb(55, 75, 62))
            }
        }

        val items = listOf(
            NavItem(
                tab = NavTab.HOME,
                assetFileName = "fuula_jalqabaa.jpg",
                fallbackEmoji = "🏠",
                contentDesc = "Home"
            ),
            NavItem(
                tab = NavTab.INFO,
                assetFileName = "odeeyfannoo_halaal.jpg",
                fallbackEmoji = "🌏",
                contentDesc = "Oduu Halaal Media"
            )
        )

        val itemViews = mutableMapOf<NavTab, FrameLayout>()
        val controllerHolder = arrayOfNulls<Controller>(1)

        items.forEach { item ->
            val slot = FrameLayout(context).apply {
                contentDescription = item.contentDesc
                isClickable = true
                isFocusable = true
                setPadding(dp(8), dp(8), dp(8), dp(8))

                val drawable = loadMenuAssetDrawable(context, item.assetFileName)
                if (drawable != null) {
                    val iconSize = dp(24)
                    val img = ImageView(context).apply {
                        setImageDrawable(drawable)
                        scaleType = ImageView.ScaleType.CENTER_CROP
                        outlineProvider = object : ViewOutlineProvider() {
                            override fun getOutline(view: View, outline: Outline) {
                                outline.setOval(0, 0, view.width, view.height)
                            }
                        }
                        clipToOutline = true
                    }
                    addView(
                        img,
                        FrameLayout.LayoutParams(iconSize, iconSize, Gravity.CENTER)
                    )
                } else {
                    val tv = TextView(context).apply {
                        text = item.fallbackEmoji
                        textSize = 18f
                        setTextColor(
                            if (item.tab == NavTab.INFO) Color.rgb(65, 175, 245)
                            else Color.WHITE
                        )
                        gravity = Gravity.CENTER
                    }
                    addView(
                        tv,
                        FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            Gravity.CENTER
                        )
                    )
                }

                setOnClickListener {
                    controllerHolder[0]?.setSelected(item.tab, animate = true)
                    onTabSelected(item.tab)
                }
            }

            val lp = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            ).apply {
                setMargins(dp(2), 0, dp(2), 0)
            }

            pillBar.addView(slot, lp)
            itemViews[item.tab] = slot
        }

        rootContainer.addView(
            pillBar,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            )
        )

        val controller = Controller(
            rootContainer = rootContainer,
            pillBar = pillBar,
            itemViews = itemViews,
            density = density
        )
        controllerHolder[0] = controller
        controller.setSelected(initialTab, animate = false)

        return controller
    }
}
