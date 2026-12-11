package com.example.model

enum class ShipmentStatus(val label: String) {
    PENDING_PICKUP("Pending Pickup"),
    IN_TRANSIT("In Transit"),
    OUT_FOR_DELIVERY("Out for Delivery"),
    DELIVERED("Delivered"),
    ISSUE_REPORTED("Issue Reported"),
}

enum class ShipmentPriority(val label: String) {
    STANDARD("Standard"),
    EXPRESS("Express"),
    SAME_DAY("Same-Day"),
}

data class PackageSpec(
    val itemCount: Int,
    val weightKg: Double,
    val dimensionsCm: String,
    val handlingNote: String,
    val requiresSignature: Boolean,
    val category: String,
)

data class TimelineEvent(
    val id: String,
    val title: String,
    val location: String,
    val timestamp: String,
    val isCompleted: Boolean,
    val isCurrent: Boolean = false,
)

data class Shipment(
    val id: String,
    val trackingCode: String,
    val status: ShipmentStatus,
    val priority: ShipmentPriority,
    val recipientName: String,
    val recipientPhone: String,
    val recipientCompany: String? = null,
    val pickupHub: String,
    val pickupAddress: String,
    val dropoffAddress: String,
    val dropoffNeighborhood: String,
    val distanceKm: Double,
    val etaWindow: String,
    val completedAt: String? = null,
    val payoutUsd: Double,
    val packageSpec: PackageSpec,
    val accessInstructions: String,
    val proofNote: String? = null,
    val timeline: List<TimelineEvent>,
) {
    val isActive: Boolean
        get() = status == ShipmentStatus.PENDING_PICKUP ||
            status == ShipmentStatus.IN_TRANSIT ||
            status == ShipmentStatus.OUT_FOR_DELIVERY
}

data class DriverProfile(
    val id: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val hubCode: String,
    val hubName: String,
    val vehicleModel: String,
    val vehiclePlate: String,
    val rating: Double,
    val totalDeliveries: Int,
    val onTimeRatePercent: Int,
    val isOnDuty: Boolean,
    val autoAcceptPriority: Boolean,
    val shiftNotifications: Boolean,
    val hapticScanFeedback: Boolean,
)
