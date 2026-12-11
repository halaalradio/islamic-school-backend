
package com.halaalradio.qindaaina

import android.animation.ArgbEvaluator
import android.animation.ValueAnimator
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

object Gargaarsa {

    data class SababaDeeggarsaa(
        val icon: String,
        val mataDuree: String,
        val ibsa: String
    )

    data class HerregaMaallaqaa(
        val mataDuree: String,
        val balina: String,
        val ibsa: String,
        val garagalchuuText: String? = null,
        val urlBanuuf: String? = null,
        val bilbilaBanuuf: String? = null
    )

    private val GREEN_DARK = Color.rgb(0, 25, 18)
    private val GREEN_CARD = Color.rgb(0, 65, 43)
    private val GREEN_SUB = Color.rgb(0, 105, 67)
    private val GOLD = Color.rgb(255, 218, 55)
    private val CREAM = Color.rgb(255, 249, 224)
    private val CYAN = Color.rgb(0, 220, 255)
    private val PURPLE = Color.rgb(160, 90, 255)
    private val PINK = Color.rgb(255, 75, 170)
    private val WHITE = Color.WHITE

    private fun dp(context: Context, value: Int): Int {
        return (value * context.resources.displayMetrics.density).toInt()
    }

    // 3D ANIMATED GRADIENT
    private fun animatedCard(
        context: Context,
        view: View,
        colors: IntArray,
        radius: Int = 18,
        strokeWidth: Int = 2
    ) {
        val density = context.resources.displayMetrics.density

        val drawable = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            colors
        ).apply {
            cornerRadius = dp(context, radius).toFloat()
            setStroke(dp(context, strokeWidth), GOLD)
        }

        view.background = drawable
        view.elevation = dp(context, 9).toFloat()

        val animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 3200
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            interpolator = AccelerateDecelerateInterpolator()

