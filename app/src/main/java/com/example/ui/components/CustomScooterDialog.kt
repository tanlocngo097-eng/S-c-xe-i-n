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
import com.example.data.BatteryChemistry
import com.example.ui.i18n.appStrings

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomScooterDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, capacityWh: Int, chargerWatts: Int, chemistry: BatteryChemistry) -> Unit
) {
    val s = appStrings
    var name by remember { mutableStateOf("") }
    var capacityText by remember { mutableStateOf("2400") }
    var chargerText by remember { mutableStateOf("400") }
    var chemistry by remember { mutableStateOf(BatteryChemistry.LITHIUM_ION) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = s.customDialogTitle,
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
                    label = { Text(s.customNameLabel) },
                    placeholder = { Text(s.customNameHint) },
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
                        label = { Text(s.customCapacityLabel) },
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
                        label = { Text(s.customChargerLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("custom_scooter_charger_input")
                    )
                }

                Text(
                    text = s.customChemistryLabel,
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
                            label = { Text(item.shortName(s.language)) }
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
                        name.isBlank() -> errorMessage = s.customNameError
                        cap !in 200..20000 -> errorMessage = s.customCapacityError
                        watts !in 50..5000 -> errorMessage = s.customChargerError
                        else -> {
                            onSave(name.trim(), cap, watts, chemistry)
                            onDismiss()
                        }
                    }
                },
                modifier = Modifier.testTag("save_custom_scooter_button")
            ) {
                Text(s.customSaveAction)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(s.cancelAction)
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
    val s = appStrings
    var wattsText by remember { mutableStateOf(currentWatts.toString()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.chargerDialogTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = s.chargerDialogSubtitle(defaultWatts),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = wattsText,
                    onValueChange = { input ->
                        wattsText = input.filter { it.isDigit() }.take(4)
                        errorMessage = null
                    },
                    label = { Text(s.chargerPowerLabel) },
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
                        errorMessage = s.chargerPowerError
                    } else {
                        onConfirm(watts)
                        onDismiss()
                    }
                }
            ) {
                Text(s.applyAction)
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
                    Text(s.defaultWattsAction(defaultWatts))
                }
                TextButton(onClick = onDismiss) {
                    Text(s.cancelAction)
                }
            }
        }
    )
}
