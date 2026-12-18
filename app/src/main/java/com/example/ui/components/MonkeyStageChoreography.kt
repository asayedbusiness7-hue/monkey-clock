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
import com.example.model.ThemeMotionStyle
import com.example.ui.theme.HeroLighting
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

internal data class StageBounds(
  val leftX: Float,
  val rightX: Float,
  val midX: Float,
  val highY: Float,
  val groundY: Float,
  val u: Float,
  val canvasW: Float,
  val canvasH: Float,
)

internal data class StagePose(
  val center: Offset,
  val groundShadowCenter: Offset,
  val shadowScale: Float,
  val rotationDeg: Float,
  val facingSign: Float,
  val squashX: Float,
  val squashY: Float,
  val stridePhase: Float,
  val inAir: Boolean,
  val isVineHanging: Boolean = false,
  val twoHandVineGrip: Boolean = false,
  val treeBendLeft: Float = 0f,
  val treeBendRight: Float = 0f,
  val vineAnchor: Offset? = null,
  val idleVineAnchors: List<Offset> = emptyList(),
  val trailHistory: List<Offset> = emptyList(),
  val bounceImpactCenter: Offset? = null,
  val bounceImpactStrength: Float = 0f,
)

internal fun computeThemeStagePose(
  motionStyle: ThemeMotionStyle,
  bounds: StageBounds,
  stagePhase: Float,
  animTime: Float,
  batterySaver: Boolean,
  isPreviewing: Boolean,
): StagePose {
  val u = bounds.u
  if (batterySaver || isPreviewing) {
    val staticCenter = Offset(bounds.midX, bounds.groundY)
    return StagePose(
      center = staticCenter,
      groundShadowCenter = Offset(staticCenter.x, bounds.groundY + 78f * u),
      shadowScale = 1f,
      rotationDeg = 0f,
      facingSign = 1f,
      squashX = 1f,
      squashY = 1f,
      stridePhase = 0f,
      inAir = false,
    )
  }

  return when (motionStyle) {
    ThemeMotionStyle.BEACH_WALK -> computeWalkPose(bounds, stagePhase, slowSleepWalk = false)
    ThemeMotionStyle.COZY_SLEEPWALK -> computeWalkPose(bounds, stagePhase, slowSleepWalk = true)
    ThemeMotionStyle.LAGOON_SAIL -> computeSailPose(bounds, stagePhase, animTime)
    ThemeMotionStyle.HILL_JUMP -> computeHillJumpPose(bounds, stagePhase)
    ThemeMotionStyle.TREE_BOUNCE -> computeTreeBouncePose(bounds, stagePhase)
    ThemeMotionStyle.STAR_MOON_JUMP -> computeMoonJumpPose(bounds, stagePhase)
  }
}

private fun smoothStep(t: Float): Float {
  val c = t.coerceIn(0f, 1f)
  return c * c * (3f - 2f * c)
}

private fun lerpStage(start: Float, stop: Float, fraction: Float): Float =
  start + (stop - start) * fraction.coerceIn(0f, 1f)

private fun lerpOffset(start: Offset, stop: Offset, fraction: Float): Offset =
  Offset(lerpStage(start.x, stop.x, fraction), lerpStage(start.y, stop.y, fraction))

private fun computeWalkPose(
  bounds: StageBounds,
  t: Float,
  slowSleepWalk: Boolean,
): StagePose {
  val u = bounds.u
  val margin = if (slowSleepWalk) 18f * u else 4f * u
  val minX = bounds.leftX + margin
  val maxX = bounds.rightX - margin
  val stepCycles = if (slowSleepWalk) 4f else 6f
  val bobAmp = if (slowSleepWalk) 2.2f * u else 4.0f * u

  val x: Float
  val stridePhase: Float
  val facing: Float

  when {
    t < 0.43f -> {
      val p = smoothStep(t / 0.43f)
      x = lerpStage(minX, maxX, p)
      stridePhase = p * stepCycles * 2f * PI.toFloat()
      facing = 1f
    }
    t < 0.50f -> {
      val p = (t - 0.43f) / 0.07f
      x = maxX
      stridePhase = 0f
      facing = if (p < 0.45f) 1f else lerpStage(1f, -1f, smoothStep((p - 0.45f) / 0.55f))
    }
    t < 0.93f -> {
      val p = smoothStep((t - 0.50f) / 0.43f)
      x = lerpStage(maxX, minX, p)
      stridePhase = p * stepCycles * 2f * PI.toFloat()
      facing = -1f
    }
    else -> {
      val p = (t - 0.93f) / 0.07f
      x = minX
      stridePhase = 0f
      facing = if (p < 0.45f) -1f else lerpStage(-1f, 1f, smoothStep((p - 0.45f) / 0.55f))
    }
  }

  val stepBob = -abs(sin(stridePhase)) * bobAmp
  val center = Offset(x, bounds.groundY + stepBob)
  val sway = sin(stridePhase) * (if (slowSleepWalk) 1.8f else 3.2f)

  val trail =
    if (!slowSleepWalk && stridePhase != 0f) {
      listOf(1, 2, 3).map { idx ->
        Offset(
          x - (if (facing >= 0f) 1f else -1f) * (24f + idx * 24f) * u,
          bounds.groundY + 76f * u,
        )
      }
    } else {
      emptyList()
    }

  return StagePose(
    center = center,
    groundShadowCenter = Offset(x, bounds.groundY + 78f * u),
    shadowScale = (1f + stepBob / (80f * u)).coerceIn(0.88f, 1.05f),
    rotationDeg = sway,
    facingSign = if (abs(facing) < 0.14f) (if (facing >= 0f) 0.14f else -0.14f) else facing,
    squashX = 1f,
    squashY = 1f,
    stridePhase = stridePhase,
    inAir = false,
    trailHistory = trail,
  )
}

private fun computeSailPose(
  bounds: StageBounds,
  t: Float,
  animTime: Float,
): StagePose {
  val u = bounds.u
  val waterY = lerpStage(bounds.highY, bounds.groundY, 0.72f)

  val x: Float
  val facing: Float
  when {
    t < 0.46f -> {
      val p = smoothStep(t / 0.46f)
      x = lerpStage(bounds.leftX, bounds.rightX, p)
      facing = 1f
    }
    t < 0.50f -> {
      val p = (t - 0.46f) / 0.04f
      x = bounds.rightX
      facing = lerpStage(1f, -1f, smoothStep(p))
    }
    t < 0.96f -> {
      val p = smoothStep((t - 0.50f) / 0.46f)
      x = lerpStage(bounds.rightX, bounds.leftX, p)
      facing = -1f
    }
    else -> {
      val p = (t - 0.96f) / 0.04f
      x = bounds.leftX
      facing = lerpStage(-1f, 1f, smoothStep(p))
    }
  }

  val waveBob = sin(animTime * 2f) * 6.5f * u
  val wavePitch = cos(animTime * 2f) * 4.2f
  val center = Offset(x, waterY + waveBob)

  return StagePose(
    center = center,
    groundShadowCenter = Offset(x, waterY + 72f * u),
    shadowScale = 0.95f,
    rotationDeg = wavePitch,
    facingSign = if (abs(facing) < 0.16f) (if (facing >= 0f) 0.16f else -0.16f) else facing,
    squashX = 1f,
    squashY = 1f,
    stridePhase = 0f,
    inAir = false,
  )
}

