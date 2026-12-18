package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.model.MonkeyReaction
import com.example.model.MonkeyScenarioId
import com.example.ui.theme.MonkeyCheek
import com.example.ui.theme.MonkeyFurDark
import com.example.ui.theme.MonkeyFurMid
import com.example.ui.theme.MonkeySkinLight
import com.example.ui.theme.MonkeySkinWarm
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun MonkeyCharacterStage(
  scenario: MonkeyScenarioId,
  reaction: MonkeyReaction,
  batterySaver: Boolean,
  contentDescriptionText: String,
  onTapMonkey: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val infiniteTransition = rememberInfiniteTransition(label = "monkey_loop")
  val loopProgress by
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = if (batterySaver) 6000 else 3200, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "loop_progress",
    )

  val flipAngle by
    animateFloatAsState(
      targetValue = if (reaction == MonkeyReaction.BARREL_FLIP) 360f else 0f,
      animationSpec = spring(dampingRatio = 0.65f, stiffness = 220f),
      label = "barrel_flip",
    )

  val bounceScale by
    animateFloatAsState(
      targetValue =
        when (reaction) {
          MonkeyReaction.TICKLE_GIGGLE -> 1.09f
          MonkeyReaction.SURPRISE_BOOP -> 1.12f
          MonkeyReaction.BANANA_TOSS -> 1.06f
          MonkeyReaction.STAIR_SLIP -> 0.88f
          else -> 1f
        },
      animationSpec = spring(dampingRatio = 0.45f, stiffness = 420f),
      label = "reaction_scale",
    )

  val stairProgress = remember { Animatable(0f) }
  LaunchedEffect(reaction) {
    if (reaction == MonkeyReaction.STAIR_SLIP) {
      stairProgress.snapTo(0f)
      stairProgress.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 2200, easing = LinearEasing),
      )
    } else {
      stairProgress.snapTo(0f)
    }
  }

  val interactionSource = remember { MutableInteractionSource() }

  Box(
    modifier =
      modifier
        .testTag("monkey_character_stage")
        .semantics { contentDescription = contentDescriptionText }
        .clickable(
          interactionSource = interactionSource,
          indication = ripple(bounded = false, color = Color(0x44FFD54F)),
          role = Role.Button,
          onClick = onTapMonkey,
        )
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val minDim = min(size.width, size.height)
      val u = minDim / 340f
      val animTime = if (batterySaver) 0.5f else loopProgress * 2f * PI.toFloat()
      val center = Offset(size.width / 2f, size.height / 2f + 10f * u)
      val outline = Color(0xFF3E2723)

      val isStairSlip = reaction == MonkeyReaction.STAIR_SLIP
      val p = stairProgress.value

      // Scenario-specific background props (vine, disco ball, yoga aura, speed lines, confetti)
      if (!isStairSlip) {
        drawScenarioBackdropProps(
          scenario = scenario,
          center = center,
          u = u,
          animTime = animTime,
          outline = outline,
        )
      } else {
        drawWoodenStairsAndPeel(
          center = center,
          u = u,
          progress = p,
          outline = outline,
        )
      }

      // Gentle idle float / bob or stair climb & tumble kinematics
      val (stairX, stairY, stairAngle) =
        if (isStairSlip) {
          computeStairSlipTransform(p = p, u = u)
        } else {
          Triple(0f, 0f, 0f)
        }

      val bobOffset =
        when {
          isStairSlip -> stairY
          batterySaver -> 0f
          scenario == MonkeyScenarioId.YOGA_ZEN -> sin(animTime * 2f) * 8f * u
          scenario == MonkeyScenarioId.ZOOMIES_DASH -> abs(sin(animTime * 6f)) * -10f * u
          else -> sin(animTime * 2f) * 4f * u
        }

      val dashX =
        when {
          isStairSlip -> stairX
          !batterySaver && scenario == MonkeyScenarioId.ZOOMIES_DASH -> sin(animTime * 3f) * 18f * u
          else -> 0f
        }

      val monkeyCenter = Offset(center.x + dashX, center.y + bobOffset)

      // Ground shadow
      val shadowAlpha = if (scenario == MonkeyScenarioId.JUNGLE_ACROBAT && !isStairSlip) 0.14f else 0.24f
      drawOval(
        color = Color(0xFF000000).copy(alpha = shadowAlpha),
        topLeft = Offset(monkeyCenter.x - 56f * u, center.y + 102f * u),
        size = Size(112f * u, 20f * u),
      )

      // Acrobat hangs upside down! (pause inversion during stair transition so climb reads clearly)
      val baseRotation =
        if (scenario == MonkeyScenarioId.JUNGLE_ACROBAT && !isStairSlip) 180f else 0f
      val wiggleTilt =
        when {
          isStairSlip -> stairAngle
          reaction == MonkeyReaction.TICKLE_GIGGLE -> sin(animTime * 12f) * 10f
          scenario == MonkeyScenarioId.TROPICAL_DISCO -> sin(animTime * 4f) * 7f
          scenario == MonkeyScenarioId.COOL_SHADES -> sin(animTime * 3f) * 4f
          else -> 0f
        }

      rotate(degrees = baseRotation + flipAngle + wiggleTilt, pivot = monkeyCenter) {
        val su = u * bounceScale

        // 1. Expressive Curly Tail
        val tailWag = if (batterySaver) 0f else sin(animTime * 3f) * 14f * su
        val tailPath =
          Path().apply {
            moveTo(monkeyCenter.x + 36f * su, monkeyCenter.y + 44f * su)
            if (scenario == MonkeyScenarioId.JUNGLE_ACROBAT) {
              // Tail reaches straight up (in rotated coords, down toward vine) to wrap vine
              cubicTo(
                monkeyCenter.x + 48f * su,
                monkeyCenter.y + 85f * su,
                monkeyCenter.x + 15f * su,
                monkeyCenter.y + 125f * su,
                monkeyCenter.x - 6f * su,
                monkeyCenter.y + 130f * su,
              )
            } else {
              cubicTo(
                monkeyCenter.x + 88f * su,
                monkeyCenter.y + 46f * su + tailWag,
                monkeyCenter.x + 102f * su,
                monkeyCenter.y - 12f * su + tailWag,
                monkeyCenter.x + 74f * su,
                monkeyCenter.y - 24f * su + tailWag * 0.7f,
              )
            }
          }
        drawPath(
          path = tailPath,
          color = outline,
          style = Stroke(width = 16f * su, cap = StrokeCap.Round),
        )
        drawPath(
          path = tailPath,
          color = MonkeyFurDark,
          style = Stroke(width = 11f * su, cap = StrokeCap.Round),
        )

        // 2. Torso & Belly
        drawOval(
          color = MonkeyFurDark,
          topLeft = Offset(monkeyCenter.x - 46f * su, monkeyCenter.y - 2f * su),
          size = Size(92f * su, 94f * su),
        )
        drawOval(
          color = outline,
          topLeft = Offset(monkeyCenter.x - 46f * su, monkeyCenter.y - 2f * su),
          size = Size(92f * su, 94f * su),
          style = Stroke(width = 3.2f * su),
        )
        drawOval(
          color = MonkeySkinWarm,
          topLeft = Offset(monkeyCenter.x - 30f * su, monkeyCenter.y + 14f * su),
          size = Size(60f * su, 66f * su),
        )

        // 3. Feet / Legs
        val legBounce =
          when {
            isStairSlip && p < 0.54f -> sin(p * 32f) * 14f * su
            !batterySaver && scenario == MonkeyScenarioId.ZOOMIES_DASH -> sin(animTime * 10f) * 14f * su
            else -> 0f
          }
        val leftFoot =
          if (scenario == MonkeyScenarioId.YOGA_ZEN && !isStairSlip) Offset(monkeyCenter.x - 22f * su, monkeyCenter.y + 84f * su)
          else Offset(monkeyCenter.x - 32f * su, monkeyCenter.y + 92f * su + legBounce)
        val rightFoot =
          if (scenario == MonkeyScenarioId.YOGA_ZEN && !isStairSlip) Offset(monkeyCenter.x + 22f * su, monkeyCenter.y + 84f * su)
          else Offset(monkeyCenter.x + 32f * su, monkeyCenter.y + 92f * su - legBounce)

        listOf(leftFoot, rightFoot).forEach { foot ->
          drawOval(
            color = MonkeyFurDark,
            topLeft = Offset(foot.x - 18f * su, foot.y - 12f * su),
            size = Size(36f * su, 24f * su),
          )
          drawOval(
            color = MonkeySkinLight,
            topLeft = Offset(foot.x - 11f * su, foot.y - 7f * su),
            size = Size(22f * su, 14f * su),
          )
          drawOval(
            color = outline,
            topLeft = Offset(foot.x - 18f * su, foot.y - 12f * su),
            size = Size(36f * su, 24f * su),
            style = Stroke(width = 2.8f * su),
          )
        }

        // 4. Arms & Paws (scenario + reaction pose)
        val leftShoulder = Offset(monkeyCenter.x - 38f * su, monkeyCenter.y + 18f * su)
        val rightShoulder = Offset(monkeyCenter.x + 38f * su, monkeyCenter.y + 18f * su)

        val (leftHand, rightHand) =
          computeHandPositions(
            scenario = scenario,
            reaction = reaction,
            monkeyCenter = monkeyCenter,
            su = su,
            animTime = animTime,
            stairProgress = p,
            batterySaver = batterySaver,
          )

        listOf(leftShoulder to leftHand, rightShoulder to rightHand).forEach { (shoulder, hand) ->
          drawLine(
            color = outline,
            start = shoulder,
            end = hand,
            strokeWidth = 22f * su,
            cap = StrokeCap.Round,
          )
          drawLine(
            color = MonkeyFurDark,
            start = shoulder,
            end = hand,
            strokeWidth = 16f * su,
            cap = StrokeCap.Round,
          )
          drawCircle(color = MonkeySkinLight, radius = 11f * su, center = hand)
          drawCircle(
            color = outline,
            radius = 11f * su,
            center = hand,
            style = Stroke(width = 2.8f * su),
          )
        }

        // 5. Head, Ears & Hair Tuft
        val headCenter = Offset(monkeyCenter.x, monkeyCenter.y - 44f * su)
        val earWiggle = if (reaction != MonkeyReaction.NONE) sin(animTime * 14f) * 4f * su else 0f

        listOf(-1f, 1f).forEach { dir ->
          val earCenter = Offset(headCenter.x + dir * 56f * su, headCenter.y - 2f * su + earWiggle * dir)
          drawCircle(color = MonkeyFurDark, radius = 21f * su, center = earCenter)
          drawCircle(
            color = outline,
            radius = 21f * su,
            center = earCenter,
            style = Stroke(width = 3f * su),
          )
          drawCircle(color = MonkeySkinLight, radius = 12.5f * su, center = earCenter)
        }

        // Hair tuft
        val tuftPath =
          Path().apply {
            moveTo(headCenter.x - 10f * su, headCenter.y - 50f * su)
            quadraticTo(headCenter.x - 2f * su, headCenter.y - 72f * su, headCenter.x + 12f * su, headCenter.y - 62f * su)
            quadraticTo(headCenter.x + 8f * su, headCenter.y - 54f * su, headCenter.x + 16f * su, headCenter.y - 48f * su)
          }
        drawPath(path = tuftPath, color = MonkeyFurDark)
        drawPath(path = tuftPath, color = outline, style = Stroke(width = 2.8f * su, cap = StrokeCap.Round))

        // Main Head Dome
        drawCircle(color = MonkeyFurMid, radius = 52f * su, center = headCenter)
        drawCircle(
          color = outline,
          radius = 52f * su,
          center = headCenter,
          style = Stroke(width = 3.2f * su),
        )

        // Heart-shaped Face Mask (two upper eye lobes + broad muzzle)
        drawCircle(
          color = MonkeySkinWarm,
          radius = 24f * su,
          center = Offset(headCenter.x - 18f * su, headCenter.y - 10f * su),
        )
        drawCircle(
          color = MonkeySkinWarm,
          radius = 24f * su,
          center = Offset(headCenter.x + 18f * su, headCenter.y - 10f * su),
        )
        drawOval(
          color = MonkeySkinWarm,
          topLeft = Offset(headCenter.x - 42f * su, headCenter.y - 2f * su),
          size = Size(84f * su, 46f * su),
        )

        // Rosy Cheeks
        val cheekAlpha =
          if (reaction == MonkeyReaction.SURPRISE_BOOP || reaction == MonkeyReaction.TICKLE_GIGGLE) 0.85f
          else 0.52f
        drawOval(
          color = MonkeyCheek.copy(alpha = cheekAlpha),
          topLeft = Offset(headCenter.x - 36f * su, headCenter.y + 8f * su),
          size = Size(16f * su, 10f * su),
        )
        drawOval(
          color = MonkeyCheek.copy(alpha = cheekAlpha),
          topLeft = Offset(headCenter.x + 20f * su, headCenter.y + 8f * su),
          size = Size(16f * su, 10f * su),
        )

        // Eyes
        drawMonkeyEyes(
          scenario = scenario,
          reaction = reaction,
          stairProgress = p,
          headCenter = headCenter,
          su = su,
          animTime = animTime,
          batterySaver = batterySaver,
          outline = outline,
        )

        // Cute Nostrils
        drawCircle(color = outline, radius = 2.4f * su, center = Offset(headCenter.x - 5f * su, headCenter.y + 10f * su))
        drawCircle(color = outline, radius = 2.4f * su, center = Offset(headCenter.x + 5f * su, headCenter.y + 10f * su))

        // Mouth
        drawMonkeyMouth(
          scenario = scenario,
          reaction = reaction,
          stairProgress = p,
          headCenter = headCenter,
          su = su,
          outline = outline,
        )

        // Head Accessories (Shades, Detective Cap, Chef Hat, Crown, Bubblegum)
        drawScenarioHeadAccessory(
          scenario = scenario,
          headCenter = headCenter,
          u = su,
          animTime = animTime,
          outline = outline,
        )

        // Foreground Props (Bananas, Magnifying Glass, Coffee Mug, Frying Pan, Telescope)
        drawScenarioForegroundProps(
          scenario = scenario,
          center = monkeyCenter,
          rightHand = rightHand,
          leftHand = leftHand,
          u = su,
          animTime = animTime,
          outline = outline,
        )

        // Extra Tossed Banana during BANANA_TOSS reaction
        if (reaction == MonkeyReaction.BANANA_TOSS) {
          val arcOffset = sin(animTime * 5f) * 35f * su
          drawBanana(
            center = Offset(headCenter.x + 54f * su, headCenter.y - 36f * su - abs(arcOffset)),
            scale = su * 1.15f,
            rotationDeg = animTime * 220f,
            outlineColor = outline,
          )
        }

        // Dizzy stars after falling down the stairs
        if (isStairSlip && p >= 0.85f) {
          drawDizzyStars(headCenter = headCenter, u = su, progress = p, outline = outline)
        }
      }
    }
  }
}

