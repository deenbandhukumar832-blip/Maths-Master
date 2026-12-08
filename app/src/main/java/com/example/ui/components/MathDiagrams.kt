package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.data.model.DiagramType
import com.example.data.model.Medium
import com.example.data.model.bi

@Composable
fun MathDiagramCanvas(
    diagramType: DiagramType,
    medium: Medium,
    modifier: Modifier = Modifier
) {
    if (diagramType == DiagramType.NONE) return

    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val grid = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
    val bg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)

    val caption = when (diagramType) {
        DiagramType.RIGHT_TRIANGLE -> bi(medium, "Visual Sketch: Right Triangle / Similarity", "आकृति: समकोण त्रिभुज / समरूपता")
        DiagramType.CIRCLE_TANGENT -> bi(medium, "Visual Sketch: Radius ⊥ Tangent at Contact Point", "आकृति: त्रिज्या ⊥ स्पर्श रेखा")
        DiagramType.COORDINATE_LINE -> bi(medium, "Visual Sketch: Cartesian Plane & Segment", "आकृति: कार्तीय तल व रेखाखंड")
        DiagramType.QUADRATIC_PARABOLA -> bi(medium, "Visual Sketch: Parabola y = ax² + bx + c", "आकृति: परवलय (द्विघात बहुपद)")
        DiagramType.AP_BARS -> bi(medium, "Visual Sketch: Constant Step Growth (AP)", "आकृति: समांतर श्रेढ़ी (समान अंतर)")
        DiagramType.FRUSTUM_CONE -> bi(medium, "Visual Sketch: 3D Solid / Frustum Cross-Section", "आकृति: ठोस / शंकु का छिन्नक")
        DiagramType.PROBABILITY_DICE -> bi(medium, "Visual Sketch: Sample Space Outcomes", "आकृति: प्रतिदर्श समष्टि")
        DiagramType.NUMBER_LINE -> bi(medium, "Visual Sketch: Division Lemma Intervals", "आकृति: संख्या रेखा विभाजन")
        DiagramType.BAR_CHART -> bi(medium, "Visual Sketch: Frequency Distribution", "आकृति: बारंबारता बंटन")
        DiagramType.NONE -> ""
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .padding(12.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp)
                .padding(bottom = 18.dp)
        ) {
            val w = size.width
            val h = size.height
            // Subtle background grid
            val step = 28f
            var x = 0f
            while (x < w) {
                drawLine(grid, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
                x += step
            }
            var y = 0f
            while (y < h) {
                drawLine(grid, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                y += step
            }

            when (diagramType) {
                DiagramType.RIGHT_TRIANGLE -> {
                    val a = Offset(w * 0.25f, h * 0.14f)
                    val b = Offset(w * 0.25f, h * 0.86f)
                    val c = Offset(w * 0.78f, h * 0.86f)
                    val path = Path().apply {
                        moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); close()
                    }
                    drawPath(path, primary.copy(alpha = 0.14f))
                    drawPath(path, primary, style = Stroke(width = 5f, cap = StrokeCap.Round))
                    // Right angle marker
                    val sq = 18f
                    drawLine(tertiary, Offset(b.x, b.y - sq), Offset(b.x + sq, b.y - sq), 3f)
                    drawLine(tertiary, Offset(b.x + sq, b.y - sq), Offset(b.x + sq, b.y), 3f)
                    // Parallel DE segment hint
                    drawLine(
                        secondary,
                        Offset(w * 0.25f, h * 0.50f),
                        Offset(w * 0.515f, h * 0.50f),
                        strokeWidth = 3f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                    )
                    listOf(a, b, c).forEach { drawCircle(primary, 6f, it) }
                }

                DiagramType.CIRCLE_TANGENT -> {
                    val center = Offset(w * 0.36f, h * 0.5f)
                    val r = h * 0.36f
                    val p = Offset(center.x + r * 0.55f, center.y - r * 0.835f)
                    val q = Offset(center.x + r * 0.55f, center.y + r * 0.835f)
                    val t = Offset(w * 0.78f, center.y)
                    drawCircle(primary.copy(alpha = 0.12f), r, center)
                    drawCircle(primary, r, center, style = Stroke(4.5f))
                    drawLine(secondary, center, p, 3.5f)
                    drawLine(secondary, center, q, 3.5f)
                    drawLine(tertiary, p, t, 4.5f)
                    drawLine(tertiary, q, t, 4.5f)
                    drawLine(
                        primary.copy(alpha = 0.6f),
                        center,
                        t,
                        2.5f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
                    )
                    listOf(center, p, q, t).forEach { drawCircle(primary, 5.5f, it) }
                }

                DiagramType.COORDINATE_LINE -> {
                    val ox = w * 0.45f
                    val oy = h * 0.55f
                    drawLine(Color.Gray, Offset(w * 0.08f, oy), Offset(w * 0.92f, oy), 2.5f)
                    drawLine(Color.Gray, Offset(ox, h * 0.06f), Offset(ox, h * 0.94f), 2.5f)
                    val p1 = Offset(w * 0.26f, h * 0.22f)
                    val p2 = Offset(w * 0.74f, h * 0.78f)
                    val pm = Offset(p1.x + (p2.x - p1.x) * 0.4f, p1.y + (p2.y - p1.y) * 0.4f)
                    drawLine(primary, p1, p2, 5f, cap = StrokeCap.Round)
                    drawCircle(primary, 7f, p1)
                    drawCircle(primary, 7f, p2)
                    drawCircle(tertiary, 8f, pm)
                }

                DiagramType.QUADRATIC_PARABOLA -> {
                    val oy = h * 0.62f
                    val ox = w * 0.5f
                    drawLine(Color.Gray, Offset(w * 0.08f, oy), Offset(w * 0.92f, oy), 2.5f)
                    drawLine(Color.Gray, Offset(ox, h * 0.06f), Offset(ox, h * 0.94f), 2.5f)
                    val path = Path()
                    val steps = 40
                    for (i in 0..steps) {
                        val t = -1.5f + 3f * (i.toFloat() / steps)
                        val px = ox + t * (w * 0.22f)
                        val py = h * 0.86f - (t * t) * (h * 0.36f)
                        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                    }
                    drawPath(path, primary, style = Stroke(5f, cap = StrokeCap.Round))
                    // Zeroes markers
                    drawCircle(secondary, 7f, Offset(ox - w * 0.18f, oy))
                    drawCircle(secondary, 7f, Offset(ox + w * 0.18f, oy))
                }

                DiagramType.AP_BARS -> {
                    val count = 7
                    val barW = (w * 0.76f) / count
                    val startX = w * 0.12f
                    for (i in 0 until count) {
                        val frac = 0.2f + i * 0.11f
                        val bh = h * frac
                        drawRoundRect(
                            color = if (i == count - 1) tertiary else primary.copy(alpha = 0.45f + i * 0.08f),
                            topLeft = Offset(startX + i * barW + 4f, h * 0.92f - bh),
                            size = Size(barW - 10f, bh),
                            cornerRadius = CornerRadius(6f, 6f)
                        )
                    }
                }

                DiagramType.FRUSTUM_CONE -> {
                    val topL = Offset(w * 0.32f, h * 0.18f)
                    val topR = Offset(w * 0.68f, h * 0.18f)
                    val botL = Offset(w * 0.40f, h * 0.84f)
                    val botR = Offset(w * 0.60f, h * 0.84f)
                    val trap = Path().apply {
                        moveTo(topL.x, topL.y); lineTo(topR.x, topR.y)
                        lineTo(botR.x, botR.y); lineTo(botL.x, botL.y); close()
                    }
                    drawPath(trap, primary.copy(alpha = 0.16f))
                    drawPath(trap, primary, style = Stroke(4f))
                    drawOval(primary, Offset(topL.x, topL.y - 10f), Size(topR.x - topL.x, 20f), style = Stroke(3.5f))
                    drawOval(secondary, Offset(botL.x, botL.y - 8f), Size(botR.x - botL.x, 16f), style = Stroke(3.5f))
                }

                DiagramType.PROBABILITY_DICE -> {
                    val colors = listOf(tertiary, tertiary, tertiary, primary, primary, primary, primary, primary)
                    val r = 13f
                    val gap = (w * 0.76f) / colors.size
                    colors.forEachIndexed { i, c ->
                        drawCircle(c, r, Offset(w * 0.14f + i * gap, h * 0.5f))
                    }
                }

                DiagramType.NUMBER_LINE -> {
                    val ly = h * 0.52f
                    drawLine(primary, Offset(w * 0.1f, ly), Offset(w * 0.9f, ly), 4f)
                    for (i in 0..5) {
                        val tx = w * 0.14f + i * (w * 0.72f / 5)
                        drawLine(primary, Offset(tx, ly - 10f), Offset(tx, ly + 10f), 3f)
                        if (i < 3) {
                            drawArc(
                                color = secondary,
                                startAngle = 180f,
                                sweepAngle = 180f,
                                useCenter = false,
                                topLeft = Offset(tx, ly - 30f),
                                size = Size(w * 0.72f / 5, 36f),
                                style = Stroke(3f)
                            )
                        }
                    }
                }

                DiagramType.BAR_CHART -> {
                    val heights = listOf(0.35f, 0.62f, 0.88f, 0.54f, 0.28f)
                    val bw = (w * 0.7f) / heights.size
                    heights.forEachIndexed { idx, frac ->
                        val bh = h * frac
                        drawRoundRect(
                            color = if (idx == 2) secondary else primary.copy(alpha = 0.75f),
                            topLeft = Offset(w * 0.15f + idx * bw + 6f, h * 0.9f - bh),
                            size = Size(bw - 12f, bh),
                            cornerRadius = CornerRadius(6f, 6f)
                        )
                    }
                }

                DiagramType.NONE -> Unit
            }
        }
        Text(
            text = caption,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}
