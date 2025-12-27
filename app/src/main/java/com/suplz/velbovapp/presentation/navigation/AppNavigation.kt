package com.suplz.velbovapp.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.suplz.velbovapp.presentation.MainViewModel
import com.suplz.velbovapp.presentation.screen.auth.login.LoginScreen
import com.suplz.velbovapp.presentation.screen.auth.register.RegisterScreen
import com.suplz.velbovapp.presentation.screen.booking.BookingScreen
import com.suplz.velbovapp.presentation.screen.catalog.CatalogScreen
import com.suplz.velbovapp.presentation.screen.details.ServiceDetailScreen
import com.suplz.velbovapp.presentation.screen.profile.ProfileScreen

@Composable
fun AppNavigation(
    mainViewModel: MainViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    val startDestination by mainViewModel.startDestination.collectAsState()

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                onNavigateToCatalog = {
                    navController.navigate(Screen.Catalog.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToCatalog = {
                    navController.navigate(Screen.Catalog.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Catalog.route) {
            CatalogScreen(
                onNavigateToDetails = { id -> navController.navigate(Screen.ServiceDetails.createRoute(id)) },
                onNavigateToProfile = { navController.navigate(Screen.Profile.route) }
            )
        }

        composable(
            route = Screen.ServiceDetails.route,
            arguments = listOf(navArgument("serviceId") { type = NavType.LongType })
        ) {
            ServiceDetailScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToBooking = { id -> navController.navigate(Screen.Booking.createRoute(id)) }
            )
        }

        composable(
            route = Screen.Booking.route,
            arguments = listOf(navArgument("serviceId") { type = NavType.LongType })
        ) {
            BookingScreen(
                onNavigateBack = { navController.popBackStack() },
                onBookingSuccess = {
                    navController.navigate(Screen.Profile.route) {
                        popUpTo(Screen.Catalog.route)
                    }
                }
            )
        }

        composable(Screen.Profile.route) {
            ProfileScreen(
                onNavigateBack = { navController.popBackStack() },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0)
                    }
                }
            )
        }
    }
}