package com.example.ui.components

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.model.MonkeyReaction
import com.example.model.MonkeyScenarioId
import com.example.model.ThemeMotionStyle
import com.example.model.TimePeriod
import com.example.ui.theme.HeroLighting
import com.example.ui.theme.MonkeyCheek
import com.example.ui.theme.MonkeyFurDark
import com.example.ui.theme.MonkeyFurDeep
import com.example.ui.theme.MonkeyFurMid
import com.example.ui.theme.MonkeyFurWarm
import com.example.ui.theme.MonkeySkinLight
import com.example.ui.theme.MonkeySkinShadow
import com.example.ui.theme.MonkeySkinWarm
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

@Composable
fun MonkeyCharacterStage(
  scenario: MonkeyScenarioId,
  timePeriod: TimePeriod,
  isPreviewing: Boolean,
  reaction: MonkeyReaction,
  reactionNonce: Int = 0,
  heroLighting: HeroLighting,
  batterySaver: Boolean,
  contentDescriptionText: String,
  onTapMonkey: () -> Unit,
  topClearancePx: Float = 0f,
  bottomClearancePx: Float = 0f,
  modifier: Modifier = Modifier,
) {
  val animAmbientTint by animateColorAsState(heroLighting.ambientTint, tween(800), label = "ambientTint")
  val animRimColor by animateColorAsState(heroLighting.rimLightColor, tween(800), label = "rimColor")
  val animShadowColor by animateColorAsState(heroLighting.shadowColor, tween(800), label = "shadowColor")
  val animGroundGlow by animateColorAsState(heroLighting.groundGlowColor, tween(800), label = "groundGlow")
  val animTintAlpha by animateFloatAsState(heroLighting.ambientTintAlpha, tween(800), label = "tintAlpha")
  val animRimAlpha by animateFloatAsState(heroLighting.rimLightAlpha, tween(800), label = "rimAlpha")

  val animatedLighting =
    heroLighting.copy(
      ambientTint = animAmbientTint,
      ambientTintAlpha = animTintAlpha,
      rimLightColor = animRimColor,
      rimLightAlpha = animRimAlpha,
      shadowColor = animShadowColor,
      groundGlowColor = animGroundGlow,
    )

  val infiniteTransition = rememberInfiniteTransition(label = "monkey_loop")
  val loopProgress by
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = if (batterySaver) 7000 else 3600, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "loop_progress",
    )

  val stagePhase =
    if (batterySaver) {
      0f
    } else {
      val stageTransition = rememberInfiniteTransition(label = "monkey_stage_choreography")
      val phase by
        stageTransition.animateFloat(
          initialValue = 0f,
          targetValue = 1f,
          animationSpec =
            infiniteRepeatable(
              animation = tween(durationMillis = 14000, easing = LinearEasing),
              repeatMode = RepeatMode.Restart,
            ),
          label = "stage_phase",
        )
      phase
    }

  val flipAngle by
    animateFloatAsState(
      targetValue = if (reaction == MonkeyReaction.BARREL_FLIP) 360f else 0f,
      animationSpec = spring(dampingRatio = 0.62f, stiffness = 210f),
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
  LaunchedEffect(reaction, reactionNonce) {
    if (reaction == MonkeyReaction.STAIR_SLIP) {
      stairProgress.snapTo(0f)
      stairProgress.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 3200, easing = LinearEasing),
      )
    } else {
      stairProgress.snapTo(0f)
    }
  }

  val tapFxProgress = remember { Animatable(0f) }
  LaunchedEffect(reaction, reactionNonce) {
    if (reaction != MonkeyReaction.NONE && reaction != MonkeyReaction.STAIR_SLIP) {
      tapFxProgress.snapTo(0f)
      tapFxProgress.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 850, easing = LinearEasing),
      )
    } else {
      tapFxProgress.snapTo(0f)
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
        ),
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      // Adaptive full-screen stage bounds so hero roams freely between top clock and bottom controls
      val playTop = topClearancePx + 8f * density
      val playBottom =
        (size.height - bottomClearancePx - 4f * density).coerceAtLeast(playTop + 160f * density)
      val availableH = (playBottom - playTop).coerceAtLeast(160f * density)
      val u = min(size.width / 680f, availableH / 420f).coerceIn(0.36f * density, 0.96f * density)
      val leftX = (48f * u).coerceAtMost(size.width * 0.16f)
      val rightX = (size.width - 48f * u).coerceAtLeast(size.width * 0.84f)
      val groundY = (playBottom - 76f * u).coerceAtLeast(playTop + 82f * u)
      val highY = (playTop + 56f * u).coerceAtMost(groundY - 40f * u)
      val bounds =
        StageBounds(
          leftX = leftX,
          rightX = rightX,
          midX = size.width * 0.5f,
          highY = highY,
          groundY = groundY,
          u = u,
          canvasW = size.width,
          canvasH = size.height,
        )

      val animTime = if (batterySaver) 0.5f else loopProgress * 2f * PI.toFloat()
      val motionStyle = timePeriod.motionStyle
      val pose =
        computeThemeStagePose(
          motionStyle = motionStyle,
          bounds = bounds,
          stagePhase = stagePhase,
          animTime = animTime,
          batterySaver = batterySaver,
          isPreviewing = isPreviewing,
        )

      // Scene-matched fur & skin palette
      val tint = animatedLighting.ambientTint
      val tAlpha = animatedLighting.ambientTintAlpha
      val rim = animatedLighting.rimLightColor
      val rAlpha = animatedLighting.rimLightAlpha
      val furDeep = lerp(MonkeyFurDeep, tint, tAlpha * 0.85f)
      val furDark = lerp(MonkeyFurDark, tint, tAlpha * 0.78f)
      val furMid = lerp(MonkeyFurMid, tint, tAlpha * 0.70f)
      val furHighlight = lerp(MonkeyFurWarm, rim, rAlpha * 0.45f)
      val skinLight = lerp(MonkeySkinLight, rim, rAlpha * 0.25f)
      val skinWarm = lerp(MonkeySkinWarm, tint, tAlpha * 0.42f)
      val skinShadow = lerp(MonkeySkinShadow, tint, tAlpha * 0.55f)
      val outline = lerp(Color(0xFF422720), tint, tAlpha * 0.45f).copy(alpha = 0.40f)

      val isStairSlip = reaction == MonkeyReaction.STAIR_SLIP
      val p = stairProgress.value
      val stairPose = if (isStairSlip) computeFullScreenStairSlip(bounds = bounds, p = p) else null

      // 1. Scenic stage props & backdrop props
      if (!isStairSlip) {
        if (!isPreviewing) {
          drawThemeStageBackProps(
            motionStyle = motionStyle,
            bounds = bounds,
            pose = pose,
            animTime = animTime,
            outline = outline,
            lighting = animatedLighting,
          )
        } else {
          drawScenarioBackdropProps(
            scenario = scenario,
            center = Offset(pose.center.x, bounds.groundY),
            u = u,
            animTime = animTime,
            outline = outline,
          )
        }
      } else {
        drawFullScreenWoodenStairsAndPeel(
          bounds = bounds,
          progress = p,
          outline = outline,
          lighting = animatedLighting,
        )
      }

      // 2. Gentle continuous breathing, theme-varied touch hop, and reaction transforms
      val tp = tapFxProgress.value
      val tapActive = !isStairSlip && reaction != MonkeyReaction.NONE && tp in 0.01f..0.99f
      val tapHopY =
        if (!tapActive) {
          0f
        } else {
          when (motionStyle) {
            ThemeMotionStyle.BEACH_WALK -> -abs(sin(tp * 2f * PI.toFloat())) * 18f * u
            ThemeMotionStyle.LAGOON_SAIL -> -sin(tp * PI.toFloat()) * 16f * u
            ThemeMotionStyle.HILL_JUMP -> -sin(tp * PI.toFloat()) * 32f * u
            ThemeMotionStyle.TREE_BOUNCE -> -sin(tp * PI.toFloat()) * 26f * u
            ThemeMotionStyle.STAR_MOON_JUMP -> -sin(tp * PI.toFloat()) * 36f * u
            ThemeMotionStyle.COZY_SLEEPWALK -> -sin(tp * PI.toFloat()) * 9f * u
          }
        }
      val tapRockDeg =
        if (!tapActive) {
          0f
        } else {
          when (motionStyle) {
            ThemeMotionStyle.BEACH_WALK -> sin(tp * 2f * PI.toFloat()) * 8f
            ThemeMotionStyle.LAGOON_SAIL -> sin(tp * 4f * PI.toFloat()) * 12f
            ThemeMotionStyle.HILL_JUMP -> -sin(tp * 2f * PI.toFloat()) * 14f
            ThemeMotionStyle.TREE_BOUNCE -> cos(tp * 2f * PI.toFloat()) * 15f
            ThemeMotionStyle.STAR_MOON_JUMP -> sin(tp * 2f * PI.toFloat()) * 10f
            ThemeMotionStyle.COZY_SLEEPWALK -> sin(tp * 3f * PI.toFloat()) * 6f
          }
        }

      val breathWave = if (batterySaver) 0f else sin(animTime)
      val breathScale = if (batterySaver || isStairSlip) 1f else 1f + breathWave * 0.018f
      val previewBob =
        when {
          !isPreviewing || batterySaver || isStairSlip -> 0f
          scenario == MonkeyScenarioId.YOGA_ZEN -> sin(animTime * 2f) * 6.5f * u
          scenario == MonkeyScenarioId.JUNGLE_ACROBAT -> cos(animTime * 2f) * 3.5f * u
          scenario == MonkeyScenarioId.ZOOMIES_DASH -> abs(sin(animTime * 6f)) * -8f * u
          else -> sin(animTime) * 3.5f * u
        }
      val previewDashX =
        when {
          !isPreviewing || batterySaver || isStairSlip -> 0f
          scenario == MonkeyScenarioId.ZOOMIES_DASH -> sin(animTime * 3f) * 18f * u
          scenario == MonkeyScenarioId.JUNGLE_ACROBAT -> sin(animTime * 2f) * 38f * u
          else -> 0f
        }

      val monkeyCenter =
        stairPose?.center
          ?: Offset(pose.center.x + previewDashX, pose.center.y + previewBob + tapHopY)

      // 3. Soft grounded ambient glow & radial shadow tracking monkey's ground projection
      val isHanging = isPreviewing && scenario == MonkeyScenarioId.JUNGLE_ACROBAT && !isStairSlip
      val shadowCenter =
        stairPose?.groundShadowCenter
          ?: Offset(pose.groundShadowCenter.x + previewDashX, pose.groundShadowCenter.y)
      val shadowScale =
        stairPose?.shadowScale
          ?: (pose.shadowScale * (if (isHanging) 0.70f else 1f))

      drawOval(
        brush =
          Brush.radialGradient(
            colors = listOf(animatedLighting.groundGlowColor, Color.Transparent),
            center = shadowCenter,
            radius = 84f * u * shadowScale,
          ),
        topLeft = Offset(shadowCenter.x - 84f * u * shadowScale, shadowCenter.y - 20f * u * shadowScale),
        size = Size(168f * u * shadowScale, 40f * u * shadowScale),
      )
      drawOval(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                animatedLighting.shadowColor,
                animatedLighting.shadowColor.copy(alpha = animatedLighting.shadowColor.alpha * 0.42f),
                Color.Transparent,
              ),
            center = shadowCenter,
            radius = 56f * u * shadowScale,
          ),
        topLeft = Offset(shadowCenter.x - 56f * u * shadowScale, shadowCenter.y - 13f * u * shadowScale),
        size = Size(112f * u * shadowScale, 26f * u * shadowScale),
      )

      val baseRotation = if (isHanging) 180f else 0f
      val wiggleTilt =
        when {
          stairPose != null -> stairPose.rotationDeg
          reaction == MonkeyReaction.TICKLE_GIGGLE -> sin(animTime * 12f) * 10f + tapRockDeg
          scenario == MonkeyScenarioId.JUNGLE_ACROBAT && isPreviewing && !batterySaver ->
            cos(animTime * 2f) * 14f + tapRockDeg
          scenario == MonkeyScenarioId.TROPICAL_DISCO && isPreviewing ->
            sin(animTime * 4f) * 6.5f + tapRockDeg
          scenario == MonkeyScenarioId.COOL_SHADES && isPreviewing ->
            sin(animTime * 2f) * 3.5f + tapRockDeg
          else -> (if (batterySaver || !isPreviewing) 0f else cos(animTime) * 1.5f) + tapRockDeg
        }
      val facingSign = if (isStairSlip || isPreviewing) 1f else pose.facingSign
      val squashX = if (isStairSlip) 1f else pose.squashX
      val squashY = if (isStairSlip) 1f else pose.squashY
      val stageRot = if (isStairSlip || isPreviewing) 0f else pose.rotationDeg

      scale(scaleX = squashX * facingSign, scaleY = squashY, pivot = monkeyCenter) {
        rotate(degrees = baseRotation + flipAngle + wiggleTilt + stageRot, pivot = monkeyCenter) {
        val su = u * bounceScale * breathScale
        val lightDir = animatedLighting.rimDirection

        // 4. Cute Swishing Tail
        val tailWag = if (batterySaver) 0f else sin(animTime * 2f) * 11f * su
        val tailPath =
          Path().apply {
            moveTo(monkeyCenter.x + 28f * su, monkeyCenter.y + 38f * su)
            if (isHanging) {
              cubicTo(
                monkeyCenter.x + 42f * su,
                monkeyCenter.y + 72f * su,
                monkeyCenter.x + 14f * su,
                monkeyCenter.y + 108f * su,
                monkeyCenter.x - 4f * su,
                monkeyCenter.y + 114f * su,
              )
            } else {
              cubicTo(
                monkeyCenter.x + 74f * su,
                monkeyCenter.y + 38f * su + tailWag,
                monkeyCenter.x + 86f * su,
                monkeyCenter.y - 6f * su + tailWag,
                monkeyCenter.x + 64f * su,
                monkeyCenter.y - 16f * su + tailWag * 0.7f,
              )
            }
          }
        drawPath(
          path = tailPath,
          color = outline,
          style = Stroke(width = 12f * su, cap = StrokeCap.Round),
        )
        drawPath(
          path = tailPath,
          brush =
            Brush.linearGradient(
              colors = listOf(furDeep, furMid, furHighlight),
              start = Offset(monkeyCenter.x + 28f * su, monkeyCenter.y + 38f * su),
              end = Offset(monkeyCenter.x + 74f * su, monkeyCenter.y - 16f * su),
            ),
          style = Stroke(width = 9.5f * su, cap = StrokeCap.Round),
        )

        // 5. Compact Chubby Cuddly Torso & Cream Belly
        val torsoTopLeft = Offset(monkeyCenter.x - 36f * su, monkeyCenter.y - 2f * su)
        val torsoSize = Size(72f * su, 68f * su)
        drawOval(
          brush =
            Brush.radialGradient(
              colors = listOf(furHighlight, furMid, furDeep),
              center =
                Offset(
                  monkeyCenter.x + lightDir.x * 16f * su,
                  monkeyCenter.y + 18f * su + lightDir.y * 14f * su,
                ),
              radius = 54f * su,
            ),
          topLeft = torsoTopLeft,
          size = torsoSize,
        )
        drawOval(
          color = outline,
          topLeft = torsoTopLeft,
          size = torsoSize,
          style = Stroke(width = 1.5f * su),
        )
        // Soft round belly patch
        drawOval(
          brush =
            Brush.radialGradient(
              colors = listOf(skinLight, skinWarm, skinShadow),
              center = Offset(monkeyCenter.x + lightDir.x * 6f * su, monkeyCenter.y + 26f * su),
              radius = 30f * su,
            ),
          topLeft = Offset(monkeyCenter.x - 23f * su, monkeyCenter.y + 12f * su),
          size = Size(46f * su, 46f * su),
        )

        // 6. Chubby Little Stubby Feet (with stride cycle, stair climbing & aerial tuck)
        val isWalking = !isStairSlip && !isPreviewing && !pose.inAir && pose.stridePhase != 0f
        val isStairClimbing = stairPose?.isClimbing == true
        val stairStridePhase = stairPose?.climbStridePhase ?: 0f
        val legBounce =
          when {
            isPreviewing && !batterySaver && scenario == MonkeyScenarioId.ZOOMIES_DASH -> sin(animTime * 10f) * 11f * su
            else -> 0f
          }
        val strideXLeft =
          when {
            isStairClimbing -> sin(stairStridePhase) * 9f * su
            isWalking -> sin(pose.stridePhase) * 11f * su
            else -> 0f
          }
        val strideYLeft =
          when {
            isStairClimbing -> -max(0f, -cos(stairStridePhase)) * 10f * su
            isWalking -> -max(0f, -cos(pose.stridePhase)) * 7f * su
            !isPreviewing && pose.inAir -> -6f * su
            else -> 0f
          }
        val strideXRight =
          when {
            isStairClimbing -> -sin(stairStridePhase) * 9f * su
            isWalking -> -sin(pose.stridePhase) * 11f * su
            else -> 0f
          }
        val strideYRight =
          when {
            isStairClimbing -> -max(0f, cos(stairStridePhase)) * 10f * su
            isWalking -> -max(0f, cos(pose.stridePhase)) * 7f * su
            !isPreviewing && pose.inAir -> -4f * su
            else -> 0f
          }

        val leftFoot =
          if (isPreviewing && scenario == MonkeyScenarioId.YOGA_ZEN && !isStairSlip) {
            Offset(monkeyCenter.x - 18f * su, monkeyCenter.y + 60f * su)
          } else {
            Offset(monkeyCenter.x - 24f * su + strideXLeft, monkeyCenter.y + 64f * su + legBounce + strideYLeft)
          }
        val rightFoot =
          if (isPreviewing && scenario == MonkeyScenarioId.YOGA_ZEN && !isStairSlip) {
            Offset(monkeyCenter.x + 18f * su, monkeyCenter.y + 60f * su)
          } else {
            Offset(monkeyCenter.x + 24f * su + strideXRight, monkeyCenter.y + 64f * su - legBounce + strideYRight)
          }

        listOf(leftFoot, rightFoot).forEach { foot ->
          drawOval(
            brush =
              Brush.radialGradient(
                colors = listOf(furMid, furDeep),
                center = Offset(foot.x, foot.y - 3f * su),
                radius = 18f * su,
              ),
            topLeft = Offset(foot.x - 14f * su, foot.y - 9.5f * su),
            size = Size(28f * su, 19f * su),
          )
          drawOval(
            brush =
              Brush.radialGradient(
                colors = listOf(skinLight, skinWarm),
                center = foot,
                radius = 10f * su,
              ),
            topLeft = Offset(foot.x - 8.5f * su, foot.y - 5f * su),
            size = Size(17f * su, 10.5f * su),
          )
          drawOval(
            color = outline,
            topLeft = Offset(foot.x - 14f * su, foot.y - 9.5f * su),
            size = Size(28f * su, 19f * su),
            style = Stroke(width = 1.4f * su),
          )
        }

        // 7. Short Plush Arms & Soft Rounded Paws
        val leftShoulder = Offset(monkeyCenter.x - 29f * su, monkeyCenter.y + 15f * su)
        val rightShoulder = Offset(monkeyCenter.x + 29f * su, monkeyCenter.y + 15f * su)

        val (leftHand, rightHand) =
          computeHandPositions(
            scenario = scenario,
            timePeriod = timePeriod,
            isPreviewing = isPreviewing,
            pose = pose,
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
            strokeWidth = 15.5f * su,
            cap = StrokeCap.Round,
          )
          drawLine(
            brush =
              Brush.linearGradient(
                colors = listOf(furDark, furMid, furHighlight),
                start = shoulder,
                end = hand,
              ),
            start = shoulder,
            end = hand,
            strokeWidth = 12.8f * su,
            cap = StrokeCap.Round,
          )
          drawCircle(
            brush =
              Brush.radialGradient(
                colors = listOf(skinLight, skinWarm, skinShadow),
                center = Offset(hand.x - 2f * su, hand.y - 2f * su),
                radius = 10.5f * su,
              ),
            radius = 9.5f * su,
            center = hand,
          )
          drawCircle(
            color = outline,
            radius = 9.5f * su,
            center = hand,
            style = Stroke(width = 1.4f * su),
          )
        }

        // 8. Oversized Chibi Head, Fluffy Rounded Ears & Sweet Hair Curl
        val headCenter = Offset(monkeyCenter.x, monkeyCenter.y - 34f * su)
        val earWiggle =
          if (reaction != MonkeyReaction.NONE) sin(animTime * 14f) * 3f * su
          else if (!batterySaver) sin(animTime * 2f) * 1.1f * su
          else 0f

        // Big cute rounded ears set slightly lower for kawaii silhouette
        listOf(-1f, 1f).forEach { dir ->
          val earCenter = Offset(headCenter.x + dir * 51f * su, headCenter.y + 2f * su + earWiggle * dir)
          drawOval(
            brush =
              Brush.radialGradient(
                colors = listOf(furHighlight, furMid, furDeep),
                center = Offset(earCenter.x + lightDir.x * 7f * su, earCenter.y + lightDir.y * 7f * su),
                radius = 23f * su,
              ),
            topLeft = Offset(earCenter.x - 19f * su, earCenter.y - 21f * su),
            size = Size(38f * su, 42f * su),
          )
          drawOval(
            color = outline,
            topLeft = Offset(earCenter.x - 19f * su, earCenter.y - 21f * su),
            size = Size(38f * su, 42f * su),
            style = Stroke(width = 1.5f * su),
          )
          drawOval(
            brush =
              Brush.radialGradient(
                colors = listOf(skinShadow, skinWarm, skinLight),
                center = Offset(earCenter.x - dir * 2f * su, earCenter.y + 1f * su),
                radius = 14f * su,
              ),
            topLeft = Offset(earCenter.x - 11.5f * su, earCenter.y - 13f * su),
            size = Size(23f * su, 26f * su),
          )
          drawArc(
            color = skinShadow.copy(alpha = 0.65f),
            startAngle = if (dir < 0) 115f else -65f,
            sweepAngle = 130f,
            useCenter = false,
            topLeft = Offset(earCenter.x - 6.5f * su, earCenter.y - 6.5f * su),
            size = Size(13f * su, 13f * su),
            style = Stroke(width = 1.4f * su, cap = StrokeCap.Round),
          )
        }

        // Sweet curved hair curl on crown
        val tuftPath =
          Path().apply {
            moveTo(headCenter.x - 11f * su, headCenter.y - 43f * su)
            cubicTo(
              headCenter.x - 7f * su,
              headCenter.y - 64f * su,
              headCenter.x + 8f * su,
              headCenter.y - 65f * su,
              headCenter.x + 13f * su,
              headCenter.y - 54f * su,
            )
            quadraticTo(headCenter.x + 6f * su, headCenter.y - 49f * su, headCenter.x + 14f * su, headCenter.y - 43f * su)
            close()
          }
        drawPath(
          path = tuftPath,
          brush =
            Brush.linearGradient(
              colors = listOf(furHighlight, furMid, furDark),
              start = Offset(headCenter.x, headCenter.y - 64f * su),
              end = Offset(headCenter.x, headCenter.y - 43f * su),
            ),
        )
        drawPath(
          path = tuftPath,
          color = outline,
          style = Stroke(width = 1.5f * su, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )

        // Soft chin shadow onto belly
        drawOval(
          color = Color(0x281B0D08),
          topLeft = Offset(headCenter.x - 28f * su, headCenter.y + 34f * su),
          size = Size(56f * su, 12f * su),
        )

        // Rounder Chubby Kawaii Head Dome
        drawOval(
          brush =
            Brush.radialGradient(
              colors = listOf(furHighlight, furMid, furDark, furDeep),
              center =
                Offset(
                  headCenter.x + lightDir.x * 20f * su,
                  headCenter.y + lightDir.y * 20f * su,
                ),
              radius = 65f * su,
            ),
          topLeft = Offset(headCenter.x - 52f * su, headCenter.y - 46f * su),
          size = Size(104f * su, 94f * su),
        )
        drawOval(
          color = outline,
          topLeft = Offset(headCenter.x - 52f * su, headCenter.y - 46f * su),
          size = Size(104f * su, 94f * su),
          style = Stroke(width = 1.6f * su),
        )

        // Scene-matched rim light arc
        val rimAngle =
          (atan2(lightDir.y.toDouble(), lightDir.x.toDouble()) * (180.0 / PI)).toFloat()
        drawArc(
          color = rim.copy(alpha = rAlpha * 0.56f),
          startAngle = rimAngle - 52f,
          sweepAngle = 104f,
          useCenter = false,
          topLeft = Offset(headCenter.x - 50f * su, headCenter.y - 44f * su),
          size = Size(100f * su, 90f * su),
          style = Stroke(width = 2.8f * su, cap = StrokeCap.Round),
        )

        // Soft Chubby Heart-Shaped Face Mask
        val faceMaskBrush =
          Brush.radialGradient(
            colors = listOf(skinLight, skinWarm, skinShadow),
            center = Offset(headCenter.x + lightDir.x * 8f * su, headCenter.y + 4f * su),
            radius = 50f * su,
          )
        drawCircle(
          brush = faceMaskBrush,
          radius = 23f * su,
          center = Offset(headCenter.x - 16.5f * su, headCenter.y - 7f * su),
        )
        drawCircle(
          brush = faceMaskBrush,
          radius = 23f * su,
          center = Offset(headCenter.x + 16.5f * su, headCenter.y - 7f * su),
        )
        drawOval(
          brush = faceMaskBrush,
          topLeft = Offset(headCenter.x - 43f * su, headCenter.y - 1f * su),
          size = Size(86f * su, 44f * su),
        )
        drawOval(
          color = skinLight.copy(alpha = 0.48f),
          topLeft = Offset(headCenter.x - 24f * su, headCenter.y + 4f * su),
          size = Size(48f * su, 20f * su),
        )

        // Sweet Kawaii Rosy Blush Cheeks + tiny sparkle dots
        val cheekAlpha =
          if (reaction == MonkeyReaction.SURPRISE_BOOP || reaction == MonkeyReaction.TICKLE_GIGGLE) 0.82f
          else 0.56f
        val cheekColor = lerp(MonkeyCheek, tint, tAlpha * 0.22f)
        listOf(-27f, 27f).forEach { xOff ->
          val cheekCenter = Offset(headCenter.x + xOff * su, headCenter.y + 11.5f * su)
          drawOval(
            brush =
              Brush.radialGradient(
                colors =
                  listOf(
                    cheekColor.copy(alpha = cheekAlpha),
                    cheekColor.copy(alpha = cheekAlpha * 0.44f),
                    Color.Transparent,
                  ),
                center = cheekCenter,
                radius = 13.5f * su,
              ),
            topLeft = Offset(cheekCenter.x - 13.5f * su, cheekCenter.y - 8f * su),
            size = Size(27f * su, 16f * su),
          )
          // Tiny adorable kawaii blush highlight dot
          drawCircle(
            color = Color.White.copy(alpha = 0.55f),
            radius = 1.6f * su,
            center = Offset(cheekCenter.x - 3f * su, cheekCenter.y - 1.5f * su),
          )
        }

        // Big Glossy Puppy-Cute Eyes with Time-of-Day Expression & Natural Blinking
        drawMonkeyEyes(
          scenario = scenario,
          timePeriod = timePeriod,
          isPreviewing = isPreviewing,
          reaction = reaction,
          stairProgress = p,
          headCenter = headCenter,
          su = su,
          animTime = animTime,
          batterySaver = batterySaver,
          outline = outline,
          skinShadow = skinShadow,
          lightDir = lightDir,
        )

        // Cute Tiny Button Nose & Soft Nostrils
        drawOval(
          color = skinShadow.copy(alpha = 0.42f),
          topLeft = Offset(headCenter.x - 5.5f * su, headCenter.y + 6f * su),
          size = Size(11f * su, 6f * su),
        )
        drawCircle(color = Color(0xFF5D3A30), radius = 1.9f * su, center = Offset(headCenter.x - 3.6f * su, headCenter.y + 9.5f * su))
        drawCircle(color = Color(0xFF5D3A30), radius = 1.9f * su, center = Offset(headCenter.x + 3.6f * su, headCenter.y + 9.5f * su))

        // Time-of-Day Expressive Kawaii Mouth & Smile
        drawMonkeyMouth(
          scenario = scenario,
          timePeriod = timePeriod,
          isPreviewing = isPreviewing,
          reaction = reaction,
          stairProgress = p,
          headCenter = headCenter,
          su = su,
          outline = Color(0xFF522C22),
        )

        // Head Accessories (Nightcap, Chef Hat, Crown, Shades, Detective Cap, Bubblegum)
        drawScenarioHeadAccessory(
          scenario = scenario,
          timePeriod = timePeriod,
          isPreviewing = isPreviewing,
          facingSign = facingSign,
          headCenter = headCenter,
          u = su,
          animTime = animTime,
          outline = outline,
          lighting = animatedLighting,
        )

        // Foreground Props
        drawScenarioForegroundProps(
          scenario = scenario,
          timePeriod = timePeriod,
          isPreviewing = isPreviewing,
          center = monkeyCenter,
          rightHand = rightHand,
          leftHand = leftHand,
          u = su,
          animTime = animTime,
          outline = outline,
          lighting = animatedLighting,
        )

        if (reaction == MonkeyReaction.BANANA_TOSS) {
          val arcOffset = sin(animTime * 5f) * 28f * su
          drawBanana(
            center = Offset(headCenter.x + 48f * su, headCenter.y - 30f * su - abs(arcOffset)),
            scale = su * 1.05f,
            rotationDeg = animTime * 220f,
            outlineColor = outline,
            lighting = animatedLighting,
          )
        }

        if (stairPose?.showDizzyStars == true) {
          drawDizzyStars(headCenter = headCenter, u = su, progress = p, outline = outline)
        }
        }
      }

      if (!isStairSlip && reaction != MonkeyReaction.NONE) {
        drawThemeTapReactionFx(
          motionStyle = motionStyle,
          center = monkeyCenter,
          u = u,
          progress = tp,
        )
      }

      if (!isStairSlip && !isPreviewing) {
        drawThemeStageFrontProps(
          motionStyle = motionStyle,
          pose = pose,
          u = u,
          animTime = animTime,
          outline = outline,
          lighting = animatedLighting,
        )
      }
    }
  }
}

