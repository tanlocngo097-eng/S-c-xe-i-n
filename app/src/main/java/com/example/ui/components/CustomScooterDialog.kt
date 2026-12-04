package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BatteryChemistry

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomScooterDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, capacityWh: Int, chargerWatts: Int, chemistry: BatteryChemistry) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var capacityText by remember { mutableStateOf("2400") }
    var chargerText by remember { mutableStateOf("400") }
    var chemistry by remember { mutableStateOf(BatteryChemistry.LITHIUM_ION) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.custom_dialog_title),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorMessage = null
                    },
                    label = { Text(stringResource(R.string.custom_name_label)) },
                    placeholder = { Text("VD: Dat Bike Weaver 200") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_scooter_name_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = capacityText,
                        onValueChange = { input ->
                            capacityText = input.filter { it.isDigit() }.take(5)
                            errorMessage = null
                        },
                        label = { Text(stringResource(R.string.custom_capacity_label)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("custom_scooter_capacity_input")
                    )

                    OutlinedTextField(
                        value = chargerText,
                        onValueChange = { input ->
                            chargerText = input.filter { it.isDigit() }.take(4)
                            errorMessage = null
                        },
                        label = { Text(stringResource(R.string.custom_charger_label)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("custom_scooter_charger_input")
                    )
                }

                Text(
                    text = stringResource(R.string.custom_chemistry_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    BatteryChemistry.entries.forEach { item ->
                        FilterChip(
                            selected = chemistry == item,
                            onClick = { chemistry = item },
                            label = { Text(item.shortLabel) }
                        )
                    }
                }

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cap = capacityText.toIntOrNull() ?: 0
                    val watts = chargerText.toIntOrNull() ?: 0
                    when {
                        name.isBlank() -> errorMessage = "Vui lòng nhập tên xe."
                        cap !in 200..20000 -> errorMessage = "Dung lượng pin hợp lệ từ 200 – 20.000 Wh."
                        watts !in 50..5000 -> errorMessage = "Công suất sạc hợp lệ từ 50 – 5.000 W."
                        else -> {
                            onSave(name.trim(), cap, watts, chemistry)
                            onDismiss()
                        }
                    }
                },
                modifier = Modifier.testTag("save_custom_scooter_button")
            ) {
                Text(stringResource(R.string.save_action))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel_action))
            }
        }
    )
}

@Composable
fun CustomChargerPowerDialog(
    currentWatts: Int,
    defaultWatts: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
    onResetDefault: () -> Unit
) {
    var wattsText by remember { mutableStateOf(currentWatts.toString()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Điều chỉnh công suất sạc") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Mặc định của hãng là ${defaultWatts}W. Nhập công suất bộ sạc thực tế bạn đang cắm (W):",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = wattsText,
                    onValueChange = { input ->
                        wattsText = input.filter { it.isDigit() }.take(4)
                        errorMessage = null
                    },
                    label = { Text("Công suất (W)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorMessage != null) {
                    Text(
                        text = errorMessage.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val watts = wattsText.toIntOrNull() ?: 0
                    if (watts !in 50..5000) {
                        errorMessage = "Nhập công suất từ 50W đến 5.000W."
                    } else {
                        onConfirm(watts)
                        onDismiss()
                    }
                }
            ) {
                Text("Áp dụng")
            }
        },
        dismissButton = {
            Row {
                TextButton(
                    onClick = {
                        onResetDefault()
                        onDismiss()
                    }
                ) {
                    Text("Mặc định (${defaultWatts}W)")
                }
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.cancel_action))
                }
            }
        }
    )
}
