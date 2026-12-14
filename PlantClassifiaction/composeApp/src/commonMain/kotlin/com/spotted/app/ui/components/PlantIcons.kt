package com.spotted.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.spotted.app.data.PlantType
import com.spotted.app.theme.SpottedColors

// ---------- Drawing helpers ----------

/** Draws a pointed leaf from [base] to [tip]. [bulge] is the half-width as a fraction of leaf length. */
private fun DrawScope.drawLeaf(base: Offset, tip: Offset, bulge: Float, color: Color) {
    val d = tip - base
    val len = d.getDistance()
    val n = Offset(-d.y / len, d.x / len) * (len * bulge)
    val path = Path().apply {
        moveTo(base.x, base.y)
        cubicTo(
            base.x + d.x * 0.15f + n.x * 1.3f, base.y + d.y * 0.15f + n.y * 1.3f,
            base.x + d.x * 0.75f + n.x, base.y + d.y * 0.75f + n.y,
            tip.x, tip.y,
        )
        cubicTo(
            base.x + d.x * 0.75f - n.x, base.y + d.y * 0.75f - n.y,
            base.x + d.x * 0.15f - n.x * 1.3f, base.y + d.y * 0.15f - n.y * 1.3f,
            base.x, base.y,
        )
        close()
    }
    drawPath(path, color)
}

private fun DrawScope.p(x: Float, y: Float) = Offset(size.width * x, size.height * y)

// ---------- Brand logo ----------

/** Leaf-with-spots mark, drawn on a transparent background. */
@Composable
fun LeafMark(modifier: Modifier = Modifier, leaf: Color = SpottedColors.PrimaryDeep, spot: Color = Color.White) {
    Canvas(modifier) {
        drawLeaf(p(0.16f, 0.86f), p(0.86f, 0.14f), 0.24f, leaf)
        // midrib
        drawLine(spot.copy(alpha = 0.75f), p(0.2f, 0.82f), p(0.7f, 0.32f), strokeWidth = size.minDimension * 0.03f, cap = StrokeCap.Round)
        // spots
        drawCircle(spot, size.minDimension * 0.06f, p(0.5f, 0.62f))
        drawCircle(spot, size.minDimension * 0.045f, p(0.38f, 0.45f))
        drawCircle(spot, size.minDimension * 0.05f, p(0.62f, 0.5f))
        drawCircle(spot, size.minDimension * 0.035f, p(0.68f, 0.28f))
    }
}

/** App logo: leaf mark on a rounded gradient tile. */
@Composable
fun SpottedLogo(size: Dp = 56.dp, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(size)
            .background(
                Brush.linearGradient(listOf(SpottedColors.Primary, SpottedColors.PrimaryDeep)),
                RoundedCornerShape(size * 0.3f),
            ),
        contentAlignment = Alignment.Center,
    ) {
        LeafMark(Modifier.size(size * 0.66f), leaf = Color.White, spot = SpottedColors.PrimaryDeep)
    }
}

// ---------- Plant illustrations ----------

@Composable
fun AloeIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val base = p(0.5f, 0.8f)
        val dark = SpottedColors.PrimaryDeep
        val mid = SpottedColors.Primary
        // back leaves, then front leaves
        listOf(-62f to 0.5f, 62f to 0.5f, -32f to 0.72f, 32f to 0.72f).forEach { (deg, length) ->
            val rad = deg * kotlin.math.PI.toFloat() / 180f
            val tip = Offset(base.x + kotlin.math.sin(rad) * size.height * length, base.y - kotlin.math.cos(rad) * size.height * length)
            drawLeaf(base, tip, 0.17f, mid)
        }
        drawLeaf(base, p(0.5f, 0.1f), 0.16f, dark)
        // little teeth/spots
        listOf(0.5f to 0.4f, 0.48f to 0.55f, 0.52f to 0.28f).forEach { (x, y) ->
            drawCircle(Color.White.copy(alpha = 0.7f), size.minDimension * 0.02f, p(x, y))
        }
        drawPot()
    }
}

