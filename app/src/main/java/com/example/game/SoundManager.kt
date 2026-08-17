package com.example.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Random
import kotlin.math.sin

class SoundManager {
    var isMuted: Boolean = false
        set(value) {
            field = value
            try {
                val vol = if (value) 0f else 1f
                musicTrack?.setVolume(vol)
                jumpTracks.forEach { it?.setVolume(vol) }
                bonkTracks.forEach { it?.setVolume(vol) }
                diveTracks.forEach { it?.setVolume(vol) }
                bumperTracks.forEach { it?.setVolume(vol) }
                slapTracks.forEach { it?.setVolume(vol) }
                checkpointTrack?.setVolume(vol)
                qualifiedTrack?.setVolume(vol)
                victoryTrack?.setVolume(vol)
                eliminatedTrack?.setVolume(vol)
                beepTrack?.setVolume(vol)
                goTrack?.setVolume(vol)
            } catch (_: Exception) {}
        }

    private val scope = CoroutineScope(Dispatchers.Default)
    private val random = Random()
    private var musicTrack: AudioTrack? = null
    var isMusicPlaying: Boolean = false
        private set

    // SFX Static Track Pools
    private val jumpTracks = arrayOfNulls<AudioTrack>(3)
    private var jumpIndex = 0

    private val bonkTracks = arrayOfNulls<AudioTrack>(3)
    private var bonkIndex = 0

    private val diveTracks = arrayOfNulls<AudioTrack>(3)
    private var diveIndex = 0

    private val bumperTracks = arrayOfNulls<AudioTrack>(3)
    private var bumperIndex = 0

    private val slapTracks = arrayOfNulls<AudioTrack>(3)
    private var slapIndex = 0

    private var checkpointTrack: AudioTrack? = null
    private var qualifiedTrack: AudioTrack? = null
    private var victoryTrack: AudioTrack? = null
    private var eliminatedTrack: AudioTrack? = null
    private var beepTrack: AudioTrack? = null
    private var goTrack: AudioTrack? = null

    init {
        scope.launch {
            initSfxTracks()
        }
    }

    private fun initSfxTracks() {
        try {
            val sampleRate = 22050

            // 1. Jump boing
            val jumpBuf = generateJumpBuffer(sampleRate)
            for (i in jumpTracks.indices) {
                jumpTracks[i] = createStaticTrack(jumpBuf, sampleRate)
            }

            // 2. Bonk hit
            val bonkBuf = generateBonkBuffer(sampleRate)
            for (i in bonkTracks.indices) {
                bonkTracks[i] = createStaticTrack(bonkBuf, sampleRate)
            }

            // 3. Dive whoosh
            val diveBuf = generateDiveBuffer(sampleRate)
            for (i in diveTracks.indices) {
                diveTracks[i] = createStaticTrack(diveBuf, sampleRate)
            }

            // 4. Bumper spring boing
            val bumperBuf = generateBumperBuffer(sampleRate)
            for (i in bumperTracks.indices) {
                bumperTracks[i] = createStaticTrack(bumperBuf, sampleRate)
            }

            // 5. Slap sound
            val slapBuf = generateSlapBuffer(sampleRate)
            for (i in slapTracks.indices) {
                slapTracks[i] = createStaticTrack(slapBuf, sampleRate)
            }

            // 6. Checkpoint Ding
            checkpointTrack = createStaticTrack(generateCheckpointBuffer(sampleRate), sampleRate)

            // 7. Qualified Fanfare
            qualifiedTrack = createStaticTrack(generateQualifiedBuffer(sampleRate), sampleRate)

            // 8. Crown Victory Royale Fanfare
            victoryTrack = createStaticTrack(generateVictoryBuffer(sampleRate), sampleRate)

            // 9. Eliminated Sad Horn
            eliminatedTrack = createStaticTrack(generateEliminatedBuffer(sampleRate), sampleRate)

            // 10. Countdown Beep & Go
            beepTrack = createStaticTrack(generateBeepBuffer(sampleRate, 440.0), sampleRate)
            goTrack = createStaticTrack(generateBeepBuffer(sampleRate, 880.0, 0.3), sampleRate)

        } catch (_: Exception) {}
    }

