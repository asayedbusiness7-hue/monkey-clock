package com.example.ui

import android.app.Activity
import android.view.WindowManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Stairs
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.MonkeyClockUiState
import com.example.model.MonkeyReaction
import com.example.model.MonkeyScenarios
import com.example.model.TimePeriod
import com.example.ui.components.ClockDisplayCard
import com.example.ui.components.JungleStageBackground
import com.example.ui.components.MonkeyCharacterStage
import com.example.ui.components.MonkeySpeechBubble
import com.example.ui.components.ScenarioHourChip
import com.example.ui.components.ScenarioPickerStrip
import com.example.ui.components.SettingsBottomSheet
import com.example.ui.theme.EnvironmentPalette
import com.example.ui.theme.paletteFor

@Composable
fun MonkeyClockScreen(viewModel: ClockViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val palette = paletteFor(uiState.timePeriod, uiState.settings.batterySaverEnabled)
  val haptic = LocalHapticFeedback.current
  val context = LocalContext.current
  var showSettings by rememberSaveable { mutableStateOf(false) }

  // Pause ticking when app goes to background for battery efficiency
  LifecycleEventEffect(Lifecycle.Event.ON_START) { viewModel.setForegroundActive(true) }
  LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.setForegroundActive(false) }

  // Keep Screen On support for desk-clock use
  DisposableEffect(uiState.settings.keepScreenOn, context) {
    val window = (context as? Activity)?.window
    if (uiState.settings.keepScreenOn) {
      window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    } else {
      window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
    onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
  }

  Scaffold(
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    containerColor = palette.skyTop,
  ) { innerPadding ->
    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      JungleStageBackground(
        palette = palette,
        batterySaver = uiState.settings.batterySaverEnabled,
        modifier = Modifier.fillMaxSize(),
      )

      BoxWithConstraints(
        modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(),
      ) {
        val isWide = maxWidth >= 640.dp && maxWidth > maxHeight

        if (isWide) {
          TabletLandscapeLayout(
            state = uiState,
            palette = palette,
            onTapMonkey = {
              haptic.performHapticFeedback(HapticFeedbackType.LongPress)
              viewModel.onMonkeyTapped()
            },
            onTriggerReaction = { reaction ->
              haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              viewModel.triggerReaction(reaction)
            },
            onSelectHour = { hour ->
              haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              viewModel.selectPreviewHour(hour)
            },
            onToggleBatterySaver = {
              viewModel.setBatterySaver(!uiState.settings.batterySaverEnabled)
            },
            onOpenSettings = { showSettings = true },
          )
        } else {
          PhonePortraitLayout(
            state = uiState,
            palette = palette,
            onTapMonkey = {
              haptic.performHapticFeedback(HapticFeedbackType.LongPress)
              viewModel.onMonkeyTapped()
            },
            onTriggerReaction = { reaction ->
              haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              viewModel.triggerReaction(reaction)
            },
            onSelectHour = { hour ->
              haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              viewModel.selectPreviewHour(hour)
            },
            onToggleBatterySaver = {
              viewModel.setBatterySaver(!uiState.settings.batterySaverEnabled)
            },
            onOpenSettings = { showSettings = true },
          )
        }
      }
    }
  }

  if (showSettings) {
    SettingsBottomSheet(
      settings = uiState.settings,
      onDismiss = { showSettings = false },
      onToggle24Hour = viewModel::setUse24Hour,
      onToggleShowSeconds = viewModel::setShowSeconds,
      onSelectEnvironment = viewModel::setEnvironmentMode,
      onToggleBatterySaver = viewModel::setBatterySaver,
      onToggleSound = viewModel::setSoundEnabled,
      onToggleKeepScreenOn = viewModel::setKeepScreenOn,
    )
  }
}

