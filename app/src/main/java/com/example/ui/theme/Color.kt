package com.example.ui.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.example.model.TimePeriod

// Brand & Accent Tokens
val BananaGold = Color(0xFFFFCA28)
val BananaBright = Color(0xFFFFE082)
val JungleEmerald = Color(0xFF2E7D32)
val JungleLeaf = Color(0xFF43A047)
val MonkeyFurDeep = Color(0xFF563930)
val MonkeyFurDark = Color(0xFF745044)
val MonkeyFurMid = Color(0xFF966E5E)
val MonkeyFurWarm = Color(0xFFB58A76)
val MonkeySkinLight = Color(0xFFFFE7DC)
val MonkeySkinWarm = Color(0xFFF9CEB5)
val MonkeySkinShadow = Color(0xFFE5AE90)
val MonkeyCheek = Color(0xFFFF8593)
val CoralPop = Color(0xFFFF7043)

// M3 Light/Dark Base Colors
val PrimaryLight = Color(0xFFE68A00)
val OnPrimaryLight = Color(0xFFFFFFFF)
val PrimaryContainerLight = Color(0xFFFFE082)
val OnPrimaryContainerLight = Color(0xFF3E2723)
val SecondaryLight = Color(0xFF2E7D32)
val OnSecondaryLight = Color(0xFFFFFFFF)
val SecondaryContainerLight = Color(0xFFC8E6C9)
val OnSecondaryContainerLight = Color(0xFF1B5E20)
val TertiaryLight = Color(0xFF0288D1)
val BackgroundLight = Color(0xFFFFFBF2)
val SurfaceLight = Color(0xFFFFF8E7)
val OnSurfaceLight = Color(0xFF2A1F1A)

val PrimaryDark = Color(0xFFFFCA28)
val OnPrimaryDark = Color(0xFF3E2723)
val PrimaryContainerDark = Color(0xFF5D4037)
val OnPrimaryContainerDark = Color(0xFFFFE082)
val SecondaryDark = Color(0xFF81C784)
val OnSecondaryDark = Color(0xFF0D3B12)
val SecondaryContainerDark = Color(0xFF1B5E20)
val OnSecondaryContainerDark = Color(0xFFC8E6C9)
val TertiaryDark = Color(0xFF4FC3F7)
val BackgroundDark = Color(0xFF0D1B2A)
val SurfaceDark = Color(0xFF15263B)
val OnSurfaceDark = Color(0xFFF5F1E8)

data class HeroLighting(
  val ambientTint: Color,
  val ambientTintAlpha: Float,
  val rimLightColor: Color,
  val rimLightAlpha: Float,
  val rimDirection: Offset,
  val shadowColor: Color,
  val groundGlowColor: Color,
  val brightnessBoost: Float,
)

data class EnvironmentPalette(
  val period: TimePeriod,
  val skyFallback: Color,
  val scrimTop: Color,
  val scrimBottom: Color,
  val cardSurface: Color,
  val cardHighlightSurface: Color,
  val cardBorder: Color,
  val cardHighlightBorder: Color,
  val bubbleSurface: Color,
  val bubbleText: Color,
  val primaryText: Color,
  val secondaryText: Color,
  val accentColor: Color,
  val accentContent: Color,
  val heroLighting: HeroLighting,
  val isNight: Boolean,
)