private fun computeHillJumpPose(
  bounds: StageBounds,
  t: Float,
): StagePose {
  val u = bounds.u
  val hillLeft = Offset(bounds.leftX, lerpStage(bounds.highY, bounds.groundY, 0.26f))
  val stoneMid = Offset(bounds.midX, bounds.groundY)
  val bankRight = Offset(bounds.rightX, lerpStage(bounds.highY, bounds.groundY, 0.42f))
  val canopyVineAnchor = Offset(bounds.midX + 18f * u, 0f)
  val vineStart = Offset(lerpStage(bounds.rightX, bounds.midX, 0.22f), lerpStage(bounds.highY, bounds.groundY, 0.14f))
  val vineEnd = Offset(lerpStage(bounds.leftX, bounds.midX, 0.18f), lerpStage(bounds.highY, bounds.groundY, 0.16f))

  return when {
    // 1. Leap from left rocky hill onto center waterfall boulder
    t < 0.27f -> {
      val localT = t / 0.27f
      val (pos, sx, sy, inAir, tilt, impact) =
        evaluateJumpSegment(start = hillLeft, end = stoneMid, p = localT, arcHeight = 80f * u, u = u)
      val shadowY = lerpStage(hillLeft.y, stoneMid.y, smoothStep(((localT - 0.14f) / 0.72f).coerceIn(0f, 1f))) + 78f * u
      StagePose(
        center = pos,
        groundShadowCenter = Offset(pos.x, shadowY),
        shadowScale = (1f - ((shadowY - 78f * u - pos.y) / (220f * u))).coerceIn(0.45f, 1f),
        rotationDeg = tilt,
        facingSign = 1f,
        squashX = sx,
        squashY = sy,
        stridePhase = 0f,
        inAir = inAir,
        idleVineAnchors = listOf(canopyVineAnchor),
        bounceImpactCenter = if (impact > 0.05f) Offset(pos.x, shadowY - 4f * u) else null,
        bounceImpactStrength = impact,
      )
    }

    // 2. Bounce from center boulder to right jungle tree bank
    t < 0.54f -> {
      val localT = (t - 0.27f) / 0.27f
      val (pos, sx, sy, inAir, tilt, impact) =
        evaluateJumpSegment(start = stoneMid, end = bankRight, p = localT, arcHeight = 90f * u, u = u)
      val shadowY = lerpStage(stoneMid.y, bankRight.y, smoothStep(((localT - 0.14f) / 0.72f).coerceIn(0f, 1f))) + 78f * u
      StagePose(
        center = pos,
        groundShadowCenter = Offset(pos.x, shadowY),
        shadowScale = (1f - ((shadowY - 78f * u - pos.y) / (220f * u))).coerceIn(0.45f, 1f),
        rotationDeg = tilt,
        facingSign = 1f,
        squashX = sx,
        squashY = sy,
        stridePhase = 0f,
        inAir = inAir,
        idleVineAnchors = listOf(canopyVineAnchor),
        bounceImpactCenter = if (impact > 0.05f) Offset(pos.x, shadowY - 4f * u) else null,
        bounceImpactStrength = impact,
      )
    }

    // 3. Spring from right tree bank up to grab the hanging canopy vine
    t < 0.66f -> {
      val localT = smoothStep((t - 0.54f) / 0.12f)
      val arc = sin(localT * PI.toFloat()) * 42f * u
      val pos = Offset(lerpStage(bankRight.x, vineStart.x, localT), lerpStage(bankRight.y, vineStart.y, localT) - arc)
      StagePose(
        center = pos,
        groundShadowCenter = Offset(pos.x, bounds.groundY + 78f * u),
        shadowScale = 0.52f,
        rotationDeg = cos(localT * PI.toFloat()) * 10f,
        facingSign = -1f,
        squashX = 0.94f,
        squashY = 1.07f,
        stridePhase = 0f,
        inAir = true,
        idleVineAnchors = listOf(canopyVineAnchor),
      )
    }

    // 4. Hang & swing smoothly across the waterfall from the overhead canopy vine!
    t < 0.88f -> {
      val p = smoothStep((t - 0.66f) / 0.22f)
      val dip = sin(p * PI.toFloat()) * 70f * u
      val pos = Offset(lerpStage(vineStart.x, vineEnd.x, p), lerpStage(vineStart.y, vineEnd.y, p) + dip)
      val swingAngle = cos(p * PI.toFloat()) * 18f
      StagePose(
        center = pos,
        groundShadowCenter = Offset(pos.x, bounds.groundY + 78f * u),
        shadowScale = 0.48f,
        rotationDeg = swingAngle,
        facingSign = -1f,
        squashX = 0.96f,
        squashY = 1.05f,
        stridePhase = 0f,
        inAir = true,
        isVineHanging = true,
        twoHandVineGrip = true,
        vineAnchor = canopyVineAnchor,
      )
    }

    // 5. Release vine and drop onto the left rocky hill ledge
    else -> {
      val localT = (t - 0.88f) / 0.12f
      val dropT = smoothStep(localT.coerceIn(0f, 0.72f) / 0.72f)
      val landBounce = if (localT > 0.72f) sin(((localT - 0.72f) / 0.28f) * PI.toFloat()) else 0f
      val pos = Offset(lerpStage(vineEnd.x, hillLeft.x, dropT), lerpStage(vineEnd.y, hillLeft.y, dropT) + landBounce * 6f * u)
      val shadowY = hillLeft.y + 78f * u
      StagePose(
        center = pos,
        groundShadowCenter = Offset(pos.x, shadowY),
        shadowScale = lerpStage(0.50f, 1f, dropT),
        rotationDeg = (1f - dropT) * -10f,
        facingSign = -1f,
        squashX = 1f + landBounce * 0.14f,
        squashY = 1f - landBounce * 0.12f,
        stridePhase = 0f,
        inAir = localT < 0.72f,
        idleVineAnchors = listOf(canopyVineAnchor),
        bounceImpactCenter = if (landBounce > 0.05f) Offset(pos.x, shadowY - 4f * u) else null,
        bounceImpactStrength = landBounce,
      )
    }
  }
}

private fun computeTreeBouncePose(
  bounds: StageBounds,
  t: Float,
): StagePose {
  val u = bounds.u
  val palmRight = Offset(bounds.rightX, lerpStage(bounds.highY, bounds.groundY, 0.18f))
  val palmMid = Offset(bounds.midX + 6f * u, lerpStage(bounds.highY, bounds.groundY, 0.24f))
  val palmLeft = Offset(bounds.leftX, lerpStage(bounds.highY, bounds.groundY, 0.32f))
  val beachMid = Offset(bounds.midX, bounds.groundY)

  val rightVineAnchor = Offset(lerpStage(bounds.midX, bounds.rightX, 0.48f), 0f)
  val leftVineAnchor = Offset(lerpStage(bounds.leftX, bounds.midX, 0.48f), 0f)

  return when {
    // Part 1: Hang & swing on Vine 1 from right palm tree to mid canopy
    t < 0.28f -> {
      val p = smoothStep(t / 0.28f)
      val arcDip = sin(p * PI.toFloat()) * 64f * u
      val pos = Offset(lerpStage(palmRight.x, palmMid.x, p), lerpStage(palmRight.y, palmMid.y, p) + arcDip)
      val swingAngle = cos(p * PI.toFloat()) * 18f
      StagePose(
        center = pos,
        groundShadowCenter = Offset(pos.x, bounds.groundY + 78f * u),
        shadowScale = 0.48f,
        rotationDeg = swingAngle,
        facingSign = -1f,
        squashX = 0.96f,
        squashY = 1.05f,
        stridePhase = 0f,
        inAir = true,
        isVineHanging = true,
        twoHandVineGrip = false,
        vineAnchor = rightVineAnchor,
        idleVineAnchors = listOf(leftVineAnchor),
        treeBendRight = if (t < 0.06f) sin((t / 0.06f) * PI.toFloat()) * 0.65f else 0f,
      )
    }

    // Part 2: Mid-air vine transfer! Catch Vine 2 and swing onto the left palm tree
    t < 0.56f -> {
      val p = smoothStep((t - 0.28f) / 0.28f)
      val arcDip = sin(p * PI.toFloat()) * 64f * u
      val pos = Offset(lerpStage(palmMid.x, palmLeft.x, p), lerpStage(palmMid.y, palmLeft.y, p) + arcDip)
      val swingAngle = cos(p * PI.toFloat()) * 18f
      StagePose(
        center = pos,
        groundShadowCenter = Offset(pos.x, bounds.groundY + 78f * u),
        shadowScale = 0.48f,
        rotationDeg = swingAngle,
        facingSign = -1f,
        squashX = 0.96f,
        squashY = 1.05f,
        stridePhase = 0f,
        inAir = true,
        isVineHanging = true,
        twoHandVineGrip = true,
        vineAnchor = leftVineAnchor,
        idleVineAnchors = listOf(rightVineAnchor),
      )
    }

    // Part 3: Bounce off springy left palm branch down to golden beach
    t < 0.78f -> {
      val localT = (t - 0.56f) / 0.22f
      val bendLeft = if (localT < 0.24f) sin((localT / 0.24f) * PI.toFloat()) else 0f
      val (pos, sx, sy, inAir, tilt, impact) =
        evaluateJumpSegment(start = palmLeft, end = beachMid, p = localT, arcHeight = 72f * u, u = u)
      val shadowY = lerpStage(palmLeft.y, beachMid.y, ((localT - 0.14f) / 0.72f).coerceIn(0f, 1f)) + 78f * u
      StagePose(
        center = pos,
        groundShadowCenter = Offset(pos.x, shadowY),
        shadowScale = (1f - ((shadowY - 78f * u - pos.y) / (210f * u))).coerceIn(0.45f, 1f),
        rotationDeg = tilt,
        facingSign = 1f,
        squashX = sx,
        squashY = sy,
        stridePhase = 0f,
        inAir = inAir,
        idleVineAnchors = listOf(leftVineAnchor, rightVineAnchor),
        treeBendLeft = bendLeft,
        bounceImpactCenter = if (impact > 0.05f) Offset(pos.x, shadowY - 4f * u) else null,
        bounceImpactStrength = impact,
      )
    }

    // Part 4: Spring high back up to the right palm canopy to grab Vine 1 again
    else -> {
      val localT = (t - 0.78f) / 0.22f
      val bendRight = if (localT > 0.78f) sin(((localT - 0.78f) / 0.22f) * PI.toFloat()) else 0f
      val (pos, sx, sy, inAir, tilt, impact) =
        evaluateJumpSegment(start = beachMid, end = palmRight, p = localT, arcHeight = 112f * u, u = u)
      val shadowY = lerpStage(beachMid.y, palmRight.y, ((localT - 0.14f) / 0.72f).coerceIn(0f, 1f)) + 78f * u
      StagePose(
        center = pos,
        groundShadowCenter = Offset(pos.x, shadowY),
        shadowScale = (1f - ((shadowY - 78f * u - pos.y) / (220f * u))).coerceIn(0.45f, 1f),
        rotationDeg = tilt,
        facingSign = 1f,
        squashX = sx,
        squashY = sy,
        stridePhase = 0f,
        inAir = inAir,
        idleVineAnchors = listOf(leftVineAnchor, rightVineAnchor),
        treeBendRight = bendRight,
        bounceImpactCenter = if (impact > 0.05f) Offset(pos.x, shadowY - 4f * u) else null,
        bounceImpactStrength = impact,
      )
    }
  }
}

