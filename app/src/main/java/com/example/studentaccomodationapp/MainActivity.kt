package com.example.studentaccomodationapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.studentaccomodationapp.data.AppDatabase
import com.example.studentaccomodationapp.data.AccommodationRepository
import com.example.studentaccomodationapp.data.AuthRepository
import com.example.studentaccomodationapp.data.MessageRepository
import com.example.studentaccomodationapp.ui.*
import com.example.studentaccomodationapp.ui.theme.StudentAccomodationAppTheme
import com.example.studentaccomodationapp.ui.theme.ThemeManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = AccommodationRepository(database.accommodationDao())
        val authRepository = AuthRepository(database.userDao())
        val messageRepository = MessageRepository(database.messageDao())
        
        val viewModelFactory = AccommodationViewModelFactory(repository, authRepository, messageRepository)

        enableEdgeToEdge()
        setContent {
            val viewModel: AccommodationViewModel = viewModel(factory = viewModelFactory)
            
            // Seed database if empty
            LaunchedEffect(Unit) {
                viewModel.seedDatabase()
            }
            
            StudentAccomodationAppTheme {
                AccommodationApp(viewModel)
            }
        }
    }
}

@Composable
fun AccommodationApp(viewModel: AccommodationViewModel) {
    val navController = rememberNavController()
    val currentUser by viewModel.currentUser.collectAsState()
    val currentUserEmail = currentUser?.email ?: ""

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
                onMessagesClick = {
                    navController.navigate("messages")
                },
                onLogout = {
                    viewModel.logout()
                    navController.navigate("login") {
                        popUpTo("landlord_portal") { inclusive = true }
                    }
                }
            )
        }
        composable("messages") {
            MessagesScreen(
                currentUserEmail = currentUserEmail,
                viewModel = viewModel,
                onMessageClick = { accId, title, otherEmail ->
                    navController.navigate("chat/$accId/${java.net.URLEncoder.encode(title, "UTF-8")}/${java.net.URLEncoder.encode(otherEmail, "UTF-8")}")
                },
                onBackClick = { navController.popBackStack() }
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
                currentUserEmail = currentUserEmail,
                onChatClick = { accId, title, landlordEmail ->
                    navController.navigate("chat/$accId/${java.net.URLEncoder.encode(title, "UTF-8")}/${java.net.URLEncoder.encode(landlordEmail, "UTF-8")}")
                },
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(
            route = "chat/{accommodationId}/{title}/{landlordEmail}",
            arguments = listOf(
                navArgument("accommodationId") { type = NavType.IntType },
                navArgument("title") { type = NavType.StringType },
                navArgument("landlordEmail") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val accommodationId = backStackEntry.arguments?.getInt("accommodationId") ?: 0
            val title = backStackEntry.arguments?.getString("title") ?: ""
            val landlordEmail = java.net.URLDecoder.decode(backStackEntry.arguments?.getString("landlordEmail") ?: "", "UTF-8")
            ChatScreen(
                accommodationId = accommodationId,
                accommodationTitle = title,
                otherUserEmail = landlordEmail,
                currentUserEmail = currentUserEmail,
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
