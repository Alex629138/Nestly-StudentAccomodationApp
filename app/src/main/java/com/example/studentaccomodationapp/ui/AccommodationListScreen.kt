package com.example.studentaccomodationapp.ui

import android.widget.Space
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.twotone.ExitToApp
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.twotone.ExitToApp
import androidx.compose.material.icons.twotone.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.studentaccomodationapp.data.Accommodation
import com.example.studentaccomodationapp.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccommodationListScreen(
    viewModel: AccommodationViewModel,
    onAccommodationClick: (Int) -> Unit,
    onLogout: () -> Unit,
    showBottomBar: Boolean = false,
    currentRoute: String? = null,
    onTabNavigate: ((String) -> Unit)? = null
) {
    val accommodations by viewModel.accommodations.collectAsState()
    val featuredAccommodations by viewModel.featuredAccommodations.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val user by viewModel.currentUser.collectAsState()

    var showFilterSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        user?.let {
                            Text(
                                "Welcome back, ${it.firstName}",
                                color = Black,
                                style = MaterialTheme.typography.displaySmall
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(
                            Icons.AutoMirrored.TwoTone.ExitToApp,
                            contentDescription = "Logout",
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = White
                )
            )
        },
        bottomBar = {
            if (showBottomBar) {
                BottomNavigationBar(
                    currentRoute = currentRoute,
                    onNavigate = { onTabNavigate?.invoke(it) }
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showFilterSheet = true },
                containerColor = Blue,
                contentColor = White
            ) {
                Icon(Icons.Default.Search, contentDescription = "Filter")
            }
        },
        containerColor = White
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    FeaturedSlider(
                        accommodations = featuredAccommodations,
                        onAccommodationClick = onAccommodationClick,
                        onSaveClick = { viewModel.toggleSaved(it) }
                    )
                }
                item {
                    FilterPills(
                        selectedCategory = selectedCategory,
                        onCategorySelected = { viewModel.updateSelectedCategory(it) }
                    )
                }

                items(accommodations) { accommodation ->
                    AccommodationCard(
                        accommodation = accommodation,
                        onClick = { onAccommodationClick(accommodation.id) }
                    )
                }
            }
        }
        if (showFilterSheet) {
            ModalBottomSheet(
                onDismissRequest = { showFilterSheet = false },
                sheetState = sheetState,
                containerColor = White
            ) {
                FilterContent(
                    onApply = { min, max, bed, bath ->
                        viewModel.updateFilters(min, max, bed, bath)
                        showFilterSheet = false
                    },
                    onClear = {
                        viewModel.updateFilters(null, null, null, null)
                        showFilterSheet = false
                    }
                )
            }
        }
    }
}

@Composable
fun FilterContent(
    onApply: (Double?, Double?, Int?, Int?) -> Unit,
    onClear: () -> Unit
) {
    var minPrice by remember { mutableStateOf("") }
    var maxPrice by remember { mutableStateOf("") }
    var bedrooms by remember { mutableStateOf("") }
    var bathrooms by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Filter Accommodations",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Black
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = minPrice,
                onValueChange = { minPrice = it },
                label = { Text("Min Price") },
                modifier = Modifier.weight(1f),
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
            OutlinedTextField(
                value = maxPrice,
                onValueChange = { maxPrice = it },
                label = { Text("Max Price") },
                modifier = Modifier.weight(1f),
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
        }

        OutlinedTextField(
            value = bedrooms,
            onValueChange = { bedrooms = it },
            label = { Text("Min Bedrooms") },
            modifier = Modifier.fillMaxWidth(),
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

        OutlinedTextField(
            value = bathrooms,
            onValueChange = { bathrooms = it },
            label = { Text("Min Bathrooms") },
            modifier = Modifier.fillMaxWidth(),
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

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onClear,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Gray),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Clear")
            }
            Button(
                onClick = {
                    onApply(
                        minPrice.toDoubleOrNull(),
                        maxPrice.toDoubleOrNull(),
                        bedrooms.toIntOrNull(),
                        bathrooms.toIntOrNull()
                    )
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Blue),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Apply")
            }
        }
    }
}

@Composable
fun AccommodationCard(
    accommodation: Accommodation,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        Column {
            Box {
                AsyncImage(
                    model = accommodation.imageUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )

                if (accommodation.isReserved) {
                    Surface(
                        modifier = Modifier
                            .padding(8.dp)
                            .align(Alignment.TopEnd),
                        color = Green,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "RESERVED",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column(modifier = Modifier
                .background(White)
                .fillMaxWidth()) {
                Text(
                    text = accommodation.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Black
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.LocationOn,
                            "Location Icon",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = accommodation.location,
                            style = MaterialTheme.typography.titleMedium,
                            color = Black,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = "P${accommodation.price.toInt()}/per month",
                        style = MaterialTheme.typography.titleMedium,
                        color = Black,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { onClick() },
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
                        text = "View more details",
                        style = MaterialTheme.typography.labelLarge,
                        color = White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}