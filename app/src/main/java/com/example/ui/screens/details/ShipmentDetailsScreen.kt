package com.example.ui.screens.details

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.Shipment
import com.example.model.ShipmentStatus
import com.example.model.TimelineEvent
import com.example.ui.components.PriorityBadge
import com.example.ui.components.ShipmentStatusBadge
import com.example.ui.components.ZipitOutlinedButton
import com.example.ui.components.ZipitPrimaryButton
import com.example.ui.components.ZipitTopBar
import com.example.ui.theme.StatusDelivered
import com.example.ui.theme.StatusDeliveredBg
import com.example.ui.theme.StatusIssue
import com.example.ui.theme.StatusIssueBg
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
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShipmentDetailsScreen(
    shipmentId: String,
    onBackClick: () -> Unit,
    viewModel: ShipmentDetailsViewModel = viewModel(
        key = shipmentId,
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                return ShipmentDetailsViewModel(shipmentId) as T
            }
        },
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val feedback by viewModel.actionFeedback.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showDeliveryConfirmDialog by remember { mutableStateOf(false) }
    var showIssueSheet by remember { mutableStateOf(false) }

    LaunchedEffect(feedback) {
        if (!feedback.isNullOrBlank()) {
            snackbarHostState.showSnackbar(feedback!!)
            viewModel.clearFeedback()
        }
    }

    val loadedShipment = (uiState as? ShipmentDetailsUiState.Loaded)?.shipment

    Scaffold(
        containerColor = ZipitBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            ZipitTopBar(
                title = loadedShipment?.trackingCode ?: "Shipment Details",
                subtitle = loadedShipment?.dropoffNeighborhood ?: "Manifest Lookup",
                onBackClick = onBackClick,
                trailingContent = if (loadedShipment != null) {
                    {
                        IconButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(loadedShipment.trackingCode))
                                scope.launch {
                                    snackbarHostState.showSnackbar("Copied ${loadedShipment.trackingCode}")
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("copy_tracking_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = "Copy tracking number",
                                tint = ZipitTextPrimary,
                            )
                        }
                    }
                } else {
                    null
                },
            )
        },
        bottomBar = {
            if (loadedShipment != null) {
                DetailsActionBottomBar(
                    shipment = loadedShipment,
                    onAdvanceClick = {
                        if (loadedShipment.status == ShipmentStatus.OUT_FOR_DELIVERY) {
                            showDeliveryConfirmDialog = true
                        } else {
                            viewModel.advanceStatus()
                        }
                    },
                    onReportIssueClick = { showIssueSheet = true },
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            if (loadedShipment == null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "Shipment not found",
                        style = MaterialTheme.typography.titleLarge,
                        color = ZipitTextPrimary,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    ZipitOutlinedButton(text = "Return to Shipments", onClick = onBackClick)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    // Status + Route Overview Card
                    item {
                        RouteCorridorCard(shipment = loadedShipment)
                    }

                    // Proof or Exception banner if recorded
                    if (!loadedShipment.proofNote.isNullOrBlank()) {
                        item {
                            val isIssue = loadedShipment.status == ShipmentStatus.ISSUE_REPORTED
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isIssue) StatusIssueBg else StatusDeliveredBg,
                                border = BorderStroke(
                                    1.dp,
                                    (if (isIssue) StatusIssue else StatusDelivered).copy(alpha = 0.25f),
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        imageVector = if (isIssue) Icons.Outlined.ReportProblem else Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = if (isIssue) StatusIssue else StatusDelivered,
                                    )
                                    Column {
                                        Text(
                                            text = if (isIssue) "Exception Logged" else "Proof of Delivery",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isIssue) StatusIssue else StatusDelivered,
                                        )
                                        Text(
                                            text = loadedShipment.proofNote,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ZipitTextPrimary,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Recipient Card
                    item {
                        RecipientContactCard(
                            shipment = loadedShipment,
                            onCallClick = {
                                val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                                    data = Uri.parse("tel:${loadedShipment.recipientPhone}")
                                }
                                context.startActivity(dialIntent)
                            },
                        )
                    }

                    // Package Manifest Card
                    item {
                        PackageManifestCard(shipment = loadedShipment)
                    }

                    // Timeline Audit Card
                    item {
                        TimelineCard(events = loadedShipment.timeline)
                    }

                    item { Spacer(modifier = Modifier.height(8.dp)) }
                }
            }
        }
    }

    if (showDeliveryConfirmDialog && loadedShipment != null) {
        var proofText by remember(loadedShipment.id) {
            mutableStateOf(
                if (loadedShipment.packageSpec.requiresSignature) {
                    "Signed by ${loadedShipment.recipientName}"
                } else {
                    "Delivered safely at front entrance"
                },
            )
        }
        AlertDialog(
            onDismissRequest = { showDeliveryConfirmDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "Confirm Delivery",
                    style = MaterialTheme.typography.titleLarge,
                )
            },
            text = {
                Column {
                    Text(
                        text = "Record proof note for ${loadedShipment.trackingCode} (${loadedShipment.recipientName}).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ZipitTextSecondary,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedTextField(
                        value = proofText,
                        onValueChange = { proofText = it },
                        label = { Text("Delivery Note / Signer") },
                        singleLine = false,
                        maxLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ZipitOrange,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("proof_note_input"),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.advanceStatus(proofText.trim().ifBlank { "Delivered" })
                        showDeliveryConfirmDialog = false
                    },
                    modifier = Modifier.testTag("confirm_delivery_dialog_button"),
                ) {
                    Text("Complete Delivery", color = ZipitOrange, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeliveryConfirmDialog = false }) {
                    Text("Cancel", color = ZipitTextSecondary)
                }
            },
        )
    }

    if (showIssueSheet && loadedShipment != null) {
        val reasons = listOf(
            "Recipient unavailable at address",
            "Building access code required",
            "Incorrect or incomplete suite number",
            "Package damaged prior to dropoff",
        )
        ModalBottomSheet(
            onDismissRequest = { showIssueSheet = false },
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
            ) {
                Text(
                    text = "Report Delivery Exception",
                    style = MaterialTheme.typography.titleLarge,
                    color = ZipitTextPrimary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Select a reason to notify dispatch for ${loadedShipment.trackingCode}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ZipitTextSecondary,
                )
                Spacer(modifier = Modifier.height(16.dp))

                reasons.forEach { reason ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ZipitSurfaceSubtle,
                        border = BorderStroke(1.dp, ZipitBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                viewModel.reportIssue(reason)
                                showIssueSheet = false
                            },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ReportProblem,
                                contentDescription = null,
                                tint = StatusIssue,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = reason,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ZipitTextPrimary,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun RouteCorridorCard(shipment: Shipment) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ZipitBorder),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ShipmentStatusBadge(status = shipment.status)
                    PriorityBadge(priority = shipment.priority)
                }
                Text(
                    text = String.format(Locale.US, "$%.2f", shipment.payoutUsd),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = ZipitTextPrimary,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Origin & Destination Corridor
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(top = 4.dp, end = 14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(ZipitOrange),
                    )
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .height(42.dp)
                            .background(ZipitBorder),
                    )
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(ZipitCarbon),
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "PICKUP • ${shipment.pickupHub}",
                        style = ZipitMonoCodeSmall,
                        color = ZipitTextSecondary,
                    )
                    Text(
                        text = shipment.pickupAddress,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ZipitTextPrimary,
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "DROPOFF • ${shipment.etaWindow}",
                        style = ZipitMonoCodeSmall,
                        color = ZipitOrangeOnTint,
                    )
                    Text(
                        text = shipment.dropoffAddress,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = ZipitTextPrimary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ZipitSurfaceSubtle)
                    .padding(12.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = ZipitOrange,
                    modifier = Modifier.size(18.dp),
                )
                Column {
                    Text(
                        text = "Access Instructions",
                        style = MaterialTheme.typography.labelMedium,
                        color = ZipitTextPrimary,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = shipment.accessInstructions,
                        style = MaterialTheme.typography.bodySmall,
                        color = ZipitTextSecondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun RecipientContactCard(
    shipment: Shipment,
    onCallClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ZipitBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "RECIPIENT",
                    style = ZipitMonoCodeSmall,
                    color = ZipitTextSecondary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = shipment.recipientName,
                    style = MaterialTheme.typography.titleMedium,
                    color = ZipitTextPrimary,
                )
                if (!shipment.recipientCompany.isNullOrBlank()) {
                    Text(
                        text = shipment.recipientCompany,
                        style = MaterialTheme.typography.bodySmall,
                        color = ZipitTextSecondary,
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = shipment.recipientPhone,
                    style = MaterialTheme.typography.bodySmall,
                    color = ZipitTextSecondary,
                )
            }

            ZipitOutlinedButton(
                text = "Call",
                onClick = onCallClick,
                leadingIcon = Icons.Outlined.Phone,
                contentColor = ZipitTextPrimary,
                testTag = "details_call_recipient",
            )
        }
    }
}