private fun lerpFloat(start: Float, stop: Float, fraction: Float): Float =
  start + (stop - start) * fraction.coerceIn(0f, 1f)

private fun computeStairSlipTransform(p: Float, u: Float): Triple<Float, Float, Float> {
  return when {
    // Phase 1: Walk onto bottom step & climb up steps 1 -> 4
    p < 0.12f -> {
      val t = p / 0.12f
      Triple(lerpFloat(0f, -92f, t) * u, lerpFloat(0f, 12f, t) * u, lerpFloat(0f, 12f, t))
    }
    p < 0.54f -> {
      val climbT = (p - 0.12f) / 0.42f
      val hop = -abs(sin(climbT * 3f * PI.toFloat())) * 16f * u
      Triple(
        lerpFloat(-92f, 56f, climbT) * u,
        lerpFloat(12f, -54f, climbT) * u + hop,
        14f,
      )
    }
    // Phase 2: Hit banana peel on top step & slip backwards
    p < 0.64f -> {
      val slipT = (p - 0.54f) / 0.10f
      Triple(
        lerpFloat(56f, 44f, slipT) * u,
        (-54f - sin(slipT * PI.toFloat()) * 22f) * u,
        lerpFloat(14f, -72f, slipT),
      )
    }
    // Phase 3: Tumble down the stairs
    p < 0.88f -> {
      val fallT = (p - 0.64f) / 0.24f
      val bounce = -abs(sin(fallT * 2.5f * PI.toFloat())) * 14f * u
      Triple(
        lerpFloat(44f, -24f, fallT) * u,
        lerpFloat(-54f, 14f, fallT * fallT) * u + bounce,
        lerpFloat(-72f, -380f, fallT),
      )
    }
    // Phase 4: Squash bounce onto floor & recover
    else -> {
      val landT = (p - 0.88f) / 0.12f
      Triple(
        lerpFloat(-24f, 0f, landT) * u,
        lerpFloat(14f, 0f, landT) * u - sin(landT * PI.toFloat()) * 10f * u,
        lerpFloat(-20f, 0f, landT),
      )
    }
  }
}

