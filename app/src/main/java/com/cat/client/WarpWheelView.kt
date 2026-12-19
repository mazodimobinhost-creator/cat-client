package com.cat.client

import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import kotlin.math.cos
import kotlin.math.sin

/**
 * Drive-mock Cat Warp dial: five modes on a ring, pointer, centre label.
 * Paint + taps only — connect/test still go through existing Aether actions.
 */
class WarpWheelView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : FrameLayout(context, attrs) {
    data class Slot(val label: String, val mode: AetherMode, val chain: String)

    val slots = listOf(
        Slot("MASQUE", AetherMode.MasqueHttp2, "none"),
        Slot("WG", AetherMode.WireGuard, "none"),
        Slot("Gool", AetherMode.WireGuardOverMasque, "none"),
        Slot("Psiphon", AetherMode.MasquePsiphon, "psiphon"),
        Slot("Tor", AetherMode.MasqueHttp2, "tor"),
    )

    var selectedIndex: Int = 0
        private set
    var onPicked: ((Slot) -> Unit)? = null

    private val density = resources.displayMetrics.density
    private val palette = CatClientDesignTokens.forContext(context)
    private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.2f * density
        color = palette.outline
        pathEffect = DashPathEffect(floatArrayOf(3f * density, 7f * density), 0f)
    }
    private val ringInner = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.2f * density
        color = palette.outline
    }
    private val pointerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f * density
        strokeCap = Paint.Cap.ROUND
        color = palette.teal
    }

    private val nodes = mutableListOf<TextView>()
    private val centerName: TextView
    private val centerSub: TextView

    init {
        setWillNotDraw(false)
        clipChildren = false
        clipToPadding = false
        val center = FrameLayout(context).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(palette.surfaceElevated1)
                setStroke((1 * density).toInt().coerceAtLeast(1), palette.outline)
            }
        }
        centerName = TextView(context).apply {
            text = slots[0].label
            textSize = 15f
            typeface = CatClientBodyBoldTypeface
            setTextColor(palette.textPrimary)
            gravity = Gravity.CENTER
            includeFontPadding = false
            textDirection = View.TEXT_DIRECTION_LTR
        }
        centerSub = TextView(context).apply {
            text = if (resources.configuration.locales[0].language == "fa") "آماده" else "Ready"
            textSize = 11.5f
            typeface = CatClientBodyTypeface
            setTextColor(palette.textSecondary)
            gravity = Gravity.CENTER
            includeFontPadding = false
        }
        val col = android.widget.LinearLayout(context).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            addView(centerName)
            addView(centerSub)
        }
        center.addView(col, LayoutParams(-2, -2, Gravity.CENTER))
        addView(center, LayoutParams(dp(108), dp(108), Gravity.CENTER))

        slots.forEachIndexed { i, slot ->
            val n = TextView(context).apply {
                text = slot.label
                textSize = 10.5f
                typeface = CatClientBodyBoldTypeface
                gravity = Gravity.CENTER
                includeFontPadding = false
                textDirection = View.TEXT_DIRECTION_LTR
                setOnClickListener { pick(i, fromUser = true) }
            }
            nodes.add(n)
            addView(n, LayoutParams(dp(58), dp(58)))
        }
        pick(0, fromUser = false)
    }

    fun pick(index: Int, fromUser: Boolean) {
        selectedIndex = index.coerceIn(0, slots.lastIndex)
        centerName.text = slots[selectedIndex].label
        nodes.forEachIndexed { i, n ->
            val on = i == selectedIndex
            n.setTextColor(if (on) palette.onAccent else palette.textSecondary)
            n.background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                if (on) {
                    setColor(palette.teal)
                } else {
                    setColor(palette.background)
                    setStroke((1 * density).toInt().coerceAtLeast(1), palette.outline)
                }
            }
            n.scaleX = if (on) 1.18f else 1f
            n.scaleY = if (on) 1.18f else 1f
        }
        invalidate()
        if (fromUser) onPicked?.invoke(slots[selectedIndex])
    }

    fun markStatus(text: String) {
        centerSub.text = text
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val size = dp(250)
        super.onMeasure(
            MeasureSpec.makeMeasureSpec(size, MeasureSpec.EXACTLY),
            MeasureSpec.makeMeasureSpec(size, MeasureSpec.EXACTLY),
        )
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)
        val cx = width / 2f
        val cy = height / 2f
        val r = 100f * density
        nodes.forEachIndexed { i, n ->
            val a = Math.toRadians((-90.0 + i * 72.0))
            val x = cx + r * cos(a).toFloat()
            val y = cy + r * sin(a).toFloat()
            n.layout(
                (x - n.measuredWidth / 2f).toInt(),
                (y - n.measuredHeight / 2f).toInt(),
                (x + n.measuredWidth / 2f).toInt(),
                (y + n.measuredHeight / 2f).toInt(),
            )
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        canvas.drawCircle(cx, cy, 100f * density, ring)
        canvas.drawCircle(cx, cy, 70f * density, ringInner)
        val a = Math.toRadians((-90.0 + selectedIndex * 72.0))
        val x2 = cx + 98f * density * cos(a).toFloat()
        val y2 = cy + 98f * density * sin(a).toFloat()
        canvas.drawLine(cx, cy, x2, y2, pointerPaint)
    }

    private fun dp(v: Int): Int = (v * density).toInt()
}
