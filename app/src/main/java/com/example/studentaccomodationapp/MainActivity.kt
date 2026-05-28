package com.example.studentaccomodationapp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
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
import com.example.studentaccomodationapp.data.ReservationRepository
import com.example.studentaccomodationapp.notification.NotificationHelper
import com.example.studentaccomodationapp.ui.*
import com.example.studentaccomodationapp.ui.theme.StudentAccommodationAppTheme

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        // Handle permission result if needed
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        val database = AppDatabase.getDatabase(applicationContext)
        val repository = AccommodationRepository(database.accommodationDao())
        val authRepository = AuthRepository(database.userDao())
        val messageRepository = MessageRepository(database.messageDao())
        val reservationRepository = ReservationRepository(database.reservationDao())
        val notificationHelper = NotificationHelper(applicationContext)

        val viewModelFactory = AccommodationViewModelFactory(
            repository,
            authRepository,
            messageRepository,
            reservationRepository,
            notificationHelper
        )

        enableEdgeToEdge()
        setContent {
            val viewModel: AccommodationViewModel = viewModel(factory = viewModelFactory)

            LaunchedEffect(Unit) {
                viewModel.seedDatabase()
                viewModel.loadAccommodations()
                viewModel.loadFeatured()
                viewModel.loadSaved()
            }

            StudentAccommodationAppTheme {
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

    var bottomTabRoute by remember { mutableStateOf<String?>("home") }

    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            LoginScreen(
                viewModel = viewModel,
                onLoginSuccess = { user ->
                    val destination = if (user.role == "STUDENT") "main" else "landlord_portal"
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
        composable("main") {
            MainScreen(
                viewModel = viewModel,
                currentRoute = bottomTabRoute,
                onTabNavigate = { route ->
                    bottomTabRoute = route
                },
                onAccommodationClick = { id ->
                    navController.navigate("details/$id")
                },
                onMessageClick = { accId, title, email ->
                    navController.navigate(
                        "chat/$accId/${
                            java.net.URLEncoder.encode(
                                title,
                                "UTF-8"
                            )
                        }/${java.net.URLEncoder.encode(email, "UTF-8")}"
                    )
                },
                onLogout = {
                    viewModel.logout()
                    navController.navigate("login") {
                        popUpTo("main") { inclusive = true }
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
                    navController.navigate(
                        "chat/$accId/${
                            java.net.URLEncoder.encode(
                                title,
                                "UTF-8"
                            )
                        }/${java.net.URLEncoder.encode(otherEmail, "UTF-8")}"
                    )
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
                    navController.navigate(
                        "chat/$accId/${
                            java.net.URLEncoder.encode(
                                title,
                                "UTF-8"
                            )
                        }/${java.net.URLEncoder.encode(landlordEmail, "UTF-8")}"
                    )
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
            val landlordEmail = java.net.URLDecoder.decode(
                backStackEntry.arguments?.getString("landlordEmail") ?: "", "UTF-8"
            )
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

@Composable
fun MainScreen(
    viewModel: AccommodationViewModel,
    currentRoute: String?,
    onTabNavigate: (String) -> Unit,
    onAccommodationClick: (Int) -> Unit,
    onMessageClick: (Int, String, String) -> Unit,
    onLogout: () -> Unit
) {
    when (currentRoute) {
        "home" -> AccommodationListScreen(
            viewModel = viewModel,
            onAccommodationClick = onAccommodationClick,
            onLogout = onLogout,
            showBottomBar = true,
            currentRoute = currentRoute,
            onTabNavigate = onTabNavigate
        )
        "profile" -> ProfileScreen(
            viewModel = viewModel,
            onLogout = onLogout,
            currentRoute = currentRoute,
            onTabNavigate = onTabNavigate,
            modifier = Modifier.fillMaxSize()
        )

        "reservations" -> ReservationsScreen(
            viewModel = viewModel,
            currentUserEmail = viewModel.currentUser.value?.email ?: "",
            showBottomBar = true,
            currentRoute = currentRoute,
            onTabNavigate = onTabNavigate,
            onBackClick = { }
        )

        else -> AccommodationListScreen(
            viewModel = viewModel,
            onAccommodationClick = onAccommodationClick,
            onLogout = onLogout,
            showBottomBar = true,
            currentRoute = currentRoute,
            onTabNavigate = onTabNavigate
        )
    }
}