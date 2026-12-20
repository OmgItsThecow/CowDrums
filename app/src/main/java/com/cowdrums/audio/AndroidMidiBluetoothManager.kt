package com.cowdrums.audio

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.media.midi.MidiDevice
import android.media.midi.MidiDeviceInfo
import android.media.midi.MidiManager
import android.media.midi.MidiOutputPort
import android.media.midi.MidiReceiver
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.ParcelUuid
import com.cowdrums.model.MidiDeviceEntry
import java.util.UUID

/**
 * Native Android Bluetooth LE (BLE) MIDI & USB MIDI controller manager.
 *
 * Designed specifically for rock-solid compatibility with controllers like M-VAVE SMC-PAD,
 * SMC-PAD Pocket, Chocolate, Sinco/Cuvave, WIDI, Korg microKEY Air, Akai, Roland, and Yamaha:
 * - Scans unfiltered BLE advertisements so devices that omit the BLE-MIDI UUID from their
 *   advertising packet (like M-VAVE SMC-PAD) still appear immediately at the top of the list!
 * - Connects directly over BluetoothGatt to BLE-MIDI Service (03B80E5A-...) + Characteristic
 *   (7772E5DB-...) with CONNECTION_PRIORITY_HIGH for <8 ms latency, with automatic fallback to
 *   Android's MidiManager.openBluetoothDevice() if needed.
 * - Also auto-connects plugged-in USB MIDI controllers via MidiManager.
 */
