package com.example.studentaccomodationapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.studentaccomodationapp.data.Reservation
import com.example.studentaccomodationapp.ui.theme.Black
import com.example.studentaccomodationapp.ui.theme.Blue
import com.example.studentaccomodationapp.ui.theme.Green
import com.example.studentaccomodationapp.ui.theme.White


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReservationsScreen(
    viewModel: AccommodationViewModel,
    currentUserEmail: String,
    showBottomBar: Boolean = false,
    currentRoute: String? = null,
    onTabNavigate: ((String) -> Unit)? = null,
    onBackClick: () -> Unit
) {
    val reservations by viewModel.getStudentReservations(currentUserEmail).collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("My Reservations", fontWeight = FontWeight.Bold, color = Black)
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Blue)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = White)
            )
        },bottomBar = {
            if (showBottomBar) {
                BottomNavigationBar(
                    currentRoute = currentRoute,
                    onNavigate = { onTabNavigate?.invoke(it) }
                )
            }
        },
        containerColor = White
    ) { padding ->
        if (reservations.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("No reservations yet", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Reserve a property from the details page", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(reservations.size) { index ->
                    val reservation = reservations[index]
                    ReservationCard(reservation = reservation, viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
private fun ReservationCard(
    reservation: Reservation,
    viewModel: AccommodationViewModel
) {
    val accommodation = remember(reservation.accommodationId) {
        mutableStateOf(viewModel.getAccommodationFromCache(reservation.accommodationId))
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            accommodation.value?.let { acc ->
                Text(
                    text = acc.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Black
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = acc.location,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Black
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "P${acc.price.toInt()}/month",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Black
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Reserved on: ${formatDate(reservation.timestamp)}",
                style = MaterialTheme.typography.bodySmall,
                color = Blue
            )

            Spacer(modifier = Modifier.height(8.dp))

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = when (reservation.status) {
                        "confirmed" -> Green
                        "cancelled" -> Color.Red
                        else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                    }
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "Status: ${reservation.status.replaceFirstChar { it.uppercase() }}",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = Blue
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (reservation.isDepositPaid) {
                Surface(
                    color = Green.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Deposit Paid",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = Green,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Surface(
                    color = Color.Red.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Deposit Pending",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Red,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

private fun formatDate(timestamp: Long): String {
    val sdf = java.text.SimpleDateFormat("MMM d, yyyy", java.util.Locale.getDefault())
    return sdf.format(java.util.Date(timestamp))
}