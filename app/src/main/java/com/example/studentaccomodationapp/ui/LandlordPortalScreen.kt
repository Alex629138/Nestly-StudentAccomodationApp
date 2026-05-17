package com.example.studentaccomodationapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.twotone.Add
import androidx.compose.material.icons.twotone.Email
import androidx.compose.material.icons.twotone.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.studentaccomodationapp.data.Accommodation
import com.example.studentaccomodationapp.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LandlordPortalScreen(
    viewModel: AccommodationViewModel,
    onMessagesClick: () -> Unit,
    onLogout: () -> Unit
) {
    val user by viewModel.currentUser.collectAsState()
    val myListings by viewModel.landlordAccommodations.collectAsState()
    var showAddListingSheet by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Landlord Portal",
                            color = Blue,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        user?.let {
                            Text(
                                "Welcome, ${it.firstName}",
                                color = Black,
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onMessagesClick) {
                        Icon(
                            Icons.TwoTone.Email,
                            contentDescription = "Messages",
                            tint = Blue
                        )
                    }
                    IconButton(onClick = onLogout) {
                        Icon(
                            Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Logout",
                            tint = Blue
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = White
                )
            )
        },
        containerColor = White
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(White)
        ) {
            if (myListings.isEmpty()) {
                Column(modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Column(verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.TwoTone.Home,
                            contentDescription = "Home icon",
                            modifier = Modifier.size(64.dp),
                            tint = Blue
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "No listings yet",
                            color = Blue,
                            style = MaterialTheme.typography.titleLarge
                        )
                    }

                    Button(
                        onClick = { showAddListingSheet = true },
                        modifier = Modifier.height(48.dp)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Blue,
                            contentColor = White
                        ),
                    ) {
                        Icon(Icons.TwoTone.Add, "Add listing")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Add new listing",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "My Listings",
                        style = MaterialTheme.typography.titleLarge,
                        color = Black,
                        fontWeight = FontWeight.Bold
                    )
                    Button(
                        onClick = { showAddListingSheet = true },
                        modifier = Modifier.height(48.dp)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Blue,
                            contentColor = White
                        ),
                    ) {
                        Icon(Icons.TwoTone.Add, "Add listing")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Add new listing",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 80.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(myListings) { accommodation ->
                            LandlordAccommodationCard(accommodation)
                        }

                    }
                }
            }
        }



        if (showAddListingSheet) {
            ModalBottomSheet(
                onDismissRequest = { showAddListingSheet = false },
                sheetState = sheetState,
                containerColor = White
            ) {
                AddListingForm(
                    landlordEmail = user?.email ?: "",
                    onDismiss = { showAddListingSheet = false },
                    onConfirm = { newAccommodation ->
                        scope.launch {
                            viewModel.insertAccommodation(newAccommodation)
                            showAddListingSheet = false
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun LandlordAccommodationCard(accommodation: Accommodation) {
    Box(
        modifier = Modifier.fillMaxWidth().background(White)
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
                    .padding(horizontal = 12.dp)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = accommodation.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Black,
                    maxLines = 1
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, tint = Black, contentDescription = "Map icon", modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = accommodation.location,
                        style = MaterialTheme.typography.titleSmall,
                        color = Black
                    )
                }
                Text(
                    text = "P${accommodation.price.toInt()}/per month",
                    style = MaterialTheme.typography.titleSmall,
                    color = Black,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddListingForm(
    landlordEmail: String,
    onDismiss: () -> Unit,
    onConfirm: (Accommodation) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("https://images.pexels.com/photos/30762640/pexels-photo-30762640.jpeg") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 32.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Add New Listing",
            color = Black,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Title", color = Black) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Blue,
                unfocusedBorderColor = Black
            )
        )

        OutlinedTextField(
            value = location,
            onValueChange = { location = it },
            label = { Text("Location", color = Black) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Blue,
                unfocusedBorderColor = Black
            )
        )

        OutlinedTextField(
            value = price,
            onValueChange = { price = it },
            label = { Text("Price (P/month)", color = Black) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Blue,
                unfocusedBorderColor = Black
            )
        )

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description", color = Black) },
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Blue,
                unfocusedBorderColor = Black
            )
        )

        OutlinedTextField(
            value = imageUrl,
            onValueChange = { imageUrl = it },
            label = { Text("Image URL", color = Black) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Blue,
                unfocusedBorderColor = Black
            )
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Blue)
            ) {
                Text("Cancel")
            }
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
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Blue,
                    contentColor = White
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Post Listing", fontWeight = FontWeight.Bold)
            }
        }
    }
}