package com.macc.loveyou.ui.features.heart

import android.content.Context
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import androidx.core.graphics.toColorInt

class HeartMain @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val heartPath = Path()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = RadialGradient(
            0f, 0f, 300f,
            intArrayOf(
                "#ff88aa".toColorInt(),
                "#ff2060".toColorInt(),
                "#8b0030".toColorInt()
            ),
            floatArrayOf(0f, 0.4f, 1f),
            Shader.TileMode.CLAMP
        )
    }

    private val highlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = RadialGradient(
            0f, 0f, 150f,
            intArrayOf(Color.argb(140, 255, 255, 255), Color.TRANSPARENT),
            floatArrayOf(0f, 1f),
            Shader.TileMode.CLAMP
        )
    }

    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#ff2060")
        maskFilter = BlurMaskFilter(40f, BlurMaskFilter.Blur.NORMAL)
        alpha = 160
    }

    var scaleAnim: Float = 1f
        set(value) { field = value; invalidate() }

    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
        super.onSizeChanged(w, h, ow, oh)
        buildHeartPath(w.toFloat(), h.toFloat())

        val cx = w / 2f
        val cy = h * 0.4f
        paint.shader = RadialGradient(
            cx, cy, h * 0.65f,
            intArrayOf(Color.parseColor("#ff88aa"), Color.parseColor("#ff2060"), Color.parseColor("#8b0030")),
            floatArrayOf(0f, 0.45f, 1f),
            Shader.TileMode.CLAMP
        )
        highlightPaint.shader = RadialGradient(
            cx - w * 0.12f, cy - h * 0.15f, h * 0.28f,
            intArrayOf(Color.argb(140, 255, 255, 255), Color.TRANSPARENT),
            floatArrayOf(0f, 1f),
            Shader.TileMode.CLAMP
        )
    }

    private fun buildHeartPath(w: Float, h: Float) {
        heartPath.reset()
        val cx = w / 2f
        val scale = minOf(w, h) * 0.45f

        heartPath.moveTo(cx, h * 0.85f)
        heartPath.cubicTo(cx - scale * 0.8f, h * 0.6f,
            cx - scale,        h * 0.25f,
            cx - scale * 0.5f, h * 0.15f)
        heartPath.cubicTo(cx - scale * 0.1f, h * 0.05f,
            cx,                h * 0.18f,
            cx,                h * 0.28f)
        heartPath.cubicTo(cx,                h * 0.18f,
            cx + scale * 0.1f, h * 0.05f,
            cx + scale * 0.5f, h * 0.15f)
        heartPath.cubicTo(cx + scale,        h * 0.25f,
            cx + scale * 0.8f, h * 0.6f,
            cx,                h * 0.85f)
        heartPath.close()
    }

    override fun onDraw(canvas: Canvas) {
        val cx = width / 2f
        val cy = height / 2f

        canvas.save()
        canvas.scale(scaleAnim, scaleAnim, cx, cy)

        canvas.drawPath(heartPath, glowPaint)
        canvas.drawPath(heartPath, paint)
        canvas.drawPath(heartPath, highlightPaint)

        canvas.restore()
    }
}
