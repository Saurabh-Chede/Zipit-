package com.example.data

import com.example.model.DriverProfile
import com.example.model.Shipment
import com.example.model.ShipmentStatus
import kotlinx.coroutines.flow.StateFlow

interface ShipmentRepository {
    val shipments: StateFlow<List<Shipment>>
    val driverProfile: StateFlow<DriverProfile>
    val isAuthenticated: StateFlow<Boolean>

    fun getShipmentById(id: String): Shipment?

    suspend fun signIn(emailOrId: String, password: String): Result<Unit>

    fun signOut()

    fun toggleDutyStatus()

    fun updatePreferences(
        autoAcceptPriority: Boolean? = null,
        shiftNotifications: Boolean? = null,
        hapticScanFeedback: Boolean? = null,
    )

    fun advanceShipmentStatus(
        shipmentId: String,
        targetStatus: ShipmentStatus,
        proofNote: String? = null,
    )

    fun reportShipmentIssue(
        shipmentId: String,
        reason: String,
    )
}
