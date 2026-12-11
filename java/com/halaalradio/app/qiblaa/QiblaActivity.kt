package com.halaalradio.app.qiblaa

import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class QiblaActivity : AppCompatActivity() {

    private lateinit var ui: QiblaUiFactory
    private lateinit var anim: QiblaAnimatedViews
    private lateinit var helper: QiblaSensorLocationHelper
    private lateinit var audioHelper: QiblaAudioHelper
    private lateinit var compassView: QiblaCompassView

    private lateinit var tvStatus: TextView
    private lateinit var tvGpsAccuracy: TextView
    private lateinit var tvCompassAccuracy: TextView
    private lateinit var tvDirection: TextView
    private lateinit var tvDegree: TextView
    private lateinit var tvDistance: TextView
    private lateinit var tvLocation: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ui = QiblaUiFactory(this)
        anim = QiblaAnimatedViews(this, ui)
        audioHelper = QiblaAudioHelper(this)

        applyDirection()
        window.statusBarColor = ui.darkGreen
        window.navigationBarColor = ui.darkGreen

        helper = QiblaSensorLocationHelper(
            activity = this,
            onLocationUpdated = { loc, bearing, distKm ->
                tvDistance.text = String.format(Locale.US, "≈ %.1f km", distKm)
                tvLocation.text = String.format(Locale.US, "%.4f°, %.4f°", loc.latitude, loc.longitude)
                tvDegree.text = String.format(Locale.US, "%.1f°", bearing)
                tvDirection.text = QiblaUtils.directionName(this, bearing)
                tvGpsAccuracy.text = helper.formatGpsAccuracy(loc)
            },
            onCompassUpdated = { relAngle, aligned ->
                compassView.setQiblaAngle(relAngle)
                audioHelper.onAlignmentChanged(relAngle, aligned)

                val msg = when {
                    aligned -> QiblaUtils.tr(
                        this,
                        "🕋 Qiblaa kallattii sirriirra jirta",
                        "🕋 You are facing the Qibla",
                        "🕋 أنت تواجه القبلة"
                    )
                    relAngle > 0f -> QiblaUtils.tr(
                        this,
                        "Qiblaa gara MIRGAA ➜",
                        "Qibla is to the RIGHT ➜",
                        "القبلة إلى اليمين ➜"
                    )
                    else -> QiblaUtils.tr(
                        this,
                        "Qiblaa gara BITAA ⬅",
                        "Qibla is to the LEFT ⬅",
                        "القبلة إلى اليسار ⬅"
                    )
                }
                setStatus(msg, QiblaUtils.GREEN)
            },
            onStatusChanged = { msg, hex -> setStatus(msg, hex) },
            onCompassAccuracyChanged = { txt -> tvCompassAccuracy.text = txt }
        )

        buildUi()
    }

    private fun applyDirection() {
        window.decorView.layoutDirection =
            if (QiblaUtils.isArabic(this)) View.LAYOUT_DIRECTION_RTL
            else View.LAYOUT_DIRECTION_LTR
    }

    private fun setStatus(msg: String, hexColor: String) {
        if (!::tvStatus.isInitialized) return
        tvStatus.text = msg
        tvStatus.setTextColor(
            try {
                Color.parseColor(hexColor)
            } catch (_: Exception) {
                ui.green
            }
        )
    }

    private fun buildUi() {
        val rtl = QiblaUtils.isArabic(this)
        val root = FrameLayout(this)

        val bgImage = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            val bitmap = ui.loadBackgroundBitmap()
            if (bitmap != null) setImageBitmap(bitmap) else setBackgroundColor(ui.darkGreen)
        }
        root.addView(bgImage, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT))

        val overlay = View(this).apply {
            setBackgroundColor(Color.argb(14, 0, 20, 12))
        }
        root.addView(overlay, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT))

        val main = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = if (rtl) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
        }

        // Header
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(ui.dp(12), ui.dp(8), ui.dp(12), ui.dp(8))
            background = ui.gradientDrawable(
                intArrayOf(Color.parseColor("#042D20"), ui.midGreen, ui.darkGreen),
                0,
                ui.brightGold,
                1
            )
            elevation = ui.dp(7).toFloat()
        }

        val title = QiblaUtils.textView(
            this,
            QiblaUtils.tr(this, "🕋 QIBLAA", "🕋 QIBLA", "🕋 القبلة"),
            25f,
            ui.brightGold,
            true
        ).apply { gravity = Gravity.CENTER }
        anim.animate3DText(title)

        val subtitle = QiblaUtils.textView(
            this,
            QiblaUtils.tr(this, "Kallattii Ka'abaa • Makkah", "Direction of the Kaaba • Makkah", "اتجاه الكعبة • مكة"),
            13f,
            Color.WHITE,
            false
        ).apply { gravity = Gravity.CENTER }

        val ornament = QiblaUtils.textView(this, "✦ ━━━━━━━━━━ ✦", 12f, ui.brightGold, true)
            .apply { gravity = Gravity.CENTER }

        header.addView(title)
        header.addView(subtitle)
        header.addView(ornament)
        main.addView(header, QiblaUtils.matchWidth())

        // Scrollable content
        val scroll = ScrollView(this).apply {
            isFillViewport = false
            clipToPadding = false
            setBackgroundColor(Color.TRANSPARENT)
        }

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(ui.dp(14), ui.dp(8), ui.dp(14), ui.dp(12))
        }

        // 1. Compass Section
        val compassSection = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(ui.dp(6), ui.dp(4), ui.dp(6), ui.dp(8))
        }
        compassSection.addView(
            ui.pillHeader(QiblaUtils.tr(this, "🧭 Kallattii Qiblaa", "🧭 Qibla Direction", "🧭 اتجاه القبلة"))
        )

        compassView = QiblaCompassView(this)
        val compassFrame = anim.animatedContainer(
            child = compassView,
            rainbow = true,
            fixedHeight = ui.dp(235)
        )
        compassSection.addView(
            compassFrame,
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, ui.dp(235)).apply {
                topMargin = ui.dp(4)
                bottomMargin = ui.dp(4)
            }
        )

        val rotateHint = QiblaUtils.textView(
            this,
            QiblaUtils.tr(this, "Bilbila kee suuta naannessi", "Rotate your phone slowly", "حرّك هاتفك ببطء"),
            13f,
            Color.WHITE,
            true
        ).apply {
            gravity = Gravity.CENTER
            background = ui.gradientDrawable(intArrayOf(ui.midGreen, ui.darkGreen), 16, ui.brightGold, 1)
            elevation = ui.dp(5).toFloat()
            setPadding(ui.dp(16), ui.dp(7), ui.dp(16), ui.dp(7))
        }
        compassSection.addView(
            rotateHint,
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                gravity = Gravity.CENTER_HORIZONTAL
            }
        )

        // 2. Status Card
        val statusCard = ui.makeCard().apply {
            addView(ui.pillHeader(QiblaUtils.tr(this@QiblaActivity, "📡 Haala Qiblaa", "📡 Qibla Status", "📡 حالة القبلة")))

            tvStatus = QiblaUtils.textView(
                this@QiblaActivity,
                QiblaUtils.tr(this@QiblaActivity, "Location barbaadaa jira...", "Searching for location...", "جارٍ البحث عن الموقع..."),
                14f,
                ui.darkGreen,
                true
            ).apply {
                gravity = Gravity.CENTER
                background = ui.roundedBorderDrawable(ui.softGreenBanner, Color.parseColor("#B5DEB9"), 1, 14)
                setPadding(ui.dp(10), ui.dp(8), ui.dp(10), ui.dp(8))
            }
            addView(
                tvStatus,
                LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                    topMargin = ui.dp(7)
                    bottomMargin = ui.dp(7)
                }
            )

            tvGpsAccuracy = QiblaUtils.textView(this@QiblaActivity, "--", 13f, ui.darkGreen, true).apply { gravity = Gravity.CENTER }
            val leftCol = LinearLayout(this@QiblaActivity).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                addView(QiblaUtils.textView(this@QiblaActivity, "📍 GPS", 12f, ui.textDark, true).apply { gravity = Gravity.CENTER })
                addView(tvGpsAccuracy)
            }

            tvCompassAccuracy = QiblaUtils.textView(this@QiblaActivity, "--", 13f, ui.darkGreen, true).apply { gravity = Gravity.CENTER }
            val rightCol = LinearLayout(this@QiblaActivity).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                addView(QiblaUtils.textView(this@QiblaActivity, "🧭 Compass", 12f, ui.textDark, true).apply { gravity = Gravity.CENTER })
                addView(tvCompassAccuracy)
            }

            val row = LinearLayout(this@QiblaActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                addView(leftCol, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
                addView(ui.verticalDivider(), LinearLayout.LayoutParams(ui.dp(1), ui.dp(36)).apply {
                    leftMargin = ui.dp(6)
                    rightMargin = ui.dp(6)
                })
                addView(rightCol, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            }
            addView(row)
        }

        // 3. Information Card
        val infoCard = ui.makeCard().apply {
            addView(ui.pillHeader(QiblaUtils.tr(this@QiblaActivity, "📍 Odeeffannoo", "📍 Information", "📍 معلومات")))

            tvDirection = QiblaUtils.textView(this@QiblaActivity, "--", 17f, ui.darkGreen, true).apply {
                gravity = Gravity.CENTER
                setPadding(0, ui.dp(5), 0, ui.dp(2))
            }
            anim.animate3DText(tvDirection)

            tvDegree = QiblaUtils.textView(this@QiblaActivity, "--°", 15f, ui.darkGoldText, true).apply {
                gravity = Gravity.CENTER
                background = ui.roundedBorderDrawable(ui.softGoldBg, ui.gold, 1, 12)
                setPadding(ui.dp(12), ui.dp(3), ui.dp(12), ui.dp(3))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    gravity = Gravity.CENTER_HORIZONTAL
                    bottomMargin = ui.dp(6)
                }
            }
            anim.animate3DText(tvDegree)

            tvDistance = QiblaUtils.textView(this@QiblaActivity, "-- km", 14f, ui.darkGreen, true).apply { gravity = Gravity.CENTER }
            val distCol = LinearLayout(this@QiblaActivity).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                addView(
                    QiblaUtils.textView(
                        this@QiblaActivity,
                        QiblaUtils.tr(this@QiblaActivity, "🕌 Fageenya Makkah", "🕌 Distance", "🕌 المسافة"),
                        12f,
                        ui.textDark,
                        true
                    ).apply { gravity = Gravity.CENTER }
                )
                addView(tvDistance)
            }

            tvLocation = QiblaUtils.textView(
                this@QiblaActivity,
                QiblaUtils.tr(this@QiblaActivity, "Location hin argamne", "Location not found", "لم يتم العثور على الموقع"),
                12f,
                ui.darkGreen,
                true
            ).apply { gravity = Gravity.CENTER }
            val locCol = LinearLayout(this@QiblaActivity).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                addView(
                    QiblaUtils.textView(
                        this@QiblaActivity,
                        QiblaUtils.tr(this@QiblaActivity, "🌍 Bakka keenya", "🌍 Location", "🌍 الموقع"),
                        12f,
                        ui.textDark,
                        true
                    ).apply { gravity = Gravity.CENTER }
                )
                addView(tvLocation)
            }

            val row = LinearLayout(this@QiblaActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                addView(distCol, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
                addView(ui.verticalDivider(), LinearLayout.LayoutParams(ui.dp(1), ui.dp(36)).apply {
                    leftMargin = ui.dp(6)
                    rightMargin = ui.dp(6)
                })
                addView(locCol, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            }

            addView(tvDirection)
            addView(tvDegree)
            addView(row)
        }

        // 4. Buttons
        val btnRefresh = Button(this).apply {
            text = QiblaUtils.tr(this@QiblaActivity, "⟳ LOCATION HAAROMSI", "⟳ REFRESH LOCATION", "⟳ تحديث الموقع")
            isAllCaps = false
            textSize = 11f
            setTextColor(Color.WHITE)
            background = ui.gradientDrawable(intArrayOf(Color.parseColor("#0A6845"), ui.darkGreen), 20, ui.brightGold, 2)
            elevation = ui.dp(6).toFloat()
            setPadding(ui.dp(5), ui.dp(8), ui.dp(5), ui.dp(8))
            setOnClickListener { helper.requestLocation() }
        }

        val btnCalibrate = Button(this).apply {
            text = QiblaUtils.tr(this@QiblaActivity, "🧭 CALIBRATE KOMPAA", "🧭 CALIBRATE COMPASS", "🧭 معايرة البوصلة")
            isAllCaps = false
            textSize = 11f
            setTextColor(ui.darkGreen)
            background = ui.gradientDrawable(intArrayOf(Color.parseColor("#FFE69A"), ui.gold), 20, Color.parseColor("#9A7400"), 2)
            elevation = ui.dp(6).toFloat()
            setPadding(ui.dp(5), ui.dp(8), ui.dp(5), ui.dp(8))
            setOnClickListener {
                Toast.makeText(
                    this@QiblaActivity,
                    QiblaUtils.tr(
                        this@QiblaActivity,
                        "Bilbila lakkoofsa 8 fakkaatuun naannessi.",
                        "Move phone in a figure-eight.",
                        "حرّك الهاتف على شكل رقم 8."
                    ),
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        val buttonRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            addView(btnRefresh, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginEnd = ui.dp(4) })
            addView(btnCalibrate, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = ui.dp(4) })
        }

        val gap = ui.dp(8)
        listOf(
            compassSection,
            anim.animatedContainer(statusCard),
            anim.animatedContainer(infoCard),
            buttonRow
        ).forEach { view ->
            content.addView(
                view,
                LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                    bottomMargin = gap
                }
            )
        }

        scroll.addView(content)
        main.addView(scroll, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        root.addView(main, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT))
        setContentView(root)
    }

    override fun onResume() {
        super.onResume()
        applyDirection()
        audioHelper.resetState()
        helper.resume()
    }

    override fun onPause() {
        helper.pause()
        audioHelper.release()
        super.onPause()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == QiblaUtils.LOCATION_REQUEST) {
            if (grantResults.any { it == PackageManager.PERMISSION_GRANTED }) {
                helper.startLocation()
            } else {
                setStatus(
                    QiblaUtils.tr(this, "Hayyamni Location hin kennamne.", "Location permission denied.", "لم يتم منح إذن الموقع."),
                    QiblaUtils.RED
                )
            }
        }
    }
}