@Composable
private fun PackageManifestCard(shipment: Shipment) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ZipitBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Inventory2,
                    contentDescription = null,
                    tint = ZipitOrange,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "Package Manifest",
                    style = MaterialTheme.typography.titleMedium,
                    color = ZipitTextPrimary,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                ManifestStat("Items", "${shipment.packageSpec.itemCount} pcs")
                ManifestStat("Weight", "${shipment.packageSpec.weightKg} kg")
                ManifestStat("Distance", "${shipment.distanceKm} km")
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(thickness = 1.dp, color = ZipitBorder)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Dimensions: ${shipment.packageSpec.dimensionsCm}",
                        style = ZipitMonoTrackingStyle.copy(fontSize = MaterialTheme.typography.bodySmall.fontSize),
                        color = ZipitTextPrimary,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = shipment.packageSpec.handlingNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = ZipitTextSecondary,
                    )
                }

                if (shipment.packageSpec.requiresSignature) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = ZipitOrangeTint,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.VerifiedUser,
                                contentDescription = null,
                                tint = ZipitOrange,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "Signature",
                                style = MaterialTheme.typography.labelSmall,
                                color = ZipitOrangeOnTint,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ManifestStat(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ZipitTextSecondary,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = ZipitTextPrimary,
        )
    }
}

