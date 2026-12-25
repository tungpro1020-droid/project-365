package com.project365.app.util

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import com.project365.app.ui.theme.AmberGlow
import com.project365.app.ui.theme.Emerald
import com.project365.app.ui.theme.FireOrange
import com.project365.app.ui.theme.SkyBlue
import kotlin.random.Random

object OfflineFeedback {
    fun hapticTap(context: Context) {
        vibrate(context, 18L)
    }

    fun timerDone(context: Context) {
        vibrate(context, 300L)
        runCatching {
            val tg = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 90)
            tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 350)
        }
    }

    private fun vibrate(context: Context, durationMs: Long) {
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(durationMs)
            }
        }
    }
}

private data class ConfettiParticle(
    val startX: Float,
    val speedY: Float,
    val driftX: Float,
    val size: Float,
    val colorIndex: Int
)

@Composable
fun ConfettiOverlay(
    trigger: Int,
    onFinished: () -> Unit
) {
    if (trigger == 0) return
    val colors = remember { listOf(FireOrange, AmberGlow, Emerald, SkyBlue) }
    val particles = remember(trigger) {
        List(55) {
            ConfettiParticle(
                startX = Random.nextFloat(),
                speedY = 0.6f + Random.nextFloat() * 0.8f,
                driftX = (Random.nextFloat() - 0.5f) * 0.2f,
                size = 8f + Random.nextFloat() * 10f,
                colorIndex = Random.nextInt(colors.size)
            )
        }
    }
    val progress = remember(trigger) { Animatable(0f) }

    LaunchedEffect(trigger) {
        progress.animateTo(1f, tween(durationMillis = 1900, easing = LinearEasing))
        onFinished()
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val p = progress.value
        particles.forEach { pt ->
            val x = (pt.startX + pt.driftX * p) * size.width
            val y = (p * pt.speedY) * size.height
            if (y < size.height) {
                drawRect(
                    color = colors[pt.colorIndex].copy(alpha = (1f - p * 0.85f).coerceIn(0f, 1f)),
                    topLeft = Offset(x, y),
                    size = Size(pt.size, pt.size * 0.6f)
                )
            }
        }
    }
}
