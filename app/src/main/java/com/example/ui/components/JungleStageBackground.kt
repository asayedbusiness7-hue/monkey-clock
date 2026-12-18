package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.model.TimePeriod
import com.example.ui.theme.EnvironmentPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@DrawableRes
private fun backgroundDrawableFor(period: TimePeriod): Int =
  when (period) {
    TimePeriod.MORNING -> R.drawable.bg_morning
    TimePeriod.NOON -> R.drawable.bg_noon
    TimePeriod.AFTERNOON -> R.drawable.bg_afternoon
    TimePeriod.SUNSET -> R.drawable.bg_sunset
    TimePeriod.NIGHT -> R.drawable.bg_night
    TimePeriod.LATE_NIGHT -> R.drawable.bg_late_night
  }

@Composable
fun JungleStageBackground(
  palette: EnvironmentPalette,
  batterySaver: Boolean,
  modifier: Modifier = Modifier,
) {
  val scrimTop by animateColorAsState(palette.scrimTop, tween(900), label = "scrimTop")
  val scrimBottom by animateColorAsState(palette.scrimBottom, tween(900), label = "scrimBottom")
  val fallbackColor by animateColorAsState(palette.skyFallback, tween(900), label = "fallback")

  val kenBurnsProgress =
    if (batterySaver) {
      0f
    } else {
      val transition = rememberInfiniteTransition(label = "ken_burns_stage")
      val value by
        transition.animateFloat(
          initialValue = 0f,
          targetValue = 1f,
          animationSpec =
            infiniteRepeatable(
              animation = tween(durationMillis = 28000, easing = FastOutSlowInEasing),
              repeatMode = RepeatMode.Reverse,
            ),
          label = "ken_burns_progress",
        )
      value
    }

  val shimmerProgress =
    if (batterySaver || (palette.period != TimePeriod.NIGHT && palette.period != TimePeriod.LATE_NIGHT)) {
      0f
    } else {
      val transition = rememberInfiniteTransition(label = "night_fireflies")
      val value by
        transition.animateFloat(
          initialValue = 0f,
          targetValue = 1f,
          animationSpec =
            infiniteRepeatable(
              animation = tween(durationMillis = 12000, easing = LinearEasing),
              repeatMode = RepeatMode.Restart,
            ),
          label = "firefly_phase",
        )
      value
    }

  Box(modifier = modifier.fillMaxSize().background(fallbackColor)) {
    // Smooth fluid Crossfade + gentle scale transition across the entire screen
    AnimatedContent(
      targetState = palette.period,
      transitionSpec = {
        (fadeIn(animationSpec = tween(1050, easing = FastOutSlowInEasing)) +
          scaleIn(
            initialScale = 1.04f,
            animationSpec = tween(1050, easing = FastOutSlowInEasing),
          ))
          .togetherWith(fadeOut(animationSpec = tween(1050, easing = FastOutSlowInEasing)))
      },
      label = "time_of_day_photo_transition",
      modifier = Modifier.fillMaxSize(),
    ) { period ->
      Image(
        painter = painterResource(id = backgroundDrawableFor(period)),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier =
          Modifier.fillMaxSize().graphicsLayer {
            // GPU-accelerated slow Ken Burns / parallax drift (keeps edges covered with >=1.05x scale)
            if (!batterySaver) {
              val zoom = 1.055f + kenBurnsProgress * 0.045f
              scaleX = zoom
              scaleY = zoom
              translationX = (kenBurnsProgress - 0.5f) * size.width * 0.028f
              translationY = (0.5f - kenBurnsProgress) * size.height * 0.018f
            }
          },
      )
    }

    // Subtle atmospheric fireflies for Night & Late Night
    if (!batterySaver && (palette.period == TimePeriod.NIGHT || palette.period == TimePeriod.LATE_NIGHT)) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val glowColor =
          if (palette.period == TimePeriod.NIGHT) Color(0xFFFFE57F) else Color(0xFFB39DDB)
        for (i in 0 until 7) {
          val phase = shimmerProgress * 2f * PI.toFloat()
          val fx = w * (0.12f + i * 0.13f) + sin(phase + i * 1.1f) * 14f * density
          val fy = h * (0.42f + (i % 3) * 0.12f) + cos(phase + i * 1.6f) * 10f * density
          val alpha = 0.25f + 0.55f * ((sin(phase * 2f + i * 1.4f) + 1f) * 0.5f)
          drawCircle(
            color = glowColor.copy(alpha = alpha * 0.24f),
            radius = 9f * density,
            center = Offset(fx, fy),
          )
          drawCircle(
            color = Color(0xFFFFF8E1).copy(alpha = alpha * 0.78f),
            radius = 2.4f * density,
            center = Offset(fx, fy),
          )
        }
      }
    }

    // Subtle top & bottom gradient scrims so clock header, text, and bottom controls stay crisp
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.verticalGradient(
              0.00f to scrimTop,
              0.24f to scrimTop.copy(alpha = scrimTop.alpha * 0.45f),
              0.42f to Color.Transparent,
              0.68f to Color.Transparent,
              0.84f to scrimBottom.copy(alpha = scrimBottom.alpha * 0.55f),
              1.00f to scrimBottom,
            ),
          ),
    )
  }
}