    private fun createStaticTrack(buffer: ShortArray, sampleRate: Int): AudioTrack? {
        return try {
            val track = AudioTrack.Builder()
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

            if (track.state == AudioTrack.STATE_INITIALIZED) {
                track.write(buffer, 0, buffer.size)
                if (isMuted) {
                    track.setVolume(0f)
                }
                track
            } else {
                track.release()
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun playStaticTrack(track: AudioTrack?) {
        if (isMuted) return
        try {
            track?.let {
                if (it.state == AudioTrack.STATE_INITIALIZED) {
                    it.pause()
                    it.playbackHeadPosition = 0
                    it.setVolume(1f)
                    it.play()
                }
            }
        } catch (_: Exception) {}
    }

    fun playJumpSound() {
        if (isMuted) return
        val track = jumpTracks[jumpIndex % jumpTracks.size]
        jumpIndex = (jumpIndex + 1) % jumpTracks.size
        playStaticTrack(track)
    }

    fun playDiveSound() {
        if (isMuted) return
        val track = diveTracks[diveIndex % diveTracks.size]
        diveIndex = (diveIndex + 1) % diveTracks.size
        playStaticTrack(track)
    }

    fun playBonkSound() {
        if (isMuted) return
        val track = bonkTracks[bonkIndex % bonkTracks.size]
        bonkIndex = (bonkIndex + 1) % bonkTracks.size
        playStaticTrack(track)
    }

    fun playBumperSound() {
        if (isMuted) return
        val track = bumperTracks[bumperIndex % bumperTracks.size]
        bumperIndex = (bumperIndex + 1) % bumperTracks.size
        playStaticTrack(track)
    }

    fun playSlapSound() {
        if (isMuted) return
        val track = slapTracks[slapIndex % slapTracks.size]
        slapIndex = (slapIndex + 1) % slapTracks.size
        playStaticTrack(track)
    }

    fun playCheckpointSound() {
        playStaticTrack(checkpointTrack)
    }

    fun playQualifiedSound() {
        playStaticTrack(qualifiedTrack)
    }

    fun playVictorySound() {
        playStaticTrack(victoryTrack)
    }

    fun playEliminatedSound() {
        playStaticTrack(eliminatedTrack)
    }

    fun playCountdownBeep(isGo: Boolean = false) {
        if (isGo) {
            playStaticTrack(goTrack)
        } else {
            playStaticTrack(beepTrack)
        }
    }

    fun startBackgroundMusic() {
        if (isMusicPlaying) return
        isMusicPlaying = true
        scope.launch {
            try {
                try {
                    musicTrack?.stop()
                    musicTrack?.release()
                } catch (_: Exception) {}
                musicTrack = null

                val sampleRate = 22050
                val bpm = 145.0
                val secondsPerBeat = 60.0 / bpm
                val secondsPerStep = secondsPerBeat / 4.0 // 16th note
                val stepSamples = (sampleRate * secondsPerStep).toInt()

                // Stumble Guys style upbeat carnival melody (64 steps)
                val totalSteps = 64
                val totalSamples = totalSteps * stepSamples
                val buffer = ShortArray(totalSamples)

                val C4 = 261.63; val D4 = 293.66; val E4 = 329.63; val F4 = 349.23; val G4 = 392.00; val A4 = 440.00; val B4 = 493.88
                val C5 = 523.25; val D5 = 587.33; val E5 = 659.25; val G5 = 783.99

                val melody = doubleArrayOf(
                    // Phrase 1: Stumble jumpy party theme (C major)
                    C5, 0.0, E5, 0.0, G5, E5, C5, 0.0,
                    D5, 0.0, F4, 0.0, A4, G4, F4, D4,
                    E5, 0.0, G5, 0.0, C5, D5, E5, 0.0,
                    D5, E5, D5, C5, B4, A4, G4, 0.0,
                    // Phrase 2: Climax run
                    C5, C5, E5, E5, G5, 0.0, E5, 0.0,
                    A4, 0.0, C5, 0.0, F4, 0.0, A4, 0.0,
                    G4, 0.0, B4, 0.0, D5, 0.0, F4, 0.0,
                    E5, 0.0, D5, 0.0, C5, 0.0, 0.0, 0.0
                )

                val bassNotes = doubleArrayOf(
                    130.81, 130.81, 146.83, 146.83, 164.81, 164.81, 196.00, 196.00,
                    130.81, 130.81, 174.61, 174.61, 196.00, 196.00, 130.81, 130.81
                )

                var phaseLead = 0.0
                var phaseBass = 0.0
                var phaseKick = 0.0

                for (i in 0 until totalSamples) {
                    val s = i / stepSamples
                    val stepOffset = i % stepSamples
                    val melodyIdx = s % melody.size
                    val fLead = melody[melodyIdx]

                    // Upbeat lead
                    val leadSample = if (fLead > 0.0) {
                        val tStep = stepOffset.toDouble() / stepSamples
                        phaseLead += 2.0 * Math.PI * fLead / sampleRate
                        val wave = if (sin(phaseLead) > 0.0) 0.5 else -0.5
                        val env = Math.exp(-4.5 * tStep)
                        wave * env * 0.16
                    } else 0.0

                    // Bouncy bass
                    val bassIdx = (s / 4) % bassNotes.size
                    val fBass = bassNotes[bassIdx]
                    val playBass = (s % 2 == 0)
                    val bassSample = if (playBass) {
                        val tBass = (i % (stepSamples * 2)).toDouble() / (stepSamples * 2)
                        phaseBass += 2.0 * Math.PI * fBass / sampleRate
                        val wave = sin(phaseBass) + 0.3 * sin(phaseBass * 2.0)
                        wave * Math.exp(-3.0 * tBass) * 0.22
                    } else 0.0

                    // Drums (Kick & Snare)
                    val stepInBar = s % 16
                    val kickPlay = stepInBar == 0 || stepInBar == 4 || stepInBar == 8 || stepInBar == 12
                    val kickSample = if (kickPlay && stepOffset < (stepSamples * 0.8)) {
                        val tK = stepOffset.toDouble() / (sampleRate * 0.1)
                        if (tK < 1.0) {
                            phaseKick += 2.0 * Math.PI * (50.0 + 100.0 * (1.0 - tK)) / sampleRate
                            sin(phaseKick) * Math.exp(-5.0 * tK) * 0.35
                        } else 0.0
                    } else 0.0

                    val snarePlay = stepInBar == 4 || stepInBar == 12
                    val snareSample = if (snarePlay && stepOffset < stepSamples) {
                        val tS = stepOffset.toDouble() / stepSamples
                        val noise = (random.nextDouble() * 2.0 - 1.0)
                        noise * Math.exp(-6.0 * tS) * 0.2
                    } else 0.0

                    val mixed = (leadSample + bassSample + kickSample + snareSample).coerceIn(-1.0, 1.0)
                    buffer[i] = (mixed * Short.MAX_VALUE * 0.35).toInt().toShort()
                }

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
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

                if (track.state == AudioTrack.STATE_INITIALIZED) {
                    track.write(buffer, 0, buffer.size)
                    track.setLoopPoints(0, buffer.size, -1)
                    if (isMuted) track.setVolume(0f) else track.setVolume(1f)

                    if (isMusicPlaying) {
                        musicTrack = track
                        track.play()
                    } else {
                        track.release()
                    }
                }
            } catch (e: Exception) {
                isMusicPlaying = false
            }
        }
    }

    fun stopBackgroundMusic() {
        isMusicPlaying = false
        try {
            musicTrack?.stop()
            musicTrack?.release()
        } catch (_: Exception) {}
        musicTrack = null
    }

    fun release() {
        stopBackgroundMusic()
        jumpTracks.forEach { try { it?.release() } catch (_: Exception) {} }
        bonkTracks.forEach { try { it?.release() } catch (_: Exception) {} }
        diveTracks.forEach { try { it?.release() } catch (_: Exception) {} }
        bumperTracks.forEach { try { it?.release() } catch (_: Exception) {} }
        slapTracks.forEach { try { it?.release() } catch (_: Exception) {} }
        try { checkpointTrack?.release() } catch (_: Exception) {}
        try { qualifiedTrack?.release() } catch (_: Exception) {}
        try { victoryTrack?.release() } catch (_: Exception) {}
        try { eliminatedTrack?.release() } catch (_: Exception) {}
        try { beepTrack?.release() } catch (_: Exception) {}
        try { goTrack?.release() } catch (_: Exception) {}
    }

    // SFX Buffer Synthesizers
    private fun generateJumpBuffer(sampleRate: Int): ShortArray {
        val duration = 0.18
        val n = (duration * sampleRate).toInt()
        val buf = ShortArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / n
            val freq = 220.0 + 440.0 * Math.sqrt(t)
            val v = sin(2.0 * Math.PI * freq * (i.toDouble() / sampleRate))
            buf[i] = (v * (1.0 - t) * Short.MAX_VALUE * 0.45).toInt().toShort()
        }
        return buf
    }

    private fun generateDiveBuffer(sampleRate: Int): ShortArray {
        val duration = 0.22
        val n = (duration * sampleRate).toInt()
        val buf = ShortArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / n
            val noise = random.nextDouble() * 2.0 - 1.0
            val tone = sin(2.0 * Math.PI * (600.0 - 300.0 * t) * (i.toDouble() / sampleRate))
            val wave = noise * 0.6 + tone * 0.4
            buf[i] = (wave * (1.0 - t) * Short.MAX_VALUE * 0.4).toInt().toShort()
        }
        return buf
    }

    private fun generateBonkBuffer(sampleRate: Int): ShortArray {
        val duration = 0.16
        val n = (duration * sampleRate).toInt()
        val buf = ShortArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / n
            val freq = 180.0 * Math.exp(-6.0 * t)
            val wave = sin(2.0 * Math.PI * freq * (i.toDouble() / sampleRate)) + 0.3 * (random.nextDouble() * 2.0 - 1.0)
            buf[i] = (wave * (1.0 - t) * Short.MAX_VALUE * 0.5).toInt().toShort()
        }
        return buf
    }

