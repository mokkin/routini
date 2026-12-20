package de.routini.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

/** Zeichnet einen Haken; [progress] 0..1 zeichnet ihn schrittweise (für die Animation). */
internal fun DrawScope.drawCheckMark(color: Color, strokeWidth: Float, progress: Float = 1f) {
    val full = Path().apply {
        moveTo(size.width * 0.24f, size.height * 0.53f)
        lineTo(size.width * 0.42f, size.height * 0.71f)
        lineTo(size.width * 0.77f, size.height * 0.33f)
    }
    val path = if (progress >= 1f) {
        full
    } else {
        val measure = PathMeasure().apply { setPath(full, false) }
        Path().also { measure.getSegment(0f, measure.length * progress.coerceIn(0f, 1f), it, true) }
    }
    drawPath(path, color, style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
}
