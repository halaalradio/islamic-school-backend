package com.halaalradio.app.qindaaina

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.widget.SwitchCompat
import com.halaalradio.app.qindaaina.components.SettingsScreenBuilder
import com.halaalradio.app.qindaaina.components.SettingsTheme
import com.halaalradio.app.qindaaina.components.SettingsUiComponents

class FuulaQindaainaaViews(
    val rootView: View,
    val spinnerLanguage: Spinner,
    val switchReminder: SwitchCompat,
    val switchAdhan: SwitchCompat,
    val switchIqama: SwitchCompat,
    val switchMorningZikr: SwitchCompat,
    val switchEveningZikr: SwitchCompat,
    val switchSalawaata: SwitchCompat,
    val btnAzaana: Button,
    val btnSalawaata: Button,
    val editReminderMinutes: EditText,
    val editIqamaMinutes: EditText,
    val editZikrMinutes: EditText,
    val themeGrid: GridLayout,
    val soundGrid: GridLayout,
    val adhanGrid: GridLayout,
    val tvSoundHint: TextView,
    val btnSave: Button,
    val btnBack: Button,
    val btnCloseTop: Button
)

object FuulaQindaainaa {

    data class Palette(
        val background: Int,
        val card: Int,
        val accent: Int,
        val text: Int,
        val secondary: Int,
        val border: Int
    )

    // Halluu akka suuraa 1000264400.jpg tanatti qindaa'e
    private val defaultScreenPalette = Palette(
        background = Color.rgb(6, 48, 32),
        card = Color.rgb(12, 74, 48),
        accent = Color.rgb(255, 218, 55),
        text = Color.rgb(245, 250, 247),
        secondary = Color.rgb(185, 218, 198),
        border = Color.rgb(58, 128, 92)
    )

    fun paletteFor(theme: String): Palette {
        val base = SettingsTheme.paletteFor(theme)
        return if (theme == SettingsPreferences.THEME_CLASSIC || base == null) {
            defaultScreenPalette
        } else {
            Palette(
                background = defaultScreenPalette.background,
                card = defaultScreenPalette.card,
                accent = defaultScreenPalette.accent,
                text = defaultScreenPalette.text,
                secondary = defaultScreenPalette.secondary,
                border = defaultScreenPalette.border
            )
        }
    }

    fun themeColor(theme: String) = SettingsTheme.themeColor(theme)

    fun themeTextColor(theme: String) = SettingsTheme.themeTextColor(theme)

    private fun dp(context: Context, value: Int): Int =
        (value * context.resources.displayMetrics.density).toInt()

