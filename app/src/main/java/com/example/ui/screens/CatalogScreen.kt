package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ElectricScooter
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BatteryChemistry
import com.example.data.ChargingEstimator
import com.example.data.ElectricScooter
import com.example.data.EvBrand
import com.example.ui.ChargingUiState
import com.example.ui.components.CustomScooterDialog
import java.text.Normalizer
import java.util.Locale

private val COMBINING_MARKS_REGEX = Regex("\\p{InCombiningDiacriticalMarks}+")

private fun normalizeVietnamese(input: String): String {
    val decomposed = Normalizer.normalize(input.lowercase(Locale.ROOT), Normalizer.Form.NFD)
    return COMBINING_MARKS_REGEX.replace(decomposed, "")
        .replace('đ', 'd')
}

@Composable
fun CatalogScreen(
    uiState: ChargingUiState,
    onBackClick: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onBrandFilterChange: (EvBrand?) -> Unit,
    onSelectScooter: (ElectricScooter) -> Unit,
    onAddCustomScooter: (name: String, capacityWh: Int, chargerWatts: Int, chemistry: BatteryChemistry) -> Unit,
    onDeleteCustomScooter: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var studentOnly by remember { mutableStateOf(false) }
    var ebikeOnly by remember { mutableStateOf(false) }

    val filteredScooters = remember(
        uiState.allScooters,
        uiState.searchQuery,
        uiState.selectedBrandFilter,
        studentOnly,
        ebikeOnly
    ) {
        val rawQuery = normalizeVietnamese(uiState.searchQuery.trim())
        uiState.allScooters.filter { scooter ->
            val matchesBrand = uiState.selectedBrandFilter == null ||
                scooter.brand == uiState.selectedBrandFilter
            val matchesStudent = !studentOnly || scooter.isStudent16Plus
            val matchesEbike = !ebikeOnly || scooter.isEbike
            val matchesQuery = rawQuery.isEmpty() || run {
                val searchable = buildString {
                    append(scooter.name)
                    append(' ')
                    append(scooter.brand.displayName)
                    append(' ')
                    append(scooter.voltageSpec)
                    append(' ')
                    append(scooter.chemistry.shortLabel)
                    append(' ')
                    append(scooter.defaultChargerWatts)
                    append("w ")
                    scooter.optionalFastChargerWatts?.let { append("${it}w ") }
                    if (scooter.isStudent16Plus) append("hoc sinh 16+ khong can bang ")
                    if (scooter.isEbike) append("xe dap dien tro luc ebike ")
                }
                normalizeVietnamese(searchable).contains(rawQuery)
            }
            matchesBrand && matchesStudent && matchesEbike && matchesQuery
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 16.dp, top = 8.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("catalog_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Quay lại"
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.nav_catalog),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${filteredScooters.size} dòng xe & bộ sạc tại Việt Nam",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text(stringResource(R.string.catalog_search_hint)) },
                    leadingIcon = {
                        Icon(imageVector = Icons.Filled.Search, contentDescription = null)
                    },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Filled.Clear,
                                    contentDescription = "Xóa tìm kiếm"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp)
                        .testTag("catalog_search_input")
                )

                LazyRow(
                    contentPadding = PaddingValues(start = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = uiState.selectedBrandFilter == null && !studentOnly && !ebikeOnly,
                            onClick = {
                                studentOnly = false
                                ebikeOnly = false
                                onBrandFilterChange(null)
                            },
                            label = { Text(stringResource(R.string.brand_all)) }
                        )
                    }
                    item {
                        FilterChip(
                            selected = ebikeOnly,
                            onClick = { ebikeOnly = !ebikeOnly },
                            label = { Text("Xe đạp điện") },
                            modifier = Modifier.testTag("filter_ebike")
                        )
                    }
                    item {
                        FilterChip(
                            selected = studentOnly,
                            onClick = { studentOnly = !studentOnly },
                            label = { Text("Học sinh 16+") },
                            modifier = Modifier.testTag("filter_student_16_plus")
                        )
                    }
                    items(EvBrand.entries) { brand ->
                        FilterChip(
                            selected = uiState.selectedBrandFilter == brand,
                            onClick = {
                                onBrandFilterChange(
                                    if (uiState.selectedBrandFilter == brand) null else brand
                                )
                            },
                            label = { Text(brand.displayName) }
                        )
                    }
                }
            }

            if (filteredScooters.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ElectricScooter,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(56.dp)
                        )
                        Text(
                            text = stringResource(R.string.catalog_empty_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.catalog_empty_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 4.dp,
                        bottom = 96.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredScooters, key = { it.id }) { scooter ->
                        ScooterCatalogCard(
                            scooter = scooter,
                            isSelected = scooter.id == uiState.selectedScooter.id,
                            onClick = { onSelectScooter(scooter) },
                            onDeleteClick = if (scooter.isCustom) {
                                { onDeleteCustomScooter(scooter.id) }
                            } else {
                                null
                            }
                        )
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = { showAddDialog = true },
            icon = { Icon(imageVector = Icons.Filled.Add, contentDescription = null) },
            text = { Text(stringResource(R.string.catalog_add_custom)) },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_custom_scooter_fab")
        )
    }

    if (showAddDialog) {
        CustomScooterDialog(
            onDismiss = { showAddDialog = false },
            onSave = onAddCustomScooter
        )
    }
}

@Composable
private fun ScooterCatalogCard(
    scooter: ElectricScooter,
    isSelected: Boolean,
    onClick: () -> Unit,
    onDeleteClick: (() -> Unit)?
) {
    val highlightPill = remember(scooter) {
        when {
            scooter.isEbike && scooter.dualBatteryConfig != null -> "Xe đạp điện · 2 pin"
            scooter.isEbike -> "Xe đạp điện"
            scooter.isStudent16Plus && scooter.dualBatteryConfig != null -> "Học sinh 16+ · 2 pin"
            scooter.isStudent16Plus -> "Học sinh 16+"
            scooter.dualBatteryConfig != null -> "2 pin"
            else -> null
        }
    }

    val specSummary = remember(scooter) {
        val fastText = scooter.optionalFastChargerWatts?.let { " (nhanh ${it}W)" }.orEmpty()
        "${scooter.voltageSpec} · Sạc ${scooter.defaultChargerWatts}W$fastText"
    }

    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        border = if (isSelected) {
            BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
        } else {
            null
        },
        modifier = Modifier
            .fillMaxWidth()
            .testTag("scooter_card_${scooter.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = scooter.brand.displayName.uppercase(Locale.getDefault()),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    if (highlightPill != null) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = highlightPill,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Text(
                    text = scooter.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = specSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onDeleteClick != null) {
                    IconButton(onClick = onDeleteClick) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = stringResource(R.string.delete_action),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Đang chọn",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}
