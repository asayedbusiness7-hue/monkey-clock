package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.model.MonkeyScenarioId
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal fun DrawScope.drawBanana(
  center: Offset,
  scale: Float,
  rotationDeg: Float,
  outlineColor: Color,
) {
  rotate(degrees = rotationDeg, pivot = center) {
    val path =
      Path().apply {
        moveTo(center.x - 22f * scale, center.y - 6f * scale)
        cubicTo(
          center.x - 10f * scale,
          center.y + 18f * scale,
          center.x + 14f * scale,
          center.y + 18f * scale,
          center.x + 24f * scale,
          center.y - 10f * scale,
        )
        cubicTo(
          center.x + 12f * scale,
          center.y + 6f * scale,
          center.x - 8f * scale,
          center.y + 5f * scale,
          center.x - 22f * scale,
          center.y - 6f * scale,
        )
        close()
      }
    drawPath(path = path, color = Color(0xFFFFD54F))
    drawPath(
      path = path,
      color = outlineColor,
      style = Stroke(width = 2.4f * scale, cap = StrokeCap.Round),
    )
    // Stem tip
    drawCircle(
      color = Color(0xFF5D4037),
      radius = 2.8f * scale,
      center = Offset(center.x + 24f * scale, center.y - 10f * scale),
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
      // Overhead jungle vine
      val vineY = center.y - 125f * u
      val vinePath =
        Path().apply {
          moveTo(center.x - 170f * u, vineY - 12f * u)
          quadraticTo(center.x, vineY + 14f * u, center.x + 170f * u, vineY - 16f * u)
        }
      drawPath(
        path = vinePath,
        color = Color(0xFF2E7D32),
        style = Stroke(width = 9f * u, cap = StrokeCap.Round),
      )
      // Vine leaves
      listOf(-95f, -35f, 55f, 115f).forEachIndexed { idx, xOff ->
        val lx = center.x + xOff * u
        val ly = vineY + (if (idx % 2 == 0) 3f else -4f) * u
        rotate(degrees = if (idx % 2 == 0) 25f else -25f, pivot = Offset(lx, ly)) {
          drawOval(
            color = Color(0xFF66BB6A),
            topLeft = Offset(lx - 12f * u, ly - 5f * u),
            size = Size(24f * u, 10f * u),
          )
        }
      }
    }

    MonkeyScenarioId.TROPICAL_DISCO -> {
      // Hanging disco ball & colorful rays
      val ballCenter = Offset(center.x, center.y - 134f * u)
      drawLine(
        color = Color(0xFFB0BEC5),
        start = Offset(ballCenter.x, center.y - 180f * u),
        end = ballCenter,
        strokeWidth = 3f * u,
      )
      val beamColors =
        listOf(Color(0x55FF4081), Color(0x5500E5FF), Color(0x55FFEA00), Color(0x5569F0AE))
      beamColors.forEachIndexed { i, col ->
        val angle = (animTime * 45f + i * 90f) % 360f
        val rad = angle * (PI / 180.0)
        drawLine(
          color = col,
          start = ballCenter,
          end =
            Offset(
              ballCenter.x + (cos(rad) * 140f * u).toFloat(),
              ballCenter.y + (sin(rad) * 140f * u).toFloat(),
            ),
          strokeWidth = 10f * u,
          cap = StrokeCap.Round,
        )
      }
      drawCircle(color = Color(0xFFE0E0E0), radius = 22f * u, center = ballCenter)
      drawCircle(
        color = Color(0xFFFFFFFF),
        radius = 8f * u,
        center = Offset(ballCenter.x - 6f * u, ballCenter.y - 6f * u),
      )
      drawCircle(
        color = outline,
        radius = 22f * u,
        center = ballCenter,
        style = Stroke(width = 2.5f * u),
      )
    }

    MonkeyScenarioId.YOGA_ZEN -> {
      // Glowing lotus zen aura rings behind monkey
      val pulse = 1f + 0.06f * sin(animTime * 2.4f)
      drawCircle(
        color = Color(0x3380CBC4),
        radius = 115f * u * pulse,
        center = Offset(center.x, center.y + 8f * u),
      )
      drawCircle(
        color = Color(0x44B2DFDB),
        radius = 88f * u * pulse,
        center = Offset(center.x, center.y + 8f * u),
      )
    }

    MonkeyScenarioId.ZOOMIES_DASH -> {
      // Comic speed lines
      val shift = ((animTime * 220f) % 40f) * u
      listOf(-55f, -20f, 15f, 48f).forEachIndexed { idx, yOff ->
        val xStart = center.x - 140f * u + (idx % 2) * 18f * u + shift * 0.4f
        drawLine(
          color = Color(0x99FFFFFF),
          start = Offset(xStart, center.y + yOff * u),
          end = Offset(xStart + 42f * u, center.y + yOff * u),
          strokeWidth = 4f * u,
          cap = StrokeCap.Round,
        )
      }
    }

    MonkeyScenarioId.PARTY_KING -> {
      // Falling confetti pieces
      val confettiColors =
        listOf(Color(0xFFFF5252), Color(0xFFFFD740), Color(0xFF40C4FF), Color(0xFF69F0AE))
      for (i in 0 until 12) {
        val x = center.x + ((-130 + i * 24) * u)
        val fall = ((animTime * 55f + i * 31f) % 240f) - 120f
        val y = center.y + fall * u
        rotate(degrees = animTime * 90f + i * 35f, pivot = Offset(x, y)) {
          drawRoundRect(
            color = confettiColors[i % confettiColors.size],
            topLeft = Offset(x - 5f * u, y - 3f * u),
            size = Size(10f * u, 6f * u),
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
  headCenter: Offset,
  u: Float,
  animTime: Float,
  outline: Color,
) {
  when (scenario) {
    MonkeyScenarioId.COOL_SHADES -> {
      // Retro dark sunglasses
      val lensY = headCenter.y - 4f * u
      val leftLens = Offset(headCenter.x - 24f * u, lensY)
      val rightLens = Offset(headCenter.x + 24f * u, lensY)
      // Bridge
      drawLine(
        color = Color(0xFF1A1A1A),
        start = Offset(leftLens.x + 14f * u, lensY - 4f * u),
        end = Offset(rightLens.x - 14f * u, lensY - 4f * u),
        strokeWidth = 5f * u,
      )
      listOf(leftLens, rightLens).forEach { lens ->
        drawRoundRect(
          color = Color(0xFF1F2937),
          topLeft = Offset(lens.x - 18f * u, lens.y - 12f * u),
          size = Size(36f * u, 24f * u),
          cornerRadius = CornerRadius(7f * u),
        )
        drawRoundRect(
          color = Color(0xFF38BDF8),
          topLeft = Offset(lens.x - 18f * u, lens.y - 12f * u),
          size = Size(36f * u, 24f * u),
          cornerRadius = CornerRadius(7f * u),
          style = Stroke(width = 2.5f * u),
        )
        // Glint
        drawLine(
          color = Color(0x99FFFFFF),
          start = Offset(lens.x - 10f * u, lens.y - 6f * u),
          end = Offset(lens.x - 2f * u, lens.y + 4f * u),
          strokeWidth = 3f * u,
          cap = StrokeCap.Round,
        )
      }
    }

    MonkeyScenarioId.TEATIME_DETECTIVE -> {
      // Deerstalker detective cap
      val capY = headCenter.y - 46f * u
      drawArc(
        color = Color(0xFF8D6E63),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(headCenter.x - 38f * u, capY - 26f * u),
        size = Size(76f * u, 52f * u),
      )
      drawOval(
        color = Color(0xFF5D4037),
        topLeft = Offset(headCenter.x - 45f * u, capY - 4f * u),
        size = Size(90f * u, 13f * u),
      )
    }

    MonkeyScenarioId.CHEF_BANANINI -> {
      // Puffy white chef toque hat
      val hatBaseY = headCenter.y - 48f * u
      drawRoundRect(
        color = Color.White,
        topLeft = Offset(headCenter.x - 28f * u, hatBaseY - 18f * u),
        size = Size(56f * u, 24f * u),
        cornerRadius = CornerRadius(6f * u),
      )
      drawCircle(color = Color.White, radius = 22f * u, center = Offset(headCenter.x - 16f * u, hatBaseY - 26f * u))
      drawCircle(color = Color.White, radius = 25f * u, center = Offset(headCenter.x, hatBaseY - 32f * u))
      drawCircle(color = Color.White, radius = 22f * u, center = Offset(headCenter.x + 16f * u, hatBaseY - 26f * u))
      drawRoundRect(
        color = outline,
        topLeft = Offset(headCenter.x - 28f * u, hatBaseY - 18f * u),
        size = Size(56f * u, 24f * u),
        cornerRadius = CornerRadius(6f * u),
        style = Stroke(width = 2.4f * u),
      )
    }

    MonkeyScenarioId.PARTY_KING -> {
      // Golden royal crown
      val crownY = headCenter.y - 50f * u
      val crown =
        Path().apply {
          moveTo(headCenter.x - 30f * u, crownY + 6f * u)
          lineTo(headCenter.x - 34f * u, crownY - 24f * u)
          lineTo(headCenter.x - 14f * u, crownY - 8f * u)
          lineTo(headCenter.x, crownY - 30f * u)
          lineTo(headCenter.x + 14f * u, crownY - 8f * u)
          lineTo(headCenter.x + 34f * u, crownY - 24f * u)
          lineTo(headCenter.x + 30f * u, crownY + 6f * u)
          close()
        }
      drawPath(path = crown, color = Color(0xFFFFCA28))
      drawPath(path = crown, color = outline, style = Stroke(width = 2.8f * u, cap = StrokeCap.Round))
      drawCircle(color = Color(0xFFFF5252), radius = 4.5f * u, center = Offset(headCenter.x, crownY - 8f * u))
      drawCircle(color = Color(0xFF40C4FF), radius = 3.5f * u, center = Offset(headCenter.x - 16f * u, crownY - 2f * u))
      drawCircle(color = Color(0xFF69F0AE), radius = 3.5f * u, center = Offset(headCenter.x + 16f * u, crownY - 2f * u))
    }

    MonkeyScenarioId.BUBBLEGUM_POP -> {
      // Expanding & popping pink bubblegum bubble from mouth
      val cycle = (animTime * 0.45f) % 1f
      val mouthPos = Offset(headCenter.x + 4f * u, headCenter.y + 28f * u)
      if (cycle < 0.85f) {
        val radius = (8f + cycle * 34f) * u
        val bubbleCenter = Offset(mouthPos.x + radius * 0.4f, mouthPos.y + radius * 0.25f)
        drawCircle(color = Color(0xCCF48FB1), radius = radius, center = bubbleCenter)
        drawCircle(
          color = Color(0xFFF06292),
          radius = radius,
          center = bubbleCenter,
          style = Stroke(width = 2.5f * u),
        )
        drawCircle(
          color = Color(0xAAFFFFFF),
          radius = radius * 0.24f,
          center = Offset(bubbleCenter.x - radius * 0.35f, bubbleCenter.y - radius * 0.35f),
        )
      } else {
        // Comic POP burst lines
        for (i in 0 until 6) {
          val a = i * 60.0 * (PI / 180.0)
          drawLine(
            color = Color(0xFFF06292),
            start = Offset(mouthPos.x + (cos(a) * 14f * u).toFloat(), mouthPos.y + (sin(a) * 14f * u).toFloat()),
            end = Offset(mouthPos.x + (cos(a) * 32f * u).toFloat(), mouthPos.y + (sin(a) * 32f * u).toFloat()),
            strokeWidth = 3.5f * u,
            cap = StrokeCap.Round,
          )
        }
      }
    }

    else -> Unit
  }
}

internal fun DrawScope.drawScenarioForegroundProps(
  scenario: MonkeyScenarioId,
  center: Offset,
  rightHand: Offset,
  leftHand: Offset,
  u: Float,
  animTime: Float,
  outline: Color,
) {
  when (scenario) {
    MonkeyScenarioId.BANANA_LUNCH -> {
      // Juggling 2 bananas!
      val arc1 = sin(animTime * 4.5f) * 26f * u
      val arc2 = cos(animTime * 4.5f) * 26f * u
      drawBanana(
        center = Offset(rightHand.x + 8f * u, rightHand.y - 26f * u - arc1),
        scale = u * 0.95f,
        rotationDeg = animTime * 120f,
        outlineColor = outline,
      )
      drawBanana(
        center = Offset(leftHand.x - 8f * u, leftHand.y - 34f * u + arc2),
        scale = u * 0.9f,
        rotationDeg = -animTime * 110f,
        outlineColor = outline,
      )
    }

    MonkeyScenarioId.TEATIME_DETECTIVE -> {
      // Magnifying glass held in right hand
      val glassCenter = Offset(rightHand.x + 14f * u, rightHand.y - 18f * u)
      drawLine(
        color = Color(0xFF5D4037),
        start = rightHand,
        end = glassCenter,
        strokeWidth = 6f * u,
        cap = StrokeCap.Round,
      )
      drawCircle(color = Color(0x6680DEEA), radius = 20f * u, center = glassCenter)
      drawCircle(
        color = Color(0xFFFFCA28),
        radius = 20f * u,
        center = glassCenter,
        style = Stroke(width = 4.5f * u),
      )
    }

    MonkeyScenarioId.MORNING_COFFEE -> {
      // Coconut espresso mug + rising steam
      val mugPos = Offset(rightHand.x + 4f * u, rightHand.y - 4f * u)
      drawRoundRect(
        color = Color(0xFF6D4C41),
        topLeft = Offset(mugPos.x - 14f * u, mugPos.y - 14f * u),
        size = Size(28f * u, 26f * u),
        cornerRadius = CornerRadius(6f * u),
      )
      drawRoundRect(
        color = outline,
        topLeft = Offset(mugPos.x - 14f * u, mugPos.y - 14f * u),
        size = Size(28f * u, 26f * u),
        cornerRadius = CornerRadius(6f * u),
        style = Stroke(width = 2.5f * u),
      )
      // Steam wisps
      val steamShift = (animTime * 18f) % 16f
      listOf(-5f, 5f).forEach { xOff ->
        drawLine(
          color = Color(0xAAFFFFFF),
          start = Offset(mugPos.x + xOff * u, mugPos.y - 18f * u - steamShift * 0.4f * u),
          end = Offset(mugPos.x + (xOff + 3f) * u, mugPos.y - 32f * u - steamShift * 0.4f * u),
          strokeWidth = 2.8f * u,
          cap = StrokeCap.Round,
        )
      }
    }

    MonkeyScenarioId.CHEF_BANANINI -> {
      // Frying pan + flipping pancake
      val panCenter = Offset(rightHand.x + 24f * u, rightHand.y - 2f * u)
      drawLine(
        color = Color(0xFF37474F),
        start = rightHand,
        end = panCenter,
        strokeWidth = 6f * u,
        cap = StrokeCap.Round,
      )
      drawOval(
        color = Color(0xFF263238),
        topLeft = Offset(panCenter.x - 22f * u, panCenter.y - 7f * u),
        size = Size(44f * u, 14f * u),
      )
      val flipHeight = kotlin.math.abs(sin(animTime * 3.5f)) * 45f * u
      val pancakeCenter = Offset(panCenter.x, panCenter.y - 14f * u - flipHeight)
      rotate(degrees = animTime * 180f, pivot = pancakeCenter) {
        drawOval(
          color = Color(0xFFFFB74D),
          topLeft = Offset(pancakeCenter.x - 14f * u, pancakeCenter.y - 4f * u),
          size = Size(28f * u, 8f * u),
        )
      }
    }

    MonkeyScenarioId.STAR_GAZER -> {
      // Brass telescope held upward
      val start = Offset(rightHand.x - 6f * u, rightHand.y + 4f * u)
      val end = Offset(rightHand.x + 42f * u, rightHand.y - 36f * u)
      drawLine(
        color = Color(0xFFFFB300),
        start = start,
        end = end,
        strokeWidth = 12f * u,
        cap = StrokeCap.Round,
      )
      drawLine(
        color = outline,
        start = start,
        end = end,
        strokeWidth = 2.5f * u,
        cap = StrokeCap.Round,
      )
      // Twinkle star near telescope lens
      val starPos = Offset(end.x + 18f * u, end.y - 14f * u)
      val twinkle = 0.7f + 0.3f * sin(animTime * 5f)
      drawCircle(color = Color(0xFFFFF59D), radius = 6f * u * twinkle, center = starPos)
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
  val stepWidth = 54f * u
  val stepRise = 22f * u
  val baseLeftX = center.x - 118f * u
  val baseBottomY = center.y + 108f * u

  val stairWood = Color(0xFFA16B3A)
  val stairTread = Color(0xFFD79E63)
  val stairShadow = Color(0xFF7A4D26)

  // Draw 4 ascending wooden steps from left to right
  for (step in 0 until 4) {
    val stepLeft = baseLeftX + step * stepWidth
    val stepTop = center.y + (92f - step * 22f) * u
    val stepHeight = baseBottomY - stepTop

    // Vertical riser block
    drawRoundRect(
      color = if (step % 2 == 0) stairWood else stairShadow,
      topLeft = Offset(stepLeft, stepTop),
      size = Size(stepWidth + 4f * u, stepHeight),
      cornerRadius = CornerRadius(4f * u),
    )
    drawRoundRect(
      color = outline,
      topLeft = Offset(stepLeft, stepTop),
      size = Size(stepWidth + 4f * u, stepHeight),
      cornerRadius = CornerRadius(4f * u),
      style = Stroke(width = 2.4f * u),
    )

    // Top wooden plank tread
    drawRoundRect(
      color = stairTread,
      topLeft = Offset(stepLeft - 3f * u, stepTop - 5f * u),
      size = Size(stepWidth + 10f * u, 10f * u),
      cornerRadius = CornerRadius(4f * u),
    )
    drawRoundRect(
      color = outline,
      topLeft = Offset(stepLeft - 3f * u, stepTop - 5f * u),
      size = Size(stepWidth + 10f * u, 10f * u),
      cornerRadius = CornerRadius(4f * u),
      style = Stroke(width = 2.2f * u),
    )
  }

  // Sneaky banana peel on the 4th (top) step that launches when slipped!
  val topStepCenter = Offset(baseLeftX + 3.5f * stepWidth, center.y + (92f - 3f * 22f) * u - 8f * u)
  val peelPos =
    if (progress < 0.54f) {
      topStepCenter
    } else {
      val airT = ((progress - 0.54f) / 0.36f).coerceIn(0f, 1f)
      Offset(
        topStepCenter.x + airT * 52f * u,
        topStepCenter.y - sin(airT * PI.toFloat()) * 68f * u + airT * 30f * u,
      )
    }
  val peelRot = if (progress < 0.54f) 0f else (progress - 0.54f) * 720f

  rotate(degrees = peelRot, pivot = peelPos) {
    val peelPath =
      Path().apply {
        moveTo(peelPos.x - 14f * u, peelPos.y + 4f * u)
        quadraticTo(peelPos.x - 4f * u, peelPos.y - 10f * u, peelPos.x, peelPos.y - 2f * u)
        quadraticTo(peelPos.x + 6f * u, peelPos.y - 11f * u, peelPos.x + 15f * u, peelPos.y + 4f * u)
        quadraticTo(peelPos.x, peelPos.y + 1f * u, peelPos.x - 14f * u, peelPos.y + 4f * u)
        close()
      }
    drawPath(path = peelPath, color = Color(0xFFFFD54F))
    drawPath(path = peelPath, color = outline, style = Stroke(width = 2.2f * u, cap = StrokeCap.Round))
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
        headCenter.x + cos(angle) * 44f * u,
        headCenter.y - 58f * u + sin(angle) * 10f * u,
      )
    drawCircle(color = Color(0xFFFFD54F), radius = 6.5f * u, center = starCenter)
    drawCircle(color = outline, radius = 6.5f * u, center = starCenter, style = Stroke(width = 1.8f * u))
  }
}

