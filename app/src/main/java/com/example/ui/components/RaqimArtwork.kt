package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

// Palette tokens tailored to match the exact attached reference screenshots
val RefDeepVoid = Color(0xFF06101B)
val RefOceanMid = Color(0xFF0B1F2E)
val RefOceanTeal = Color(0xFF123446)
val RefCyanGlow = Color(0xFF7AD7EA)
val RefCyanSoft = Color(0xFF4FBED6)
val RefGold = Color(0xFFE7C05D)
val RefGoldSoft = Color(0xFFF3D785)
val RefGlassTop = Color(0x9E243B4D)
val RefGlassBottom = Color(0xB8142430)
val RefGlassBorder = Color(0x6E8AA7BA)
val RefEmerald = Color(0xFF34D399)
val RefCoral = Color(0xFFF87171)

/**
 * Exact ambient dark-ocean glassmorphism backdrop matching the attached Splash & Home references.
 * Includes soft teal radial nebula, subtle warm amber dust glows, and delicate bokeh sparkles.
 */
@Composable
fun RaqimNebulaBackdrop(
    modifier: Modifier = Modifier,
    showSparkles: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(RefDeepVoid)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Base vertical dark-ocean gradient
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF050E17),
                        Color(0xFF091B29),
                        Color(0xFF0C2232),
                        Color(0xFF071622)
                    )
                )
            )

            // Soft cyan-teal nebula halo upper-right / center
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x421E5A75), Color(0x18134055), Color.Transparent),
                    center = Offset(w * 0.72f, h * 0.14f),
                    radius = w * 0.92f
                ),
                center = Offset(w * 0.72f, h * 0.14f),
                radius = w * 0.92f
            )

            // Center emblem soft teal aura
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x3620647F), Color.Transparent),
                    center = Offset(w * 0.50f, h * 0.34f),
                    radius = w * 0.78f
                ),
                center = Offset(w * 0.50f, h * 0.34f),
                radius = w * 0.78f
            )

            // Lower-left teal atmospheric wash
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x3A19566B), Color.Transparent),
                    center = Offset(w * 0.14f, h * 0.84f),
                    radius = w * 0.72f
                ),
                center = Offset(w * 0.14f, h * 0.84f),
                radius = w * 0.72f
            )

            // Subtle warm amber/gold mist right-lower edge (seen in Home screenshot)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x28A67D33), Color.Transparent),
                    center = Offset(w * 0.88f, h * 0.74f),
                    radius = w * 0.58f
                ),
                center = Offset(w * 0.88f, h * 0.74f),
                radius = w * 0.58f
            )

            if (showSparkles) {
                // Soft ambient bokeh dots
                val dots = listOf(
                    Triple(0.16f, 0.08f, 3.2f) to Color(0x667AD7EA),
                    Triple(0.79f, 0.15f, 3.6f) to Color(0x554DD2C8),
                    Triple(0.92f, 0.91f, 3.4f) to Color(0x554DD2C8),
                    Triple(0.09f, 0.89f, 2.8f) to Color(0x55E7C05D),
                    Triple(0.24f, 0.17f, 2.1f) to Color(0x55F3D785),
                    Triple(0.68f, 0.79f, 2.4f) to Color(0x447AD7EA),
                    Triple(0.13f, 0.42f, 2.0f) to Color(0x33E7C05D),
                    Triple(0.87f, 0.48f, 2.0f) to Color(0x337AD7EA)
                )
                dots.forEach { (pos, clr) ->
                    drawCircle(
                        color = clr,
                        radius = pos.third * density,
                        center = Offset(w * pos.first, h * pos.second)
                    )
                }

                // Delicate 4-point cyan sparkle star on right-upper area like Home reference
                drawFourPointStar(
                    center = Offset(w * 0.14f, h * 0.145f),
                    outerR = 9.dp.toPx(),
                    innerR = 2.6.dp.toPx(),
                    color = Color(0xAA7AD7EA)
                )
                // Small diamond outline top-right
                drawDiamond(
                    center = Offset(w * 0.24f, h * 0.16f),
                    r = 4.5.dp.toPx(),
                    color = Color(0x5594B3C8),
                    stroke = 1.dp.toPx()
                )
            }
        }
        content()
    }
}

private fun DrawScope.drawFourPointStar(center: Offset, outerR: Float, innerR: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y - outerR)
        quadraticTo(center.x + innerR * 0.4f, center.y - innerR * 0.4f, center.x + outerR, center.y)
        quadraticTo(center.x + innerR * 0.4f, center.y + innerR * 0.4f, center.x, center.y + outerR)
        quadraticTo(center.x - innerR * 0.4f, center.y + innerR * 0.4f, center.x - outerR, center.y)
        quadraticTo(center.x - innerR * 0.4f, center.y - innerR * 0.4f, center.x, center.y - outerR)
        close()
    }
    drawPath(path, color = color)
}

private fun DrawScope.drawDiamond(center: Offset, r: Float, color: Color, stroke: Float) {
    val path = Path().apply {
        moveTo(center.x, center.y - r)
        lineTo(center.x + r, center.y)
        lineTo(center.x, center.y + r)
        lineTo(center.x - r, center.y)
        close()
    }
    drawPath(path, color = color, style = Stroke(width = stroke))
}