    private fun generateBumperBuffer(sampleRate: Int): ShortArray {
        val duration = 0.25
        val n = (duration * sampleRate).toInt()
        val buf = ShortArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / n
            val freq = 320.0 + 200.0 * sin(Math.PI * t * 4.0)
            val wave = sin(2.0 * Math.PI * freq * (i.toDouble() / sampleRate))
            buf[i] = (wave * (1.0 - t) * Short.MAX_VALUE * 0.45).toInt().toShort()
        }
        return buf
    }

    private fun generateSlapBuffer(sampleRate: Int): ShortArray {
        val duration = 0.12
        val n = (duration * sampleRate).toInt()
        val buf = ShortArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / n
            val noise = random.nextDouble() * 2.0 - 1.0
            val body = sin(2.0 * Math.PI * 250.0 * (i.toDouble() / sampleRate))
            buf[i] = ((noise * 0.7 + body * 0.3) * Math.exp(-8.0 * t) * Short.MAX_VALUE * 0.45).toInt().toShort()
        }
        return buf
    }

    private fun generateCheckpointBuffer(sampleRate: Int): ShortArray {
        val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.50) // C5, E5, G5, C6
        val durPer = 0.08
        val totalN = (notes.size * durPer * sampleRate).toInt()
        val buf = ShortArray(totalN)
        for (nIdx in notes.indices) {
            val f = notes[nIdx]
            val sStart = (nIdx * durPer * sampleRate).toInt()
            val sCount = (durPer * sampleRate).toInt()
            for (i in 0 until sCount) {
                val idx = sStart + i
                if (idx < buf.size) {
                    val t = i.toDouble() / sCount
                    val v = sin(2.0 * Math.PI * f * (i.toDouble() / sampleRate))
                    buf[idx] = (v * (1.0 - t) * Short.MAX_VALUE * 0.4).toInt().toShort()
                }
            }
        }
        return buf
    }

    private fun generateQualifiedBuffer(sampleRate: Int): ShortArray {
        val notes = doubleArrayOf(440.0, 554.37, 659.25, 880.0) // A4, C#5, E5, A5
        val durPer = 0.12
        val totalN = (notes.size * durPer * sampleRate).toInt()
        val buf = ShortArray(totalN)
        for (nIdx in notes.indices) {
            val f = notes[nIdx]
            val sStart = (nIdx * durPer * sampleRate).toInt()
            val sCount = (durPer * sampleRate).toInt()
            for (i in 0 until sCount) {
                val idx = sStart + i
                if (idx < buf.size) {
                    val t = i.toDouble() / sCount
                    val v = sin(2.0 * Math.PI * f * (i.toDouble() / sampleRate)) + 0.3 * sin(2.0 * Math.PI * f * 2.0 * (i.toDouble() / sampleRate))
                    buf[idx] = (v * (1.0 - t) * Short.MAX_VALUE * 0.45).toInt().toShort()
                }
            }
        }
        return buf
    }

    private fun generateVictoryBuffer(sampleRate: Int): ShortArray {
        val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.50, 783.99, 1046.50, 1318.51)
        val durPer = 0.14
        val totalN = (notes.size * durPer * sampleRate).toInt()
        val buf = ShortArray(totalN)
        for (nIdx in notes.indices) {
            val f = notes[nIdx]
            val sStart = (nIdx * durPer * sampleRate).toInt()
            val sCount = (durPer * sampleRate).toInt()
            for (i in 0 until sCount) {
                val idx = sStart + i
                if (idx < buf.size) {
                    val t = i.toDouble() / sCount
                    val v = sin(2.0 * Math.PI * f * (i.toDouble() / sampleRate)) + 0.4 * sin(2.0 * Math.PI * f * 1.5 * (i.toDouble() / sampleRate))
                    buf[idx] = (v * (1.0 - t) * Short.MAX_VALUE * 0.45).toInt().toShort()
                }
            }
        }
        return buf
    }

    private fun generateEliminatedBuffer(sampleRate: Int): ShortArray {
        val notes = doubleArrayOf(349.23, 329.63, 311.13, 277.18) // Sad trombone slide
        val durPer = 0.20
        val totalN = (notes.size * durPer * sampleRate).toInt()
        val buf = ShortArray(totalN)
        for (nIdx in notes.indices) {
            val f = notes[nIdx]
            val sStart = (nIdx * durPer * sampleRate).toInt()
            val sCount = (durPer * sampleRate).toInt()
            for (i in 0 until sCount) {
                val idx = sStart + i
                if (idx < buf.size) {
                    val t = i.toDouble() / sCount
                    val v = (if (sin(2.0 * Math.PI * f * (i.toDouble() / sampleRate)) > 0) 0.5 else -0.5)
                    buf[idx] = (v * (1.0 - t * 0.5) * Short.MAX_VALUE * 0.35).toInt().toShort()
                }
            }
        }
        return buf
    }

    private fun generateBeepBuffer(sampleRate: Int, freq: Double, duration: Double = 0.12): ShortArray {
        val n = (duration * sampleRate).toInt()
        val buf = ShortArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / n
            val v = sin(2.0 * Math.PI * freq * (i.toDouble() / sampleRate))
            buf[i] = (v * (1.0 - t) * Short.MAX_VALUE * 0.4).toInt().toShort()
        }
        return buf
    }
}
