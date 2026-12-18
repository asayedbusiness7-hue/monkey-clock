package com.example.ui.components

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
import androidx.compose.ui.graphics.lerp
import com.example.model.MonkeyScenarioId
import com.example.model.TimePeriod
import com.example.ui.theme.HeroLighting
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

internal fun DrawScope.drawBanana(
  center: Offset,
  scale: Float,
  rotationDeg: Float,
  outlineColor: Color,
  lighting: HeroLighting? = null,
) {
  val bodyLight =
    if (lighting != null) lerp(Color(0xFFFFEE58), lighting.rimLightColor, 0.22f)
    else Color(0xFFFFEE58)
  val bodyMid =
    if (lighting != null) lerp(Color(0xFFFFCA28), lighting.ambientTint, lighting.ambientTintAlpha * 0.55f)
    else Color(0xFFFFCA28)
  val bodyShadow =
    if (lighting != null) lerp(Color(0xFFF59E0B), lighting.ambientTint, lighting.ambientTintAlpha * 0.65f)
    else Color(0xFFF59E0B)

  rotate(degrees = rotationDeg, pivot = center) {
    val path =
      Path().apply {
        moveTo(center.x - 20f * scale, center.y - 5f * scale)
        cubicTo(
          center.x - 9f * scale,
          center.y + 16f * scale,
          center.x + 12f * scale,
          center.y + 16f * scale,
          center.x + 22f * scale,
          center.y - 9f * scale,
        )
        cubicTo(
          center.x + 11f * scale,
          center.y + 5f * scale,
          center.x - 7f * scale,
          center.y + 4f * scale,
          center.x - 20f * scale,
          center.y - 5f * scale,
        )
        close()
      }
    drawPath(
      path = path,
      brush =
        Brush.linearGradient(
          colors = listOf(bodyLight, bodyMid, bodyShadow),
          start = Offset(center.x - 14f * scale, center.y - 7f * scale),
          end = Offset(center.x + 14f * scale, center.y + 14f * scale),
        ),
    )
    drawPath(
      path = path,
      color = outlineColor.copy(alpha = 0.55f),
      style = Stroke(width = 1.6f * scale, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
    drawCircle(
      color = Color(0xFF5D4037),
      radius = 2.4f * scale,
      center = Offset(center.x + 22f * scale, center.y - 9f * scale),
    )
  }
}

internal fun DrawScope.drawScenarioBackdropProps(
  scenario: MonkeyScenarioId,
  center: Offset,
  u: Float,
  animTime: Float,
  outline: Color,
) {
  when (scenario) {
    MonkeyScenarioId.JUNGLE_ACROBAT -> {
      val vineY = center.y - 102f * u
      val vinePath =
        Path().apply {
          moveTo(center.x - 155f * u, vineY - 10f * u)
          quadraticTo(center.x, vineY + 12f * u, center.x + 155f * u, vineY - 14f * u)
        }
      drawPath(
        path = vinePath,
        color = Color(0xFF1B5E20).copy(alpha = 0.42f),
        style = Stroke(width = 10f * u, cap = StrokeCap.Round),
      )
      drawPath(
        path = vinePath,
        color = Color(0xFF2E7D32),
        style = Stroke(width = 7.5f * u, cap = StrokeCap.Round),
      )
      listOf(-90f, -32f, 52f, 108f).forEachIndexed { idx, xOff ->
        val lx = center.x + xOff * u
        val ly = vineY + (if (idx % 2 == 0) 3f else -4f) * u
        rotate(degrees = if (idx % 2 == 0) 25f else -25f, pivot = Offset(lx, ly)) {
          drawOval(
            brush =
              Brush.linearGradient(
                colors = listOf(Color(0xFF81C784), Color(0xFF388E3C)),
                start = Offset(lx - 11f * u, ly - 5f * u),
                end = Offset(lx + 11f * u, ly + 5f * u),
              ),
            topLeft = Offset(lx - 11f * u, ly - 5f * u),
            size = Size(22f * u, 10f * u),
          )
        }
      }
    }

    MonkeyScenarioId.TROPICAL_DISCO -> {
      val ballCenter = Offset(center.x, center.y - 106f * u)
      drawLine(
        color = Color(0xFFCFD8DC),
        start = Offset(ballCenter.x, center.y - 138f * u),
        end = ballCenter,
        strokeWidth = 2.4f * u,
      )
      val beamColors =
        listOf(Color(0x45FF4081), Color(0x4500E5FF), Color(0x45FFEA00), Color(0x4569F0AE))
      beamColors.forEachIndexed { i, col ->
        val angle = (animTime * 45f + i * 90f) % 360f
        val rad = angle * (PI / 180.0)
        drawLine(
          brush =
            Brush.linearGradient(
              colors = listOf(col, Color.Transparent),
              start = ballCenter,
              end =
                Offset(
                  ballCenter.x + (cos(rad) * 120f * u).toFloat(),
                  ballCenter.y + (sin(rad) * 120f * u).toFloat(),
                ),
            ),
          start = ballCenter,
          end =
            Offset(
              ballCenter.x + (cos(rad) * 120f * u).toFloat(),
              ballCenter.y + (sin(rad) * 120f * u).toFloat(),
            ),
          strokeWidth = 12f * u,
          cap = StrokeCap.Round,
        )
      }
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(Color(0xFFFFFFFF), Color(0xFFB0BEC5), Color(0xFF607D8B)),
            center = Offset(ballCenter.x - 5f * u, ballCenter.y - 5f * u),
            radius = 22f * u,
          ),
        radius = 18f * u,
        center = ballCenter,
      )
      drawCircle(
        color = outline.copy(alpha = 0.45f),
        radius = 18f * u,
        center = ballCenter,
        style = Stroke(width = 1.6f * u),
      )
    }

    MonkeyScenarioId.YOGA_ZEN -> {
      val pulse = 1f + 0.06f * sin(animTime * 2.4f)
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(Color(0x4080CBC4), Color(0x16B2DFDB), Color.Transparent),
            center = Offset(center.x, center.y + 4f * u),
            radius = 108f * u * pulse,
          ),
        radius = 108f * u * pulse,
        center = Offset(center.x, center.y + 4f * u),
      )
    }

    MonkeyScenarioId.ZOOMIES_DASH -> {
      val shift = ((animTime * 220f) % 40f) * u
      listOf(-46f, -16f, 14f, 42f).forEachIndexed { idx, yOff ->
        val xStart = center.x - 125f * u + (idx % 2) * 16f * u + shift * 0.4f
        drawLine(
          brush =
            Brush.horizontalGradient(
              colors = listOf(Color.Transparent, Color(0x99FFFFFF), Color.Transparent),
              startX = xStart,
              endX = xStart + 42f * u,
            ),
          start = Offset(xStart, center.y + yOff * u),
          end = Offset(xStart + 42f * u, center.y + yOff * u),
          strokeWidth = 3.2f * u,
          cap = StrokeCap.Round,
        )
      }
    }

    MonkeyScenarioId.PARTY_KING -> {
      val confettiColors =
        listOf(Color(0xFFFF5252), Color(0xFFFFD740), Color(0xFF40C4FF), Color(0xFF69F0AE))
      for (i in 0 until 10) {
        val x = center.x + ((-110 + i * 24) * u)
        val fall = ((animTime * 55f + i * 31f) % 200f) - 105f
        val y = center.y + fall * u
        rotate(degrees = animTime * 90f + i * 35f, pivot = Offset(x, y)) {
          drawRoundRect(
            color = confettiColors[i % confettiColors.size],
            topLeft = Offset(x - 4.5f * u, y - 2.5f * u),
            size = Size(9f * u, 5f * u),
            cornerRadius = CornerRadius(2f * u),
          )
        }
      }
    }

    else -> Unit
  }
}

