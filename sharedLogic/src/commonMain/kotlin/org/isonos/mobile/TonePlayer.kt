package org.isonos.mobile

interface TonePlayer {
    fun play(frequencyHz: Double)

    fun stop()

    fun release()
}