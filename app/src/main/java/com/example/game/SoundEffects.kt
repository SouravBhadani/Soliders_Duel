package com.example.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

enum class SoundCue {
  SELECT,
  MOVE,
  CAPTURE,
  WIN,
  LOSE,
  CLICK,
}

class SoundEffects {
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  fun play(cue: SoundCue, enabled: Boolean) {
    if (!enabled) return
    scope.launch {
      runCatching {
        val tones =
          when (cue) {
            SoundCue.SELECT -> listOf(Tone(520.0, 60, false))
            SoundCue.MOVE -> listOf(Tone(330.0, 90, false))
            SoundCue.CAPTURE -> listOf(Tone(165.0, 160, true))
            SoundCue.WIN -> listOf(Tone(523.0, 110, false), Tone(659.0, 110, false), Tone(784.0, 220, false))
            SoundCue.LOSE -> listOf(Tone(300.0, 140, false), Tone(220.0, 260, false))
            SoundCue.CLICK -> listOf(Tone(440.0, 40, false))
          }
        playSequence(tones)
      }
    }
  }

  private data class Tone(val freqHz: Double, val durationMs: Int, val sawtooth: Boolean)

  private fun playSequence(tones: List<Tone>) {
    val sampleRate = 22050
    val totalSamples = tones.sumOf { (sampleRate * it.durationMs) / 1000 }
    if (totalSamples <= 0) return

    val buffer = ShortArray(totalSamples)
    var offset = 0
    for (tone in tones) {
      val count = (sampleRate * tone.durationMs) / 1000
      for (i in 0 until count) {
        val progress = i.toDouble() / count
        val envelope = (1.0 - progress) * (1.0 - progress)
        val phase = (i.toDouble() * tone.freqHz / sampleRate) % 1.0
        val wave =
          if (tone.sawtooth) {
            2.0 * phase - 1.0
          } else {
            sin(2.0 * PI * phase)
          }
        buffer[offset + i] = (wave * envelope * 0.22 * Short.MAX_VALUE).toInt().toShort()
      }
      offset += count
    }

    val track =
      AudioTrack.Builder()
        .setAudioAttributes(
          AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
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
        .setBufferSizeInBytes(buffer.size * 2)
        .setTransferMode(AudioTrack.MODE_STATIC)
        .build()

    try {
      track.write(buffer, 0, buffer.size)
      track.play()
      Thread.sleep(tones.sumOf { it.durationMs.toLong() } + 40L)
    } finally {
      runCatching { track.stop() }
      track.release()
    }
  }
}
