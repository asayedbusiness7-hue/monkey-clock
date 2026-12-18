package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.SentimentVerySatisfied
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.MonkeyScenario
import com.example.model.MonkeyScenarioId
import com.example.model.MonkeyScenarios
import com.example.ui.theme.EnvironmentPalette

fun iconForScenario(id: MonkeyScenarioId): ImageVector =
  when (id) {
    MonkeyScenarioId.BANANA_LUNCH -> Icons.Rounded.WbSunny
    MonkeyScenarioId.COOL_SHADES -> Icons.Rounded.SentimentVerySatisfied
    MonkeyScenarioId.JUNGLE_ACROBAT -> Icons.Rounded.Park
    MonkeyScenarioId.TEATIME_DETECTIVE -> Icons.Rounded.Search
    MonkeyScenarioId.TROPICAL_DISCO -> Icons.Rounded.MusicNote
    MonkeyScenarioId.YOGA_ZEN -> Icons.Rounded.SelfImprovement
    MonkeyScenarioId.MORNING_COFFEE -> Icons.Rounded.Coffee
    MonkeyScenarioId.CHEF_BANANINI -> Icons.Rounded.Restaurant
    MonkeyScenarioId.ZOOMIES_DASH -> Icons.Rounded.Bolt
    MonkeyScenarioId.BUBBLEGUM_POP -> Icons.Rounded.AutoAwesome
    MonkeyScenarioId.STAR_GAZER -> Icons.Rounded.DarkMode
    MonkeyScenarioId.PARTY_KING -> Icons.Rounded.Celebration
  }

@Composable
fun ScenarioPickerStrip(
  activeHour12: Int,
  isPreviewing: Boolean,
  palette: EnvironmentPalette,
  onSelectHour: (Int?) -> Unit,
  modifier: Modifier = Modifier,
) {
  val listState = rememberLazyListState()

  LaunchedEffect(activeHour12) {
    val targetIdx = (activeHour12 - 1).coerceIn(0, 11)
    listState.animateScrollToItem(targetIdx)
  }

  Column(modifier = modifier.fillMaxWidth()) {
    LazyRow(
      state = listState,
      contentPadding = PaddingValues(horizontal = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.testTag("scenario_picker_row"),
    ) {
      item(key = "live_chip") {
        val selected = !isPreviewing
        Surface(
          onClick = { onSelectHour(null) },
          shape = RoundedCornerShape(16.dp),
          color = if (selected) palette.accentColor else palette.cardSurface,
          border =
            BorderStroke(
              1.5.dp,
              if (selected) palette.accentColor else palette.cardBorder,
            ),
          modifier = Modifier.heightIn(min = 48.dp).testTag("scenario_live_chip"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.Schedule,
              contentDescription = "Live clock mode",
              tint = if (selected) Color(0xFF2B1B17) else palette.primaryText,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Live",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = if (selected) Color(0xFF2B1B17) else palette.primaryText,
            )
          }
        }
      }

      items(MonkeyScenarios.all, key = { it.hour12 }) { scenario ->
        ScenarioHourChip(
          scenario = scenario,
          selected = activeHour12 == scenario.hour12 && isPreviewing,
          isCurrentLiveHour = activeHour12 == scenario.hour12 && !isPreviewing,
          palette = palette,
          onClick = { onSelectHour(scenario.hour12) },
        )
      }
    }
  }
}

@Composable
fun ScenarioHourChip(
  scenario: MonkeyScenario,
  selected: Boolean,
  isCurrentLiveHour: Boolean,
  palette: EnvironmentPalette,
  onClick: () -> Unit,
) {
  val highlighted = selected || isCurrentLiveHour
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(16.dp),
    color =
      when {
        selected -> palette.accentColor
        isCurrentLiveHour -> palette.accentColor.copy(alpha = 0.25f)
        else -> palette.cardSurface
      },
    border =
      BorderStroke(
        width = if (highlighted) 2.dp else 1.2.dp,
        color = if (highlighted) palette.accentColor else palette.cardBorder,
      ),
    modifier = Modifier.heightIn(min = 48.dp).testTag("scenario_chip_${scenario.hour12}"),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      val contentTint = if (selected) Color(0xFF2B1B17) else palette.primaryText
      Icon(
        imageVector = iconForScenario(scenario.id),
        contentDescription = null,
        tint = contentTint,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = "${scenario.hour12}h · ${scenario.title}",
        style = MaterialTheme.typography.labelLarge,
        fontWeight = if (highlighted) FontWeight.Bold else FontWeight.Medium,
        color = contentTint,
      )
      if (isCurrentLiveHour) {
        Spacer(modifier = Modifier.width(5.dp))
        Icon(
          imageVector = Icons.Rounded.Star,
          contentDescription = "Current hour",
          tint = palette.accentColor,
          modifier = Modifier.size(14.dp),
        )
      }
    }
  }
}
