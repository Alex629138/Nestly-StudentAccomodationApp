package com.example.studentaccomodationapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.studentaccomodationapp.data.Accommodation
import com.example.studentaccomodationapp.ui.theme.Blue
import com.example.studentaccomodationapp.ui.theme.White

@Composable
fun FeaturedSlider(
    accommodations: List<Accommodation>,
    onAccommodationClick: (Int) -> Unit,
    onSaveClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (accommodations.isEmpty()) {
        Spacer(modifier = Modifier.height(1.dp))
        return
    }

    Column(modifier = modifier) {
        Text(
            text = "Featured Listings",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(accommodations) { accommodation ->
                FeaturedCard(
                    accommodation = accommodation,
                    onClick = { onAccommodationClick(accommodation.id) },
                    onSaveClick = { onSaveClick(accommodation.id) }
                )
            }
        }
    }
}

@Composable
private fun FeaturedCard(
    accommodation: Accommodation,
    onClick: () -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .width(280.dp)
            .background(White)
            .clickable { onClick() },
    ) {
        Column {
            Box {
                AsyncImage(
                    model = accommodation.imageUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    contentScale = ContentScale.Crop
                )

                IconButton(
                    onClick = onSaveClick,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(1.dp)
                ) {
                    Icon(
                        imageVector = if (accommodation.isSaved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (accommodation.isSaved) "Unsave" else "Save",
                        tint = if (accommodation.isSaved) Blue else White
                    )
                }
            }

            Column(modifier = Modifier.padding(vertical = 12.dp)) {
                Text(
                    text = accommodation.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "P${accommodation.price.toInt()}/month",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Blue
                )
            }
        }
    }
}