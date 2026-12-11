package com.halaalradio.app.screens

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Outline
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import kotlin.math.abs

class MainMenuView(private val context: Context, private val language: String) {

    enum class DrawerMenuId {
        HOME,
        RADIO,
        LESSONS,
        CALENDAR,
        MOSQUES,
        QIBLA,
        BOOKS,
        SETTINGS,
        HELP
    }

    private data class AnimatedAction(
        val iconEmoji: String,
        val label: String,
        val onClick: () -> Unit
    )

    private data class DrawerRowSpec(
        val id: DrawerMenuId,
        val assetIconName: String?,
        val fallbackEmoji: String,
        val label: String
    )

    class AnimatedMenuController(
        private val container: LinearLayout,
        private val items: List<View>
    ) {
        private var isOpen = false

        fun isMenuOpen(): Boolean = isOpen

        fun toggle() {
            if (isOpen) close() else open()
        }

        fun open() {
            isOpen = true
            container.visibility = View.VISIBLE
            container.scaleX = 0.85f
            container.scaleY = 0.85f
            container.alpha = 0f

            container.animate()
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .setDuration(220L)
                .start()

            items.forEachIndexed { index, view ->
                view.scaleX = 0f
                view.scaleY = 0f
                view.alpha = 0f
                view.animate()
                    .setStartDelay(80L + (index * 55L))
                    .scaleX(1f)
                    .scaleY(1f)
                    .alpha(1f)
                    .setDuration(180L)
                    .start()
            }
        }

        fun close() {
            if (!isOpen) return
            isOpen = false
            container.animate()
                .scaleX(0.85f)
                .scaleY(0.85f)
                .alpha(0f)
                .setDuration(160L)
                .withEndAction {
                    if (!isOpen) container.visibility = View.GONE
                }
                .start()
        }
    }

