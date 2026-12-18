package com.example.data

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Offline Android TextToSpeech announcer for hourly monkey announcements,
 * with immediate stop control and observable speaking state.
 */
class HourlySpeechSpeaker(private val context: Context) {

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
  private val _isSpeaking = MutableStateFlow(false)
  val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

  private var tts: TextToSpeech? = null
  private var isInitialized = false
  private var isInitAttempted = false
  private var pendingText: String? = null
  private var activeUtteranceId: String? = null
  private var fallbackStopJob: Job? = null

  private fun ensureInitialized() {
    if (isInitAttempted) return
    isInitAttempted = true
    runCatching {
      tts =
        TextToSpeech(context.applicationContext) { status ->
          if (status == TextToSpeech.SUCCESS) {
            isInitialized = true
            runCatching {
              val engine = tts
              if (engine != null) {
                val langResult = engine.setLanguage(Locale.getDefault())
                if (langResult == TextToSpeech.LANG_MISSING_DATA ||
                  langResult == TextToSpeech.LANG_NOT_SUPPORTED
                ) {
                  engine.setLanguage(Locale.US)
                }
                engine.setPitch(1.06f)
                engine.setSpeechRate(0.95f)
                engine.setOnUtteranceProgressListener(
                  object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                      if (utteranceId == activeUtteranceId) {
                        _isSpeaking.value = true
                      }
                    }

                    override fun onDone(utteranceId: String?) {
                      if (utteranceId == activeUtteranceId) {
                        clearSpeakingState()
                      }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                      if (utteranceId == activeUtteranceId) {
                        clearSpeakingState()
                      }
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                      if (utteranceId == activeUtteranceId) {
                        clearSpeakingState()
                      }
                    }

                    override fun onStop(utteranceId: String?, interrupted: Boolean) {
                      if (utteranceId == activeUtteranceId) {
                        clearSpeakingState()
                      }
                    }
                  },
                )
              }
            }
            val queued = pendingText
            pendingText = null
            if (!queued.isNullOrBlank()) {
              speakNow(queued)
            }
          } else {
            pendingText = null
            clearSpeakingState()
          }
        }
    }.onFailure {
      pendingText = null
      clearSpeakingState()
    }
  }

  fun speak(text: String) {
    if (text.isBlank()) return
    ensureInitialized()
    if (!isInitialized) {
      pendingText = text
      _isSpeaking.value = true
      scheduleSafetyTimeout()
      return
    }
    speakNow(text)
  }

  private fun speakNow(text: String) {
    val engine = tts
    if (engine == null) {
      clearSpeakingState()
      return
    }
    val utteranceId = UUID.randomUUID().toString()
    activeUtteranceId = utteranceId
    _isSpeaking.value = true
    scheduleSafetyTimeout()
    val result = runCatching {
      engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }.getOrDefault(TextToSpeech.ERROR)
    if (result == TextToSpeech.ERROR) {
      clearSpeakingState()
    }
  }

  fun stop() {
    pendingText = null
    activeUtteranceId = null
    runCatching { tts?.stop() }
    clearSpeakingState()
  }

  fun shutdown() {
    stop()
    runCatching { tts?.shutdown() }
    tts = null
    isInitialized = false
    scope.cancel()
  }

  private fun scheduleSafetyTimeout() {
    fallbackStopJob?.cancel()
    fallbackStopJob =
      scope.launch {
        delay(8000L)
        clearSpeakingState()
      }
  }

  private fun clearSpeakingState() {
    fallbackStopJob?.cancel()
    fallbackStopJob = null
    activeUtteranceId = null
    _isSpeaking.value = false
  }
}
