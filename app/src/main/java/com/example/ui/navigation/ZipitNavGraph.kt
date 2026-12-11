package com.example.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.ui.components.ZipitBottomNavBar
import com.example.ui.components.ZipitNavRail
import com.example.ui.components.ZipitTopTab
import com.example.ui.screens.dashboard.DashboardScreen
import com.example.ui.screens.details.ShipmentDetailsScreen
import com.example.ui.screens.history.DeliveryHistoryScreen
import com.example.ui.screens.login.LoginScreen
import com.example.ui.screens.profile.ProfileScreen
import com.example.ui.screens.shipments.AssignedShipmentsScreen
import com.example.ui.screens.splash.SplashScreen
import com.example.ui.theme.ZipitBackground

@Composable
fun ZipitAppRoot() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val activeTab: ZipitTopTab? = when {
        currentDestination?.hasRoute<DashboardRoute>() == true -> ZipitTopTab.DASHBOARD
        currentDestination?.hasRoute<ShipmentsRoute>() == true -> ZipitTopTab.SHIPMENTS
        currentDestination?.hasRoute<HistoryRoute>() == true -> ZipitTopTab.HISTORY
        currentDestination?.hasRoute<ProfileRoute>() == true -> ZipitTopTab.PROFILE
        else -> null
    }

    val navigateToTab: (ZipitTopTab) -> Unit = { tab ->
        val route: Any = when (tab) {
            ZipitTopTab.DASHBOARD -> DashboardRoute
            ZipitTopTab.SHIPMENTS -> ShipmentsRoute
            ZipitTopTab.HISTORY -> HistoryRoute
            ZipitTopTab.PROFILE -> ProfileRoute
        }
        navController.navigate(route) {
            popUpTo(DashboardRoute) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = ZipitBackground,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (!useNavRail && activeTab != null) {
                    ZipitBottomNavBar(
                        currentTab = activeTab,
                        onTabSelected = navigateToTab,
                    )
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useNavRail && activeTab != null) {
                    ZipitNavRail(
                        currentTab = activeTab,
                        onTabSelected = navigateToTab,
                    )
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = SplashRoute,
                        enterTransition = { fadeIn(animationSpec = tween(220)) },
                        exitTransition = { fadeOut(animationSpec = tween(180)) },
                    ) {
                        composable<SplashRoute> {
                            SplashScreen(
                                onSplashComplete = {
                                    navController.navigate(LoginRoute) {
                                        popUpTo<SplashRoute> { inclusive = true }
                                    }
                                },
                            )
                        }

                        composable<LoginRoute> {
                            LoginScreen(
                                onLoginSuccess = {
                                    navController.navigate(DashboardRoute) {
                                        popUpTo<LoginRoute> { inclusive = true }
                                    }
                                },
                            )
                        }

                        composable<DashboardRoute> {
                            DashboardScreen(
                                onOpenShipmentDetails = { shipmentId ->
                                    navController.navigate(ShipmentDetailsRoute(shipmentId))
                                },
                                onViewAllShipments = {
                                    navigateToTab(ZipitTopTab.SHIPMENTS)
                                },
                                onOpenProfile = {
                                    navigateToTab(ZipitTopTab.PROFILE)
                                },
                            )
                        }

                        composable<ShipmentsRoute> {
                            AssignedShipmentsScreen(
                                onOpenShipmentDetails = { shipmentId ->
                                    navController.navigate(ShipmentDetailsRoute(shipmentId))
                                },
                            )
                        }

                        composable<ShipmentDetailsRoute>(
                            enterTransition = {
                                slideIntoContainer(
                                    towards = AnimatedContentTransitionScope.SlideDirection.Start,
                                    animationSpec = tween(260),
                                ) + fadeIn(animationSpec = tween(200))
                            },
                            exitTransition = {
                                fadeOut(animationSpec = tween(180))
                            },
                            popExitTransition = {
                                slideOutOfContainer(
                                    towards = AnimatedContentTransitionScope.SlideDirection.End,
                                    animationSpec = tween(240),
                                ) + fadeOut(animationSpec = tween(180))
                            },
                        ) { backStack ->
                            val args = backStack.toRoute<ShipmentDetailsRoute>()
                            ShipmentDetailsScreen(
                                shipmentId = args.shipmentId,
                                onBackClick = { navController.popBackStack() },
                            )
                        }

                        composable<HistoryRoute> {
                            DeliveryHistoryScreen(
                                onOpenShipmentDetails = { shipmentId ->
                                    navController.navigate(ShipmentDetailsRoute(shipmentId))
                                },
                            )
                        }

                        composable<ProfileRoute> {
                            ProfileScreen(
                                onSignedOut = {
                                    navController.navigate(LoginRoute) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            inclusive = true
                                        }
                                        launchSingleTop = true
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