internal fun DrawScope.drawScenarioHeadAccessory(
  scenario: MonkeyScenarioId,
  timePeriod: TimePeriod,
  isPreviewing: Boolean,
  facingSign: Float = 1f,
  headCenter: Offset,
  u: Float,
  animTime: Float,
  outline: Color,
  lighting: HeroLighting,
) {
  if (timePeriod == TimePeriod.LATE_NIGHT && !isPreviewing) {
    drawSleepyNightcap(
      headCenter = headCenter,
      u = u,
      animTime = animTime,
      facingSign = facingSign,
      outline = outline,
      lighting = lighting,
    )
    return
  }

  val rimHighlight = lighting.rimLightColor.copy(alpha = (lighting.rimLightAlpha * 0.45f).coerceIn(0.15f, 0.45f))
  val tintMix = lighting.ambientTint
  val tintAmount = lighting.ambientTintAlpha * 0.55f

  when (scenario) {
    MonkeyScenarioId.COOL_SHADES -> {
      val lensY = headCenter.y - 3f * u
      val leftLens = Offset(headCenter.x - 21f * u, lensY)
      val rightLens = Offset(headCenter.x + 21f * u, lensY)
      listOf(leftLens, rightLens).forEach { lens ->
        drawRoundRect(
          color = Color(0x30000000),
          topLeft = Offset(lens.x - 17f * u, lens.y - 8f * u),
          size = Size(34f * u, 22f * u),
          cornerRadius = CornerRadius(9f * u),
        )
      }
      drawLine(
        color = Color(0xFF1E293B),
        start = Offset(leftLens.x + 12f * u, lensY - 4f * u),
        end = Offset(rightLens.x - 12f * u, lensY - 4f * u),
        strokeWidth = 4.2f * u,
        cap = StrokeCap.Round,
      )
      listOf(leftLens, rightLens).forEach { lens ->
        drawRoundRect(
          brush =
            Brush.linearGradient(
              colors = listOf(Color(0xFF334155), Color(0xFF0F172A)),
              start = Offset(lens.x - 15f * u, lens.y - 11f * u),
              end = Offset(lens.x + 15f * u, lens.y + 11f * u),
            ),
          topLeft = Offset(lens.x - 17f * u, lens.y - 11f * u),
          size = Size(34f * u, 22f * u),
          cornerRadius = CornerRadius(9f * u),
        )
        drawRoundRect(
          color = lerp(Color(0xFF38BDF8), lighting.rimLightColor, 0.35f),
          topLeft = Offset(lens.x - 17f * u, lens.y - 11f * u),
          size = Size(34f * u, 22f * u),
          cornerRadius = CornerRadius(9f * u),
          style = Stroke(width = 1.9f * u),
        )
        drawLine(
          color = Color(0x88FFFFFF),
          start = Offset(lens.x - 9f * u, lens.y - 5f * u),
          end = Offset(lens.x - 1f * u, lens.y + 4f * u),
          strokeWidth = 3f * u,
          cap = StrokeCap.Round,
        )
      }
    }

    MonkeyScenarioId.TEATIME_DETECTIVE -> {
      val capY = headCenter.y - 40f * u
      drawOval(
        color = Color(0x361E100C),
        topLeft = Offset(headCenter.x - 40f * u, capY - 2f * u),
        size = Size(80f * u, 12f * u),
      )
      val capMain = lerp(Color(0xFF8D6E63), tintMix, tintAmount)
      val capDark = lerp(Color(0xFF5D4037), tintMix, tintAmount)
      drawArc(
        brush =
          Brush.radialGradient(
            colors = listOf(lerp(capMain, lighting.rimLightColor, 0.18f), capMain, capDark),
            center = Offset(headCenter.x + lighting.rimDirection.x * 16f * u, capY - 12f * u),
            radius = 44f * u,
          ),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(headCenter.x - 36f * u, capY - 24f * u),
        size = Size(72f * u, 48f * u),
      )
      drawOval(
        brush =
          Brush.verticalGradient(
            colors = listOf(capMain, capDark),
            startY = capY - 5f * u,
            endY = capY + 7f * u,
          ),
        topLeft = Offset(headCenter.x - 43f * u, capY - 5f * u),
        size = Size(86f * u, 12f * u),
      )
      drawOval(
        color = outline.copy(alpha = 0.45f),
        topLeft = Offset(headCenter.x - 43f * u, capY - 5f * u),
        size = Size(86f * u, 12f * u),
        style = Stroke(width = 1.5f * u),
      )
    }

    MonkeyScenarioId.CHEF_BANANINI -> {
      val hatBaseY = headCenter.y - 40f * u
      val whiteLit = lerp(Color(0xFFFFFFFF), lighting.rimLightColor, 0.20f)
      val whiteMid = lerp(Color(0xFFF5F3EF), tintMix, tintAmount * 0.7f)
      val whiteShade = lerp(Color(0xFFD6CEC6), tintMix, tintAmount * 0.85f)

      drawOval(
        color = Color(0x322A1812),
        topLeft = Offset(headCenter.x - 29f * u, hatBaseY - 1f * u),
        size = Size(58f * u, 9f * u),
      )

      val leftPuff = Offset(headCenter.x - 14f * u, hatBaseY - 22f * u)
      val rightPuff = Offset(headCenter.x + 14f * u, hatBaseY - 22f * u)
      val topPuff = Offset(headCenter.x, hatBaseY - 28f * u)

      listOf(leftPuff to 18f * u, rightPuff to 18f * u, topPuff to 21f * u).forEach { (c, r) ->
        drawCircle(
          brush =
            Brush.radialGradient(
              colors = listOf(whiteLit, whiteMid, whiteShade),
              center = Offset(c.x + lighting.rimDirection.x * r * 0.35f, c.y + lighting.rimDirection.y * r * 0.35f),
              radius = r * 1.15f,
            ),
          radius = r,
          center = c,
        )
        drawCircle(
          color = outline.copy(alpha = 0.36f),
          radius = r,
          center = c,
          style = Stroke(width = 1.5f * u),
        )
      }

      drawRoundRect(
        brush =
          Brush.verticalGradient(
            colors = listOf(whiteLit, whiteMid, whiteShade),
            startY = hatBaseY - 15f * u,
            endY = hatBaseY + 6f * u,
          ),
        topLeft = Offset(headCenter.x - 26f * u, hatBaseY - 15f * u),
        size = Size(52f * u, 21f * u),
        cornerRadius = CornerRadius(7f * u),
      )
      listOf(-12f, 0f, 12f).forEach { px ->
        drawLine(
          color = whiteShade.copy(alpha = 0.65f),
          start = Offset(headCenter.x + px * u, hatBaseY - 12f * u),
          end = Offset(headCenter.x + px * u, hatBaseY + 3f * u),
          strokeWidth = 1.5f * u,
          cap = StrokeCap.Round,
        )
      }
      drawRoundRect(
        color = outline.copy(alpha = 0.40f),
        topLeft = Offset(headCenter.x - 26f * u, hatBaseY - 15f * u),
        size = Size(52f * u, 21f * u),
        cornerRadius = CornerRadius(7f * u),
        style = Stroke(width = 1.6f * u),
      )
    }

    MonkeyScenarioId.PARTY_KING -> {
      val crownY = headCenter.y - 42f * u
      drawOval(
        color = Color(0x3224130A),
        topLeft = Offset(headCenter.x - 28f * u, crownY + 2f * u),
        size = Size(56f * u, 8f * u),
      )
      val goldLight = lerp(Color(0xFFFFE57F), lighting.rimLightColor, 0.25f)
      val goldMid = lerp(Color(0xFFFFCA28), tintMix, tintAmount * 0.45f)
      val goldDeep = lerp(Color(0xFFE69A00), tintMix, tintAmount * 0.55f)
      val crown =
        Path().apply {
          moveTo(headCenter.x - 27f * u, crownY + 6f * u)
          lineTo(headCenter.x - 30f * u, crownY - 21f * u)
          lineTo(headCenter.x - 12f * u, crownY - 7f * u)
          lineTo(headCenter.x, crownY - 26f * u)
          lineTo(headCenter.x + 12f * u, crownY - 7f * u)
          lineTo(headCenter.x + 30f * u, crownY - 21f * u)
          lineTo(headCenter.x + 27f * u, crownY + 6f * u)
          close()
        }
      drawPath(
        path = crown,
        brush =
          Brush.linearGradient(
            colors = listOf(goldLight, goldMid, goldDeep),
            start = Offset(headCenter.x - 22f * u, crownY - 24f * u),
            end = Offset(headCenter.x + 22f * u, crownY + 6f * u),
          ),
      )
      drawPath(
        path = crown,
        color = outline.copy(alpha = 0.48f),
        style = Stroke(width = 1.7f * u, cap = StrokeCap.Round, join = StrokeJoin.Round),
      )
      drawCircle(color = Color(0xFFFF5252), radius = 4.2f * u, center = Offset(headCenter.x, crownY - 7f * u))
      drawCircle(color = Color(0xAAFFFFFF), radius = 1.5f * u, center = Offset(headCenter.x - 1.2f * u, crownY - 8.2f * u))
      drawCircle(color = Color(0xFF40C4FF), radius = 3.2f * u, center = Offset(headCenter.x - 14f * u, crownY - 2f * u))
      drawCircle(color = Color(0xFF69F0AE), radius = 3.2f * u, center = Offset(headCenter.x + 14f * u, crownY - 2f * u))
      drawCircle(color = rimHighlight, radius = 2.2f * u, center = Offset(headCenter.x, crownY - 24f * u))
    }

    MonkeyScenarioId.BUBBLEGUM_POP -> {
      val cycle = (animTime * 0.45f) % 1f
      val mouthPos = Offset(headCenter.x + 4f * u, headCenter.y + 22f * u)
      if (cycle < 0.85f) {
        val radius = (7f + cycle * 26f) * u
        val bubbleCenter = Offset(mouthPos.x + radius * 0.4f, mouthPos.y + radius * 0.25f)
        drawCircle(
          brush =
            Brush.radialGradient(
              colors = listOf(Color(0x99FCE4EC), Color(0xD6F48FB1), Color(0xE8EC407A)),
              center = Offset(bubbleCenter.x - radius * 0.3f, bubbleCenter.y - radius * 0.3f),
              radius = radius * 1.1f,
            ),
          radius = radius,
          center = bubbleCenter,
        )
        drawCircle(
          color = Color(0xFFF06292).copy(alpha = 0.72f),
          radius = radius,
          center = bubbleCenter,
          style = Stroke(width = 1.6f * u),
        )
        drawCircle(
          color = Color(0xCCFFFFFF),
          radius = radius * 0.22f,
          center = Offset(bubbleCenter.x - radius * 0.35f, bubbleCenter.y - radius * 0.35f),
        )
      } else {
        for (i in 0 until 6) {
          val a = i * 60.0 * (PI / 180.0)
          drawLine(
            color = Color(0xFFF06292),
            start = Offset(mouthPos.x + (cos(a) * 12f * u).toFloat(), mouthPos.y + (sin(a) * 12f * u).toFloat()),
            end = Offset(mouthPos.x + (cos(a) * 28f * u).toFloat(), mouthPos.y + (sin(a) * 28f * u).toFloat()),
            strokeWidth = 2.8f * u,
            cap = StrokeCap.Round,
          )
        }
      }
    }

    else -> Unit
  }
}