private fun computeMoonJumpPose(
  bounds: StageBounds,
  t: Float,
): StagePose {
  val u = bounds.u
  val leftSpot = Offset(bounds.leftX, bounds.groundY)
  val rightSpot = Offset(bounds.rightX, bounds.groundY)
  val vineCatchLeft = Offset(lerpStage(bounds.leftX, bounds.midX, 0.42f), lerpStage(bounds.highY, bounds.groundY, 0.22f))
  val vineReleaseRight = Offset(lerpStage(bounds.midX, bounds.rightX, 0.58f), lerpStage(bounds.highY, bounds.groundY, 0.22f))
  val nightTreeVineAnchor = Offset(bounds.midX, 0f)
  val maxJumpH = (bounds.groundY - bounds.highY).coerceIn(72f * u, 138f * u)

  val pos: Offset
  val facing: Float
  val inAir: Boolean
  val isHanging: Boolean
  val sx: Float
  val sy: Float
  val tilt: Float
  var activeAnchor: Offset? = null
  val idleAnchors = mutableListOf<Offset>()
  val trail = mutableListOf<Offset>()

  when {
    // 1. Floaty moon-jump up to catch the coastal tree vine
    t < 0.20f -> {
      val airT = smoothStep(t / 0.20f)
      val arc = sin(airT * PI.toFloat()) * (44f * u)
      pos = Offset(lerpStage(leftSpot.x, vineCatchLeft.x, airT), lerpStage(leftSpot.y, vineCatchLeft.y, airT) - arc)
      facing = 1f
      inAir = true
      isHanging = false
      sx = 0.95f
      sy = 1.05f
      tilt = cos(airT * PI.toFloat()) * 10f
      idleAnchors += nightTreeVineAnchor
      for (k in 1..3) {
        val tk = (airT - k * 0.09f).coerceAtLeast(0f)
        trail += Offset(lerpStage(leftSpot.x, vineCatchLeft.x, tk), lerpStage(leftSpot.y, vineCatchLeft.y, tk) - sin(tk * PI.toFloat()) * 44f * u)
      }
    }
    // 2. Swing gracefully hanging from the moonlit coastal tree vine
    t < 0.42f -> {
      val p = smoothStep((t - 0.20f) / 0.22f)
      val dip = sin(p * PI.toFloat()) * 58f * u
      pos = Offset(lerpStage(vineCatchLeft.x, vineReleaseRight.x, p), lerpStage(vineCatchLeft.y, vineReleaseRight.y, p) + dip)
      facing = 1f
      inAir = true
      isHanging = true
      sx = 0.96f
      sy = 1.04f
      tilt = cos(p * PI.toFloat()) * 15f
      activeAnchor = nightTreeVineAnchor
      for (k in 1..3) {
        val tk = (p - k * 0.08f).coerceAtLeast(0f)
        trail += Offset(lerpStage(vineCatchLeft.x, vineReleaseRight.x, tk), lerpStage(vineCatchLeft.y, vineReleaseRight.y, tk) + sin(tk * PI.toFloat()) * 58f * u)
      }
    }
    // 3. Float softly down onto right moonlit dune
    t < 0.54f -> {
      val airT = smoothStep((t - 0.42f) / 0.12f)
      val arc = sin(airT * PI.toFloat()) * 22f * u
      pos = Offset(lerpStage(vineReleaseRight.x, rightSpot.x, airT), lerpStage(vineReleaseRight.y, rightSpot.y, airT) - arc)
      facing = 1f
      inAir = airT < 0.92f
      isHanging = false
      sx = if (airT > 0.90f) 1.10f else 0.96f
      sy = if (airT > 0.90f) 0.90f else 1.04f
      tilt = (1f - airT) * -8f
      idleAnchors += nightTreeVineAnchor
    }
    // 4. Stargaze on right dune & turn around
    t < 0.64f -> {
      val p = (t - 0.54f) / 0.10f
      pos = rightSpot
      facing = if (p < 0.65f) 1f else lerpStage(1f, -1f, smoothStep((p - 0.65f) / 0.35f))
      inAir = false
      isHanging = false
      sx = 1f
      sy = 1f
      tilt = 0f
      idleAnchors += nightTreeVineAnchor
    }
    // 5. High floaty moon-jump back to left dune
    t < 0.90f -> {
      val airT = smoothStep((t - 0.64f) / 0.26f)
      val arc = sin(airT * PI.toFloat()) * maxJumpH
      pos = Offset(lerpStage(rightSpot.x, leftSpot.x, airT), bounds.groundY - arc)
      facing = -1f
      inAir = airT in 0.04f..0.96f
      isHanging = false
      sx = if (airT < 0.08f || airT > 0.92f) 1.10f else 0.95f
      sy = if (airT < 0.08f || airT > 0.92f) 0.90f else 1.05f
      tilt = cos(airT * PI.toFloat()) * 10f
      idleAnchors += nightTreeVineAnchor
      for (k in 1..4) {
        val tk = (airT - k * 0.06f).coerceAtLeast(0f)
        trail += Offset(lerpStage(rightSpot.x, leftSpot.x, tk), bounds.groundY - sin(tk * PI.toFloat()) * maxJumpH)
      }
    }
    // 6. Stargaze on left dune & turn back
    else -> {
      val p = (t - 0.90f) / 0.10f
      pos = leftSpot
      facing = if (p < 0.65f) -1f else lerpStage(-1f, 1f, smoothStep((p - 0.65f) / 0.35f))
      inAir = false
      isHanging = false
      sx = 1f
      sy = 1f
      tilt = 0f
      idleAnchors += nightTreeVineAnchor
    }
  }

  val shadowScale = (1f - ((bounds.groundY - pos.y) / (200f * u))).coerceIn(0.45f, 1f)
  return StagePose(
    center = pos,
    groundShadowCenter = Offset(pos.x, bounds.groundY + 78f * u),
    shadowScale = shadowScale,
    rotationDeg = tilt,
    facingSign = if (abs(facing) < 0.16f) (if (facing >= 0f) 0.16f else -0.16f) else facing,
    squashX = sx,
    squashY = sy,
    stridePhase = 0f,
    inAir = inAir,
    isVineHanging = isHanging,
    twoHandVineGrip = true,
    vineAnchor = activeAnchor,
    idleVineAnchors = idleAnchors,
    trailHistory = trail,
  )
}

private data class JumpSegment(
  val start: Offset,
  val end: Offset,
  val localT: Float,
  val arcHeight: Float,
  val facing: Float,
)

private data class JumpEval(
  val pos: Offset,
  val squashX: Float,
  val squashY: Float,
  val inAir: Boolean,
  val tilt: Float,
  val impactStrength: Float,
)

