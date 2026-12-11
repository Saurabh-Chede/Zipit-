package com.example.ui.screens.shipments

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MockShipmentRepository
import com.example.data.ShipmentRepository
import com.example.model.Shipment
import com.example.model.ShipmentPriority
import com.example.model.ShipmentStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

enum class ShipmentFilter(val label: String) {
    ALL("All Active"),
    OUT_FOR_DELIVERY("Out for Delivery"),
    IN_TRANSIT("In Transit"),
    PENDING_PICKUP("Pending Pickup"),
    PRIORITY("Same-Day / Express"),
}

data class AssignedShipmentsUiState(
    val searchQuery: String = "",
    val selectedFilter: ShipmentFilter = ShipmentFilter.ALL,
    val shipments: List<Shipment> = emptyList(),
    val totalActiveCount: Int = 0,
)

class AssignedShipmentsViewModel(
    private val repository: ShipmentRepository = MockShipmentRepository,
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedFilter = MutableStateFlow(ShipmentFilter.ALL)

    val uiState: StateFlow<AssignedShipmentsUiState> = combine(
        repository.shipments,
        searchQuery,
        selectedFilter,
    ) { allShipments, query, filter ->
        val activeShipments = allShipments.filter { it.isActive }
        val filteredByStatus = when (filter) {
            ShipmentFilter.ALL -> activeShipments
            ShipmentFilter.OUT_FOR_DELIVERY -> activeShipments.filter {
                it.status == ShipmentStatus.OUT_FOR_DELIVERY
            }
            ShipmentFilter.IN_TRANSIT -> activeShipments.filter {
                it.status == ShipmentStatus.IN_TRANSIT
            }
            ShipmentFilter.PENDING_PICKUP -> activeShipments.filter {
                it.status == ShipmentStatus.PENDING_PICKUP
            }
            ShipmentFilter.PRIORITY -> activeShipments.filter {
                it.priority == ShipmentPriority.SAME_DAY || it.priority == ShipmentPriority.EXPRESS
            }
        }

        val normalizedQuery = query.trim().lowercase()
        val finalResults = if (normalizedQuery.isEmpty()) {
            filteredByStatus
        } else {
            filteredByStatus.filter { shipment ->
                shipment.trackingCode.lowercase().contains(normalizedQuery) ||
                    shipment.recipientName.lowercase().contains(normalizedQuery) ||
                    shipment.dropoffAddress.lowercase().contains(normalizedQuery) ||
                    shipment.dropoffNeighborhood.lowercase().contains(normalizedQuery) ||
                    (shipment.recipientCompany?.lowercase()?.contains(normalizedQuery) == true)
            }
        }

        AssignedShipmentsUiState(
            searchQuery = query,
            selectedFilter = filter,
            shipments = finalResults,
            totalActiveCount = activeShipments.size,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AssignedShipmentsUiState(),
    )

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onFilterSelected(filter: ShipmentFilter) {
        selectedFilter.value = filter
    }
}
