package com.example.data

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.model.MonkeyReaction
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Lightweight, 100% offline synthesized marimba/chime sound generator using AudioTrack.
 * Requires no audio files and no permissions.
 */
class MonkeySoundPlayer {
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

  fun playReactionSound(reaction: MonkeyReaction) {
    val notes =
      when (reaction) {
        MonkeyReaction.TICKLE_GIGGLE -> listOf(523.25, 659.25, 783.99, 1046.50)
        MonkeyReaction.BANANA_TOSS -> listOf(440.0, 554.37, 659.25)
        MonkeyReaction.BARREL_FLIP -> listOf(392.0, 523.25, 659.25, 783.99)
        MonkeyReaction.CHEEKY_WAVE -> listOf(587.33, 739.99)
        MonkeyReaction.SURPRISE_BOOP -> listOf(659.25, 880.0)
        MonkeyReaction.STAIR_SLIP -> listOf(329.63, 392.0, 466.16, 554.37, 440.0, 329.63, 246.94)
        MonkeyReaction.NONE -> return
      }
    playNotes(notes, noteDurationMs = 75)
  }

  fun playScenarioSwitchChime(hour12: Int) {
    val baseFreq = 392.0 + (hour12 * 22.0)
    playNotes(listOf(baseFreq, baseFreq * 1.25), noteDurationMs = 65)
  }

  private fun playNotes(frequencies: List<Double>, noteDurationMs: Int) {
    scope.launch {
      runCatching {
        val sampleRate = 22050
        val samplesPerNote = (sampleRate * noteDurationMs) / 1000
        val totalSamples = samplesPerNote * frequencies.size
        val pcm = ShortArray(totalSamples)

        frequencies.forEachIndexed { idx, freq ->
          val offset = idx * samplesPerNote
          for (i in 0 until samplesPerNote) {
            val t = i.toDouble() / sampleRate
            val envelope = exp(-t * 14.0) * (1.0 - exp(-t * 180.0))
            val wave = sin(2.0 * PI * freq * t) + 0.25 * sin(4.0 * PI * freq * t)
            pcm[offset + i] = (wave * envelope * 0.22 * Short.MAX_VALUE).toInt().toShort()
          }
        }

        val bufferBytes = pcm.size * 2
        val track =
          AudioTrack.Builder()
            .setAudioAttributes(
              AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            )
            .setAudioFormat(
              AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(sampleRate)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()
            )
            .setBufferSizeInBytes(bufferBytes)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        track.write(pcm, 0, pcm.size)
        track.play()
        kotlinx.coroutines.delay((noteDurationMs * frequencies.size + 60).toLong())
        track.stop()
        track.release()
      }
    }
  }
}
