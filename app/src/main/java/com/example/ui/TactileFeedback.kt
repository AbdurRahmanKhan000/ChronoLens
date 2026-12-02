package com.example.ui

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

enum class UiSoundType {
  TAP,
  SELECT,
  OPEN,
  STEP,
}

/**
 * Lightweight, zero-asset PCM UI sound synthesizer designed for subtle, crisp tactile feedback.
 * Automatically respects device ringer mode (silent/vibrate) and user sound preference.
 */
object TactileSoundEngine {
  private const val SAMPLE_RATE = 44100
  private val executor = Executors.newSingleThreadExecutor()

  private val tapPcm: ShortArray by lazy {
    // 14ms soft crystalline tap
    synthesizeSweep(durationMs = 14, startHz = 1350.0, endHz = 820.0, decay = 9.0, gain = 0.14)
  }

  private val selectPcm: ShortArray by lazy {
    // 26ms warm ascending chime tick
    synthesizeSweep(durationMs = 26, startHz = 740.0, endHz = 1140.0, decay = 5.5, gain = 0.15)
  }

  private val openPcm: ShortArray by lazy {
    // 32ms smooth glass-open bloom
    synthesizeDualTone(durationMs = 32, freqA = 620.0, freqB = 930.0, decay = 4.8, gain = 0.15)
  }

  private val stepPcm: ShortArray by lazy {
    // 18ms crisp directional tick
    synthesizeSweep(durationMs = 18, startHz = 980.0, endHz = 660.0, decay = 7.5, gain = 0.13)
  }

  fun play(context: Context, type: UiSoundType, enabled: Boolean) {
    if (!enabled) return
    val appContext = context.applicationContext
    executor.execute {
      runCatching {
        val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        if (audioManager != null && audioManager.ringerMode != AudioManager.RINGER_MODE_NORMAL) {
          return@runCatching
        }
        val samples =
          when (type) {
            UiSoundType.TAP -> tapPcm
            UiSoundType.SELECT -> selectPcm
            UiSoundType.OPEN -> openPcm
            UiSoundType.STEP -> stepPcm
          }
        playPcmBuffer(samples)
      }
    }
  }

  private fun playPcmBuffer(samples: ShortArray) {
    val byteCount = samples.size * 2
    val attrs =
      AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()
    val format =
      AudioFormat.Builder()
        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
        .setSampleRate(SAMPLE_RATE)
        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
        .build()

    val track =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        AudioTrack.Builder()
          .setAudioAttributes(attrs)
          .setAudioFormat(format)
          .setBufferSizeInBytes(byteCount)
          .setTransferMode(AudioTrack.MODE_STATIC)
          .build()
      } else {
        @Suppress("DEPRECATION")
        AudioTrack(
          AudioManager.STREAM_SYSTEM,
          SAMPLE_RATE,
          AudioFormat.CHANNEL_OUT_MONO,
          AudioFormat.ENCODING_PCM_16BIT,
          byteCount,
          AudioTrack.MODE_STATIC,
        )
      }

    try {
      track.write(samples, 0, samples.size)
      track.play()
      val waitMs = (samples.size * 1000L / SAMPLE_RATE) + 18L
      Thread.sleep(waitMs)
    } finally {
      runCatching { track.stop() }
      runCatching { track.release() }
    }
  }

  private fun synthesizeSweep(
    durationMs: Int,
    startHz: Double,
    endHz: Double,
    decay: Double,
    gain: Double,
  ): ShortArray {
    val count = (SAMPLE_RATE * durationMs) / 1000
    val out = ShortArray(count)
    var phase = 0.0
    for (i in 0 until count) {
      val t = i.toDouble() / count.toDouble()
      val freq = startHz + (endHz - startHz) * t
      phase += 2.0 * PI * freq / SAMPLE_RATE
      val attack = (0.5 - 0.5 * cos(PI * (i.toDouble() / (count * 0.12)).coerceAtMost(1.0)))
      val envelope = attack * exp(-decay * t) * (1.0 - t)
      val sample = sin(phase) * envelope * gain * Short.MAX_VALUE
      out[i] = sample.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
    }
    return out
  }

  private fun synthesizeDualTone(
    durationMs: Int,
    freqA: Double,
    freqB: Double,
    decay: Double,
    gain: Double,
  ): ShortArray {
    val count = (SAMPLE_RATE * durationMs) / 1000
    val out = ShortArray(count)
    for (i in 0 until count) {
      val t = i.toDouble() / count.toDouble()
      val timeSec = i.toDouble() / SAMPLE_RATE
      val wave = 0.65 * sin(2.0 * PI * freqA * timeSec) + 0.35 * sin(2.0 * PI * freqB * timeSec)
      val attack = (0.5 - 0.5 * cos(PI * (i.toDouble() / (count * 0.15)).coerceAtMost(1.0)))
      val envelope = attack * exp(-decay * t) * (1.0 - t)
      val sample = wave * envelope * gain * Short.MAX_VALUE
      out[i] = sample.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
    }
    return out
  }
}

class TactileController(
  private val context: Context,
  private val haptic: HapticFeedback,
  private val soundEnabled: Boolean,
) {
  fun tap() {
    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    TactileSoundEngine.play(context, UiSoundType.TAP, soundEnabled)
  }

  fun select() {
    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    TactileSoundEngine.play(context, UiSoundType.SELECT, soundEnabled)
  }

  fun open() {
    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    TactileSoundEngine.play(context, UiSoundType.OPEN, soundEnabled)
  }

  fun step() {
    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    TactileSoundEngine.play(context, UiSoundType.STEP, soundEnabled)
  }
}

val LocalTactileController = staticCompositionLocalOf<TactileController?> { null }

@Composable
fun rememberTactileController(soundEnabled: Boolean): TactileController {
  val context = LocalContext.current
  val haptic = LocalHapticFeedback.current
  return remember(context, haptic, soundEnabled) {
    TactileController(context = context, haptic = haptic, soundEnabled = soundEnabled)
  }
}

fun Modifier.bouncyClickable(
  enabled: Boolean = true,
  pressedScale: Float = 0.94f,
  role: Role? = null,
  onClick: () -> Unit,
): Modifier = composed {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by
    animateFloatAsState(
      targetValue = if (isPressed && enabled) pressedScale else 1f,
      animationSpec =
        spring(
          dampingRatio = Spring.DampingRatioMediumBouncy,
          stiffness = Spring.StiffnessMedium,
        ),
      label = "bouncy_scale",
    )

  this
    .graphicsLayer {
      scaleX = scale
      scaleY = scale
    }
    .clickable(
      enabled = enabled,
      interactionSource = interactionSource,
      indication = ripple(),
      role = role,
      onClick = onClick,
    )
}

@Composable
fun BouncyIconButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  contentColor: Color = LocalContentColor.current,
  content: @Composable () -> Unit,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by
    animateFloatAsState(
      targetValue = if (isPressed && enabled) 0.86f else 1f,
      animationSpec =
        spring(
          dampingRatio = Spring.DampingRatioMediumBouncy,
          stiffness = Spring.StiffnessMedium,
        ),
      label = "bouncy_icon_button_scale",
    )

  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .size(48.dp)
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .clip(CircleShape)
        .clickable(
          enabled = enabled,
          interactionSource = interactionSource,
          indication = ripple(bounded = false, radius = 22.dp),
          role = Role.Button,
          onClick = onClick,
        ),
    contentAlignment = Alignment.Center,
  ) {
    val resolvedColor = if (enabled) contentColor else contentColor.copy(alpha = 0.38f)
    CompositionLocalProvider(LocalContentColor provides resolvedColor) {
      content()
    }
  }
}
