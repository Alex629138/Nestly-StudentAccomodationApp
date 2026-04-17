package com.example.studentaccomodationapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.studentaccomodationapp.data.AppDatabase
import com.example.studentaccomodationapp.data.AccommodationRepository
import com.example.studentaccomodationapp.ui.AccommodationDetailScreen
import com.example.studentaccomodationapp.ui.AccommodationListScreen
import com.example.studentaccomodationapp.ui.AccommodationViewModel
import com.example.studentaccomodationapp.ui.AccommodationViewModelFactory
import com.example.studentaccomodationapp.ui.theme.StudentAccomodationAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = AccommodationRepository(database.accommodationDao())
        
        enableEdgeToEdge()
        setContent {
            StudentAccomodationAppTheme {
                val viewModel: AccommodationViewModel = viewModel(
                    factory = AccommodationViewModelFactory(repository)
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

    NavHost(navController = navController, startDestination = "list") {
        composable("list") {
            AccommodationListScreen(
                viewModel = viewModel,
                onAccommodationClick = { id ->
                    navController.navigate("details/$id")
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