package com.fieldnote

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser

// Original line drawing in a 150 x 116 view box. The awning follows the selected ink.
@Composable
fun Storefront(modifier: Modifier) {
    val ink = MaterialTheme.colorScheme.primary
    val wash = MaterialTheme.colorScheme.primaryContainer
    Canvas(modifier) {
        scale(size.width / 150f, size.height / 116f, Offset.Zero) {
            fun draw(d: String, fill: Color? = null, width: Float = 2f) {
                val path = PathParser().parsePathString(d).toPath()
                if (fill != null) drawPath(path, fill)
                if (width > 0) drawPath(path, ink, style = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            drawCircle(Color(0xFFF5C563), 17f, Offset(114f, 25f))
            draw("M24 103H137 M10 103h7 M39 108h29 M99 108h21 M17 33h10 M22 28v10 M11 44h5 M13.5 41.5v5", width = 1.6f)
            draw("M35 101V22h79v79Z", Paper)
            draw("M32 20h85v8H32Z", wash)
            draw("M57 12h36v13H57Z", Paper)
            draw("M65 18.5h20", width = 3f)
            draw("M35 49h79v12H35Z", wash, 0f)
            draw("M44 64h32v39H44Z M84 64h23v25H84Z", Paper)
            draw("M50 70h20v18H50Z M87 67h17v19H87Z", wash, 0f)
            draw("M54 80l6 -6 M59 83l8 -8 M90 79l7 -7 M96 80l5 -5 M68 94h2 M82 90h27", width = 1.6f)
            draw("M35 33h79l10 14H25Z", Paper)
            for (i in 0..8) {
                val x = 25 + 11 * i
                val top = 35f + i * 79f / 9f
                val color = if (i % 2 == 0) ink else Paper
                draw("M$x 47L$top 33h8.78L${x + 11} 47v4q-5.5 10 -11 0Z", color, 1.6f)
            }
            draw("M25 47h99", width = 1.5f)
            draw("M26 89Q10 84 12 70Q23 72 26 89 M26 89Q19 67 27 61Q34 74 26 89 M26 89Q27 74 39 74Q38 86 26 89", wash)
            draw("M16 88h20l-3 14H19Z", Paper)
            draw("M17 92h18 M124 70h12l6 32h-20l2 -32Z", Paper)
            draw("M127 79h7 M127 84h6 M126 93h9", width = 1.6f)
        }
    }
}