private fun evaluateJumpSegment(
  start: Offset,
  end: Offset,
  p: Float,
  arcHeight: Float,
  u: Float,
): JumpEval {
  return when {
    // Anticipation crouch before takeoff
    p < 0.14f -> {
      val c = sin((p / 0.14f) * PI.toFloat())
      JumpEval(
        pos = Offset(start.x, start.y + c * 7f * u),
        squashX = 1f + c * 0.13f,
        squashY = 1f - c * 0.12f,
        inAir = false,
        tilt = 0f,
        impactStrength = 0f,
      )
    }
    // Parabolic flight arc
    p < 0.84f -> {
      val airT = ((p - 0.14f) / 0.70f).coerceIn(0f, 1f)
      val arc = sin(airT * PI.toFloat()) * arcHeight
      val base = lerpOffset(start, end, airT)
      val stretch = if (airT < 0.25f || airT > 0.75f) 0.08f else 0.02f
      JumpEval(
        pos = Offset(base.x, base.y - arc),
        squashX = 1f - stretch,
        squashY = 1f + stretch,
        inAir = true,
        tilt = cos(airT * PI.toFloat()) * 11f,
        impactStrength = 0f,
      )
    }
    // Springy landing squash
    else -> {
      val landT = ((p - 0.84f) / 0.16f).coerceIn(0f, 1f)
      val bounce = sin(landT * PI.toFloat())
      JumpEval(
        pos = Offset(end.x, end.y + bounce * 6f * u),
        squashX = 1f + bounce * 0.16f,
        squashY = 1f - bounce * 0.14f,
        inAir = false,
        tilt = 0f,
        impactStrength = bounce,
      )
    }
  }
}

