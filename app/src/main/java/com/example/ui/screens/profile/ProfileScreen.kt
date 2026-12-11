package com.example.ui.screens.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.components.ZipitOutlinedButton
import com.example.ui.components.ZipitTopBar
import com.example.ui.theme.StatusIssue
import com.example.ui.theme.ZipitBackground
import com.example.ui.theme.ZipitBorder
import com.example.ui.theme.ZipitMonoCodeSmall
import com.example.ui.theme.ZipitOrange
import com.example.ui.theme.ZipitOrangeOnTint
import com.example.ui.theme.ZipitOrangeTint
import com.example.ui.theme.ZipitSurfaceSubtle
import com.example.ui.theme.ZipitTextPrimary
import com.example.ui.theme.ZipitTextSecondary
import java.util.Locale

@Composable
fun ProfileScreen(
    onSignedOut: () -> Unit,
    viewModel: ProfileViewModel = viewModel(),
) {
    val driver by viewModel.driverProfile.collectAsStateWithLifecycle()
    var showSignOutDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ZipitBackground),
    ) {
        ZipitTopBar(
            title = "Courier Profile",
            subtitle = "${driver.id} • ${driver.hubName}",
        )

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Driver Hero Card
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, ZipitBorder),
                        shadowElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_driver_avatar_1796990324622),
                                    contentDescription = "Courier profile photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(68.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, ZipitOrange.copy(alpha = 0.4f), CircleShape),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = driver.fullName,
                                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                        color = ZipitTextPrimary,
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = ZipitSurfaceSubtle,
                                        ) {
                                            Text(
                                                text = driver.id,
                                                style = ZipitMonoCodeSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = ZipitTextPrimary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = ZipitOrangeTint,
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Star,
                                                    contentDescription = null,
                                                    tint = ZipitOrange,
                                                    modifier = Modifier.size(12.dp),
                                                )
                                                Text(
                                                    text = String.format(Locale.US, "%.2f", driver.rating),
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = ZipitOrangeOnTint,
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            HorizontalDivider(thickness = 1.dp, color = ZipitBorder)
                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                ProfileStat("Lifetime Stops", driver.totalDeliveries.toString())
                                ProfileStat("On-Time Rate", "${driver.onTimeRatePercent}%")
                                ProfileStat("Hub Zone", driver.hubCode)
                            }
                        }
                    }
                }

                // Contact & Vehicle Card
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, ZipitBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Fleet & Credentials",
                                style = MaterialTheme.typography.titleMedium,
                                color = ZipitTextPrimary,
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            ProfileDetailRow(Icons.Outlined.DirectionsCar, "Assigned Vehicle", "${driver.vehicleModel} • ${driver.vehiclePlate}")
                            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), thickness = 1.dp, color = ZipitBorder)
                            ProfileDetailRow(Icons.Outlined.Hub, "Dispatch Hub", driver.hubName)
                            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), thickness = 1.dp, color = ZipitBorder)
                            ProfileDetailRow(Icons.Outlined.Email, "Work Email", driver.email)
                            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), thickness = 1.dp, color = ZipitBorder)
                            ProfileDetailRow(Icons.Outlined.Phone, "Courier Phone", driver.phone)
                        }
                    }
                }

                // Dispatch Preferences Card
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, ZipitBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Shift Preferences",
                                style = MaterialTheme.typography.titleMedium,
                                color = ZipitTextPrimary,
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            PreferenceToggleRow(
                                title = "Active Duty Status",
                                subtitle = "Receive live route assignments from dispatch",
                                checked = driver.isOnDuty,
                                onCheckedChange = { viewModel.toggleDutyStatus() },
                                testTag = "profile_duty_switch",
                            )
                            HorizontalDivider(thickness = 1.dp, color = ZipitBorder)
                            PreferenceToggleRow(
                                title = "Auto-Accept Priority Stops",
                                subtitle = "Automatically queue same-day medical & studio runs",
                                checked = driver.autoAcceptPriority,
                                onCheckedChange = viewModel::setAutoAcceptPriority,
                                testTag = "profile_priority_switch",
                            )
                            HorizontalDivider(thickness = 1.dp, color = ZipitBorder)
                            PreferenceToggleRow(
                                title = "Shift Dispatch Alerts",
                                subtitle = "Sound and banner notifications for ETA updates",
                                checked = driver.shiftNotifications,
                                onCheckedChange = viewModel::setShiftNotifications,
                                testTag = "profile_notifications_switch",
                            )
                            HorizontalDivider(thickness = 1.dp, color = ZipitBorder)
                            PreferenceToggleRow(
                                title = "Haptic Scan Feedback",
                                subtitle = "Tactile confirmation on tracking verification",
                                checked = driver.hapticScanFeedback,
                                onCheckedChange = viewModel::setHapticScanFeedback,
                                testTag = "profile_haptic_switch",
                            )
                        }
                    }
                }

                // Sign Out Button
                item {
                    ZipitOutlinedButton(
                        text = "Sign Out of Dispatch",
                        onClick = { showSignOutDialog = true },
                        leadingIcon = Icons.AutoMirrored.Rounded.Logout,
                        contentColor = StatusIssue,
                        borderColor = StatusIssue.copy(alpha = 0.35f),
                        testTag = "profile_sign_out_button",
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                item { Spacer(modifier = Modifier.height(8.dp)) }
            }
        }
    }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Sign Out?", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    text = "You will need to authenticate with your Driver ID or work email to access route manifests again.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ZipitTextSecondary,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSignOutDialog = false
                        viewModel.signOut()
                        onSignedOut()
                    },
                    modifier = Modifier.testTag("confirm_sign_out_button"),
                ) {
                    Text("Sign Out", color = StatusIssue, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) {
                    Text("Cancel", color = ZipitTextSecondary)
                }
            },
        )
    }
}

@Composable
private fun ProfileStat(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ZipitTextSecondary,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = ZipitTextPrimary,
        )
    }
}

@Composable
private fun ProfileDetailRow(
    icon: ImageVector,
    label: String,
    value: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = ZipitTextSecondary,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = ZipitTextSecondary,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = ZipitTextPrimary,
            )
        }
    }
}

@Composable
private fun PreferenceToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = ZipitTextPrimary,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = ZipitTextSecondary,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = ZipitOrange,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = ZipitBorder,
                uncheckedBorderColor = Color.Transparent,
            ),
            modifier = Modifier.testTag(testTag),
        )
    }
}
