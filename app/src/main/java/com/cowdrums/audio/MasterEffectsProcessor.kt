package com.cowdrums.audio

import com.cowdrums.model.MixerEffects
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Lightweight, zero-allocation real-time stereo DSP Master Effects Rack for CowDrums (44.1 kHz):
 * Signal chain:
 *   Analog Drive -> Resonant SVF Filter -> Half-Rate BPM Ping-Pong Delay -> Half-Rate Studio Reverb -> Master Vol
 *
 * Optimizations:
 * - SVF filter coefficients cached (recomputed only when smoothed cutoff/resonance changes).
 * - Ping-Pong Delay runs at half-rate (22.05 kHz) in power-of-two bitmasked ring buffers (~50% less RAM & CPU),
 *   caches BPM tap lengths, and skips buffer writes when idle/disabled.
 * - Studio Reverb runs at half-rate (22.05 kHz) with 3 damped combs + 1 all-pass per channel and automatic
 *   silence/tail gating so it consumes 0% CPU when off or decayed.
 */
class MasterEffectsProcessor(
    private val sampleRate: Int = BuiltInKitSynthesizer.SAMPLE_RATE
) {
    private val halfRate = sampleRate / 2

    // Smoothed parameter states (eliminates MIDI CC stepping / zipper noise)
    private var smCutoff = 1.0f
    private var smReso = 0.0f
    private var smReverb = 0.0f
    private var smDelay = 0.0f
    private var smFeedback = 0.38f
    private var smDrive = 0.0f
    private var smMaster = 0.85f

    // Cached SVF coefficients (avoid pow/sin every sample when knobs are stationary)
    private var lastSvfCutoff = -1f
    private var lastSvfReso = -1f
    private var svfF = 1.35f
    private var svfQ = 1.414f

    // 2-pole stereo Chamberlin SVF states
    private var svfLpL = 0f
    private var svfBpL = 0f
    private var svfLpR = 0f
    private var svfBpR = 0f

    // Half-rate Stereo Ping-Pong Delay (32768 samples @ 22.05 kHz = 1.486s max)
    private val delaySize = 32768
    private val delayMask = delaySize - 1
    private val delayBufL = FloatArray(delaySize)
    private val delayBufR = FloatArray(delaySize)
    private var delayWritePos = 0
    private var delayLpL = 0f
    private var delayLpR = 0f
    private var delayOutL = 0f
    private var delayOutR = 0f
    private var delayActive = false
    private var cachedBpm = -1
    private var cachedDelaySampL = 11025
    private var cachedDelaySampR = 7350

    // Half-rate Stereo Studio Reverb (3 damped combs + 1 all-pass diffuser per channel)
    private val combDelaysL = intArrayOf(557, 617, 677)
    private val combDelaysR = intArrayOf(571, 631, 691)
    private val combBufsL = Array(3) { FloatArray(combDelaysL[it]) }
    private val combBufsR = Array(3) { FloatArray(combDelaysR[it]) }
    private val combPosL = IntArray(3)
    private val combPosR = IntArray(3)
    private val combStoreL = FloatArray(3)
    private val combStoreR = FloatArray(3)

    private val apDelayL = 223
    private val apDelayR = 239
    private val apBufL = FloatArray(apDelayL)
    private val apBufR = FloatArray(apDelayR)
    private var apPosL = 0
    private var apPosR = 0

    private var reverbOutL = 0f
    private var reverbOutR = 0f
    private var reverbActive = false
    private var reverbQuietFrames = 0

    // Half-rate phase & 2-sample anti-alias accumulator
    private var halfPhase = false
    private var prevInL = 0f
    private var prevInR = 0f

    // Reusable output pair (zero allocations on audio thread)
    var outL: Float = 0f
        private set
    var outR: Float = 0f
        private set

    fun processSample(inL: Float, inR: Float, fx: MixerEffects, bpm: Int) {
        if (fx.bypass) {
            outL = inL * 0.85f
            outR = inR * 0.85f
            return
        }

        // Smooth MIDI CC / slider transitions (~6 ms time constant)
        val alpha = 0.004f
        smCutoff += (fx.filterCutoff - smCutoff) * alpha
        smReso += (fx.filterResonance - smReso) * alpha
        smReverb += (fx.reverbMix - smReverb) * alpha
        smDelay += (fx.delayMix - smDelay) * alpha
        smFeedback += (fx.delayFeedback - smFeedback) * alpha
        smDrive += (fx.drive - smDrive) * alpha
        smMaster += (fx.masterVolume - smMaster) * alpha

        var l = inL
        var r = inR

        // 1. Analog Tape / Tube Drive
        if (smDrive > 0.005f) {
            val preGain = 1.0f + smDrive * 7.5f
            val asym = smDrive * 0.14f
            val wetL = tanh(((l + asym) * preGain).toDouble()).toFloat() - tanh((asym * preGain).toDouble()).toFloat()
            val wetR = tanh(((r + asym) * preGain).toDouble()).toFloat() - tanh((asym * preGain).toDouble()).toFloat()
            val norm = 1.0f / (1.0f + smDrive * 0.45f)
            l = l * (1f - smDrive) + wetL * norm * smDrive
            r = r * (1f - smDrive) + wetR * norm * smDrive
        }

        // 2. Resonant Low-Pass SVF Filter (transparent bypass when open; coefficients cached)
        if (smCutoff < 0.992f || smReso > 0.01f) {
            if (abs(smCutoff - lastSvfCutoff) > 1e-4f || abs(smReso - lastSvfReso) > 1e-4f) {
                lastSvfCutoff = smCutoff
                lastSvfReso = smReso
                val freqHz = (140.0 * 128.0.pow(smCutoff.toDouble())).coerceIn(140.0, 17500.0)
                svfF = (2.0 * sin(PI * freqHz / sampleRate.toDouble())).toFloat().coerceIn(0.015f, 1.35f)
                svfQ = (1.414f - smReso * 1.24f).coerceIn(0.14f, 1.414f)
            }
            val fHalf = svfF * 0.5f
            val q = svfQ

            for (iter in 0 until 2) {
                val hpL = l - svfLpL - q * svfBpL
                svfBpL = (svfBpL + fHalf * hpL).coerceIn(-3.5f, 3.5f)
                svfLpL = (svfLpL + fHalf * svfBpL).coerceIn(-3.5f, 3.5f)

                val hpR = r - svfLpR - q * svfBpR
                svfBpR = (svfBpR + fHalf * hpR).coerceIn(-3.5f, 3.5f)
                svfLpR = (svfLpR + fHalf * svfBpR).coerceIn(-3.5f, 3.5f)
            }
            l = svfLpL
            r = svfLpR
        } else {
            svfLpL = l
            svfLpR = r
            svfBpL = 0f
            svfBpR = 0f
        }

        // Half-rate processing tick (runs Delay & Reverb at 22.05 kHz -> 50% CPU reduction)
        halfPhase = !halfPhase
        if (halfPhase) {
            val avgL = (prevInL + l) * 0.5f
            val avgR = (prevInR + r) * 0.5f

            // 3. BPM-Synced Stereo Ping-Pong Delay (L = dotted 8th, R = 8th note)
            if (smDelay > 0.002f) {
                delayActive = true
                val safeBpm = bpm.coerceIn(40, 240)
                if (safeBpm != cachedBpm) {
                    cachedBpm = safeBpm
                    val beatSamples = (halfRate * 60.0 / safeBpm).toInt()
                    cachedDelaySampL = (beatSamples * 3 / 4).coerceIn(128, delaySize - 2)
                    cachedDelaySampR = (beatSamples / 2).coerceIn(128, delaySize - 2)
                }

                val tapL = delayBufL[(delayWritePos - cachedDelaySampL) and delayMask]
                val tapR = delayBufR[(delayWritePos - cachedDelaySampR) and delayMask]

                delayLpL += (tapL - delayLpL) * 0.42f
                delayLpR += (tapR - delayLpR) * 0.42f

                val fb = (0.08f + smFeedback * 0.74f).coerceIn(0.05f, 0.82f)
                delayBufL[delayWritePos] = (avgL + delayLpR * fb).coerceIn(-2.0f, 2.0f)
                delayBufR[delayWritePos] = (avgR + delayLpL * fb).coerceIn(-2.0f, 2.0f)
                delayWritePos = (delayWritePos + 1) and delayMask

                delayOutL = tapL
                delayOutR = tapR
            } else if (delayActive) {
                delayActive = false
                delayBufL.fill(0f)
                delayBufR.fill(0f)
                delayLpL = 0f
                delayLpR = 0f
                delayOutL = 0f
                delayOutR = 0f
            }

            // 4. Lightweight Half-Rate Studio Reverb (3 damped combs + 1 all-pass per channel + tail gate)
            if (smReverb > 0.002f) {
                reverbActive = true
                val revInputL = avgL + delayOutL * (smDelay * 0.75f)
                val revInputR = avgR + delayOutR * (smDelay * 0.75f)
                val revIn = (revInputL + revInputR) * 0.28f

                if (abs(revIn) > 1e-5f || abs(reverbOutL) > 1e-5f || abs(reverbOutR) > 1e-5f) {
                    reverbQuietFrames = 0
                    val combFeedback = 0.75f + smReverb * 0.12f
                    val damp = 0.34f
                    val dampInv = 1f - damp

                    var accL = 0f
                    var accR = 0f
                    for (c in 0 until 3) {
                        val pL = combPosL[c]
                        val yL = combBufsL[c][pL]
                        combStoreL[c] = yL * dampInv + combStoreL[c] * damp
                        combBufsL[c][pL] = revIn + combStoreL[c] * combFeedback
                        combPosL[c] = if (pL + 1 >= combDelaysL[c]) 0 else pL + 1
                        accL += yL

                        val pR = combPosR[c]
                        val yR = combBufsR[c][pR]
                        combStoreR[c] = yR * dampInv + combStoreR[c] * damp
                        combBufsR[c][pR] = revIn + combStoreR[c] * combFeedback
                        combPosR[c] = if (pR + 1 >= combDelaysR[c]) 0 else pR + 1
                        accR += yR
                    }

                    val diffInL = accL * 0.42f
                    val bufOutL = apBufL[apPosL]
                    reverbOutL = -diffInL + bufOutL
                    apBufL[apPosL] = diffInL + bufOutL * 0.5f
                    apPosL = if (apPosL + 1 >= apDelayL) 0 else apPosL + 1

                    val diffInR = accR * 0.42f
                    val bufOutR = apBufR[apPosR]
                    reverbOutR = -diffInR + bufOutR
                    apBufR[apPosR] = diffInR + bufOutR * 0.5f
                    apPosR = if (apPosR + 1 >= apDelayR) 0 else apPosR + 1
                } else if (reverbQuietFrames < 64) {
                    reverbQuietFrames++
                    reverbOutL = 0f
                    reverbOutR = 0f
                }
            } else if (reverbActive) {
                reverbActive = false
                for (c in 0 until 3) {
                    combBufsL[c].fill(0f)
                    combBufsR[c].fill(0f)
                    combStoreL[c] = 0f
                    combStoreR[c] = 0f
                }
                apBufL.fill(0f)
                apBufR.fill(0f)
                reverbOutL = 0f
                reverbOutR = 0f
            }
        }
        prevInL = l
        prevInR = r

        if (smDelay > 0.002f) {
            val wetAmt = smDelay * 0.75f
            l += delayOutL * wetAmt
            r += delayOutR * wetAmt
        }
        if (smReverb > 0.002f) {
            val wet = smReverb * 0.85f
            val dry = 1f - smReverb * 0.25f
            l = l * dry + reverbOutL * wet
            r = r * dry + reverbOutR * wet
        }

        // 5. Master Output Gain (0.0 -> 1.18x)
        val masterGain = smMaster * 1.18f
        outL = l * masterGain
        outR = r * masterGain
    }
}
