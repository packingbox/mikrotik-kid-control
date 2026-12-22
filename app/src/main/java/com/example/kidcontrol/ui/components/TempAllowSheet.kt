package com.example.kidcontrol.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TempAllowSheet(
    userName: String,
    onDismiss: () -> Unit,
    onConfirmMinutes: (Int) -> Unit
) {
    var customInput by remember { mutableStateOf("20") }
    val presetMinutes = listOf(15, 30, 60, 120)

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "临时放行：$userName",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "将在路由器端创建一次性定时任务，到期自动恢复封锁，关闭手机也不受影响。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                presetMinutes.forEach { min ->
                    FilledTonalButton(
                        onClick = { onConfirmMinutes(min) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (min >= 60) "${min / 60}小时" else "${min}分")
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = customInput,
                    onValueChange = { text -> customInput = text.filter { it.isDigit() }.take(4) },
                    label = { Text("自定义分钟 (1–1440)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        val minutes = customInput.toIntOrNull()
                        if (minutes != null && minutes in 1..1440) {
                            onConfirmMinutes(minutes)
                        }
                    },
                    enabled = (customInput.toIntOrNull() ?: 0) in 1..1440,
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Text("放行")
                }
            }
        }
    }
}
