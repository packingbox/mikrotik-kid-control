package com.example.kidcontrol.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.kidcontrol.domain.model.KidDevice
import com.example.kidcontrol.domain.model.KidUserState

@Composable
fun KidUserCard(
    user: KidUserState,
    isBusy: Boolean,
    onToggleScheduleEnabled: (Boolean) -> Unit,
    onBlockNow: () -> Unit,
    onResumeNow: () -> Unit,
    onOpenTempAllow: () -> Unit,
    onEditSchedule: () -> Unit
) {
    val isRestricted = user.isPaused || user.isBlocked
    val statusText = when {
        user.activeTempAllow != null -> "临时放行中"
        user.isDisabled -> "计划已停用"
        user.isPaused -> "已手动暂停"
        user.isBlocked -> "计划封锁中"
        else -> "正常联网"
    }
    val statusColor = when {
        user.activeTempAllow != null -> Color(0xFFEF6C00)
        user.isDisabled -> MaterialTheme.colorScheme.outline
        isRestricted -> MaterialTheme.colorScheme.error
        else -> Color(0xFF2E7D32)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = user.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Surface(
                        color = statusColor.copy(alpha = 0.12f),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = statusText,
                            color = statusColor,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "计划",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Switch(
                        checked = !user.isDisabled,
                        enabled = !isBusy,
                        onCheckedChange = onToggleScheduleEnabled
                    )
                }
            }

            user.activeTempAllow?.let { temp ->
                AssistChip(
                    onClick = onOpenTempAllow,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    label = {
                        val countdown = temp.remainingSeconds?.let(::formatSeconds) ?: temp.nextRunRaw
                        Text("自动恢复倒计时：$countdown")
                    }
                )
            }

            if (user.devices.isNotEmpty()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    user.devices.forEach { device ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Devices,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.padding(end = 8.dp)) {
                                    Text(
                                        text = device.displayName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = formatDeviceSubtitle(device),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Text(
                                text = when {
                                    device.isBlocked -> "已阻断"
                                    device.isIdle -> "空闲"
                                    else -> "在线"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (device.isBlocked) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onOpenTempAllow,
                    enabled = !isBusy,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("临时放行")
                }

                if (user.isPaused || user.activeTempAllow != null) {
                    if (user.activeTempAllow != null) {
                        FilledTonalButton(
                            onClick = onBlockNow,
                            enabled = !isBusy,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("提前封锁")
                        }
                    } else {
                        FilledTonalButton(
                            onClick = onResumeNow,
                            enabled = !isBusy,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("恢复联网")
                        }
                    }
                } else {
                    FilledTonalButton(
                        onClick = onBlockNow,
                        enabled = !isBusy,
                        colors = ButtonDefaults.filledTonalButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("立即封锁")
                    }
                }
            }

            OutlinedButton(
                onClick = onEditSchedule,
                enabled = !isBusy,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("查看 / 编辑使用计划")
            }
        }
    }
}

private fun formatDeviceSubtitle(device: KidDevice): String {
    val addresses = device.ipAddress
        .split(",")
        .map { it.trim() }
        .filter { it.isNotBlank() }

    val ipv4 = addresses.filterNot { it.contains(":") }
    val ipv6Count = addresses.count { it.contains(":") }

    val parts = buildList {
        when {
            ipv4.isNotEmpty() -> {
                add(ipv4.first())
                if (ipv6Count > 0) add("IPv6×$ipv6Count")
            }
            ipv6Count > 0 -> {
                add("IPv6×$ipv6Count")
            }
        }
        if (device.macAddress.isNotBlank()) {
            add(device.macAddress)
        }
    }
    return parts.joinToString(" · ")
}

private fun formatSeconds(totalSeconds: Long): String {
    val s = totalSeconds.coerceAtLeast(0L)
    val h = s / 3600
    val m = (s % 3600) / 60
    val sec = s % 60
    return if (h > 0) {
        String.format("%02d:%02d:%02d", h, m, sec)
    } else {
        String.format("%02d:%02d", m, sec)
    }
}