    class DrawerController(
        val overlayContainer: FrameLayout,
        private val edgeSwipeHandle: View,
        private val drawerPanel: LinearLayout,
        private val scrimView: View,
        private val drawerWidthPx: Int
    ) {
        private var isOpen = false
        private var selectedId: DrawerMenuId = DrawerMenuId.HOME
        private val rowMap = mutableMapOf<DrawerMenuId, LinearLayout>()
        private val labelMap = mutableMapOf<DrawerMenuId, TextView>()

        fun isDrawerOpen(): Boolean = isOpen || overlayContainer.visibility == View.VISIBLE

        fun setSwipeEnabled(enabled: Boolean) {
            edgeSwipeHandle.visibility = if (enabled) View.VISIBLE else View.GONE
        }

        fun open() {
            isOpen = true
            overlayContainer.visibility = View.VISIBLE
            scrimView.alpha = 0f
            if (drawerPanel.translationX >= 0f || drawerPanel.translationX < -drawerWidthPx.toFloat()) {
                drawerPanel.translationX = -drawerWidthPx.toFloat()
            }

            scrimView.animate()
                .alpha(1f)
                .setDuration(220L)
                .start()

            drawerPanel.animate()
                .translationX(0f)
                .setDuration(240L)
                .start()
        }

        fun close(onClosed: (() -> Unit)? = null) {
            if (!isOpen && overlayContainer.visibility != View.VISIBLE) {
                onClosed?.invoke()
                return
            }
            isOpen = false

            scrimView.animate()
                .alpha(0f)
                .setDuration(180L)
                .start()

            drawerPanel.animate()
                .translationX(-drawerWidthPx.toFloat())
                .setDuration(200L)
                .withEndAction {
                    if (!isOpen) {
                        overlayContainer.visibility = View.GONE
                    }
                    onClosed?.invoke()
                }
                .start()
        }

        fun toggle() {
            if (isOpen) close() else open()
        }

        internal fun dragBy(deltaX: Float) {
            if (overlayContainer.visibility != View.VISIBLE) {
                overlayContainer.visibility = View.VISIBLE
                drawerPanel.translationX = -drawerWidthPx.toFloat()
            }
            val nextX = (drawerPanel.translationX + deltaX)
                .coerceIn(-drawerWidthPx.toFloat(), 0f)
            drawerPanel.translationX = nextX

            val progress = 1f - (abs(nextX) / drawerWidthPx.toFloat())
            scrimView.alpha = progress.coerceIn(0f, 1f)
        }

        internal fun finishDrag(velocityTriggered: Boolean? = null) {
            val currentX = drawerPanel.translationX
            val shouldOpen = when (velocityTriggered) {
                true -> true
                false -> false
                null -> abs(currentX) < (drawerWidthPx * 0.55f)
            }

            if (shouldOpen) {
                isOpen = true
                overlayContainer.visibility = View.VISIBLE
                scrimView.animate().alpha(1f).setDuration(180L).start()
                drawerPanel.animate().translationX(0f).setDuration(180L).start()
            } else {
                isOpen = false
                scrimView.animate().alpha(0f).setDuration(160L).start()
                drawerPanel.animate()
                    .translationX(-drawerWidthPx.toFloat())
                    .setDuration(160L)
                    .withEndAction {
                        if (!isOpen) overlayContainer.visibility = View.GONE
                    }
                    .start()
            }
        }

        fun setSelected(id: DrawerMenuId) {
            selectedId = id
            val density = overlayContainer.context.resources.displayMetrics.density
            rowMap.forEach { (itemId, row) ->
                val isSelected = itemId == id
                row.background = if (isSelected) {
                    GradientDrawable().apply {
                        shape = GradientDrawable.RECTANGLE
                        cornerRadius = 28f * density
                        setColor(Color.rgb(214, 236, 224))
                    }
                } else {
                    null
                }
                labelMap[itemId]?.setTextColor(
                    if (isSelected) Color.rgb(4, 39, 26) else Color.rgb(30, 45, 38)
                )
            }
        }

        internal fun registerRow(id: DrawerMenuId, row: LinearLayout, label: TextView) {
            rowMap[id] = row
            labelMap[id] = label
            setSelected(selectedId)
        }
    }

