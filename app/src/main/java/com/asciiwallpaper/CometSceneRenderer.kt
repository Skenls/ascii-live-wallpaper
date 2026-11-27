package com.asciiwallpaper

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import kotlin.random.Random

class CometSceneRenderer {
    private companion object {
        const val COMET_COUNT = 18
    }

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
    }
    private val comets = Random(19).let { random ->
        Array(COMET_COUNT) { index ->
            Comet(
                lane = (index + 0.5f) / COMET_COUNT,
                phase = random.nextFloat(),
                speed = 0.14f + random.nextFloat() * 0.16f,
                size = 0.8f + random.nextFloat() * 0.4f
            )
        }
    }

    fun draw(canvas: Canvas, width: Int, height: Int, columns: Int, timeSeconds: Double) {
        val cell = width.toFloat() / columns
        val shortSide = minOf(width, height)
        for (comet in comets) {
            val radius = cell * 1.45f * comet.size
            val tail = maxOf(cell * 5f, shortSide * 0.085f) * comet.size
            // Parallel tracks with x - y held constant preserve the diagonal
            // and keep the tail aligned with the motion on any surface.
            val offset = (width + height) * comet.lane - height
            val start = maxOf(0f, -offset) - radius
            val end = minOf(height.toFloat(), width - offset) + tail + radius
            val distance = end - start
            val travel = timeSeconds * (shortSide * comet.speed) + comet.phase * distance
            val y = start + (travel % distance).toFloat()
            val x = y + offset

            paint.alpha = 160
            paint.strokeWidth = cell * comet.size
            canvas.drawLine(x - tail, y - tail, x, y, paint)
            paint.alpha = 255
            canvas.drawCircle(x, y, radius, paint)
        }
    }

    private data class Comet(val lane: Float, val phase: Float, val speed: Float, val size: Float)
}