            addUpdateListener { animation ->
                val t = animation.animatedValue as Float

                val evaluator = ArgbEvaluator()

                val first = evaluator.evaluate(
                    t,
                    colors[0],
                    CYAN
                ) as Int

                val second = evaluator.evaluate(
                    t,
                    colors[1],
                    colors[0]
                ) as Int

                val third = evaluator.evaluate(
                    t,
                    colors[2],
                    PURPLE
                ) as Int

                drawable.colors = intArrayOf(first, second, third)

                val borderColor = evaluator.evaluate(
                    t,
                    GOLD,
                    PINK
                ) as Int

                drawable.setStroke(
                    dp(context, strokeWidth),
                    borderColor
                )

                view.elevation = dp(context, 7 + (t * 7).toInt()).toFloat()
                view.invalidate()
            }
        }

        animator.start()
        view.tag = animator
    }

    // ANIMATED BUTTON
    private fun animatedButton(
        context: Context,
        view: View,
        goldButton: Boolean = false
    ) {
        val colors = if (goldButton) {
            intArrayOf(
                GOLD,
                Color.rgb(255, 170, 20),
                Color.rgb(255, 235, 120)
            )
        } else {
            intArrayOf(
                GREEN_SUB,
                Color.rgb(0, 145, 110),
                Color.rgb(0, 80, 120)
            )
        }

        animatedCard(context, view, colors, 12, 1)
    }

    private fun createText(
        context: Context,
        text: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ): TextView {
        return TextView(context).apply {
            this.text = text
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
        }
    }

    fun create(
        context: Context,
        language: String = "om",
        onBackClick: () -> Unit = {},
        onContactClick: (() -> Unit)? = null
    ): View {

        val density = context.resources.displayMetrics.density

        val rootScroll = ScrollView(context).apply {
            isFillViewport = true
            overScrollMode = View.OVER_SCROLL_NEVER
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    GREEN_DARK,
                    Color.rgb(0, 48, 36),
                    Color.rgb(0, 20, 40)
                )
            )
            setPadding(dp(context, 12), dp(context, 12),
                dp(context, 12), dp(context, 28))
        }

        val main = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = if (language == "ar") {
                View.LAYOUT_DIRECTION_RTL
            } else {
                View.LAYOUT_DIRECTION_LTR
            }
        }

        // 1. HEADER

        val headerRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(context, 4), dp(context, 8),
                dp(context, 4), dp(context, 16))
        }

        val btnBack = createText(
            context,
            if (language == "ar") "→ رجوع" else "← Duubatti",
            13f,
            GOLD,
            true
        ).apply {
            gravity = Gravity.CENTER
            setPadding(dp(context, 14), dp(context, 10),
                dp(context, 14), dp(context, 10))
            animatedButton(context, this)
            setOnClickListener { onBackClick() }
        }

        val screenTitle = createText(
            context,
            when (language) {
                "en" -> "🤝 Support Halaal Media"
                "ar" -> "🤝 دعم حلال ميديا"
                else -> "🤝 Deeggarsa Halaal Media"
            },
            17f,
            GOLD,
            true
        ).apply {
            gravity = Gravity.CENTER
            setShadowLayer(dp(context, 8).toFloat(), 0f, 0f, GOLD)
        }

        headerRow.addView(btnBack)

        headerRow.addView(
            screenTitle,
            LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f
            ).apply {
                marginStart = dp(context, 8)
            }
        )

        main.addView(headerRow)

        // 2. HERO CARD

        val heroCard = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 17), dp(context, 18),
                dp(context, 17), dp(context, 18))
        }

        animatedCard(
            context,
            heroCard,
            intArrayOf(
                Color.rgb(0, 115, 75),
                Color.rgb(0, 55, 55),
                Color.rgb(0, 30, 65)
            ),
            20,
            2
        )

        val heroTitle = createText(
            context,
            when (language) {
                "en" -> "📻 About Halaal Media & Halaal Radio"
                "ar" -> "📻 عن حلال ميديا وإذاعة حلال"
                else -> "📻 Waa'ee Halaal Media & Halaal Radio"
            },
            16f,
            GOLD,
            true
        )

        val heroQuote = createText(
            context,
            when (language) {
                "en" -> "“Supporting authentic Islamic education and community media is a lasting Sadaqah Jariyah.”"
                "ar" -> "«دعم التعليم الإسلامي الأصيل والإعلام الهادف صدقة جارية يبقى أثرها.»"
                else -> "“Barnoota Islaamaa fi miidiyaa hawaasaa deeggaruun Sadaqaa Jaariyaa yeroo hunda jiraatu dha.”"
            },
            13.5f,
            WHITE,
            true
        ).apply {
            setTypeface(Typeface.DEFAULT, Typeface.BOLD_ITALIC)
            setLineSpacing(dp(context, 3).toFloat(), 1.15f)
        }

        val heroDesc = createText(
            context,
            when (language) {
                "en" -> "Halaal Media is an independent Islamic broadcast and educational initiative dedicated to sharing Quranic teachings, prayer time guidance, and community programs freely."
                "ar" -> "حلال ميديا مبادرة إعلامية وتعليمية إسلامية تهدف إلى نشر الدروس القرآنية، ومواقيت الصلاة، وبرامج خدمة المجتمع مجاناً."
                else -> "Halaal Media sagantaa tamsaasaa fi barnoota Islaamaa hawaasaaf dhiyeessu yoo ta'u; barnoota Qur'aanaa, yeroo salaataa, fi tajaajila hawaasaa itti fufsiisuuf hojjeta."
            },
            13f,
            CREAM
        ).apply {
            setLineSpacing(dp(context, 3).toFloat(), 1.18f)
        }

        heroCard.addView(heroTitle)

        heroCard.addView(
            heroQuote,
            LinearLayout.LayoutParams(
                -1, -2
            ).apply { topMargin = dp(context, 9) }
        )

        heroCard.addView(
            heroDesc,
            LinearLayout.LayoutParams(
                -1, -2
            ).apply { topMargin = dp(context, 9) }
        )

        main.addView(
            heroCard,
            LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = dp(context, 18)
            }
        )

        // 3. SUPPORT REASONS

        val reasonsHeader = createText(
            context,
            when (language) {
                "en" -> "🌟 WHY SUPPORT HALAAL MEDIA?"
                "ar" -> "🌟 لماذا ندعم حلال ميديا؟"
                else -> "🌟 SABABOOTA HALAAL MEDIA ITTIIN DEEGGARAN"
            },
            14f,
            GOLD,
            true
        ).apply {
            setPadding(dp(context, 4), dp(context, 5),
                dp(context, 4), dp(context, 10))
        }

        main.addView(reasonsHeader)

        sababootaAfaaniin(language).forEachIndexed { index, reason ->

            val reasonCard = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(context, 13), dp(context, 13),
                    dp(context, 13), dp(context, 13))
            }

            animatedCard(
                context,
                reasonCard,
                intArrayOf(
                    GREEN_CARD,
                    Color.rgb(0, 75, 75),
                    Color.rgb(0, 40, 65)
                ),
                16,
                1
            )

            val tvIcon = createText(
                context,
                reason.icon,
                25f,
                WHITE,
                true
            ).apply {
                gravity = Gravity.CENTER
                setShadowLayer(dp(context, 8).toFloat(), 0f, 0f, CYAN)
                setPadding(dp(context, 4), 0, dp(context, 12), 0)
            }

            val textCol = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
            }

            val tvRTitle = createText(
                context,
                reason.mataDuree,
                14f,
                GOLD,
                true
            )

            val tvRDesc = createText(
                context,
                reason.ibsa,
                12.5f,
                CREAM
            ).apply {
                setLineSpacing(dp(context, 2).toFloat(), 1.15f)
            }

            textCol.addView(tvRTitle)

            textCol.addView(
                tvRDesc,
                LinearLayout.LayoutParams(-1, -2).apply {
                    topMargin = dp(context, 4)
                }
            )

            reasonCard.addView(tvIcon)

            reasonCard.addView(
                textCol,
                LinearLayout.LayoutParams(
                    0, -2, 1f
                )
            )

            main.addView(
                reasonCard,
                LinearLayout.LayoutParams(-1, -2).apply {
                    bottomMargin = dp(context, 11)
                }
            )
        }

        // 4. BANK ACCOUNTS

        val accountsHeader = createText(
            context,
            when (language) {
                "en" -> "🏦 BANK ACCOUNTS, CARD & MOBILE MONEY"
                "ar" -> "🏦 الحسابات البنكية والبطاقة والدفع عبر الجوال"
                else -> "🏦 LAKKOOFSA HERREGA BAANKII, MASTERCARD & MOBILE MONEY"
            },
            13.5f,
            GOLD,
            true
        ).apply {
            setPadding(dp(context, 4), dp(context, 12),
                dp(context, 4), dp(context, 10))
        }

        main.addView(accountsHeader)

        herregaAfaaniin(language).forEach { acc ->

            val card = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(context, 15), dp(context, 15),
                    dp(context, 15), dp(context, 15))
            }

            animatedCard(
                context,
                card,
                intArrayOf(
                    Color.rgb(0, 88, 58),
                    Color.rgb(0, 52, 65),
                    Color.rgb(20, 35, 75)
                ),
                18,
                2
            )

            val tvTitle = createText(
                context,
                acc.mataDuree,
                15f,
                GOLD,
                true
            ).apply {
                setShadowLayer(dp(context, 5).toFloat(), 0f, 0f, GOLD)
            }

            val tvValue = createText(
                context,
                acc.balina,
                17f,
                WHITE,
                true
            ).apply {
                setPadding(dp(context, 10), dp(context, 9),
                    dp(context, 10), dp(context, 9))
                background = GradientDrawable(
                    GradientDrawable.Orientation.LEFT_RIGHT,
                    intArrayOf(
                        Color.rgb(0, 40, 45),
                        Color.rgb(0, 90, 75)
                    )
                ).apply {
                    cornerRadius = dp(context, 10).toFloat()
                    setStroke(dp(context, 1), CYAN)
                }
                setShadowLayer(dp(context, 5).toFloat(), 0f, 0f, CYAN)
                gravity = Gravity.CENTER_VERTICAL
            }

            val tvDesc = createText(
                context,
                acc.ibsa,
                12.5f,
                CREAM
            ).apply {
                setLineSpacing(dp(context, 2).toFloat(), 1.15f)
            }

            card.addView(tvTitle)

            card.addView(
                tvValue,
                LinearLayout.LayoutParams(-1, -2).apply {
                    topMargin = dp(context, 9)
                }
            )

            card.addView(
                tvDesc,
                LinearLayout.LayoutParams(-1, -2).apply {
                    topMargin = dp(context, 7)
                }
            )

            if (
                !acc.garagalchuuText.isNullOrBlank() ||
                !acc.urlBanuuf.isNullOrBlank() ||
                !acc.bilbilaBanuuf.isNullOrBlank()
            ) {

                val actionsRow = LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                }

                if (!acc.garagalchuuText.isNullOrBlank()) {

                    val btnCopy = createText(
                        context,
                        when (language) {
                            "en" -> "📋 Copy"
                            "ar" -> "📋 نسخ"
                            else -> "📋 Garagalchi"
                        },
                        12f,
                        GREEN_DARK,
                        true
                    ).apply {
                        gravity = Gravity.CENTER
                        setPadding(dp(context, 10), dp(context, 10),
                            dp(context, 10), dp(context, 10))
                        animatedButton(context, this, true)

                        setOnClickListener {
                            copyToClipboard(
                                context,
                                acc.mataDuree,
                                acc.garagalchuuText,
                                language
                            )
                        }
                    }

                    actionsRow.addView(
                        btnCopy,
                        LinearLayout.LayoutParams(
                            0, -2, 1f
                        ).apply {
                            marginEnd = dp(context, 8)
                        }
                    )
                }

                if (!acc.urlBanuuf.isNullOrBlank()) {

                    val btnOpen = createText(
                        context,
                        when (language) {
                            "en" -> "🌐 Open Link"
                            "ar" -> "🌐 فتح الرابط"
                            else -> "🌐 Linkii Bani"
                        },
                        12f,
                        WHITE,
                        true
                    ).apply {
                        gravity = Gravity.CENTER
                        setPadding(dp(context, 8), dp(context, 10),
                            dp(context, 8), dp(context, 10))
                        animatedButton(context, this)

                        setOnClickListener {
                            try {
                                context.startActivity(
                                    Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse(acc.urlBanuuf)
                                    )
                                )
                            } catch (_: Exception) {
                                Toast.makeText(
                                    context,
                                    "Link banachuun hin danda'amne",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }

                    actionsRow.addView(
                        btnOpen,
                        LinearLayout.LayoutParams(0, -2, 1f)
                    )

                } else if (!acc.bilbilaBanuuf.isNullOrBlank()) {

                    val btnCall = createText(
                        context,
                        when (language) {
                            "en" -> "📞 Call"
                            "ar" -> "📞 اتصال"
                            else -> "📞 Bilbili"
                        },
                        12f,
                        WHITE,
                        true
                    ).apply {
                        gravity = Gravity.CENTER
                        setPadding(dp(context, 8), dp(context, 10),
                            dp(context, 8), dp(context, 10))
                        animatedButton(context, this)

                        setOnClickListener {
                            try {
                                context.startActivity(
                                    Intent(
                                        Intent.ACTION_DIAL,
                                        Uri.parse("tel:${acc.bilbilaBanuuf}")
                                    )
                                )
                            } catch (_: Exception) {
                            }
                        }
                    }

                    actionsRow.addView(
                        btnCall,
                        LinearLayout.LayoutParams(0, -2, 1f)
                    )
                }

                card.addView(
                    actionsRow,
                    LinearLayout.LayoutParams(-1, -2).apply {
                        topMargin = dp(context, 12)
                    }
                )
            }

            main.addView(
                card,
                LinearLayout.LayoutParams(-1, -2).apply {
                    bottomMargin = dp(context, 13)
                }
            )
        }

        // 5. CONTACT US

        val contactHeader = createText(
            context,
            when (language) {
                "en" -> "📞 CONTACT US (IMO, WHATSAPP, TELEGRAM & GMAIL)"
                "ar" -> "📞 تواصل معنا (إيمو، واتساب، تيليجرام، جيميل)"
                else -> "📞 NU QUUNNAMUUF (IMO, WHATSAPP, TELEGRAM & GMAIL)"
            },
            13.5f,
            GOLD,
            true
        ).apply {
            setPadding(dp(context, 4), dp(context, 12),
                dp(context, 4), dp(context, 10))
        }

        main.addView(contactHeader)

        val contactCard = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 15), dp(context, 15),
                dp(context, 15), dp(context, 15))
        }

        animatedCard(
            context,
            contactCard,
            intArrayOf(
                Color.rgb(0, 105, 70),
                Color.rgb(0, 55, 75),
                Color.rgb(30, 35, 90)
            ),
            20,
            2
        )

        val tvPhoneLabel = createText(
            context,
            when (language) {
                "en" -> "📱 Phone / Imo / WhatsApp / Telegram"
                "ar" -> "📱 الهاتف / إيمو / واتساب / تيليجرام"
                else -> "📱 Bilbila / Imo / WhatsApp / Telegram"
            },
            14f,
            GOLD,
            true
        )

        val tvPhoneValue = createText(
            context,
            "+251910707805",
            17f,
            WHITE,
            true
        )

        val tvEmailLabel = createText(
            context,
            "✉️ Gmail",
            14f,
            GOLD,
            true
        )

        val tvEmailValue = createText(
            context,
            "gammeetube@gmail.com",
            15f,
            CREAM,
            true
        )

        contactCard.addView(tvPhoneLabel)

        contactCard.addView(
            tvPhoneValue,
            LinearLayout.LayoutParams(-1, -2).apply {
                topMargin = dp(context, 5)
                bottomMargin = dp(context, 12)
            }
        )

        contactCard.addView(tvEmailLabel)

        contactCard.addView(
            tvEmailValue,
            LinearLayout.LayoutParams(-1, -2).apply {
                topMargin = dp(context, 5)
                bottomMargin = dp(context, 14)
            }
        )

        val contactButtonsRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val btnCallSupport = createText(
            context,
            when (language) {
                "en" -> "📞 Call / Copy"
                "ar" -> "📞 اتصال / نسخ"
                else -> "📞 Bilbili & Garagalchi"
            },
            12f,
            GREEN_DARK,
            true
        ).apply {
            gravity = Gravity.CENTER
            setPadding(dp(context, 8), dp(context, 11),
                dp(context, 8), dp(context, 11))
            animatedButton(context, this, true)

            setOnClickListener {
                copyToClipboard(
                    context,
                    "Bilbila Halaal Media",
                    "+251910707805",
                    language
                )

                try {
                    context.startActivity(
                        Intent(
                            Intent.ACTION_DIAL,
                            Uri.parse("tel:+251910707805")
                        )
                    )
                } catch (_: Exception) {
                }
            }
        }

        val btnEmailSupport = createText(
            context,
            when (language) {
                "en" -> "📩 Send Gmail"
                "ar" -> "📩 إرسال بريد"
                else -> "📩 Gmail Ergi"
            },
            12f,
            WHITE,
            true
        ).apply {
            gravity = Gravity.CENTER
            setPadding(dp(context, 8), dp(context, 11),
                dp(context, 8), dp(context, 11))
            animatedButton(context, this)

            setOnClickListener {
                if (onContactClick != null) {
                    onContactClick()
                } else {
                    copyToClipboard(
                        context,
                        "Gmail",
                        "gammeetube@gmail.com",
                        language
                    )

                    try {
                        val intent = Intent(
                            Intent.ACTION_SENDTO
                        ).apply {
                            data = Uri.parse("mailto:gammeetube@gmail.com")
                            putExtra(
                                Intent.EXTRA_SUBJECT,
                                "Deeggarsa Halaal Media"
                            )
                        }

                        context.startActivity(
                            Intent.createChooser(intent, "Gmail")
                        )
                    } catch (_: Exception) {
                    }
                }
            }
        }

        contactButtonsRow.addView(
            btnCallSupport,
            LinearLayout.LayoutParams(0, -2, 1f).apply {
                marginEnd = dp(context, 8)
            }
        )

        contactButtonsRow.addView(
            btnEmailSupport,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        contactCard.addView(contactButtonsRow)

        main.addView(
            contactCard,
            LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = dp(context, 15)
            }
        )

        // FOOTER

        val footer = createText(
            context,
            when (language) {
                "en" -> "✨ HALAAL MEDIA • ISLAMIC MEDIA & EDUCATION ✨"
                "ar" -> "✨ حلال ميديا • الإعلام والتعليم الإسلامي ✨"
                else -> "✨ HALAAL MEDIA • MIIDIYAA FI BARNOOTA ISLAAMAA ✨"
            },
            11f,
            GOLD,
            true
        ).apply {
            gravity = Gravity.CENTER
            setPadding(dp(context, 8), dp(context, 15),
                dp(context, 8), dp(context, 15))
            setShadowLayer(dp(context, 7).toFloat(), 0f, 0f, GOLD)
        }

        main.addView(footer)

        rootScroll.addView(
            main,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        return rootScroll
    }

    // COPY FUNCTION

    private fun copyToClipboard(
        context: Context,
        label: String,
        text: String,
        language: String
    ) {
        val clipboard = context.getSystemService(
            Context.CLIPBOARD_SERVICE
        ) as ClipboardManager

        clipboard.setPrimaryClip(
            ClipData.newPlainText(label, text)
        )

        val msg = when (language) {
            "en" -> "Copied: $text"
            "ar" -> "تم النسخ: $text"
            else -> "Garagalffameera: $text"
        }

        Toast.makeText(
            context,
            msg,
            Toast.LENGTH_SHORT
        ).show()
    }

    // SUPPORT REASONS

    private fun sababootaAfaaniin(
        language: String
    ): List<SababaDeeggarsaa> {

        return when (language) {

            "en" -> listOf(
                SababaDeeggarsaa(
                    "📡",
                    "Continuous Broadcast & Server Costs",
                    "Keeping Halaal Radio and Halaal Media online requires ongoing hosting, streaming, and technical maintenance."
                ),
                SababaDeeggarsaa(
                    "📖",
                    "Free Quran & Islamic Education",
                    "Preparing and sharing free lessons, books, and prayer resources for the community."
                ),
                SababaDeeggarsaa(
                    "📱",
                    "App & Media Development",
                    "Improving mobile tools, news updates, and community outreach across platforms."
                )
            )

            "ar" -> listOf(
                SababaDeeggarsaa(
                    "📡",
                    "استمرار البث وتكاليف التشغيل",
                    "دعم تكاليف الخوادم والاستضافة والبث المستمر لحلال ميديا وإذاعة حلال."
                ),
                SababaDeeggarsaa(
                    "📖",
                    "نشر التعليم الإسلامي والكتب مجاناً",
                    "إعداد الدروس والكتب ومواقيت الصلاة لتكون متاحة ومجانية للمجتمع."
                ),
                SababaDeeggarsaa(
                    "📱",
                    "تطوير التطبيق والخدمات",
                    "تحسين التطبيق والأخبار وتوسيع نطاق الخدمة الدعوية والمجتمعية."
                )
            )

            else -> listOf(
                SababaDeeggarsaa(
                    "📡",
                    "Tamsaasa & Baasii Sarvarii (Server)",
                    "Tamsaasni Halaal Media fi Halaal Radio osoo addaan hin citin hawaasaaf akka dhaqqabuuf baasii uwwisuuf."
                ),
                SababaDeeggarsaa(
                    "📖",
                    "Barnoota Islaamaa & Kitaabota Bilisaa",
                    "Barnoota Qur'aanaa, yeroo salaataa, fi kitaabota Islaamaa bilisaan hawaasaaf dhiyeessuuf."
                ),
                SababaDeeggarsaa(
                    "📱",
                    "Fooyya'iinsa Appii & Tajaajila Hawaasaa",
                    "Appii fi tajaajila Halaal Media yeroo yeroon fooyyessuun hawaasa biraan gahuuf."
                )
            )
        }
    }

    // BANK ACCOUNT DATA

    private fun herregaAfaaniin(
        language: String
    ): List<HerregaMaallaqaa> {

        val english = language == "en"
        val arabic = language == "ar"

        return if (english) {

            listOf(
                HerregaMaallaqaa(
                    "🏦 Commercial Bank of Ethiopia (CBE)",
                    "1000727594918",
                    "Support Halaal Media via CBE bank transfer.",
                    "1000727594918"
                ),
                HerregaMaallaqaa(
                    "🏦 Oromia Cooperative Bank",
                    "1008500454649",
                    "Support Halaal Media via Cooperative Bank of Oromia.",
                    "1008500454649"
                ),
                HerregaMaallaqaa(
                    "🏦 Awash Bank",
                    "014251031845900",
                    "Support Halaal Media via Awash Bank.",
                    "014251031845900"
                ),
                HerregaMaallaqaa(
                    "🏦 Ramis Bank",
                    "1010029594301",
                    "Support Halaal Media via Ramis Bank.",
                    "1010029594301"
                ),
                HerregaMaallaqaa(
                    "🏦 Dashen Bank",
                    "2943610557711",
                    "Support Halaal Media via Dashen Bank.",
                    "2943610557711"
                ),
                HerregaMaallaqaa(
                    "💳 Mastercard",
                    "4938755408212502",
                    "Card details for Halaal Media support.",
                    "4938755408212502"
                ),
                HerregaMaallaqaa(
                    "📱 M-Pesa",
                    "+251716690005",
                    "Send support via M-Pesa.",
                    "+251716690005",
                    bilbilaBanuuf = "+251716690005"
                ),
                HerregaMaallaqaa(
                    "📱 Telebirr",
                    "+251910707805",
                    "Send support via Telebirr.",
                    "+251910707805",
                    bilbilaBanuuf = "+251910707805"
                )
            )

        } else if (arabic) {

            listOf(
                HerregaMaallaqaa(
                    "🏦 البنك التجاري الإثيوبي (CBE)",
                    "1000727594918",
                    "ادعم حلال ميديا عبر البنك التجاري الإثيوبي.",
                    "1000727594918"
                ),
                HerregaMaallaqaa(
                    "🏦 بنك تعاونية أوروميا",
                    "1008500454649",
                    "ادعم حلال ميديا عبر بنك تعاونية أوروميا.",
                    "1008500454649"
                ),
                HerregaMaallaqaa(
                    "🏦 بنك أواش",
                    "014251031845900",
                    "ادعم حلال ميديا عبر بنك أواش.",
                    "014251031845900"
                ),
                HerregaMaallaqaa(
                    "🏦 بنك راميس",
                    "1010029594301",
                    "ادعم حلال ميديا عبر بنك راميس.",
                    "1010029594301"
                ),
                HerregaMaallaqaa(
                    "🏦 بنك داشن",
                    "2943610557711",
                    "ادعم حلال ميديا عبر بنك داشن.",
                    "2943610557711"
                ),
                HerregaMaallaqaa(
                    "💳 ماستركارد (Mastercard)",
                    "4938755408212502",
                    "بيانات البطاقة لدعم حلال ميديا.",
                    "4938755408212502"
                ),
                HerregaMaallaqaa(
                    "📱 إم-بيزا (M-Pesa)",
                    "+251716690005",
                    "أرسل الدعم عبر M-Pesa.",
                    "+251716690005",
                    bilbilaBanuuf = "+251716690005"
                ),
                HerregaMaallaqaa(
                    "📱 تيليبير (Telebirr)",
                    "+251910707805",
                    "أرسل الدعم عبر Telebirr.",
                    "+251910707805",
                    bilbilaBanuuf = "+251910707805"
                )
            )

        } else {

            listOf(
                HerregaMaallaqaa(
                    "🏦 Baankii Daldala Itoophiyaa (CBE)",
                    "1000727594918",
                    "Halaal Media gargaaruuf lakkoofsa herrega Baankii Daldala Itoophiyaa.",
                    "1000727594918"
                ),
                HerregaMaallaqaa(
                    "🏦 Baankii Hojii Gamtaa Oromiyaa",
                    "1008500454649",
                    "Halaal Media gargaaruuf lakkoofsa herrega Hojii Gamtaa Oromiyaa.",
                    "1008500454649"
                ),
                HerregaMaallaqaa(
                    "🏦 Baankii Awaash",
                    "014251031845900",
                    "Halaal Media gargaaruuf lakkoofsa herrega Baankii Awaash.",
                    "014251031845900"
                ),
                HerregaMaallaqaa(
                    "🏦 Baankii Raammis",
                    "1010029594301",
                    "Halaal Media gargaaruuf lakkoofsa herrega Baankii Raammis.",
                    "1010029594301"
                ),
                HerregaMaallaqaa(
                    "🏦 Daashin Baankii",
                    "2943610557711",
                    "Halaal Media gargaaruuf lakkoofsa herrega Daashin Baankii.",
                    "2943610557711"
                ),
                HerregaMaallaqaa(
                    "💳 Mastercard",
                    "4938755408212502",
                    "Lakkoofsa kaardii Mastercard deeggarsa Halaal Media.",
                    "4938755408212502"
                ),
                HerregaMaallaqaa(
                    "📱 M-Pesa",
                    "+251716690005",
                    "Karaa M-Pesa deeggarsa erguuf.",
                    "+251716690005",
                    bilbilaBanuuf = "+251716690005"
                ),
                HerregaMaallaqaa(
                    "📱 Telebirr",
                    "+251910707805",
                    "Karaa Telebirr deeggarsa erguuf.",
                    "+251910707805",
                    bilbilaBanuuf = "+251910707805"
                )
            )
        }
    }
}
