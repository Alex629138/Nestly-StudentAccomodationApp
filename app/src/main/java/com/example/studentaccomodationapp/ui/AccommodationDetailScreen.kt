package com.example.studentaccomodationapp.ui

import android.widget.Space
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.studentaccomodationapp.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccommodationDetailScreen(
    accommodationId: Int,
    viewModel: AccommodationViewModel,
    currentUserEmail: String,
    onChatClick: (Int, String, String) -> Unit,
    onBackClick: () -> Unit
) {
    var accommodation by remember {
        mutableStateOf(viewModel.getAccommodationFromCache(accommodationId))
    }
    var isReserved by remember { mutableStateOf(accommodation?.isReserved ?: false) }
    var showSnackbar by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val notifications by viewModel.notifications.collectAsState()
    var showNotifications by remember { mutableStateOf(false) }

    LaunchedEffect(accommodationId) {
        if (accommodation == null) {
            val fetched = viewModel.getAccommodationById(accommodationId)
            accommodation = fetched
            isReserved = fetched?.isReserved ?: false
        } else {
            isReserved = accommodation?.isReserved ?: false
        }
    }

    LaunchedEffect(notifications) {
        if (notifications.isNotEmpty()) {
            snackbarHostState.showSnackbar(
                message = notifications.first().message,
                duration = SnackbarDuration.Short
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Property Details",
                        color = Black,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Blue
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showNotifications = !showNotifications }) {
                        Icon(
                            imageVector = if (notifications.isNotEmpty()) Icons.Filled.Notifications else Icons.Filled.Notifications,
                            contentDescription = "Notifications",
                            tint = if (notifications.isNotEmpty()) Blue else Gray
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = White
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = White
    ) { padding ->
        accommodation?.let { item ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState())
                    .background(White)
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                AsyncImage(
                    model = item.imageUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Black
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Location: ${item.location}",
                    style = MaterialTheme.typography.titleMedium,
                    color = Black
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Price: P${item.price.toInt()} per month",
                    style = MaterialTheme.typography.titleMedium,
                    color = Black,
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    AmenityIcon(icon = Icons.Default.Home, label = "${item.bedrooms} Bed")
                    AmenityIcon(icon = Icons.Default.Check, label = "${item.bathrooms} Bath")
                    if (item.wifi) {
                        AmenityIcon(icon = Icons.Default.Check, label = "WiFi")
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "About this property",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Black
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.titleMedium,
                    color = Black
                )

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        onChatClick(accommodationId, item.title, item.contactInfo)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Blue,
                        contentColor = White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        "Contact Landlord",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (isReserved) {
                    val reservations by viewModel.getStudentReservations(currentUserEmail).collectAsState(initial = emptyList())
                    val currentReservation = reservations.find { it.accommodationId == accommodationId }
                    
                    if (currentReservation?.isDepositPaid == true) {
                        Button(
                            onClick = {},
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            enabled = false,
                            colors = ButtonDefaults.buttonColors(
                                disabledContainerColor = Green,
                                disabledContentColor = White
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.Check, "Deposit Paid")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Deposit Paid",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Button(
                            onClick = {
                                currentReservation?.let { viewModel.payDeposit(it.id) }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Green,
                                contentColor = White
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                "Pay Deposit (Dummy)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    Button(
                        onClick = {
                            viewModel.reserveAccommodation(accommodationId, currentUserEmail)
                            isReserved = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = White,
                            contentColor = Blue
                        ),
                        border = BorderStroke(2.dp, Blue),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            "Reserve Property",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))

                AnimatedVisibility(visible = showNotifications && notifications.isNotEmpty()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Notifications", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(8.dp))
                            notifications.take(5).forEach { notification ->
                                Row(modifier = Modifier.padding(vertical = 4.dp)) {
                                    Icon(
                                        imageVector = if (notification.type == NotificationType.NEW_LISTING) Icons.Filled.Home else Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(notification.title, fontWeight = FontWeight.Medium, color = Black)
                                        Text(notification.message, style = MaterialTheme.typography.bodySmall, color = Gray)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } ?: run {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(White),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Blue)
            }
        }
    }
}

@Composable
fun AmenityIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = label, tint = Blue, modifier = Modifier.size(24.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = Black)
    }
}