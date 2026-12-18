package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.TimePeriod
import com.example.ui.theme.EnvironmentPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun JungleStageBackground(
  palette: EnvironmentPalette,
  batterySaver: Boolean,
  modifier: Modifier = Modifier,
) {
  val skyTop by animateColorAsState(palette.skyTop, tween(800), label = "skyTop")
  val skyMid by animateColorAsState(palette.skyMiddle, tween(800), label = "skyMid")
  val skyBot by animateColorAsState(palette.skyBottom, tween(800), label = "skyBot")
  val hillFar by animateColorAsState(palette.hillFar, tween(800), label = "hillFar")
  val hillNear by animateColorAsState(palette.hillNear, tween(800), label = "hillNear")
  val foliageDark by animateColorAsState(palette.foliageDark, tween(800), label = "foliageDark")
  val foliageLight by animateColorAsState(palette.foliageLight, tween(800), label = "foliageLight")

  val drift =
    if (batterySaver) {
      0f
    } else {
      val transition = rememberInfiniteTransition(label = "stage_ambient")
      val value by
        transition.animateFloat(
          initialValue = 0f,
          targetValue = 1f,
          animationSpec =
            infiniteRepeatable(
              animation = tween(durationMillis = 16000, easing = LinearEasing),
              repeatMode = RepeatMode.Restart,
            ),
          label = "ambient_drift",
        )
      value
    }

  Canvas(modifier = modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height

    // 1. Sky Gradient
    drawRect(
      brush =
        Brush.verticalGradient(
          colors = listOf(skyTop, skyMid, skyBot),
          startY = 0f,
          endY = h * 0.85f,
        ),
      size = size,
    )

    // 2. Stars & Fireflies for Night / Sunset
    if (palette.isNight) {
      val starPositions =
        listOf(
          0.12f to 0.11f,
          0.26f to 0.18f,
          0.42f to 0.09f,
          0.58f to 0.15f,
          0.74f to 0.08f,
          0.88f to 0.20f,
          0.18f to 0.29f,
          0.66f to 0.26f,
          0.83f to 0.34f,
          0.34f to 0.24f,
        )
      starPositions.forEachIndexed { idx, (px, py) ->
        val twinkle =
          if (batterySaver) 0.75f
          else 0.45f + 0.55f * ((sin((drift * 2f * PI + idx * 1.1).toFloat()) + 1f) / 2f)
        drawCircle(
          color = Color.White.copy(alpha = twinkle * 0.85f),
          radius = (if (idx % 3 == 0) 3.2f else 2.1f) * density,
          center = Offset(w * px, h * py),
        )
      }
    }

    // 3. Sun or Crescent Moon
    val celestialCenter =
      when (palette.period) {
        TimePeriod.DAWN -> Offset(w * 0.22f, h * 0.30f)
        TimePeriod.DAY -> Offset(w * 0.80f, h * 0.16f)
        TimePeriod.SUNSET -> Offset(w * 0.78f, h * 0.32f)
        TimePeriod.NIGHT -> Offset(w * 0.80f, h * 0.16f)
      }
    val celestialRadius = (minOf(w, h) * 0.075f).coerceIn(28f, 64f)

    drawCircle(
      color = palette.celestialGlow,
      radius = celestialRadius * 1.75f,
      center = celestialCenter,
    )
    drawCircle(
      color = palette.celestialColor,
      radius = celestialRadius,
      center = celestialCenter,
    )
    if (palette.period == TimePeriod.NIGHT) {
      // Crescent cutout matching night sky
      drawCircle(
        color = skyTop,
        radius = celestialRadius * 0.82f,
        center = Offset(celestialCenter.x + celestialRadius * 0.36f, celestialCenter.y - celestialRadius * 0.18f),
      )
    }

    // 4. Drifting Soft Clouds (Day / Dawn / Sunset)
    if (palette.period != TimePeriod.NIGHT) {
      val cloudOffsets = listOf(0.18f to 0.16f, 0.54f to 0.23f, 0.85f to 0.12f)
      cloudOffsets.forEachIndexed { idx, (cx, cy) ->
        val shiftedX = ((cx + drift * (0.18f + idx * 0.05f)) % 1.25f) - 0.12f
        val base = Offset(w * shiftedX, h * cy)
        val cw = minOf(w, h) * 0.16f
        drawCircle(color = palette.cloudColor, radius = cw * 0.34f, center = base)
        drawCircle(
          color = palette.cloudColor,
          radius = cw * 0.42f,
          center = Offset(base.x + cw * 0.28f, base.y - cw * 0.08f),
        )
        drawCircle(
          color = palette.cloudColor,
          radius = cw * 0.30f,
          center = Offset(base.x + cw * 0.56f, base.y + cw * 0.04f),
        )
      }
    }

    // 5. Rolling Jungle Hills
    val farHill =
      Path().apply {
        moveTo(0f, h * 0.72f)
        quadraticTo(w * 0.28f, h * 0.62f, w * 0.56f, h * 0.70f)
        quadraticTo(w * 0.82f, h * 0.77f, w, h * 0.66f)
        lineTo(w, h)
        lineTo(0f, h)
        close()
      }
    drawPath(path = farHill, color = hillFar)

    val nearHill =
      Path().apply {
        moveTo(0f, h * 0.78f)
        quadraticTo(w * 0.24f, h * 0.84f, w * 0.55f, h * 0.76f)
        quadraticTo(w * 0.84f, h * 0.70f, w, h * 0.80f)
        lineTo(w, h)
        lineTo(0f, h)
        close()
      }
    drawPath(path = nearHill, color = hillNear)

    // 6. Left & Right Framing Palm Silhouettes
    drawPalmCorner(
      base = Offset(-w * 0.03f, h * 0.86f),
      top = Offset(w * 0.13f, h * 0.56f),
      trunkColor = foliageDark,
      leafColor = foliageLight,
      scale = minOf(w, h) * 0.0014f,
    )
    drawPalmCorner(
      base = Offset(w * 1.03f, h * 0.88f),
      top = Offset(w * 0.87f, h * 0.58f),
      trunkColor = foliageDark,
      leafColor = foliageLight,
      scale = minOf(w, h) * 0.0013f,
    )

    // 7. Gentle Glowing Fireflies at Night
    if (palette.period == TimePeriod.NIGHT && !batterySaver) {
      for (i in 0 until 6) {
        val fx = w * (0.14f + i * 0.14f) + sin((drift * 2f * PI + i).toFloat()) * 16f
        val fy = h * (0.58f + (i % 3) * 0.09f) + cos((drift * 2f * PI + i * 1.7).toFloat()) * 14f
        val alpha = 0.35f + 0.55f * ((sin((drift * 4f * PI + i * 1.3).toFloat()) + 1f) / 2f)
        drawCircle(color = Color(0xFFFFEE58).copy(alpha = alpha * 0.35f), radius = 12f, center = Offset(fx, fy))
        drawCircle(color = Color(0xFFFFF59D).copy(alpha = alpha), radius = 4f, center = Offset(fx, fy))
      }
    }
  }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawPalmCorner(
  base: Offset,
  top: Offset,
  trunkColor: Color,
  leafColor: Color,
  scale: Float,
) {
  val trunk =
    Path().apply {
      moveTo(base.x, base.y)
      quadraticTo((base.x + top.x) * 0.5f, base.y - (base.y - top.y) * 0.6f, top.x, top.y)
    }
  drawPath(
    path = trunk,
    color = trunkColor,
    style = Stroke(width = 22f * scale, cap = StrokeCap.Round),
  )

  val frondAngles = listOf(-145f, -95f, -45f, 15f, 55f)
  frondAngles.forEach { deg ->
    val rad = deg * (PI / 180.0)
    val tip =
      Offset(
        top.x + (cos(rad) * 115f * scale).toFloat(),
        top.y + (sin(rad) * 90f * scale).toFloat(),
      )
    val mid = Offset((top.x + tip.x) * 0.5f, minOf(top.y, tip.y) - 22f * scale)
    val frond =
      Path().apply {
        moveTo(top.x, top.y)
        quadraticTo(mid.x, mid.y, tip.x, tip.y)
        quadraticTo(mid.x, mid.y + 18f * scale, top.x, top.y)
        close()
      }
    drawPath(path = frond, color = leafColor.copy(alpha = 0.9f))
  }
}
