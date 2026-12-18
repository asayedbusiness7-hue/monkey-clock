package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MonkeyClockUiState
import com.example.ui.theme.EnvironmentPalette
import com.example.ui.theme.FredokaFontFamily

@Composable
fun ClockDisplayCard(
  state: MonkeyClockUiState,
  palette: EnvironmentPalette,
  onResetToLive: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val cardSurface by animateColorAsState(palette.cardSurface, tween(800), label = "cardSurface")
  val cardBorder by animateColorAsState(palette.cardBorder, tween(800), label = "cardBorder")
  val cardHighlightBorder by
    animateColorAsState(palette.cardHighlightBorder, tween(800), label = "cardHighlightBorder")
  val accentColor by animateColorAsState(palette.accentColor, tween(800), label = "accentColor")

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
    shape = RoundedCornerShape(24.dp),
    color = cardSurface,
    border =
      BorderStroke(
        width = 1.0.dp,
        brush = Brush.verticalGradient(listOf(cardHighlightBorder, cardBorder)),
      ),
    shadowElevation = 0.dp,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 11.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.Center,
      ) {
        Text(
          text = "$hourText:$minuteText",
          style =
            TextStyle(
              fontFamily = FredokaFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 48.sp,
              lineHeight = 50.sp,
              letterSpacing = (-1.0).sp,
              fontFeatureSettings = "tnum",
            ),
          color = palette.primaryText,
          modifier = Modifier.testTag("clock_time_text"),
        )
        if (state.settings.showSeconds && !state.isPreviewing) {
          Text(
            text = ":$secondText",
            style =
              TextStyle(
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 21.sp,
                fontFeatureSettings = "tnum",
              ),
            color = accentColor,
            modifier = Modifier.padding(start = 4.dp, bottom = 7.dp),
          )
        }
        if (!state.settings.use24HourFormat && !state.isPreviewing) {
          Text(
            text = if (state.isAm) "AM" else "PM",
            style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 0.5.sp),
            fontWeight = FontWeight.Bold,
            color = palette.secondaryText,
            modifier = Modifier.padding(start = 8.dp, bottom = 8.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(2.dp))

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        val scenarioLabel =
          when {
            state.isPreviewing -> state.activeScenario.title
            state.settings.environmentMode != com.example.model.EnvironmentMode.AUTO ||
              state.timePeriod == com.example.model.TimePeriod.LATE_NIGHT -> state.timePeriod.sceneActivity
            else -> state.activeScenario.title
          }
        val subtitle =
          if (state.isPreviewing) {
            "Preview ${state.previewHour12}:00 · $scenarioLabel"
          } else {
            "${state.dateLabel} · $scenarioLabel"
          }
        Text(
          text = subtitle,
          style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 0.25.sp),
          color = palette.secondaryText,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )

        if (state.isPreviewing) {
          Surface(
            onClick = onResetToLive,
            shape = RoundedCornerShape(999.dp),
            color = accentColor,
            modifier = Modifier.testTag("return_live_button"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = "Return to live time",
                tint = palette.accentContent,
                modifier = Modifier.size(13.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "Live",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = palette.accentContent,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun MonkeySpeechBubble(
  text: String?,
  palette: EnvironmentPalette,
  modifier: Modifier = Modifier,
  isSpeakingAnnouncement: Boolean = false,
  onStopSpeech: (() -> Unit)? = null,
) {
  val bubbleSurface by animateColorAsState(palette.bubbleSurface, tween(700), label = "bubbleSurface")
  val bubbleBorder by animateColorAsState(palette.cardHighlightBorder, tween(700), label = "bubbleBorder")
  val displayText =
    when {
      !text.isNullOrBlank() -> text
      isSpeakingAnnouncement -> "Announcing the hour..."
      else -> ""
    }

  Box(modifier = modifier, contentAlignment = Alignment.Center) {
    AnimatedVisibility(
      visible = displayText.isNotBlank() || isSpeakingAnnouncement,
      enter =
        fadeIn(tween(220)) +
          scaleIn(
            initialScale = 0.84f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 460f),
          ),
      exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.90f),
    ) {
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = bubbleSurface,
        border = BorderStroke(1.0.dp, bubbleBorder),
        shadowElevation = 3.dp,
        modifier = Modifier.testTag("monkey_speech_bubble"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = displayText,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.1.sp),
            color = palette.bubbleText,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false).padding(vertical = 2.dp),
          )
          if (isSpeakingAnnouncement && onStopSpeech != null) {
            Surface(
              onClick = onStopSpeech,
              shape = RoundedCornerShape(999.dp),
              color = palette.accentColor,
              modifier = Modifier.heightIn(min = 48.dp).testTag("stop_speech_button"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Stop,
                  contentDescription = "Stop hour announcement",
                  tint = palette.accentContent,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = "Stop",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color = palette.accentContent,
                )
              }
            }
          }
        }
      }
    }
  }
}