class AndroidMidiBluetoothManager(
    private val context: Context,
    private val onNoteOn: (channel: Int, note: Int, velocity: Float) -> Unit,
    private val onControlChange: (channel: Int, cc: Int, value: Float) -> Unit = { _, _, _ -> },
    private val onPitchBend: (channel: Int, value: Float) -> Unit = { _, _ -> },
    private val onTransport: (com.cowdrums.model.MidiTransportAction) -> Unit = {},
    private val onConnectedDevicesChanged: (List<MidiDeviceEntry>) -> Unit,
    private val onBleDevicesChanged: (List<MidiDeviceEntry>) -> Unit,
    private val onScanningChanged: (Boolean) -> Unit,
    private val onStatus: (String) -> Unit
) {
    companion object {
        val BLE_MIDI_SERVICE_UUID: UUID = UUID.fromString("03B80E5A-EDE8-4B33-A751-6CE34EC4C700")
        val BLE_MIDI_CHAR_UUID: UUID = UUID.fromString("7772E5DB-3868-4112-A1A9-F2669D106BF3")
        val CCCD_UUID: UUID = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")

        private val MIDI_NAME_KEYWORDS = listOf(
            "smc", "m-vave", "mvave", "sinco", "cuvave", "chocolate", "midi",
            "widi", "akai", "mpk", "mpd", "korg", "microkey", "nanokey", "nanopad",
            "roland", "yamaha", "md-bt", "ud-bt", "arturia", "novation", "launchpad",
            "alesis", "nux", "cme", "pad", "drum", "key", "beat", "synth"
        )
    }

    private data class DiscoveredBle(
        val device: BluetoothDevice,
        val name: String,
        val rssi: Int,
        val isLikelyMidi: Boolean,
        val hasMidiUuid: Boolean,
        val isBonded: Boolean
    )

    private val mainHandler = Handler(Looper.getMainLooper())
    private val midiManager: MidiManager? = context.getSystemService(Context.MIDI_SERVICE) as? MidiManager
    private val bluetoothManager: BluetoothManager? = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager

    private val openMidiDevices = LinkedHashMap<String, MidiDevice>()
    private val openOutputPorts = LinkedHashMap<String, MutableList<MidiOutputPort>>()
    private val openGattConnections = LinkedHashMap<String, BluetoothGatt>()
    private val connectedLabels = LinkedHashMap<String, MidiDeviceEntry>()

    private val discoveredBle = LinkedHashMap<String, DiscoveredBle>()
    private var showAllBleDevices: Boolean = false
    private var activeScanCallback: ScanCallback? = null
    private var scanStopRunnable: Runnable? = null

    private val deviceCallback = object : MidiManager.DeviceCallback() {
        override fun onDeviceAdded(device: MidiDeviceInfo) {
            if (device.outputPortCount > 0) {
                openMidiDeviceInfo(device)
            }
        }

        override fun onDeviceRemoved(device: MidiDeviceInfo) {
            closeMidiDeviceById("midi_${device.id}")
            publishConnected()
        }
    }

    @Suppress("DEPRECATION")
    fun start() {
        val mm = midiManager ?: return
        runCatching {
            mm.registerDeviceCallback(deviceCallback, mainHandler)
            for (info in mm.devices) {
                if (info.outputPortCount > 0) {
                    openMidiDeviceInfo(info)
                }
            }
        }
        publishConnected()
    }

    fun setShowAllBleDevices(showAll: Boolean) {
        showAllBleDevices = showAll
        publishBleDiscovered()
    }

    @Suppress("DEPRECATION")
    fun refreshConnectedDevices() {
        val mm = midiManager
        if (mm == null) {
            onStatus("MIDI service not available on this device")
            return
        }
        runCatching {
            for (info in mm.devices) {
                if (info.outputPortCount > 0 && !openMidiDevices.containsKey("midi_${info.id}")) {
                    openMidiDeviceInfo(info)
                }
            }
        }
        publishConnected()
    }

    @SuppressLint("MissingPermission")
    fun startBluetoothMidiScan() {
        val adapter = bluetoothManager?.adapter
        if (adapter == null || !adapter.isEnabled) {
            onStatus("Turn on Bluetooth first, then tap Scan Bluetooth MIDI.")
            return
        }
        val scanner = adapter.bluetoothLeScanner
        if (scanner == null) {
            onStatus("Bluetooth LE scanner unavailable on this device.")
            return
        }

        stopBluetoothMidiScan()
        discoveredBle.clear()

        // Seed list with already-paired Bluetooth LE/Dual devices (e.g. paired SMC-PAD)
        runCatching {
            for (bonded in adapter.bondedDevices.orEmpty()) {
                val addr = bonded.address ?: continue
                val name = bonded.name?.takeIf { it.isNotBlank() } ?: "Bluetooth Device ($addr)"
                val lower = name.lowercase()
                val likelyMidi = MIDI_NAME_KEYWORDS.any { lower.contains(it) }
                if (bonded.type != BluetoothDevice.DEVICE_TYPE_CLASSIC || likelyMidi) {
                    discoveredBle[addr] = DiscoveredBle(
                        device = bonded,
                        name = name,
                        rssi = -50,
                        isLikelyMidi = likelyMidi,
                        hasMidiUuid = false,
                        isBonded = true
                    )
                }
            }
        }
        publishBleDiscovered()

        // Scan WITHOUT restrictive UUID filter so controllers like M-VAVE SMC-PAD that omit
        // the BLE-MIDI UUID from their advertisement packet are ALWAYS discovered!
        val settings = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
            .build()

        val cb = object : ScanCallback() {
            override fun onScanResult(callbackType: Int, result: ScanResult) {
                val dev = result.device ?: return
                val addr = dev.address ?: return
                val advName = result.scanRecord?.deviceName?.takeIf { it.isNotBlank() }
                val devName = runCatching { dev.name }.getOrNull()?.takeIf { it.isNotBlank() }
                val name = advName ?: devName ?: return // Skip completely unnamed background beacons

                val serviceUuids = result.scanRecord?.serviceUuids.orEmpty()
                val hasMidiUuid = serviceUuids.any { it == ParcelUuid(BLE_MIDI_SERVICE_UUID) }
                val lower = name.lowercase()
                val likelyMidi = hasMidiUuid || MIDI_NAME_KEYWORDS.any { lower.contains(it) }

                mainHandler.post {
                    val existing = discoveredBle[addr]
                    discoveredBle[addr] = DiscoveredBle(
                        device = dev,
                        name = name,
                        rssi = result.rssi,
                        isLikelyMidi = likelyMidi || (existing?.isLikelyMidi == true),
                        hasMidiUuid = hasMidiUuid || (existing?.hasMidiUuid == true),
                        isBonded = existing?.isBonded ?: false
                    )
                    publishBleDiscovered()
                }
            }

            override fun onScanFailed(errorCode: Int) {
                mainHandler.post {
                    onScanningChanged(false)
                    onStatus("Bluetooth scan failed (code $errorCode). Ensure Bluetooth & Location are on.")
                }
            }
        }

        activeScanCallback = cb
        val started = runCatching {
            scanner.startScan(null, settings, cb)
            true
        }.getOrElse { err ->
            onStatus("Bluetooth scan error: ${err.message ?: "permission required"}")
            false
        }

        if (started) {
            onScanningChanged(true)
            val stopTask = Runnable { stopBluetoothMidiScan() }
            scanStopRunnable = stopTask
            mainHandler.postDelayed(stopTask, 15_000L)
        }
    }

    @SuppressLint("MissingPermission")
    fun stopBluetoothMidiScan() {
        scanStopRunnable?.let { mainHandler.removeCallbacks(it) }
        scanStopRunnable = null
        val cb = activeScanCallback ?: return
        activeScanCallback = null
        runCatching { bluetoothManager?.adapter?.bluetoothLeScanner?.stopScan(cb) }
        onScanningChanged(false)
    }

    @SuppressLint("MissingPermission")
    fun connectBluetoothDevice(address: String) {
        val entry = discoveredBle[address]
        val btDevice = entry?.device ?: run {
            onStatus("Bluetooth MIDI device not found — tap Scan Bluetooth MIDI again.")
            return
        }
        val devName = entry.name
        val id = "bt_$address"

        if (openGattConnections.containsKey(id) || openMidiDevices.containsKey(id)) {
            disconnectDevice(id)
            onStatus("Disconnected $devName")
            return
        }

        stopBluetoothMidiScan()
        onStatus("Connecting Bluetooth MIDI: $devName...")

        // Connect directly via BLE GATT (works out-of-the-box with M-VAVE SMC-PAD & all BLE MIDI gear,
        // even without pairing first, and enables CONNECTION_PRIORITY_HIGH for low latency!)
        connectViaDirectGatt(id, devName, btDevice)
    }

    @SuppressLint("MissingPermission")
    private fun connectViaDirectGatt(id: String, devName: String, btDevice: BluetoothDevice) {
        val parser = BleMidiPacketParser(onNoteOn, onControlChange, onPitchBend, onTransport)

        val gattCallback = object : BluetoothGattCallback() {
            override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
                if (newState == BluetoothProfile.STATE_CONNECTED) {
                    runCatching { gatt.requestConnectionPriority(BluetoothGatt.CONNECTION_PRIORITY_HIGH) }
                    runCatching { gatt.requestMtu(128) }
                    mainHandler.postDelayed({ runCatching { gatt.discoverServices() } }, 250L)
                } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                    val wasConnected = connectedLabels.containsKey(id)
                    openGattConnections.remove(id)
                    connectedLabels.remove(id)
                    runCatching { gatt.close() }
                    mainHandler.post {
                        publishConnected()
                        publishBleDiscovered()
                        if (!wasConnected) {
                            // Fallback to Android system MidiManager.openBluetoothDevice
                            openViaAndroidMidiManagerFallback(id, devName, btDevice)
                        } else {
                            onStatus("Bluetooth MIDI disconnected: $devName")
                        }
                    }
                }
            }

            override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
                val midiService = gatt.getService(BLE_MIDI_SERVICE_UUID)
                val midiChar = midiService?.getCharacteristic(BLE_MIDI_CHAR_UUID)
                if (midiChar == null) {
                    openGattConnections.remove(id)
                    runCatching { gatt.disconnect(); gatt.close() }
                    mainHandler.post {
                        openViaAndroidMidiManagerFallback(id, devName, btDevice)
                    }
                    return
                }

                val notifSet = gatt.setCharacteristicNotification(midiChar, true)
                val cccd = midiChar.getDescriptor(CCCD_UUID)
                if (cccd != null) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        gatt.writeDescriptor(cccd, BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE)
                    } else {
                        @Suppress("DEPRECATION")
                        cccd.value = BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
                        @Suppress("DEPRECATION")
                        gatt.writeDescriptor(cccd)
                    }
                }

                if (notifSet) {
                    connectedLabels[id] = MidiDeviceEntry(
                        id = id,
                        name = devName,
                        isBluetooth = true,
                        connected = true,
                        detail = "Bluetooth LE MIDI (Direct Low-Latency)"
                    )
                    mainHandler.post {
                        publishConnected()
                        publishBleDiscovered()
                        onStatus("Connected Bluetooth MIDI: $devName — tap pads to play!")
                    }
                }
            }

            override fun onCharacteristicChanged(
                gatt: BluetoothGatt,
                characteristic: BluetoothGattCharacteristic,
                value: ByteArray
            ) {
                if (characteristic.uuid == BLE_MIDI_CHAR_UUID) {
                    parser.parsePacket(value)
                }
            }

            @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
            override fun onCharacteristicChanged(
                gatt: BluetoothGatt,
                characteristic: BluetoothGattCharacteristic
            ) {
                if (characteristic.uuid == BLE_MIDI_CHAR_UUID) {
                    val bytes = characteristic.value ?: return
                    parser.parsePacket(bytes)
                }
            }
        }

        val gatt = runCatching {
            btDevice.connectGatt(context, false, gattCallback, BluetoothDevice.TRANSPORT_LE)
        }.getOrNull()

        if (gatt != null) {
            openGattConnections[id] = gatt
        } else {
            openViaAndroidMidiManagerFallback(id, devName, btDevice)
        }
    }

    @SuppressLint("MissingPermission")
    private fun openViaAndroidMidiManagerFallback(id: String, devName: String, btDevice: BluetoothDevice) {
        val mm = midiManager
        if (mm == null) {
            onStatus("Could not connect BLE MIDI to $devName")
            return
        }
        mm.openBluetoothDevice(btDevice, { midiDevice ->
            if (midiDevice == null) {
                onStatus("No BLE-MIDI service found on $devName. Make sure controller is in BT MIDI mode.")
                return@openBluetoothDevice
            }
            attachMidiDevice(id, devName, isBluetooth = true, midiDevice = midiDevice)
            onStatus("Connected Bluetooth MIDI: $devName")
            publishConnected()
            publishBleDiscovered()
        }, mainHandler)
    }

    @SuppressLint("MissingPermission")
    fun disconnectDevice(id: String) {
        openGattConnections.remove(id)?.let { gatt ->
            runCatching {
                gatt.disconnect()
                gatt.close()
            }
        }
        closeMidiDeviceById(id)
        connectedLabels.remove(id)
        publishConnected()
        publishBleDiscovered()
    }

    @SuppressLint("MissingPermission")
    fun close() {
        stopBluetoothMidiScan()
        runCatching { midiManager?.unregisterDeviceCallback(deviceCallback) }
        for (id in openGattConnections.keys.toList()) {
            openGattConnections.remove(id)?.let { runCatching { it.disconnect(); it.close() } }
        }
        for (id in openMidiDevices.keys.toList()) {
            closeMidiDeviceById(id)
        }
        connectedLabels.clear()
    }

    private fun openMidiDeviceInfo(info: MidiDeviceInfo) {
        val mm = midiManager ?: return
        val id = "midi_${info.id}"
        if (openMidiDevices.containsKey(id)) return

        val props = info.properties
        val name = props.getString(MidiDeviceInfo.PROPERTY_NAME)
            ?: props.getString(MidiDeviceInfo.PROPERTY_PRODUCT)
            ?: "MIDI Device ${info.id}"
        val isBt = info.type == MidiDeviceInfo.TYPE_BLUETOOTH

        mm.openDevice(info, { midiDevice ->
            if (midiDevice != null) {
                attachMidiDevice(id, name, isBluetooth = isBt, midiDevice = midiDevice)
                publishConnected()
            }
        }, mainHandler)
    }

    private fun attachMidiDevice(id: String, name: String, isBluetooth: Boolean, midiDevice: MidiDevice) {
        val ports = mutableListOf<MidiOutputPort>()
        val portCount = midiDevice.info?.outputPortCount ?: 1
        for (p in 0 until portCount) {
            val outPort = midiDevice.openOutputPort(p)
            if (outPort != null) {
                outPort.connect(MidiNoteReceiver(onNoteOn, onControlChange, onPitchBend, onTransport))
                ports.add(outPort)
            }
        }
        openMidiDevices[id] = midiDevice
        openOutputPorts[id] = ports
        connectedLabels[id] = MidiDeviceEntry(
            id = id,
            name = name,
            isBluetooth = isBluetooth,
            connected = true,
            detail = if (isBluetooth) "Bluetooth LE MIDI" else "USB / System MIDI"
        )
    }

    private fun closeMidiDeviceById(id: String) {
        openOutputPorts.remove(id)?.forEach { runCatching { it.close() } }
        openMidiDevices.remove(id)?.let { runCatching { it.close() } }
        connectedLabels.remove(id)
    }

    private fun publishConnected() {
        onConnectedDevicesChanged(connectedLabels.values.toList())
    }

    private fun publishBleDiscovered() {
        val filtered = discoveredBle.values
            .filter { showAllBleDevices || it.isLikelyMidi || it.isBonded }
            .sortedWith(
                compareByDescending<DiscoveredBle> { connectedLabels.containsKey("bt_${it.device.address}") }
                    .thenByDescending { it.hasMidiUuid }
                    .thenByDescending { it.isLikelyMidi }
                    .thenByDescending { it.rssi }
            )
            .map { d ->
                val addr = d.device.address
                val tag = when {
                    d.hasMidiUuid -> "BLE MIDI · ${d.rssi} dBm"
                    d.isLikelyMidi -> "MIDI Controller · ${d.rssi} dBm"
                    d.isBonded -> "Paired Bluetooth · Tap to connect"
                    else -> "Bluetooth LE · ${d.rssi} dBm"
                }
                MidiDeviceEntry(
                    id = addr,
                    name = d.name,
                    isBluetooth = true,
                    connected = connectedLabels.containsKey("bt_$addr"),
                    detail = tag
                )
            }
        onBleDevicesChanged(filtered)
    }

    private class MidiNoteReceiver(
        private val onNoteOn: (channel: Int, note: Int, velocity: Float) -> Unit,
        private val onControlChange: (channel: Int, cc: Int, value: Float) -> Unit,
        private val onPitchBend: (channel: Int, value: Float) -> Unit,
        private val onTransport: (com.cowdrums.model.MidiTransportAction) -> Unit
    ) : MidiReceiver() {
        private var runningStatus = 0

        override fun onSend(msg: ByteArray, offset: Int, count: Int, timestamp: Long) {
            var i = offset
            val end = (offset + count).coerceAtMost(msg.size)
            while (i < end) {
                val b = msg[i].toInt() and 0xFF
                if (b >= 0xF8) {
                    com.cowdrums.model.MidiTransportDecoder.decodeRealtime(b)?.let(onTransport)
                    i++
                    continue
                }
                if (b >= 0x80) {
                    runningStatus = b
                    i++
                    if (b == 0xF0) {
                        val sysEx = ArrayList<Int>(12)
                        sysEx.add(0xF0)
                        while (i < end && (msg[i].toInt() and 0xFF) != 0xF7) {
                            if (sysEx.size < 32) sysEx.add(msg[i].toInt() and 0xFF)
                            i++
                        }
                        if (i < end) i++
                        com.cowdrums.model.MidiTransportDecoder.decodeMmcSysEx(sysEx)?.let(onTransport)
                        runningStatus = 0
                        continue
                    } else if (b == 0xF1 || b == 0xF3) {
                        i++
                        continue
                    } else if (b == 0xF2) {
                        i += 2
                        continue
                    } else if (b >= 0xF4) {
                        continue
                    }
                }
                val statusType = runningStatus and 0xF0
                val channel = runningStatus and 0x0F
                when (statusType) {
                    0x90 -> {
                        if (i + 1 >= end) break
                        val note = msg[i].toInt() and 0x7F
                        val vel = msg[i + 1].toInt() and 0x7F
                        i += 2
                        if (vel > 0) {
                            onNoteOn(channel, note, (vel / 127f).coerceIn(0.05f, 1.0f))
                        }
                    }
                    0xB0 -> {
                        if (i + 1 >= end) break
                        val cc = msg[i].toInt() and 0x7F
                        val value = msg[i + 1].toInt() and 0x7F
                        i += 2
                        onControlChange(channel, cc, (value / 127f).coerceIn(0f, 1f))
                    }
                    0xE0 -> {
                        if (i + 1 >= end) break
                        val lsb = msg[i].toInt() and 0x7F
                        val msb = msg[i + 1].toInt() and 0x7F
                        i += 2
                        val bend14 = (msb shl 7) or lsb
                        onPitchBend(channel, (bend14 / 16383f).coerceIn(0f, 1f))
                    }
                    0x80, 0xA0 -> i += 2
                    0xC0, 0xD0 -> i += 1
                    else -> i++
                }
            }
        }
    }
}