    private fun loadMenuAssetDrawable(fileName: String): Drawable? {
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

    private fun buildIconView(assetFileName: String?, fallbackEmoji: String, sizeDp: Int = 22): View {
        val drawable = assetFileName?.let { loadMenuAssetDrawable(it) }
        return if (drawable != null) {
            val sizePx = dp(sizeDp)
            ImageView(context).apply {
                layoutParams = LinearLayout.LayoutParams(sizePx, sizePx)
                setImageDrawable(drawable)
                scaleType = ImageView.ScaleType.CENTER_CROP
                outlineProvider = object : ViewOutlineProvider() {
                    override fun getOutline(view: View, outline: Outline) {
                        outline.setRoundRect(0, 0, view.width, view.height, dp(5).toFloat())
                    }
                }
                clipToOutline = true
            }
        } else {
            TextView(context).apply {
                text = fallbackEmoji
                textSize = 16f
                gravity = Gravity.CENTER
            }
        }
    }

    fun attachDrawer(
        rootParent: ViewGroup,
        appTitle: String = "Halaal Radio FM",
        appSubtitle: String = "Adaamaa, Ethiopia",
        avatarDrawable: Drawable? = null,
        onItemSelected: (DrawerMenuId) -> Unit
    ): DrawerController {
        val screenWidth = context.resources.displayMetrics.widthPixels
        val drawerWidth = (screenWidth * 0.78f).toInt().coerceAtMost(dp(320))
        val isRtl = language == "ar"

        // 1. Qarqara bitaa irratti qubaan gara mirgaatti harkisuuf (Edge Swipe Handle)
        val edgeHandle = View(context).apply {
            setBackgroundColor(Color.TRANSPARENT)
            isClickable = true
            isFocusable = true
        }

        // 2. Fuula Drawer fi Scrim uwwisu
        val overlay = FrameLayout(context).apply {
            visibility = View.GONE
            isClickable = true
            isFocusable = true
        }

        val scrim = View(context).apply {
            setBackgroundColor(Color.argb(145, 0, 0, 0))
        }

        overlay.addView(
            scrim,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        // 3. Drawer Panel
        val panel = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = if (isRtl) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
            setBackgroundColor(Color.rgb(248, 250, 249))
            elevation = dp(16).toFloat()
            translationX = -drawerWidth.toFloat()
            isClickable = true
        }

        // HEADER (menu_header.jpg akka fakkii header/avataritti fayyadama)
        val effectiveHeaderDrawable = avatarDrawable ?: loadMenuAssetDrawable("menu_header.jpg")

        val header = FrameLayout(context).apply {
            setBackgroundColor(Color.rgb(4, 39, 26))
        }

        if (effectiveHeaderDrawable != null) {
            val headerBg = ImageView(context).apply {
                setImageDrawable(effectiveHeaderDrawable)
                scaleType = ImageView.ScaleType.CENTER_CROP
                alpha = 0.28f
            }
            header.addView(
                headerBg,
                FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                )
            )
        }

        val headerContent = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                dp(20),
                dp(30),
                dp(20),
                dp(18)
            )
        }

        val avatarSize = dp(76)
        val avatarCircle = FrameLayout(context).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.WHITE)
                setStroke(dp(2), Color.rgb(212, 175, 55))
            }
            outlineProvider = object : ViewOutlineProvider() {
                override fun getOutline(view: View, outline: Outline) {
                    outline.setOval(0, 0, view.width, view.height)
                }
            }
            clipToOutline = true
        }

        if (effectiveHeaderDrawable != null) {
            val imgAvatar = ImageView(context).apply {
                setImageDrawable(effectiveHeaderDrawable)
                scaleType = ImageView.ScaleType.CENTER_CROP
            }
            avatarCircle.addView(
                imgAvatar,
                FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                )
            )
        } else {
            val emojiAvatar = TextView(context).apply {
                text = "📻"
                textSize = 32f
                gravity = Gravity.CENTER
            }
            avatarCircle.addView(
                emojiAvatar,
                FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                )
            )
        }

        headerContent.addView(
            avatarCircle,
            LinearLayout.LayoutParams(avatarSize, avatarSize).apply {
                bottomMargin = dp(14)
            }
        )

        val tvTitle = TextView(context).apply {
            text = appTitle
            textSize = 15.5f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        }
        headerContent.addView(tvTitle)

        val tvSubtitle = TextView(context).apply {
            text = appSubtitle
            textSize = 12.5f
            setTextColor(Color.rgb(215, 232, 222))
        }
        headerContent.addView(
            tvSubtitle,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(2)
            }
        )

        header.addView(
            headerContent,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            )
        )

        panel.addView(
            header,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        val scrollView = ScrollView(context).apply {
            isFillViewport = true
        }

        val listContainer = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                dp(12),
                dp(12),
                dp(12),
                dp(24)
            )
        }

        val drawerItems = listOf(
            DrawerRowSpec(
                DrawerMenuId.HOME,
                "fuula_jalqabaa.jpg",
                "🏠",
                tr("Fuula Duraa", "Home", "الرئيسية")
            ),
            DrawerRowSpec(
                DrawerMenuId.RADIO,
                "radio_icon.jpg",
                "📻",
                tr("Raadiyoo Islaamaa", "Islamic Radio", "الراديو الإسلامي")
            ),
            DrawerRowSpec(
                DrawerMenuId.LESSONS,
                "barnoota_barbaachisoo.jpg",
                "📖",
                tr("Barnoota Barbaachisoo Tahan", "Essential Lessons", "الدروس المهمة")
            ),
            DrawerRowSpec(
                DrawerMenuId.CALENDAR,
                "kalaandara_icon.jpg",
                "📅",
                tr("Kalaandara Islaamaa", "Islamic Calendar", "التقويم الإسلامي")
            ),
            DrawerRowSpec(
                DrawerMenuId.MOSQUES,
                "masjiida_dhihoo_icon.jpg",
                "🕌",
                tr("Masjiidota Dhihoo", "Nearby Mosques", "المساجد القريبة")
            ),
            DrawerRowSpec(
                DrawerMenuId.QIBLA,
                "kaabaa_icon.jpg",
                "🧭",
                tr("Qiblaa", "Qibla", "القبلة")
            ),
            DrawerRowSpec(
                DrawerMenuId.BOOKS,
                "kitaabota.jpg",
                "📚",
                tr("Kitaabota", "Books", "الكتب")
            ),
            DrawerRowSpec(
                DrawerMenuId.SETTINGS,
                "fuula_qindaainaa.jpg",
                "⚙️",
                tr("Qindaa'ina", "Settings", "الإعدادات")
            ),
            DrawerRowSpec(
                DrawerMenuId.HELP,
                "gargaarsaaf.jpg",
                "💬",
                tr("Gargaarsa", "Help", "المساعدة")
            )
        )

        val drawerController = DrawerController(
            overlayContainer = overlay,
            edgeSwipeHandle = edgeHandle,
            drawerPanel = panel,
            scrimView = scrim,
            drawerWidthPx = drawerWidth
        )

        scrim.setOnClickListener {
            drawerController.close()
        }

        // Quhaan qarqara bitaa irraa gara mirgaatti harkisuu (Swipe to Open)
        var edgeStartX = 0f
        var edgeLastX = 0f
        var edgeSwiping = false
        val touchSlop = dp(12).toFloat()

        edgeHandle.setOnTouchListener { v, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    edgeStartX = event.rawX
                    edgeLastX = event.rawX
                    edgeSwiping = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dxFromStart = event.rawX - edgeStartX
                    val dxStep = event.rawX - edgeLastX
                    edgeLastX = event.rawX

                    if (!edgeSwiping && dxFromStart > touchSlop) {
                        edgeSwiping = true
                    }
                    if (edgeSwiping) {
                        drawerController.dragBy(dxStep)
                        true
                    } else {
                        false
                    }
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    if (edgeSwiping) {
                        val totalDx = event.rawX - edgeStartX
                        drawerController.finishDrag(velocityTriggered = totalDx > dp(60))
                        edgeSwiping = false
                        true
                    } else {
                        v.performClick()
                        false
                    }
                }
                else -> false
            }
        }

        // Quhaan drawer keessatti gara bitaatti harkisuun cufuu (Swipe to Close)
        var panelStartX = 0f
        var panelLastX = 0f
        var panelSwiping = false

        panel.setOnTouchListener { _, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    panelStartX = event.rawX
                    panelLastX = event.rawX
                    panelSwiping = false
                    false
                }
                MotionEvent.ACTION_MOVE -> {
                    val dxFromStart = event.rawX - panelStartX
                    val dxStep = event.rawX - panelLastX
                    panelLastX = event.rawX

                    if (!panelSwiping && dxFromStart < -touchSlop && abs(dxFromStart) > abs(event.rawY - panelStartX) * 0.5f) {
                        panelSwiping = true
                    }
                    if (panelSwiping) {
                        drawerController.dragBy(dxStep)
                        true
                    } else {
                        false
                    }
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    if (panelSwiping) {
                        val totalDx = event.rawX - panelStartX
                        drawerController.finishDrag(velocityTriggered = totalDx < -dp(60))
                        panelSwiping = false
                        true
                    } else {
                        false
                    }
                }
                else -> false
            }
        }

        drawerItems.forEach { spec ->
            val row = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                minimumHeight = dp(48)
                isClickable = true
                isFocusable = true
                setPadding(
                    dp(16),
                    dp(11),
                    dp(16),
                    dp(11)
                )
                setOnClickListener {
                    drawerController.setSelected(spec.id)
                    drawerController.close {
                        onItemSelected(spec.id)
                    }
                }
            }

            val iconView = buildIconView(spec.assetIconName, spec.fallbackEmoji, sizeDp = 22)

            val labelView = TextView(context).apply {
                text = spec.label
                textSize = 14f
                setTextColor(Color.rgb(30, 45, 38))
                typeface = Typeface.DEFAULT_BOLD
                maxLines = 1
            }

            row.addView(
                iconView,
                LinearLayout.LayoutParams(
                    dp(22),
                    dp(22)
                ).apply {
                    marginEnd = dp(16)
                }
            )

            row.addView(
                labelView,
                LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )
            )

            drawerController.registerRow(spec.id, row, labelView)

            listContainer.addView(
                row,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = dp(4)
                }
            )
        }

        scrollView.addView(listContainer)
        panel.addView(
            scrollView,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        overlay.addView(
            panel,
            FrameLayout.LayoutParams(
                drawerWidth,
                FrameLayout.LayoutParams.MATCH_PARENT,
                Gravity.START
            )
        )

        rootParent.addView(
            edgeHandle,
            FrameLayout.LayoutParams(
                dp(24),
                FrameLayout.LayoutParams.MATCH_PARENT,
                Gravity.START
            )
        )

        rootParent.addView(
            overlay,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        return drawerController
    }

    fun attachAnimatedMenu(
        container: LinearLayout,
        onGpsClick: () -> Unit,
        onSettingsClick: () -> Unit
    ): AnimatedMenuController {
        container.removeAllViews()
        val animatedItems = mutableListOf<View>()

        val actions = listOf(
            AnimatedAction("📍", tr("GPS", "GPS", "الموقع"), onGpsClick),
            AnimatedAction("⚙", tr("Qindaa'ina", "Settings", "الإعدادات"), onSettingsClick)
        )

        val density = context.resources.displayMetrics.density
        val padH = (8 * density).toInt()
        val padV = (4 * density).toInt()
        val margin = (4 * density).toInt()

        val controllerHolder = arrayOfNulls<AnimatedMenuController>(1)

        actions.forEach { actionItem ->
            val pill = TextView(context).apply {
                text = "${actionItem.iconEmoji} ${actionItem.label}"
                textSize = 11f
                setTextColor(Color.WHITE)
                setTypeface(null, Typeface.BOLD)
                gravity = Gravity.CENTER
                setPadding(padH, padV, padH, padV)
                background = GradientDrawable().apply {
                    setColor(Color.rgb(0, 35, 23))
                    cornerRadius = 18 * density
                    setStroke((1.5f * density).toInt(), Color.rgb(255, 218, 55))
                }
                scaleX = 0f
                scaleY = 0f
                alpha = 0f
                setOnClickListener {
                    controllerHolder[0]?.close()
                    actionItem.onClick()
                }
            }

            val lp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                setMargins(margin, 0, margin, 0)
            }

            container.addView(pill, lp)
            animatedItems.add(pill)
        }

        return AnimatedMenuController(container, animatedItems).also {
            controllerHolder[0] = it
        }
    }

    private fun tr(om: String, en: String, ar: String): String {
        return when (language) {
            "en" -> en
            "ar" -> ar
            else -> om
        }
    }

    private fun dp(value: Int): Int {
        return (value * context.resources.displayMetrics.density).toInt()
    }

    fun createMenuView(
        onMenuItemClick: (String) -> Unit,
        onExpandClick: (String) -> Unit,
        expandedMenu: String?
    ): View {
        val scroll = ScrollView(context).apply {
            setBackgroundColor(Color.rgb(245, 248, 246))
            isFillViewport = true
        }

        val body = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = if (language == "ar") View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
            setPadding(0, dp(8), 0, dp(16))
        }

        val homeTitle = when (language) {
            "ar" -> "الرئيسية"
            "en" -> "Home"
            else -> "Fuula Duraa (Home)"
        }
        addMenuItem(body, homeTitle, "fuula_jalqabaa.jpg", "🏠") { onMenuItemClick("Home") }

        val quranTitle = when (language) {
            "ar" -> "القرآن الكريم"
            "en" -> "Quran"
            else -> "Qur'aana"
        }
        addMenuItem(body, quranTitle, "kitaabota.jpg", "📖") { onMenuItemClick("Quran") }

        val prayerTitle = when (language) {
            "ar" -> "مواقيت الصلاة"
            "en" -> "Prayer Times & Guide"
            else -> "Barnoota & Yeroo Salaataa"
        }
        addMenuItem(body, prayerTitle, "kalaandara_icon.jpg", "🕌") { onMenuItemClick("Prayer") }

        val zikrTitle = when (language) {
            "ar" -> "الأذكار والأدعية"
            "en" -> "Zikr & Du'aa"
            else -> "Zikrii fi Du'aa"
        }
        addMenuItem(body, zikrTitle, "radio_icon.jpg", "📿") { onMenuItemClick("Zikr") }

        val zakatTitle = when (language) {
            "ar" -> "حاسبة الزكاة"
            "en" -> "Zakat Calculator"
            else -> "Kalkulaatara Zakaa"
        }
        addMenuItem(body, zakatTitle, null, "💰") { onMenuItemClick("Zakat") }

        val taharahTitle = when (language) {
            "ar" -> "الطهارة والوضوء"
            "en" -> "Taharah & Wudu"
            else -> "Taharah fi Wuduu'"
        }
        addMenuItem(body, taharahTitle, null, "💧") { onMenuItemClick("Taharah") }

        val marriageTitle = when (language) {
            "ar" -> "الأسرة المسلمة"
            "en" -> "Islamic Family"
            else -> "Gaa'ila fi Maatii Islaamaa"
        }
        addMenuItem(body, marriageTitle, null, "💍") { onMenuItemClick("Marriage") }

        val qiblaTitle = when (language) {
            "ar" -> "القبلة"
            "en" -> "Qibla Finder"
            else -> "Qiblaa (Ka'abaa)"
        }
        addMenuItem(body, qiblaTitle, "kaabaa_icon.jpg", "🧭") { onMenuItemClick("Qibla") }

        val settingsTitle = when (language) {
            "ar" -> "الإعدادات"
            "en" -> "Settings"
            else -> "Qindaa'ina (Settings)"
        }
        addMenuItem(body, settingsTitle, "fuula_qindaainaa.jpg", "⚙️") { onMenuItemClick("Settings") }

        scroll.addView(body, ViewGroup.LayoutParams(-1, -2))
        return scroll
    }

    private fun addMenuItem(
        parent: LinearLayout,
        title: String,
        assetIconName: String?,
        fallbackEmoji: String,
        action: () -> Unit
    ) {
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(52)
            setPadding(dp(16), dp(10), dp(16), dp(10))
            setBackgroundColor(Color.WHITE)
            setOnClickListener { action() }
        }

        val iconView = buildIconView(assetIconName, fallbackEmoji, sizeDp = 22)
        val label = TextView(context).apply {
            text = title
            textSize = 15f
            setTextColor(Color.rgb(10, 84, 56))
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER_VERTICAL
            maxLines = 1
        }

        row.addView(
            iconView,
            LinearLayout.LayoutParams(
                dp(22),
                dp(22)
            ).apply {
                marginEnd = dp(14)
            }
        )
        row.addView(
            label,
            LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        )

        parent.addView(
            row,
            LinearLayout.LayoutParams(-1, dp(52)).apply {
                bottomMargin = dp(2)
            }
        )
    }
}
