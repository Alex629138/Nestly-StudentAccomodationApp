package com.example.studentaccomodationapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.studentaccomodationapp.data.AppDatabase
import com.example.studentaccomodationapp.data.AccommodationRepository
import com.example.studentaccomodationapp.data.AuthRepository
import com.example.studentaccomodationapp.ui.*
import com.example.studentaccomodationapp.ui.theme.StudentAccomodationAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = AccommodationRepository(database.accommodationDao())
        val authRepository = AuthRepository(database.userDao())
        
        enableEdgeToEdge()
        setContent {
            StudentAccomodationAppTheme {
                val viewModel: AccommodationViewModel = viewModel(
                    factory = AccommodationViewModelFactory(repository, authRepository)
                )

                LaunchedEffect(Unit) {
                    viewModel.seedDatabase()
                }

                AccommodationApp(viewModel)
            }
        }
    }
}

@Composable
fun AccommodationApp(viewModel: AccommodationViewModel) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            LoginScreen(
                viewModel = viewModel,
                onLoginSuccess = { user ->
                    val destination = if (user.role == "STUDENT") "student_portal" else "landlord_portal"
                    navController.navigate(destination) {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onNavigateToSignup = { navController.navigate("signup") }
            )
        }
        composable("signup") {
            SignupScreen(
                viewModel = viewModel,
                onSignupSuccess = { navController.navigate("login") },
                onNavigateToLogin = { navController.popBackStack() }
            )
        }
        composable("student_portal") {
            AccommodationListScreen(
                viewModel = viewModel,
                onAccommodationClick = { id ->
                    navController.navigate("details/$id")
                },
                onLogout = {
                    viewModel.logout()
                    navController.navigate("login") {
                        popUpTo("student_portal") { inclusive = true }
                    }
                }
            )
        }
        composable("landlord_portal") {
            LandlordPortalScreen(
                viewModel = viewModel,
                onLogout = {
                    viewModel.logout()
                    navController.navigate("login") {
                        popUpTo("landlord_portal") { inclusive = true }
                    }
                }
            )
        }
        composable(
            route = "details/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: 0
            AccommodationDetailScreen(
                accommodationId = id,
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
