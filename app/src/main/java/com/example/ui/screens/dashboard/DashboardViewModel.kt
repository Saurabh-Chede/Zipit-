package com.example.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MockShipmentRepository
import com.example.data.ShipmentRepository
import com.example.model.DriverProfile
import com.example.model.Shipment
import com.example.model.ShipmentStatus
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class DashboardUiState(
    val driver: DriverProfile,
    val activeShipments: List<Shipment>,
    val nextStop: Shipment?,
    val completedTodayCount: Int,
    val totalTodayCount: Int,
    val pendingPickupCount: Int,
    val inTransitCount: Int,
    val totalRemainingKm: Double,
    val estimatedEarningsUsd: Double,
) {
    val progressFraction: Float
        get() = if (totalTodayCount == 0) 0f else completedTodayCount.toFloat() / totalTodayCount.toFloat()
}

class DashboardViewModel(
    private val repository: ShipmentRepository = MockShipmentRepository,
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState> = combine(
        repository.driverProfile,
        repository.shipments,
    ) { driver, allShipments ->
        val active = allShipments.filter { it.isActive }
        val completedToday = allShipments.count {
            it.status == ShipmentStatus.DELIVERED && (it.completedAt?.startsWith("Today") == true)
        }
        val totalToday = active.size + completedToday
        val nextStop = active.firstOrNull { it.status == ShipmentStatus.OUT_FOR_DELIVERY }
            ?: active.firstOrNull()

        DashboardUiState(
            driver = driver,
            activeShipments = active,
            nextStop = nextStop,
            completedTodayCount = completedToday,
            totalTodayCount = totalToday,
            pendingPickupCount = active.count { it.status == ShipmentStatus.PENDING_PICKUP },
            inTransitCount = active.count {
                it.status == ShipmentStatus.IN_TRANSIT || it.status == ShipmentStatus.OUT_FOR_DELIVERY
            },
            totalRemainingKm = active.sumOf { it.distanceKm },
            estimatedEarningsUsd = allShipments
                .filter { it.isActive || (it.completedAt?.startsWith("Today") == true) }
                .sumOf { it.payoutUsd },
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState(
            driver = repository.driverProfile.value,
            activeShipments = emptyList(),
            nextStop = null,
            completedTodayCount = 0,
            totalTodayCount = 0,
            pendingPickupCount = 0,
            inTransitCount = 0,
            totalRemainingKm = 0.0,
            estimatedEarningsUsd = 0.0,
        ),
    )

    fun toggleDutyStatus() {
        repository.toggleDutyStatus()
    }

    fun quickAdvanceNextStop() {
        val next = uiState.value.nextStop ?: return
        val nextStatus = when (next.status) {
            ShipmentStatus.PENDING_PICKUP -> ShipmentStatus.IN_TRANSIT
            ShipmentStatus.IN_TRANSIT -> ShipmentStatus.OUT_FOR_DELIVERY
            ShipmentStatus.OUT_FOR_DELIVERY -> ShipmentStatus.DELIVERED
            else -> return
        }
        val note = if (nextStatus == ShipmentStatus.DELIVERED) "Confirmed at doorstep" else null
        repository.advanceShipmentStatus(next.id, nextStatus, note)
    }
}
