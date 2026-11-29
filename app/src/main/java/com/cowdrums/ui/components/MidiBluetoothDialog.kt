package com.cowdrums.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.BluetoothSearching
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Piano
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.cowdrums.model.MidiDeviceEntry
import com.cowdrums.ui.theme.CowColors

@Composable
fun MidiBluetoothDialog(
    connectedDevices: List<MidiDeviceEntry>,
    bleDevices: List<MidiDeviceEntry>,
    isScanning: Boolean,
    showAllBleDevices: Boolean,
    lastMidiActivity: String?,
    onScanBluetooth: () -> Unit,
    onStopScan: () -> Unit,
    onToggleShowAllBle: (Boolean) -> Unit,
    onRefreshUsb: () -> Unit,
    onConnectBleDevice: (String) -> Unit,
    onDisconnectDevice: (String) -> Unit,
    onApplySmcPadMap: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = CowColors.SurfacePanel,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CowColors.BorderSubtle, RoundedCornerShape(10.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Bluetooth,
                        contentDescription = "Bluetooth MIDI",
                        tint = CowColors.AccentOrange,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Bluetooth & USB MIDI",
                        color = CowColors.TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = CowColors.TextSecondary)
                    }
                }

                // Scan Bluetooth MIDI + Refresh USB MIDI buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1.3f)
                            .clip(RoundedCornerShape(6.dp))
                            .background(CowColors.AccentOrange)
                            .clickable { if (isScanning) onStopScan() else onScanBluetooth() }
                            .padding(vertical = 8.dp, horizontal = 10.dp)
                    ) {
                        Icon(
                            imageVector = if (isScanning) Icons.AutoMirrored.Filled.BluetoothSearching else Icons.Default.Bluetooth,
                            contentDescription = "Scan BLE MIDI",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isScanning) "Scanning..." else "Scan Bluetooth MIDI",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(0.8f)
                            .clip(RoundedCornerShape(6.dp))
                            .background(CowColors.SurfaceCard)
                            .border(1.dp, CowColors.BorderSubtle, RoundedCornerShape(6.dp))
                            .clickable { onRefreshUsb() }
                            .padding(vertical = 8.dp, horizontal = 8.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh USB", tint = CowColors.TextPrimary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("USB", color = CowColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }

                // Quick M-VAVE SMC-PAD preset button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(CowColors.SurfaceCard)
                        .border(1.dp, CowColors.BorderSubtle, RoundedCornerShape(6.dp))
                        .clickable { onApplySmcPadMap() }
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Icon(Icons.Default.GridView, contentDescription = null, tint = CowColors.AccentOrange, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Apply M-VAVE SMC-PAD / GM Pad Map",
                            color = CowColors.TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Maps pads 1–16 (notes 36–51) to CowDrums pads (or long-press any pad for MIDI Learn)",
                            color = CowColors.TextMuted,
                            fontSize = 10.5.sp
                        )
                    }
                }

                // Live MIDI activity monitor
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(CowColors.SurfaceCard)
                        .border(1.dp, CowColors.BorderSubtle, RoundedCornerShape(6.dp))
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = if (lastMidiActivity != null) "Last MIDI Input: $lastMidiActivity"
                        else "Turn on M-VAVE SMC-PAD (BT mode) and tap Scan Bluetooth MIDI.",
                        color = if (lastMidiActivity != null) CowColors.AccentOrange else CowColors.TextMuted,
                        fontSize = 11.5.sp
                    )
                }

                HorizontalDivider(color = CowColors.BorderSubtle)

                if (connectedDevices.isNotEmpty()) {
                    Text(
                        text = "Connected Controllers",
                        color = CowColors.TextSecondary,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        connectedDevices.forEach { dev ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(CowColors.AccentOrange.copy(alpha = 0.16f))
                                    .border(1.dp, CowColors.AccentOrange, RoundedCornerShape(6.dp))
                                    .clickable { onDisconnectDevice(dev.id) }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (dev.isBluetooth) Icons.Default.Bluetooth else Icons.Default.Piano,
                                    contentDescription = null,
                                    tint = CowColors.AccentOrange,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = dev.name,
                                        color = CowColors.TextPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(text = dev.detail, color = CowColors.TextMuted, fontSize = 11.sp)
                                }
                                Text("DISCONNECT", color = CowColors.AccentOrange, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isScanning) "Scanning Nearby BLE MIDI..." else "Bluetooth LE Devices",
                        color = CowColors.TextSecondary,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Checkbox(
                        checked = showAllBleDevices,
                        onCheckedChange = onToggleShowAllBle,
                        colors = CheckboxDefaults.colors(
                            checkedColor = CowColors.AccentOrange,
                            uncheckedColor = CowColors.TextSecondary
                        ),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Show all",
                        color = CowColors.TextMuted,
                        fontSize = 11.sp,
                        modifier = Modifier.clickable { onToggleShowAllBle(!showAllBleDevices) }
                    )
                }

                if (bleDevices.isEmpty()) {
                    Text(
                        text = "Power on your M-VAVE SMC-PAD (make sure BT LED is blinking) and tap \"Scan Bluetooth MIDI\". Tap \"Show all\" if your controller uses a custom Bluetooth name.",
                        color = CowColors.TextMuted,
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 190.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        items(bleDevices, key = { it.id }) { dev ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(CowColors.SurfaceCard)
                                    .border(
                                        1.dp,
                                        if (dev.connected) CowColors.AccentOrange else CowColors.BorderSubtle,
                                        RoundedCornerShape(6.dp)
                                    )
                                    .clickable { onConnectBleDevice(dev.id) }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Bluetooth,
                                    contentDescription = null,
                                    tint = if (dev.connected) CowColors.AccentOrange else CowColors.TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = dev.name,
                                        color = CowColors.TextPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(text = dev.detail, color = CowColors.TextMuted, fontSize = 11.sp)
                                }
                                Text(
                                    text = if (dev.connected) "CONNECTED" else "CONNECT",
                                    color = if (dev.connected) CowColors.AccentOrange else CowColors.TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