@Composable
private fun PhonePortraitLayout(
  state: MonkeyClockUiState,
  palette: EnvironmentPalette,
  onTapMonkey: () -> Unit,
  onTriggerReaction: (MonkeyReaction) -> Unit,
  onSelectHour: (Int?) -> Unit,
  onToggleBatterySaver: () -> Unit,
  onOpenSettings: () -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxSize().padding(bottom = 12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    TopStatusBar(
      state = state,
      palette = palette,
      onToggleBatterySaver = onToggleBatterySaver,
      onOpenSettings = onOpenSettings,
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
    )

    ClockDisplayCard(
      state = state,
      palette = palette,
      onResetToLive = { onSelectHour(null) },
      modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp).padding(horizontal = 16.dp),
    )

    Spacer(modifier = Modifier.height(8.dp))

    MonkeySpeechBubble(
      text = state.speechBubbleText ?: state.activeScenario.subtitle,
      palette = palette,
      modifier = Modifier.padding(horizontal = 24.dp),
    )

    // Hero Monkey Stage
    Box(
      modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp),
      contentAlignment = Alignment.Center,
    ) {
      MonkeyCharacterStage(
        scenario = state.activeScenario.id,
        reaction = state.activeReaction,
        batterySaver = state.settings.batterySaverEnabled,
        contentDescriptionText = stringResource(R.string.cd_monkey_character),
        onTapMonkey = onTapMonkey,
        modifier = Modifier.fillMaxSize(),
      )
    }

    // Active Scenario Title Badge
    Surface(
      shape = RoundedCornerShape(999.dp),
      color = palette.cardSurface,
      border = BorderStroke(1.dp, palette.cardBorder),
      modifier = Modifier.padding(horizontal = 16.dp),
    ) {
      Text(
        text = "${state.activeScenario.hour12} O'Clock · ${state.activeScenario.title}",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = palette.primaryText,
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
      )
    }

    Spacer(modifier = Modifier.height(10.dp))

    QuickReactionRow(
      palette = palette,
      activeReaction = state.activeReaction,
      onTriggerReaction = onTriggerReaction,
    )

    Spacer(modifier = Modifier.height(10.dp))

    ScenarioPickerStrip(
      activeHour12 = state.activeScenario.hour12,
      isPreviewing = state.isPreviewing,
      palette = palette,
      onSelectHour = onSelectHour,
    )
  }
}

@Composable
private fun TabletLandscapeLayout(
  state: MonkeyClockUiState,
  palette: EnvironmentPalette,
  onTapMonkey: () -> Unit,
  onTriggerReaction: (MonkeyReaction) -> Unit,
  onSelectHour: (Int?) -> Unit,
  onToggleBatterySaver: () -> Unit,
  onOpenSettings: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 12.dp),
    horizontalArrangement = Arrangement.spacedBy(20.dp),
  ) {
    // Left Pane: Interactive Cartoon Monkey Stage
    Column(
      modifier = Modifier.weight(1f).fillMaxHeight(),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      MonkeySpeechBubble(
        text = state.speechBubbleText ?: state.activeScenario.subtitle,
        palette = palette,
        modifier = Modifier.padding(top = 8.dp),
      )

      Box(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentAlignment = Alignment.Center,
      ) {
        MonkeyCharacterStage(
          scenario = state.activeScenario.id,
          reaction = state.activeReaction,
          batterySaver = state.settings.batterySaverEnabled,
          contentDescriptionText = stringResource(R.string.cd_monkey_character),
          onTapMonkey = onTapMonkey,
          modifier = Modifier.fillMaxSize(),
        )
      }

      QuickReactionRow(
        palette = palette,
        activeReaction = state.activeReaction,
        onTriggerReaction = onTriggerReaction,
      )
    }

    // Right Pane: Clock Card + Scenario Explorer Grid
    Column(
      modifier = Modifier.weight(1f).fillMaxHeight(),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      TopStatusBar(
        state = state,
        palette = palette,
        onToggleBatterySaver = onToggleBatterySaver,
        onOpenSettings = onOpenSettings,
        modifier = Modifier.fillMaxWidth(),
      )

      ClockDisplayCard(
        state = state,
        palette = palette,
        onResetToLive = { onSelectHour(null) },
        modifier = Modifier.fillMaxWidth(),
      )

      Surface(
        shape = RoundedCornerShape(22.dp),
        color = palette.cardSurface,
        border = BorderStroke(1.2.dp, palette.cardBorder),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "${state.activeScenario.hour12} O'Clock · ${state.activeScenario.title}",
              style = MaterialTheme.typography.titleLarge,
              color = palette.primaryText,
            )
            Text(
              text = state.activeScenario.subtitle,
              style = MaterialTheme.typography.bodyMedium,
              color = palette.secondaryText,
            )
          }
          if (state.isPreviewing) {
            Surface(
              onClick = { onSelectHour(null) },
              shape = RoundedCornerShape(999.dp),
              color = palette.accentColor,
              modifier = Modifier.heightIn(min = 48.dp),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Refresh,
                  contentDescription = stringResource(R.string.cd_return_live),
                  tint = Color(0xFF2B1B17),
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "Live",
                  style = MaterialTheme.typography.labelLarge,
                  color = Color(0xFF2B1B17),
                )
              }
            }
          }
        }
      }

      LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 156.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.weight(1f).fillMaxWidth(),
      ) {
        items(MonkeyScenarios.all, key = { it.hour12 }) { scenario ->
          ScenarioHourChip(
            scenario = scenario,
            selected = state.activeScenario.hour12 == scenario.hour12 && state.isPreviewing,
            isCurrentLiveHour = state.activeScenario.hour12 == scenario.hour12 && !state.isPreviewing,
            palette = palette,
            onClick = { onSelectHour(scenario.hour12) },
          )
        }
      }
    }
  }
}