private fun computeHandPositions(
  scenario: MonkeyScenarioId,
  timePeriod: TimePeriod,
  isPreviewing: Boolean,
  pose: StagePose,
  reaction: MonkeyReaction,
  monkeyCenter: Offset,
  su: Float,
  animTime: Float,
  stairProgress: Float,
  batterySaver: Boolean,
): Pair<Offset, Offset> {
  val wave = if (batterySaver) 0f else sin(animTime * 7f) * 12f * su
  if (reaction == MonkeyReaction.STAIR_SLIP) {
    return if (stairProgress < 0.58f) {
      val climbArm = sin(stairProgress * 36f) * 16f * su
      Offset(monkeyCenter.x - 46f * su, monkeyCenter.y - 4f * su + climbArm) to
        Offset(monkeyCenter.x + 46f * su, monkeyCenter.y - 4f * su - climbArm)
    } else {
      val flail = sin(stairProgress * 44f) * 15f * su
      Offset(monkeyCenter.x - 58f * su, monkeyCenter.y - 26f * su + flail) to
        Offset(monkeyCenter.x + 58f * su, monkeyCenter.y - 26f * su - flail)
    }
  }
  if (reaction == MonkeyReaction.CHEEKY_WAVE) {
    return Offset(monkeyCenter.x - 44f * su, monkeyCenter.y + 30f * su) to
      Offset(monkeyCenter.x + 56f * su + wave * 0.5f, monkeyCenter.y - 36f * su + wave)
  }
  if (reaction == MonkeyReaction.TICKLE_GIGGLE) {
    return Offset(monkeyCenter.x - 50f * su, monkeyCenter.y - 8f * su + wave) to
      Offset(monkeyCenter.x + 50f * su, monkeyCenter.y - 8f * su - wave)
  }

  if (timePeriod == TimePeriod.LATE_NIGHT && !isPreviewing) {
    // Cozy hands hugging glowing star night-light while tiptoeing
    return Offset(monkeyCenter.x - 16f * su, monkeyCenter.y + 34f * su) to
      Offset(monkeyCenter.x + 16f * su, monkeyCenter.y + 34f * su)
  }

  if (!isPreviewing) {
    if (pose.isVineHanging) {
      // Overhead vine-hanging grip matching computeWorldOverheadGrip (+14f * su, -90f * su)
      val rightGrip = Offset(monkeyCenter.x + 14f * su, monkeyCenter.y - 90f * su)
      val leftHand =
        if (pose.twoHandVineGrip) {
          Offset(monkeyCenter.x - 14f * su, monkeyCenter.y - 88f * su)
        } else {
          // Reaching forward for the next canopy vine!
          Offset(monkeyCenter.x + 52f * su, monkeyCenter.y - 52f * su)
        }
      return leftHand to rightGrip
    }
    if (timePeriod == TimePeriod.NOON) {
      // Sailing in lagoon boat: waving joyfully while steering
      val sailWave = if (batterySaver) 0f else sin(animTime * 3.5f) * 7f * su
      return Offset(monkeyCenter.x - 42f * su, monkeyCenter.y + 24f * su) to
        Offset(monkeyCenter.x + 50f * su, monkeyCenter.y - 14f * su + sailWave)
    }
    if (pose.inAir) {
      // Playful mid-air jump / tree-bounce pose
      return Offset(monkeyCenter.x - 52f * su, monkeyCenter.y - 14f * su) to
        Offset(monkeyCenter.x + 52f * su, monkeyCenter.y - 16f * su)
    }
    if (pose.stridePhase != 0f) {
      val armSwing = sin(pose.stridePhase) * 14f * su
      return Offset(monkeyCenter.x - 44f * su - armSwing * 0.45f, monkeyCenter.y + 30f * su - armSwing * 0.35f) to
        Offset(monkeyCenter.x + 48f * su, monkeyCenter.y + 8f * su)
    }
  }

  return when (scenario) {
    MonkeyScenarioId.TROPICAL_DISCO -> {
      val beat = if (batterySaver) 0f else sin(animTime * 5f) * 24f * su
      Offset(monkeyCenter.x - 54f * su, monkeyCenter.y - 18f * su + beat) to
        Offset(monkeyCenter.x + 54f * su, monkeyCenter.y - 18f * su - beat)
    }
    MonkeyScenarioId.YOGA_ZEN ->
      Offset(monkeyCenter.x - 36f * su, monkeyCenter.y + 46f * su) to
        Offset(monkeyCenter.x + 36f * su, monkeyCenter.y + 46f * su)
    MonkeyScenarioId.BANANA_LUNCH ->
      Offset(monkeyCenter.x - 50f * su, monkeyCenter.y + 10f * su) to
        Offset(monkeyCenter.x + 50f * su, monkeyCenter.y + 10f * su)
    MonkeyScenarioId.CHEF_BANANINI,
    MonkeyScenarioId.MORNING_COFFEE,
    MonkeyScenarioId.TEATIME_DETECTIVE,
    MonkeyScenarioId.STAR_GAZER ->
      Offset(monkeyCenter.x - 44f * su, monkeyCenter.y + 34f * su) to
        Offset(monkeyCenter.x + 48f * su, monkeyCenter.y + 8f * su)
    MonkeyScenarioId.ZOOMIES_DASH -> {
      val pump = if (batterySaver) 0f else sin(animTime * 10f) * 14f * su
      Offset(monkeyCenter.x - 48f * su, monkeyCenter.y + 20f * su + pump) to
        Offset(monkeyCenter.x + 48f * su, monkeyCenter.y + 20f * su - pump)
    }
    MonkeyScenarioId.PARTY_KING ->
      Offset(monkeyCenter.x - 52f * su, monkeyCenter.y - 18f * su) to
        Offset(monkeyCenter.x + 52f * su, monkeyCenter.y - 18f * su)
    else ->
      Offset(monkeyCenter.x - 44f * su, monkeyCenter.y + 34f * su) to
        Offset(monkeyCenter.x + 44f * su, monkeyCenter.y + 34f * su)
  }
}

