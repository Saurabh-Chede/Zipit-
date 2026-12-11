package com.example.ui.screens.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MockShipmentRepository
import com.example.data.ShipmentRepository
import com.example.model.Shipment
import com.example.model.ShipmentStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

sealed interface ShipmentDetailsUiState {
    data object NotFound : ShipmentDetailsUiState
    data class Loaded(val shipment: Shipment) : ShipmentDetailsUiState
}

class ShipmentDetailsViewModel(
    private val shipmentId: String,
    private val repository: ShipmentRepository = MockShipmentRepository,
) : ViewModel() {

    val uiState: StateFlow<ShipmentDetailsUiState> = repository.shipments
        .map { list ->
            val found = list.firstOrNull { it.id == shipmentId }
            if (found != null) ShipmentDetailsUiState.Loaded(found) else ShipmentDetailsUiState.NotFound
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = repository.getShipmentById(shipmentId)
                ?.let { ShipmentDetailsUiState.Loaded(it) }
                ?: ShipmentDetailsUiState.NotFound,
        )

    private val _actionFeedback = MutableStateFlow<String?>(null)
    val actionFeedback: StateFlow<String?> = _actionFeedback

    fun advanceStatus(proofNote: String? = null) {
        val current = (uiState.value as? ShipmentDetailsUiState.Loaded)?.shipment ?: return
        val nextStatus = when (current.status) {
            ShipmentStatus.PENDING_PICKUP -> ShipmentStatus.IN_TRANSIT
            ShipmentStatus.IN_TRANSIT -> ShipmentStatus.OUT_FOR_DELIVERY
            ShipmentStatus.OUT_FOR_DELIVERY -> ShipmentStatus.DELIVERED
            ShipmentStatus.ISSUE_REPORTED -> ShipmentStatus.OUT_FOR_DELIVERY
            ShipmentStatus.DELIVERED -> return
        }
        repository.advanceShipmentStatus(current.id, nextStatus, proofNote)
        _actionFeedback.value = when (nextStatus) {
            ShipmentStatus.IN_TRANSIT -> "Parcel picked up and in transit"
            ShipmentStatus.OUT_FOR_DELIVERY -> "Marked out for delivery"
            ShipmentStatus.DELIVERED -> "Delivery confirmed and archived"
            else -> "Shipment updated"
        }
    }

    fun reportIssue(reason: String) {
        val current = (uiState.value as? ShipmentDetailsUiState.Loaded)?.shipment ?: return
        repository.reportShipmentIssue(current.id, reason)
        _actionFeedback.value = "Exception logged: $reason"
    }

    fun clearFeedback() {
        _actionFeedback.value = null
    }
}
