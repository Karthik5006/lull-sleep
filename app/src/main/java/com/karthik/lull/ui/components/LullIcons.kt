package com.karthik.lull.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun MoonIcon(color: Color, size: Dp = 22.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.66f, h * 0.16f)
            cubicTo(w * 0.42f, h * 0.22f, w * 0.28f, h * 0.46f, w * 0.36f, h * 0.68f)
            cubicTo(w * 0.44f, h * 0.88f, w * 0.66f, h * 0.90f, w * 0.82f, h * 0.78f)
            cubicTo(w * 0.62f, h * 0.92f, w * 0.30f, h * 0.84f, w * 0.19f, h * 0.58f)
            cubicTo(w * 0.08f, h * 0.32f, w * 0.28f, h * 0.08f, w * 0.66f, h * 0.16f)
            close()
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = w * 0.07f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun SoundBarsIcon(color: Color, size: Dp = 22.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = w * 0.07f
        val xs = listOf(0.16f, 0.33f, 0.50f, 0.67f, 0.84f)
        val halfHeights = listOf(0.11f, 0.24f, 0.36f, 0.24f, 0.11f)
        xs.forEachIndexed { idx, x ->
            val cy = h * 0.5f
            val dh = h * halfHeights[idx]
            drawLine(
                color = color,
                start = Offset(w * x, cy - dh),
                end = Offset(w * x, cy + dh),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun ClockIcon(color: Color, size: Dp = 22.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = w * 0.07f
        drawCircle(color = color, radius = w * 0.39f, style = Stroke(width = stroke))
        drawLine(
            color = color,
            start = Offset(w * 0.5f, h * 0.29f),
            end = Offset(w * 0.5f, h * 0.51f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(w * 0.5f, h * 0.51f),
            end = Offset(w * 0.65f, h * 0.60f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun DropletIcon(color: Color, size: Dp = 15.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.5f, h * 0.12f)
            cubicTo(w * 0.24f, h * 0.48f, w * 0.18f, h * 0.62f, w * 0.24f, h * 0.74f)
            cubicTo(w * 0.31f, h * 0.88f, w * 0.69f, h * 0.88f, w * 0.76f, h * 0.74f)
            cubicTo(w * 0.82f, h * 0.62f, w * 0.76f, h * 0.48f, w * 0.5f, h * 0.12f)
            close()
        }
        drawPath(path, color = color, style = Stroke(width = w * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun RainIcon(color: Color, size: Dp = 18.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = w * 0.08f
        val cloud = Path().apply {
            moveTo(w * 0.26f, h * 0.58f)
            cubicTo(w * 0.10f, h * 0.58f, w * 0.10f, h * 0.34f, w * 0.28f, h * 0.34f)
            cubicTo(w * 0.32f, h * 0.16f, w * 0.62f, h * 0.16f, w * 0.68f, h * 0.34f)
            cubicTo(w * 0.88f, h * 0.34f, w * 0.88f, h * 0.58f, w * 0.72f, h * 0.58f)
            close()
        }
        drawPath(cloud, color, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
        listOf(0.32f, 0.50f, 0.68f).forEach { x ->
            drawLine(
                color = color,
                start = Offset(w * x, h * 0.71f),
                end = Offset(w * (x - 0.04f), h * 0.84f),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun WavesIcon(color: Color, size: Dp = 18.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = w * 0.08f
        listOf(0.28f, 0.50f, 0.72f).forEach { y ->
            val p = Path().apply {
                moveTo(w * 0.12f, h * y)
                cubicTo(w * 0.28f, h * (y - 0.10f), w * 0.38f, h * (y + 0.10f), w * 0.50f, h * y)
                cubicTo(w * 0.64f, h * (y - 0.10f), w * 0.74f, h * (y + 0.10f), w * 0.88f, h * y)
            }
            drawPath(p, color, style = Stroke(stroke, cap = StrokeCap.Round))
        }
    }
}

@Composable
fun WindIcon(color: Color, size: Dp = 18.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = w * 0.08f
        val p1 = Path().apply {
            moveTo(w * 0.12f, h * 0.38f)
            lineTo(w * 0.68f, h * 0.38f)
            cubicTo(w * 0.80f, h * 0.38f, w * 0.80f, h * 0.20f, w * 0.66f, h * 0.22f)
        }
        val p2 = Path().apply {
            moveTo(w * 0.12f, h * 0.58f)
            lineTo(w * 0.80f, h * 0.58f)
            cubicTo(w * 0.90f, h * 0.58f, w * 0.90f, h * 0.78f, w * 0.74f, h * 0.76f)
        }
        drawPath(p1, color, style = Stroke(stroke, cap = StrokeCap.Round))
        drawPath(p2, color, style = Stroke(stroke, cap = StrokeCap.Round))
    }
}

@Composable
fun TimerIcon(color: Color, size: Dp = 15.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = w * 0.09f
        drawLine(color, Offset(w * 0.38f, h * 0.12f), Offset(w * 0.62f, h * 0.12f), stroke, StrokeCap.Round)
        drawCircle(color, radius = w * 0.33f, center = Offset(w * 0.5f, h * 0.57f), style = Stroke(stroke))
        drawLine(color, Offset(w * 0.5f, h * 0.42f), Offset(w * 0.5f, h * 0.58f), stroke, StrokeCap.Round)
        drawLine(color, Offset(w * 0.5f, h * 0.58f), Offset(w * 0.63f, h * 0.64f), stroke, StrokeCap.Round)
    }
}

@Composable
fun PlayPauseIcon(isPlaying: Boolean, color: Color, size: Dp = 14.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        if (isPlaying) {
            drawRoundRect(color, Offset(w * 0.22f, h * 0.18f), Size(w * 0.19f, h * 0.64f), CornerRadius(w * 0.07f))
            drawRoundRect(color, Offset(w * 0.59f, h * 0.18f), Size(w * 0.19f, h * 0.64f), CornerRadius(w * 0.07f))
        } else {
            val p = Path().apply {
                moveTo(w * 0.26f, h * 0.16f)
                lineTo(w * 0.84f, h * 0.50f)
                lineTo(w * 0.26f, h * 0.84f)
                close()
            }
            drawPath(p, color)
        }
    }
}