private fun computeHandPositions(
  scenario: MonkeyScenarioId,
  reaction: MonkeyReaction,
  monkeyCenter: Offset,
  su: Float,
  animTime: Float,
  stairProgress: Float,
  batterySaver: Boolean,
): Pair<Offset, Offset> {
  val wave = if (batterySaver) 0f else sin(animTime * 7f) * 14f * su
  if (reaction == MonkeyReaction.STAIR_SLIP) {
    return if (stairProgress < 0.54f) {
      val climbArm = sin(stairProgress * 32f) * 20f * su
      Offset(monkeyCenter.x - 56f * su, monkeyCenter.y - 6f * su + climbArm) to
        Offset(monkeyCenter.x + 56f * su, monkeyCenter.y - 6f * su - climbArm)
    } else {
      // Flailing arms while slipping and tumbling down!
      val flail = sin(stairProgress * 40f) * 16f * su
      Offset(monkeyCenter.x - 72f * su, monkeyCenter.y - 34f * su + flail) to
        Offset(monkeyCenter.x + 72f * su, monkeyCenter.y - 34f * su - flail)
    }
  }
  if (reaction == MonkeyReaction.CHEEKY_WAVE) {
    return Offset(monkeyCenter.x - 56f * su, monkeyCenter.y + 38f * su) to
      Offset(monkeyCenter.x + 70f * su + wave * 0.5f, monkeyCenter.y - 46f * su + wave)
  }
  if (reaction == MonkeyReaction.TICKLE_GIGGLE) {
    return Offset(monkeyCenter.x - 62f * su, monkeyCenter.y - 12f * su + wave) to
      Offset(monkeyCenter.x + 62f * su, monkeyCenter.y - 12f * su - wave)
  }

  return when (scenario) {
    MonkeyScenarioId.TROPICAL_DISCO -> {
      val beat = if (batterySaver) 0f else sin(animTime * 5f) * 32f * su
      Offset(monkeyCenter.x - 68f * su, monkeyCenter.y - 26f * su + beat) to
        Offset(monkeyCenter.x + 68f * su, monkeyCenter.y - 26f * su - beat)
    }
    MonkeyScenarioId.YOGA_ZEN ->
      Offset(monkeyCenter.x - 42f * su, monkeyCenter.y + 62f * su) to
        Offset(monkeyCenter.x + 42f * su, monkeyCenter.y + 62f * su)
    MonkeyScenarioId.BANANA_LUNCH ->
      Offset(monkeyCenter.x - 64f * su, monkeyCenter.y + 12f * su) to
        Offset(monkeyCenter.x + 64f * su, monkeyCenter.y + 12f * su)
    MonkeyScenarioId.CHEF_BANANINI,
    MonkeyScenarioId.MORNING_COFFEE,
    MonkeyScenarioId.TEATIME_DETECTIVE,
    MonkeyScenarioId.STAR_GAZER ->
      Offset(monkeyCenter.x - 56f * su, monkeyCenter.y + 42f * su) to
        Offset(monkeyCenter.x + 62f * su, monkeyCenter.y + 8f * su)
    MonkeyScenarioId.ZOOMIES_DASH -> {
      val pump = if (batterySaver) 0f else sin(animTime * 10f) * 18f * su
      Offset(monkeyCenter.x - 60f * su, monkeyCenter.y + 24f * su + pump) to
        Offset(monkeyCenter.x + 60f * su, monkeyCenter.y + 24f * su - pump)
    }
    MonkeyScenarioId.PARTY_KING ->
      Offset(monkeyCenter.x - 66f * su, monkeyCenter.y - 24f * su) to
        Offset(monkeyCenter.x + 66f * su, monkeyCenter.y - 24f * su)
    else ->
      Offset(monkeyCenter.x - 56f * su, monkeyCenter.y + 44f * su) to
        Offset(monkeyCenter.x + 56f * su, monkeyCenter.y + 44f * su)
  }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawMonkeyEyes(
  scenario: MonkeyScenarioId,
  reaction: MonkeyReaction,
  stairProgress: Float,
  headCenter: Offset,
  su: Float,
  animTime: Float,
  batterySaver: Boolean,
  outline: Color,
) {
  val leftEye = Offset(headCenter.x - 19f * su, headCenter.y - 6f * su)
  val rightEye = Offset(headCenter.x + 19f * su, headCenter.y - 6f * su)

  val isStairFalling = reaction == MonkeyReaction.STAIR_SLIP && stairProgress >= 0.52f

  // Periodic natural blink every cycle
  val isBlinking = !batterySaver && !isStairFalling && (animTime % (2f * PI.toFloat())) > 5.95f

  if ((scenario == MonkeyScenarioId.YOGA_ZEN && reaction != MonkeyReaction.STAIR_SLIP) || isBlinking) {
    // Peaceful closed curved eyes
    listOf(leftEye, rightEye).forEach { eye ->
      drawArc(
        color = outline,
        startAngle = 15f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(eye.x - 9f * su, eye.y - 4f * su),
        size = Size(18f * su, 10f * su),
        style = Stroke(width = 3.2f * su, cap = StrokeCap.Round),
      )
    }
    return
  }

  if (reaction == MonkeyReaction.TICKLE_GIGGLE) {
    // Happy ^ ^ laughing eyes
    listOf(leftEye, rightEye).forEach { eye ->
      drawArc(
        color = outline,
        startAngle = 195f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(eye.x - 9f * su, eye.y - 4f * su),
        size = Size(18f * su, 11f * su),
        style = Stroke(width = 3.5f * su, cap = StrokeCap.Round),
      )
    }
    return
  }

  listOfIndexed(leftEye, rightEye) { idx, eye ->
    if (idx == 1 && reaction == MonkeyReaction.CHEEKY_WAVE) {
      // Wink right eye
      drawArc(
        color = outline,
        startAngle = 195f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(eye.x - 9f * su, eye.y - 4f * su),
        size = Size(18f * su, 11f * su),
        style = Stroke(width = 3.5f * su, cap = StrokeCap.Round),
      )
    } else {
      val radius =
        when {
          isStairFalling -> 12.2f * su
          reaction == MonkeyReaction.SURPRISE_BOOP -> 11.5f * su
          else -> 9.5f * su
        }
      drawCircle(color = Color.White, radius = radius, center = eye)
      drawCircle(color = Color(0xFF2B1B17), radius = radius * (if (isStairFalling) 0.55f else 0.72f), center = eye)
      // Specular catchlight
      drawCircle(
        color = Color.White,
        radius = radius * 0.28f,
        center = Offset(eye.x - radius * 0.26f, eye.y - radius * 0.28f),
      )
    }
  }
}

private inline fun listOfIndexed(
  first: Offset,
  second: Offset,
  block: (Int, Offset) -> Unit,
) {
  block(0, first)
  block(1, second)
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawMonkeyMouth(
  scenario: MonkeyScenarioId,
  reaction: MonkeyReaction,
  stairProgress: Float,
  headCenter: Offset,
  su: Float,
  outline: Color,
) {
  val isStairFalling = reaction == MonkeyReaction.STAIR_SLIP && stairProgress >= 0.52f
  when {
    reaction == MonkeyReaction.TICKLE_GIGGLE || reaction == MonkeyReaction.BANANA_TOSS -> {
      // Big open joyful laugh
      drawArc(
        color = Color(0xFFC62828),
        startAngle = 0f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(headCenter.x - 15f * su, headCenter.y + 16f * su),
        size = Size(30f * su, 20f * su),
      )
      drawArc(
        color = outline,
        startAngle = 0f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(headCenter.x - 15f * su, headCenter.y + 16f * su),
        size = Size(30f * su, 20f * su),
        style = Stroke(width = 2.8f * su),
      )
    }

    isStairFalling ||
      reaction == MonkeyReaction.SURPRISE_BOOP ||
      scenario == MonkeyScenarioId.BUBBLEGUM_POP -> {
      val mouthR = if (isStairFalling) 8.5f * su else 6.5f * su
      drawCircle(
        color = Color(0xFFD84315),
        radius = mouthR,
        center = Offset(headCenter.x, headCenter.y + 24f * su),
      )
      drawCircle(
        color = outline,
        radius = mouthR,
        center = Offset(headCenter.x, headCenter.y + 24f * su),
        style = Stroke(width = 2.4f * su),
      )
    }

    else -> {
      drawArc(
        color = outline,
        startAngle = 18f,
        sweepAngle = 144f,
        useCenter = false,
        topLeft = Offset(headCenter.x - 16f * su, headCenter.y + 12f * su),
        size = Size(32f * su, 18f * su),
        style = Stroke(width = 3.2f * su, cap = StrokeCap.Round),
      )
    }
  }
}
