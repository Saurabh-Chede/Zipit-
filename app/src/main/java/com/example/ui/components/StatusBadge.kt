package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ShipmentPriority
import com.example.model.ShipmentStatus
import com.example.ui.theme.StatusDelivered
import com.example.ui.theme.StatusDeliveredBg
import com.example.ui.theme.StatusIssue
import com.example.ui.theme.StatusIssueBg
import com.example.ui.theme.StatusPending
import com.example.ui.theme.StatusPendingBg
import com.example.ui.theme.StatusTransit
import com.example.ui.theme.StatusTransitBg
import com.example.ui.theme.ZipitBorder
import com.example.ui.theme.ZipitOrange
import com.example.ui.theme.ZipitOrangeOnTint
import com.example.ui.theme.ZipitOrangeTint
import com.example.ui.theme.ZipitSurfaceSubtle
import com.example.ui.theme.ZipitTextSecondary

@Composable
fun ShipmentStatusBadge(
    status: ShipmentStatus,
    modifier: Modifier = Modifier,
) {
    val (bgColor, fgColor, dotColor) = when (status) {
        ShipmentStatus.PENDING_PICKUP -> Triple(StatusPendingBg, StatusPending, StatusPending)
        ShipmentStatus.IN_TRANSIT -> Triple(StatusTransitBg, StatusTransit, StatusTransit)
        ShipmentStatus.OUT_FOR_DELIVERY -> Triple(ZipitOrangeTint, ZipitOrangeOnTint, ZipitOrange)
        ShipmentStatus.DELIVERED -> Triple(StatusDeliveredBg, StatusDelivered, StatusDelivered)
        ShipmentStatus.ISSUE_REPORTED -> Triple(StatusIssueBg, StatusIssue, StatusIssue)
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(100.dp))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(dotColor),
        )
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = fgColor,
        )
    }
}

@Composable
fun PriorityBadge(
    priority: ShipmentPriority,
    modifier: Modifier = Modifier,
) {
    val isUrgent = priority == ShipmentPriority.SAME_DAY
    val isExpress = priority == ShipmentPriority.EXPRESS
    val bgColor: Color = when {
        isUrgent -> ZipitOrangeTint
        isExpress -> ZipitSurfaceSubtle
        else -> ZipitSurfaceSubtle
    }
    val fgColor: Color = when {
        isUrgent -> ZipitOrangeOnTint
        isExpress -> MaterialTheme.colorScheme.onSurface
        else -> ZipitTextSecondary
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .border(
                width = 1.dp,
                color = if (isUrgent) ZipitOrange.copy(alpha = 0.25f) else ZipitBorder,
                shape = RoundedCornerShape(8.dp),
            )
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (isUrgent || isExpress) {
            Icon(
                imageVector = Icons.Rounded.Bolt,
                contentDescription = null,
                tint = if (isUrgent) ZipitOrange else fgColor,
                modifier = Modifier.size(12.dp),
            )
        }
        Text(
            text = priority.label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = fgColor,
        )
    }
}