private fun DrawScope.drawSleepyNightcap(
  headCenter: Offset,
  u: Float,
  animTime: Float,
  facingSign: Float,
  outline: Color,
  lighting: HeroLighting,
) {
  val capBaseY = headCenter.y - 38f * u
  // Soft forehead shadow
  drawOval(
    color = Color(0x36120B24),
    topLeft = Offset(headCenter.x - 35f * u, capBaseY - 1f * u),
    size = Size(70f * u, 10f * u),
  )

  val sway = sin(animTime * 1.5f) * 3.5f * u
  val tipPos = Offset(headCenter.x - 42f * u, capBaseY - 10f * u + sway)

  val capLight = lerp(Color(0xFF8B7CE8), lighting.rimLightColor, 0.28f)
  val capMid = Color(0xFF5E4DB2)
  val capDeep = Color(0xFF3A2E7A)

  val capPath =
    Path().apply {
      moveTo(headCenter.x - 33f * u, capBaseY + 2f * u)
      cubicTo(
        headCenter.x - 28f * u,
        capBaseY - 34f * u,
        headCenter.x + 22f * u,
        capBaseY - 36f * u,
        headCenter.x + 33f * u,
        capBaseY + 2f * u,
      )
      quadraticTo(headCenter.x, capBaseY - 4f * u, headCenter.x - 33f * u, capBaseY + 2f * u)
      close()
    }
  val tailPath =
    Path().apply {
      moveTo(headCenter.x - 14f * u, capBaseY - 24f * u)
      quadraticTo(headCenter.x - 42f * u, capBaseY - 32f * u, tipPos.x, tipPos.y)
      quadraticTo(headCenter.x - 34f * u, capBaseY - 14f * u, headCenter.x - 26f * u, capBaseY - 8f * u)
      close()
    }
  drawPath(
    path = tailPath,
    brush = Brush.linearGradient(colors = listOf(capMid, capDeep), start = headCenter, end = tipPos),
  )
  drawPath(path = tailPath, color = outline.copy(alpha = 0.45f), style = Stroke(width = 1.5f * u))

  drawPath(
    path = capPath,
    brush =
      Brush.radialGradient(
        colors = listOf(capLight, capMid, capDeep),
        center = Offset(headCenter.x + 6f * u, capBaseY - 16f * u),
        radius = 44f * u,
      ),
  )
  drawPath(path = capPath, color = outline.copy(alpha = 0.45f), style = Stroke(width = 1.5f * u))

  // Soft cream fluffy brim band
  drawRoundRect(
    brush = Brush.verticalGradient(colors = listOf(Color(0xFFFDFBFF), Color(0xFFDCD6F7))),
    topLeft = Offset(headCenter.x - 35f * u, capBaseY - 5f * u),
    size = Size(70f * u, 11f * u),
    cornerRadius = CornerRadius(6f * u),
  )
  drawRoundRect(
    color = outline.copy(alpha = 0.40f),
    topLeft = Offset(headCenter.x - 35f * u, capBaseY - 5f * u),
    size = Size(70f * u, 11f * u),
    cornerRadius = CornerRadius(6f * u),
    style = Stroke(width = 1.4f * u),
  )

  // Fluffy pom-pom on drooping cap tip
  drawCircle(
    brush =
      Brush.radialGradient(
        colors = listOf(Color(0xFFFFFFFF), Color(0xFFDCD6F7)),
        center = Offset(tipPos.x - 2f * u, tipPos.y - 2f * u),
        radius = 9f * u,
      ),
    radius = 8.5f * u,
    center = tipPos,
  )
  drawCircle(
    color = outline.copy(alpha = 0.38f),
    radius = 8.5f * u,
    center = tipPos,
    style = Stroke(width = 1.3f * u),
  )

  // Floating sleepy zZ sparkles
  val drift = (animTime * 0.35f) % 1f
  listOf(0f, 0.45f).forEachIndexed { idx, offset ->
    val t = (drift + offset) % 1f
    val zx = headCenter.x + (38f + idx * 14f + t * 8f) * u
    val zy = headCenter.y - (26f + idx * 12f + t * 24f) * u
    val s = (5.5f + idx * 2f) * u
    val dir = if (facingSign < 0f) -1f else 1f
    val alpha = (1f - t) * 0.85f
    val zPath =
      Path().apply {
        moveTo(zx - s * 0.5f * dir, zy - s * 0.5f)
        lineTo(zx + s * 0.5f * dir, zy - s * 0.5f)
        lineTo(zx - s * 0.5f * dir, zy + s * 0.5f)
        lineTo(zx + s * 0.5f * dir, zy + s * 0.5f)
      }
    drawPath(
      path = zPath,
      color = Color(0xFFE0D7FF).copy(alpha = alpha),
      style = Stroke(width = 2.0f * u, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
  }
}

internal fun DrawScope.drawScenarioForegroundProps(
  scenario: MonkeyScenarioId,
  timePeriod: TimePeriod,
  isPreviewing: Boolean,
  center: Offset,
  rightHand: Offset,
  leftHand: Offset,
  u: Float,
  animTime: Float,
  outline: Color,
  lighting: HeroLighting,
) {
  if (timePeriod == TimePeriod.LATE_NIGHT && !isPreviewing) {
    // Cozy glowing star night-light held gently in paws
    val starCenter = Offset(center.x, center.y + 34f * u)
    val glowPulse = 1f + 0.08f * sin(animTime * 2f)
    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(Color(0x66FFE082), Color(0x22C4B5FD), Color.Transparent),
          center = starCenter,
          radius = 28f * u * glowPulse,
        ),
      radius = 28f * u * glowPulse,
      center = starCenter,
    )
    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(Color(0xFFFFF8E1), Color(0xFFFFD54F), Color(0xFFF59E0B)),
          center = Offset(starCenter.x - 4f * u, starCenter.y - 4f * u),
          radius = 16f * u,
        ),
      radius = 14f * u,
      center = starCenter,
    )
    drawCircle(
      color = outline.copy(alpha = 0.40f),
      radius = 14f * u,
      center = starCenter,
      style = Stroke(width = 1.4f * u),
    )
    return
  }

  when (scenario) {
    MonkeyScenarioId.BANANA_LUNCH -> {
      val arc1 = sin(animTime * 4.5f) * 22f * u
      val arc2 = cos(animTime * 4.5f) * 22f * u
      drawBanana(
        center = Offset(rightHand.x + 8f * u, rightHand.y - 22f * u - arc1),
        scale = u * 0.88f,
        rotationDeg = animTime * 120f,
        outlineColor = outline,
        lighting = lighting,
      )
      drawBanana(
        center = Offset(leftHand.x - 8f * u, leftHand.y - 28f * u + arc2),
        scale = u * 0.84f,
        rotationDeg = -animTime * 110f,
        outlineColor = outline,
        lighting = lighting,
      )
    }

    MonkeyScenarioId.TEATIME_DETECTIVE -> {
      val glassCenter = Offset(rightHand.x + 12f * u, rightHand.y - 16f * u)
      drawLine(
        color = Color(0xFF5D4037),
        start = rightHand,
        end = glassCenter,
        strokeWidth = 5f * u,
        cap = StrokeCap.Round,
      )
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(Color(0x99E0F7FA), Color(0x5580DEEA)),
            center = Offset(glassCenter.x - 5f * u, glassCenter.y - 5f * u),
            radius = 17f * u,
          ),
        radius = 17f * u,
        center = glassCenter,
      )
      drawCircle(
        color = lerp(Color(0xFFFFCA28), lighting.rimLightColor, 0.25f),
        radius = 17f * u,
        center = glassCenter,
        style = Stroke(width = 3.8f * u),
      )
    }

    MonkeyScenarioId.MORNING_COFFEE -> {
      val mugPos = Offset(rightHand.x + 4f * u, rightHand.y - 4f * u)
      val mugLight = lerp(Color(0xFF8D6E63), lighting.rimLightColor, 0.2f)
      val mugDark = lerp(Color(0xFF5D4037), lighting.ambientTint, lighting.ambientTintAlpha * 0.5f)
      drawRoundRect(
        brush =
          Brush.linearGradient(
            colors = listOf(mugLight, mugDark),
            start = Offset(mugPos.x - 12f * u, mugPos.y - 12f * u),
            end = Offset(mugPos.x + 12f * u, mugPos.y + 10f * u),
          ),
        topLeft = Offset(mugPos.x - 12f * u, mugPos.y - 12f * u),
        size = Size(24f * u, 22f * u),
        cornerRadius = CornerRadius(6f * u),
      )
      drawRoundRect(
        color = outline.copy(alpha = 0.5f),
        topLeft = Offset(mugPos.x - 12f * u, mugPos.y - 12f * u),
        size = Size(24f * u, 22f * u),
        cornerRadius = CornerRadius(6f * u),
        style = Stroke(width = 1.6f * u),
      )
      val steamShift = (animTime * 18f) % 16f
      listOf(-4f, 4f).forEach { xOff ->
        drawLine(
          color = Color(0x99FFFFFF),
          start = Offset(mugPos.x + xOff * u, mugPos.y - 15f * u - steamShift * 0.35f * u),
          end = Offset(mugPos.x + (xOff + 2.5f) * u, mugPos.y - 27f * u - steamShift * 0.35f * u),
          strokeWidth = 2.3f * u,
          cap = StrokeCap.Round,
        )
      }
    }

    MonkeyScenarioId.CHEF_BANANINI -> {
      val panCenter = Offset(rightHand.x + 20f * u, rightHand.y - 2f * u)
      drawLine(
        color = Color(0xFF37474F),
        start = rightHand,
        end = panCenter,
        strokeWidth = 4.8f * u,
        cap = StrokeCap.Round,
      )
      drawOval(
        brush =
          Brush.verticalGradient(
            colors = listOf(Color(0xFF455A64), Color(0xFF1C262B)),
            startY = panCenter.y - 6f * u,
            endY = panCenter.y + 6f * u,
          ),
        topLeft = Offset(panCenter.x - 19f * u, panCenter.y - 6f * u),
        size = Size(38f * u, 12f * u),
      )
      val flipHeight = abs(sin(animTime * 3.5f)) * 38f * u
      val pancakeCenter = Offset(panCenter.x, panCenter.y - 12f * u - flipHeight)
      rotate(degrees = animTime * 180f, pivot = pancakeCenter) {
        drawOval(
          brush =
            Brush.radialGradient(
              colors = listOf(Color(0xFFFFD180), Color(0xFFE6933A)),
              center = Offset(pancakeCenter.x - 3f * u, pancakeCenter.y - 2f * u),
              radius = 15f * u,
            ),
          topLeft = Offset(pancakeCenter.x - 12f * u, pancakeCenter.y - 3.5f * u),
          size = Size(24f * u, 7f * u),
        )
      }
    }

    MonkeyScenarioId.STAR_GAZER -> {
      val start = Offset(rightHand.x - 5f * u, rightHand.y + 3f * u)
      val end = Offset(rightHand.x + 36f * u, rightHand.y - 30f * u)
      drawLine(
        brush =
          Brush.linearGradient(
            colors = listOf(Color(0xFFFFD54F), Color(0xFFF59E0B)),
            start = start,
            end = end,
          ),
        start = start,
        end = end,
        strokeWidth = 9.5f * u,
        cap = StrokeCap.Round,
      )
      drawLine(
        color = outline.copy(alpha = 0.52f),
        start = start,
        end = end,
        strokeWidth = 1.6f * u,
        cap = StrokeCap.Round,
      )
      val starPos = Offset(end.x + 15f * u, end.y - 12f * u)
      val twinkle = 0.75f + 0.25f * sin(animTime * 5f)
      drawCircle(color = Color(0x55FFF59D), radius = 10f * u * twinkle, center = starPos)
      drawCircle(color = Color(0xFFFFF9C4), radius = 5f * u * twinkle, center = starPos)
    }

    else -> Unit
  }
}

