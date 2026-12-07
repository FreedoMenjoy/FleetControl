package com.fleetcontrol.app.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.CornerRadius
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private class SplashPalette(
    val bgTop: Color, val bgBottom: Color, val glow: Color,
    val waves: List<Color>,
    val road: Color, val dash: Color,
    val trailer: Color, val trailerStripe: Color, val cab: Color, val glass: Color,
    val tire: Color, val hub: Color, val text: Color,
) {
    companion object {
        val Light = SplashPalette(
            bgTop = Color(0xFFEAF4FF), bgBottom = Color(0xFFB9DCFF), glow = Color(0xCCFFFFFF),
            waves = listOf(Color(0x595AA9FF), Color(0x732F80ED), Color(0xA61565C0)),
            road = Color(0xFF1B3A6B), dash = Color(0xCCFFFFFF),
            trailer = Color(0xFF2F80ED), trailerStripe = Color(0xFF1565C0), cab = Color(0xFF1565C0), glass = Color(0xFFD6EBFF),
            tire = Color(0xFF0D2547), hub = Color(0xFFE3F2FD), text = Color(0xFF0D3B7A),
        )
        val Dark = SplashPalette(
            bgTop = Color(0xFF040B1A), bgBottom = Color(0xFF0B2A5B), glow = Color(0x551E88E5),
            waves = listOf(Color(0x4D1E88E5), Color(0x4042A5F5), Color(0xBF0D47A1)),
            road = Color(0xFF14365F), dash = Color(0xB390CAF9),
            trailer = Color(0xFF42A5F5), trailerStripe = Color(0xFF1E88E5), cab = Color(0xFF1E88E5), glass = Color(0xFF0A1A33),
            tire = Color(0xFF020814), hub = Color(0xFF90CAF9), text = Color(0xFFBBDEFB),
        )
    }
}


