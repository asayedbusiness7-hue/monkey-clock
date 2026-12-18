package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.model.TimePeriod

// Brand & Accent Tokens
val BananaGold = Color(0xFFFFCA28)
val BananaBright = Color(0xFFFFE082)
val JungleEmerald = Color(0xFF2E7D32)
val JungleLeaf = Color(0xFF43A047)
val MonkeyFurDark = Color(0xFF6D4C41)
val MonkeyFurMid = Color(0xFF8D6E63)
val MonkeySkinLight = Color(0xFFFFCCBC)
val MonkeySkinWarm = Color(0xFFF5C7A9)
val MonkeyCheek = Color(0xFFFF8A80)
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

data class EnvironmentPalette(
  val period: TimePeriod,
  val skyTop: Color,
  val skyMiddle: Color,
  val skyBottom: Color,
  val celestialColor: Color,
  val celestialGlow: Color,
  val cloudColor: Color,
  val hillFar: Color,
  val hillNear: Color,
  val foliageDark: Color,
  val foliageLight: Color,
  val groundColor: Color,
  val cardSurface: Color,
  val cardBorder: Color,
  val primaryText: Color,
  val secondaryText: Color,
  val accentColor: Color,
  val isNight: Boolean,
)

fun paletteFor(period: TimePeriod, batterySaver: Boolean): EnvironmentPalette {
  if (batterySaver && period == TimePeriod.NIGHT) {
    return EnvironmentPalette(
      period = TimePeriod.NIGHT,
      skyTop = Color(0xFF05080F),
      skyMiddle = Color(0xFF0A1220),
      skyBottom = Color(0xFF111D30),
      celestialColor = Color(0xFFFFF3C4),
      celestialGlow = Color(0x33FFE082),
      cloudColor = Color(0x223B4E6B),
      hillFar = Color(0xFF0B1726),
      hillNear = Color(0xFF08121E),
      foliageDark = Color(0xFF071A12),
      foliageLight = Color(0xFF0E2B1E),
      groundColor = Color(0xFF061018),
      cardSurface = Color(0xCC0D1826),
      cardBorder = Color(0x33FFE082),
      primaryText = Color(0xFFF8F4EA),
      secondaryText = Color(0xFFB8C7DB),
      accentColor = Color(0xFFFFCA28),
      isNight = true,
    )
  }

  return when (period) {
    TimePeriod.DAWN ->
      EnvironmentPalette(
        period = TimePeriod.DAWN,
        skyTop = Color(0xFF5E60CE),
        skyMiddle = Color(0xFFF08080),
        skyBottom = Color(0xFFFFD166),
        celestialColor = Color(0xFFFFE599),
        celestialGlow = Color(0x66FFD166),
        cloudColor = Color(0xCCFFE5D9),
        hillFar = Color(0xFF5C6B73),
        hillNear = Color(0xFF2D6A4F),
        foliageDark = Color(0xFF1B4332),
        foliageLight = Color(0xFF40916C),
        groundColor = Color(0xFF2D6A4F),
        cardSurface = Color(0xDBFFF7EC),
        cardBorder = Color(0x66FF9F68),
        primaryText = Color(0xFF2C1B18),
        secondaryText = Color(0xFF6B4C43),
        accentColor = Color(0xFFFF7043),
        isNight = false,
      )

    TimePeriod.DAY ->
      EnvironmentPalette(
        period = TimePeriod.DAY,
        skyTop = Color(0xFF29B6F6),
        skyMiddle = Color(0xFF81D4FA),
        skyBottom = Color(0xFFE1F5FE),
        celestialColor = Color(0xFFFFD54F),
        celestialGlow = Color(0x66FFE082),
        cloudColor = Color(0xEBFFFFFF),
        hillFar = Color(0xFF66BB6A),
        hillNear = Color(0xFF388E3C),
        foliageDark = Color(0xFF1B5E20),
        foliageLight = Color(0xFF4CAF50),
        groundColor = Color(0xFF2E7D32),
        cardSurface = Color(0xE0FFFFFF),
        cardBorder = Color(0x664FC3F7),
        primaryText = Color(0xFF1B2E1E),
        secondaryText = Color(0xFF4A6650),
        accentColor = Color(0xFFF59E0B),
        isNight = false,
      )

    TimePeriod.SUNSET ->
      EnvironmentPalette(
        period = TimePeriod.SUNSET,
        skyTop = Color(0xFF4A154B),
        skyMiddle = Color(0xFFE05355),
        skyBottom = Color(0xFFFFB74D),
        celestialColor = Color(0xFFFFA726),
        celestialGlow = Color(0x77FF7043),
        cloudColor = Color(0xCCFFCCBC),
        hillFar = Color(0xFF5D3A58),
        hillNear = Color(0xFF2E473B),
        foliageDark = Color(0xFF1A2F26),
        foliageLight = Color(0xFF3A5A40),
        groundColor = Color(0xFF233B30),
        cardSurface = Color(0xDC2A1A2E),
        cardBorder = Color(0x66FFB74D),
        primaryText = Color(0xFFFFF3E0),
        secondaryText = Color(0xFFFFCCBC),
        accentColor = Color(0xFFFFCA28),
        isNight = true,
      )

    TimePeriod.NIGHT ->
      EnvironmentPalette(
        period = TimePeriod.NIGHT,
        skyTop = Color(0xFF0A1428),
        skyMiddle = Color(0xFF16284C),
        skyBottom = Color(0xFF243B6B),
        celestialColor = Color(0xFFFFF5CC),
        celestialGlow = Color(0x55FFE082),
        cloudColor = Color(0x336C85BD),
        hillFar = Color(0xFF162B3D),
        hillNear = Color(0xFF0F2429),
        foliageDark = Color(0xFF0A241A),
        foliageLight = Color(0xFF164232),
        groundColor = Color(0xFF0D211B),
        cardSurface = Color(0xCC122238),
        cardBorder = Color(0x4480DEEA),
        primaryText = Color(0xFFF4F6FA),
        secondaryText = Color(0xFFB3C7E6),
        accentColor = Color(0xFFFFCA28),
        isNight = true,
      )
  }
}
