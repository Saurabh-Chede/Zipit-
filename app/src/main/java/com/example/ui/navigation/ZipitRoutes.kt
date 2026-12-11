package com.example.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
object SplashRoute

@Serializable
object LoginRoute

@Serializable
object DashboardRoute

@Serializable
object ShipmentsRoute

@Serializable
data class ShipmentDetailsRoute(val shipmentId: String)

@Serializable
object HistoryRoute

@Serializable
object ProfileRoute
