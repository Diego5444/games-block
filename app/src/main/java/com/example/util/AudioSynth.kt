package com.example.util

import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

/**
 * Pure Kotlin 44.1kHz 16-bit PCM WAV synthesizer producing warm, musical
 * carved-wood & crystal-gem game sound effects (zero harsh ToneGenerator beeps).
 */
object AudioSynth {

    private const val SAMPLE_RATE = 44100

    fun writePickupWav(file: File) {
        val duration = 0.085
        val count = (SAMPLE_RATE * duration).toInt()
        val samples = DoubleArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = smoothEnvelope(t, attack = 0.003, decay = 0.042, duration = duration)
            // Gentle upward woody pluck
            val freq = 420.0 + (t / duration) * 260.0
            val body = sin(2.0 * PI * freq * t)
            val overtone = 0.25 * sin(2.0 * PI * (freq * 2.0) * t) * exp(-t * 48.0)
            samples[i] = (body + overtone) * env * 0.42
        }
        writeWavFile(file, samples)
    }

    /**
     * Satisfying warm wooden "thock/clack" + tiny gem harmonic ping for placing blocks.
     */
    fun writePlaceWav(file: File) {
        val duration = 0.14
        val count = (SAMPLE_RATE * duration).toInt()
        val samples = DoubleArray(count)
        val rng = Random(42)
        var phaseLow = 0.0
        var lastNoise = 0.0

        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE

            // 1. Hollow carved-wood body drop (220 Hz -> 92 Hz)
            val bodyFreq = 92.0 + 135.0 * exp(-t * 36.0)
            phaseLow += 2.0 * PI * bodyFreq / SAMPLE_RATE
            val woodBody = sin(phaseLow) * exp(-t * 28.0) * 0.72

            // 2. Soft low-pass filtered tap transient (first 12ms)
            val rawNoise = (rng.nextDouble() * 2.0 - 1.0)
            lastNoise = lastNoise * 0.62 + rawNoise * 0.38
            val click = lastNoise * exp(-t * 240.0) * 0.45

            // 3. Delicate crystalline marimba chime overtone
            val chimeEnv = smoothEnvelope(t, attack = 0.002, decay = 0.065, duration = duration)
            val chime = (
                0.26 * sin(2.0 * PI * 523.25 * t) +
                0.14 * sin(2.0 * PI * 1046.5 * t) * exp(-t * 40.0)
            ) * chimeEnv

            samples[i] = softLimit((woodBody + click + chime) * 0.78)
        }
        writeWavFile(file, samples)
    }

    /**
     * Sparkling ascending pentatonic gem arpeggio for clearing a line.
     */
    fun writeLineClearWav(file: File) {
        val duration = 0.56
        val count = (SAMPLE_RATE * duration).toInt()
        val samples = DoubleArray(count)
        // C5, E5, G5, C6
        val notes = listOf(
            Note(523.25, 0.00, 0.34, 0.34),
            Note(659.25, 0.055, 0.34, 0.36),
            Note(783.99, 0.11, 0.36, 0.38),
            Note(1046.50, 0.165, 0.39, 0.42)
        )
        addBellNotes(samples, notes, duration, shimmerAmount = 0.22)
        // Gentle airy swoosh tail
        val rng = Random(101)
        var filtered = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val n = rng.nextDouble() * 2.0 - 1.0
            filtered = filtered * 0.85 + n * 0.15
            val whooshEnv = sin(PI * (t / duration).coerceIn(0.0, 1.0)) * exp(-t * 4.5)
            samples[i] = softLimit(samples[i] + filtered * whooshEnv * 0.12)
        }
        writeWavFile(file, samples)
    }

    /**
     * Celebratory harmonic crystal burst for combo streaks (pitch-scaled dynamically by SoundPool).
     */
    fun writeComboWav(file: File) {
        val duration = 0.68
        val count = (SAMPLE_RATE * duration).toInt()
        val samples = DoubleArray(count)
        // Bright major-9th gem sparkle chord
        val notes = listOf(
            Note(261.63, 0.00, 0.35, 0.22),  // warm bass bloom C4
            Note(523.25, 0.00, 0.45, 0.28),  // C5
            Note(659.25, 0.045, 0.45, 0.30), // E5
            Note(783.99, 0.09, 0.48, 0.32),  // G5
            Note(987.77, 0.135, 0.46, 0.26), // B5
            Note(1174.66, 0.18, 0.48, 0.28), // D6
            Note(1567.98, 0.22, 0.44, 0.22)  // G6 twinkle
        )
        addBellNotes(samples, notes, duration, shimmerAmount = 0.28)
        for (i in 0 until count) {
            samples[i] = softLimit(samples[i] * 0.86)
        }
        writeWavFile(file, samples)
    }

    /**
     * Joyful triumphant golden fanfare for completing an Adventure level.
     */
    fun writeLevelWinWav(file: File) {
        val duration = 0.98
        val count = (SAMPLE_RATE * duration).toInt()
        val samples = DoubleArray(count)
        val notes = listOf(
            Note(523.25, 0.00, 0.24, 0.30), // C5
            Note(659.25, 0.10, 0.24, 0.32), // E5
            Note(783.99, 0.20, 0.26, 0.34), // G5
            Note(1046.50, 0.32, 0.60, 0.38), // C6
            Note(783.99, 0.32, 0.56, 0.20), // G5 harmony
            Note(1318.51, 0.42, 0.54, 0.28), // E6
            Note(1567.98, 0.50, 0.48, 0.24)  // G6 sparkle
        )
        addBellNotes(samples, notes, duration, shimmerAmount = 0.26)
        for (i in 0 until count) {
            samples[i] = softLimit(samples[i] * 0.85)
        }
        writeWavFile(file, samples)
    }

    /**
     * Soft, warm descending wooden marimba cadence for Game Over.
     */
    fun writeGameOverWav(file: File) {
        val duration = 0.72
        val count = (SAMPLE_RATE * duration).toInt()
        val samples = DoubleArray(count)
        val notes = listOf(
            Note(440.00, 0.00, 0.28, 0.32), // A4
            Note(349.23, 0.15, 0.28, 0.30), // F4
            Note(293.66, 0.30, 0.32, 0.30), // D4
            Note(261.63, 0.44, 0.28, 0.26)  // C4
        )
        addBellNotes(samples, notes, duration, shimmerAmount = 0.06)
        for (i in 0 until count) {
            samples[i] = softLimit(samples[i] * 0.78)
        }
        writeWavFile(file, samples)
    }

    /** Crisp metallic-stone impact for the Magic Hammer power-up. */
    fun writeHammerWav(file: File) {
        val duration = 0.28
        val count = (SAMPLE_RATE * duration).toInt()
        val samples = DoubleArray(count)
        val rng = Random(77)
        var phase = 0.0
        var lastNoise = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val freq = 95.0 + 340.0 * exp(-t * 28.0)
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val thump = sin(phase) * exp(-t * 18.0) * 0.78
            val n = rng.nextDouble() * 2.0 - 1.0
            lastNoise = lastNoise * 0.45 + n * 0.55
            val crunch = lastNoise * exp(-t * 60.0) * 0.60
            val ring = sin(2.0 * PI * 880.0 * t) * exp(-t * 20.0) * 0.22
            samples[i] = softLimit((thump + crunch + ring) * 0.85)
        }
        writeWavFile(file, samples)
    }

    /** Deep resonant magical boom + sparkle tail for the 3x3 Arcane Bomb power-up. */
    fun writeBombWav(file: File) {
        val duration = 0.58
        val count = (SAMPLE_RATE * duration).toInt()
        val samples = DoubleArray(count)
        val rng = Random(99)
        var phase = 0.0
        var lp = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val freq = 48.0 + 180.0 * exp(-t * 14.0)
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val boom = sin(phase) * exp(-t * 6.8) * 0.88
            val n = rng.nextDouble() * 2.0 - 1.0
            lp = lp * 0.78 + n * 0.22
            val rumble = lp * exp(-t * 5.2) * 0.75
            val crack = n * exp(-t * 50.0) * 0.40
            val shimmer = sin(2.0 * PI * 1174.66 * t) * exp(-t * 9.0) * 0.14
            samples[i] = softLimit((boom + rumble + crack + shimmer) * 0.88)
        }
        writeWavFile(file, samples)
    }

    /** Sweeping crystalline energy beam for the Row Ray power-up. */
    fun writeRowRayWav(file: File) {
        val duration = 0.44
        val count = (SAMPLE_RATE * duration).toInt()
        val samples = DoubleArray(count)
        var phase1 = 0.0
        var phase2 = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val p = t / duration
            val env = sin(PI * p.coerceIn(0.0, 1.0)) * exp(-t * 2.2)
            val f1 = 360.0 + 1120.0 * p
            val f2 = f1 * 1.5
            phase1 += 2.0 * PI * f1 / SAMPLE_RATE
            phase2 += 2.0 * PI * f2 / SAMPLE_RATE
            val beam = sin(phase1) * 0.62 + sin(phase2) * 0.34
            val sparkle = sin(2.0 * PI * 1760.0 * t) * exp(-t * 10.0) * 0.18
            samples[i] = softLimit((beam + sparkle) * env * 0.72)
        }
        writeWavFile(file, samples)
    }

    /** Bright double chime for collecting a golden coin. */
    fun writeCoinWav(file: File) {
        val duration = 0.34
        val count = (SAMPLE_RATE * duration).toInt()
        val samples = DoubleArray(count)
        val notes = listOf(
            Note(987.77, 0.00, 0.14, 0.34),  // B5
            Note(1318.51, 0.065, 0.27, 0.40) // E6
        )
        addBellNotes(samples, notes, duration, shimmerAmount = 0.32)
        for (i in 0 until count) {
            samples[i] = softLimit(samples[i] * 0.82)
        }
        writeWavFile(file, samples)
    }

    /** Playful quick upward whoosh-click for rotating a piece 90°. */
    fun writeRotateWav(file: File) {
        val duration = 0.11
        val count = (SAMPLE_RATE * duration).toInt()
        val samples = DoubleArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = smoothEnvelope(t, attack = 0.004, decay = 0.048, duration = duration)
            val freq = 340.0 + (t / duration) * 440.0
            phase += 2.0 * PI * freq / SAMPLE_RATE
            samples[i] = softLimit((sin(phase) + 0.25 * sin(phase * 2.0)) * env * 0.48)
        }
        writeWavFile(file, samples)
    }

    /** Crisp glassy crack sound when breaking double-layer ice. */
    fun writeIceCrackWav(file: File) {
        val duration = 0.22
        val count = (SAMPLE_RATE * duration).toInt()
        val samples = DoubleArray(count)
        val rng = Random(123)
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val n = rng.nextDouble() * 2.0 - 1.0
            val crack = n * exp(-t * 48.0) * 0.55
            val ping1 = sin(2.0 * PI * 2180.0 * t) * exp(-t * 28.0) * 0.28
            val ping2 = sin(2.0 * PI * 2840.0 * t) * exp(-t * 36.0) * 0.18
            samples[i] = softLimit((crack + ping1 + ping2) * 0.78)
        }
        writeWavFile(file, samples)
    }

    /** Soft wooden UI button pop. */
    fun writeTapWav(file: File) {
        val duration = 0.055
        val count = (SAMPLE_RATE * duration).toInt()
        val samples = DoubleArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = smoothEnvelope(t, attack = 0.002, decay = 0.025, duration = duration)
            val freq = 580.0 - (t / duration) * 180.0
            samples[i] = sin(2.0 * PI * freq * t) * env * 0.34
        }
        writeWavFile(file, samples)
    }

    private data class Note(
        val freq: Double,
        val startSec: Double,
        val lengthSec: Double,
        val amplitude: Double
    )

    private fun addBellNotes(
        buffer: DoubleArray,
        notes: List<Note>,
        totalDuration: Double,
        shimmerAmount: Double
    ) {
        val totalSamples = buffer.size
        for (note in notes) {
            val startIdx = (note.startSec * SAMPLE_RATE).toInt()
            val lenSamples = (note.lengthSec * SAMPLE_RATE).toInt()
            for (j in 0 until lenSamples) {
                val idx = startIdx + j
                if (idx >= totalSamples) break
                val t = j.toDouble() / SAMPLE_RATE
                val env = smoothEnvelope(t, attack = 0.006, decay = note.lengthSec * 0.34, duration = note.lengthSec)
                val fundamental = sin(2.0 * PI * note.freq * t)
                val secondHarm = 0.28 * sin(2.0 * PI * (note.freq * 2.0) * t) * exp(-t * 9.0)
                val thirdHarm = shimmerAmount * sin(2.0 * PI * (note.freq * 3.0) * t) * exp(-t * 14.0)
                buffer[idx] += (fundamental + secondHarm + thirdHarm) * env * note.amplitude
            }
        }
        // Subtle fade-out over last 15ms to guarantee zero end-click
        val fadeSamples = (0.015 * SAMPLE_RATE).toInt().coerceAtMost(totalSamples)
        for (k in 0 until fadeSamples) {
            val pos = totalSamples - 1 - k
            buffer[pos] *= (k.toDouble() / fadeSamples)
        }
    }

    private fun smoothEnvelope(t: Double, attack: Double, decay: Double, duration: Double): Double {
        if (t < 0.0 || t > duration) return 0.0
        val att = if (attack > 0.0) (t / attack).coerceIn(0.0, 1.0) else 1.0
        val dec = exp(-t / decay.coerceAtLeast(0.001))
        val tailFade = ((duration - t) / 0.015).coerceIn(0.0, 1.0)
        return att * dec * tailFade
    }

    private fun softLimit(x: Double): Double = tanh(x * 1.15)

    private fun writeWavFile(file: File, samples: DoubleArray) {
        val dataSize = samples.size * 2
        val byteRate = SAMPLE_RATE * 2
        val out = ByteArrayOutputStream(44 + dataSize)

        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(36 + dataSize)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16) // PCM chunk size
            putShort(1) // PCM format
            putShort(1) // Mono
            putInt(SAMPLE_RATE)
            putInt(byteRate)
            putShort(2) // Block align
            putShort(16) // Bits per sample
            put("data".toByteArray(Charsets.US_ASCII))
            putInt(dataSize)
        }
        out.write(header.array())

        val pcm = ByteBuffer.allocate(dataSize).order(ByteOrder.LITTLE_ENDIAN)
        for (s in samples) {
            val clamped = s.coerceIn(-1.0, 1.0)
            pcm.putShort((clamped * 32767.0).toInt().toShort())
        }
        out.write(pcm.array())

        FileOutputStream(file).use { fos ->
            fos.write(out.toByteArray())
        }
    }
}
