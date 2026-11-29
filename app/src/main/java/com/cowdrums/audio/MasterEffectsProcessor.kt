package com.cowdrums.audio

import com.cowdrums.model.MixerEffects
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Zero-allocation real-time stereo DSP Master Effects Rack for CowDrums (44.1 kHz):
 * Signal chain:
 *   Analog Drive -> Bus Punch Compressor -> Resonant SVF Filter -> BPM Ping-Pong Delay -> Studio Reverb -> Master Vol
 *
 * All parameters are smoothly interpolated per-sample so sweeping hardware MIDI knobs,
 * faders, or pitch/mod wheels produces silky-smooth zipper-free audio.
 */
class MasterEffectsProcessor(
    private val sampleRate: Int = BuiltInKitSynthesizer.SAMPLE_RATE
) {
    // Smoothed parameter states (eliminates MIDI CC stepping / zipper noise)
    private var smCutoff = 1.0f
    private var smReso = 0.0f
    private var smReverb = 0.0f
    private var smDelay = 0.0f
    private var smFeedback = 0.38f
    private var smDrive = 0.0f
    private var smPunch = 0.20f
    private var smMaster = 0.85f

    // 2-pole stereo Chamberlin SVF states
    private var svfLpL = 0f
    private var svfBpL = 0f
    private var svfLpR = 0f
    private var svfBpR = 0f

    // Bus Compressor envelope follower
    private var compEnv = 0f

    // Stereo Ping-Pong Delay buffers (up to 1.5 seconds per channel)
    private val maxDelaySamples = (sampleRate * 1.5).toInt()
    private val delayBufL = FloatArray(maxDelaySamples)
    private val delayBufR = FloatArray(maxDelaySamples)
    private var delayWritePos = 0
    private var delayLpL = 0f
    private var delayLpR = 0f

    // Stereo Studio Reverb (4 damped comb filters + 2 all-pass diffusers per channel)
    private val combDelaysL = intArrayOf(1116, 1188, 1277, 1356)
    private val combDelaysR = intArrayOf(1139, 1211, 1300, 1379)
    private val combBufsL = Array(4) { FloatArray(combDelaysL[it]) }
    private val combBufsR = Array(4) { FloatArray(combDelaysR[it]) }
    private val combPosL = IntArray(4)
    private val combPosR = IntArray(4)
    private val combStoreL = FloatArray(4)
    private val combStoreR = FloatArray(4)

    private val apDelaysL = intArrayOf(556, 441)
    private val apDelaysR = intArrayOf(579, 464)
    private val apBufsL = Array(2) { FloatArray(apDelaysL[it]) }
    private val apBufsR = Array(2) { FloatArray(apDelaysR[it]) }
    private val apPosL = IntArray(2)
    private val apPosR = IntArray(2)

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
        smPunch += (fx.compPunch - smPunch) * alpha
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

        // 2. Drum Bus Punch Compressor
        if (smPunch > 0.005f) {
            val peak = maxOf(abs(l), abs(r))
            val envCoeff = if (peak > compEnv) 0.0055f else 0.00028f // ~4ms attack, ~80ms release
            compEnv += (peak - compEnv) * envCoeff
            val threshold = 0.55f - smPunch * 0.36f // 0.55 down to 0.19
            val ratio = 1.0f + smPunch * 5.0f       // 1:1 up to 6:1
            var compGain = 1.0f
            if (compEnv > threshold && compEnv > 1e-5f) {
                val over = compEnv / threshold
                val reduced = threshold * over.toDouble().pow(1.0 / ratio).toFloat()
                compGain = (reduced / compEnv).coerceIn(0.25f, 1.0f)
            }
            val makeup = 1.0f + smPunch * 0.65f
            l *= compGain * makeup
            r *= compGain * makeup
        }

        // 3. Resonant Low-Pass SVF Filter (transparent bypass when open)
        if (smCutoff < 0.992f || smReso > 0.01f) {
            val freqHz = (140.0 * 128.0.pow(smCutoff.toDouble())).coerceIn(140.0, 17500.0)
            val f = (2.0 * sin(PI * freqHz / sampleRate.toDouble())).toFloat().coerceIn(0.015f, 1.35f)
            val q = (1.414f - smReso * 1.24f).coerceIn(0.14f, 1.414f) // lower q = higher resonance

            // Two 2x-oversampled SVF iterations for stability at high cutoff + resonance
            val fHalf = f * 0.5f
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

        // 4. BPM-Synced Stereo Ping-Pong Delay (L = dotted 8th, R = 8th note)
        if (smDelay > 0.002f) {
            val safeBpm = bpm.coerceIn(40, 240)
            val beatSamples = (sampleRate * 60.0 / safeBpm).toInt()
            val delaySampL = (beatSamples * 3 / 4).coerceIn(256, maxDelaySamples - 2)
            val delaySampR = (beatSamples / 2).coerceIn(256, maxDelaySamples - 2)

            var readL = delayWritePos - delaySampL
            if (readL < 0) readL += maxDelaySamples
            var readR = delayWritePos - delaySampR
            if (readR < 0) readR += maxDelaySamples

            val tapL = delayBufL[readL]
            val tapR = delayBufR[readR]

            // Warm tape LP in delay feedback loop
            delayLpL += (tapL - delayLpL) * 0.35f
            delayLpR += (tapR - delayLpR) * 0.35f

            val fb = (0.08f + smFeedback * 0.74f).coerceIn(0.05f, 0.82f)
            // Ping-pong cross-feed
            delayBufL[delayWritePos] = (l + delayLpR * fb).coerceIn(-2.0f, 2.0f)
            delayBufR[delayWritePos] = (r + delayLpL * fb).coerceIn(-2.0f, 2.0f)
            delayWritePos++
            if (delayWritePos >= maxDelaySamples) delayWritePos = 0

            val wetAmt = smDelay * 0.75f
            l += tapL * wetAmt
            r += tapR * wetAmt
        } else {
            delayBufL[delayWritePos] = 0f
            delayBufR[delayWritePos] = 0f
            delayWritePos++
            if (delayWritePos >= maxDelaySamples) delayWritePos = 0
        }

        // 5. Stereo Studio Reverb (4 damped combs + 2 all-pass diffusers)
        if (smReverb > 0.002f) {
            val revIn = (l + r) * 0.25f
            val combFeedback = 0.76f + smReverb * 0.12f
            val damp = 0.32f
            val dampInv = 1f - damp

            var accL = 0f
            var accR = 0f
            for (c in 0 until 4) {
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

            var diffL = accL * 0.35f
            var diffR = accR * 0.35f
            for (a in 0 until 2) {
                val pL = apPosL[a]
                val bufOutL = apBufsL[a][pL]
                val outApL = -diffL + bufOutL
                apBufsL[a][pL] = diffL + bufOutL * 0.5f
                apPosL[a] = if (pL + 1 >= apDelaysL[a]) 0 else pL + 1
                diffL = outApL

                val pR = apPosR[a]
                val bufOutR = apBufsR[a][pR]
                val outApR = -diffR + bufOutR
                apBufsR[a][pR] = diffR + bufOutR * 0.5f
                apPosR[a] = if (pR + 1 >= apDelaysR[a]) 0 else pR + 1
                diffR = outApR
            }

            val wet = smReverb * 0.85f
            l = l * (1f - smReverb * 0.25f) + diffL * wet
            r = r * (1f - smReverb * 0.25f) + diffR * wet
        }

        // 6. Master Output Gain (0.0 -> 1.25x)
        val masterGain = smMaster * 1.18f
        outL = l * masterGain
        outR = r * masterGain
    }
}
