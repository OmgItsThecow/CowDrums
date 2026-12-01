package com.cowdrums.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.BluetoothSearching
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.cowdrums.i18n.AppStrings
import com.cowdrums.model.MidiControllerProfiles
import com.cowdrums.model.MidiDeviceEntry
import com.cowdrums.ui.theme.CowColors
import kotlinx.coroutines.flow.StateFlow

@Composable
fun MidiBluetoothDialog(
    connectedDevices: List<MidiDeviceEntry>,
    bleDevices: List<MidiDeviceEntry>,
    isScanning: Boolean,
    showAllBleDevices: Boolean,
    selectedProfileId: String,
    midiActivityFlow: StateFlow<String?>,
    onScanBluetooth: () -> Unit,
    onStopScan: () -> Unit,
    onToggleShowAllBle: (Boolean) -> Unit,
    onRefreshUsb: () -> Unit,
    onConnectBleDevice: (String) -> Unit,
    onDisconnectDevice: (String) -> Unit,
    onApplyProfile: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedBrand by remember { mutableStateOf("M-VAVE") }
    val brandProfiles = MidiControllerProfiles.forBrand(selectedBrand)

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
                verticalArrangement = Arrangement.spacedBy(8.dp)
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
                        text = AppStrings.btMidiTitle,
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
                            tint = CowColors.OnAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isScanning) AppStrings.scanning else AppStrings.scanBtMidi,
                            color = CowColors.OnAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(0.7f)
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

                // Controller Profiles by Brand (M-VAVE, Akai, Korg, CME, Yamaha, Roland, Generic)
                Text(
                    text = AppStrings.controllerProfilesHeader,
                    color = CowColors.TextSecondary,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MidiControllerProfiles.BRANDS.forEach { brand ->
                        val active = brand == selectedBrand
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (active) CowColors.AccentOrange else CowColors.SurfaceCard)
                                .border(
                                    1.dp,
                                    if (active) CowColors.AccentOrange else CowColors.BorderSubtle,
                                    RoundedCornerShape(6.dp)
                                )
                                .clickable { selectedBrand = brand }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = brand,
                                color = if (active) CowColors.OnAccent else CowColors.TextSecondary,
                                fontSize = 11.5.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    brandProfiles.forEach { profile ->
                        val isSelected = profile.id == selectedProfileId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSelected) CowColors.AccentOrange.copy(alpha = 0.16f) else CowColors.SurfaceCard)
                                .border(
                                    1.dp,
                                    if (isSelected) CowColors.AccentOrange else CowColors.BorderSubtle,
                                    RoundedCornerShape(6.dp)
                                )
                                .clickable { onApplyProfile(profile.id) }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${profile.brand} ${profile.model}",
                                    color = CowColors.TextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = if (AppStrings.isEs) profile.hardwareSummaryEs else profile.hardwareSummaryEn,
                                    color = CowColors.AccentCyan,
                                    fontSize = 10.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (AppStrings.isEs) profile.pairingHintEs else profile.pairingHintEn,
                                    color = CowColors.TextMuted,
                                    fontSize = 10.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = AppStrings.applyProfile.uppercase(),
                                color = CowColors.AccentOrange,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Live MIDI activity monitor
                MidiActivityMonitorBox(midiActivityFlow)

                HorizontalDivider(color = CowColors.BorderSubtle)

                if (connectedDevices.isNotEmpty()) {
                    Text(
                        text = AppStrings.connectedControllers,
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
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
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
                                Text(AppStrings.disconnect, color = CowColors.AccentOrange, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isScanning) AppStrings.scanning else AppStrings.btDevicesHeader,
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
                        text = AppStrings.showAll,
                        color = CowColors.TextMuted,
                        fontSize = 11.sp,
                        modifier = Modifier.clickable { onToggleShowAllBle(!showAllBleDevices) }
                    )
                }

                if (bleDevices.isNotEmpty()) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 150.dp),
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
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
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
                                    text = if (dev.connected) AppStrings.connected else AppStrings.connect,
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

@Composable
private fun MidiActivityMonitorBox(midiActivityFlow: StateFlow<String?>) {
    val lastMidiActivity by midiActivityFlow.collectAsState()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(CowColors.SurfaceCard)
            .border(1.dp, CowColors.BorderSubtle, RoundedCornerShape(6.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = if (lastMidiActivity != null) "${AppStrings.lastMidiInput}: $lastMidiActivity"
            else AppStrings.hitPadToTest,
            color = if (lastMidiActivity != null) CowColors.AccentGreen else CowColors.TextMuted,
            fontSize = 11.5.sp
        )
    }
}
