package com.example.ui.screens.history

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.ShipmentCard
import com.example.ui.components.ZipitTopBar
import com.example.ui.theme.ZipitBackground
import com.example.ui.theme.ZipitBorder
import com.example.ui.theme.ZipitBorderStrong
import com.example.ui.theme.ZipitOrange
import com.example.ui.theme.ZipitOrangeOnTint
import com.example.ui.theme.ZipitOrangeTint
import com.example.ui.theme.ZipitTextPrimary
import com.example.ui.theme.ZipitTextSecondary
import java.util.Locale

@Composable
fun DeliveryHistoryScreen(
    onOpenShipmentDetails: (String) -> Unit,
    viewModel: DeliveryHistoryViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ZipitBackground),
    ) {
        ZipitTopBar(
            title = "Delivery History",
            subtitle = "Completed stops & exception audit log",
        )

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
            ) {
                // Summary Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    HistorySummaryPill(
                        label = "Delivered",
                        value = uiState.deliveredCount.toString(),
                        modifier = Modifier.weight(1f),
                    )
                    HistorySummaryPill(
                        label = "Success Rate",
                        value = "${uiState.successRatePercent}%",
                        modifier = Modifier.weight(1f),
                    )
                    HistorySummaryPill(
                        label = "Earned",
                        value = String.format(Locale.US, "$%.2f", uiState.totalEarningsUsd),
                        accent = true,
                        modifier = Modifier.weight(1f),
                    )
                }

                // Filter Chips
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(HistoryFilter.entries) { filter ->
                        val selected = filter == uiState.selectedFilter
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.onFilterSelected(filter) },
                            label = {
                                Text(
                                    text = filter.label,
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            },
                            shape = RoundedCornerShape(100.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                labelColor = ZipitTextSecondary,
                                selectedContainerColor = ZipitOrangeTint,
                                selectedLabelColor = ZipitOrangeOnTint,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = ZipitBorderStrong,
                                selectedBorderColor = ZipitOrange.copy(alpha = 0.4f),
                            ),
                            modifier = Modifier.testTag("history_filter_${filter.name.lowercase()}"),
                        )
                    }
                }

                if (uiState.entries.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ZipitBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.History,
                                    contentDescription = null,
                                    tint = ZipitOrange,
                                    modifier = Modifier.size(36.dp),
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "No history entries in this view",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ZipitTextPrimary,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Completed deliveries and exceptions will appear here automatically.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ZipitTextSecondary,
                                )
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(
                            items = uiState.entries,
                            key = { it.id },
                        ) { shipment ->
                            ShipmentCard(
                                shipment = shipment,
                                onClick = { onOpenShipmentDetails(shipment.id) },
                                showCompletedTimestamp = true,
                                modifier = Modifier.animateItem(),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistorySummaryPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    accent: Boolean = false,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ZipitBorder),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = ZipitTextSecondary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = if (accent) ZipitOrange else ZipitTextPrimary,
            )
        }
    }
}
