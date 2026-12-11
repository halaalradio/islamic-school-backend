package com.halaalradio.app.screens.home.lessons

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.halaalradio.app.salaata.hordoffii.HordoffiiSalaataa

class FullScreenLessonDialog(
    private val context: Context,
    private val folderGrid: GridLayout
) {

    private var dialog: Dialog? = null

    private var originalParent: ViewGroup? = null
    private var originalIndex = -1
    private var originalLayoutParams: ViewGroup.LayoutParams? = null

    private val originalTileHeights = mutableListOf<Int>()

    private val darkGreen = Color.rgb(0, 61, 38)
    private val midGreen = Color.rgb(0, 105, 61)
    private val lightGreen = Color.rgb(0, 145, 78)
    private val gold = Color.rgb(255, 218, 55)
    private val cream = Color.rgb(255, 249, 224)

    private val targetActivityClassNames: Map<String, String> = mapOf(
        "taharah" to "com.halaalradio.app.salaata.xahraa.TaharahActivity",
        "wudu" to "com.halaalradio.app.salaata.wuduu.WuduActivity",
        "salaata" to "com.halaalradio.app.salaata.hordoffii.BarnootaSalaataa",
        "zikr" to "com.halaalradio.app.salaata.zikri.ZikrActivity",
        "zakaa" to "com.halaalradio.app.salaata.zakaa.ZakatActivity",
        "marriage" to "com.halaalradio.app.marriage.MarriageActivity"
    )

    fun show(
        lessonContents: Map<String, String> = emptyMap()
    ) {
        if (dialog?.isShowing == true) return

        val newDialog = Dialog(context)
        dialog = newDialog

        val main = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(darkGreen, midGreen, darkGreen)
            )
            setPadding(dp(12), dp(16), dp(12), dp(12))
        }

        val header = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(lightGreen, darkGreen)
            ).apply {
                cornerRadius = dp(16).toFloat()
                setStroke(dp(1), gold)
            }
            setPadding(dp(16), dp(14), dp(12), dp(14))
            elevation = dp(5).toFloat()
        }

        val title = TextView(context).apply {
            text = "📚 BARNOOTA BARBAACHISOO"
            textSize = 18f
            setTextColor(gold)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER_VERTICAL
            maxLines = 2
        }

        header.addView(
            title,
            LinearLayout.LayoutParams(0, dp(48), 1f)
        )

        val closeButton = TextView(context).apply {
            text = "✕"
            textSize = 20f
            setTextColor(darkGreen)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(gold)
                setStroke(dp(1.5f), cream)
            }
            elevation = dp(3).toFloat()
            isClickable = true
            isFocusable = true
            contentDescription = "Cufi"
            layoutParams = LinearLayout.LayoutParams(dp(40), dp(40)).apply {
                marginStart = dp(8)
            }
            setOnClickListener {
                newDialog.dismiss()
            }
        }

        header.addView(closeButton)

        main.addView(
            header,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(dp(12), dp(12), dp(12), dp(10))
            }
        )

        val description = TextView(context).apply {
            text = "Barnoota Islaamaa keessaa isa barbaadde filadhu"
            textSize = 13f
            setTextColor(cream)
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(8), dp(12), dp(14))
        }

        main.addView(
            description,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        val scrollView = ScrollView(context).apply {
            isFillViewport = true
            isVerticalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
            clipToPadding = false
            setPadding(dp(12), dp(8), dp(12), dp(16))
        }

        saveOriginalPosition()
        originalTileHeights.clear()

        for (i in 0 until folderGrid.childCount) {
            val tile = folderGrid.getChildAt(i)
            val params = tile.layoutParams

            originalTileHeights.add(params?.height ?: dp(68))
            params?.height = dp(78)
            if (params != null) {
                tile.layoutParams = params
            }

            tile.alpha = 0f
            tile.scaleX = 0.92f
            tile.scaleY = 0.92f

            tile.isClickable = true
            tile.isFocusable = true
            tile.setOnClickListener {
                openMatchingTarget(tile, i, newDialog)
            }
        }

        folderGrid.visibility = View.VISIBLE
        folderGrid.alpha = 1f
        folderGrid.scaleX = 1f
        folderGrid.scaleY = 1f

        scrollView.addView(
            folderGrid,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        main.addView(
            scrollView,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        val footer = TextView(context).apply {
            text = "☪ HALAAL RADIO FM"
            textSize = 13f
            setTextColor(gold)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(14), dp(12), dp(14))
        }

        main.addView(
            footer,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        newDialog.setContentView(main)

        newDialog.setOnDismissListener {
            restoreOriginalPosition()
            if (dialog === newDialog) {
                dialog = null
            }
        }

        newDialog.show()

        newDialog.window?.apply {
            setBackgroundDrawableResource(android.R.color.transparent)
            setLayout(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT
            )
            addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
            decorView.systemUiVisibility =
                View.SYSTEM_UI_FLAG_FULLSCREEN or
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            attributes = attributes.apply {
                windowAnimations = android.R.style.Animation_Dialog
            }
        }

        main.alpha = 0f
        main.translationY = dp(25).toFloat()
        main.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(250L)
            .start()

        for (i in 0 until folderGrid.childCount) {
            val tile = folderGrid.getChildAt(i)
            tile.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(250L)
                .setStartDelay(i * 35L)
                .start()
        }
    }

    private fun resolveTargetClassName(rawText: String): String? {
        val clean = rawText.lowercase()
            .replace("'", "")
            .replace("’", "")

        val normalizedKey = when {
            clean.contains("taharah") || clean.contains("xahraa") -> "taharah"
            clean.contains("wudu") -> "wudu"
            clean.contains("salaata") -> "salaata"
            clean.contains("zikr") -> "zikr"
            clean.contains("zakaa") || clean.contains("herrega") -> "zakaa"
            clean.contains("gaaila") || clean.contains("marriage") -> "marriage"
            else -> null
        }

        return normalizedKey?.let { targetActivityClassNames[it] }
    }

    private fun openMatchingTarget(tile: View, index: Int, parentDialog: Dialog) {
        val rawText = extractAllText(tile)

        if (rawText.contains("yaadachiisa", ignoreCase = true) ||
            rawText.contains("hordoffii", ignoreCase = true)
        ) {
            parentDialog.dismiss()
            HordoffiiSalaataa.showDialog(context)
            return
        }

        val matchedClassName = resolveTargetClassName(rawText)

        if (matchedClassName != null) {
            try {
                val clazz = Class.forName(matchedClassName)
                val intent = Intent(context, clazz)
                parentDialog.dismiss()
                context.startActivity(intent)
            } catch (_: Exception) {
                Toast.makeText(
                    context,
                    "Activity hin argamne: $matchedClassName",
                    Toast.LENGTH_SHORT
                ).show()
            }
        } else {
            Toast.makeText(
                context,
                "Qophii barnoota kanaaf hin qindaa'in (${index + 1})",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun extractAllText(view: View): String {
        val sb = StringBuilder()
        fun walk(v: View) {
            if (v is TextView && !v.text.isNullOrBlank()) {
                if (sb.isNotEmpty()) sb.append(" ")
                sb.append(v.text.toString().trim())
            } else if (v is ViewGroup) {
                for (i in 0 until v.childCount) {
                    walk(v.getChildAt(i))
                }
            }
        }
        walk(view)
        return sb.toString()
    }

    private fun saveOriginalPosition() {
        val parent = folderGrid.parent as? ViewGroup
        if (parent != null) {
            originalParent = parent
            originalIndex = parent.indexOfChild(folderGrid)
            originalLayoutParams = folderGrid.layoutParams
            parent.removeView(folderGrid)
        }
    }

    private fun restoreOriginalPosition() {
        val currentParent = folderGrid.parent as? ViewGroup
        currentParent?.removeView(folderGrid)

        for (i in 0 until folderGrid.childCount) {
            val tile = folderGrid.getChildAt(i)
            if (i < originalTileHeights.size) {
                val params = tile.layoutParams
                if (params != null) {
                    params.height = originalTileHeights[i]
                    tile.layoutParams = params
                }
            }
            tile.alpha = 1f
            tile.scaleX = 1f
            tile.scaleY = 1f
        }

        folderGrid.visibility = View.VISIBLE

        val parent = originalParent
        if (parent != null && folderGrid.parent == null) {
            val index = originalIndex.coerceIn(0, parent.childCount)
            val oldParams = originalLayoutParams
            if (oldParams != null) {
                parent.addView(folderGrid, index, oldParams)
            } else {
                parent.addView(folderGrid, index)
            }
        }

        originalParent = null
        originalIndex = -1
        originalLayoutParams = null
        originalTileHeights.clear()
    }

    private fun dp(value: Int): Int {
        return (value * context.resources.displayMetrics.density).toInt()
    }

    private fun dp(value: Float): Int {
        return (value * context.resources.displayMetrics.density).toInt()
    }
}
