package com.suplz.velbovapp.presentation.navigation

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Catalog : Screen("catalog")
    data object Profile : Screen("profile")

    data object ServiceDetails : Screen("service_details/{serviceId}") {
        fun createRoute(serviceId: Long) = "service_details/$serviceId"
    }

    data object Booking : Screen("booking/{serviceId}") {
        fun createRoute(serviceId: Long) = "booking/$serviceId"
    }
}