@Composable
fun SnakePlantIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val base = p(0.5f, 0.8f)
        val dark = SpottedColors.PrimaryDeep
        val mid = SpottedColors.Primary
        drawLeaf(base, p(0.3f, 0.16f), 0.09f, mid)
        drawLeaf(base, p(0.7f, 0.2f), 0.09f, mid)
        drawLeaf(base, p(0.5f, 0.06f), 0.1f, dark)
        // banding on the centre leaf
        listOf(0.22f, 0.34f, 0.46f, 0.58f).forEach { y ->
            drawLine(Color.White.copy(alpha = 0.55f), p(0.47f, y + 0.02f), p(0.53f, y), strokeWidth = size.minDimension * 0.018f, cap = StrokeCap.Round)
        }
        drawPot()
    }
}

@Composable
fun MonsteraIllustration(modifier: Modifier = Modifier, cut: Color = SpottedColors.Surface) {
    Canvas(modifier) {
        val leaf = Path().apply {
            moveTo(size.width * 0.5f, size.height * 0.34f)
            cubicTo(p(0.36f, 0.12f).x, p(0.36f, 0.12f).y, p(0.04f, 0.2f).x, p(0.04f, 0.2f).y, p(0.08f, 0.55f).x, p(0.08f, 0.55f).y)
            cubicTo(p(0.12f, 0.78f).x, p(0.12f, 0.78f).y, p(0.36f, 0.88f).x, p(0.36f, 0.88f).y, p(0.5f, 0.95f).x, p(0.5f, 0.95f).y)
            cubicTo(p(0.64f, 0.88f).x, p(0.64f, 0.88f).y, p(0.88f, 0.78f).x, p(0.88f, 0.78f).y, p(0.92f, 0.55f).x, p(0.92f, 0.55f).y)
            cubicTo(p(0.96f, 0.2f).x, p(0.96f, 0.2f).y, p(0.64f, 0.12f).x, p(0.64f, 0.12f).y, p(0.5f, 0.34f).x, p(0.5f, 0.34f).y)
            close()
        }
        drawPath(leaf, SpottedColors.PrimaryDeep)
        val sw = size.minDimension * 0.035f
        // midrib & veins
        drawLine(SpottedColors.PrimarySoft, p(0.5f, 0.4f), p(0.5f, 0.9f), sw * 0.6f, StrokeCap.Round)
        // characteristic slits
        listOf(
            p(0.08f, 0.5f) to p(0.3f, 0.55f),
            p(0.14f, 0.72f) to p(0.32f, 0.68f),
            p(0.92f, 0.5f) to p(0.7f, 0.55f),
            p(0.86f, 0.72f) to p(0.68f, 0.68f),
        ).forEach { (a, b) -> drawLine(cut, a, b, sw, StrokeCap.Round) }
        drawCircle(cut, size.minDimension * 0.035f, p(0.32f, 0.38f))
        drawCircle(cut, size.minDimension * 0.035f, p(0.68f, 0.38f))
        // stem
        drawLine(SpottedColors.PrimaryDeep, p(0.5f, 0.34f), p(0.56f, 0.05f), sw, StrokeCap.Round)
    }
}

private fun DrawScope.drawPot() {
    val pot = Path().apply {
        moveTo(size.width * 0.3f, size.height * 0.78f)
        lineTo(size.width * 0.7f, size.height * 0.78f)
        lineTo(size.width * 0.65f, size.height * 0.96f)
        lineTo(size.width * 0.35f, size.height * 0.96f)
        close()
    }
    drawPath(pot, Color(0xFFE6C9A8))
    drawRoundRect(
        Color(0xFFD9B38A),
        topLeft = p(0.27f, 0.76f),
        size = Size(size.width * 0.46f, size.height * 0.05f),
        cornerRadius = CornerRadius(size.height * 0.02f),
    )
}

@Composable
fun PlantIllustration(type: PlantType, modifier: Modifier = Modifier, cut: Color = SpottedColors.Surface) {
    when (type) {
        PlantType.Aloe -> AloeIllustration(modifier)
        PlantType.Snake -> SnakePlantIllustration(modifier)
        PlantType.Monkey -> MonsteraIllustration(modifier, cut)
    }
}

