package com.cat.client

import android.content.res.ColorStateList
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import com.google.android.material.button.MaterialButton

/** Drive-mock chrome: 26px cards, cyan gradient pills, icon rows. Look only. */

internal fun MainActivity.mockCard(): LinearLayout = LinearLayout(this).apply {
    orientation = LinearLayout.VERTICAL
    layoutDirection = View.LAYOUT_DIRECTION_LOCALE
    background = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = dp(26).toFloat()
        setColor(palette.surfaceElevated1)
        setStroke(dp(1), palette.outline)
    }
    setPadding(dp(16), dp(14), dp(16), dp(14))
}

internal fun MainActivity.mockGradientButton(label: String, onClick: () -> Unit): MaterialButton =
    MaterialButton(this).apply {
        text = label
        isAllCaps = false
        textSize = 15f
        typeface = CatClientBodyBoldTypeface
        minHeight = dp(50)
        minimumHeight = dp(50)
        insetTop = 0
        insetBottom = 0
        cornerRadius = dp(99)
        strokeWidth = 0
        elevation = 0f
        stateListAnimator = null
        backgroundTintList = null
        background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(0xFF7DD3FC.toInt(), 0xFF38BDF8.toInt(), 0xFF2563EB.toInt()),
        ).apply { cornerRadius = dp(99).toFloat() }
        setTextColor(0xFF04121F.toInt())
        setOnClickListener { onClick() }
    }

internal fun MainActivity.mockRow(
    title: String,
    subtitle: String,
    accent: Int = TEAL,
    onClick: () -> Unit,
): LinearLayout = LinearLayout(this).apply {
    orientation = LinearLayout.HORIZONTAL
    layoutDirection = View.LAYOUT_DIRECTION_LOCALE
    gravity = Gravity.CENTER_VERTICAL
    setPadding(dp(8), dp(11), dp(8), dp(11))
    isClickable = true
    isFocusable = true
    background = RippleDrawable(
        ColorStateList.valueOf(withAlpha(accent, 40)),
        null,
        GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(18).toFloat()
            setColor(android.graphics.Color.WHITE)
        },
    )
    setOnClickListener { onClick() }
    addView(
        TextView(this@mockRow).apply {
            text = title.take(1)
            gravity = Gravity.CENTER
            textSize = 16f
            typeface = CatClientBodyBoldTypeface
            setTextColor(accent)
            includeFontPadding = false
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(15).toFloat()
                setColor(withAlpha(accent, 28))
                setStroke(dp(1), withAlpha(accent, 55))
            }
        },
        LinearLayout.LayoutParams(dp(44), dp(44)),
    )
    addView(
        LinearLayout(this@mockRow).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_LOCALE
            addView(TextView(this@mockRow).apply {
                text = title
                textSize = 14.5f
                typeface = CatClientBodyBoldTypeface
                setTextColor(TEXT_PRIMARY)
                includeFontPadding = false
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            })
            addView(TextView(this@mockRow).apply {
                text = subtitle
                textSize = 12.5f
                typeface = CatClientBodyTypeface
                setTextColor(TEXT_SECONDARY)
                includeFontPadding = false
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            })
        },
        LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = dp(12) },
    )
    addView(TextView(this@mockRow).apply {
        text = "‹"
        textSize = 20f
        setTextColor(TEXT_SECONDARY)
        includeFontPadding = false
    })
}

internal fun MainActivity.mockPageTitle(text: String): TextView = TextView(this).apply {
    this.text = text
    textSize = 28f
    typeface = CatClientDisplayTypeface
    setTextColor(TEXT_PRIMARY)
    includeFontPadding = false
    layoutDirection = View.LAYOUT_DIRECTION_LOCALE
}

internal fun MainActivity.mockTile(label: String, valueView: TextView, accent: Int): LinearLayout =
    LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        layoutDirection = View.LAYOUT_DIRECTION_LOCALE
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(14), dp(14), dp(14), dp(14))
        background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(22).toFloat()
            setColor(palette.surfaceElevated1)
            setStroke(dp(1), palette.outline)
        }
        addView(
            LinearLayout(this@mockTile).apply {
                orientation = LinearLayout.VERTICAL
                layoutDirection = View.LAYOUT_DIRECTION_LOCALE
                addView(TextView(this@mockTile).apply {
                    text = label
                    textSize = 12f
                    typeface = CatClientBodyTypeface
                    setTextColor(TEXT_SECONDARY)
                    includeFontPadding = false
                })
                addView(valueView, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(4) })
            },
            LinearLayout.LayoutParams(0, -2, 1f),
        )
        addView(
            TextView(this@mockTile).apply {
                text = "↑"
                gravity = Gravity.CENTER
                setTextColor(accent)
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(withAlpha(accent, 36))
                    setStroke(dp(1), withAlpha(accent, 80))
                }
            },
            LinearLayout.LayoutParams(dp(36), dp(36)),
        )
    }
