package com.example.studentaccomodationapp.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.example.studentaccomodationapp.ui.theme.Blue
import com.example.studentaccomodationapp.ui.theme.LighterBlue
import com.example.studentaccomodationapp.ui.theme.White

@Composable
fun FilterPills(
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val categories = listOf("All", "Rooms", "Apartments", "Houses")
    val scrollState = rememberScrollState()

    Row(
        modifier = modifier.horizontalScroll(scrollState),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        categories.forEach { category ->
            val isSelected = when (category) {
                "All" -> selectedCategory == "All"
                "Rooms" -> selectedCategory == "Room"
                "Apartments" -> selectedCategory == "Apartment"
                "Houses" -> selectedCategory == "House"
                else -> false
            }
            FilterChip(
                modifier = Modifier.height(30.dp),
                style = MaterialTheme.typography.labelSmall,
                label = category,
                selected = isSelected,
                onClick = {
                    val dbCategory = when (category) {
                        "Rooms" -> "Room"
                        "Apartments" -> "Apartment"
                        "Houses" -> "House"
                        else -> "All"
                    }
                    onCategorySelected(dbCategory)
                }
            )
        }
    }
}

@Composable
private fun FilterChip(
    label: String,
    selected: Boolean,
    style: TextStyle,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (selected) {
        Button(
            onClick = onClick,
            modifier = modifier,
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Text(text = label, style = style)
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier,
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Text(text = label, style = style)
        }
    }
}