package com.cowdrums.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Process
import com.cowdrums.model.BuiltInKit
import com.cowdrums.model.ChannelMix
import com.cowdrums.model.DrumInstrument
import com.cowdrums.model.DrumPreset
import com.cowdrums.model.MixerEffects
import com.cowdrums.model.PatternSlot
import com.cowdrums.model.SongSection
import com.cowdrums.model.StepPattern
import com.cowdrums.model.StepVelocity
import com.cowdrums.model.TimeSignature
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Sample-accurate low-latency stereo PCM drum mixer & step sequencer engine.
 * Runs a single high-priority audio thread writing directly to AudioTrack.
 */
class DrumAudioEngine(
    private val onStepChanged: (step: Int, bar: Int, activeSlot: PatternSlot, fillActive: Boolean, songSectionIdx: Int) -> Unit
) {
    companion object {
        const val SAMPLE_RATE = BuiltInKitSynthesizer.SAMPLE_RATE
        private const val BASE_BUFFER_FRAMES = 512
        private const val FALLBACK_BUFFER_FRAMES = 1024
        private const val MAX_VOICES = 32
        private const val LOW_CPU_VOICES = 16
        private const val LOW_RAM_MAX_VOICES = 12
        private const val BASS_CHOKE_GROUP = 99
    }

    private data class Voice(
        var active: Boolean = false,
        var samples: FloatArray = FloatArray(0),
        var position: Double = 0.0,
        var pitchRate: Double = 1.0,
        var gainL: Float = 0f,
        var gainR: Float = 0f,
        var chokeGroup: Int = 0,
        var midiNote: Int = -1,
        var choking: Boolean = false,
        var chokeGain: Float = 1f,
        var chokeRate: Float = 0.005f,
        var attackGain: Float = 1f,
        var attackIncrement: Float = 1f
    )

    private data class PadTrigger(
        val instrument: DrumInstrument,
        val velocity: Float
    )

    private data class BassTrigger(
        val midiNote: Int,
        val velocity: Float
    )

    data class SequencerSnapshot(
        val preset: DrumPreset,
        val baseSlot: PatternSlot,
        val bpm: Int,
        val swing: Float,
        val metronomeEnabled: Boolean,
        val autoFillEvery4Bars: Boolean,
        val songMode: Boolean,
        val songSections: List<SongSection>,
        val songPresetsById: Map<String, DrumPreset>
    )

    private val running = AtomicBoolean(false)
    private val playing = AtomicBoolean(false)
    private val fillRequested = AtomicBoolean(false)
    private val restartRequested = AtomicBoolean(false)

    private val kitSamples = AtomicReference<Map<DrumInstrument, FloatArray>>(
        BuiltInKitSynthesizer.renderKit(BuiltInKit.ACOUSTIC)
    )
    private val padChokeGroups = AtomicReference<Map<DrumInstrument, Int>>(
        DrumInstrument.ALL.associateWith { it.chokeGroup }
    )
    private val bassSamples = AtomicReference<Map<Int, FloatArray>>(emptyMap())
    @Volatile
    private var bassVolume: Float = 0.78f
    @Volatile
    private var lowRamDegradationEnabled: Boolean = false
    @Volatile
    private var kitSampleRateScale: Double = 1.0
    @Volatile
    private var bassSampleRateScale: Double = 1.0

    private val mixerState = AtomicReference<Map<DrumInstrument, ChannelMix>>(
        DrumInstrument.ALL.associateWith { ChannelMix() }
    )
    private val mixerEffectsState = AtomicReference(MixerEffects())
    private val fxProcessor = MasterEffectsProcessor(SAMPLE_RATE)
    private val sequencerState = AtomicReference<SequencerSnapshot?>(null)

    private val metroAccent = BuiltInKitSynthesizer.renderMetronomeClick(accent = true)
    private val metroNormal = BuiltInKitSynthesizer.renderMetronomeClick(accent = false)

    private val padQueue = ConcurrentLinkedQueue<PadTrigger>()
    private val bassQueue = ConcurrentLinkedQueue<BassTrigger>()
    private val bassReleaseQueue = ConcurrentLinkedQueue<Int>()
    private val voices = Array(MAX_VOICES) { Voice() }
    private var voiceCursor = 0
    @Volatile
    private var activeMaxVoices = MAX_VOICES

    private var audioThread: Thread? = null
    private val currentStepAtomic = AtomicInteger(-1)

    fun startEngine() {
        if (running.getAndSet(true)) return
        audioThread = Thread(::audioLoop, "CowDrums-Audio").apply {
            isDaemon = true
            start()
        }
    }

    fun stopEngine() {
        running.set(false)
        playing.set(false)
        audioThread?.join(500)
        audioThread = null
    }

    fun setLowRamDegradation(enabled: Boolean) {
        lowRamDegradationEnabled = enabled
    }

    fun setKitSamples(samples: Map<DrumInstrument, FloatArray>, sampleRate: Int = SAMPLE_RATE) {
        kitSampleRateScale = (sampleRate.toDouble() / SAMPLE_RATE.toDouble()).coerceIn(0.25, 2.0)
        kitSamples.set(samples)
    }

    fun setSinglePadSample(instrument: DrumInstrument, sample: FloatArray) {
        val updated = HashMap(kitSamples.get())
        updated[instrument] = sample
        kitSamples.set(updated)
    }

    fun setPadChokeGroups(groups: Map<DrumInstrument, Int>) {
        padChokeGroups.set(groups)
    }

    fun currentKitSamples(): Map<DrumInstrument, FloatArray> = kitSamples.get()

    fun setBassSamples(samples: Map<Int, FloatArray>, sampleRate: Int = SAMPLE_RATE) {
        bassSampleRateScale = (sampleRate.toDouble() / SAMPLE_RATE.toDouble()).coerceIn(0.25, 2.0)
        bassSamples.set(samples)
    }

    fun setBassVolume(vol: Float) {
        bassVolume = vol.coerceIn(0f, 1.25f)
    }

    fun triggerBassNote(midiNote: Int, velocity: Float = 0.9f) {
        bassQueue.add(BassTrigger(midiNote, velocity.coerceIn(0.05f, 1.0f)))
    }

    fun releaseBassNote(midiNote: Int) {
        bassReleaseQueue.add(midiNote)
    }

    fun setMixerState(mix: Map<DrumInstrument, ChannelMix>) {
        mixerState.set(mix)
    }

    fun setMixerEffects(fx: MixerEffects) {
        mixerEffectsState.set(fx)
    }

    fun updateSequencerState(snapshot: SequencerSnapshot) {
        sequencerState.set(snapshot)
    }

    fun setPlaying(play: Boolean, restart: Boolean = false) {
        if (restart) {
            restartRequested.set(true)
        }
        playing.set(play)
        if (!play) {
            fillRequested.set(false)
            currentStepAtomic.set(-1)
            val snap = sequencerState.get()
            onStepChanged(-1, 0, snap?.baseSlot ?: PatternSlot.MAIN_A, false, 0)
        }
    }

    fun requestFill() {
        if (playing.get()) {
            fillRequested.set(true)
        }
    }

    fun triggerPad(instrument: DrumInstrument, velocity: Float = 0.9f) {
        padQueue.add(PadTrigger(instrument, velocity.coerceIn(0.05f, 1.0f)))
    }

    fun currentStep(): Int = currentStepAtomic.get()

    private fun buildAudioTrack(bufferFrames: Int): AudioTrack {
        val minBufBytes = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_STEREO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(bufferFrames * 4)

        return AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                    .build()
            )
            .setBufferSizeInBytes(minBufBytes)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY)
            .build()
    }

    private fun audioLoop() {
        Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_AUDIO)

        var activeBufferFrames = BASE_BUFFER_FRAMES
        var track = buildAudioTrack(activeBufferFrames)
        var pcmBuffer = ShortArray(activeBufferFrames * 2)
        var lastUnderruns = 0
        var overloadStreak = 0
        var healthyStreak = 0

        var stepIndex = 0
        var barCounter = 0
        var songSectionIndex = 0
        var songBarInSection = 0
        var framesUntilNextStep = 0.0
        var wasPlaying = false
        var activeFillThisBar = false

        var heldPcmL: Short = 0
        var heldPcmR: Short = 0

        try {
            track.play()

            while (running.get()) {
                val renderStartNs = System.nanoTime()
                val isPlay = playing.get()
                val snap = sequencerState.get()
                val degrade = lowRamDegradationEnabled

                // Drain manual pad and bass triggers immediately at buffer start
                while (true) {
                    val hit = padQueue.poll() ?: break
                    spawnDrumVoice(hit.instrument, hit.velocity)
                }
                while (true) {
                    val bass = bassQueue.poll() ?: break
                    val liveStep = if (isPlay) currentStepAtomic.get() else -1
                    spawnBassVoice(bass.midiNote, bass.velocity, snap, liveStep)
                }
                while (true) {
                    val releaseMidi = bassReleaseQueue.poll() ?: break
                    releaseBassVoices(releaseMidi)
                }

                if (isPlay && (!wasPlaying || restartRequested.getAndSet(false))) {
                    stepIndex = 0
                    barCounter = 0
                    songSectionIndex = 0
                    songBarInSection = 0
                    framesUntilNextStep = 0.0
                    activeFillThisBar = false
                }
                wasPlaying = isPlay

                for (frame in 0 until activeBufferFrames) {
                    if (isPlay && snap != null) {
                        if (framesUntilNextStep <= 0.0) {
                            // Resolve active preset and pattern
                            val resolved = resolvePlaybackTarget(
                                snap = snap,
                                songSectionIndex = songSectionIndex,
                                songBarInSection = songBarInSection,
                                barCounter = barCounter,
                                stepIndex = stepIndex,
                                activeFillThisBar = activeFillThisBar
                            )
                            val activePreset = resolved.preset
                            val activeSlot = resolved.slot
                            activeFillThisBar = resolved.fillActive

                            val pattern = activePreset.patternFor(activeSlot)
                            val stepCount = pattern.stepCount.coerceAtLeast(1)
                            val safeStep = stepIndex % stepCount

                            // Trigger all active drums on this step
                            triggerStep(pattern, safeStep)

                            // Trigger metronome on beat boundaries
                            if (snap.metronomeEnabled) {
                                val spb = activePreset.timeSignature.stepsPerBeat.coerceAtLeast(1)
                                if (safeStep % spb == 0) {
                                    spawnRawVoice(
                                        if (safeStep == 0) metroAccent else metroNormal,
                                        gain = if (safeStep == 0) 0.55f else 0.35f
                                    )
                                }
                            }

                            currentStepAtomic.set(safeStep)
                            onStepChanged(
                                safeStep,
                                barCounter,
                                activeSlot,
                                activeFillThisBar,
                                songSectionIndex
                            )

                            // Compute frames until next step (with swing on odd 16th steps)
                            val baseStepFrames = stepDurationFrames(snap.bpm, activePreset.timeSignature)
                            val swingOffset = (snap.swing.coerceIn(0f, 0.70f) * 0.45) * baseStepFrames
                            val stepDur = if (safeStep % 2 == 0) {
                                baseStepFrames + swingOffset
                            } else {
                                (baseStepFrames - swingOffset).coerceAtLeast(baseStepFrames * 0.25)
                            }
                            framesUntilNextStep += stepDur

                            // Advance step & bar counters
                            stepIndex = (safeStep + 1) % stepCount
                            if (stepIndex == 0) {
                                barCounter++
                                activeFillThisBar = false
                                fillRequested.set(false)

                                if (snap.songMode && snap.songSections.isNotEmpty()) {
                                    val sec = snap.songSections[songSectionIndex % snap.songSections.size]
                                    songBarInSection++
                                    if (songBarInSection >= sec.bars.coerceAtLeast(1)) {
                                        songBarInSection = 0
                                        songSectionIndex = (songSectionIndex + 1) % snap.songSections.size
                                    }
                                }
                            }
                        }
                        framesUntilNextStep -= 1.0
                    }

                    if (degrade && (frame and 1) == 1) {
                        pcmBuffer[frame * 2] = heldPcmL
                        pcmBuffer[frame * 2 + 1] = heldPcmR
                        continue
                    }

                    // Mix all active voices
                    var outL = 0f
                    var outR = 0f
                    val stepMult = if (degrade) 2.0 else 1.0
                    for (v in voices) {
                        if (!v.active) continue
                        val posInt = v.position.toInt()
                        if (posInt >= v.samples.size - 1) {
                            v.active = false
                            continue
                        }
                        var sample = if (degrade) {
                            v.samples[posInt]
                        } else {
                            val frac = (v.position - posInt).toFloat()
                            val s0 = v.samples[posInt]
                            val s1 = v.samples[posInt + 1]
                            s0 + (s1 - s0) * frac
                        }

                        if (v.attackGain < 1f) {
                            v.attackGain = (v.attackGain + v.attackIncrement * stepMult.toFloat()).coerceAtMost(1f)
                            sample *= v.attackGain
                        }

                        if (v.choking) {
                            v.chokeGain -= v.chokeRate * stepMult.toFloat() // ~4.5 ms choke or ~50 ms key release
                            if (v.chokeGain <= 0f) {
                                v.active = false
                                continue
                            }
                            sample *= v.chokeGain
                        }

                        outL += sample * v.gainL
                        outR += sample * v.gainR
                        v.position += v.pitchRate * stepMult
                    }

                    // Master Mixer FX Rack + protective soft-clipper
                    val rawFx = mixerEffectsState.get()
                    val fx = if (degrade && (rawFx.reverbMix > 0f || rawFx.delayMix > 0f)) {
                        rawFx.copy(reverbMix = 0f, delayMix = 0f)
                    } else {
                        rawFx
                    }
                    fxProcessor.processSample(outL, outR, fx, snap?.bpm ?: 120)
                    val softL = tanh(fxProcessor.outL.toDouble()).toFloat()
                    val softR = tanh(fxProcessor.outR.toDouble()).toFloat()
                    val sL = (softL * 32767f).toInt().coerceIn(-32768, 32767).toShort()
                    val sR = (softR * 32767f).toInt().coerceIn(-32768, 32767).toShort()
                    heldPcmL = sL
                    heldPcmR = sR
                    pcmBuffer[frame * 2] = sL
                    pcmBuffer[frame * 2 + 1] = sR
                }

                val renderElapsedNs = System.nanoTime() - renderStartNs
                track.write(pcmBuffer, 0, pcmBuffer.size)

                val budgetNs = (activeBufferFrames * 1_000_000_000L) / SAMPLE_RATE
                val currentUnderruns = track.underrunCount
                val hadUnderrun = currentUnderruns > lastUnderruns
                lastUnderruns = currentUnderruns

                if (hadUnderrun || renderElapsedNs > (budgetNs * 3L) / 4L) {
                    overloadStreak++
                    healthyStreak = 0
                    if (overloadStreak >= 4) {
                        overloadStreak = 0
                        if (activeMaxVoices > LOW_CPU_VOICES) {
                            activeMaxVoices = LOW_CPU_VOICES
                            for (i in LOW_CPU_VOICES until MAX_VOICES) {
                                voices[i].active = false
                            }
                            voiceCursor %= LOW_CPU_VOICES
                        } else if (activeBufferFrames < FALLBACK_BUFFER_FRAMES) {
                            activeBufferFrames = FALLBACK_BUFFER_FRAMES
                            pcmBuffer = ShortArray(activeBufferFrames * 2)
                            runCatching {
                                track.stop()
                                track.release()
                            }
                            track = buildAudioTrack(activeBufferFrames)
                            track.play()
                            lastUnderruns = track.underrunCount
                        }
                    }
                } else if (renderElapsedNs < (budgetNs * 45L) / 100L) {
                    overloadStreak = 0
                    healthyStreak++
                    if (healthyStreak >= 120 && activeMaxVoices < MAX_VOICES && activeBufferFrames == BASE_BUFFER_FRAMES) {
                        activeMaxVoices = MAX_VOICES
                        healthyStreak = 0
                    }
                } else {
                    overloadStreak = 0
                }
            }
        } finally {
            runCatching {
                track.stop()
                track.release()
            }
        }
    }

    private data class ResolvedTarget(
        val preset: DrumPreset,
        val slot: PatternSlot,
        val fillActive: Boolean
    )

    private fun resolvePlaybackTarget(
        snap: SequencerSnapshot,
        songSectionIndex: Int,
        songBarInSection: Int,
        barCounter: Int,
        stepIndex: Int,
        activeFillThisBar: Boolean
    ): ResolvedTarget {
        if (snap.songMode && snap.songSections.isNotEmpty()) {
            val section = snap.songSections[songSectionIndex % snap.songSections.size]
            val preset = snap.songPresetsById[section.presetId] ?: snap.preset
            val isLastBar = songBarInSection == (section.bars.coerceAtLeast(1) - 1)
            val useFill = (section.playFillOnLastBar && isLastBar) || fillRequested.get() || activeFillThisBar
            return ResolvedTarget(
                preset = preset,
                slot = if (useFill) PatternSlot.FILL else section.slot,
                fillActive = useFill
            )
        }

        val autoFill = snap.autoFillEvery4Bars && ((barCounter + 1) % 4 == 0)
        val useFill = activeFillThisBar || fillRequested.get() || (autoFill && stepIndex == 0)
        return ResolvedTarget(
            preset = snap.preset,
            slot = if (useFill) PatternSlot.FILL else snap.baseSlot,
            fillActive = useFill
        )
    }

    private fun stepDurationFrames(bpm: Int, timeSignature: TimeSignature): Double {
        val safeBpm = bpm.coerceIn(40, 240).toDouble()
        // For 4/4, 3/4, 5/4: 1 beat = quarter note = 4 sixteenth-note steps.
        // For 6/8, 7/8: 1 step = sixteenth note, where BPM is quarter-note pulse (so 1 quarter = 4 sixteenth steps).
        val quarterNoteSeconds = 60.0 / safeBpm
        val sixteenthSeconds = quarterNoteSeconds / 4.0
        return (sixteenthSeconds * SAMPLE_RATE).coerceAtLeast(256.0)
    }

    private var humanizeSeed: Int = 0x5A3C91E7

    private fun nextHumanizeFactor(): Float {
        // Fast lock-free xorshift32 for subtle +-5% natural drummer velocity feel
        var x = humanizeSeed
        x = x xor (x shl 13)
        x = x xor (x ushr 17)
        x = x xor (x shl 5)
        humanizeSeed = x
        val norm = ((x and 0xFFFF) / 65535f) * 2f - 1f // -1..+1
        return 1f + norm * 0.055f
    }

    private fun triggerStep(pattern: StepPattern, step: Int) {
        for (inst in DrumInstrument.ALL) {
            val velLevel = pattern.velocityAt(inst, step)
            if (velLevel > 0) {
                val baseGain = StepVelocity.toGain(velLevel)
                spawnDrumVoice(inst, (baseGain * nextHumanizeFactor()).coerceIn(0.08f, 1.0f))
            }
        }
        val bassMidi = pattern.bassNotes[step]
        if (bassMidi != null) {
            val (velScale, attackMs) = beatBassExpression(pattern, step, sequencerState.get()?.preset?.timeSignature ?: TimeSignature.FOUR_FOUR)
            spawnBassVoiceWithExpr(bassMidi, (0.90f * velScale).coerceIn(0.25f, 1.15f), attackMs)
        }
    }

    private fun beatBassExpression(pattern: StepPattern, step: Int, timeSig: TimeSignature): Pair<Float, Float> {
        val safeStep = ((step % pattern.stepCount.coerceAtLeast(1)) + pattern.stepCount.coerceAtLeast(1)) % pattern.stepCount.coerceAtLeast(1)
        val kickVel = pattern.velocityAt(DrumInstrument.KICK, safeStep)
        val snareVel = pattern.velocityAt(DrumInstrument.SNARE, safeStep)
        val crashVel = pattern.velocityAt(DrumInstrument.CRASH, safeStep)
        val hasStrongAccent = kickVel >= StepVelocity.ACCENT || snareVel >= StepVelocity.ACCENT || crashVel >= StepVelocity.ACCENT
        var hasAnyDrum = false
        for (inst in DrumInstrument.ALL) {
            if (pattern.velocityAt(inst, safeStep) > 0) {
                hasAnyDrum = true
                break
            }
        }
        val spb = timeSig.stepsPerBeat.coerceAtLeast(1)
        return when {
            safeStep == 0 || hasStrongAccent -> 1.12f to 1.5f
            safeStep % spb == 0 || (safeStep % 2 == 0 && hasAnyDrum) -> 0.88f to 6.5f
            else -> 0.62f to 18.0f
        }
    }

    private fun releaseBassVoices(midiNote: Int) {
        for (v in voices) {
            if (v.active && v.chokeGroup == BASS_CHOKE_GROUP && v.midiNote == midiNote && !v.choking) {
                v.choking = true
                v.chokeRate = 0.00045f // ~50 ms natural bass release
            }
        }
    }

    private fun spawnBassVoice(midiNote: Int, velocity: Float, snap: SequencerSnapshot? = null, liveStep: Int = -1) {
        val (velScale, attackMs) = if (snap != null && liveStep >= 0) {
            val activePreset = if (snap.songMode && snap.songSections.isNotEmpty()) {
                val sec = snap.songSections[0]
                snap.songPresetsById[sec.presetId] ?: snap.preset
            } else {
                snap.preset
            }
            val pat = activePreset.patternFor(snap.baseSlot)
            beatBassExpression(pat, liveStep, activePreset.timeSignature)
        } else {
            1.0f to 2.5f
        }
        spawnBassVoiceWithExpr(midiNote, (velocity * velScale).coerceIn(0.20f, 1.18f), attackMs)
    }

    private fun spawnBassVoiceWithExpr(midiNote: Int, velocity: Float, attackMs: Float) {
        val samples = bassSamples.get()[midiNote] ?: return
        if (samples.size < 2) return
        // Monophonic bass choke group so new bass notes cleanly replace the previous note
        for (v in voices) {
            if (v.active && v.chokeGroup == BASS_CHOKE_GROUP) {
                v.choking = true
                v.chokeRate = 0.005f // Fast monophonic legato transition
            }
        }
        val gain = (velocity * bassVolume).coerceIn(0f, 1.45f)
        allocateVoice(
            samples = samples,
            pitchRate = bassSampleRateScale,
            gainL = gain,
            gainR = gain,
            chokeGroup = BASS_CHOKE_GROUP,
            midiNote = midiNote,
            attackMs = attackMs
        )
    }

    private fun spawnDrumVoice(instrument: DrumInstrument, velocity: Float) {
        val mixMap = mixerState.get()
        val anySolo = mixMap.values.any { it.solo }
        val ch = mixMap[instrument] ?: ChannelMix()
        if (ch.muted || (anySolo && !ch.solo)) return

        val samples = kitSamples.get()[instrument] ?: return
        if (samples.size < 2) return

        // Choke any ringing voices in the same choke group (e.g., Closed HH chokes Open HH)
        val activeChokeGroup = padChokeGroups.get()[instrument] ?: instrument.chokeGroup
        if (activeChokeGroup != 0) {
            for (v in voices) {
                if (v.active && v.chokeGroup == activeChokeGroup) {
                    v.choking = true
                    v.chokeRate = 0.005f
                }
            }
        }

        val gain = (velocity * ch.volume).coerceIn(0f, 1.5f)
        // Equal-power stereo panning
        val panNorm = ((ch.pan.coerceIn(-1f, 1f) + 1f) * 0.5f) * (Math.PI / 2.0)
        val gainL = (gain * cos(panNorm)).toFloat()
        val gainR = (gain * sin(panNorm)).toFloat()
        val pitchRate = 2.0.pow(ch.pitchSemitones.coerceIn(-12f, 12f) / 12.0) * kitSampleRateScale

        allocateVoice(
            samples = samples,
            pitchRate = pitchRate,
            gainL = gainL,
            gainR = gainR,
            chokeGroup = activeChokeGroup
        )
    }

    private fun spawnRawVoice(samples: FloatArray, gain: Float) {
        allocateVoice(
            samples = samples,
            pitchRate = 1.0,
            gainL = gain,
            gainR = gain,
            chokeGroup = 0
        )
    }

    private fun allocateVoice(
        samples: FloatArray,
        pitchRate: Double,
        gainL: Float,
        gainR: Float,
        chokeGroup: Int,
        midiNote: Int = -1,
        attackMs: Float = 0f
    ) {
        val limit = if (lowRamDegradationEnabled) {
            minOf(activeMaxVoices, LOW_RAM_MAX_VOICES)
        } else {
            activeMaxVoices
        }
        // Prefer an inactive slot; otherwise steal oldest round-robin
        var target: Voice? = null
        for (i in 0 until limit) {
            val idx = (voiceCursor + i) % limit
            if (!voices[idx].active) {
                target = voices[idx]
                voiceCursor = (idx + 1) % limit
                break
            }
        }
        if (target == null) {
            val idx = voiceCursor % limit
            target = voices[idx]
            voiceCursor = (idx + 1) % limit
        }
        val attackFrames = (attackMs * SAMPLE_RATE / 1000f).toInt()
        target.active = true
        target.samples = samples
        target.position = 0.0
        target.pitchRate = pitchRate
        target.gainL = gainL
        target.gainR = gainR
        target.chokeGroup = chokeGroup
        target.midiNote = midiNote
        target.choking = false
        target.chokeGain = 1f
        target.chokeRate = 0.005f
        if (attackFrames > 1) {
            target.attackGain = 0f
            target.attackIncrement = 1f / attackFrames.toFloat()
        } else {
            target.attackGain = 1f
            target.attackIncrement = 1f
        }
    }
}
