package com.example.ui

import android.app.Activity
import android.view.WindowManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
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
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Stairs
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VoiceOverOff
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    containerColor = palette.skyFallback,
  ) { innerPadding ->
    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      JungleStageBackground(
        palette = palette,
        batterySaver = uiState.settings.batterySaverEnabled,
        modifier = Modifier.fillMaxSize(),
      )

      BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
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
            onSpeakHourNow = { viewModel.announceCurrentHour(forceEnableIfOff = true) },
            onStopSpeech = viewModel::stopHourlySpeech,
            onCycleTheme = viewModel::cycleEnvironmentMode,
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
            onSpeakHourNow = { viewModel.announceCurrentHour(forceEnableIfOff = true) },
            onStopSpeech = viewModel::stopHourlySpeech,
            onCycleTheme = viewModel::cycleEnvironmentMode,
            onOpenSettings = { showSettings = true },
          )
        }
      }
    }
  }

  if (showSettings) {
    SettingsBottomSheet(
      settings = uiState.settings,
      isSpeakingAnnouncement = uiState.isSpeakingAnnouncement,
      onDismiss = { showSettings = false },
      onToggle24Hour = viewModel::setUse24Hour,
      onToggleShowSeconds = viewModel::setShowSeconds,
      onSelectEnvironment = viewModel::setEnvironmentMode,
      onToggleBatterySaver = viewModel::setBatterySaver,
      onToggleSound = viewModel::setSoundEnabled,
      onToggleHourlySpeech = viewModel::setHourlySpeechEnabled,
      onSpeakHourNow = { viewModel.announceCurrentHour(forceEnableIfOff = true) },
      onStopSpeech = viewModel::stopHourlySpeech,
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
  onSpeakHourNow: () -> Unit,
  onStopSpeech: () -> Unit,
  onCycleTheme: () -> Unit,
  onOpenSettings: () -> Unit,
) {
  val density = LocalDensity.current
  val statusTopPx = WindowInsets.statusBars.getTop(density).toFloat()
  val navBottomPx = WindowInsets.navigationBars.getBottom(density).toFloat()
  var topHeaderHeightPx by remember { mutableIntStateOf(0) }
  var bottomControlsHeightPx by remember { mutableIntStateOf(0) }

  Box(modifier = Modifier.fillMaxSize()) {
    // Full-screen hero stage so monkey can walk, sail, jump from hills, and bounce off trees edge-to-edge
    MonkeyCharacterStage(
      scenario = state.activeScenario.id,
      timePeriod = state.timePeriod,
      isPreviewing = state.isPreviewing,
      reaction = state.activeReaction,
      reactionNonce = state.reactionNonce,
      heroLighting = palette.heroLighting,
      batterySaver = state.settings.batterySaverEnabled,
      contentDescriptionText = stringResource(R.string.cd_monkey_character),
      onTapMonkey = onTapMonkey,
      topClearancePx = statusTopPx + topHeaderHeightPx,
      bottomClearancePx = navBottomPx + bottomControlsHeightPx,
      modifier = Modifier.fillMaxSize(),
    )

    Column(
      modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(bottom = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().onSizeChanged { topHeaderHeightPx = it.height },
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        TopStatusBar(
          state = state,
          palette = palette,
          onToggleBatterySaver = onToggleBatterySaver,
          onSpeakHourNow = onSpeakHourNow,
          onStopSpeech = onStopSpeech,
          onCycleTheme = onCycleTheme,
          onOpenSettings = onOpenSettings,
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        )

        ClockDisplayCard(
          state = state,
          palette = palette,
          onResetToLive = { onSelectHour(null) },
          modifier = Modifier.fillMaxWidth().widthIn(max = 460.dp).padding(horizontal = 20.dp),
        )
      }

      // Open scenic play stage (speech bubble floats cleanly near top without changing stage bounds)
      Box(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentAlignment = Alignment.TopCenter,
      ) {
        MonkeySpeechBubble(
          text = state.speechBubbleText,
          palette = palette,
          isSpeakingAnnouncement = state.isSpeakingAnnouncement,
          onStopSpeech = onStopSpeech,
          modifier = Modifier.padding(top = 10.dp, start = 20.dp, end = 20.dp),
        )
      }

      Column(
        modifier = Modifier.fillMaxWidth().onSizeChanged { bottomControlsHeightPx = it.height },
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        QuickReactionRow(
          palette = palette,
          activeReaction = state.activeReaction,
          onTriggerReaction = onTriggerReaction,
        )

        Spacer(modifier = Modifier.height(8.dp))

        ScenarioPickerStrip(
          activeHour12 = state.activeScenario.hour12,
          isPreviewing = state.isPreviewing,
          palette = palette,
          onSelectHour = onSelectHour,
        )
      }
    }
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
  onSpeakHourNow: () -> Unit,
  onStopSpeech: () -> Unit,
  onCycleTheme: () -> Unit,
  onOpenSettings: () -> Unit,
) {
  var leftBottomHeightPx by remember { mutableIntStateOf(0) }

  Row(
    modifier =
      Modifier.fillMaxSize()
        .statusBarsPadding()
        .navigationBarsPadding()
        .padding(horizontal = 20.dp, vertical = 12.dp),
    horizontalArrangement = Arrangement.spacedBy(20.dp),
  ) {
    // Left Pane: Full-height scenic stage so hero can roam, sail, jump, and tree-bounce freely
    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
      MonkeyCharacterStage(
        scenario = state.activeScenario.id,
        timePeriod = state.timePeriod,
        isPreviewing = state.isPreviewing,
        reaction = state.activeReaction,
        reactionNonce = state.reactionNonce,
        heroLighting = palette.heroLighting,
        batterySaver = state.settings.batterySaverEnabled,
        contentDescriptionText = stringResource(R.string.cd_monkey_character),
        onTapMonkey = onTapMonkey,
        topClearancePx = 0f,
        bottomClearancePx = leftBottomHeightPx.toFloat(),
        modifier = Modifier.fillMaxSize(),
      )

      MonkeySpeechBubble(
        text = state.speechBubbleText,
        palette = palette,
        isSpeakingAnnouncement = state.isSpeakingAnnouncement,
        onStopSpeech = onStopSpeech,
        modifier = Modifier.align(Alignment.TopCenter).padding(top = 12.dp, start = 12.dp, end = 12.dp),
      )

      Box(
        modifier =
          Modifier.align(Alignment.BottomCenter)
            .fillMaxWidth()
            .onSizeChanged { leftBottomHeightPx = it.height },
      ) {
        QuickReactionRow(
          palette = palette,
          activeReaction = state.activeReaction,
          onTriggerReaction = onTriggerReaction,
        )
      }
    }

    // Right Pane: Clean Clock Card + Scenario Explorer Grid
    Column(
      modifier = Modifier.weight(1f).fillMaxHeight(),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      TopStatusBar(
        state = state,
        palette = palette,
        onToggleBatterySaver = onToggleBatterySaver,
        onSpeakHourNow = onSpeakHourNow,
        onStopSpeech = onStopSpeech,
        onCycleTheme = onCycleTheme,
        onOpenSettings = onOpenSettings,
        modifier = Modifier.fillMaxWidth(),
      )

      ClockDisplayCard(
        state = state,
        palette = palette,
        onResetToLive = { onSelectHour(null) },
        modifier = Modifier.fillMaxWidth(),
      )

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
  onSpeakHourNow: () -> Unit,
  onStopSpeech: () -> Unit,
  onCycleTheme: () -> Unit,
  onOpenSettings: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val cardSurface by animateColorAsState(palette.cardSurface, tween(800), label = "topCardSurface")
  val cardBorder by animateColorAsState(palette.cardBorder, tween(800), label = "topCardBorder")
  val accentColor by animateColorAsState(palette.accentColor, tween(800), label = "topAccentColor")

  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Surface(
      onClick = onCycleTheme,
      shape = RoundedCornerShape(999.dp),
      color = cardSurface,
      border =
        BorderStroke(
          1.0.dp,
          Brush.verticalGradient(listOf(palette.cardHighlightBorder, cardBorder)),
        ),
      modifier = Modifier.heightIn(min = 48.dp).testTag("theme_cycle_pill"),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        val periodIcon =
          when (state.timePeriod) {
            TimePeriod.MORNING -> Icons.Rounded.WbTwilight
            TimePeriod.NOON -> Icons.Rounded.WbSunny
            TimePeriod.AFTERNOON -> Icons.Rounded.LightMode
            TimePeriod.SUNSET -> Icons.Rounded.WbTwilight
            TimePeriod.NIGHT -> Icons.Rounded.DarkMode
            TimePeriod.LATE_NIGHT -> Icons.Rounded.Bedtime
          }
        Icon(
          imageVector = periodIcon,
          contentDescription = "Cycle environment theme",
          tint = accentColor,
          modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = state.timePeriod.label,
          style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 0.25.sp),
          color = palette.primaryText,
        )
      }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
      Surface(
        onClick = { if (state.isSpeakingAnnouncement) onStopSpeech() else onSpeakHourNow() },
        shape = CircleShape,
        color = if (state.isSpeakingAnnouncement) accentColor else cardSurface,
        border = BorderStroke(1.0.dp, if (state.isSpeakingAnnouncement) accentColor else cardBorder),
        modifier = Modifier.testTag("hourly_speech_button"),
      ) {
        Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
          Icon(
            imageVector =
              when {
                state.isSpeakingAnnouncement -> Icons.Rounded.Stop
                state.settings.hourlySpeechEnabled -> Icons.Rounded.RecordVoiceOver
                else -> Icons.Rounded.VoiceOverOff
              },
            contentDescription =
              when {
                state.isSpeakingAnnouncement -> stringResource(R.string.cd_stop_speech)
                state.settings.hourlySpeechEnabled -> stringResource(R.string.cd_speak_hour)
                else -> stringResource(R.string.cd_hourly_speech_off)
              },
            tint =
              when {
                state.isSpeakingAnnouncement -> palette.accentContent
                state.settings.hourlySpeechEnabled -> accentColor
                else -> palette.secondaryText
              },
            modifier = Modifier.size(20.dp),
          )
        }
      }

      Surface(
        onClick = onToggleBatterySaver,
        shape = CircleShape,
        color = if (state.settings.batterySaverEnabled) accentColor else cardSurface,
        border = BorderStroke(1.0.dp, cardBorder),
        modifier = Modifier.testTag("quick_battery_saver_button"),
      ) {
        Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Rounded.BatterySaver,
            contentDescription = "Toggle battery saver",
            tint =
              if (state.settings.batterySaverEnabled) palette.accentContent
              else palette.primaryText,
            modifier = Modifier.size(20.dp),
          )
        }
      }

      Surface(
        shape = CircleShape,
        color = cardSurface,
        border = BorderStroke(1.0.dp, cardBorder),
      ) {
        IconButton(
          onClick = onOpenSettings,
          modifier = Modifier.testTag("settings_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Settings,
            contentDescription = stringResource(R.string.cd_settings),
            tint = palette.primaryText,
            modifier = Modifier.size(20.dp),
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
      val interactionSource = remember { MutableInteractionSource() }
      val isPressed by interactionSource.collectIsPressedAsState()

      val springScale by
        animateFloatAsState(
          targetValue =
            when {
              isPressed -> 0.89f
              selected -> 1.06f
              else -> 1f
            },
          animationSpec =
            spring(
              dampingRatio = Spring.DampingRatioMediumBouncy,
              stiffness = 460f,
            ),
          label = "reaction_btn_scale_${reaction.name}",
        )

      val btnColor by
        animateColorAsState(
          targetValue = if (selected) palette.accentColor else palette.cardSurface,
          animationSpec = tween(300),
          label = "reaction_btn_color_${reaction.name}",
        )

      Surface(
        onClick = { onTriggerReaction(reaction) },
        interactionSource = interactionSource,
        shape = RoundedCornerShape(999.dp),
        color = btnColor,
        border =
          BorderStroke(
            width = if (selected) 1.4.dp else 1.0.dp,
            brush =
              Brush.verticalGradient(
                if (selected) listOf(palette.accentColor, palette.accentColor)
                else listOf(palette.cardHighlightBorder, palette.cardBorder),
              ),
          ),
        modifier =
          Modifier.heightIn(min = 48.dp)
            .graphicsLayer {
              scaleX = springScale
              scaleY = springScale
            }
            .testTag("reaction_btn_${reaction.name.lowercase()}"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          val tint = if (selected) palette.accentContent else palette.primaryText
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(5.dp))
          Text(
            text = reaction.label,
            style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 0.2.sp),
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            color = tint,
          )
        }
      }
    }
  }
}
