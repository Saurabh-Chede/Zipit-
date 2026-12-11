package com.example.data

import com.example.model.DriverProfile
import com.example.model.PackageSpec
import com.example.model.Shipment
import com.example.model.ShipmentPriority
import com.example.model.ShipmentStatus
import com.example.model.TimelineEvent
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object MockShipmentRepository : ShipmentRepository {

    private val _isAuthenticated = MutableStateFlow(false)
    override val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    private val _driverProfile = MutableStateFlow(
        DriverProfile(
            id = "DRV-4092",
            fullName = "Marcus Vance",
            email = "marcus.vance@zipitdelivery.io",
            phone = "+1 (310) 555-0194",
            hubCode = "LAX-04",
            hubName = "Los Angeles Westside Hub",
            vehicleModel = "Mercedes-Benz eSprinter 2500",
            vehiclePlate = "8ZPT-412",
            rating = 4.96,
            totalDeliveries = 1482,
            onTimeRatePercent = 98,
            isOnDuty = true,
            autoAcceptPriority = true,
            shiftNotifications = true,
            hapticScanFeedback = true,
        )
    )
    override val driverProfile: StateFlow<DriverProfile> = _driverProfile.asStateFlow()

    private val _shipments = MutableStateFlow(seedShipments())
    override val shipments: StateFlow<List<Shipment>> = _shipments.asStateFlow()

    override fun getShipmentById(id: String): Shipment? =
        _shipments.value.firstOrNull { it.id == id }

    override suspend fun signIn(emailOrId: String, password: String): Result<Unit> {
        delay(650)
        val trimmedId = emailOrId.trim()
        return if (trimmedId.isBlank() || password.length < 4) {
            Result.failure(IllegalArgumentException("Enter a valid Driver ID / email and password (min 4 chars)."))
        } else {
            _isAuthenticated.value = true
            Result.success(Unit)
        }
    }

    override fun signOut() {
        _isAuthenticated.value = false
    }

    override fun toggleDutyStatus() {
        _driverProfile.update { current ->
            current.copy(isOnDuty = !current.isOnDuty)
        }
    }

    override fun updatePreferences(
        autoAcceptPriority: Boolean?,
        shiftNotifications: Boolean?,
        hapticScanFeedback: Boolean?,
    ) {
        _driverProfile.update { current ->
            current.copy(
                autoAcceptPriority = autoAcceptPriority ?: current.autoAcceptPriority,
                shiftNotifications = shiftNotifications ?: current.shiftNotifications,
                hapticScanFeedback = hapticScanFeedback ?: current.hapticScanFeedback,
            )
        }
    }

    override fun advanceShipmentStatus(
        shipmentId: String,
        targetStatus: ShipmentStatus,
        proofNote: String?,
    ) {
        _shipments.update { list ->
            list.map { shipment ->
                if (shipment.id != shipmentId) {
                    shipment
                } else {
                    val eventTitle = when (targetStatus) {
                        ShipmentStatus.PENDING_PICKUP -> "Manifest Assigned"
                        ShipmentStatus.IN_TRANSIT -> "Departed Origin Hub"
                        ShipmentStatus.OUT_FOR_DELIVERY -> "Arriving in Delivery Zone"
                        ShipmentStatus.DELIVERED -> "Delivered to Recipient"
                        ShipmentStatus.ISSUE_REPORTED -> "Exception Logged"
                    }
                    val eventLocation = when (targetStatus) {
                        ShipmentStatus.IN_TRANSIT -> shipment.pickupHub
                        ShipmentStatus.OUT_FOR_DELIVERY -> shipment.dropoffNeighborhood
                        ShipmentStatus.DELIVERED -> shipment.dropoffAddress
                        else -> shipment.pickupHub
                    }
                    val updatedTimeline = shipment.timeline.map {
                        it.copy(isCompleted = true, isCurrent = false)
                    } + TimelineEvent(
                        id = "evt-${System.currentTimeMillis()}",
                        title = eventTitle,
                        location = eventLocation,
                        timestamp = "Just now",
                        isCompleted = true,
                        isCurrent = targetStatus != ShipmentStatus.DELIVERED,
                    )

                    val updatedCompletedAt =
                        if (targetStatus == ShipmentStatus.DELIVERED) "Today, Just now" else shipment.completedAt

                    if (targetStatus == ShipmentStatus.DELIVERED && shipment.status != ShipmentStatus.DELIVERED) {
                        _driverProfile.update { it.copy(totalDeliveries = it.totalDeliveries + 1) }
                    }

                    shipment.copy(
                        status = targetStatus,
                        completedAt = updatedCompletedAt,
                        proofNote = proofNote ?: shipment.proofNote,
                        timeline = updatedTimeline,
                    )
                }
            }
        }
    }

    override fun reportShipmentIssue(shipmentId: String, reason: String) {
        _shipments.update { list ->
            list.map { shipment ->
                if (shipment.id != shipmentId) {
                    shipment
                } else {
                    val updatedTimeline = shipment.timeline.map {
                        it.copy(isCurrent = false)
                    } + TimelineEvent(
                        id = "evt-${System.currentTimeMillis()}",
                        title = "Delivery Exception: $reason",
                        location = shipment.dropoffNeighborhood,
                        timestamp = "Just now",
                        isCompleted = true,
                        isCurrent = true,
                    )
                    shipment.copy(
                        status = ShipmentStatus.ISSUE_REPORTED,
                        completedAt = "Today, Exception logged",
                        proofNote = reason,
                        timeline = updatedTimeline,
                    )
                }
            }
        }
    }

    private fun seedShipments(): List<Shipment> = listOf(
        Shipment(
            id = "shp-001",
            trackingCode = "ZPT-88421",
            status = ShipmentStatus.OUT_FOR_DELIVERY,
            priority = ShipmentPriority.SAME_DAY,
            recipientName = "Elena Rostova",
            recipientPhone = "+1 (310) 555-0148",
            recipientCompany = "Atelier Nord Studio",
            pickupHub = "LAX-04 Westside Hub",
            pickupAddress = "11820 Olympic Blvd, Los Angeles, CA",
            dropoffAddress = "842 Abbot Kinney Blvd, Suite 2B, Venice, CA",
            dropoffNeighborhood = "Venice • Abbot Kinney",
            distanceKm = 4.2,
            etaWindow = "10:30 – 11:00 AM",
            payoutUsd = 18.50,
            packageSpec = PackageSpec(
                itemCount = 2,
                weightKg = 3.4,
                dimensionsCm = "38 × 28 × 18 cm",
                handlingNote = "Fragile Optical Equipment • Keep Upright",
                requiresSignature = true,
                category = "Studio Hardware",
            ),
            accessInstructions = "Use rear courtyard intercom #204. Reception desk inside glass door.",
            timeline = listOf(
                TimelineEvent("t1", "Order Manifested", "LAX-04 Westside Hub", "07:45 AM", isCompleted = true),
                TimelineEvent("t2", "Loaded onto eSprinter #14", "LAX-04 Bay 3", "08:30 AM", isCompleted = true),
                TimelineEvent("t3", "Out for Final Mile Delivery", "Venice Corridor", "10:05 AM", isCompleted = true, isCurrent = true),
            ),
        ),
        Shipment(
            id = "shp-002",
            trackingCode = "ZPT-88437",
            status = ShipmentStatus.OUT_FOR_DELIVERY,
            priority = ShipmentPriority.EXPRESS,
            recipientName = "Devon Takahashi",
            recipientPhone = "+1 (310) 555-0172",
            recipientCompany = "Kinetix Architecture",
            pickupHub = "LAX-04 Westside Hub",
            pickupAddress = "11820 Olympic Blvd, Los Angeles, CA",
            dropoffAddress = "1450 2nd St, Floor 4, Santa Monica, CA",
            dropoffNeighborhood = "Downtown Santa Monica",
            distanceKm = 6.8,
            etaWindow = "11:15 – 11:45 AM",
            payoutUsd = 15.25,
            packageSpec = PackageSpec(
                itemCount = 1,
                weightKg = 1.8,
                dimensionsCm = "90 × 12 × 12 cm",
                handlingNote = "Architectural Tube • Do Not Bend",
                requiresSignature = true,
                category = "Blueprints & Print",
            ),
            accessInstructions = "Deliver to 4th floor reception; elevator code 4410#.",
            timeline = listOf(
                TimelineEvent("t1", "Order Manifested", "LAX-04 Westside Hub", "08:00 AM", isCompleted = true),
                TimelineEvent("t2", "Sorted & Scanned", "LAX-04 Bay 3", "08:42 AM", isCompleted = true),
                TimelineEvent("t3", "Out for Final Mile Delivery", "Santa Monica Blvd", "10:18 AM", isCompleted = true, isCurrent = true),
            ),
        ),
        Shipment(
            id = "shp-003",
            trackingCode = "ZPT-88450",
            status = ShipmentStatus.IN_TRANSIT,
            priority = ShipmentPriority.STANDARD,
            recipientName = "Nadia Al-Mansoor",
            recipientPhone = "+1 (310) 555-0129",
            recipientCompany = null,
            pickupHub = "LAX-04 Westside Hub",
            pickupAddress = "11820 Olympic Blvd, Los Angeles, CA",
            dropoffAddress = "2714 Main St, Apt 12, Santa Monica, CA",
            dropoffNeighborhood = "Ocean Park",
            distanceKm = 8.1,
            etaWindow = "12:00 – 12:45 PM",
            payoutUsd = 12.00,
            packageSpec = PackageSpec(
                itemCount = 3,
                weightKg = 5.6,
                dimensionsCm = "42 × 34 × 24 cm",
                handlingNote = "Standard Parcel • Safe Drop Permitted",
                requiresSignature = false,
                category = "Home Goods",
            ),
            accessInstructions = "Leave inside parcel locker in lobby if concierge is away.",
            timeline = listOf(
                TimelineEvent("t1", "Order Manifested", "LAX-04 Westside Hub", "08:15 AM", isCompleted = true),
                TimelineEvent("t2", "In Transit on Route W-12", "Lincoln Blvd", "09:50 AM", isCompleted = true, isCurrent = true),
            ),
        ),
        Shipment(
            id = "shp-004",
            trackingCode = "ZPT-88464",
            status = ShipmentStatus.PENDING_PICKUP,
            priority = ShipmentPriority.SAME_DAY,
            recipientName = "Dr. Julian Mercer",
            recipientPhone = "+1 (310) 555-0188",
            recipientCompany = "Pacific Dental Lab",
            pickupHub = "SM-02 Medical Annex",
            pickupAddress = "2021 Santa Monica Blvd, Santa Monica, CA",
            dropoffAddress = "11645 Wilshire Blvd, Suite 700, Los Angeles, CA",
            dropoffNeighborhood = "Brentwood",
            distanceKm = 5.4,
            etaWindow = "01:10 – 01:45 PM",
            payoutUsd = 22.00,
            packageSpec = PackageSpec(
                itemCount = 1,
                weightKg = 1.2,
                dimensionsCm = "24 × 20 × 16 cm",
                handlingNote = "Temperature Sensitive • Priority Medical Courier",
                requiresSignature = true,
                category = "Medical Supply",
            ),
            accessInstructions = "Pick up from Lab Dispatch Window B; verify seal ID #9931.",
            timeline = listOf(
                TimelineEvent("t1", "Priority Dispatch Requested", "SM-02 Medical Annex", "09:40 AM", isCompleted = true, isCurrent = true),
            ),
        ),
        Shipment(
            id = "shp-005",
            trackingCode = "ZPT-88479",
            status = ShipmentStatus.PENDING_PICKUP,
            priority = ShipmentPriority.EXPRESS,
            recipientName = "Clara Lindqvist",
            recipientPhone = "+1 (310) 555-0163",
            recipientCompany = "Monolith Coffee Roasters",
            pickupHub = "CC-01 Culver Roastery",
            pickupAddress = "8830 Washington Blvd, Culver City, CA",
            dropoffAddress = "3915 Sepulveda Blvd, Culver City, CA",
            dropoffNeighborhood = "Culver City",
            distanceKm = 3.9,
            etaWindow = "02:00 – 02:30 PM",
            payoutUsd = 14.75,
            packageSpec = PackageSpec(
                itemCount = 4,
                weightKg = 11.2,
                dimensionsCm = "50 × 40 × 30 cm",
                handlingNote = "Heavy Boxes • Use Folding Dolly",
                requiresSignature = false,
                category = "Wholesale F&B",
            ),
            accessInstructions = "Side alley loading zone open until 3:00 PM.",
            timeline = listOf(
                TimelineEvent("t1", "Scheduled for Afternoon Wave", "CC-01 Culver Roastery", "09:55 AM", isCompleted = true, isCurrent = true),
            ),
        ),
        // Historical / Completed Deliveries
        Shipment(
            id = "shp-101",
            trackingCode = "ZPT-88390",
            status = ShipmentStatus.DELIVERED,
            priority = ShipmentPriority.EXPRESS,
            recipientName = "Soren Patel",
            recipientPhone = "+1 (310) 555-0115",
            recipientCompany = "Verve Sound Lab",
            pickupHub = "LAX-04 Westside Hub",
            pickupAddress = "11820 Olympic Blvd, Los Angeles, CA",
            dropoffAddress = "12101 Olympic Blvd, Suite 102, Los Angeles, CA",
            dropoffNeighborhood = "West Los Angeles",
            distanceKm = 2.6,
            etaWindow = "09:00 – 09:30 AM",
            completedAt = "Today, 09:14 AM",
            payoutUsd = 16.00,
            packageSpec = PackageSpec(
                itemCount = 2,
                weightKg = 4.1,
                dimensionsCm = "40 × 30 × 22 cm",
                handlingNote = "Audio Monitor Components",
                requiresSignature = true,
                category = "Electronics",
            ),
            accessInstructions = "Ring studio bell at front gate.",
            proofNote = "Signed by S. Patel at studio reception",
            timeline = listOf(
                TimelineEvent("t1", "Order Manifested", "LAX-04 Westside Hub", "07:30 AM", isCompleted = true),
                TimelineEvent("t2", "Out for Delivery", "West Los Angeles", "08:50 AM", isCompleted = true),
                TimelineEvent("t3", "Delivered to Recipient", "12101 Olympic Blvd", "09:14 AM", isCompleted = true),
            ),
        ),
        Shipment(
            id = "shp-102",
            trackingCode = "ZPT-88374",
            status = ShipmentStatus.DELIVERED,
            priority = ShipmentPriority.STANDARD,
            recipientName = "Hannah Brooks",
            recipientPhone = "+1 (310) 555-0133",
            recipientCompany = null,
            pickupHub = "LAX-04 Westside Hub",
            pickupAddress = "11820 Olympic Blvd, Los Angeles, CA",
            dropoffAddress = "1942 Sawtelle Blvd, Apt 305, Los Angeles, CA",
            dropoffNeighborhood = "Sawtelle",
            distanceKm = 3.1,
            etaWindow = "08:15 – 08:45 AM",
            completedAt = "Today, 08:38 AM",
            payoutUsd = 11.50,
            packageSpec = PackageSpec(
                itemCount = 1,
                weightKg = 0.9,
                dimensionsCm = "26 × 20 × 8 cm",
                handlingNote = "Apparel Parcel • Standard",
                requiresSignature = false,
                category = "Retail",
            ),
            accessInstructions = "Placed inside secure mailroom locker #18.",
            proofNote = "Delivered to smart parcel locker #18",
            timeline = listOf(
                TimelineEvent("t1", "Order Manifested", "LAX-04 Westside Hub", "07:15 AM", isCompleted = true),
                TimelineEvent("t2", "Out for Delivery", "Sawtelle Corridor", "08:05 AM", isCompleted = true),
                TimelineEvent("t3", "Delivered to Recipient", "1942 Sawtelle Blvd", "08:38 AM", isCompleted = true),
            ),
        ),
        Shipment(
            id = "shp-103",
            trackingCode = "ZPT-88312",
            status = ShipmentStatus.ISSUE_REPORTED,
            priority = ShipmentPriority.SAME_DAY,
            recipientName = "Owen Gallagher",
            recipientPhone = "+1 (310) 555-0199",
            recipientCompany = "Gallagher Legal",
            pickupHub = "LAX-04 Westside Hub",
            pickupAddress = "11820 Olympic Blvd, Los Angeles, CA",
            dropoffAddress = "10940 Wilshire Blvd, Suite 1600, Los Angeles, CA",
            dropoffNeighborhood = "Westwood",
            distanceKm = 4.9,
            etaWindow = "Yesterday, 04:30 PM",
            completedAt = "Yesterday, 04:48 PM",
            payoutUsd = 19.00,
            packageSpec = PackageSpec(
                itemCount = 1,
                weightKg = 1.4,
                dimensionsCm = "34 × 25 × 5 cm",
                handlingNote = "Confidential Legal Courier • ID Verification",
                requiresSignature = true,
                category = "Documents",
            ),
            accessInstructions = "Security desk requires suite authorization.",
            proofNote = "Suite closed at arrival; rescheduled for next window",
            timeline = listOf(
                TimelineEvent("t1", "Order Manifested", "LAX-04 Westside Hub", "Yesterday, 02:10 PM", isCompleted = true),
                TimelineEvent("t2", "Out for Delivery", "Westwood", "Yesterday, 03:55 PM", isCompleted = true),
                TimelineEvent("t3", "Delivery Exception: Suite Closed", "10940 Wilshire Blvd", "Yesterday, 04:48 PM", isCompleted = true, isCurrent = true),
            ),
        ),
        Shipment(
            id = "shp-104",
            trackingCode = "ZPT-88295",
            status = ShipmentStatus.DELIVERED,
            priority = ShipmentPriority.STANDARD,
            recipientName = "Maya Lin-Castillo",
            recipientPhone = "+1 (310) 555-0154",
            recipientCompany = "Form & Vessel Ceramics",
            pickupHub = "LAX-04 Westside Hub",
            pickupAddress = "11820 Olympic Blvd, Los Angeles, CA",
            dropoffAddress = "3321 Pico Blvd, Santa Monica, CA",
            dropoffNeighborhood = "Sunset Park",
            distanceKm = 4.4,
            etaWindow = "Yesterday, 02:00 PM",
            completedAt = "Yesterday, 01:52 PM",
            payoutUsd = 14.00,
            packageSpec = PackageSpec(
                itemCount = 2,
                weightKg = 6.2,
                dimensionsCm = "36 × 36 × 28 cm",
                handlingNote = "Fragile Ceramics • Double Boxed",
                requiresSignature = true,
                category = "Art & Craft",
            ),
            accessInstructions = "Front showroom entrance.",
            proofNote = "Signed by M. Lin-Castillo at showroom desk",
            timeline = listOf(
                TimelineEvent("t1", "Order Manifested", "LAX-04 Westside Hub", "Yesterday, 11:20 AM", isCompleted = true),
                TimelineEvent("t2", "Out for Delivery", "Sunset Park", "Yesterday, 01:10 PM", isCompleted = true),
                TimelineEvent("t3", "Delivered to Recipient", "3321 Pico Blvd", "Yesterday, 01:52 PM", isCompleted = true),
            ),
        ),
    )
}