/**
 * Exact Islamic 8-point geometric star emblem enclosing the glowing open book and fountain pen,
 * faithful to the attached Splash Screen reference.
 */
@Composable
fun RaqimStarEmblem(modifier: Modifier = Modifier, size: Dp = 200.dp) {
    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val r = this.size.minDimension / 2f

        // Soft outer glowing halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x5536B3D4), Color(0x1E26728C), Color.Transparent),
                center = Offset(cx, cy),
                radius = r * 1.04f
            ),
            radius = r * 1.04f,
            center = Offset(cx, cy)
        )

        val sqOuter = r * 1.18f
        val sqInner = r * 1.04f
        val halfOuter = sqOuter / 2f
        val halfInner = sqInner / 2f

        // Subtle filled translucent glass 8-point star (2 overlapping squares)
        val starFill = Brush.linearGradient(
            colors = listOf(Color(0x99254259), Color(0xBB0D2132)),
            start = Offset(cx - r * 0.7f, cy - r * 0.7f),
            end = Offset(cx + r * 0.7f, cy + r * 0.7f)
        )
        drawRect(
            brush = starFill,
            topLeft = Offset(cx - halfOuter, cy - halfOuter),
            size = Size(sqOuter, sqOuter)
        )
        rotate(45f, Offset(cx, cy)) {
            drawRect(
                brush = starFill,
                topLeft = Offset(cx - halfOuter, cy - halfOuter),
                size = Size(sqOuter, sqOuter)
            )
        }

        // Outer glowing cyan-silver star stroke
        val cyanStroke = Stroke(width = 2.6.dp.toPx(), join = StrokeJoin.Miter)
        val outerGlow = Stroke(width = 6.dp.toPx(), join = StrokeJoin.Miter)
        drawRect(
            color = Color(0x387AD7EA),
            topLeft = Offset(cx - halfOuter, cy - halfOuter),
            size = Size(sqOuter, sqOuter),
            style = outerGlow
        )
        rotate(45f, Offset(cx, cy)) {
            drawRect(
                color = Color(0x387AD7EA),
                topLeft = Offset(cx - halfOuter, cy - halfOuter),
                size = Size(sqOuter, sqOuter),
                style = outerGlow
            )
        }
        drawRect(
            color = Color(0xCC95CBE0),
            topLeft = Offset(cx - halfOuter, cy - halfOuter),
            size = Size(sqOuter, sqOuter),
            style = cyanStroke
        )
        rotate(45f, Offset(cx, cy)) {
            drawRect(
                color = Color(0xCC95CBE0),
                topLeft = Offset(cx - halfOuter, cy - halfOuter),
                size = Size(sqOuter, sqOuter),
                style = cyanStroke
            )
        }

        // Inner gold & cyan geometric accent square frames
        val goldThin = Stroke(width = 1.6.dp.toPx(), join = StrokeJoin.Miter)
        drawRect(
            color = RefGold.copy(alpha = 0.82f),
            topLeft = Offset(cx - halfInner, cy - halfInner),
            size = Size(sqInner, sqInner),
            style = goldThin
        )
        rotate(45f, Offset(cx, cy)) {
            drawRect(
                color = RefCyanGlow.copy(alpha = 0.65f),
                topLeft = Offset(cx - halfInner, cy - halfInner),
                size = Size(sqInner, sqInner),
                style = Stroke(width = 1.2.dp.toPx())
            )
        }

        // Delicate lattice diamonds in outer star points
        val ptDist = r * 0.65f
        for (i in 0 until 8) {
            val angle = Math.toRadians((i * 45.0))
            val dx = cx + (cos(angle) * ptDist).toFloat()
            val dy = cy + (sin(angle) * ptDist).toFloat()
            drawCircle(
                color = if (i % 2 == 0) RefGold.copy(alpha = 0.72f) else RefCyanGlow.copy(alpha = 0.75f),
                radius = 1.8.dp.toPx(),
                center = Offset(dx, dy)
            )
        }

        // Warm subtle glow behind center book
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x38E7C05D), Color.Transparent),
                center = Offset(cx, cy),
                radius = r * 0.56f
            ),
            radius = r * 0.56f,
            center = Offset(cx, cy)
        )

        // Centered glowing open book + fountain pen
        drawBookAndPen(cx, cy + r * 0.03f, r * 0.90f)
    }
}

/**
 * Standalone glowing open book + diagonal fountain pen logo for the Home Screen header.
 */
@Composable
fun RaqimBookPenLogo(modifier: Modifier = Modifier, size: Dp = 56.dp) {
    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val scale = this.size.minDimension / 2f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x357AD7EA), Color(0x1EE7C05D), Color.Transparent),
                center = Offset(cx, cy),
                radius = scale * 1.1f
            ),
            radius = scale * 1.1f,
            center = Offset(cx, cy)
        )
        drawBookAndPen(cx, cy + scale * 0.06f, scale * 1.38f)
    }
}

