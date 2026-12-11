package com.example.ui.screens.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MockShipmentRepository
import com.example.data.ShipmentRepository
import com.example.model.Shipment
import com.example.model.ShipmentStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

enum class HistoryFilter(val label: String) {
    ALL("All Completed"),
    DELIVERED("Delivered"),
    EXCEPTIONS("Exceptions"),
}

data class DeliveryHistoryUiState(
    val selectedFilter: HistoryFilter = HistoryFilter.ALL,
    val entries: List<Shipment> = emptyList(),
    val deliveredCount: Int = 0,
    val exceptionCount: Int = 0,
    val totalEarningsUsd: Double = 0.0,
) {
    val successRatePercent: Int
        get() {
            val total = deliveredCount + exceptionCount
            return if (total == 0) 100 else (deliveredCount * 100) / total
        }
}

class DeliveryHistoryViewModel(
    private val repository: ShipmentRepository = MockShipmentRepository,
) : ViewModel() {

    private val selectedFilter = MutableStateFlow(HistoryFilter.ALL)

    val uiState: StateFlow<DeliveryHistoryUiState> = combine(
        repository.shipments,
        selectedFilter,
    ) { allShipments, filter ->
        val historical = allShipments.filter {
            it.status == ShipmentStatus.DELIVERED || it.status == ShipmentStatus.ISSUE_REPORTED
        }
        val delivered = historical.count { it.status == ShipmentStatus.DELIVERED }
        val exceptions = historical.count { it.status == ShipmentStatus.ISSUE_REPORTED }
        val earnings = historical
            .filter { it.status == ShipmentStatus.DELIVERED }
            .sumOf { it.payoutUsd }

        val filtered = when (filter) {
            HistoryFilter.ALL -> historical
            HistoryFilter.DELIVERED -> historical.filter { it.status == ShipmentStatus.DELIVERED }
            HistoryFilter.EXCEPTIONS -> historical.filter { it.status == ShipmentStatus.ISSUE_REPORTED }
        }

        DeliveryHistoryUiState(
            selectedFilter = filter,
            entries = filtered,
            deliveredCount = delivered,
            exceptionCount = exceptions,
            totalEarningsUsd = earnings,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DeliveryHistoryUiState(),
    )

    fun onFilterSelected(filter: HistoryFilter) {
        selectedFilter.value = filter
    }
}
