package com.cowdrums.audio

import com.cowdrums.model.MidiTransportAction
import com.cowdrums.model.MidiTransportDecoder

/**
 * Spec-compliant Apple / MMA Bluetooth Low Energy (BLE) MIDI 1.0 packet decoder.
 * Decodes GATT notifications from characteristic 7772E5DB-3868-4112-A1A9-F2669D106BF3
 * under BLE MIDI service 03B80E5A-EDE8-4B33-A751-6CE34EC4C700 (used by M-VAVE SMC-PAD,
 * SMK-37 Pro, SMK-25 Mini, etc.).
 */
class BleMidiPacketParser(
    private val onNoteOn: (channel: Int, note: Int, velocity: Float) -> Unit,
    private val onControlChange: (channel: Int, cc: Int, value: Float) -> Unit = { _, _, _ -> },
    private val onPitchBend: (channel: Int, value: Float) -> Unit = { _, _ -> },
    private val onTransport: (MidiTransportAction) -> Unit = {}
) {
    private var runningStatus = 0
    private var inSysEx = false
    private val sysExBuffer = ArrayList<Int>(16)

    fun reset() {
        runningStatus = 0
        inSysEx = false
        sysExBuffer.clear()
    }

    /**
     * Parses a single BLE-MIDI GATT notification payload.
     * Byte 0 is the BLE-MIDI header (bit7=1, bit6=0, bits0..5=timestampHigh).
     */
    fun parsePacket(packet: ByteArray) {
        if (packet.size < 2) return
        val header = packet[0].toInt() and 0xFF
        if ((header and 0x80) == 0) return

        var i = 1
        val n = packet.size
        while (i < n) {
            val b = packet[i].toInt() and 0xFF

            if (inSysEx) {
                if (b == 0xF7) {
                    inSysEx = false
                    MidiTransportDecoder.decodeMmcSysEx(sysExBuffer)?.let(onTransport)
                    sysExBuffer.clear()
                } else if ((b and 0x80) == 0 && sysExBuffer.size < 32) {
                    sysExBuffer.add(b)
                }
                i++
                continue
            }

            // A byte with bit 7 set here is either a BLE-MIDI timestamp byte
            // (followed by either a MIDI status byte >= 0x80 OR running-status data byte < 0x80)
            if ((b and 0x80) != 0) {
                // Consume timestamp byte
                i++
                if (i >= n) break
                val next = packet[i].toInt() and 0xFF
                if ((next and 0x80) != 0) {
                    // Explicit MIDI status byte follows timestamp
                    val status = next
                    i++
                    if (status >= 0xF8) {
                        // System Real-Time (1 byte, does NOT alter runningStatus)
                        MidiTransportDecoder.decodeRealtime(status)?.let(onTransport)
                        continue
                    }
                    if (status == 0xF0) {
                        inSysEx = true
                        sysExBuffer.clear()
                        sysExBuffer.add(0xF0)
                        runningStatus = 0
                        continue
                    }
                    if (status == 0xF7) {
                        inSysEx = false
                        MidiTransportDecoder.decodeMmcSysEx(sysExBuffer)?.let(onTransport)
                        sysExBuffer.clear()
                        continue
                    }
                    if (status in 0xF1..0xF6) {
                        runningStatus = 0
                        when (status) {
                            0xF1, 0xF3 -> i += 1
                            0xF2 -> i += 2
                        }
                        continue
                    }
                    runningStatus = status
                }
                // Else: data byte follows timestamp -> runningStatus applies!
            }

            // Now read data bytes for runningStatus
            val statusType = runningStatus and 0xF0
            val channel = runningStatus and 0x0F
            when (statusType) {
                0x90 -> { // Note On (2 data bytes)
                    if (i + 1 >= n) break
                    val note = packet[i].toInt() and 0x7F
                    val vel = packet[i + 1].toInt() and 0x7F
                    i += 2
                    if (vel > 0) {
                        onNoteOn(channel, note, (vel / 127f).coerceIn(0.05f, 1.0f))
                    }
                }
                0xB0 -> { // Control Change (knobs, faders, mod wheel, pedals)
                    if (i + 1 >= n) break
                    val cc = packet[i].toInt() and 0x7F
                    val value = packet[i + 1].toInt() and 0x7F
                    i += 2
                    onControlChange(channel, cc, (value / 127f).coerceIn(0f, 1f))
                }
                0xE0 -> { // Pitch Bend (14-bit: LSB then MSB)
                    if (i + 1 >= n) break
                    val lsb = packet[i].toInt() and 0x7F
                    val msb = packet[i + 1].toInt() and 0x7F
                    i += 2
                    val bend14 = (msb shl 7) or lsb
                    onPitchBend(channel, (bend14 / 16383f).coerceIn(0f, 1f))
                }
                0x80, 0xA0 -> { // 2 data bytes
                    if (i + 1 >= n) break
                    i += 2
                }
                0xC0, 0xD0 -> { // 1 data byte
                    i += 1
                }
                else -> {
                    i++
                }
            }
        }
    }
}
