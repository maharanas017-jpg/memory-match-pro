package com.example

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object SoundManager {
    private var soundPool: SoundPool? = null
    
    private var flipId: Int = 0
    private var matchId: Int = 0
    private var mismatchId: Int = 0
    private var winId: Int = 0
    private var loseId: Int = 0
    private var clickId: Int = 0

    fun init(context: Context) {
        if (soundPool != null) return

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(5)
            .setAudioAttributes(audioAttributes)
            .build()

        CoroutineScope(Dispatchers.IO).launch {
            flipId = loadSound(context, "flip.wav", generateBeep(440.0, 100))
            clickId = loadSound(context, "click.wav", generateBeep(523.25, 80))
            matchId = loadSound(context, "match.wav", generateChime(listOf(523.25, 659.25, 783.99), 300))
            mismatchId = loadSound(context, "mismatch.wav", generateChime(listOf(200.0, 150.0), 300))
            winId = loadSound(context, "win.wav", generateChime(listOf(440.0, 554.37, 659.25, 880.0), 600))
            loseId = loadSound(context, "lose.wav", generateChime(listOf(300.0, 250.0, 200.0, 150.0), 600))
        }
    }

    private fun loadSound(context: Context, filename: String, data: ByteArray): Int {
        val file = File(context.cacheDir, filename)
        FileOutputStream(file).use { it.write(data) }
        return soundPool?.load(file.absolutePath, 1) ?: 0
    }

    fun release() {
        soundPool?.release()
        soundPool = null
    }

    fun playFlip() {
        soundPool?.play(flipId, 1f, 1f, 0, 0, 1f)
    }

    fun playMatch(scope: CoroutineScope) {
        soundPool?.play(matchId, 1f, 1f, 0, 0, 1f)
    }

    fun playMismatch(scope: CoroutineScope) {
        soundPool?.play(mismatchId, 1f, 1f, 0, 0, 1f)
    }

    fun playWin(scope: CoroutineScope) {
        soundPool?.play(winId, 1f, 1f, 0, 0, 1f)
    }

    fun playLose(scope: CoroutineScope) {
        soundPool?.play(loseId, 1f, 1f, 0, 0, 1f)
    }

    fun playClick() {
        soundPool?.play(clickId, 1f, 1f, 0, 0, 1f)
    }

    // --- Synthesizer ---
    
    private fun generateBeep(freq: Double, durationMs: Int): ByteArray {
        val sampleRate = 44100
        val numSamples = durationMs * sampleRate / 1000
        val dataSize = numSamples * 2
        val wavData = createWavHeader(dataSize)

        val attackSamples = (0.05 * sampleRate).toInt().coerceAtMost(numSamples / 4)
        val releaseSamples = (0.1 * sampleRate).toInt().coerceAtMost(numSamples / 4)

        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            val dVal = Math.sin(2 * Math.PI * freq * t)

            var envelope = 1.0
            if (i < attackSamples) {
                envelope = i.toDouble() / attackSamples
            } else if (i > numSamples - releaseSamples) {
                envelope = (numSamples - i).toDouble() / releaseSamples
            }

            val valShort = (dVal * envelope * 32767 * 0.5).toInt().toShort() // 0.5 volume
            wavData[44 + i * 2] = (valShort.toInt() and 0x00ff).toByte()
            wavData[44 + i * 2 + 1] = (valShort.toInt() and 0xff00 ushr 8).toByte()
        }
        return wavData
    }

    private fun generateChime(freqs: List<Double>, durationMs: Int): ByteArray {
        val sampleRate = 44100
        val numSamples = durationMs * sampleRate / 1000
        val dataSize = numSamples * 2
        val wavData = createWavHeader(dataSize)
        
        val stepSamples = numSamples / freqs.size
        
        for (i in 0 until numSamples) {
            val freqIndex = (i / stepSamples).coerceAtMost(freqs.size - 1)
            val freq = freqs[freqIndex]
            val t = (i % stepSamples).toDouble() / sampleRate
            val dVal = Math.sin(2 * Math.PI * freq * t)

            val attackSamples = (0.02 * sampleRate).toInt()
            val releaseSamples = (0.05 * sampleRate).toInt()
            
            val localI = i % stepSamples
            var envelope = 1.0
            if (localI < attackSamples) {
                envelope = localI.toDouble() / attackSamples
            } else if (localI > stepSamples - releaseSamples) {
                envelope = (stepSamples - localI).toDouble() / releaseSamples
            }

            val valShort = (dVal * envelope * 32767 * 0.5).toInt().toShort()
            wavData[44 + i * 2] = (valShort.toInt() and 0x00ff).toByte()
            wavData[44 + i * 2 + 1] = (valShort.toInt() and 0xff00 ushr 8).toByte()
        }
        return wavData
    }

    private fun createWavHeader(dataSize: Int): ByteArray {
        val fileSize = 36 + dataSize
        val header = ByteArray(44 + dataSize)
        val sampleRate = 44100
        val byteRate = sampleRate * 2

        header[0] = 'R'.toByte(); header[1] = 'I'.toByte(); header[2] = 'F'.toByte(); header[3] = 'F'.toByte()
        header[4] = (fileSize and 0xff).toByte()
        header[5] = (fileSize shr 8 and 0xff).toByte()
        header[6] = (fileSize shr 16 and 0xff).toByte()
        header[7] = (fileSize shr 24 and 0xff).toByte()
        header[8] = 'W'.toByte(); header[9] = 'A'.toByte(); header[10] = 'V'.toByte(); header[11] = 'E'.toByte()
        header[12] = 'f'.toByte(); header[13] = 'm'.toByte(); header[14] = 't'.toByte(); header[15] = ' '.toByte()
        header[16] = 16; header[17] = 0; header[18] = 0; header[19] = 0
        header[20] = 1; header[21] = 0
        header[22] = 1; header[23] = 0
        header[24] = (sampleRate and 0xff).toByte(); header[25] = (sampleRate shr 8 and 0xff).toByte()
        header[26] = (sampleRate shr 16 and 0xff).toByte(); header[27] = (sampleRate shr 24 and 0xff).toByte()
        header[28] = (byteRate and 0xff).toByte(); header[29] = (byteRate shr 8 and 0xff).toByte()
        header[30] = (byteRate shr 16 and 0xff).toByte(); header[31] = (byteRate shr 24 and 0xff).toByte()
        header[32] = 2; header[33] = 0
        header[34] = 16; header[35] = 0
        header[36] = 'd'.toByte(); header[37] = 'a'.toByte(); header[38] = 't'.toByte(); header[39] = 'a'.toByte()
        header[40] = (dataSize and 0xff).toByte()
        header[41] = (dataSize shr 8 and 0xff).toByte()
        header[42] = (dataSize shr 16 and 0xff).toByte()
        header[43] = (dataSize shr 24 and 0xff).toByte()

        return header
    }
}