internal fun DrawScope.drawWoodenStairsAndPeel(
  center: Offset,
  u: Float,
  progress: Float,
  outline: Color,
) {
  val stepWidth = 48f * u
  val baseLeftX = center.x - 104f * u
  val baseBottomY = center.y + 84f * u

  val stairWood = Color(0xFFA16B3A)
  val stairTread = Color(0xFFD79E63)
  val stairShadow = Color(0xFF7A4D26)

  for (step in 0 until 4) {
    val stepLeft = baseLeftX + step * stepWidth
    val stepTop = center.y + (70f - step * 18f) * u
    val stepHeight = baseBottomY - stepTop

    drawRoundRect(
      color = if (step % 2 == 0) stairWood else stairShadow,
      topLeft = Offset(stepLeft, stepTop),
      size = Size(stepWidth + 4f * u, stepHeight),
      cornerRadius = CornerRadius(4f * u),
    )
    drawRoundRect(
      color = outline.copy(alpha = 0.55f),
      topLeft = Offset(stepLeft, stepTop),
      size = Size(stepWidth + 4f * u, stepHeight),
      cornerRadius = CornerRadius(4f * u),
      style = Stroke(width = 1.8f * u),
    )

    drawRoundRect(
      color = stairTread,
      topLeft = Offset(stepLeft - 3f * u, stepTop - 4f * u),
      size = Size(stepWidth + 10f * u, 8f * u),
      cornerRadius = CornerRadius(4f * u),
    )
    drawRoundRect(
      color = outline.copy(alpha = 0.55f),
      topLeft = Offset(stepLeft - 3f * u, stepTop - 4f * u),
      size = Size(stepWidth + 10f * u, 8f * u),
      cornerRadius = CornerRadius(4f * u),
      style = Stroke(width = 1.6f * u),
    )
  }

  val topStepCenter = Offset(baseLeftX + 3.5f * stepWidth, center.y + (70f - 3f * 18f) * u - 7f * u)
  val peelPos =
    if (progress < 0.54f) {
      topStepCenter
    } else {
      val airT = ((progress - 0.54f) / 0.36f).coerceIn(0f, 1f)
      Offset(
        topStepCenter.x + airT * 46f * u,
        topStepCenter.y - sin(airT * PI.toFloat()) * 58f * u + airT * 24f * u,
      )
    }
  val peelRot = if (progress < 0.54f) 0f else (progress - 0.54f) * 720f

  rotate(degrees = peelRot, pivot = peelPos) {
    val peelPath =
      Path().apply {
        moveTo(peelPos.x - 12f * u, peelPos.y + 4f * u)
        quadraticTo(peelPos.x - 4f * u, peelPos.y - 9f * u, peelPos.x, peelPos.y - 2f * u)
        quadraticTo(peelPos.x + 5f * u, peelPos.y - 10f * u, peelPos.x + 13f * u, peelPos.y + 4f * u)
        quadraticTo(peelPos.x, peelPos.y + 1f * u, peelPos.x - 12f * u, peelPos.y + 4f * u)
        close()
      }
    drawPath(path = peelPath, color = Color(0xFFFFD54F))
    drawPath(path = peelPath, color = outline.copy(alpha = 0.6f), style = Stroke(width = 1.6f * u, cap = StrokeCap.Round))
  }
}

internal fun DrawScope.drawDizzyStars(
  headCenter: Offset,
  u: Float,
  progress: Float,
  outline: Color,
) {
  for (i in 0 until 3) {
    val angle = progress * 14f + i * (2f * PI.toFloat() / 3f)
    val starCenter =
      Offset(
        headCenter.x + cos(angle) * 38f * u,
        headCenter.y - 50f * u + sin(angle) * 9f * u,
      )
    drawCircle(color = Color(0xFFFFD54F), radius = 5.5f * u, center = starCenter)
    drawCircle(color = outline.copy(alpha = 0.55f), radius = 5.5f * u, center = starCenter, style = Stroke(width = 1.4f * u))
  }
}