@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val palette = if (dark) SplashPalette.Dark else SplashPalette.Light
    val entry = remember { Animatable(0f) }
    val nameAlpha = remember { Animatable(0f) }
    val infinite = rememberInfiniteTransition(label = "splash")
    val wave by infinite.animateFloat(0f, 1f, infiniteRepeatable(tween(5000, easing = LinearEasing)), label = "wave")
    val wheel by infinite.animateFloat(0f, 360f, infiniteRepeatable(tween(650, easing = LinearEasing)), label = "wheel")
    val road by infinite.animateFloat(0f, 1f, infiniteRepeatable(tween(800, easing = LinearEasing)), label = "road")
    val bob by infinite.animateFloat(0f, 1f, infiniteRepeatable(tween(450, easing = LinearEasing), RepeatMode.Reverse), label = "bob")

    LaunchedEffect(Unit) {
        entry.animateTo(1f, tween(1700, easing = FastOutSlowInEasing))
        nameAlpha.animateTo(1f, tween(800))
        delay(1100)
        onFinished()
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize()) {
            drawSplash(palette, entry.value, wave, wheel, road, bob)
        }
        val truckWidth = maxWidth * 0.54f
        val truckX = maxWidth * ((-58f + 81f * entry.value) / 100f)
        val truckY = maxHeight * 0.46f - maxWidth * 0.2495f
        Image(
            painter = painterResource(com.fleetcontrol.app.R.drawable.truck_icon),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .width(truckWidth)
                .offset(x = truckX, y = truckY)
                .graphicsLayer {
                    alpha = entry.value
                    translationY = (0.5f - bob) * 2f
                },
        )
        Canvas(
            Modifier
                .width(truckWidth)
                .height(truckWidth * 488f / 1056f)
                .offset(x = truckX, y = truckY)
                .graphicsLayer {
                    alpha = entry.value
                    translationY = (0.5f - bob) * 2f
                },
        ) {
            drawSpinningWheels(wheel)
        }
        Image(
            painter = painterResource(if (dark) com.fleetcontrol.app.R.drawable.wordmark else com.fleetcontrol.app.R.drawable.wordmark_light_theme),
            contentDescription = "FleetControl",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .width(maxWidth * 0.62f)
                .height(maxWidth * 0.084f)
                .offset(x = maxWidth * 0.19f, y = maxHeight * 0.55f)
                .graphicsLayer {
                    alpha = nameAlpha.value
                    translationY = (1f - nameAlpha.value) * 18f
                },
        )
    }
}
private fun DrawScope.drawSplash(p: SplashPalette, entry: Float, wave: Float, wheel: Float, road: Float, bob: Float) {
    val w = size.width
    val h = size.height
    val u = w / 100f
    val groundY = h * 0.46f

    drawRect(Brush.verticalGradient(listOf(p.bgTop, p.bgBottom)))
    drawRect(
        Brush.radialGradient(listOf(p.glow, Color.Transparent), center = Offset(w / 2f, groundY - 6 * u), radius = 48 * u),
    )

    drawRoundRect(p.road, Offset(0f, groundY), Size(w, 2.4f * u), CornerRadius(1.2f * u))
    val dashW = 4f * u
    val dashGap = 4f * u
    var dx = -road * (dashW + dashGap) - (dashW + dashGap)
    while (dx < w) {
        drawLine(p.dash, Offset(dx, groundY + 1.2f * u), Offset(dx + dashW, groundY + 1.2f * u), strokeWidth = 0.5f * u, cap = StrokeCap.Round)
        dx += dashW + dashGap
    }

    val truckW = 54f * u
    val targetX = (w - truckW) / 2f
    val startX = -truckW - 4 * u
    val x0 = startX + (targetX - startX) * entry
    val jolt = (bob - 0.5f) * 0.5f * u * (1f - entry * 0.4f)
    drawSpeedLines(p, x0, groundY, u, road, entry)

    val layers = listOf(Triple(0.74f, 1.8f, 1.0f), Triple(0.78f, 2.4f, -1.4f), Triple(0.83f, 3.0f, 0.8f))
    layers.forEachIndexed { i, (base, amp, speed) ->
        val period = w * (0.95f - i * 0.2f)
        val path = Path().apply {
            moveTo(0f, h)
            var x = 0f
            while (x <= w + 8f) {
                val y = h * base + amp * u * sin(2.0 * PI * (x / period + wave * speed + i * 0.27)).toFloat()
                lineTo(x, y)
                x += 8f
            }
            lineTo(w, h)
            close()
        }
        drawPath(path, p.waves[i])
    }
}

private fun DrawScope.drawSpeedLines(p: SplashPalette, x0: Float, groundY: Float, u: Float, road: Float, entry: Float) {
    val alpha = 0.55f * (1f - entry * 0.3f)
    listOf(-12f to 5f, -17f to 9.5f, -10f to 14f).forEachIndexed { i, (off, up) ->
        val len = (6f + 3f * ((road + i * 0.33f) % 1f)) * u
        val xs = x0 + off * u
        drawLine(p.hub.copy(alpha = alpha), Offset(xs - len, groundY - up * u), Offset(xs, groundY - up * u), strokeWidth = 0.45f * u, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawSpinningWheels(rotation: Float) {
    val centers = listOf(0.1392f to 0.877f, 0.2386f to 0.877f, 0.8854f to 0.877f)
    val radius = size.width * 0.038f
    val innerRadius = size.width * 0.009f
    val stroke = (size.width * 0.006f).coerceAtLeast(1.5f)
    centers.forEach { (xRatio, yRatio) ->
        val center = Offset(size.width * xRatio, size.height * yRatio)
        for (spoke in 0 until 6) {
            val angle = (rotation + spoke * 60f) * (PI / 180.0)
            val start = Offset(
                center.x + cos(angle).toFloat() * innerRadius,
                center.y + sin(angle).toFloat() * innerRadius,
            )
            val end = Offset(
                center.x + cos(angle).toFloat() * radius,
                center.y + sin(angle).toFloat() * radius,
            )
            drawLine(Color(0xFF0D2547).copy(alpha = 0.82f), start, end, strokeWidth = stroke, cap = StrokeCap.Round)
        }
    }
}
