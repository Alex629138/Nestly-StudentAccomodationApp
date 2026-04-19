package com.example.studentaccomodationapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AccommodationDao {
    @Query("SELECT * FROM accommodations")
    fun getAllAccommodations(): Flow<List<Accommodation>>

    @Query("SELECT * FROM accommodations WHERE id = :id")
    suspend fun getAccommodationById(id: Int): Accommodation?

    @Query("SELECT * FROM accommodations WHERE location LIKE '%' || :query || '%' OR title LIKE '%' || :query || '%'")
    fun searchAccommodations(query: String): Flow<List<Accommodation>>

    @Query("SELECT * FROM accommodations WHERE landlordEmail = :email")
    fun getAccommodationsByLandlord(email: String): Flow<List<Accommodation>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(accommodations: List<Accommodation>)
}
