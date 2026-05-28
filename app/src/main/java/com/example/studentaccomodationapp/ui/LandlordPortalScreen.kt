package com.example.studentaccomodationapp.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.twotone.Add
import androidx.compose.material.icons.twotone.Email
import androidx.compose.material.icons.twotone.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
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
                            color = MaterialTheme.colorScheme.primary,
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
                            tint = MaterialTheme.colorScheme.primary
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
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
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
                        modifier = Modifier
                            .height(48.dp)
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
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "My Listings",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                    Button(
                        onClick = { showAddListingSheet = true },
                        modifier = Modifier
                            .height(48.dp)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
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
                            LandlordAccommodationCard(accommodation, viewModel)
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
fun LandlordAccommodationCard(accommodation: Accommodation, viewModel: AccommodationViewModel) {
    Box {
        Row(
            modifier = Modifier
                .height(140.dp)
                .fillMaxWidth()
        ) {
            AsyncImage(
                model = accommodation.imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .width(120.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
            Column(
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.SpaceAround
            ) {
                Text(
                    text = accommodation.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Black,
                    maxLines = 1
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.LocationOn,
                        tint = Black,
                        contentDescription = "Map icon",
                        modifier = Modifier.size(14.dp)
                    )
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

                if (accommodation.isReserved) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            color = Green.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "RESERVED",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = Green,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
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
    var imageUrl by remember { mutableStateOf("") }
    var wifi by remember { mutableStateOf(false) }
    var bedrooms by remember { mutableStateOf("") }
    var bathrooms by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val context = androidx.compose.ui.platform.LocalContext.current

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            uri?.let {
                imageUrl = it.toString()
                try {
                    val flag = android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                    context.contentResolver.takePersistableUriPermission(it, flag)
                } catch (e: Exception) {
                    // Fallback for URIs that don't support persistable permissions
                }
            }
        }
    )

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
                focusedTextColor = Black,
                unfocusedTextColor = Black,
                focusedBorderColor = Blue,
                unfocusedBorderColor = Black,
                focusedLabelColor = Blue,
                unfocusedLabelColor = Black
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
                focusedTextColor = Black,
                unfocusedTextColor = Black,
                focusedBorderColor = Blue,
                unfocusedBorderColor = Black,
                focusedLabelColor = Blue,
                unfocusedLabelColor = Black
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
                focusedTextColor = Black,
                unfocusedTextColor = Black,
                focusedBorderColor = Blue,
                unfocusedBorderColor = Black,
                focusedLabelColor = Blue,
                unfocusedLabelColor = Black
            )
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = bedrooms,
                onValueChange = { bedrooms = it },
                label = { Text("Bedrooms", color = Black) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Black,
                    unfocusedTextColor = Black,
                    focusedBorderColor = Blue,
                    unfocusedBorderColor = Black
                )
            )
            OutlinedTextField(
                value = bathrooms,
                onValueChange = { bathrooms = it },
                label = { Text("Bathrooms", color = Black) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Black,
                    unfocusedTextColor = Black,
                    focusedBorderColor = Blue,
                    unfocusedBorderColor = Black
                )
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Checkbox(
                checked = wifi,
                onCheckedChange = { wifi = it },
                colors = CheckboxDefaults.colors(checkedColor = Blue)
            )
            Text("Includes WiFi", color = Black)
        }

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description", color = Black) },
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Black,
                unfocusedTextColor = Black,
                focusedBorderColor = Blue,
                unfocusedBorderColor = Black,
                focusedLabelColor = Blue,
                unfocusedLabelColor = Black
            )
        )

        Text(
            "Property Image",
            color = Black,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Blue)
                .clickable {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
                .border(1.dp, White, shape = RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (imageUrl.isEmpty()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Add Image",
                        modifier = Modifier.size(48.dp),
                        tint = White
                    )
                    Text(
                        "Tap to select image",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Black
                    )
                }
            } else {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = "Selected Image",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        }

        errorMessage?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = it,
                color = Color.Red,
                style = MaterialTheme.typography.labelMedium
            )
        }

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
                    if (title.isBlank() || location.isBlank() || price.isBlank() || description.isBlank() || imageUrl.isBlank()) {
                        errorMessage = "Please fill all fields";
                    } else {
                        val priceDouble = price.toDoubleOrNull() ?: 0.0
                        val bedroomsInt = bedrooms.toIntOrNull() ?: 0
                        val bathroomsInt = bathrooms.toIntOrNull() ?: 0
                        onConfirm(
                            Accommodation(
                                title = title,
                                location = location,
                                price = priceDouble,
                                description = description,
                                imageUrl = imageUrl,
                                contactInfo = landlordEmail,
                                landlordEmail = landlordEmail,
                                wifi = wifi,
                                bedrooms = bedroomsInt,
                                bathrooms = bathroomsInt
                            )
                        )
                    }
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