private fun DrawScope.drawBookAndPen(cx: Float, cy: Float, s: Float) {
    val thick = (s * 0.055f).coerceAtLeast(1.8.dp.toPx())
    val thin = (s * 0.038f).coerceAtLeast(1.2.dp.toPx())

    // Outer gold book cover path
    val coverL = Path().apply {
        moveTo(cx, cy + s * 0.42f)
        quadraticTo(cx - s * 0.28f, cy + s * 0.30f, cx - s * 0.62f, cy + s * 0.34f)
        lineTo(cx - s * 0.62f, cy - s * 0.28f)
        quadraticTo(cx - s * 0.30f, cy - s * 0.32f, cx, cy - s * 0.16f)
    }
    val coverR = Path().apply {
        moveTo(cx, cy + s * 0.42f)
        quadraticTo(cx + s * 0.28f, cy + s * 0.30f, cx + s * 0.62f, cy + s * 0.34f)
        lineTo(cx + s * 0.62f, cy - s * 0.28f)
        quadraticTo(cx + s * 0.30f, cy - s * 0.32f, cx, cy - s * 0.16f)
    }

    // Soft gold outer glow
    drawPath(coverL, color = RefGold.copy(alpha = 0.28f), style = Stroke(width = thick * 2.4f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(coverR, color = RefGold.copy(alpha = 0.28f), style = Stroke(width = thick * 2.4f, cap = StrokeCap.Round, join = StrokeJoin.Round))

    // Solid glowing gold book covers
    drawPath(coverL, color = RefGoldSoft, style = Stroke(width = thick, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(coverR, color = RefGoldSoft, style = Stroke(width = thick, cap = StrokeCap.Round, join = StrokeJoin.Round))

    // Inner cyan stacked pages
    val pageL1 = Path().apply {
        moveTo(cx - s * 0.04f, cy + s * 0.30f)
        quadraticTo(cx - s * 0.26f, cy + s * 0.19f, cx - s * 0.50f, cy + s * 0.23f)
        lineTo(cx - s * 0.50f, cy - s * 0.34f)
        quadraticTo(cx - s * 0.25f, cy - s * 0.38f, cx - s * 0.02f, cy - s * 0.18f)
    }
    val pageR1 = Path().apply {
        moveTo(cx + s * 0.04f, cy + s * 0.30f)
        quadraticTo(cx + s * 0.26f, cy + s * 0.19f, cx + s * 0.50f, cy + s * 0.23f)
        lineTo(cx + s * 0.50f, cy - s * 0.34f)
        quadraticTo(cx + s * 0.25f, cy - s * 0.38f, cx + s * 0.02f, cy - s * 0.18f)
    }
    drawPath(pageL1, color = Color(0xCC0D2231))
    drawPath(pageR1, color = Color(0xCC0D2231))
    drawPath(pageL1, color = RefCyanGlow, style = Stroke(width = thin, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(pageR1, color = RefCyanGlow, style = Stroke(width = thin, cap = StrokeCap.Round, join = StrokeJoin.Round))

    // Page text shimmer lines
    for (i in 0..2) {
        val dy = -s * 0.16f + i * s * 0.13f
        drawLine(RefGold.copy(alpha = 0.65f), Offset(cx - s * 0.40f, cy + dy), Offset(cx - s * 0.16f, cy + dy + s * 0.04f), strokeWidth = thin * 0.7f, cap = StrokeCap.Round)
        drawLine(RefGold.copy(alpha = 0.55f), Offset(cx + s * 0.16f, cy + dy + s * 0.04f), Offset(cx + s * 0.40f, cy + dy), strokeWidth = thin * 0.7f, cap = StrokeCap.Round)
    }

    // Center spine
    drawLine(RefGoldSoft, Offset(cx, cy - s * 0.16f), Offset(cx, cy + s * 0.42f), strokeWidth = thin, cap = StrokeCap.Round)

    // Diagonal fountain pen resting across the open book
    rotate(degrees = 38f, pivot = Offset(cx + s * 0.02f, cy - s * 0.06f)) {
        // Dark cutout under pen for crisp separation
        val barrelPath = Path().apply {
            moveTo(cx - s * 0.05f, cy + s * 0.02f)
            quadraticTo(cx - s * 0.09f, cy - s * 0.34f, cx, cy - s * 0.66f)
            quadraticTo(cx + s * 0.09f, cy - s * 0.34f, cx + s * 0.05f, cy + s * 0.02f)
            close()
        }
        drawPath(barrelPath, color = Color(0xEE0B2231))
        drawPath(barrelPath, color = RefCyanGlow, style = Stroke(width = thick * 0.9f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        // Pen highlight stripe
        drawLine(Color(0xAAF2FBFF), Offset(cx - s * 0.025f, cy - s * 0.16f), Offset(cx, cy - s * 0.48f), strokeWidth = thin * 0.65f, cap = StrokeCap.Round)

        // Gold collar ring
        drawRoundRect(
            color = RefGoldSoft,
            topLeft = Offset(cx - s * 0.095f, cy + s * 0.01f),
            size = Size(s * 0.19f, s * 0.065f),
            cornerRadius = CornerRadius(s * 0.03f, s * 0.03f)
        )

        // Gold fountain nib
        val nib = Path().apply {
            moveTo(cx - s * 0.09f, cy + s * 0.075f)
            lineTo(cx - s * 0.14f, cy + s * 0.22f)
            lineTo(cx, cy + s * 0.40f)
            lineTo(cx + s * 0.14f, cy + s * 0.22f)
            lineTo(cx + s * 0.09f, cy + s * 0.075f)
            close()
        }
        drawPath(nib, color = Color(0xEE182328))
        drawPath(nib, color = RefGoldSoft, style = Stroke(width = thin * 1.15f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawLine(RefGoldSoft, Offset(cx, cy + s * 0.20f), Offset(cx, cy + s * 0.39f), strokeWidth = thin * 0.85f)
        drawCircle(RefGoldSoft, radius = s * 0.028f, center = Offset(cx, cy + s * 0.18f))
    }
}

/**
 * Dual-tone glowing cyan + gold line-art icons for ALL 15 tools matching the exact Home reference.
 */
@Composable
fun RaqimToolVectorIcon(
    toolId: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val s = this.size.minDimension
        val c = RefCyanGlow
        val g = RefGold
        val sw = (s * 0.042f).coerceAtLeast(1.3.dp.toPx())
        val swBold = sw * 1.25f

        when (toolId) {
            "traditional_exam" -> {
                // Clipboard exam sheet + checkboxes + diagonal gold pencil
                drawRoundRect(c, Offset(w * 0.16f, h * 0.14f), Size(w * 0.56f, h * 0.72f), CornerRadius(s * 0.08f), style = Stroke(sw))
                drawRoundRect(g, Offset(w * 0.32f, h * 0.08f), Size(w * 0.24f, h * 0.10f), CornerRadius(s * 0.04f), style = Stroke(sw))
                for (i in 0..2) {
                    val y = h * (0.31f + i * 0.18f)
                    drawRect(c, Offset(w * 0.24f, y), Size(w * 0.10f, h * 0.09f), style = Stroke(sw * 0.85f))
                    drawLine(c, Offset(w * 0.25f, y + h * 0.04f), Offset(w * 0.29f, y + h * 0.07f), sw * 0.8f, StrokeCap.Round)
                    drawLine(c, Offset(w * 0.29f, y + h * 0.07f), Offset(w * 0.36f, y), sw * 0.8f, StrokeCap.Round)
                    drawLine(c.copy(alpha = 0.75f), Offset(w * 0.40f, y + h * 0.04f), Offset(w * 0.62f, y + h * 0.04f), sw * 0.8f, StrokeCap.Round)
                }
                // Gold diagonal pencil
                rotate(-42f, Offset(w * 0.72f, h * 0.54f)) {
                    drawRoundRect(Color(0xEE112330), Offset(w * 0.66f, h * 0.28f), Size(w * 0.11f, h * 0.44f), CornerRadius(s * 0.02f))
                    drawRoundRect(g, Offset(w * 0.66f, h * 0.28f), Size(w * 0.11f, h * 0.44f), CornerRadius(s * 0.02f), style = Stroke(sw))
                    val tip = Path().apply {
                        moveTo(w * 0.66f, h * 0.72f)
                        lineTo(w * 0.715f, h * 0.84f)
                        lineTo(w * 0.77f, h * 0.72f)
                        close()
                    }
                    drawPath(tip, g, style = Stroke(sw, join = StrokeJoin.Round))
                }
            }
            "mcq_exam" -> {
                // OMR bubble sheet + gold checkmark circle
                drawRoundRect(c, Offset(w * 0.18f, h * 0.10f), Size(w * 0.58f, h * 0.78f), CornerRadius(s * 0.08f), style = Stroke(sw))
                drawRoundRect(c, Offset(w * 0.27f, h * 0.20f), Size(w * 0.40f, h * 0.08f), CornerRadius(s * 0.02f), style = Stroke(sw * 0.8f))
                for (r in 0..3) {
                    val y = h * (0.39f + r * 0.12f)
                    for (col in 0..3) {
                        val x = w * (0.30f + col * 0.115f)
                        val filled = (r == 0 && col == 1) || (r == 1 && col == 3) || (r == 2 && col == 0)
                        if (filled) drawCircle(g, s * 0.036f, Offset(x, y))
                        drawCircle(c, s * 0.036f, Offset(x, y), style = Stroke(sw * 0.75f))
                    }
                }
                drawCircle(Color(0xEE112330), s * 0.17f, Offset(w * 0.70f, h * 0.74f))
                drawCircle(g, s * 0.17f, Offset(w * 0.70f, h * 0.74f), style = Stroke(swBold))
                drawLine(g, Offset(w * 0.62f, h * 0.74f), Offset(w * 0.68f, h * 0.80f), swBold, StrokeCap.Round)
                drawLine(g, Offset(w * 0.68f, h * 0.80f), Offset(w * 0.78f, h * 0.68f), swBold, StrokeCap.Round)
            }
            "equations_geo" -> {
                // Set square triangle ruler (gold) + drafting compass (cyan) + math signs
                val tri = Path().apply {
                    moveTo(w * 0.14f, h * 0.84f)
                    lineTo(w * 0.56f, h * 0.84f)
                    lineTo(w * 0.14f, h * 0.42f)
                    close()
                }
                drawPath(tri, g, style = Stroke(sw, join = StrokeJoin.Round))
                val inner = Path().apply {
                    moveTo(w * 0.22f, h * 0.76f)
                    lineTo(w * 0.40f, h * 0.76f)
                    lineTo(w * 0.22f, h * 0.58f)
                    close()
                }
                drawPath(inner, g.copy(alpha = 0.75f), style = Stroke(sw * 0.8f, join = StrokeJoin.Round))
                // Compass
                drawCircle(c, s * 0.055f, Offset(w * 0.68f, h * 0.20f), style = Stroke(sw))
                drawLine(c, Offset(w * 0.65f, h * 0.26f), Offset(w * 0.50f, h * 0.80f), swBold, StrokeCap.Round)
                drawLine(c, Offset(w * 0.71f, h * 0.26f), Offset(w * 0.84f, h * 0.80f), swBold, StrokeCap.Round)
                drawLine(g, Offset(w * 0.53f, h * 0.56f), Offset(w * 0.81f, h * 0.56f), sw * 0.9f, StrokeCap.Round)
                // Math symbols top-left
                drawLine(c, Offset(w * 0.18f, h * 0.21f), Offset(w * 0.30f, h * 0.21f), sw * 0.85f, StrokeCap.Round)
                drawLine(c, Offset(w * 0.24f, h * 0.15f), Offset(w * 0.24f, h * 0.27f), sw * 0.85f, StrokeCap.Round)
                drawLine(g, Offset(w * 0.35f, h * 0.21f), Offset(w * 0.45f, h * 0.21f), sw * 0.85f, StrokeCap.Round)
                drawLine(c, Offset(w * 0.36f, h * 0.31f), Offset(w * 0.45f, h * 0.40f), sw * 0.8f, StrokeCap.Round)
                drawLine(c, Offset(w * 0.45f, h * 0.31f), Offset(w * 0.36f, h * 0.40f), sw * 0.8f, StrokeCap.Round)
            }
            "daily_plan" -> {
                // Calendar + gold notebook
                drawRoundRect(c, Offset(w * 0.14f, h * 0.20f), Size(w * 0.54f, h * 0.56f), CornerRadius(s * 0.08f), style = Stroke(sw))
                drawLine(c, Offset(w * 0.14f, h * 0.36f), Offset(w * 0.68f, h * 0.36f), sw)
                drawLine(g, Offset(w * 0.28f, h * 0.12f), Offset(w * 0.28f, h * 0.26f), swBold, StrokeCap.Round)
                drawLine(g, Offset(w * 0.54f, h * 0.12f), Offset(w * 0.54f, h * 0.26f), swBold, StrokeCap.Round)
                for (r in 0..1) {
                    for (col in 0..2) {
                        val x = w * (0.24f + col * 0.14f)
                        val y = h * (0.48f + r * 0.14f)
                        drawCircle(if (r == 0 && col == 1) g else c, s * 0.03f, Offset(x, y))
                    }
                }
                // Side gold notebook
                drawRoundRect(Color(0xEE112330), Offset(w * 0.56f, h * 0.36f), Size(w * 0.30f, h * 0.50f), CornerRadius(s * 0.05f))
                drawRoundRect(g, Offset(w * 0.56f, h * 0.36f), Size(w * 0.30f, h * 0.50f), CornerRadius(s * 0.05f), style = Stroke(sw))
                for (i in 0..2) {
                    val y = h * (0.50f + i * 0.12f)
                    drawLine(c, Offset(w * 0.63f, y), Offset(w * 0.79f, y), sw * 0.8f, StrokeCap.Round)
                }
            }
            "term_plan" -> {
                // Full term calendar grid
                drawRoundRect(c, Offset(w * 0.14f, h * 0.20f), Size(w * 0.72f, h * 0.66f), CornerRadius(s * 0.09f), style = Stroke(swBold))
                drawLine(g, Offset(w * 0.14f, h * 0.38f), Offset(w * 0.86f, h * 0.38f), sw)
                drawLine(g, Offset(w * 0.32f, h * 0.12f), Offset(w * 0.32f, h * 0.26f), swBold, StrokeCap.Round)
                drawLine(g, Offset(w * 0.68f, h * 0.12f), Offset(w * 0.68f, h * 0.26f), swBold, StrokeCap.Round)
                for (r in 0..2) {
                    for (col in 0..3) {
                        val x = w * (0.24f + col * 0.15f)
                        val y = h * (0.46f + r * 0.12f)
                        val highlight = (r == 0 && col in 1..2) || (r == 2 && col == 3)
                        drawRoundRect(
                            if (highlight) g else c.copy(alpha = 0.75f),
                            Offset(x, y), Size(w * 0.09f, h * 0.07f), CornerRadius(s * 0.015f)
                        )
                    }
                }
            }
            "monthly_grades" -> {
                // Table grid + rising gold/cyan chart
                drawRoundRect(c, Offset(w * 0.14f, h * 0.16f), Size(w * 0.66f, h * 0.62f), CornerRadius(s * 0.06f), style = Stroke(sw))
                drawLine(c, Offset(w * 0.14f, h * 0.32f), Offset(w * 0.80f, h * 0.32f), sw)
                drawLine(c.copy(alpha = 0.6f), Offset(w * 0.36f, h * 0.32f), Offset(w * 0.36f, h * 0.78f), sw * 0.7f)
                drawLine(c.copy(alpha = 0.6f), Offset(w * 0.58f, h * 0.32f), Offset(w * 0.58f, h * 0.78f), sw * 0.7f)
                drawLine(c.copy(alpha = 0.6f), Offset(w * 0.14f, h * 0.50f), Offset(w * 0.80f, h * 0.50f), sw * 0.7f)
                drawLine(c.copy(alpha = 0.6f), Offset(w * 0.14f, h * 0.64f), Offset(w * 0.80f, h * 0.64f), sw * 0.7f)
                // Rising bar chart overlay bottom-right
                drawRoundRect(Color(0xEE112330), Offset(w * 0.44f, h * 0.44f), Size(w * 0.42f, h * 0.40f), CornerRadius(s * 0.04f))
                drawRect(g, Offset(w * 0.48f, h * 0.68f), Size(w * 0.08f, h * 0.13f))
                drawRect(c, Offset(w * 0.60f, h * 0.58f), Size(w * 0.08f, h * 0.23f))
                drawRect(g, Offset(w * 0.72f, h * 0.48f), Size(w * 0.08f, h * 0.33f))
                val trend = Path().apply {
                    moveTo(w * 0.48f, h * 0.62f)
                    lineTo(w * 0.64f, h * 0.52f)
                    lineTo(w * 0.78f, h * 0.40f)
                }
                drawPath(trend, g, style = Stroke(width = swBold, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            "year_work" -> {
                // Gold stars + evaluation notebook
                drawFivePointStar(Offset(w * 0.30f, h * 0.36f), s * 0.19f, s * 0.085f, g, sw)
                drawFivePointStar(Offset(w * 0.48f, h * 0.24f), s * 0.10f, s * 0.045f, c, sw * 0.85f)
                drawRoundRect(c, Offset(w * 0.50f, h * 0.34f), Size(w * 0.34f, h * 0.50f), CornerRadius(s * 0.06f), style = Stroke(sw))
                for (i in 0..2) {
                    val y = h * (0.48f + i * 0.11f)
                    drawLine(c, Offset(w * 0.57f, y), Offset(w * 0.77f, y), sw * 0.8f, StrokeCap.Round)
                }
                drawRoundRect(g, Offset(w * 0.46f, h * 0.44f), Size(w * 0.07f, h * 0.06f), CornerRadius(s * 0.02f))
                drawRoundRect(g, Offset(w * 0.46f, h * 0.58f), Size(w * 0.07f, h * 0.06f), CornerRadius(s * 0.02f))
                drawRoundRect(g, Offset(w * 0.46f, h * 0.72f), Size(w * 0.07f, h * 0.06f), CornerRadius(s * 0.02f))
            }
            "attendance" -> {
                // Attendance list with checks & X
                drawRoundRect(c, Offset(w * 0.18f, h * 0.12f), Size(w * 0.64f, h * 0.76f), CornerRadius(s * 0.08f), style = Stroke(swBold))
                for (i in 0..2) {
                    val y = h * (0.31f + i * 0.21f)
                    drawCircle(g, s * 0.055f, Offset(w * 0.33f, y - h * 0.02f), style = Stroke(sw * 0.85f))
                    drawLine(c.copy(alpha = 0.7f), Offset(w * 0.43f, y), Offset(w * 0.54f, y), sw * 0.85f, StrokeCap.Round)
                    if (i < 2) {
                        drawLine(RefEmerald, Offset(w * 0.61f, y), Offset(w * 0.66f, y + h * 0.05f), swBold, StrokeCap.Round)
                        drawLine(RefEmerald, Offset(w * 0.66f, y + h * 0.05f), Offset(w * 0.74f, y - h * 0.05f), swBold, StrokeCap.Round)
                    } else {
                        drawLine(RefCoral, Offset(w * 0.62f, y - h * 0.04f), Offset(w * 0.72f, y + h * 0.06f), swBold, StrokeCap.Round)
                        drawLine(RefCoral, Offset(w * 0.72f, y - h * 0.04f), Offset(w * 0.62f, y + h * 0.06f), swBold, StrokeCap.Round)
                    }
                }
            }
            "students_db" -> {
                // Database cylinder + group of students
                drawOval(c, Offset(w * 0.14f, h * 0.12f), Size(w * 0.38f, h * 0.15f), style = Stroke(sw))
                drawLine(c, Offset(w * 0.14f, h * 0.20f), Offset(w * 0.14f, h * 0.60f), sw)
                drawLine(c, Offset(w * 0.52f, h * 0.20f), Offset(w * 0.52f, h * 0.42f), sw)
                drawArc(c, 0f, 180f, false, Offset(w * 0.14f, h * 0.30f), Size(w * 0.38f, h * 0.13f), style = Stroke(sw * 0.85f))
                drawArc(c, 0f, 180f, false, Offset(w * 0.14f, h * 0.48f), Size(w * 0.38f, h * 0.13f), style = Stroke(sw * 0.85f))
                // Small profile badge top-right
                drawRoundRect(g, Offset(w * 0.58f, h * 0.18f), Size(w * 0.28f, h * 0.24f), CornerRadius(s * 0.04f), style = Stroke(sw * 0.85f))
                drawCircle(c, s * 0.04f, Offset(w * 0.66f, h * 0.30f))
                drawLine(g, Offset(w * 0.73f, h * 0.27f), Offset(w * 0.82f, h * 0.27f), sw * 0.7f, StrokeCap.Round)
                drawLine(c, Offset(w * 0.73f, h * 0.34f), Offset(w * 0.82f, h * 0.34f), sw * 0.7f, StrokeCap.Round)
                // Trio of student silhouettes
                for (i in 0..2) {
                    val px = w * (0.46f + i * 0.17f)
                    val headClr = if (i == 1) g else c
                    drawCircle(headClr, s * 0.068f, Offset(px, h * 0.62f), style = Stroke(sw))
                    drawArc(headClr, 180f, 180f, false, Offset(px - s * 0.095f, h * 0.70f), Size(s * 0.19f, s * 0.18f), style = Stroke(sw))
                }
            }
            "results_sheet" -> {
                // Result document + gold rosette medal
                drawRoundRect(c, Offset(w * 0.18f, h * 0.10f), Size(w * 0.58f, h * 0.76f), CornerRadius(s * 0.07f), style = Stroke(sw))
                drawCircle(g, s * 0.07f, Offset(w * 0.32f, h * 0.27f), style = Stroke(sw * 0.9f))
                drawLine(c, Offset(w * 0.44f, h * 0.24f), Offset(w * 0.66f, h * 0.24f), sw * 0.85f, StrokeCap.Round)
                drawLine(c, Offset(w * 0.44f, h * 0.33f), Offset(w * 0.60f, h * 0.33f), sw * 0.85f, StrokeCap.Round)
                for (i in 0..2) {
                    val y = h * (0.49f + i * 0.11f)
                    drawLine(c.copy(alpha = 0.75f), Offset(w * 0.26f, y), Offset(w * 0.64f, y), sw * 0.8f, StrokeCap.Round)
                }
                // Gold rosette seal bottom-right
                drawCircle(Color(0xEE112330), s * 0.15f, Offset(w * 0.72f, h * 0.72f))
                drawCircle(g, s * 0.15f, Offset(w * 0.72f, h * 0.72f), style = Stroke(swBold))
                drawCircle(g, s * 0.08f, Offset(w * 0.72f, h * 0.72f), style = Stroke(sw * 0.8f))
                drawLine(g, Offset(w * 0.66f, h * 0.84f), Offset(w * 0.61f, h * 0.95f), sw, StrokeCap.Round)
                drawLine(g, Offset(w * 0.78f, h * 0.84f), Offset(w * 0.83f, h * 0.95f), sw, StrokeCap.Round)
            }
            "id_cards" -> {
                // Horizontal ID badge with lanyard clip
                drawRoundRect(c, Offset(w * 0.41f, h * 0.10f), Size(w * 0.18f, h * 0.14f), CornerRadius(s * 0.04f), style = Stroke(sw))
                drawRoundRect(c, Offset(w * 0.10f, h * 0.22f), Size(w * 0.80f, h * 0.56f), CornerRadius(s * 0.08f), style = Stroke(swBold))
                // Avatar frame
                drawRoundRect(g, Offset(w * 0.18f, h * 0.34f), Size(w * 0.25f, h * 0.33f), CornerRadius(s * 0.04f), style = Stroke(sw * 0.9f))
                drawCircle(g, s * 0.055f, Offset(w * 0.305f, h * 0.45f), style = Stroke(sw * 0.85f))
                drawArc(g, 180f, 180f, false, Offset(w * 0.22f, h * 0.53f), Size(w * 0.17f, h * 0.13f), style = Stroke(sw * 0.85f))
                // Card text lines
                drawLine(g, Offset(w * 0.52f, h * 0.40f), Offset(w * 0.81f, h * 0.40f), swBold, StrokeCap.Round)
                drawLine(c, Offset(w * 0.52f, h * 0.52f), Offset(w * 0.76f, h * 0.52f), sw * 0.9f, StrokeCap.Round)
                drawLine(c.copy(alpha = 0.7f), Offset(w * 0.52f, h * 0.63f), Offset(w * 0.70f, h * 0.63f), sw * 0.8f, StrokeCap.Round)
            }
            "certificates" -> {
                // Ornate framed diploma with gold seal
                drawRoundRect(c, Offset(w * 0.10f, h * 0.16f), Size(w * 0.80f, h * 0.60f), CornerRadius(s * 0.07f), style = Stroke(swBold))
                drawRoundRect(g.copy(alpha = 0.7f), Offset(w * 0.17f, h * 0.23f), Size(w * 0.66f, h * 0.46f), CornerRadius(s * 0.04f), style = Stroke(sw * 0.8f))
                drawLine(g, Offset(w * 0.32f, h * 0.36f), Offset(w * 0.68f, h * 0.36f), swBold, StrokeCap.Round)
                drawLine(c, Offset(w * 0.26f, h * 0.49f), Offset(w * 0.60f, h * 0.49f), sw * 0.85f, StrokeCap.Round)
                drawCircle(Color(0xEE112330), s * 0.14f, Offset(w * 0.68f, h * 0.64f))
                drawCircle(g, s * 0.14f, Offset(w * 0.68f, h * 0.64f), style = Stroke(swBold))
                drawLine(g, Offset(w * 0.62f, h * 0.76f), Offset(w * 0.57f, h * 0.90f), swBold, StrokeCap.Round)
                drawLine(g, Offset(w * 0.74f, h * 0.76f), Offset(w * 0.79f, h * 0.90f), swBold, StrokeCap.Round)
            }
            "books_research" -> {
                // Thick hardcover book with bookmark ribbon
                drawRoundRect(c, Offset(w * 0.20f, h * 0.10f), Size(w * 0.58f, h * 0.76f), CornerRadius(s * 0.08f), style = Stroke(swBold))
                drawLine(c, Offset(w * 0.31f, h * 0.10f), Offset(w * 0.31f, h * 0.70f), sw)
                drawLine(c, Offset(w * 0.20f, h * 0.70f), Offset(w * 0.78f, h * 0.70f), sw)
                drawRoundRect(g, Offset(w * 0.40f, h * 0.24f), Size(w * 0.28f, h * 0.18f), CornerRadius(s * 0.03f), style = Stroke(sw * 0.9f))
                // Gold bookmark ribbon hanging down
                val rib = Path().apply {
                    moveTo(w * 0.38f, h * 0.70f)
                    lineTo(w * 0.38f, h * 0.90f)
                    lineTo(w * 0.44f, h * 0.84f)
                    lineTo(w * 0.50f, h * 0.90f)
                    lineTo(w * 0.50f, h * 0.70f)
                }
                drawPath(rib, g, style = Stroke(sw, join = StrokeJoin.Round))
            }
            "official_docs" -> {
                // Folded official memo document with gold seal
                val doc = Path().apply {
                    moveTo(w * 0.20f, h * 0.10f)
                    lineTo(w * 0.62f, h * 0.10f)
                    lineTo(w * 0.80f, h * 0.28f)
                    lineTo(w * 0.80f, h * 0.86f)
                    lineTo(w * 0.20f, h * 0.86f)
                    close()
                }
                drawPath(doc, c, style = Stroke(swBold, join = StrokeJoin.Round))
                val fold = Path().apply {
                    moveTo(w * 0.62f, h * 0.10f)
                    lineTo(w * 0.62f, h * 0.28f)
                    lineTo(w * 0.80f, h * 0.28f)
                }
                drawPath(fold, c, style = Stroke(sw))
                drawLine(c, Offset(w * 0.30f, h * 0.34f), Offset(w * 0.54f, h * 0.34f), sw, StrokeCap.Round)
                drawLine(c.copy(alpha = 0.75f), Offset(w * 0.30f, h * 0.47f), Offset(w * 0.70f, h * 0.47f), sw * 0.9f, StrokeCap.Round)
                drawLine(c.copy(alpha = 0.75f), Offset(w * 0.30f, h * 0.59f), Offset(w * 0.62f, h * 0.59f), sw * 0.9f, StrokeCap.Round)
                // Gold seal bottom-right
                drawCircle(g, s * 0.10f, Offset(w * 0.65f, h * 0.72f), style = Stroke(swBold))
                drawLine(g, Offset(w * 0.30f, h * 0.74f), Offset(w * 0.48f, h * 0.74f), sw * 0.85f, StrokeCap.Round)
            }
            else -> {
                // "accounting": Calculator + receipt + gold coin stack
                drawRoundRect(c, Offset(w * 0.14f, h * 0.22f), Size(w * 0.44f, h * 0.62f), CornerRadius(s * 0.07f), style = Stroke(swBold))
                drawRoundRect(c, Offset(w * 0.21f, h * 0.30f), Size(w * 0.30f, h * 0.13f), CornerRadius(s * 0.02f), style = Stroke(sw * 0.85f))
                for (r in 0..2) {
                    for (col in 0..2) {
                        val x = w * (0.24f + col * 0.11f)
                        val y = h * (0.51f + r * 0.11f)
                        drawCircle(if (col == 2 && r == 2) g else c, s * 0.025f, Offset(x, y))
                    }
                }
                // Gold stacked coins right side
                for (i in 0..3) {
                    val cy = h * (0.74f - i * 0.10f)
                    drawOval(Color(0xEE112330), Offset(w * 0.56f, cy), Size(w * 0.32f, h * 0.11f))
                    drawOval(g, Offset(w * 0.56f, cy), Size(w * 0.32f, h * 0.11f), style = Stroke(sw))
                }
                // Mini receipt top-right
                drawRoundRect(c.copy(alpha = 0.8f), Offset(w * 0.46f, h * 0.10f), Size(w * 0.36f, h * 0.26f), CornerRadius(s * 0.03f), style = Stroke(sw * 0.85f))
                drawLine(g, Offset(w * 0.53f, h * 0.20f), Offset(w * 0.74f, h * 0.20f), sw * 0.75f, StrokeCap.Round)
                drawLine(c, Offset(w * 0.53f, h * 0.28f), Offset(w * 0.68f, h * 0.28f), sw * 0.75f, StrokeCap.Round)
            }
        }
    }
}

private fun DrawScope.drawFivePointStar(
    center: Offset,
    outerR: Float,
    innerR: Float,
    color: Color,
    stroke: Float
) {
    val path = Path()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outerR else innerR
        val angle = Math.toRadians((i * 36.0) - 90.0)
        val x = center.x + (cos(angle) * r).toFloat()
        val y = center.y + (sin(angle) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color = color, style = Stroke(width = stroke, join = StrokeJoin.Round))
}
