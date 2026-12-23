package com.karthik.lull.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import com.karthik.lull.ui.theme.SleepScene
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

private data class AmbientParticle(
    val xNorm: Float,
    val yNorm: Float,
    val sizeDp: Float,
    val phase: Float,
    val speed: Float,
    val alpha: Float,
    val lengthNorm: Float = 0.03f
)

@Composable
fun AmbientBackdrop(
    scene: SleepScene,
    showParticles: Boolean,
    modifier: Modifier = Modifier
) {
    val particles = remember(scene) {
        val rng = Random(scene.ordinal * 997 + 42)
        val count = when (scene) {
            SleepScene.MOONLIT -> 34
            SleepScene.RAIN -> 42
            SleepScene.EMBER -> 20
            SleepScene.CEDAR -> 16
        }
        List(count) {
            AmbientParticle(
                xNorm = rng.nextFloat(),
                yNorm = rng.nextFloat(),
                sizeDp = 0.9f + rng.nextFloat() * 1.4f,
                phase = rng.nextFloat() * (2f * PI.toFloat()),
                speed = when (scene) {
                    SleepScene.MOONLIT -> 0.45f + rng.nextFloat() * 0.7f
                    SleepScene.RAIN -> 0.24f + rng.nextFloat() * 0.20f
                    SleepScene.EMBER -> 0.022f + rng.nextFloat() * 0.024f
                    SleepScene.CEDAR -> 0.015f + rng.nextFloat() * 0.018f
                },
                alpha = 0.14f + rng.nextFloat() * 0.28f,
                lengthNorm = 0.022f + rng.nextFloat() * 0.028f
            )
        }
    }

    var timeSec by remember { mutableLongStateOf(0L) }

    LaunchedEffect(Unit) {
        val start = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            timeSec = now - start
        }
    }

    val t = timeSec / 1_000_000_000f

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Deep nocturnal sky gradient
        drawRect(
            brush = Brush.verticalGradient(
                0.0f to scene.skyTop,
                0.55f to scene.skyMid,
                1.0f to scene.skyBottom
            )
        )

        // Drifting lower-horizon mist clouds
        val drift1 = sin(t * 0.11f) * w * 0.07f
        val drift2 = cos(t * 0.08f) * w * 0.06f

        drawCircle(
            brush = Brush.radialGradient(
                0.0f to scene.cloudPrimary,
                1.0f to Color.Transparent,
                center = Offset(w * 0.28f + drift1, h * 0.87f),
                radius = w * 0.72f
            ),
            radius = w * 0.72f,
            center = Offset(w * 0.28f + drift1, h * 0.87f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                0.0f to scene.cloudSecondary,
                1.0f to Color.Transparent,
                center = Offset(w * 0.76f + drift2, h * 0.90f),
                radius = w * 0.68f
            ),
            radius = w * 0.68f,
            center = Offset(w * 0.76f + drift2, h * 0.90f)
        )

        if (!showParticles) return@Canvas

        // Scene-specific ambient particles
        when (scene) {
            SleepScene.MOONLIT -> {
                particles.forEach { p ->
                    val twinkle = (p.alpha + sin(t * p.speed + p.phase) * 0.15f).coerceIn(0.05f, 0.65f)
                    drawCircle(
                        color = scene.particleColor.copy(alpha = twinkle),
                        radius = p.sizeDp * density,
                        center = Offset(p.xNorm * w, p.yNorm * h * 0.76f)
                    )
                }
            }
            SleepScene.RAIN -> {
                particles.forEach { p ->
                    val y = ((p.yNorm + t * p.speed) % 1.15f) - 0.08f
                    val x = ((p.xNorm - t * p.speed * 0.16f) % 1.2f + 1.2f) % 1.2f - 0.1f
                    val len = p.lengthNorm * h
                    drawLine(
                        color = scene.particleColor.copy(alpha = p.alpha * 0.65f),
                        start = Offset(x * w, y * h),
                        end = Offset(x * w - len * 0.18f, y * h + len),
                        strokeWidth = 1.0f * density
                    )
                }
            }
            SleepScene.EMBER -> {
                particles.forEach { p ->
                    val prog = (p.yNorm - t * p.speed).let { ((it % 1f) + 1f) % 1f }
                    val y = h * (0.20f + prog * 0.72f)
                    val x = w * (0.18f + p.xNorm * 0.64f) + sin(t * 0.55f + p.phase) * 14f * density
                    val fade = min(1f, prog * 3.5f) * min(1f, (1f - prog) * 3.5f)
                    drawCircle(
                        color = scene.particleColor.copy(alpha = p.alpha * fade),
                        radius = p.sizeDp * density,
                        center = Offset(x, y)
                    )
                }
            }
            SleepScene.CEDAR -> {
                particles.forEach { p ->
                    val x = (p.xNorm * w) + sin(t * 0.25f + p.phase) * 26f * density
                    val y = (0.18f + p.yNorm * 0.66f) * h + cos(t * 0.22f + p.phase) * 20f * density
                    val glow = (0.22f + (sin(t * 1.05f + p.phase) + 1f) * 0.22f)
                    val rad = p.sizeDp * 5.2f * density
                    drawCircle(
                        brush = Brush.radialGradient(
                            0.0f to scene.particleColor.copy(alpha = glow),
                            1.0f to Color.Transparent,
                            center = Offset(x, y),
                            radius = rad
                        ),
                        radius = rad,
                        center = Offset(x, y)
                    )
                }
            }
        }
    }
}

/**
 * Completely feathered luminous breathing orb (no hard sphere outline).
 */
@Composable
fun BreathingHaloOrb(
    scene: SleepScene,
    breathProgress: Float, // 0f (exhaled) .. 1f (inhaled)
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val baseRadius = size.minDimension * 0.42f

        // Outer concentric whisper rings
        val outerRingR = baseRadius * (0.94f + breathProgress * 0.24f)
        val innerRingR = baseRadius * (0.76f + breathProgress * 0.19f)

        drawCircle(
            color = scene.ringColor.copy(alpha = 0.16f + breathProgress * 0.18f),
            radius = outerRingR,
            center = Offset(cx, cy),
            style = Stroke(width = 1.2f * density)
        )
        drawCircle(
            color = scene.ringColor.copy(alpha = 0.22f + breathProgress * 0.24f),
            radius = innerRingR,
            center = Offset(cx, cy),
            style = Stroke(width = 1.2f * density)
        )

        // Outer twilight bloom
        val outerBloomR = baseRadius * (0.85f + breathProgress * 0.28f)
        drawCircle(
            brush = Brush.radialGradient(
                0.0f to scene.outerGlow.copy(alpha = (0.50f + breathProgress * 0.22f)),
                0.48f to scene.midGlow.copy(alpha = (0.28f + breathProgress * 0.16f)),
                1.0f to Color.Transparent,
                center = Offset(cx, cy),
                radius = outerBloomR
            ),
            radius = outerBloomR,
            center = Offset(cx, cy)
        )

        // Inner warm champagne core bloom
        val innerBloomR = baseRadius * (0.52f + breathProgress * 0.22f)
        drawCircle(
            brush = Brush.radialGradient(
                0.0f to scene.innerGlow.copy(alpha = (0.74f + breathProgress * 0.20f)),
                0.55f to scene.innerGlow.copy(alpha = (0.28f + breathProgress * 0.10f)),
                1.0f to Color.Transparent,
                center = Offset(cx, cy),
                radius = innerBloomR
            ),
            radius = innerBloomR,
            center = Offset(cx, cy)
        )
    }
}
