package com.macc.loveyou.ui.features.confetti.components

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import androidx.core.graphics.toColorInt
import kotlin.math.cos
import kotlin.math.sin
import androidx.core.graphics.withRotation

class ConfettiAtoms @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    data class Particle(
        var x: Float, var y: Float,
        val vx: Float, val vy: Float,
        val color: Int,
        val size: Float,
        val rotation: Float,
        val rotSpeed: Float,
        var alpha: Float = 255f,
        var currentRot: Float = 0f
    )

    private val particles = mutableListOf<Particle>()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val colors = intArrayOf(
        "#ff2060".toColorInt(), "#ff69b4".toColorInt(),
        "#ffffff".toColorInt(), "#ffe4f0".toColorInt(),
        "#ff88aa".toColorInt(), "#c71585".toColorInt()
    )
    private var animating = false

    fun burst() {
        particles.clear()
        val cx = width / 2f
        val cy = height / 2f

        repeat(200) {
            val angle = Math.random() * Math.PI * 2
            val speed = 8f + (Math.random() * 22f).toFloat()
            particles.add(Particle(
                x = cx, y = cy,
                vx = (cos(angle) * speed).toFloat(),
                vy = (sin(angle) * speed).toFloat(),
                color = colors[(Math.random() * colors.size).toInt()],
                size = 8f + (Math.random() * 10f).toFloat(),
                rotation = (Math.random() * 360f).toFloat(),
                rotSpeed = ((Math.random() - 0.5) * 15f).toFloat()
            ))
        }
        animating = true
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        if (!animating) return

        val iter = particles.iterator()
        while (iter.hasNext()) {
            val p = iter.next()
            p.x += p.vx
            p.y += p.vy + 0.6f // gravedad
            p.currentRot += p.rotSpeed
            p.alpha -= 3.5f

            if (p.alpha <= 0) { iter.remove(); continue }

            paint.color = p.color
            paint.alpha = p.alpha.toInt().coerceIn(0, 255)

            canvas.withRotation(p.currentRot, p.x, p.y) {
                drawRect(
                    p.x - p.size / 2, p.y - p.size / 4,
                    p.x + p.size / 2, p.y + p.size / 4, paint
                )
            }
        }

        if (particles.isNotEmpty()) {
            postInvalidateOnAnimation()
        } else {
            animating = false
        }
    }
}