// ---------- UI glyphs ----------

@Composable
fun HomeGlyph(color: Color, modifier: Modifier = Modifier) = Canvas(modifier) {
    val sw = size.minDimension * 0.09f
    val roof = Path().apply {
        moveTo(size.width * 0.12f, size.height * 0.48f)
        lineTo(size.width * 0.5f, size.height * 0.14f)
        lineTo(size.width * 0.88f, size.height * 0.48f)
    }
    val body = Path().apply {
        moveTo(size.width * 0.22f, size.height * 0.42f)
        lineTo(size.width * 0.22f, size.height * 0.86f)
        lineTo(size.width * 0.78f, size.height * 0.86f)
        lineTo(size.width * 0.78f, size.height * 0.42f)
    }
    drawPath(roof, color, style = Stroke(sw, cap = StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
    drawPath(body, color, style = Stroke(sw, cap = StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
}

@Composable
fun ScanGlyph(color: Color, modifier: Modifier = Modifier) = Canvas(modifier) {
    val sw = size.minDimension * 0.09f
    val a = 0.14f; val b = 0.86f; val c = 0.34f
    fun corner(x: Float, y: Float, dx: Float, dy: Float) {
        drawLine(color, p(x, y), p(x + dx, y), sw, StrokeCap.Round)
        drawLine(color, p(x, y), p(x, y + dy), sw, StrokeCap.Round)
    }
    corner(a, a, c - a, c - a); corner(b, a, -(c - a), c - a)
    corner(a, b, c - a, -(c - a)); corner(b, b, -(c - a), -(c - a))
    drawCircle(color, size.minDimension * 0.13f, p(0.5f, 0.5f))
}

@Composable
fun PlantsGlyph(color: Color, modifier: Modifier = Modifier) = Canvas(modifier) {
    val sw = size.minDimension * 0.08f
    drawLine(color, p(0.5f, 0.9f), p(0.5f, 0.46f), sw, StrokeCap.Round)
    drawLeaf(p(0.5f, 0.6f), p(0.16f, 0.2f), 0.2f, color)
    drawLeaf(p(0.5f, 0.5f), p(0.86f, 0.14f), 0.2f, color)
}

@Composable
fun CameraGlyph(color: Color, modifier: Modifier = Modifier, lens: Color = Color.Transparent) = Canvas(modifier) {
    drawRoundRect(color, p(0.08f, 0.26f), Size(size.width * 0.84f, size.height * 0.6f), CornerRadius(size.minDimension * 0.14f))
    drawRoundRect(color, p(0.33f, 0.14f), Size(size.width * 0.34f, size.height * 0.2f), CornerRadius(size.minDimension * 0.06f))
    drawCircle(lens, size.minDimension * 0.21f, p(0.5f, 0.56f))
    drawCircle(color, size.minDimension * 0.12f, p(0.5f, 0.56f))
}

@Composable
fun ChevronGlyph(color: Color, modifier: Modifier = Modifier, direction: ChevronDirection = ChevronDirection.Right) =
    Canvas(modifier) {
        val sw = size.minDimension * 0.1f
        val path = Path().apply {
            when (direction) {
                ChevronDirection.Right -> { moveTo(size.width * 0.35f, size.height * 0.2f); lineTo(size.width * 0.65f, size.height * 0.5f); lineTo(size.width * 0.35f, size.height * 0.8f) }
                ChevronDirection.Left -> { moveTo(size.width * 0.65f, size.height * 0.2f); lineTo(size.width * 0.35f, size.height * 0.5f); lineTo(size.width * 0.65f, size.height * 0.8f) }
                ChevronDirection.Down -> { moveTo(size.width * 0.2f, size.height * 0.35f); lineTo(size.width * 0.5f, size.height * 0.65f); lineTo(size.width * 0.8f, size.height * 0.35f) }
            }
        }
        drawPath(path, color, style = Stroke(sw, cap = StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
    }

enum class ChevronDirection { Right, Left, Down }
