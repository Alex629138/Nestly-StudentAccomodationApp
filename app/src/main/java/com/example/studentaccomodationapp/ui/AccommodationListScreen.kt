package com.example.studentaccomodationapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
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
    onLogout: () -> Unit
) {
    val accommodations by viewModel.accommodations.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val user by viewModel.currentUser.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Column {
                        Text("Student Portal", color = Brown, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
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
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Vanilla
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(color = Vanilla)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                placeholder = { Text( text = "Search by city or title...", color = Brown.copy(alpha = 0.5f) ) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search icon", tint = Brown) },
                shape = MaterialTheme.shapes.medium,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Brown,
                    unfocusedTextColor = Brown,
                    focusedBorderColor = Brown,
                    unfocusedBorderColor = Brown.copy(alpha = 0.3f),
                    cursorColor = Brown,
                    focusedContainerColor = Vanilla,
                    unfocusedContainerColor = Vanilla
                )
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(accommodations) { accommodation ->
                    AccommodationCard(
                        accommodation = accommodation,
                        onClick = { onAccommodationClick(accommodation.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun AccommodationCard(
    accommodation: Accommodation,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Vanilla),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = MaterialTheme.shapes.large
    ) {
        Column {
            AsyncImage(
                model = accommodation.imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = accommodation.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Brown
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn, 
                        contentDescription = null, 
                        modifier = Modifier.size(16.dp),
                        tint = Brown.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = accommodation.location,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Brown.copy(alpha = 0.6f)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "P${accommodation.price}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Brown,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        color = Brown,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = "View Details",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = Vanilla
                        )
                    }
                }
            }
        }
    }
}