@Composable
private fun TopStatusBar(
  state: MonkeyClockUiState,
  palette: EnvironmentPalette,
  onToggleBatterySaver: () -> Unit,
  onOpenSettings: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Surface(
      shape = RoundedCornerShape(999.dp),
      color = palette.cardSurface,
      border = BorderStroke(1.dp, palette.cardBorder),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        val periodIcon =
          when (state.timePeriod) {
            TimePeriod.DAWN -> Icons.Rounded.WbTwilight
            TimePeriod.DAY -> Icons.Rounded.WbSunny
            TimePeriod.SUNSET -> Icons.Rounded.WbTwilight
            TimePeriod.NIGHT -> Icons.Rounded.DarkMode
          }
        Icon(
          imageVector = periodIcon,
          contentDescription = null,
          tint = palette.accentColor,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "Monkey O'Clock · ${state.timePeriod.label}",
          style = MaterialTheme.typography.labelLarge,
          color = palette.primaryText,
        )
      }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
      Surface(
        onClick = onToggleBatterySaver,
        shape = CircleShape,
        color =
          if (state.settings.batterySaverEnabled) palette.accentColor
          else palette.cardSurface,
        border = BorderStroke(1.dp, palette.cardBorder),
        modifier = Modifier.testTag("quick_battery_saver_button"),
      ) {
        Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Rounded.BatterySaver,
            contentDescription = "Toggle battery saver",
            tint =
              if (state.settings.batterySaverEnabled) Color(0xFF2B1B17)
              else palette.primaryText,
            modifier = Modifier.size(22.dp),
          )
        }
      }

      Surface(
        shape = CircleShape,
        color = palette.cardSurface,
        border = BorderStroke(1.dp, palette.cardBorder),
      ) {
        IconButton(
          onClick = onOpenSettings,
          modifier = Modifier.testTag("settings_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Settings,
            contentDescription = stringResource(R.string.cd_settings),
            tint = palette.primaryText,
          )
        }
      }
    }
  }
}

@Composable
private fun QuickReactionRow(
  palette: EnvironmentPalette,
  activeReaction: MonkeyReaction,
  onTriggerReaction: (MonkeyReaction) -> Unit,
) {
  val reactions =
    listOf(
      MonkeyReaction.STAIR_SLIP to Icons.Rounded.Stairs,
      MonkeyReaction.TICKLE_GIGGLE to Icons.Rounded.Mood,
      MonkeyReaction.BANANA_TOSS to Icons.Rounded.AutoAwesome,
      MonkeyReaction.BARREL_FLIP to Icons.Rounded.Refresh,
      MonkeyReaction.CHEEKY_WAVE to Icons.Rounded.PanTool,
      MonkeyReaction.SURPRISE_BOOP to Icons.Rounded.Favorite,
    )

  LazyRow(
    contentPadding = PaddingValues(horizontal = 16.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    modifier = Modifier.testTag("quick_reaction_row"),
  ) {
    items(reactions, key = { it.first.name }) { (reaction, icon) ->
      val selected = activeReaction == reaction
      Surface(
        onClick = { onTriggerReaction(reaction) },
        shape = RoundedCornerShape(999.dp),
        color = if (selected) palette.accentColor else palette.cardSurface,
        border =
          BorderStroke(
            1.2.dp,
            if (selected) palette.accentColor else palette.cardBorder,
          ),
        modifier = Modifier.heightIn(min = 48.dp).testTag("reaction_btn_${reaction.name.lowercase()}"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          val tint = if (selected) Color(0xFF2B1B17) else palette.primaryText
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = reaction.label,
            style = MaterialTheme.typography.labelLarge,
            color = tint,
          )
        }
      }
    }
  }
}
