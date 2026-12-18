package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MonkeyClockUiState
import com.example.ui.theme.EnvironmentPalette
import com.example.ui.theme.FredokaFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ClockDisplayCard(
  state: MonkeyClockUiState,
  palette: EnvironmentPalette,
  onResetToLive: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val displayHour =
    when {
      state.previewHour12 != null -> state.previewHour12
      state.settings.use24HourFormat -> state.hour24
      else -> state.hour12
    }
  val hourText =
    if (state.settings.use24HourFormat && !state.isPreviewing) {
      displayHour.toString().padStart(2, '0')
    } else {
      displayHour.toString()
    }
  val minuteText = if (state.isPreviewing) "00" else state.minute.toString().padStart(2, '0')
  val secondText = state.second.toString().padStart(2, '0')

  Surface(
    modifier = modifier.testTag("clock_display_card"),
    shape = RoundedCornerShape(28.dp),
    color = palette.cardSurface,
    border = BorderStroke(1.5.dp, palette.cardBorder),
    tonalElevation = 4.dp,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Row(verticalAlignment = Alignment.Bottom) {
          Text(
            text = "$hourText:$minuteText",
            fontFamily = FredokaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 48.sp,
            lineHeight = 50.sp,
            color = palette.primaryText,
            modifier = Modifier.testTag("clock_time_text"),
          )
          if (state.settings.showSeconds && !state.isPreviewing) {
            Text(
              text = ":$secondText",
              fontFamily = FredokaFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 22.sp,
              color = palette.accentColor,
              modifier = Modifier.padding(start = 3.dp, bottom = 6.dp),
            )
          }
          if (!state.settings.use24HourFormat && !state.isPreviewing) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = palette.accentColor.copy(alpha = 0.18f),
              modifier = Modifier.padding(start = 8.dp, bottom = 8.dp),
            ) {
              Text(
                text = if (state.isAm) "AM" else "PM",
                style = MaterialTheme.typography.labelLarge,
                color = palette.primaryText,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(2.dp))

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = if (state.isPreviewing) "Previewing ${state.previewHour12}:00" else state.dateLabel,
            style = MaterialTheme.typography.labelLarge,
            color = palette.secondaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )

          if (state.isPreviewing) {
            Surface(
              onClick = onResetToLive,
              shape = RoundedCornerShape(999.dp),
              color = palette.accentColor,
              modifier = Modifier.testTag("return_live_button"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Refresh,
                  contentDescription = "Return to live time",
                  tint = Color(0xFF2B1B17),
                  modifier = Modifier.size(14.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = "Live",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFF2B1B17),
                )
              }
            }
          }
        }
      }

      // Synced Analog Mini-Dial
      MiniAnalogClock(
        hour12 = displayHour,
        minute = if (state.isPreviewing) 0 else state.minute,
        ringColor = palette.accentColor,
        faceColor = palette.cardSurface,
        handColor = palette.primaryText,
        modifier = Modifier.size(58.dp),
      )
    }
  }
}

@Composable
fun MiniAnalogClock(
  hour12: Int,
  minute: Int,
  ringColor: Color,
  faceColor: Color,
  handColor: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = CircleShape,
    color = faceColor,
    border = BorderStroke(2.5.dp, ringColor),
  ) {
    Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
      val c = center
      val r = size.minDimension / 2f

      // Hour markers
      for (i in 0 until 12) {
        val angle = (i * 30.0 - 90.0) * (PI / 180.0)
        val dot = Offset(c.x + (cos(angle) * r * 0.82f).toFloat(), c.y + (sin(angle) * r * 0.82f).toFloat())
        drawCircle(
          color = handColor.copy(alpha = if (i % 3 == 0) 0.75f else 0.35f),
          radius = if (i % 3 == 0) 2.2f else 1.4f,
          center = dot,
        )
      }

      // Hour hand
      val hourAngle = (((hour12 % 12) + minute / 60f) * 30f - 90f) * (PI / 180.0)
      drawLine(
        color = handColor,
        start = c,
        end = Offset(c.x + (cos(hourAngle) * r * 0.50f).toFloat(), c.y + (sin(hourAngle) * r * 0.50f).toFloat()),
        strokeWidth = 3.5f,
        cap = StrokeCap.Round,
      )

      // Minute hand
      val minAngle = (minute * 6f - 90f) * (PI / 180.0)
      drawLine(
        color = ringColor,
        start = c,
        end = Offset(c.x + (cos(minAngle) * r * 0.72f).toFloat(), c.y + (sin(minAngle) * r * 0.72f).toFloat()),
        strokeWidth = 2.6f,
        cap = StrokeCap.Round,
      )

      drawCircle(color = ringColor, radius = 3.2f, center = c)
    }
  }
}

@Composable
fun MonkeySpeechBubble(
  text: String?,
  palette: EnvironmentPalette,
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier, contentAlignment = Alignment.Center) {
    AnimatedVisibility(
      visible = !text.isNullOrBlank(),
      enter = fadeIn() + scaleIn(initialScale = 0.85f),
      exit = fadeOut() + scaleOut(targetScale = 0.9f),
    ) {
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = palette.cardSurface,
        border = BorderStroke(1.5.dp, palette.accentColor.copy(alpha = 0.65f)),
        tonalElevation = 6.dp,
        modifier = Modifier.testTag("monkey_speech_bubble"),
      ) {
        Text(
          text = text.orEmpty(),
          style = MaterialTheme.typography.titleMedium,
          color = palette.primaryText,
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
        )
      }
    }
  }
}
