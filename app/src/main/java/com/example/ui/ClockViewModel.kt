package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ClockPreferencesRepository
import com.example.data.MonkeySoundPlayer
import com.example.model.ClockSettings
import com.example.model.EnvironmentMode
import com.example.model.MonkeyClockUiState
import com.example.model.MonkeyReaction
import com.example.model.MonkeyScenarios
import com.example.model.TimePeriod
import com.example.model.resolveTimePeriod
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class ClockViewModel(application: Application) : AndroidViewModel(application) {

  private val repository = ClockPreferencesRepository(application.applicationContext)
  private val soundPlayer = MonkeySoundPlayer()
  private val dateFormatter = SimpleDateFormat("EEE, MMM d", Locale.getDefault())

  private val _uiState = MutableStateFlow(MonkeyClockUiState())
  val uiState: StateFlow<MonkeyClockUiState> = _uiState.asStateFlow()

  private var tickerJob: Job? = null
  private var reactionClearJob: Job? = null
  private var bubbleClearJob: Job? = null
  private var isForegroundActive = true
  private var reactionCycleIndex = 0

  init {
    refreshTimeSnapshot()
    observeSettings()
    startTicker()
  }

  private fun observeSettings() {
    viewModelScope.launch {
      repository.settingsFlow.collect { settings ->
        _uiState.update { current ->
          val period = computeTimePeriod(current.hour24, current.previewHour12, settings.environmentMode)
          current.copy(settings = settings, timePeriod = period)
        }
      }
    }
  }

  fun setForegroundActive(active: Boolean) {
    isForegroundActive = active
    if (active) {
      refreshTimeSnapshot()
      startTicker()
    } else {
      tickerJob?.cancel()
    }
  }

  private fun startTicker() {
    tickerJob?.cancel()
    tickerJob =
      viewModelScope.launch {
        while (isActive && isForegroundActive) {
          refreshTimeSnapshot()
          val intervalMs = if (_uiState.value.settings.batterySaverEnabled) 1000L else 250L
          delay(intervalMs)
        }
      }
  }

  private fun refreshTimeSnapshot() {
    val calendar = Calendar.getInstance()
    val hour24 = calendar.get(Calendar.HOUR_OF_DAY)
    val rawHour12 = calendar.get(Calendar.HOUR)
    val hour12 = if (rawHour12 == 0) 12 else rawHour12
    val minute = calendar.get(Calendar.MINUTE)
    val second = calendar.get(Calendar.SECOND)
    val isAm = calendar.get(Calendar.AM_PM) == Calendar.AM
    val dateLabel = dateFormatter.format(calendar.time)

    val prevHour12 = _uiState.value.hour12
    var hourChangedWhileLive = false

    _uiState.update { current ->
      val effectiveHour12 = current.previewHour12 ?: hour12
      if (current.previewHour12 == null && current.dateLabel.isNotEmpty() && prevHour12 != hour12) {
        hourChangedWhileLive = true
      }
      val scenario = MonkeyScenarios.forHour12(effectiveHour12)
      val period = computeTimePeriod(hour24, current.previewHour12, current.settings.environmentMode)
      current.copy(
        hour24 = hour24,
        hour12 = hour12,
        minute = minute,
        second = second,
        isAm = isAm,
        dateLabel = dateLabel,
        activeScenario = scenario,
        timePeriod = period,
      )
    }

    if (hourChangedWhileLive && !_uiState.value.settings.batterySaverEnabled) {
      triggerReaction(MonkeyReaction.STAIR_SLIP, countAsTap = false)
    }
  }

  private fun computeTimePeriod(
    liveHour24: Int,
    previewHour12: Int?,
    mode: EnvironmentMode,
  ): TimePeriod {
    return when (mode) {
      EnvironmentMode.AUTO -> {
        if (previewHour12 == null) {
          resolveTimePeriod(liveHour24)
        } else {
          // Give scenario preview a fitting natural time of day
          when (previewHour12) {
            6, 7 -> TimePeriod.DAWN
            in 8..11 -> TimePeriod.DAY
            12, 1, 2, 3, 4 -> TimePeriod.DAY
            5 -> TimePeriod.SUNSET
            else -> resolveTimePeriod(liveHour24)
          }
        }
      }
      EnvironmentMode.DAWN -> TimePeriod.DAWN
      EnvironmentMode.DAY -> TimePeriod.DAY
      EnvironmentMode.SUNSET -> TimePeriod.SUNSET
      EnvironmentMode.NIGHT -> TimePeriod.NIGHT
    }
  }

  fun onMonkeyTapped() {
    val reactions =
      listOf(
        MonkeyReaction.TICKLE_GIGGLE,
        MonkeyReaction.STAIR_SLIP,
        MonkeyReaction.BANANA_TOSS,
        MonkeyReaction.BARREL_FLIP,
        MonkeyReaction.CHEEKY_WAVE,
        MonkeyReaction.SURPRISE_BOOP,
      )
    val nextReaction = reactions[reactionCycleIndex % reactions.size]
    reactionCycleIndex++
    triggerReaction(nextReaction)
  }

  fun triggerReaction(reaction: MonkeyReaction, countAsTap: Boolean = true) {
    if (reaction == MonkeyReaction.NONE) return
    val quip = reaction.quips.random()

    _uiState.update { it.copy(activeReaction = reaction, speechBubbleText = quip) }

    if (_uiState.value.settings.soundEnabled) {
      soundPlayer.playReactionSound(reaction)
    }

    if (countAsTap) {
      viewModelScope.launch { repository.incrementTapCount() }
    }

    val durationMs = if (reaction == MonkeyReaction.STAIR_SLIP) 2350L else 1700L
    reactionClearJob?.cancel()
    reactionClearJob =
      viewModelScope.launch {
        delay(durationMs)
        _uiState.update { it.copy(activeReaction = MonkeyReaction.NONE) }
      }

    scheduleBubbleDismiss()
  }

  fun selectPreviewHour(hour12: Int?) {
    val currentHour = _uiState.value.activeScenario.hour12
    val targetHour = hour12 ?: _uiState.value.hour12
    val changedScenario = currentHour != targetHour || _uiState.value.isPreviewing != (hour12 != null)

    _uiState.update { current ->
      val scenario = MonkeyScenarios.forHour12(targetHour)
      val quip = if (hour12 != null) scenario.quips.firstOrNull() else "Back to live monkey time!"
      val period = computeTimePeriod(current.hour24, hour12, current.settings.environmentMode)
      current.copy(
        previewHour12 = hour12,
        activeScenario = scenario,
        timePeriod = period,
        speechBubbleText = quip,
      )
    }
    if (changedScenario && !_uiState.value.settings.batterySaverEnabled) {
      triggerReaction(MonkeyReaction.STAIR_SLIP, countAsTap = false)
    } else if (hour12 != null && _uiState.value.settings.soundEnabled) {
      soundPlayer.playScenarioSwitchChime(hour12)
    }
    scheduleBubbleDismiss()
  }

  fun showScenarioQuip() {
    val scenario = _uiState.value.activeScenario
    val quip = scenario.quips.random()
    _uiState.update { it.copy(speechBubbleText = quip) }
    scheduleBubbleDismiss()
  }

  private fun scheduleBubbleDismiss() {
    bubbleClearJob?.cancel()
    bubbleClearJob =
      viewModelScope.launch {
        delay(3200L)
        _uiState.update { it.copy(speechBubbleText = null) }
      }
  }

  fun setUse24Hour(enabled: Boolean) {
    viewModelScope.launch { repository.setUse24Hour(enabled) }
  }

  fun setShowSeconds(enabled: Boolean) {
    viewModelScope.launch { repository.setShowSeconds(enabled) }
  }

  fun setEnvironmentMode(mode: EnvironmentMode) {
    viewModelScope.launch { repository.setEnvironmentMode(mode) }
  }

  fun setBatterySaver(enabled: Boolean) {
    viewModelScope.launch {
      repository.setBatterySaver(enabled)
      if (isForegroundActive) startTicker()
    }
  }

  fun setSoundEnabled(enabled: Boolean) {
    viewModelScope.launch { repository.setSoundEnabled(enabled) }
  }

  fun setKeepScreenOn(enabled: Boolean) {
    viewModelScope.launch { repository.setKeepScreenOn(enabled) }
  }
}