internal fun DrawScope.drawThemeStageBackProps(
  motionStyle: ThemeMotionStyle,
  bounds: StageBounds,
  pose: StagePose,
  animTime: Float,
  outline: Color,
  lighting: HeroLighting,
) {
  val u = bounds.u
  when (motionStyle) {
    ThemeMotionStyle.BEACH_WALK -> {
      pose.trailHistory.forEachIndexed { idx, pt ->
        val alpha = (0.34f - idx * 0.09f).coerceAtLeast(0.08f)
        drawOval(
          color = Color(0xFF3E2723).copy(alpha = alpha),
          topLeft = Offset(pt.x - 6f * u, pt.y - 3f * u),
          size = Size(12f * u, 6f * u),
        )
      }
    }

    ThemeMotionStyle.LAGOON_SAIL -> {
      val boatCenter = pose.center
      val dir = if (pose.facingSign >= 0f) 1f else -1f
      // Shimmering water wake ripples behind sailboat
      for (i in 1..3) {
        val wakeX = boatCenter.x - dir * (46f + i * 24f) * u
        val wakeY = boatCenter.y + 66f * u + sin(animTime * 3f + i) * 2.5f * u
        drawLine(
          color = Color(0x88E0F7FA),
          start = Offset(wakeX - 11f * u, wakeY),
          end = Offset(wakeX + 11f * u, wakeY),
          strokeWidth = (3.2f - i * 0.5f) * u,
          cap = StrokeCap.Round,
        )
      }

      // Mast & billowing triangular sail behind the monkey
      rotate(degrees = pose.rotationDeg, pivot = boatCenter) {
        val mastX = boatCenter.x - dir * 24f * u
        val mastBottomY = boatCenter.y + 42f * u
        val mastTopY = boatCenter.y - 74f * u
        drawLine(
          color = Color(0xFF6D4C41),
          start = Offset(mastX, mastBottomY),
          end = Offset(mastX, mastTopY),
          strokeWidth = 5.5f * u,
          cap = StrokeCap.Round,
        )
        // Coral & cream billowing sail
        val sailPath =
          Path().apply {
            moveTo(mastX, mastTopY + 5f * u)
            quadraticTo(
              mastX - dir * 48f * u,
              boatCenter.y - 24f * u,
              mastX - dir * 36f * u,
              boatCenter.y + 22f * u,
            )
            lineTo(mastX, boatCenter.y + 24f * u)
            close()
          }
        drawPath(
          path = sailPath,
          brush =
            Brush.linearGradient(
              colors = listOf(Color(0xFFFFF8E1), Color(0xFFFFCC80), Color(0xFFFF8A65)),
              start = Offset(mastX, mastTopY),
              end = Offset(mastX - dir * 36f * u, boatCenter.y + 24f * u),
            ),
        )
        drawPath(
          path = sailPath,
          color = outline.copy(alpha = 0.45f),
          style = Stroke(width = 1.6f * u, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        // Little fluttering yellow pennant flag at top of mast
        val flagWave = sin(animTime * 6f) * 4f * u
        val flagPath =
          Path().apply {
            moveTo(mastX, mastTopY + 1f * u)
            lineTo(mastX - dir * 22f * u, mastTopY + 6f * u + flagWave)
            lineTo(mastX, mastTopY + 13f * u)
            close()
          }
        drawPath(path = flagPath, color = Color(0xFFFFCA28))
      }
    }

    ThemeMotionStyle.HILL_JUMP -> {
      // Subtle rocky hill perch (left), waterfall stepping boulder (center), jungle bank (right)
      val hillPerch = Offset(bounds.leftX, lerpStage(bounds.highY, bounds.groundY, 0.26f) + 74f * u)
      val stonePerch = Offset(bounds.midX, bounds.groundY + 74f * u)
      val bankPerch = Offset(bounds.rightX, lerpStage(bounds.highY, bounds.groundY, 0.42f) + 74f * u)

      drawSteppingStone(hillPerch, width = 76f * u, height = 20f * u, colorTop = Color(0xFF8D6E63), colorBase = Color(0xFF4E342E), outline = outline)
      drawSteppingStone(stonePerch, width = 84f * u, height = 22f * u, colorTop = Color(0xFF78909C), colorBase = Color(0xFF37474F), outline = outline)
      drawSteppingStone(bankPerch, width = 76f * u, height = 20f * u, colorTop = Color(0xFF66BB6A), colorBase = Color(0xFF2E7D32), outline = outline)

      drawIdleCanopyVines(
        anchors = pose.idleVineAnchors,
        highY = bounds.highY,
        u = u,
        animTime = animTime,
        vineColor = Color(0xFF2E7D32),
        highlightColor = Color(0xFF81C784).copy(alpha = 0.72f),
        leafColor = Color(0xFF4CAF50),
      )

      pose.vineAnchor?.let { anchor ->
        drawHeldCanopyVine(
          anchor = anchor,
          gripPoint = computeWorldOverheadGrip(pose, u),
          u = u,
          vineColor = Color(0xFF2E7D32),
          highlightColor = Color(0xFF81C784).copy(alpha = 0.78f),
          leafColor = Color(0xFF4CAF50),
        )
      }

      pose.bounceImpactCenter?.let { impact ->
        val s = pose.bounceImpactStrength
        drawOval(
          color = Color(0x66FFF8E1).copy(alpha = 0.55f * (1f - s * 0.4f)),
          topLeft = Offset(impact.x - (24f + s * 22f) * u, impact.y - 6f * u),
          size = Size((48f + s * 44f) * u, 12f * u),
          style = Stroke(width = 2.4f * u),
        )
      }
    }

    ThemeMotionStyle.TREE_BOUNCE -> {
      // Springy silhouetted palm frond perches on left and right edges
      val leftAnchorY = lerpStage(bounds.highY, bounds.groundY, 0.34f) + 72f * u
      val rightAnchorY = lerpStage(bounds.highY, bounds.groundY, 0.20f) + 72f * u
      drawSpringyPalmBranch(
        edgeX = 0f,
        perchX = bounds.leftX + 18f * u,
        perchY = leftAnchorY + pose.treeBendLeft * 16f * u,
        fromLeft = true,
        u = u,
        rimColor = lighting.rimLightColor,
      )
      drawSpringyPalmBranch(
        edgeX = bounds.canvasW,
        perchX = bounds.rightX - 18f * u,
        perchY = rightAnchorY + pose.treeBendRight * 16f * u,
        fromLeft = false,
        u = u,
        rimColor = lighting.rimLightColor,
      )

      drawIdleCanopyVines(
        anchors = pose.idleVineAnchors,
        highY = bounds.highY,
        u = u,
        animTime = animTime,
        vineColor = Color(0xFF2E1E0F),
        highlightColor = lighting.rimLightColor.copy(alpha = 0.65f),
        leafColor = Color(0xFF3E4E1F),
      )

      // Active sunset canopy vine connected directly to monkey's overhead gripping paw
      pose.vineAnchor?.let { anchor ->
        drawHeldCanopyVine(
          anchor = anchor,
          gripPoint = computeWorldOverheadGrip(pose, u),
          u = u,
          vineColor = Color(0xFF2E1E0F),
          highlightColor = lighting.rimLightColor.copy(alpha = 0.78f),
          leafColor = Color(0xFF4A5D23),
        )
      }
    }

    ThemeMotionStyle.STAR_MOON_JUMP -> {
      drawIdleCanopyVines(
        anchors = pose.idleVineAnchors,
        highY = bounds.highY,
        u = u,
        animTime = animTime,
        vineColor = Color(0xFF1A2A3A),
        highlightColor = Color(0xFF93C5FD).copy(alpha = 0.55f),
        leafColor = Color(0xFF274257),
      )

      pose.vineAnchor?.let { anchor ->
        drawHeldCanopyVine(
          anchor = anchor,
          gripPoint = computeWorldOverheadGrip(pose, u),
          u = u,
          vineColor = Color(0xFF1A2A3A),
          highlightColor = Color(0xFFBAE6FD).copy(alpha = 0.72f),
          leafColor = Color(0xFF2F5470),
        )
      }

      // Glowing lunar stardust sparkles trailing behind the monkey's floaty jump
      pose.trailHistory.forEachIndexed { idx, pt ->
        val alpha = (0.72f - idx * 0.16f).coerceAtLeast(0.15f)
        val r = (7f - idx * 1.2f).coerceAtLeast(2.5f) * u
        drawCircle(
          color = Color(0xFFFFF59D).copy(alpha = alpha * 0.42f),
          radius = r * 1.9f,
          center = pt,
        )
        drawCircle(
          color = Color(0xFFFFFFFF).copy(alpha = alpha),
          radius = r * 0.65f,
          center = pt,
        )
      }
    }

    ThemeMotionStyle.COZY_SLEEPWALK -> {
      // Soft golden lantern light pool on the boardwalk beneath the sleepy walker
      val poolCenter = Offset(pose.center.x, bounds.groundY + 76f * u)
      drawOval(
        brush =
          Brush.radialGradient(
            colors = listOf(Color(0x55FFE082), Color(0x1AC4B5FD), Color.Transparent),
            center = poolCenter,
            radius = 74f * u,
          ),
        topLeft = Offset(poolCenter.x - 74f * u, poolCenter.y - 18f * u),
        size = Size(148f * u, 36f * u),
      )
    }
  }
}

internal fun DrawScope.drawThemeStageFrontProps(
  motionStyle: ThemeMotionStyle,
  pose: StagePose,
  u: Float,
  animTime: Float,
  outline: Color,
  lighting: HeroLighting,
) {
  if (motionStyle != ThemeMotionStyle.LAGOON_SAIL) return

  val boatCenter = pose.center
  val dir = if (pose.facingSign >= 0f) 1f else -1f

  rotate(degrees = pose.rotationDeg, pivot = boatCenter) {
    // Curved tropical wooden sailboat hull sitting gently around the monkey's lower body
    val hullY = boatCenter.y + 42f * u
    val hullPath =
      Path().apply {
        moveTo(boatCenter.x - dir * 56f * u, hullY - 2f * u)
        quadraticTo(
          boatCenter.x - dir * 32f * u,
          hullY + 28f * u,
          boatCenter.x + dir * 24f * u,
          hullY + 26f * u,
        )
        quadraticTo(
          boatCenter.x + dir * 54f * u,
          hullY + 20f * u,
          boatCenter.x + dir * 64f * u,
          hullY - 6f * u,
        )
        quadraticTo(
          boatCenter.x,
          hullY + 6f * u,
          boatCenter.x - dir * 56f * u,
          hullY - 2f * u,
        )
        close()
      }
    drawPath(
      path = hullPath,
      brush =
        Brush.linearGradient(
          colors =
            listOf(
              lerp(Color(0xFFBC6C25), lighting.rimLightColor, 0.2f),
              Color(0xFF8D4F1B),
              Color(0xFF5D3411),
            ),
          start = Offset(boatCenter.x, hullY - 4f * u),
          end = Offset(boatCenter.x, hullY + 28f * u),
        ),
    )
    drawPath(
      path = hullPath,
      color = outline.copy(alpha = 0.55f),
      style = Stroke(width = 1.8f * u, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )

    // Bright tropical trim stripe along hull gunwale
    drawLine(
      color = Color(0xFFFFCA28),
      start = Offset(boatCenter.x - dir * 48f * u, hullY + 5f * u),
      end = Offset(boatCenter.x + dir * 52f * u, hullY + 3f * u),
      strokeWidth = 3.2f * u,
      cap = StrokeCap.Round,
    )

    // Gentle foaming wave crest across hull bottom
    val crestShift = sin(animTime * 4f) * 3f * u
    drawArc(
      color = Color(0xCCFFFFFF),
      startAngle = 15f,
      sweepAngle = 150f,
      useCenter = false,
      topLeft = Offset(boatCenter.x - 42f * u + crestShift, hullY + 18f * u),
      size = Size(84f * u, 13f * u),
      style = Stroke(width = 2.6f * u, cap = StrokeCap.Round),
    )
  }
}

private fun DrawScope.drawSteppingStone(
  center: Offset,
  width: Float,
  height: Float,
  colorTop: Color,
  colorBase: Color,
  outline: Color,
) {
  drawOval(
    brush =
      Brush.verticalGradient(
        colors = listOf(colorTop.copy(alpha = 0.85f), colorBase.copy(alpha = 0.80f)),
        startY = center.y - height * 0.5f,
        endY = center.y + height * 0.5f,
      ),
    topLeft = Offset(center.x - width * 0.5f, center.y - height * 0.5f),
    size = Size(width, height),
  )
  drawOval(
    color = outline.copy(alpha = 0.45f),
    topLeft = Offset(center.x - width * 0.5f, center.y - height * 0.5f),
    size = Size(width, height),
    style = Stroke(width = 1.4f),
  )
}

private fun DrawScope.drawSpringyPalmBranch(
  edgeX: Float,
  perchX: Float,
  perchY: Float,
  fromLeft: Boolean,
  u: Float,
  rimColor: Color,
) {
  val branchPath =
    Path().apply {
      moveTo(edgeX, perchY - 12f * u)
      quadraticTo((edgeX + perchX) * 0.5f, perchY - 6f * u, perchX, perchY)
    }
  drawPath(
    path = branchPath,
    color = Color(0xFF231309),
    style = Stroke(width = 9f * u, cap = StrokeCap.Round),
  )
  drawPath(
    path = branchPath,
    color = rimColor.copy(alpha = 0.42f),
    style = Stroke(width = 2.4f * u, cap = StrokeCap.Round),
  )
  // Soft silhouetted palm frond cluster at branch tip
  val dir = if (fromLeft) 1f else -1f
  listOf(-18f, 0f, 20f).forEach { angle ->
    rotate(degrees = angle * dir, pivot = Offset(perchX, perchY)) {
      drawRoundRect(
        color = Color(0xCC1E140B),
        topLeft = Offset(perchX - 18f * u, perchY - 4f * u),
        size = Size(36f * u, 8f * u),
        cornerRadius = CornerRadius(4f * u),
      )
    }
  }
}

private fun computeWorldOverheadGrip(pose: StagePose, u: Float): Offset {
  // Matches MonkeyCanvas outer scale(squashX * facingSign, squashY) -> inner rotate(rotationDeg)
  val rawX = 14f * u
  val rawY = -90f * u
  val rad = pose.rotationDeg * (PI / 180.0)
  val rotX = (rawX * cos(rad) - rawY * sin(rad)).toFloat()
  val rotY = (rawX * sin(rad) + rawY * cos(rad)).toFloat()
  val worldDx = rotX * pose.squashX * pose.facingSign
  val worldDy = rotY * pose.squashY
  return Offset(pose.center.x + worldDx, pose.center.y + worldDy)
}

private fun DrawScope.drawHeldCanopyVine(
  anchor: Offset,
  gripPoint: Offset,
  u: Float,
  vineColor: Color,
  highlightColor: Color,
  leafColor: Color,
) {
  val mid = Offset((anchor.x + gripPoint.x) * 0.5f + 10f * u, (anchor.y + gripPoint.y) * 0.5f)
  val vinePath =
    Path().apply {
      moveTo(anchor.x, anchor.y)
      quadraticTo(mid.x, mid.y, gripPoint.x, gripPoint.y)
      // Cute short dangling vine tail hanging past the gripping paw
      quadraticTo(gripPoint.x + 4f * u, gripPoint.y + 14f * u, gripPoint.x - 4f * u, gripPoint.y + 24f * u)
    }
  drawPath(
    path = vinePath,
    color = vineColor,
    style = Stroke(width = 6.2f * u, cap = StrokeCap.Round),
  )
  drawPath(
    path = vinePath,
    color = highlightColor,
    style = Stroke(width = 2.4f * u, cap = StrokeCap.Round),
  )
  // Two small vine leaves halfway along the swinging vine
  listOf(0.45f, 0.72f).forEachIndexed { idx, frac ->
    val lx = lerpStage(anchor.x, gripPoint.x, frac)
    val ly = lerpStage(anchor.y, gripPoint.y, frac)
    rotate(degrees = if (idx % 2 == 0) 28f else -28f, pivot = Offset(lx, ly)) {
      drawOval(
        color = leafColor,
        topLeft = Offset(lx - 8f * u, ly - 3.5f * u),
        size = Size(16f * u, 7f * u),
      )
    }
  }
}

private fun DrawScope.drawIdleCanopyVines(
  anchors: List<Offset>,
  highY: Float,
  u: Float,
  animTime: Float,
  vineColor: Color,
  highlightColor: Color,
  leafColor: Color,
) {
  anchors.forEachIndexed { idx, anchor ->
    val tipX = anchor.x + sin(animTime * 1.4f + idx * 1.3f) * 14f * u
    val tipY = (highY - 8f * u).coerceAtLeast(48f * u)
    val path =
      Path().apply {
        moveTo(anchor.x, anchor.y)
        quadraticTo(anchor.x + (tipX - anchor.x) * 0.4f, tipY * 0.55f, tipX, tipY)
      }
    drawPath(path = path, color = vineColor.copy(alpha = 0.72f), style = Stroke(width = 4.6f * u, cap = StrokeCap.Round))
    drawPath(path = path, color = highlightColor.copy(alpha = 0.50f), style = Stroke(width = 1.8f * u, cap = StrokeCap.Round))
    rotate(degrees = 24f, pivot = Offset(tipX, tipY)) {
      drawOval(
        color = leafColor.copy(alpha = 0.85f),
        topLeft = Offset(tipX - 7f * u, tipY - 3f * u),
        size = Size(14f * u, 6f * u),
      )
    }
  }
}

internal data class StairSlipPose(
  val center: Offset,
  val groundShadowCenter: Offset,
  val shadowScale: Float,
  val rotationDeg: Float,
  val climbStridePhase: Float,
  val isClimbing: Boolean,
  val isFalling: Boolean,
  val showDizzyStars: Boolean,
)

private data class FullScreenStairMetrics(
  val stairLeftX: Float,
  val stairEndX: Float,
  val stepCount: Int,
  val stepWidth: Float,
  val floorY: Float,
  val step0TreadY: Float,
  val topTreadY: Float,
) {
  fun treadCenter(stepIdx: Int): Offset {
    val cx = stairLeftX + (stepIdx + 0.5f) * stepWidth
    val frac = stepIdx.toFloat() / (stepCount - 1).coerceAtLeast(1)
    val cy = lerpStage(step0TreadY, topTreadY, frac)
    return Offset(cx, cy)
  }
}

private fun fullScreenStairMetrics(bounds: StageBounds): FullScreenStairMetrics {
  val u = bounds.u
  val stepCount = 8
  val stairLeftX = 0f
  val stairEndX = bounds.canvasW
  val stepWidth = (stairEndX / stepCount).coerceAtLeast(20f * u)
  val floorY = bounds.groundY + 74f * u
  val step0TreadY = floorY - 12f * u
  val topTreadY = (bounds.canvasH * 0.54f).coerceIn(bounds.highY + 46f * u, step0TreadY - 38f * u)
  return FullScreenStairMetrics(
    stairLeftX = stairLeftX,
    stairEndX = stairEndX,
    stepCount = stepCount,
    stepWidth = stepWidth,
    floorY = floorY,
    step0TreadY = step0TreadY,
    topTreadY = topTreadY,
  )
}

internal fun computeFullScreenStairSlip(
  bounds: StageBounds,
  p: Float,
): StairSlipPose {
  val u = bounds.u
  val m = fullScreenStairMetrics(bounds)
  val lastIdx = m.stepCount - 1
  val topStep = m.treadCenter(lastIdx)
  val topMonkeyCenter = Offset(topStep.x, topStep.y - 70f * u)
  val fallLandX = (bounds.canvasW - 40f * u).coerceAtLeast(bounds.midX)
  val fallLandCenter = Offset(fallLandX, bounds.groundY)

  return when {
    // 1. Climb up all 8 compact full-screen stairs step by step (0 -> 7)
    p < 0.58f -> {
      val exactStep = (p / 0.58f) * lastIdx.toFloat()
      val idx = kotlin.math.floor(exactStep).toInt().coerceIn(0, lastIdx - 1)
      val frac = exactStep - idx
      val fromPos = m.treadCenter(idx).let { Offset(it.x, it.y - 70f * u) }
      val toPos = m.treadCenter(idx + 1).let { Offset(it.x, it.y - 70f * u) }
      val eased = smoothStep(frac)
      val hop = sin(frac * PI.toFloat()) * 16f * u
      val pos = Offset(lerpStage(fromPos.x, toPos.x, eased), lerpStage(fromPos.y, toPos.y, eased) - hop)
      val stepYFloor = lerpStage(m.treadCenter(idx).y, m.treadCenter(idx + 1).y, eased)
      StairSlipPose(
        center = pos,
        groundShadowCenter = Offset(pos.x, stepYFloor + 4f * u),
        shadowScale = (0.82f - hop / (90f * u)).coerceIn(0.52f, 0.88f),
        rotationDeg = 8f + sin(frac * PI.toFloat()) * 5f,
        climbStridePhase = exactStep * PI.toFloat(),
        isClimbing = true,
        isFalling = false,
        showDizzyStars = false,
      )
    }

    // 2. Step on banana peel on the top-right step -> WHOOPSIE!
    p < 0.67f -> {
      val slipT = (p - 0.58f) / 0.09f
      val pos =
        Offset(
          topMonkeyCenter.x + slipT * 18f * u,
          topMonkeyCenter.y - sin(slipT * PI.toFloat()) * 22f * u,
        )
      StairSlipPose(
        center = pos,
        groundShadowCenter = Offset(pos.x, m.floorY + 2f * u),
        shadowScale = 0.48f,
        rotationDeg = lerpStage(8f, -68f, slipT),
        climbStridePhase = 0f,
        isClimbing = false,
        isFalling = true,
        showDizzyStars = false,
      )
    }

    // 3. Tumble & fall all the way down the right side of the screen
    p < 0.89f -> {
      val fallT = (p - 0.67f) / 0.22f
      val startX = topMonkeyCenter.x + 18f * u
      val gravityT = fallT * fallT
      val bounce =
        if (fallT > 0.78f) -abs(sin(((fallT - 0.78f) / 0.22f) * PI.toFloat())) * 16f * u
        else 0f
      val pos =
        Offset(
          lerpStage(startX, fallLandCenter.x, fallT),
          lerpStage(topMonkeyCenter.y, fallLandCenter.y, gravityT) + bounce,
        )
      StairSlipPose(
        center = pos,
        groundShadowCenter = Offset(pos.x, m.floorY + 2f * u),
        shadowScale = lerpStage(0.45f, 0.95f, gravityT),
        rotationDeg = lerpStage(-68f, -380f, fallT),
        climbStridePhase = 0f,
        isClimbing = false,
        isFalling = true,
        showDizzyStars = false,
      )
    }

    // 4. Recover on the right side floor with spinning dizzy stars
    else -> {
      val landT = (p - 0.89f) / 0.11f
      val pos = Offset(fallLandCenter.x, fallLandCenter.y - sin(landT * PI.toFloat()) * 7f * u)
      StairSlipPose(
        center = pos,
        groundShadowCenter = Offset(pos.x, m.floorY + 2f * u),
        shadowScale = 0.92f,
        rotationDeg = lerpStage(-20f, 0f, landT),
        climbStridePhase = 0f,
        isClimbing = false,
        isFalling = false,
        showDizzyStars = true,
      )
    }
  }
}

internal fun DrawScope.drawFullScreenWoodenStairsAndPeel(
  bounds: StageBounds,
  progress: Float,
  outline: Color,
  lighting: HeroLighting,
) {
  val u = bounds.u
  val m = fullScreenStairMetrics(bounds)

  val tint = lighting.ambientTint
  val tAlpha = lighting.ambientTintAlpha
  val rim = lighting.rimLightColor
  val rAlpha = lighting.rimLightAlpha

  val woodTopLight = lerp(Color(0xFFF3C68F), rim, rAlpha * 0.45f)
  val woodTopMid = lerp(Color(0xFFD99B5A), tint, tAlpha * 0.48f)
  val woodFront = lerp(Color(0xFFA66634), tint, tAlpha * 0.62f)
  val woodDeep = lerp(Color(0xFF6B3C1B), tint, tAlpha * 0.72f)
  val railGold = lerp(Color(0xFFE7B374), rim, rAlpha * 0.35f)
  val railDark = lerp(Color(0xFF8C5327), tint, tAlpha * 0.60f)
  val ropeColor = lerp(Color(0xFFD8B878), tint, tAlpha * 0.45f)
  val leafGreen = lerp(Color(0xFF5FB865), tint, tAlpha * 0.50f)
  val leafHighlight = lerp(Color(0xFFA5D6A7), rim, rAlpha * 0.35f)

  // 1. Sleek open-riser diagonal stringer beam & 3 slender support pillars (keeps background visible)
  val stringerStart = Offset(m.stairLeftX + 6f * u, m.step0TreadY + 10f * u)
  val stringerEnd = Offset(m.stairEndX - 6f * u, m.topTreadY + 11f * u)
  val pillarIndices = listOf(1, 4, m.stepCount - 1)
  pillarIndices.forEach { idx ->
    val tread = m.treadCenter(idx)
    val postTopY = tread.y + 8f * u
    val postBottomY = m.floorY + 2f * u
    if (postBottomY > postTopY + 4f * u) {
      // Soft ground shadow under pillar
      drawOval(
        color = lighting.shadowColor.copy(alpha = lighting.shadowColor.alpha * 0.65f),
        topLeft = Offset(tread.x - 16f * u, postBottomY - 4f * u),
        size = Size(32f * u, 8f * u),
      )
      // Slender tapered wooden support post
      drawLine(
        color = outline.copy(alpha = 0.38f),
        start = Offset(tread.x, postTopY),
        end = Offset(tread.x, postBottomY),
        strokeWidth = 9.5f * u,
        cap = StrokeCap.Round,
      )
      drawLine(
        brush = Brush.horizontalGradient(
          colors = listOf(woodFront, woodTopMid, woodDeep),
          startX = tread.x - 4f * u,
          endX = tread.x + 4f * u,
        ),
        start = Offset(tread.x, postTopY),
        end = Offset(tread.x, postBottomY),
        strokeWidth = 7.2f * u,
        cap = StrokeCap.Round,
      )
    }
  }

  // Diagonal under-beam supporting the floating steps
  drawLine(
    color = Color(0x33000000),
    start = Offset(stringerStart.x, stringerStart.y + 3f * u),
    end = Offset(stringerEnd.x, stringerEnd.y + 3f * u),
    strokeWidth = 10f * u,
    cap = StrokeCap.Round,
  )
  drawLine(
    brush = Brush.linearGradient(
      colors = listOf(woodDeep, woodFront, woodDeep),
      start = stringerStart,
      end = stringerEnd,
    ),
    start = stringerStart,
    end = stringerEnd,
    strokeWidth = 7.6f * u,
    cap = StrokeCap.Round,
  )

  // 2. Back bamboo balusters & looping vine-rope safety rail
  val railHeight = 26f * u
  val railStart = Offset(m.stairLeftX + 10f * u, m.step0TreadY - railHeight)
  val railEnd = Offset(m.stairEndX - 10f * u, m.topTreadY - railHeight)

  for (step in 0 until m.stepCount) {
    val tread = m.treadCenter(step)
    val postTop = Offset(tread.x, tread.y - railHeight)
    val postBase = Offset(tread.x, tread.y - 2f * u)
    drawLine(
      brush = Brush.horizontalGradient(
        colors = listOf(railDark, railGold, railDark),
        startX = tread.x - 2f * u,
        endX = tread.x + 2f * u,
      ),
      start = postBase,
      end = postTop,
      strokeWidth = 3.2f * u,
      cap = StrokeCap.Round,
    )
    // Bamboo joint ring halfway up each post
    val midY = (postBase.y + postTop.y) * 0.5f
    drawLine(
      color = woodDeep.copy(alpha = 0.65f),
      start = Offset(tread.x - 2.2f * u, midY),
      end = Offset(tread.x + 2.2f * u, midY),
      strokeWidth = 1.4f * u,
      cap = StrokeCap.Round,
    )
  }

  // Gently sagging braided rope slung between handrail posts
  val ropeMidDrop = 5.5f * u
  for (step in 0 until m.stepCount - 1) {
    val p1 = m.treadCenter(step)
    val p2 = m.treadCenter(step + 1)
    val r1 = Offset(p1.x, p1.y - railHeight * 0.48f)
    val r2 = Offset(p2.x, p2.y - railHeight * 0.48f)
    val sag = Path().apply {
      moveTo(r1.x, r1.y)
      quadraticTo((r1.x + r2.x) * 0.5f, (r1.y + r2.y) * 0.5f + ropeMidDrop, r2.x, r2.y)
    }
    drawPath(
      path = sag,
      color = ropeColor.copy(alpha = 0.85f),
      style = Stroke(width = 2.0f * u, cap = StrokeCap.Round),
    )
  }

  // Sleek bamboo top handrail with soft shadow & sunlit rim highlight
  drawLine(
    color = Color(0x38000000),
    start = Offset(railStart.x, railStart.y + 2f * u),
    end = Offset(railEnd.x, railEnd.y + 2f * u),
    strokeWidth = 5.4f * u,
    cap = StrokeCap.Round,
  )
  drawLine(
    brush = Brush.linearGradient(
      colors = listOf(railDark, railGold, railDark),
      start = railStart,
      end = railEnd,
    ),
    start = railStart,
    end = railEnd,
    strokeWidth = 4.6f * u,
    cap = StrokeCap.Round,
  )
  drawLine(
    color = woodTopLight.copy(alpha = 0.72f),
    start = Offset(railStart.x, railStart.y - 1.2f * u),
    end = Offset(railEnd.x, railEnd.y - 1.2f * u),
    strokeWidth = 1.4f * u,
    cap = StrokeCap.Round,
  )

  // 3. 8 dimensional 3D floating timber steps with beveled treads & subtle leaf accents
  val stepPad = 2.5f * u
  val bevelDepth = 5.2f * u
  val frontThick = 6.8f * u

  for (step in 0 until m.stepCount) {
    val stepLeft = m.stairLeftX + step * m.stepWidth + stepPad
    val stepRight = m.stairLeftX + (step + 1) * m.stepWidth - stepPad
    val treadW = (stepRight - stepLeft).coerceAtLeast(16f * u)
    val topY = m.treadCenter(step).y

    // Soft ambient shadow beneath each floating plank
    drawRoundRect(
      color = Color(0x34000000),
      topLeft = Offset(stepLeft + 1f * u, topY + 3f * u),
      size = Size(treadW, frontThick + 2.5f * u),
      cornerRadius = CornerRadius(3.5f * u),
    )

    // Front wood plank edge (rich shaded lip)
    drawRoundRect(
      brush = Brush.verticalGradient(
        colors = listOf(woodFront, woodDeep),
        startY = topY,
        endY = topY + frontThick,
      ),
      topLeft = Offset(stepLeft, topY),
      size = Size(treadW, frontThick),
      cornerRadius = CornerRadius(3.2f * u),
    )

    // 3D top walking deck receding slightly upward-back for crisp perspective
    val topDeck = Path().apply {
      moveTo(stepLeft + 3f * u, topY - bevelDepth)
      lineTo(stepRight + 2f * u, topY - bevelDepth)
      lineTo(stepRight, topY + 1f * u)
      lineTo(stepLeft, topY + 1f * u)
      close()
    }
    drawPath(
      path = topDeck,
      brush = Brush.verticalGradient(
        colors = listOf(woodTopLight, woodTopMid),
        startY = topY - bevelDepth,
        endY = topY + 1f * u,
      ),
    )
    drawPath(
      path = topDeck,
      color = outline.copy(alpha = 0.35f),
      style = Stroke(width = 1.1f * u, join = StrokeJoin.Round),
    )

    // Subtle sunlit bevel glint along front-top nose of each tread
    drawLine(
      color = woodTopLight.copy(alpha = 0.85f),
      start = Offset(stepLeft + 2f * u, topY + 0.6f * u),
      end = Offset(stepRight - 2f * u, topY + 0.6f * u),
      strokeWidth = 1.3f * u,
      cap = StrokeCap.Round,
    )

    // Tiny wooden pegs on front corners + miniature leaf accent on steps 1, 3, 6
    drawCircle(color = woodDeep.copy(alpha = 0.7f), radius = 1.1f * u, center = Offset(stepLeft + 4f * u, topY + 3.5f * u))
    drawCircle(color = woodDeep.copy(alpha = 0.7f), radius = 1.1f * u, center = Offset(stepRight - 4f * u, topY + 3.5f * u))
    if (step == 1 || step == 3 || step == 6) {
      val lx = stepLeft + 5f * u
      val ly = topY + 1.5f * u
      rotate(degrees = -22f, pivot = Offset(lx, ly)) {
        drawOval(
          brush = Brush.linearGradient(listOf(leafHighlight, leafGreen)),
          topLeft = Offset(lx - 4.5f * u, ly - 2f * u),
          size = Size(9f * u, 4f * u),
        )
      }
    }
  }

  // 4. Glossy golden banana peel resting on the top-right step (with flying flip after slip)
  val topStep = m.treadCenter(m.stepCount - 1)
  val topStepCenter = Offset(topStep.x, topStep.y - 5.5f * u)
  val peelPos =
    if (progress < 0.58f) {
      topStepCenter
    } else {
      val airT = ((progress - 0.58f) / 0.34f).coerceIn(0f, 1f)
      Offset(
        topStepCenter.x + airT * 28f * u,
        topStepCenter.y - sin(airT * PI.toFloat()) * 48f * u + airT * 28f * u,
      )
    }
  val peelRot = if (progress < 0.58f) 0f else (progress - 0.58f) * 760f

  if (progress < 0.58f) {
    drawOval(
      color = Color(0x40000000),
      topLeft = Offset(topStepCenter.x - 9f * u, topStepCenter.y + 1.5f * u),
      size = Size(18f * u, 4.5f * u),
    )
  }

  rotate(degrees = peelRot, pivot = peelPos) {
    val peelPath =
      Path().apply {
        moveTo(peelPos.x - 10f * u, peelPos.y + 3.5f * u)
        quadraticTo(peelPos.x - 3.5f * u, peelPos.y - 7.5f * u, peelPos.x, peelPos.y - 1.8f * u)
        quadraticTo(peelPos.x + 4f * u, peelPos.y - 8f * u, peelPos.x + 10.5f * u, peelPos.y + 3.5f * u)
        quadraticTo(peelPos.x, peelPos.y + 1f * u, peelPos.x - 10f * u, peelPos.y + 3.5f * u)
        close()
      }
    drawPath(
      path = peelPath,
      brush = Brush.verticalGradient(
        colors = listOf(Color(0xFFFFF176), Color(0xFFFFC107)),
        startY = peelPos.y - 8f * u,
        endY = peelPos.y + 4f * u,
      ),
    )
    drawPath(
      path = peelPath,
      color = outline.copy(alpha = 0.55f),
      style = Stroke(width = 1.2f * u, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
  }
}

internal fun DrawScope.drawThemeTapReactionFx(
  motionStyle: ThemeMotionStyle,
  center: Offset,
  u: Float,
  progress: Float,
) {
  if (progress <= 0.01f || progress >= 0.99f) return
  val fade = (1f - progress).coerceIn(0f, 1f)
  val spread = (24f + progress * 82f) * u

  when (motionStyle) {
    ThemeMotionStyle.BEACH_WALK -> {
      // Morning: warm golden sunrise sparkle burst + rising sunbeams
      for (i in 0 until 8) {
        val angle = i * (PI / 4.0) + progress * 0.4
        val pt = Offset(center.x + (cos(angle) * spread).toFloat(), center.y - 18f * u + (sin(angle) * spread * 0.85f).toFloat())
        drawCircle(color = Color(0xFFFFB74D).copy(alpha = fade * 0.55f), radius = 9f * u * fade, center = pt)
        drawCircle(color = Color(0xFFFFF8E1).copy(alpha = fade * 0.90f), radius = 4f * u, center = pt)
      }
    }

    ThemeMotionStyle.LAGOON_SAIL -> {
      // Noon: bright turquoise ocean splash droplets & sunny ring
      drawCircle(
        color = Color(0xFF4DD0E1).copy(alpha = fade * 0.65f),
        radius = spread * 0.9f,
        center = center,
        style = Stroke(width = 3.5f * u * fade),
      )
      for (i in 0 until 8) {
        val angle = i * (PI / 4.0) - progress * 0.5
        val pt = Offset(center.x + (cos(angle) * spread).toFloat(), center.y - 14f * u + (sin(angle) * spread * 0.8f).toFloat())
        drawCircle(color = Color(0xFF00E5FF).copy(alpha = fade * 0.78f), radius = 5.5f * u * fade + 1.5f * u, center = pt)
        drawCircle(color = Color.White.copy(alpha = fade * 0.9f), radius = 2.4f * u, center = Offset(pt.x - 1.5f * u, pt.y - 1.5f * u))
      }
    }

    ThemeMotionStyle.HILL_JUMP -> {
      // Afternoon: fluttering green jungle leaves & golden sparks
      val colors = listOf(Color(0xFF66BB6A), Color(0xFFFFCA28), Color(0xFF81C784))
      for (i in 0 until 8) {
        val angle = i * (PI / 4.0) + progress * 0.8
        val pt = Offset(center.x + (cos(angle) * spread).toFloat(), center.y - 16f * u + (sin(angle) * spread).toFloat())
        rotate(degrees = progress * 240f + i * 45f, pivot = pt) {
          drawOval(
            color = colors[i % colors.size].copy(alpha = fade * 0.88f),
            topLeft = Offset(pt.x - 7f * u, pt.y - 3.5f * u),
            size = Size(14f * u, 7f * u),
          )
        }
      }
    }

    ThemeMotionStyle.TREE_BOUNCE -> {
      // Sunset: glowing warm amber ripple rings & golden petals
      drawCircle(
        color = Color(0xFFFFB300).copy(alpha = fade * 0.65f),
        radius = spread,
        center = center,
        style = Stroke(width = 4f * u * fade),
      )
      for (i in 0 until 7) {
        val angle = i * (2.0 * PI / 7.0) + progress * 0.6
        val pt = Offset(center.x + (cos(angle) * spread * 0.92f).toFloat(), center.y - 14f * u + (sin(angle) * spread * 0.92f).toFloat())
        drawCircle(color = Color(0xFFFF7043).copy(alpha = fade * 0.72f), radius = 6.5f * u * fade, center = pt)
        drawCircle(color = Color(0xFFFFE082).copy(alpha = fade * 0.92f), radius = 3.2f * u, center = pt)
      }
    }

    ThemeMotionStyle.STAR_MOON_JUMP -> {
      // Night: 4-point twinkling cyan-gold shooting stars
      for (i in 0 until 7) {
        val angle = i * (2.0 * PI / 7.0) - progress * 0.5
        val pt = Offset(center.x + (cos(angle) * spread).toFloat(), center.y - 18f * u + (sin(angle) * spread).toFloat())
        val r = (7f + (i % 2) * 3f) * u * (0.4f + fade * 0.6f)
        drawLine(color = Color(0xFFFFF59D).copy(alpha = fade), start = Offset(pt.x - r, pt.y), end = Offset(pt.x + r, pt.y), strokeWidth = 2.2f * u, cap = StrokeCap.Round)
        drawLine(color = Color(0xFF80DEEA).copy(alpha = fade), start = Offset(pt.x, pt.y - r), end = Offset(pt.x, pt.y + r), strokeWidth = 2.2f * u, cap = StrokeCap.Round)
      }
    }

    ThemeMotionStyle.COZY_SLEEPWALK -> {
      // Late Night: soft lavender dream bubbles drifting gently upward
      for (i in 0 until 6) {
        val xOff = ((i - 2.5f) * 22f + sin(progress * 4f + i) * 10f) * u
        val yOff = (-24f - progress * (52f + i * 10f)) * u
        val pt = Offset(center.x + xOff, center.y + yOff)
        val r = (5f + (i % 3) * 2f) * u
        drawCircle(color = Color(0xFFC4B5FD).copy(alpha = fade * 0.42f), radius = r, center = pt)
        drawCircle(color = Color(0xFFE0D7FF).copy(alpha = fade * 0.80f), radius = r, center = pt, style = Stroke(width = 1.4f * u))
      }
    }
  }
}