@Composable
private fun TimelineCard(events: List<TimelineEvent>) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ZipitBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Transit Timeline",
                style = MaterialTheme.typography.titleMedium,
                color = ZipitTextPrimary,
            )
            Spacer(modifier = Modifier.height(14.dp))

            events.forEachIndexed { index, event ->
                val isLast = index == events.lastIndex
                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(end = 12.dp, top = 2.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        event.isCurrent -> ZipitOrange
                                        event.isCompleted -> ZipitCarbon
                                        else -> ZipitBorder
                                    },
                                ),
                        )
                        if (!isLast) {
                            Box(
                                modifier = Modifier
                                    .width(1.5.dp)
                                    .height(34.dp)
                                    .background(ZipitBorder),
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(bottom = if (isLast) 0.dp else 14.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = event.title,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (event.isCurrent) ZipitOrangeOnTint else ZipitTextPrimary,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = event.timestamp,
                                style = ZipitMonoCodeSmall,
                                color = ZipitTextSecondary,
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = event.location,
                            style = MaterialTheme.typography.bodySmall,
                            color = ZipitTextSecondary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailsActionBottomBar(
    shipment: Shipment,
    onAdvanceClick: () -> Unit,
    onReportIssueClick: () -> Unit,
) {
    if (shipment.status == ShipmentStatus.DELIVERED) return

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(thickness = 1.dp, color = ZipitBorder)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (shipment.status != ShipmentStatus.ISSUE_REPORTED) {
                    ZipitOutlinedButton(
                        text = "Report Issue",
                        onClick = onReportIssueClick,
                        contentColor = StatusIssue,
                        borderColor = StatusIssue.copy(alpha = 0.35f),
                        testTag = "details_report_issue_button",
                        modifier = Modifier.weight(1f),
                    )
                }

                val primaryLabel = when (shipment.status) {
                    ShipmentStatus.PENDING_PICKUP -> "Confirm Pickup"
                    ShipmentStatus.IN_TRANSIT -> "Start Final Mile"
                    ShipmentStatus.OUT_FOR_DELIVERY -> "Confirm Delivery"
                    ShipmentStatus.ISSUE_REPORTED -> "Retry Delivery"
                    ShipmentStatus.DELIVERED -> ""
                }

                ZipitPrimaryButton(
                    text = primaryLabel,
                    onClick = onAdvanceClick,
                    useAccentOrange = true,
                    leadingIcon = if (shipment.status == ShipmentStatus.OUT_FOR_DELIVERY) {
                        Icons.Rounded.Check
                    } else {
                        Icons.Rounded.LocalShipping
                    },
                    testTag = "details_primary_action_button",
                    modifier = Modifier.weight(1.4f),
                )
            }
        }
    }
}
