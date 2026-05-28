package com.example.studentaccomodationapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "accommodations")
data class Accommodation(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val price: Double,
    val location: String,
    val imageUrl: String,
    val contactInfo: String,
    val landlordEmail: String = "system@example.com",
    val category: String = "Room",
    val isFeatured: Boolean = false,
    val isSaved: Boolean = false,
    val isReserved: Boolean = false,
    val wifi: Boolean = false,
    val bedrooms: Int = 0,
    val bathrooms: Int = 0
)
