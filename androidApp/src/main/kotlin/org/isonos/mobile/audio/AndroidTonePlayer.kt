package org.isonos.mobile.audio

import android.media.AudioAttributes
import kotlin.math.PI
import android.media.AudioFormat
import android.media.AudioTrack
import androidx.compose.runtime.structuralEqualityPolicy
import org.isonos.mobile.TonePlayer
import kotlin.math.sin

class AndroidTonePlayer : TonePlayer {

    private companion object {
        const val SAMPLE_RATE_HZ = 48_000
        const val BUFFER_FRAMES = 1_024
        const val BYTES_PER_SAMPLE = 2

        const val MIN_FREQ_HZ = 20.0
        const val MAX_FREQ_HZ = 20_000.0

        const val AMPLITUDE = 0.15
        const val FADE_IN_FRAMES = 240   //5ms at 48kHz
        const val TWO_PI = 2.0 * PI
    }

    private class PlaybackSession(
        val audioTrack: AudioTrack,
    ) {
        @Volatile
        var stopRequested: Boolean = false

        var thread: Thread? = null
    }

    @Volatile
    private var currentSession: PlaybackSession? = null

    @Synchronized
    override fun play(frequencyHz: Double) {
        require(frequencyHz.isFinite() && frequencyHz in MIN_FREQ_HZ..MAX_FREQ_HZ) {"Frequency must be between $MIN_FREQ_HZ and $MAX_FREQ_HZ!"}

        stop()

        val minimumBufferSize = AudioTrack.getMinBufferSize(
            SAMPLE_RATE_HZ,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        )

        check(minimumBufferSize > 0) {"Android could not determine a suitable audio buffer size!"}

        val bufferSizeBytes = maxOf(
            minimumBufferSize,
            BUFFER_FRAMES * BYTES_PER_SAMPLE * 2,
        )

        val audioTrack = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(SAMPLE_RATE_HZ)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(bufferSizeBytes)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        if(audioTrack.state != AudioTrack.STATE_INITIALIZED) {
            audioTrack.release()
            error("Android failed to initialize the audio player!")
        }

        val session = PlaybackSession(audioTrack)
        currentSession = session

        try {
            audioTrack.play()

            val playbackThread = Thread(
                {streamSineWave(session, frequencyHz)},
                "Isonos-Sine-Wave",
            ).apply {
                isDaemon = true
            }

            session.thread = playbackThread
            playbackThread.start()
        } catch (exception: RuntimeException) {
            currentSession = null
            session.stopRequested = true

            try {
                audioTrack.stop()
            } catch(_: IllegalStateException) {
                //Track may not have started
            }

            audioTrack.release()
            throw exception
        }
    }

    @Synchronized
    override fun stop() {
        val session = currentSession ?: return
        currentSession = null
        session.stopRequested = true


        try {
            if(session.audioTrack.playState == AudioTrack.PLAYSTATE_PLAYING) {
                session.audioTrack.stop()
            }
        } catch (_: IllegalStateException) {
            //Track may have already stopped
        }

        session.thread?.interrupt()
    }

    @Synchronized
    override fun release() {
        stop()
    }

    private fun streamSineWave(
        session: PlaybackSession,
        frequencyHz: Double,
    ) {
        val audioTrack = session.audioTrack
        val samples = ShortArray(BUFFER_FRAMES)
        val phaseIncrement = 2.0 * PI * frequencyHz / SAMPLE_RATE_HZ

        var phase = 0.0
        var framesGenerated = 0

        try {
            while(!session.stopRequested) {
                for(index in samples.indices) {
                    if(session.stopRequested) {
                        samples[index] = 0
                        continue
                    }

                    val gain = if(framesGenerated < FADE_IN_FRAMES) {
                        (framesGenerated + 1).toDouble() / FADE_IN_FRAMES
                    } else {
                        1.0
                    }

                    val sampleValue = sin(phase) * AMPLITUDE * gain

                    samples[index] = (sampleValue * Short.MAX_VALUE).toInt().toShort()

                    phase += phaseIncrement
                    if(phase >= TWO_PI) {
                        phase -= TWO_PI
                    }

                    framesGenerated++
                }

                val writtenFrames = audioTrack.write(
                    samples,
                    0,
                    samples.size,
                    AudioTrack.WRITE_BLOCKING
                )

                if(writtenFrames <= 0) {
                    break
                }
            }
        } catch(_: IllegalStateException) {
            //Track can stop while worker is writing
        } finally {
            try {
                if(audioTrack.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    audioTrack.stop()
                }
            } catch (_: IllegalStateException) {
                //Track may have already stopped
            }

            audioTrack.release()
        }
    }
}