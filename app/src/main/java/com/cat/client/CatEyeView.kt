package com.cat.client

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.SweepGradient
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import android.view.animation.LinearInterpolator
import kotlin.math.hypot
import kotlin.math.min

/**
 * Mock-faithful cat-eye connect control: almond sclera, iris, slit pupil, lids and
 * a connecting sweep. Used by [AppDesign.Cat]. Tap still goes through the usual
 * connect click listener — this view is paint-only.
 */
class CatEyeView(context: Context) : View(context) {
    private val palette = CatClientDesignTokens.forContext(context)
    private val density = resources.displayMetrics.density

    private val eyePath = Path()
    private val lidTop = Path()
    private val lidBot = Path()
    private val tmp = Path()
    private val bounds = RectF()
    private val irisRect = RectF()
    private val matrix = Matrix()

    private val sclera = Paint(Paint.ANTI_ALIAS_FLAG)
    private val irisPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val pupilPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF030304.toInt() }
    private val glintPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
    private val lidPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.2f * density
        strokeCap = Paint.Cap.ROUND
    }
    private val sweepPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private var state: VpnState = VpnState.Stopped
    private var press = 1f
    private var blink = 0f
    private var spin = 0f
    private var lookX = 0f
    private var lookY = 0f
    private var lastBlinkAt = 0L
    private val blinkEveryMs = 4200L

    /** Mock pupil tracking: screen coordinates of the pointer. */
    fun lookAtScreen(rawX: Float, rawY: Float) {
        if (width <= 0 || height <= 0) return
        val loc = IntArray(2)
        getLocationOnScreen(loc)
        val cx = loc[0] + width / 2f
        val cy = loc[1] + height / 2f
        val dx = rawX - cx
        val dy = rawY - cy
        val dd = hypot(dx, dy).coerceAtLeast(1f)
        val m = min(10f * density, dd / 14f)
        lookX = dx / dd * m
        lookY = dy / dd * m * 0.35f
        invalidate()
    }

    private val spinAnim = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 2200L
        repeatCount = ValueAnimator.INFINITE
        interpolator = LinearInterpolator()
        addUpdateListener {
            spin = it.animatedValue as Float
            invalidate()
        }
    }

    fun setVpnState(value: VpnState) {
        if (state == value) return
        state = value
        if (value == VpnState.Starting) {
            if (!spinAnim.isStarted) spinAnim.start()
        } else {
            spinAnim.cancel()
            spin = 0f
        }
        invalidate()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (state == VpnState.Starting && !spinAnim.isStarted) spinAnim.start()
    }

    override fun onDetachedFromWindow() {
        spinAnim.cancel()
        super.onDetachedFromWindow()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                press = 0.96f
                invalidate()
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                press = 1f
                invalidate()
            }
        }
        return super.onTouchEvent(event)
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return
        maybeBlink()
        val live = state == VpnState.Started
        val busy = state == VpnState.Starting
        val accent = palette.teal
        val gold = 0xFFF5B93F.toInt()
        val scleraTop = if (palette.isDark) Color.rgb(42, 48, 62) else Color.rgb(236, 240, 246)
        val scleraBot = if (palette.isDark) Color.rgb(22, 26, 36) else Color.rgb(214, 220, 230)

        // Mock almond: M2 60C40 4 120 -6 166 44C128 108 42 116 2 60Z in a 168×120 box.
        val boxW = 168f
        val boxH = 120f
        val scale = min(w / boxW, h / boxH) * press
        val ox = (w - boxW * scale) / 2f
        val oy = (h - boxH * scale) / 2f
        eyePath.reset()
        eyePath.moveTo(ox + 2f * scale, oy + 60f * scale)
        eyePath.cubicTo(
            ox + 40f * scale, oy + 4f * scale,
            ox + 120f * scale, oy - 6f * scale,
            ox + 166f * scale, oy + 44f * scale,
        )
        eyePath.cubicTo(
            ox + 128f * scale, oy + 108f * scale,
            ox + 42f * scale, oy + 116f * scale,
            ox + 2f * scale, oy + 60f * scale,
        )
        eyePath.close()
        eyePath.computeBounds(bounds, true)

        ringPaint.style = Paint.Style.STROKE
        if (!live && !busy) {
            // Drive mock: warm gold rim + glow while disconnected.
            ringPaint.strokeWidth = 3.2f * density
            ringPaint.color = withAlpha(gold, 70)
            canvas.drawPath(eyePath, ringPaint)
            ringPaint.strokeWidth = 2.2f * density
            ringPaint.color = withAlpha(gold, 210)
            canvas.drawPath(eyePath, ringPaint)
        } else {
            ringPaint.strokeWidth = 2.2f * density
            ringPaint.color = withAlpha(accent, if (live) 200 else 90)
            canvas.drawPath(eyePath, ringPaint)
        }

        canvas.save()
        canvas.clipPath(eyePath)
        sclera.shader = RadialGradient(
            bounds.centerX(), bounds.centerY() - bounds.height() * 0.12f,
            bounds.width() * 0.62f,
            intArrayOf(scleraTop, scleraBot),
            floatArrayOf(0.2f, 1f),
            Shader.TileMode.CLAMP,
        )
        canvas.drawPath(eyePath, sclera)

        val irisR = bounds.height() * 0.36f
        irisRect.set(
            bounds.centerX() - irisR + lookX,
            bounds.centerY() - irisR * 0.92f + lookY,
            bounds.centerX() + irisR + lookX,
            bounds.centerY() + irisR * 1.08f + lookY,
        )
        val irisShader = SweepGradient(
            irisRect.centerX(), irisRect.centerY(),
            intArrayOf(accent, palette.secondary, accent, Color.rgb(8, 16, 28), accent),
            floatArrayOf(0f, 0.28f, 0.55f, 0.78f, 1f),
        )
        if (busy) {
            matrix.reset()
            matrix.postRotate(spin * 360f, irisRect.centerX(), irisRect.centerY())
            irisShader.setLocalMatrix(matrix)
        }
        irisPaint.shader = irisShader
        irisPaint.alpha = if (live || busy) 255 else 170
        canvas.drawOval(irisRect, irisPaint)
        irisPaint.shader = RadialGradient(
            irisRect.centerX(), irisRect.centerY(), irisR,
            intArrayOf(Color.TRANSPARENT, withAlpha(Color.BLACK, 90)),
            floatArrayOf(0.55f, 1f),
            Shader.TileMode.CLAMP,
        )
        canvas.drawOval(irisRect, irisPaint)

        val slit = when {
            live -> 0.28f
            busy -> 0.55f + 0.12f * kotlin.math.sin(spin * Math.PI.toFloat() * 2f)
            else -> 0.72f
        }
        val pw = irisR * slit
        val ph = irisR * 1.55f
        canvas.drawOval(
            irisRect.centerX() - pw,
            irisRect.centerY() - ph * 0.48f,
            irisRect.centerX() + pw,
            irisRect.centerY() + ph * 0.52f,
            pupilPaint,
        )
        glintPaint.alpha = 220
        canvas.drawOval(
            irisRect.centerX() - irisR * 0.28f,
            irisRect.centerY() - irisR * 0.42f,
            irisRect.centerX() - irisR * 0.08f,
            irisRect.centerY() - irisR * 0.18f,
            glintPaint,
        )

        // Lids: closed by [blink], slightly covering when disconnected.
        val cover = when {
            blink > 0f -> blink
            live -> 0.08f
            busy -> 0.16f
            else -> 0.28f
        }
        lidPaint.shader = null
        lidPaint.color = if (palette.isDark) Color.rgb(18, 20, 28) else Color.rgb(232, 236, 242)
        lidTop.reset()
        lidTop.addRect(bounds.left - 4f, bounds.top - 8f, bounds.right + 4f, bounds.top + bounds.height() * (0.18f + 0.42f * cover), Path.Direction.CW)
        lidBot.reset()
        lidBot.addRect(bounds.left - 4f, bounds.bottom - bounds.height() * (0.14f + 0.40f * cover), bounds.right + 4f, bounds.bottom + 8f, Path.Direction.CW)
        canvas.drawPath(lidTop, lidPaint)
        canvas.drawPath(lidBot, lidPaint)
        canvas.restore()

        if (busy) {
            val sweep = SweepGradient(
                bounds.centerX(), bounds.centerY(),
                intArrayOf(Color.TRANSPARENT, withAlpha(accent, 0), withAlpha(accent, 140)),
                floatArrayOf(0f, 0.72f, 1f),
            )
            matrix.reset()
            matrix.postRotate(spin * 360f, bounds.centerX(), bounds.centerY())
            sweep.setLocalMatrix(matrix)
            sweepPaint.shader = sweep
            sweepPaint.style = Paint.Style.STROKE
            sweepPaint.strokeWidth = 3.2f * density
            tmp.reset()
            tmp.addPath(eyePath)
            canvas.drawPath(tmp, sweepPaint)
        }
    }

    private fun maybeBlink() {
        val now = SystemClock.uptimeMillis()
        if (blink > 0f) {
            blink = (blink - 0.18f).coerceAtLeast(0f)
            invalidate()
            return
        }
        if (state == VpnState.Started && now - lastBlinkAt > blinkEveryMs) {
            lastBlinkAt = now
            blink = 1f
            invalidate()
        }
    }

    private fun withAlpha(color: Int, alpha: Int): Int =
        (color and 0x00FFFFFF) or ((alpha.coerceIn(0, 255)) shl 24)
}
