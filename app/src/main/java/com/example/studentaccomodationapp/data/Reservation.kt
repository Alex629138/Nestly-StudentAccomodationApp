package com.example.studentaccomodationapp.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "reservations",
    indices = [
        Index(value = ["accommodationId"]),
        Index(value = ["studentEmail"])
    ],
    foreignKeys = [
        ForeignKey(
            entity = Accommodation::class,
            parentColumns = ["id"],
            childColumns = ["accommodationId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Reservation(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val accommodationId: Int,
    val studentEmail: String,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "pending", // pending, confirmed, cancelled
    val notes: String = "",
    val isDepositPaid: Boolean = false
)
