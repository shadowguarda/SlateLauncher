package com.slate.launcher.core.ui.icons

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.slate.launcher.core.model.IconShape
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sign

object IconShapeHelper {

    /** Smooth squircle (superellipse n = 3.6) for premium optical curvature. */
    val SquircleShape: Shape = GenericShape { size, _ ->
        val cx = size.width / 2f
        val cy = size.height / 2f
        val rx = cx
        val ry = cy
        val n = 3.6f
        val steps = 72
        for (i in 0..steps) {
            val theta = (2.0 * Math.PI * i) / steps
            val cosT = kotlin.math.cos(theta).toFloat()
            val sinT = kotlin.math.sin(theta).toFloat()
            val x = cx + rx * abs(cosT).pow(2f / n) * sign(cosT)
            val y = cy + ry * abs(sinT).pow(2f / n) * sign(sinT)
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }

    val TeardropShape: Shape = RoundedCornerShape(
        topStartPercent = 50,
        topEndPercent = 50,
        bottomStartPercent = 50,
        bottomEndPercent = 14,
    )

    val RoundedSquareShape: Shape = RoundedCornerShape(26)

    fun toComposeShape(shape: IconShape): Shape = when (shape) {
        IconShape.SQUIRCLE -> SquircleShape
        IconShape.CIRCLE -> CircleShape
        IconShape.TEARDROP -> TeardropShape
        IconShape.ROUNDED_SQUARE -> RoundedSquareShape
        IconShape.SYSTEM_DEFAULT -> RoundedCornerShape(12.dp)
    }
}