private fun DrawScope.drawMonkeyEyes(
  scenario: MonkeyScenarioId,
  timePeriod: TimePeriod,
  isPreviewing: Boolean,
  reaction: MonkeyReaction,
  stairProgress: Float,
  headCenter: Offset,
  su: Float,
  animTime: Float,
  batterySaver: Boolean,
  outline: Color,
  skinShadow: Color,
  lightDir: Offset,
) {
  val leftEye = Offset(headCenter.x - 18f * su, headCenter.y - 3.5f * su)
  val rightEye = Offset(headCenter.x + 18f * su, headCenter.y - 3.5f * su)

  val isStairFalling = reaction == MonkeyReaction.STAIR_SLIP && stairProgress >= 0.58f
  val isLateNightCozy = timePeriod == TimePeriod.LATE_NIGHT && !isPreviewing && reaction == MonkeyReaction.NONE

  val cyclePos = (animTime % (2f * PI.toFloat())) / (2f * PI.toFloat())
  val blinkClosed =
    if (batterySaver || isStairFalling) 0f
    else if (cyclePos > 0.92f) sin(((cyclePos - 0.92f) / 0.08f) * PI.toFloat()).coerceIn(0f, 1f)
    else 0f

  // Sleepy Late Night or Sunset Yoga peaceful closed eyes
  if (isLateNightCozy ||
    (scenario == MonkeyScenarioId.YOGA_ZEN && reaction != MonkeyReaction.STAIR_SLIP) ||
    blinkClosed > 0.85f
  ) {
    listOf(leftEye, rightEye).forEach { eye ->
      drawArc(
        color = Color(0xFF4A271E),
        startAngle = 15f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(eye.x - 9f * su, eye.y - 3.5f * su),
        size = Size(18f * su, 10f * su),
        style = Stroke(width = 2.6f * su, cap = StrokeCap.Round),
      )
    }
    return
  }

  if (reaction == MonkeyReaction.TICKLE_GIGGLE) {
    listOf(leftEye, rightEye).forEach { eye ->
      drawArc(
        color = Color(0xFF4A271E),
        startAngle = 195f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(eye.x - 9f * su, eye.y - 4f * su),
        size = Size(18f * su, 11f * su),
        style = Stroke(width = 3.0f * su, cap = StrokeCap.Round),
      )
    }
    return
  }

  // Morning cozy slightly relaxed lids; Night starry wide-open wonder eyes
  val morningSquint =
    if (timePeriod == TimePeriod.MORNING && reaction == MonkeyReaction.NONE) 0.16f else 0f
  val eyeScaleY = (1f - blinkClosed * 0.78f - morningSquint).coerceIn(0.22f, 1f)

  listOfIndexed(leftEye, rightEye) { idx, eye ->
    if (idx == 1 && reaction == MonkeyReaction.CHEEKY_WAVE) {
      drawArc(
        color = Color(0xFF4A271E),
        startAngle = 195f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(eye.x - 9f * su, eye.y - 4f * su),
        size = Size(18f * su, 11f * su),
        style = Stroke(width = 3.0f * su, cap = StrokeCap.Round),
      )
    } else {
      val radius =
        when {
          isStairFalling -> 13.0f * su
          reaction == MonkeyReaction.SURPRISE_BOOP -> 12.6f * su
          timePeriod == TimePeriod.NIGHT && reaction == MonkeyReaction.NONE -> 12.4f * su
          else -> 11.8f * su
        }
      drawOval(
        color = skinShadow.copy(alpha = 0.28f),
        topLeft = Offset(eye.x - radius * 1.12f, eye.y - radius * 1.10f * eyeScaleY),
        size = Size(radius * 2.24f, radius * 2.20f * eyeScaleY),
      )
      drawOval(
        brush =
          Brush.verticalGradient(
            colors = listOf(Color(0xFFEEF2F7), Color(0xFFFFFFFF), Color(0xFFFDF8F4)),
            startY = eye.y - radius * eyeScaleY,
            endY = eye.y + radius * eyeScaleY,
          ),
        topLeft = Offset(eye.x - radius, eye.y - radius * eyeScaleY),
        size = Size(radius * 2f, radius * 2f * eyeScaleY),
      )
      val irisR = radius * (if (isStairFalling) 0.56f else 0.82f)
      drawOval(
        brush =
          Brush.radialGradient(
            colors = listOf(Color(0xFF8C4E2B), Color(0xFF4E2612), Color(0xFF281207)),
            center = Offset(eye.x + irisR * 0.14f, eye.y + irisR * 0.18f),
            radius = irisR * 1.1f,
          ),
        topLeft = Offset(eye.x - irisR, eye.y - irisR * eyeScaleY),
        size = Size(irisR * 2f, irisR * 2f * eyeScaleY),
      )
      val pupilR = irisR * (if (isStairFalling) 0.55f else 0.64f)
      drawOval(
        color = Color(0xFF160A05),
        topLeft = Offset(eye.x - pupilR, eye.y - pupilR * eyeScaleY),
        size = Size(pupilR * 2f, pupilR * 2f * eyeScaleY),
      )
      val glintShiftX = (lightDir.x * 0.12f - 0.25f) * radius
      val primaryGlintCenter = Offset(eye.x + glintShiftX, eye.y - radius * 0.28f * eyeScaleY)
      drawCircle(
        color = Color.White.copy(alpha = 0.97f),
        radius = radius * 0.30f,
        center = primaryGlintCenter,
      )
      // Extra 4-point star sparkle reflection at Night!
      if (timePeriod == TimePeriod.NIGHT && reaction == MonkeyReaction.NONE) {
        val starR = radius * 0.44f
        drawLine(
          color = Color.White.copy(alpha = 0.90f),
          start = Offset(primaryGlintCenter.x - starR, primaryGlintCenter.y),
          end = Offset(primaryGlintCenter.x + starR, primaryGlintCenter.y),
          strokeWidth = 1.4f * su,
          cap = StrokeCap.Round,
        )
        drawLine(
          color = Color.White.copy(alpha = 0.90f),
          start = Offset(primaryGlintCenter.x, primaryGlintCenter.y - starR),
          end = Offset(primaryGlintCenter.x, primaryGlintCenter.y + starR),
          strokeWidth = 1.4f * su,
          cap = StrokeCap.Round,
        )
      }
      drawCircle(
        color = Color.White.copy(alpha = 0.85f),
        radius = radius * 0.14f,
        center = Offset(eye.x - glintShiftX * 0.82f, eye.y + radius * 0.26f * eyeScaleY),
      )
      drawArc(
        color = outline.copy(alpha = 0.55f),
        startAngle = 200f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(eye.x - radius, eye.y - radius * eyeScaleY),
        size = Size(radius * 2f, radius * 2f * eyeScaleY),
        style = Stroke(width = 1.7f * su, cap = StrokeCap.Round),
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

private fun DrawScope.drawMonkeyMouth(
  scenario: MonkeyScenarioId,
  timePeriod: TimePeriod,
  isPreviewing: Boolean,
  reaction: MonkeyReaction,
  stairProgress: Float,
  headCenter: Offset,
  su: Float,
  outline: Color,
) {
  val isStairFalling = reaction == MonkeyReaction.STAIR_SLIP && stairProgress >= 0.58f
  val isLateNightCozy = timePeriod == TimePeriod.LATE_NIGHT && !isPreviewing && reaction == MonkeyReaction.NONE
  val isNightWonder = timePeriod == TimePeriod.NIGHT && scenario == MonkeyScenarioId.STAR_GAZER && reaction == MonkeyReaction.NONE
  val isBrightDayLaugh =
    (timePeriod == TimePeriod.NOON || timePeriod == TimePeriod.AFTERNOON) &&
      reaction == MonkeyReaction.NONE &&
      scenario != MonkeyScenarioId.BUBBLEGUM_POP

  when {
    reaction == MonkeyReaction.TICKLE_GIGGLE ||
      reaction == MonkeyReaction.BANANA_TOSS ||
      isBrightDayLaugh -> {
      drawArc(
        color = Color(0xFFB71C1C),
        startAngle = 0f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(headCenter.x - 13f * su, headCenter.y + 13f * su),
        size = Size(26f * su, 17f * su),
      )
      drawOval(
        color = Color(0xFFFF8A80),
        topLeft = Offset(headCenter.x - 7f * su, headCenter.y + 20f * su),
        size = Size(14f * su, 8f * su),
      )
      drawArc(
        color = outline,
        startAngle = 0f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(headCenter.x - 13f * su, headCenter.y + 13f * su),
        size = Size(26f * su, 17f * su),
        style = Stroke(width = 2.0f * su, cap = StrokeCap.Round),
      )
    }

    isLateNightCozy -> {
      // Cute tiny sleepy yawn / peaceful 'o' mouth
      drawOval(
        brush =
          Brush.radialGradient(
            colors = listOf(Color(0xFFE57373), Color(0xFF9E2A2B)),
            center = Offset(headCenter.x, headCenter.y + 20f * su),
            radius = 5.5f * su,
          ),
        topLeft = Offset(headCenter.x - 4.2f * su, headCenter.y + 16f * su),
        size = Size(8.4f * su, 9.5f * su),
      )
      drawOval(
        color = outline,
        topLeft = Offset(headCenter.x - 4.2f * su, headCenter.y + 16f * su),
        size = Size(8.4f * su, 9.5f * su),
        style = Stroke(width = 1.6f * su),
      )
    }

    isStairFalling ||
      reaction == MonkeyReaction.SURPRISE_BOOP ||
      scenario == MonkeyScenarioId.BUBBLEGUM_POP ||
      isNightWonder -> {
      val mouthR = if (isStairFalling) 7.5f * su else if (isNightWonder) 4.8f * su else 5.5f * su
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(Color(0xFFE53935), Color(0xFF9E1C1C)),
            center = Offset(headCenter.x, headCenter.y + 20f * su),
            radius = mouthR,
          ),
        radius = mouthR,
        center = Offset(headCenter.x, headCenter.y + 20f * su),
      )
      drawCircle(
        color = outline,
        radius = mouthR,
        center = Offset(headCenter.x, headCenter.y + 20f * su),
        style = Stroke(width = 1.8f * su),
      )
    }

    else -> {
      // Sweet kawaii `:3` smile for Morning & Sunset
      drawArc(
        color = outline,
        startAngle = 10f,
        sweepAngle = 155f,
        useCenter = false,
        topLeft = Offset(headCenter.x - 12.5f * su, headCenter.y + 13.5f * su),
        size = Size(13f * su, 10f * su),
        style = Stroke(width = 2.3f * su, cap = StrokeCap.Round),
      )
      drawArc(
        color = outline,
        startAngle = 15f,
        sweepAngle = 155f,
        useCenter = false,
        topLeft = Offset(headCenter.x - 0.5f * su, headCenter.y + 13.5f * su),
        size = Size(13f * su, 10f * su),
        style = Stroke(width = 2.3f * su, cap = StrokeCap.Round),
      )
    }
  }
}
