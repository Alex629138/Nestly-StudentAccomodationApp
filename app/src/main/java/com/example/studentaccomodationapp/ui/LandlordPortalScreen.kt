package com.example.studentaccomodationapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.studentaccomodationapp.data.Accommodation
import com.example.studentaccomodationapp.ui.theme.Brown
import com.example.studentaccomodationapp.ui.theme.Vanilla
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LandlordPortalScreen(
    viewModel: AccommodationViewModel,
    onLogout: () -> Unit
) {
    val user by viewModel.currentUser.collectAsState()
    val myListings by viewModel.landlordAccommodations.collectAsState()
    var showAddListingDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Column {
                        Text("Landlord Portal", color = Brown, style = MaterialTheme.typography.titleLarge)
                        user?.let {
                            Text(
                                "Welcome, ${it.firstName} ${it.lastName}", 
                                color = Brown.copy(alpha = 0.7f), 
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Logout", tint = Brown)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Vanilla)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddListingDialog = true },
                containerColor = Brown,
                contentColor = Vanilla,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("New Listing") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Vanilla)
        ) {
            if (myListings.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Home, contentDescription = null, modifier = Modifier.size(64.dp), tint = Brown.copy(alpha = 0.3f))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("No listings yet", color = Brown.copy(alpha = 0.5f))
                    }
                }
            } else {
                Text(
                    text = "My Listings",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleLarge,
                    color = Brown,
                    fontWeight = FontWeight.Bold
                )
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 80.dp, start = 16.dp, end = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(myListings) { accommodation ->
                        LandlordAccommodationCard(accommodation)
                    }
                }
            }
        }

        if (showAddListingDialog) {
            AddListingDialog(
                landlordEmail = user?.email ?: "",
                onDismiss = { showAddListingDialog = false },
                onConfirm = { newAccommodation ->
                    scope.launch {
                        viewModel.insertAccommodation(newAccommodation)
                        showAddListingDialog = false
                    }
                }
            )
        }
    }
}

@Composable
fun LandlordAccommodationCard(accommodation: Accommodation) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Vanilla),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .height(120.dp)
                .fillMaxWidth()
        ) {
            AsyncImage(
                model = accommodation.imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .width(120.dp)
                    .fillMaxHeight(),
                contentScale = ContentScale.Crop
            )
            Column(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = accommodation.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Brown,
                    maxLines = 1
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, size = 16.dp, tint = Brown.copy(alpha = 0.6f))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = accommodation.location, style = MaterialTheme.typography.bodySmall, color = Brown.copy(alpha = 0.6f))
                }
                Text(
                    text = "P${accommodation.price}",
                    style = MaterialTheme.typography.titleSmall,
                    color = Brown,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun Icon(icon: androidx.compose.ui.graphics.vector.ImageVector, contentDescription: String?, size: androidx.compose.ui.unit.Dp, tint: androidx.compose.ui.graphics.Color) {
    Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        modifier = Modifier.size(size),
        tint = tint
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddListingDialog(
    landlordEmail: String,
    onDismiss: () -> Unit,
    onConfirm: (Accommodation) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("https://images.pexels.com/photos/30762640/pexels-photo-30762640.jpeg") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Listing", color = Brown, fontWeight = FontWeight.Bold) },
        containerColor = Vanilla,
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Brown, focusedTextColor = Brown, unfocusedBorderColor = Brown.copy(alpha = 0.3f))
                )
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Location") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Brown, focusedTextColor = Brown, unfocusedBorderColor = Brown.copy(alpha = 0.3f))
                )
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Price (P)") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Brown, focusedTextColor = Brown, unfocusedBorderColor = Brown.copy(alpha = 0.3f))
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth().height(100.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Brown, focusedTextColor = Brown, unfocusedBorderColor = Brown.copy(alpha = 0.3f))
                )
                OutlinedTextField(
                    value = imageUrl,
                    onValueChange = { imageUrl = it },
                    label = { Text("Image URL") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Brown, focusedTextColor = Brown, unfocusedBorderColor = Brown.copy(alpha = 0.3f))
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val priceDouble = price.toDoubleOrNull() ?: 0.0
                    onConfirm(
                        Accommodation(
                            title = title,
                            location = location,
                            price = priceDouble,
                            description = description,
                            imageUrl = imageUrl,
                            contactInfo = landlordEmail,
                            landlordEmail = landlordEmail
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = Brown, contentColor = Vanilla)
            ) {
                Text("Post Listing")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Brown)
            }
        }
    )
}
