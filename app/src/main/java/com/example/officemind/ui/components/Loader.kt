package com.example.officemind.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sin

@Composable
fun WaveformLoader(
    modifier: Modifier = Modifier
        .height(150.dp)
        .fillMaxWidth(),
    waveCount: Int = 4,
    color: Color = Color(0xFF56CCF2)
) {
    val transition = rememberInfiniteTransition()
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = LinearEasing)
        )
    )
    val verticalShift by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    val demoAmplitudes = remember { generateDemoAmplitudes(64) }

    Box(modifier = modifier.background(MaterialTheme.colorScheme.background)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            for (i in 0 until waveCount) {
                val t = i.toFloat() / max(1, waveCount - 1)
                val ampMultiplier = lerp(0.5f, 1.2f, 1f - t)
                val strokeWidth = lerp(1.5f, 5f, 1f - t)
                val alpha = lerp(0.2f, 0.9f, 1f - t)
                val yScale = lerp(0.5f, 1.0f, 1f - t) * verticalShift

                val brush = Brush.verticalGradient(
                    colors = listOf(color.copy(alpha = alpha), color.copy(alpha = alpha * 0.6f)),
                    startY = 0f,
                    endY = h
                )

                drawWaveLayer(
                    amplitudes = demoAmplitudes,
                    width = w,
                    height = h,
                    phase = phase + i * 0.6f,
                    amplitudeMultiplier = ampMultiplier,
                    yScale = yScale,
                    strokeWidth = strokeWidth,
                    brush = brush,
                    alpha = alpha
                )
            }
        }
    }
}

private fun lerp(a: Float, b: Float, t: Float) = a + (b - a) * t

private fun generateDemoAmplitudes(size: Int = 64): FloatArray {
    val arr = FloatArray(size)
    var seed = 1L
    for (i in arr.indices) {
        seed = (seed * 6364136223846793005L + 1442695040888963407L)
        val v = ((seed ushr 32) and 0xFFFF).toFloat() / 0xFFFF
        arr[i] = (0.1f + 0.9f * v).coerceIn(0f, 1f)
    }
    return arr
}

private fun DrawScope.drawWaveLayer(
    amplitudes: FloatArray,
    width: Float,
    height: Float,
    phase: Float,
    amplitudeMultiplier: Float,
    yScale: Float,
    strokeWidth: Float,
    brush: Brush,
    alpha: Float
) {
    val path = Path()
    val n = amplitudes.size
    if (n < 2) return

    val centerY = height / 2f

    for (i in 0 until n) {
        val x = i.toFloat() / (n - 1) * width
        val baseAmp = amplitudes[i]
        val smooth = smoothWindow(i, n)
        val wave = sin((i.toFloat() / n) * 2f * PI.toFloat() + phase)
        val y = centerY - (baseAmp * amplitudeMultiplier * smooth * yScale * (height / 2f) * 0.95f * wave)

        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }

    val fillPath = Path().apply { addPath(path) }
    fillPath.lineTo(width, centerY)
    fillPath.lineTo(0f, centerY)
    fillPath.close()

    translate(0f, 0f) {
        drawPath(path = fillPath, brush = brush, alpha = alpha)
        drawPath(path = path, brush = brush, alpha = 1f, style = Stroke(width = strokeWidth))
    }
}

private fun smoothWindow(i: Int, n: Int): Float {
    val x = i.toFloat() / (n - 1)
    return (0.5f - 0.5f * cos(PI.toFloat() * x)).pow(1.3f)
}

@Preview(showBackground = true)
@Composable
fun WaveformLoaderPreview() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        WaveformLoader()
    }
}

@Composable
fun PulsingLoader(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    size: Dp = 60.dp,
    strokeWidth: Dp = 6.dp
) {
    val infiniteTransition = rememberInfiniteTransition()

    // Анимация вращения
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    // Анимация "пульсации" длины дуги
    val sweepAngle by infiniteTransition.animateFloat(
        initialValue = 20f,
        targetValue = 300f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Box(
        modifier = modifier
            .size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawArc(
                color = color,
                startAngle = rotation,
                sweepAngle = sweepAngle,
                useCenter = false,
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = strokeWidth.toPx(),
                    cap = StrokeCap.Round
                )
            )
        }
    }
}

@Preview
@Composable
fun LoaderScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        PulsingLoader()
    }
}