    private fun styleSwitch(switch: SwitchCompat, accentColor: Int) {
        switch.thumbTintList = android.content.res.ColorStateList(
            arrayOf(
                intArrayOf(android.R.attr.state_checked),
                intArrayOf(-android.R.attr.state_checked)
            ),
            intArrayOf(
                accentColor,
                Color.rgb(235, 240, 237)
            )
        )
        switch.trackTintList = android.content.res.ColorStateList(
            arrayOf(
                intArrayOf(android.R.attr.state_checked),
                intArrayOf(-android.R.attr.state_checked)
            ),
            intArrayOf(
                Color.argb(135, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor)),
                Color.rgb(75, 108, 92)
            )
        )
    }

    /**
     * Kaardii mata-duree qofa mul'isu (cufamaa `v`) fi yeroo cuqaphamu keessa isaa (`contentView`)
     * banu/cufu (`^` / `v`) uuma.
     */
    private fun makeCollapsibleSectionCard(
        context: Context,
        palette: Palette,
        titleText: String,
        contentView: View,
        initiallyExpanded: Boolean = false
    ): LinearLayout {
        val card = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(context, 14).toFloat()
                setColor(palette.card)
                setStroke(dp(context, 1), palette.border)
            }
            val pad = dp(context, 14)
            setPadding(pad, pad, pad, pad)
        }

        val headerRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            isClickable = true
            isFocusable = true
            minimumHeight = dp(context, 36)
        }

        val tvTitle = TextView(context).apply {
            text = titleText
            textSize = 15.5f
            setTextColor(palette.text)
            typeface = Typeface.DEFAULT_BOLD
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }

        val tvChevron = TextView(context).apply {
            text = if (initiallyExpanded) "^" else "v"
            textSize = 15f
            setTextColor(palette.accent)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(context, 8), 0, dp(context, 4), 0)
        }

        headerRow.addView(tvTitle)
        headerRow.addView(tvChevron)

        (contentView.parent as? ViewGroup)?.removeView(contentView)
        contentView.visibility = if (initiallyExpanded) View.VISIBLE else View.GONE
        contentView.setPadding(
            contentView.paddingLeft,
            dp(context, 12),
            contentView.paddingRight,
            contentView.paddingBottom
        )

        var isExpanded = initiallyExpanded
        headerRow.setOnClickListener {
            isExpanded = !isExpanded
            contentView.visibility = if (isExpanded) View.VISIBLE else View.GONE
            tvChevron.text = if (isExpanded) "^" else "v"
        }

        card.addView(headerRow)
        card.addView(
            contentView,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )
        return card
    }

    /**
     * Fuula qindaa'inaa keessatti mata-dureewwan qofa (`Afaan / Language`, `Salaataa fi Yaadachiisa`,
     * `Zikrii fi Salawaata`, `Halluu / Theme` fi kkf) jalqaba irratti cufanii (`v`) kaa'a;
     * yeroo fayyadamaan maqaa isaa cuqaphu qofa keessi isaa ni banama.
     */
    private fun applyCollapsedSections(context: Context, views: FuulaQindaainaaViews, palette: Palette) {
        val root = views.rootView
        if (root !is ScrollView) return
        val scrollChild = root.getChildAt(0) as? ViewGroup ?: return

        // Tarree keessaa kaardiiwwan qindaa'inaa adda baasuuf
        val spinnerParent = views.spinnerLanguage.parent as? ViewGroup
        val reminderParent = views.switchReminder.parent as? ViewGroup
        val zikrParent = views.switchMorningZikr.parent as? ViewGroup
        val themeParent = views.themeGrid.parent as? ViewGroup
        val soundParent = views.soundGrid.parent as? ViewGroup
        val adhanParent = views.adhanGrid.parent as? ViewGroup

        val sections = listOfNotNull(
            spinnerParent?.let {
                val label = when (views.spinnerLanguage.selectedItemPosition) {
                    1 -> "Language"
                    2 -> "اللغة"
                    else -> "Afaan / Language"
                }
                Triple(it, "🌐 $label", spinnerParent)
            },
            reminderParent?.let {
                val label = when (views.spinnerLanguage.selectedItemPosition) {
                    1 -> "Prayer & Reminder"
                    2 -> "الصلاة والتنبيه"
                    else -> "Salaataa fi Yaadachiisa"
                }
                Triple(it, "🕌 $label", reminderParent)
            },
            zikrParent?.let {
                val label = when (views.spinnerLanguage.selectedItemPosition) {
                    1 -> "Zikr & Salawaat"
                    2 -> "الأذكار والصلاة على النبي"
                    else -> "Zikrii fi Salawaata"
                }
                Triple(it, "📿 $label", zikrParent)
            },
            themeParent?.let {
                val label = when (views.spinnerLanguage.selectedItemPosition) {
                    1 -> "Color / Theme"
                    2 -> "اللون / المظهر"
                    else -> "Halluu / Theme"
                }
                Triple(it, "🎨 $label", themeParent)
            },
            soundParent?.let {
                val label = when (views.spinnerLanguage.selectedItemPosition) {
                    1 -> "Adhan & Alert Sound"
                    2 -> "صوت الأذان والتنبيه"
                    else -> "Sagalee Adhaanaa fi Yaadachiisaa"
                }
                Triple(it, "🔊 $label", soundParent)
            },
            adhanParent?.let {
                val label = when (views.spinnerLanguage.selectedItemPosition) {
                    1 -> "Adhan Selection"
                    2 -> "اختيار الأذان"
                    else -> "Filannoo Adhaanaa"
                }
                Triple(it, "📢 $label", adhanParent)
            }
        )

        // Kaardii mata-duree qofa qabu uumuu
        val container = if (scrollChild is LinearLayout) {
            scrollChild
        } else {
            val wrapper = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(context, 12), dp(context, 12), dp(context, 12), dp(context, 24))
            }
            root.removeView(scrollChild)
            wrapper.addView(scrollChild)
            root.addView(wrapper)
            wrapper
        }

        container.setBackgroundColor(palette.background)

        sections.forEach { (contentGroup, title, _) ->
            val parentOfCard = contentGroup.parent as? ViewGroup
            val indexInParent = parentOfCard?.indexOfChild(contentGroup) ?: -1
            if (parentOfCard != null && indexInParent >= 0) {
                parentOfCard.removeViewAt(indexInParent)
                val collapsibleCard = makeCollapsibleSectionCard(
                    context = context,
                    palette = palette,
                    titleText = title,
                    contentView = contentGroup,
                    initiallyExpanded = false
                )
                val lp = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = dp(context, 10)
                }
                parentOfCard.addView(collapsibleCard, indexInParent, lp)
            }
        }

        // Switchoota fi barruuwwan halluu palette waliin walsimsiisuu
        styleSwitch(views.switchReminder, palette.accent)
        styleSwitch(views.switchAdhan, palette.accent)
        styleSwitch(views.switchIqama, palette.accent)
        styleSwitch(views.switchMorningZikr, palette.accent)
        styleSwitch(views.switchEveningZikr, palette.accent)
        styleSwitch(views.switchSalawaata, palette.accent)

        listOf(views.editReminderMinutes, views.editIqamaMinutes, views.editZikrMinutes).forEach { edit ->
            edit.setTextColor(Color.rgb(12, 36, 25))
            edit.background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(context, 10).toFloat()
                setColor(Color.WHITE)
                setStroke(dp(context, 1), palette.accent)
            }
        }

        views.tvSoundHint.setTextColor(palette.secondary)
    }

    fun openScreen(
        context: Context,
        currentLang: String,
        setContentView: (View) -> Unit,
        onCloseToHome: () -> Unit,
        onLanguageChanged: (String) -> Unit,
        onOpenAzaana: ((Context) -> Unit)? = null,
        onOpenNearbyMosques: ((Context) -> Unit)? = null
    ) {
        val prefs = context.getSharedPreferences(
            SettingsPreferences.PREFS_APP_SETTINGS,
            Context.MODE_PRIVATE
        )

        val theme = prefs.getString(
            "theme",
            SettingsPreferences.THEME_CLASSIC
        ) ?: SettingsPreferences.THEME_CLASSIC

        val state = SettingsState(
            language = currentLang,
            reminderEnabled = prefs.getBoolean("reminder_enabled", true),
            adhanEnabled = prefs.getBoolean("adhan_enabled", true),
            iqamaEnabled = prefs.getBoolean("iqama_enabled", false),
            morningZikrEnabled = prefs.getBoolean("morning_zikr_enabled", true),
            eveningZikrEnabled = prefs.getBoolean("evening_zikr_enabled", true),
            reminderMinutes = prefs.getInt("reminder_minutes", 20),
            iqamaMinutes = prefs.getInt("iqama_minutes", 10),
            zikrMinutes = prefs.getInt("zikr_minutes", 60)
        )

        val views = SettingsScreenBuilder.build(
            context = context,
            palette = paletteFor(theme),
            state = state,
            onBackClick = onCloseToHome,
            onOpenAzaana = onOpenAzaana,
            onOpenNearbyMosques = onOpenNearbyMosques,
            onSaveClick = {}
        )

        applyCollapsedSections(context, views, paletteFor(theme))

        val selectedLanguage = {
            when (views.spinnerLanguage.selectedItemPosition) {
                1 -> SettingsPreferences.LANG_ENGLISH
                2 -> SettingsPreferences.LANG_ARABIC
                else -> SettingsPreferences.LANG_OROMO
            }
        }

        views.btnSave.setOnClickListener {
            val lang = selectedLanguage()

            prefs.edit()
                .putString(SettingsPreferences.KEY_LANGUAGE, lang)
                .putBoolean("reminder_enabled", views.switchReminder.isChecked)
                .putBoolean("adhan_enabled", views.switchAdhan.isChecked)
                .putBoolean("iqama_enabled", views.switchIqama.isChecked)
                .putBoolean("morning_zikr_enabled", views.switchMorningZikr.isChecked)
                .putBoolean("evening_zikr_enabled", views.switchEveningZikr.isChecked)
                .putInt(
                    "reminder_minutes",
                    views.editReminderMinutes.text.toString().toIntOrNull()?.coerceAtLeast(1) ?: 20
                )
                .putInt(
                    "iqama_minutes",
                    views.editIqamaMinutes.text.toString().toIntOrNull()?.coerceAtLeast(1) ?: 10
                )
                .putInt(
                    "zikr_minutes",
                    views.editZikrMinutes.text.toString().toIntOrNull()?.coerceAtLeast(1) ?: 60
                )
                .apply()

            Toast.makeText(
                context,
                when (lang) {
                    SettingsPreferences.LANG_ENGLISH -> "Settings saved"
                    SettingsPreferences.LANG_ARABIC -> "تم حفظ الإعدادات"
                    else -> "Qindaa'inni kuufameera"
                },
                Toast.LENGTH_SHORT
            ).show()

            if (lang != currentLang) {
                onLanguageChanged(lang)
            } else {
                onCloseToHome()
            }
        }

        views.btnBack.setOnClickListener { onCloseToHome() }
        views.btnCloseTop.setOnClickListener { onCloseToHome() }

        setContentView(views.rootView)
    }

    fun build(
        context: Context,
        palette: Palette,
        state: SettingsState,
        autoAnimateOpen: Boolean = true,
        openDuration: Long = 320L,
        itemStepDelay: Long = 70L,
        itemAnimDuration: Long = 240L,
        onBackClick: () -> Unit = {},
        onOpenAzaana: ((Context) -> Unit)? = null,
        onOpenNearbyMosques: ((Context) -> Unit)? = null,
        onSaveClick: (() -> Unit)? = null
    ): FuulaQindaainaaViews {
        val effectivePalette = paletteFor(SettingsPreferences.THEME_CLASSIC)
        return SettingsScreenBuilder.build(
            context = context,
            palette = effectivePalette,
            state = state,
            autoAnimateOpen = autoAnimateOpen,
            openDuration = openDuration,
            itemStepDelay = itemStepDelay,
            itemAnimDuration = itemAnimDuration,
            onBackClick = onBackClick,
            onOpenAzaana = onOpenAzaana,
            onOpenNearbyMosques = onOpenNearbyMosques,
            onSaveClick = onSaveClick
        ).also { builtViews ->
            applyCollapsedSections(context, builtViews, effectivePalette)
        }
    }

    fun createGridButton(
        context: Context,
        label: String,
        bgColor: Int,
        textColor: Int,
        selected: Boolean = false,
        borderColor: Int = Color.TRANSPARENT,
        density: Float = context.resources.displayMetrics.density
    ) = SettingsUiComponents.createGridButton(
        context, label, bgColor, textColor, selected, borderColor, density
    )

    fun gridLp(columnCount: Int, density: Float) =
        SettingsUiComponents.gridLp(columnCount, density)
}
