package com.example.studentaccomodationapp.ui

import android.widget.Space
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.twotone.Email
import androidx.compose.material.icons.twotone.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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

    LaunchedEffect(accommodationId) {
        if (accommodation == null) {
            accommodation = viewModel.getAccommodationById(accommodationId)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Property Details",
                        color = Black,
                        fontWeight = FontWeight.Bold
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
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = White
                )
            )
        },
        containerColor = White
    ) {padding -> accommodation?.let { item ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
                    .background(White),
                verticalArrangement = Arrangement.SpaceBetween
            ) {

                Column(verticalArrangement = Arrangement.SpaceAround){
                    AsyncImage(
                        model = item.imageUrl,
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(350.dp),
                        contentScale = ContentScale.FillHeight
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Column(modifier = Modifier.padding(0.dp)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Black
                        )

                        Spacer(modifier = Modifier.height(20.dp))


                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.TwoTone.LocationOn, tint = Blue, contentDescription = "Location Icon", modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = item.location,
                                style = MaterialTheme.typography.titleMedium,
                                color = Black
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Text(
                            text = "P${item.price.toInt()}/mo",
                            style = MaterialTheme.typography.titleLarge,
                            color = Black,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Text(
                            text = "About this property",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Black
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            text = item.description,
                            style = MaterialTheme.typography.titleMedium,
                            lineHeight = androidx.compose.ui.unit.TextUnit.Unspecified,
                            color = Black
                        )
                }

                }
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
                        Icon(Icons.TwoTone.Email, "Email icon")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Contact Landlord",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
            }
        } ?: run {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Black),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Black)
            }
        }
    }
}