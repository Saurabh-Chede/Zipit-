package com.example.ui.screens.dashboard

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.model.Shipment
import com.example.model.ShipmentStatus
import com.example.ui.components.MetricTile
import com.example.ui.components.ShipmentCard
import com.example.ui.components.ShipmentStatusBadge
import com.example.ui.components.ZipitOutlinedButton
import com.example.ui.components.ZipitPrimaryButton
import com.example.ui.theme.StatusDelivered
import com.example.ui.theme.StatusDeliveredBg
import com.example.ui.theme.ZipitBackground
import com.example.ui.theme.ZipitBorder
import com.example.ui.theme.ZipitCarbon
import com.example.ui.theme.ZipitMonoCodeSmall
import com.example.ui.theme.ZipitMonoTrackingStyle
import com.example.ui.theme.ZipitOrange
import com.example.ui.theme.ZipitOrangeOnTint
import com.example.ui.theme.ZipitOrangeTint
import com.example.ui.theme.ZipitSurfaceSubtle
import com.example.ui.theme.ZipitTextPrimary
import com.example.ui.theme.ZipitTextSecondary
import java.util.Locale

@Composable
fun DashboardScreen(
    onOpenShipmentDetails: (String) -> Unit,
    onViewAllShipments: () -> Unit,
    onOpenProfile: () -> Unit,
    viewModel: DashboardViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ZipitBackground),
    ) {
        // Minimal White Dashboard Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "HUB ${uiState.driver.hubCode} • ROUTE DISPATCH",
                            style = ZipitMonoCodeSmall,
                            color = ZipitTextSecondary,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Good morning, ${uiState.driver.fullName.substringBefore(" ")}",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = ZipitTextPrimary,
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        DutyStatusPill(
                            isOnDuty = uiState.driver.isOnDuty,
                            onClick = viewModel::toggleDutyStatus,
                        )

                        Image(
                            painter = painterResource(id = R.drawable.img_driver_avatar_1796990324622),
                            contentDescription = "Open courier profile",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, ZipitBorder, CircleShape)
                                .clickable(onClick = onOpenProfile)
                                .testTag("dashboard_avatar_button"),
                        )
                    }
                }
                HorizontalDivider(thickness = 1.dp, color = ZipitBorder)
            }
        }

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Dark Carbon Route Command Hero Card
                item {
                    RouteProgressHeroCard(uiState = uiState)
                }

                // Active Next Stop Card
                val nextStop = uiState.nextStop
                if (nextStop != null) {
                    item {
                        NextStopCard(
                            shipment = nextStop,
                            onInspect = { onOpenShipmentDetails(nextStop.id) },
                            onQuickAdvance = viewModel::quickAdvanceNextStop,
                        )
                    }
                }

                // 2x2 KPI Grid
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            MetricTile(
                                label = "Pending Pickup",
                                value = uiState.pendingPickupCount.toString(),
                                subtitle = "Awaiting hub scan",
                                icon = Icons.Outlined.Inventory2,
                                highlightAccent = uiState.pendingPickupCount > 0,
                                modifier = Modifier.weight(1f),
                            )
                            MetricTile(
                                label = "Active Transit",
                                value = uiState.inTransitCount.toString(),
                                subtitle = "En route to dropoff",
                                icon = Icons.Outlined.LocalShipping,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            MetricTile(
                                label = "On-Time Rate",
                                value = "${uiState.driver.onTimeRatePercent}%",
                                subtitle = "30-day reliability",
                                icon = Icons.Outlined.CheckCircle,
                                modifier = Modifier.weight(1f),
                            )
                            MetricTile(
                                label = "Courier Rating",
                                value = String.format(Locale.US, "%.2f", uiState.driver.rating),
                                subtitle = "${uiState.driver.totalDeliveries} lifetime stops",
                                icon = Icons.Outlined.StarOutline,
                                highlightAccent = true,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                // Upcoming Stops Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "Assigned Queue",
                                style = MaterialTheme.typography.titleLarge,
                                color = ZipitTextPrimary,
                            )
                            Text(
                                text = "${uiState.activeShipments.size} active shipments on manifest",
                                style = MaterialTheme.typography.bodySmall,
                                color = ZipitTextSecondary,
                            )
                        }
                        TextButton(
                            onClick = onViewAllShipments,
                            modifier = Modifier.testTag("dashboard_see_all_shipments"),
                        ) {
                            Text(
                                text = "See all",
                                style = MaterialTheme.typography.labelLarge,
                                color = ZipitOrange,
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = ZipitOrange,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }

                if (uiState.activeShipments.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ZipitBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Route,
                                    contentDescription = null,
                                    tint = ZipitOrange,
                                    modifier = Modifier.size(36.dp),
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "All Assigned Stops Completed",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ZipitTextPrimary,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Great pace today. Check Delivery History for completed manifests.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ZipitTextSecondary,
                                )
                            }
                        }
                    }
                } else {
                    items(
                        items = uiState.activeShipments.take(3),
                        key = { it.id },
                    ) { shipment ->
                        ShipmentCard(
                            shipment = shipment,
                            onClick = { onOpenShipmentDetails(shipment.id) },
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(8.dp)) }
            }
        }
    }
}

