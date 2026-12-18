package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ClockPreferencesRepository
import com.example.data.HourlySpeechSpeaker
import com.example.data.MonkeySoundPlayer
import com.example.model.EnvironmentMode
import com.example.model.MonkeyClockUiState
import com.example.model.MonkeyReaction
import com.example.model.MonkeyScenario
import com.example.model.MonkeyScenarios
import com.example.model.TimePeriod
import com.example.model.buildHourlyAnnouncement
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
  private val hourlySpeaker = HourlySpeechSpeaker(application.applicationContext)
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
    observeSpeakingState()
    startTicker()
  }

  private fun observeSpeakingState() {
    viewModelScope.launch {
      hourlySpeaker.isSpeaking.collect { speaking ->
        _uiState.update { it.copy(isSpeakingAnnouncement = speaking) }
      }
    }
  }

  private fun observeSettings() {
    viewModelScope.launch {
      repository.settingsFlow.collect { settings ->
        _uiState.update { current ->
          val period =
            computeTimePeriod(
              liveHour24 = current.hour24,
              liveMinute = current.minute,
              previewHour12 = current.previewHour12,
              mode = settings.environmentMode,
            )
          val scenario =
            resolveActiveScenario(
              liveHour12 = current.hour12,
              previewHour12 = current.previewHour12,
              mode = settings.environmentMode,
              period = period,
            )
          current.copy(
            settings = settings,
            timePeriod = period,
            activeScenario = scenario,
          )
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
      if (current.previewHour12 == null && current.dateLabel.isNotEmpty() && prevHour12 != hour12) {
        hourChangedWhileLive = true
      }
      val period =
        computeTimePeriod(
          liveHour24 = hour24,
          liveMinute = minute,
          previewHour12 = current.previewHour12,
          mode = current.settings.environmentMode,
        )
      val scenario =
        resolveActiveScenario(
          liveHour12 = hour12,
          previewHour12 = current.previewHour12,
          mode = current.settings.environmentMode,
          period = period,
        )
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

    if (hourChangedWhileLive) {
      if (!_uiState.value.settings.batterySaverEnabled) {
        triggerReaction(MonkeyReaction.STAIR_SLIP, countAsTap = false)
      }
      if (_uiState.value.settings.hourlySpeechEnabled) {
        speakHourAnnouncement(isPreview = false)
      }
    }
  }

  private fun computeTimePeriod(
    liveHour24: Int,
    liveMinute: Int,
    previewHour12: Int?,
    mode: EnvironmentMode,
  ): TimePeriod {
    return when (mode) {
      EnvironmentMode.AUTO -> {
        if (previewHour12 == null) {
          resolveTimePeriod(liveHour24, liveMinute)
        } else {
          when (previewHour12) {
            7, 8, 9 -> TimePeriod.MORNING
            12, 1, 2 -> TimePeriod.NOON
            3, 4 -> TimePeriod.AFTERNOON
            5, 6 -> TimePeriod.SUNSET
            10, 11 -> TimePeriod.NIGHT
            else -> resolveTimePeriod(liveHour24, liveMinute)
          }
        }
      }
      EnvironmentMode.MORNING -> TimePeriod.MORNING
      EnvironmentMode.NOON -> TimePeriod.NOON
      EnvironmentMode.AFTERNOON -> TimePeriod.AFTERNOON
      EnvironmentMode.SUNSET -> TimePeriod.SUNSET
      EnvironmentMode.NIGHT -> TimePeriod.NIGHT
      EnvironmentMode.LATE_NIGHT -> TimePeriod.LATE_NIGHT
    }
  }

  private fun resolveActiveScenario(
    liveHour12: Int,
    previewHour12: Int?,
    mode: EnvironmentMode,
    period: TimePeriod,
  ): MonkeyScenario {
    return when {
      previewHour12 != null -> MonkeyScenarios.forHour12(previewHour12)
      mode != EnvironmentMode.AUTO -> MonkeyScenarios.forTimePeriod(period)
      else -> MonkeyScenarios.forHour12(liveHour12)
    }
  }

  fun onMonkeyTapped() {
    val period = _uiState.value.timePeriod
    val reactions = themedTapReactions(period)
    val nextReaction = reactions[reactionCycleIndex % reactions.size]
    reactionCycleIndex++
    triggerReaction(nextReaction, customQuip = themedTapQuip(period, nextReaction))
  }

  fun triggerReaction(
    reaction: MonkeyReaction,
    countAsTap: Boolean = true,
    customQuip: String? = null,
  ) {
    if (reaction == MonkeyReaction.NONE) return
    val quip = customQuip ?: reaction.quips.random()

    _uiState.update {
      it.copy(
        activeReaction = reaction,
        reactionNonce = it.reactionNonce + 1,
        speechBubbleText = quip,
      )
    }

    if (_uiState.value.settings.soundEnabled) {
      soundPlayer.playReactionSound(reaction)
    }

    if (countAsTap) {
      viewModelScope.launch { repository.incrementTapCount() }
    }

    val durationMs = if (reaction == MonkeyReaction.STAIR_SLIP) 3400L else 1750L
    reactionClearJob?.cancel()
    reactionClearJob =
      viewModelScope.launch {
        delay(durationMs)
        _uiState.update { it.copy(activeReaction = MonkeyReaction.NONE) }
      }

    scheduleBubbleDismiss()
  }

  companion object {
    fun themedTapReactions(period: TimePeriod): List<MonkeyReaction> =
      when (period) {
        TimePeriod.MORNING ->
          listOf(
            MonkeyReaction.CHEEKY_WAVE,
            MonkeyReaction.BANANA_TOSS,
            MonkeyReaction.TICKLE_GIGGLE,
            MonkeyReaction.STAIR_SLIP,
          )
        TimePeriod.NOON ->
          listOf(
            MonkeyReaction.BARREL_FLIP,
            MonkeyReaction.BANANA_TOSS,
            MonkeyReaction.SURPRISE_BOOP,
            MonkeyReaction.STAIR_SLIP,
          )
        TimePeriod.AFTERNOON ->
          listOf(
            MonkeyReaction.BANANA_TOSS,
            MonkeyReaction.STAIR_SLIP,
            MonkeyReaction.BARREL_FLIP,
            MonkeyReaction.TICKLE_GIGGLE,
          )
        TimePeriod.SUNSET ->
          listOf(
            MonkeyReaction.BARREL_FLIP,
            MonkeyReaction.CHEEKY_WAVE,
            MonkeyReaction.TICKLE_GIGGLE,
            MonkeyReaction.STAIR_SLIP,
          )
        TimePeriod.NIGHT ->
          listOf(
            MonkeyReaction.SURPRISE_BOOP,
            MonkeyReaction.BARREL_FLIP,
            MonkeyReaction.CHEEKY_WAVE,
            MonkeyReaction.BANANA_TOSS,
          )
        TimePeriod.LATE_NIGHT ->
          listOf(
            MonkeyReaction.TICKLE_GIGGLE,
            MonkeyReaction.SURPRISE_BOOP,
            MonkeyReaction.CHEEKY_WAVE,
            MonkeyReaction.STAIR_SLIP,
          )
      }

    private fun themedTapQuip(period: TimePeriod, reaction: MonkeyReaction): String {
      if (reaction == MonkeyReaction.STAIR_SLIP) return reaction.quips.random()
      return when (period) {
        TimePeriod.MORNING ->
          listOf(
            "Good morning! Careful with my coconut brew!",
            "Sunrise stretch! Ready for a beach walk!",
            "Hee-hee! Early bird gets the banana!",
          ).random()
        TimePeriod.NOON ->
          listOf(
            "Splash flip! Best lagoon day ever!",
            "Catch that wave! Shades holding tight!",
            "Ahoy, captain monkey sailing through noon!",
          ).random()
        TimePeriod.AFTERNOON ->
          listOf(
            "Jungle spin! Watch out for that waterfall!",
            "Potassium boost! Off to the next vine!",
            "Hee-hee! Cliff-jumping tickles!",
          ).random()
        TimePeriod.SUNSET ->
          listOf(
            "Golden-hour canopy flip!",
            "Swinging high in the sunset glow!",
            "Ooh! Feel that warm sunset breeze!",
          ).random()
        TimePeriod.NIGHT ->
          listOf(
            "Boop! Caught a shooting star sparkle!",
            "Moonbeam flip under the starry sky!",
            "I see a banana constellation up there!",
          ).random()
        TimePeriod.LATE_NIGHT ->
          listOf(
            "Hehe... gentle midnight tickles... zZz",
            "Boop! Don't wake the palm trees!",
            "Cozy night-light hug!",
          ).random()
      }
    }
  }

  fun selectPreviewHour(hour12: Int?) {
    val currentHour = _uiState.value.activeScenario.hour12
    val targetHour = hour12 ?: _uiState.value.hour12
    val changedScenario = currentHour != targetHour || _uiState.value.isPreviewing != (hour12 != null)

    _uiState.update { current ->
      val period =
        computeTimePeriod(
          liveHour24 = current.hour24,
          liveMinute = current.minute,
          previewHour12 = hour12,
          mode = current.settings.environmentMode,
        )
      val scenario =
        resolveActiveScenario(
          liveHour12 = current.hour12,
          previewHour12 = hour12,
          mode = current.settings.environmentMode,
          period = period,
        )
      val quip = if (hour12 != null) scenario.quips.firstOrNull() else "Back to live monkey time!"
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
    if (hour12 != null && changedScenario && _uiState.value.settings.hourlySpeechEnabled) {
      speakHourAnnouncement(isPreview = true)
    } else if (hour12 == null) {
      stopHourlySpeech()
    }
  }

  fun setUse24Hour(enabled: Boolean) {
    viewModelScope.launch { repository.setUse24Hour(enabled) }
  }

  fun setShowSeconds(enabled: Boolean) {
    viewModelScope.launch { repository.setShowSeconds(enabled) }
  }

  fun setEnvironmentMode(mode: EnvironmentMode) {
    _uiState.update { current ->
      val updatedSettings = current.settings.copy(environmentMode = mode)
      val period =
        computeTimePeriod(
          liveHour24 = current.hour24,
          liveMinute = current.minute,
          previewHour12 = null,
          mode = mode,
        )
      val scenario =
        resolveActiveScenario(
          liveHour12 = current.hour12,
          previewHour12 = null,
          mode = mode,
          period = period,
        )
      val quip =
        when (mode) {
          EnvironmentMode.AUTO -> "Synced to live time!"
          EnvironmentMode.MORNING -> "Strolling the sunrise beach with coconut brew!"
          EnvironmentMode.NOON -> "Setting sail across the turquoise lagoon!"
          EnvironmentMode.AFTERNOON -> "Bouncing from the rocky hill to the waterfall!"
          EnvironmentMode.SUNSET -> "Swinging & bouncing from palm to palm!"
          EnvironmentMode.NIGHT -> "Moon-jumping under the starry sky!"
          EnvironmentMode.LATE_NIGHT -> "Quiet midnight tiptoe... zZz"
        }
      current.copy(
        previewHour12 = null,
        settings = updatedSettings,
        timePeriod = period,
        activeScenario = scenario,
        speechBubbleText = quip,
      )
    }
    if (_uiState.value.settings.soundEnabled) {
      soundPlayer.playScenarioSwitchChime(_uiState.value.activeScenario.hour12)
    }
    scheduleBubbleDismiss()
    viewModelScope.launch { repository.setEnvironmentMode(mode) }
  }

  fun cycleEnvironmentMode() {
    val entries = EnvironmentMode.entries
    val currentIdx = entries.indexOf(_uiState.value.settings.environmentMode)
    val nextMode = entries[(currentIdx + 1) % entries.size]
    setEnvironmentMode(nextMode)
  }

  private fun scheduleBubbleDismiss(durationMs: Long = 2800L) {
    bubbleClearJob?.cancel()
    bubbleClearJob =
      viewModelScope.launch {
        delay(durationMs)
        _uiState.update { it.copy(speechBubbleText = null) }
      }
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

  fun setHourlySpeechEnabled(enabled: Boolean) {
    if (!enabled) {
      stopHourlySpeech()
    }
    viewModelScope.launch { repository.setHourlySpeechEnabled(enabled) }
  }

  fun announceCurrentHour(forceEnableIfOff: Boolean = false) {
    val state = _uiState.value
    if (forceEnableIfOff && !state.settings.hourlySpeechEnabled) {
      viewModelScope.launch { repository.setHourlySpeechEnabled(true) }
    }
    speakHourAnnouncement(isPreview = state.isPreviewing)
  }

  fun stopHourlySpeech() {
    hourlySpeaker.stop()
    _uiState.update { it.copy(isSpeakingAnnouncement = false) }
  }

  private fun speakHourAnnouncement(isPreview: Boolean) {
    val state = _uiState.value
    val targetHour24 =
      if (isPreview && state.previewHour12 != null) state.previewHour12 else state.hour24
    val targetHour12 =
      if (isPreview && state.previewHour12 != null) state.previewHour12 else state.hour12
    val announcement =
      buildHourlyAnnouncement(
        hour24 = targetHour24,
        hour12 = targetHour12,
        isAm = state.isAm,
        use24HourFormat = state.settings.use24HourFormat,
        scenario = state.activeScenario,
        isPreview = isPreview,
      )
    _uiState.update { it.copy(speechBubbleText = announcement) }
    scheduleBubbleDismiss(durationMs = 5200L)
    hourlySpeaker.speak(announcement)
  }

  fun setKeepScreenOn(enabled: Boolean) {
    viewModelScope.launch { repository.setKeepScreenOn(enabled) }
  }

  override fun onCleared() {
    hourlySpeaker.shutdown()
    super.onCleared()
  }
}
