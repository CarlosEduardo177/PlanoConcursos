package br.com.planoconcursos

import android.media.*
import android.os.Handler
import android.os.Looper
import kotlin.math.PI
import kotlin.math.sin

object Sounds {
    var volume = 0.7f
    fun click() = tone(600.0, 40)
    fun start() = tone(880.0, 150)
    fun finish() = tone(1320.0, 220)

    private fun tone(freq: Double, ms: Int) {
        if (volume <= 0f) return
        runCatching { // falha de áudio nunca derruba o app
            val rate = 22050
            val n = rate * ms / 1000
            val data = ShortArray(n) { i ->
                (sin(2 * PI * freq * i / rate) * 12000 * (1 - i.toDouble() / n)).toInt().toShort()
            }
            val track = AudioTrack.Builder()
                .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).build())
                .setAudioFormat(
                    AudioFormat.Builder().setSampleRate(rate)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build()
                )
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(n * 2)
                .build()
            track.write(data, 0, n)
            track.setVolume(volume)
            track.play()
            Handler(Looper.getMainLooper()).postDelayed({ track.release() }, ms + 100L)
        }
    }
}
