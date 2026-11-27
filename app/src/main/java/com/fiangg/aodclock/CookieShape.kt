package com.fiangg.aodclock

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * A scalloped "cookie" shape (like the Material 3 Expressive cookie).
 * [amplitude] 0f is a plain circle, about 0.08f gives clear bumps.
 * Animate [amplitude] to morph between circle and cookie.
 */
class CookieShape(
    private val lobes: Int = 9,
    private val amplitude: Float = 0.08f,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val path = Path()
        val cx = size.width / 2f
        val cy = size.height / 2f
        val base = min(cx, cy) / (1f + amplitude)
        val steps = 360
        for (i in 0..steps) {
            val angle = (i.toFloat() / steps) * 2f * PI.toFloat()
            val radius = base * (1f + amplitude * cos(lobes * angle))
            val x = cx + radius * cos(angle)
            val y = cy + radius * sin(angle)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return Outline.Generic(path)
    }
}
