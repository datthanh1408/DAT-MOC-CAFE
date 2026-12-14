package com.example.datmoccoffee.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.datmoccoffee.domain.model.UserRole
import com.example.datmoccoffee.feature.admin.AdminMainScreen
import com.example.datmoccoffee.feature.auth.AuthViewModel
import com.example.datmoccoffee.feature.auth.LoginScreen
import com.example.datmoccoffee.feature.customer.CustomerMainScreen
import com.example.datmoccoffee.feature.staff.StaffMainScreen

object DatMocDestinations {
    const val LOGIN = "login"
    const val CUSTOMER_HOME = "customer_home"
    const val STAFF_PORTAL = "staff_portal"
    const val ADMIN_PORTAL = "admin_portal"
}

@Composable
fun DatMocNavGraph(authViewModel: AuthViewModel) {
    val navController = rememberNavController()

    fun logout() {
        authViewModel.logout()
        navController.popBackStack(DatMocDestinations.LOGIN, inclusive = false)
    }
    NavHost(
        navController = navController,
        startDestination = DatMocDestinations.LOGIN
    ) {
        composable(DatMocDestinations.LOGIN) {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = { role ->
                    val target = when (role) {
                        UserRole.CUSTOMER -> DatMocDestinations.CUSTOMER_HOME
                        UserRole.STAFF -> DatMocDestinations.STAFF_PORTAL
                        UserRole.ADMIN -> DatMocDestinations.ADMIN_PORTAL
                    }
                    navController.navigate(target)
                }
            )
        }

        composable(DatMocDestinations.CUSTOMER_HOME) {
            if (authViewModel.accountId.isBlank() || authViewModel.currentRole.value != UserRole.CUSTOMER) {
                androidx.compose.runtime.LaunchedEffect(Unit) { logout() }
                return@composable
            }
            CustomerMainScreen(
                authViewModel = authViewModel,
                onSwitchRoleClick = ::logout
            )
        }

        composable(DatMocDestinations.STAFF_PORTAL) {
            if (authViewModel.accountId.isBlank() || authViewModel.currentRole.value != UserRole.STAFF) {
                androidx.compose.runtime.LaunchedEffect(Unit) { logout() }
                return@composable
            }
            StaffMainScreen(
                onSwitchRoleClick = ::logout
            )
        }

        composable(DatMocDestinations.ADMIN_PORTAL) {
            if (authViewModel.accountId.isBlank() || authViewModel.currentRole.value != UserRole.ADMIN) {
                androidx.compose.runtime.LaunchedEffect(Unit) { logout() }
                return@composable
            }
            AdminMainScreen(
                onSwitchRoleClick = ::logout
            )
        }
    }
}