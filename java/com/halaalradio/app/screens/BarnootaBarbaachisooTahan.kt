package com.halaalradio.app.screens

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView

import com.halaalradio.app.screens.home.lessons.FullScreenLessonDialog
import com.halaalradio.app.screens.home.lessons.LessonFolderSection

class BarnootaBarbaachisooTahan(
    private val context: Context
) {

    // =============================================
    // PUBLIC CARDS - MAIN ACTIVITY COMPATIBILITY
    // =============================================

    lateinit var cardTaharah: View
        private set

    lateinit var cardWudu: View
        private set

    lateinit var cardPrayerGuide: View
        private set

    lateinit var cardZikr: View
        private set

    lateinit var cardPrayerReminder: View
        private set

    lateinit var cardZakat: View
        private set

    lateinit var cardGaailaIslaamaa: View
        private set

    // =============================================
    // PUBLIC FOLDER VIEWS
    // =============================================

    lateinit var folderBox: LinearLayout
        private set

    lateinit var circle3DButton: LinearLayout
        private set

    lateinit var folderGrid: GridLayout
        private set

    // =============================================
    // FULL SCREEN DIALOG
    // =============================================

    private var fullScreenLessonDialog: FullScreenLessonDialog? = null

    // =============================================
    // CREATE FOLDER GRID
    // =============================================

    fun createFolderGrid(
        onTaharahClick: () -> Unit,
        onWuduClick: () -> Unit,
        onPrayerGuideClick: () -> Unit,
        onZikrClick: () -> Unit,
        onPrayerReminderClick: () -> Unit,
        onZakatClick: () -> Unit,
        onGaailaClick: () -> Unit
    ): View {

        val result = LessonFolderSection.create(
            context = context,
            onTaharahClick = onTaharahClick,
            onWuduClick = onWuduClick,
            onPrayerGuideClick = onPrayerGuideClick,
            onZikrClick = onZikrClick,
            onPrayerReminderClick = onPrayerReminderClick,
            onZakatClick = onZakatClick,
            onGaailaClick = onGaailaClick
        )

        folderBox = result.folderBox
        circle3DButton = result.circle3DButton
        folderGrid = result.folderGrid

        cardTaharah = result.cardTaharah
        cardWudu = result.cardWudu
        cardPrayerGuide = result.cardPrayerGuide
        cardZikr = result.cardZikr
        cardPrayerReminder = result.cardPrayerReminder
        cardZakat = result.cardZakat
        cardGaailaIslaamaa = result.cardGaailaIslaamaa

        val allCards = listOf(
            cardTaharah to onTaharahClick,
            cardWudu to onWuduClick,
            cardPrayerGuide to onPrayerGuideClick,
            cardZikr to onZikrClick,
            cardPrayerReminder to onPrayerReminderClick,
            cardZakat to onZakatClick,
            cardGaailaIslaamaa to onGaailaClick
        )

        styleGridCards(folderGrid, allCards)

        fullScreenLessonDialog = FullScreenLessonDialog(
            context,
            folderGrid
        )

        circle3DButton.setOnClickListener {
            showAllLessonsDialog()
        }

        return folderBox
    }

    fun showAllLessonsDialog() {
        if (::folderGrid.isInitialized) {
            folderGrid.visibility = View.VISIBLE
            for (i in 0 until folderGrid.childCount) {
                folderGrid.getChildAt(i).visibility = View.VISIBLE
            }
        }
        fullScreenLessonDialog?.show()
    }

    fun openEssentialLessonsDialog(
        onTaharahClick: () -> Unit,
        onWuduClick: () -> Unit,
        onPrayerGuideClick: () -> Unit,
        onZikrClick: () -> Unit,
        onPrayerReminderClick: () -> Unit,
        onZakatClick: () -> Unit,
        onGaailaClick: () -> Unit
    ) {
        if (fullScreenLessonDialog == null) {
            createFolderGrid(
                onTaharahClick = onTaharahClick,
                onWuduClick = onWuduClick,
                onPrayerGuideClick = onPrayerGuideClick,
                onZikrClick = onZikrClick,
                onPrayerReminderClick = onPrayerReminderClick,
                onZakatClick = onZakatClick,
                onGaailaClick = onGaailaClick
            )
        }
        showAllLessonsDialog()
    }

    private fun styleGridCards(
        grid: GridLayout,
        cardsWithActions: List<Pair<View, () -> Unit>>
    ) {
        val columnCount = grid.columnCount.takeIf { it > 0 } ?: 4
        val cardHeight = dp(104)
        val marginPx = dp(5)

        grid.useDefaultMargins = false
        grid.alignmentMode = GridLayout.ALIGN_BOUNDS
        grid.setPadding(dp(8), dp(8), dp(8), dp(8))

        val cardBg = GradientDrawable().apply {
            cornerRadius = dp(14).toFloat()
            setColor(Color.rgb(0, 122, 72))
            setStroke(dp(1.5f), Color.rgb(255, 218, 55))
        }

        for (i in 0 until grid.childCount) {
            val child = grid.getChildAt(i)
            val rowIndex = i / columnCount
            val colIndex = i % columnCount

            val rowSpec = GridLayout.spec(rowIndex, 1, 0f)
            val colSpec = GridLayout.spec(colIndex, 1, 1f)

            val params = GridLayout.LayoutParams(rowSpec, colSpec).apply {
                width = 0
                height = cardHeight
                setMargins(marginPx, marginPx, marginPx, marginPx)
            }

            child.layoutParams = params
            child.background = cardBg.constantState?.newDrawable()?.mutate()
            child.elevation = dp(4).toFloat()
            child.setPadding(dp(6), dp(8), dp(6), dp(8))

            when (child) {
                is LinearLayout -> {
                    child.gravity = Gravity.CENTER
                    normalizeInnerViews(child)
                }
                is FrameLayout -> {
                    normalizeInnerViews(child)
                }
                is TextView -> {
                    child.gravity = Gravity.CENTER
                }
                is ViewGroup -> {
                    normalizeInnerViews(child)
                }
            }

            cardsWithActions.getOrNull(i)?.let { (_, action) ->
                child.isClickable = true
                child.isFocusable = true
                child.setOnClickListener { action() }
            }
        }
    }

    private fun normalizeInnerViews(container: ViewGroup) {
        for (i in 0 until container.childCount) {
            val inner = container.getChildAt(i)
            val lp = inner.layoutParams
            if (lp is ViewGroup.MarginLayoutParams) {
                lp.topMargin = dp(2)
                lp.bottomMargin = dp(2)
                inner.layoutParams = lp
            }
            if (inner is TextView) {
                inner.gravity = Gravity.CENTER
                inner.setShadowLayer(4f, 0f, 1f, Color.BLACK)
            }
            if (inner is ViewGroup) {
                normalizeInnerViews(inner)
            }
        }
    }

    private fun dp(value: Int): Int {
        return (value * context.resources.displayMetrics.density).toInt()
    }

    private fun dp(value: Float): Int {
        return (value * context.resources.displayMetrics.density).toInt()
    }
}