fun paletteFor(period: TimePeriod, batterySaver: Boolean): EnvironmentPalette {
  if (batterySaver && (period == TimePeriod.NIGHT || period == TimePeriod.LATE_NIGHT)) {
    return EnvironmentPalette(
      period = period,
      skyFallback = Color(0xFF050A14),
      scrimTop = Color(0x9E040810),
      scrimBottom = Color(0xBA040810),
      cardSurface = Color(0x780B1422),
      cardHighlightSurface = Color(0x96101D30),
      cardBorder = Color(0x28A5C8FF),
      cardHighlightBorder = Color(0x4DFFE082),
      bubbleSurface = Color(0xEB132033),
      bubbleText = Color(0xFFF4F7FC),
      primaryText = Color(0xFFF8FAFC),
      secondaryText = Color(0xFFB5C7E0),
      accentColor = Color(0xFFFFCA28),
      accentContent = Color(0xFF281912),
      heroLighting =
        HeroLighting(
          ambientTint = Color(0xFF395B9E),
          ambientTintAlpha = 0.24f,
          rimLightColor = Color(0xFF93C5FD),
          rimLightAlpha = 0.45f,
          rimDirection = Offset(0.1f, -0.95f),
          shadowColor = Color(0x8A02050B),
          groundGlowColor = Color(0x2860A5FA),
          brightnessBoost = 0.90f,
        ),
      isNight = true,
    )
  }

  return when (period) {
    TimePeriod.MORNING ->
      EnvironmentPalette(
        period = TimePeriod.MORNING,
        skyFallback = Color(0xFF6B5B7B),
        scrimTop = Color(0x661C1428),
        scrimBottom = Color(0x94191220),
        cardSurface = Color(0x661E1528),
        cardHighlightSurface = Color(0x88291D35),
        cardBorder = Color(0x33FFE0C8),
        cardHighlightBorder = Color(0x5EFFD180),
        bubbleSurface = Color(0xF0FFF8F2),
        bubbleText = Color(0xFF2D1B18),
        primaryText = Color(0xFFFFFAF5),
        secondaryText = Color(0xFFF3DDD0),
        accentColor = Color(0xFFFFB74D),
        accentContent = Color(0xFF2C170F),
        heroLighting =
          HeroLighting(
            ambientTint = Color(0xFFFFB07A),
            ambientTintAlpha = 0.14f,
            rimLightColor = Color(0xFFFFE0B2),
            rimLightAlpha = 0.62f,
            rimDirection = Offset(0.85f, -0.35f),
            shadowColor = Color(0x6E2A1A26),
            groundGlowColor = Color(0x38FFAB91),
            brightnessBoost = 1.03f,
          ),
        isNight = false,
      )

    TimePeriod.NOON ->
      EnvironmentPalette(
        period = TimePeriod.NOON,
        skyFallback = Color(0xFF0A84E6),
        scrimTop = Color(0x5C06243D),
        scrimBottom = Color(0x91062235),
        cardSurface = Color(0x660A2A42),
        cardHighlightSurface = Color(0x850D3654),
        cardBorder = Color(0x38FFFFFF),
        cardHighlightBorder = Color(0x6BFFE082),
        bubbleSurface = Color(0xF2FFFFFF),
        bubbleText = Color(0xFF142A36),
        primaryText = Color(0xFFFFFFFF),
        secondaryText = Color(0xFFD9F2FF),
        accentColor = Color(0xFFFFCA28),
        accentContent = Color(0xFF281A0E),
        heroLighting =
          HeroLighting(
            ambientTint = Color(0xFFFFF8E1),
            ambientTintAlpha = 0.08f,
            rimLightColor = Color(0xFFFFFDF0),
            rimLightAlpha = 0.72f,
            rimDirection = Offset(0.25f, -0.95f),
            shadowColor = Color(0x6E07283B),
            groundGlowColor = Color(0x337DD3FC),
            brightnessBoost = 1.06f,
          ),
        isNight = false,
      )

    TimePeriod.AFTERNOON ->
      EnvironmentPalette(
        period = TimePeriod.AFTERNOON,
        skyFallback = Color(0xFF28412B),
        scrimTop = Color(0x6E111D12),
        scrimBottom = Color(0x990E180F),
        cardSurface = Color(0x69182619),
        cardHighlightSurface = Color(0x88203322),
        cardBorder = Color(0x33FFE5A3),
        cardHighlightBorder = Color(0x66FFD54F),
        bubbleSurface = Color(0xF0FFFBF0),
        bubbleText = Color(0xFF242818),
        primaryText = Color(0xFFFFFCF4),
        secondaryText = Color(0xFFDFECCD),
        accentColor = Color(0xFFFFCA28),
        accentContent = Color(0xFF281A0E),
        heroLighting =
          HeroLighting(
            ambientTint = Color(0xFFFFB74D),
            ambientTintAlpha = 0.16f,
            rimLightColor = Color(0xFFFFE082),
            rimLightAlpha = 0.68f,
            rimDirection = Offset(-0.60f, -0.78f),
            shadowColor = Color(0x7A161A0E),
            groundGlowColor = Color(0x34FBC02D),
            brightnessBoost = 1.01f,
          ),
        isNight = false,
      )

    TimePeriod.SUNSET ->
      EnvironmentPalette(
        period = TimePeriod.SUNSET,
        skyFallback = Color(0xFF4A2010),
        scrimTop = Color(0x6E230D07),
        scrimBottom = Color(0x9E1C0B06),
        cardSurface = Color(0x692B130B),
        cardHighlightSurface = Color(0x8A381A0F),
        cardBorder = Color(0x38FFAB66),
        cardHighlightBorder = Color(0x66FFD54F),
        bubbleSurface = Color(0xF0FFF4E8),
        bubbleText = Color(0xFF31180E),
        primaryText = Color(0xFFFFF6ED),
        secondaryText = Color(0xFFFFD8BA),
        accentColor = Color(0xFFFFB300),
        accentContent = Color(0xFF2B1408),
        heroLighting =
          HeroLighting(
            ambientTint = Color(0xFFFF7043),
            ambientTintAlpha = 0.22f,
            rimLightColor = Color(0xFFFFCA28),
            rimLightAlpha = 0.82f,
            rimDirection = Offset(-0.78f, -0.15f),
            shadowColor = Color(0x821F0B04),
            groundGlowColor = Color(0x45FF8F00),
            brightnessBoost = 0.97f,
          ),
        isNight = true,
      )

    TimePeriod.NIGHT ->
      EnvironmentPalette(
        period = TimePeriod.NIGHT,
        skyFallback = Color(0xFF0E233A),
        scrimTop = Color(0x70071220),
        scrimBottom = Color(0xA307101C),
        cardSurface = Color(0x6B0D2036),
        cardHighlightSurface = Color(0x8A122B47),
        cardBorder = Color(0x369AD5FF),
        cardHighlightBorder = Color(0x66FFCA28),
        bubbleSurface = Color(0xEB10253D),
        bubbleText = Color(0xFFF3F8FF),
        primaryText = Color(0xFFF5F9FF),
        secondaryText = Color(0xFFC2DAFA),
        accentColor = Color(0xFFFFCA28),
        accentContent = Color(0xFF22170C),
        heroLighting =
          HeroLighting(
            ambientTint = Color(0xFF4C80B8),
            ambientTintAlpha = 0.24f,
            rimLightColor = Color(0xFFBAE6FD),
            rimLightAlpha = 0.62f,
            rimDirection = Offset(0.05f, -0.95f),
            shadowColor = Color(0x8A050D17),
            groundGlowColor = Color(0x3667B8F7),
            brightnessBoost = 0.91f,
          ),
        isNight = true,
      )

    TimePeriod.LATE_NIGHT ->
      EnvironmentPalette(
        period = TimePeriod.LATE_NIGHT,
        skyFallback = Color(0xFF100C22),
        scrimTop = Color(0x80070512),
        scrimBottom = Color(0xB306040F),
        cardSurface = Color(0x70140F29),
        cardHighlightSurface = Color(0x8F1D163A),
        cardBorder = Color(0x30C4B5FD),
        cardHighlightBorder = Color(0x5EFFCA28),
        bubbleSurface = Color(0xED191333),
        bubbleText = Color(0xFFF4F1FF),
        primaryText = Color(0xFFF7F4FF),
        secondaryText = Color(0xFFD0C5F5),
        accentColor = Color(0xFFFFCA28),
        accentContent = Color(0xFF23160D),
        heroLighting =
          HeroLighting(
            ambientTint = Color(0xFF5B4C9E),
            ambientTintAlpha = 0.28f,
            rimLightColor = Color(0xFFC4B5FD),
            rimLightAlpha = 0.56f,
            rimDirection = Offset(0.0f, -0.92f),
            shadowColor = Color(0x9904020B),
            groundGlowColor = Color(0x368B5CF6),
            brightnessBoost = 0.87f,
          ),
        isNight = true,
      )
  }
}