@Composable
private fun DutyStatusPill(
    isOnDuty: Boolean,
    onClick: () -> Unit,
) {
    val bgColor by animateColorAsState(
        targetValue = if (isOnDuty) StatusDeliveredBg else ZipitSurfaceSubtle,
        label = "dutyBg",
    )
    val fgColor by animateColorAsState(
        targetValue = if (isOnDuty) StatusDelivered else ZipitTextSecondary,
        label = "dutyFg",
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(100.dp),
        color = bgColor,
        border = BorderStroke(1.dp, if (isOnDuty) StatusDelivered.copy(alpha = 0.25f) else ZipitBorder),
        modifier = Modifier.testTag("duty_toggle_pill"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(fgColor),
            )
            Text(
                text = if (isOnDuty) "On Duty" else "Off Duty",
                style = MaterialTheme.typography.labelMedium,
                color = fgColor,
            )
        }
    }
}

@Composable
private fun RouteProgressHeroCard(uiState: DashboardUiState) {
    val animatedProgress by animateFloatAsState(
        targetValue = uiState.progressFraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "routeProgress",
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ZipitCarbon,
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(ZipitOrange.copy(alpha = 0.22f), Color.Transparent),
                            center = Offset(size.width * 0.92f, size.height * 0.12f),
                            radius = size.width * 0.55f,
                        ),
                        radius = size.width * 0.55f,
                        center = Offset(size.width * 0.92f, size.height * 0.12f),
                    )
                }
                .padding(20.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "TODAY'S SHIFT PROGRESS",
                        style = ZipitMonoCodeSmall,
                        color = Color.White.copy(alpha = 0.65f),
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${uiState.completedTodayCount} of ${uiState.totalTodayCount} Stops",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.1f),
                ) {
                    Text(
                        text = "${(animatedProgress * 100).toInt()}%",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = ZipitOrange,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(100.dp))
                    .background(Color.White.copy(alpha = 0.14f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress.coerceAtLeast(0.04f))
                        .height(8.dp)
                        .clip(RoundedCornerShape(100.dp))
                        .background(ZipitOrange),
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                HeroStatColumn(
                    label = "Remaining Route",
                    value = String.format(Locale.US, "%.1f km", uiState.totalRemainingKm),
                )
                HeroStatColumn(
                    label = "Shift Earnings",
                    value = String.format(Locale.US, "$%.2f", uiState.estimatedEarningsUsd),
                )
                HeroStatColumn(
                    label = "Vehicle",
                    value = uiState.driver.vehiclePlate,
                )
            }
        }
    }
}

@Composable
private fun HeroStatColumn(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.6f),
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = Color.White,
        )
    }
}

@Composable
private fun NextStopCard(
    shipment: Shipment,
    onInspect: () -> Unit,
    onQuickAdvance: () -> Unit,
) {
    val quickActionLabel = when (shipment.status) {
        ShipmentStatus.PENDING_PICKUP -> "Confirm Pickup"
        ShipmentStatus.IN_TRANSIT -> "Start Final Mile"
        ShipmentStatus.OUT_FOR_DELIVERY -> "Mark Delivered"
        else -> "Update"
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, ZipitOrange.copy(alpha = 0.4f)),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = ZipitOrange,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "PRIORITY NEXT STOP",
                        style = ZipitMonoCodeSmall.copy(fontWeight = FontWeight.Bold),
                        color = ZipitOrangeOnTint,
                    )
                }
                ShipmentStatusBadge(status = shipment.status)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = shipment.recipientName,
                style = MaterialTheme.typography.titleLarge,
                color = ZipitTextPrimary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = ZipitOrange,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = shipment.dropoffAddress,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ZipitTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(ZipitSurfaceSubtle)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = shipment.trackingCode,
                    style = ZipitMonoTrackingStyle,
                    color = ZipitTextPrimary,
                )
                Text(
                    text = "ETA ${shipment.etaWindow}",
                    style = MaterialTheme.typography.labelMedium,
                    color = ZipitTextSecondary,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ZipitOutlinedButton(
                    text = "Details",
                    onClick = onInspect,
                    testTag = "next_stop_details_button",
                    modifier = Modifier.weight(1f),
                )
                ZipitPrimaryButton(
                    text = quickActionLabel,
                    onClick = onQuickAdvance,
                    useAccentOrange = true,
                    leadingIcon = Icons.Rounded.Check,
                    testTag = "next_stop_advance_button",
                    modifier = Modifier.weight(1.4f),
                )
            }
        }
    }
}
