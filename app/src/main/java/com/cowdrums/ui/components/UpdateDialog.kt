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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.SystemUpdateAlt
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.cowdrums.ui.theme.CowColors
import com.cowdrums.update.ReleaseUpdateInfo

@Composable
fun UpdateDialog(
    currentVersion: String,
    updateInfo: ReleaseUpdateInfo,
    isDownloading: Boolean,
    downloadProgress: Float,
    downloadDetail: String?,
    autoCheckEnabled: Boolean,
    onToggleAutoCheck: (Boolean) -> Unit,
    onDownloadAndInstall: () -> Unit,
    onSkipVersion: () -> Unit,
    onOpenReleasePage: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = { if (!isDownloading) onDismiss() }) {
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
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.SystemUpdateAlt,
                        contentDescription = "Update Available",
                        tint = CowColors.AccentOrange,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = com.cowdrums.i18n.AppStrings.updateAvailable,
                            color = CowColors.TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "v$currentVersion  →  v${updateInfo.version}",
                            color = CowColors.AccentOrange,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (!isDownloading) {
                        IconButton(onClick = onDismiss, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = CowColors.TextSecondary)
                        }
                    }
                }

                HorizontalDivider(color = CowColors.BorderSubtle)

                if (updateInfo.notes.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 160.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(CowColors.SurfaceCard)
                            .border(1.dp, CowColors.BorderSubtle, RoundedCornerShape(6.dp))
                            .padding(10.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = updateInfo.notes.trim(),
                            color = CowColors.TextSecondary,
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        )
                    }
                }

                if (updateInfo.assetName != null) {
                    val mb = updateInfo.assetSizeBytes / (1024.0 * 1024.0)
                    Text(
                        text = if (mb > 0.1) "Package: ${updateInfo.assetName} (${"%.1f".format(mb)} MB)"
                        else "Package: ${updateInfo.assetName}",
                        color = CowColors.TextMuted,
                        fontSize = 11.5.sp
                    )
                }

                if (isDownloading) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        LinearProgressIndicator(
                            progress = { downloadProgress.coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                            color = CowColors.AccentOrange,
                            trackColor = CowColors.SurfaceCard
                        )
                        Text(
                            text = downloadDetail ?: "Downloading update...",
                            color = CowColors.AccentOrange,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Checkbox(
                            checked = autoCheckEnabled,
                            onCheckedChange = onToggleAutoCheck,
                            colors = CheckboxDefaults.colors(
                                checkedColor = CowColors.AccentOrange,
                                uncheckedColor = CowColors.TextSecondary
                            )
                        )
                        Text(
                            text = com.cowdrums.i18n.AppStrings.autoCheckStartup,
                            color = CowColors.TextSecondary,
                            fontSize = 12.sp
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = onSkipVersion) {
                            Text(com.cowdrums.i18n.AppStrings.skip, color = CowColors.TextMuted, fontSize = 12.sp)
                        }
                        TextButton(onClick = onOpenReleasePage) {
                            Text("GitHub", color = CowColors.TextSecondary, fontSize = 12.sp)
                        }
                        Spacer(Modifier.weight(1f))
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(CowColors.AccentOrange)
                                .clickable { onDownloadAndInstall() }
                                .padding(horizontal = 14.dp, vertical = 9.dp)
                        ) {
                            Text(
                                text = if (updateInfo.downloadUrl != null) com.cowdrums.i18n.AppStrings.downloadAndInstall else com.cowdrums.i18n.AppStrings.openDownload,
                                color = CowColors.OnAccent,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
