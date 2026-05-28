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

    @Query("SELECT * FROM accommodations WHERE isFeatured = 1")
    fun getFeaturedAccommodations(): Flow<List<Accommodation>>

    @Query("SELECT * FROM accommodations WHERE isSaved = 1")
    fun getSavedAccommodations(): Flow<List<Accommodation>>

    @Query("SELECT * FROM accommodations WHERE category = :category")
    fun getAccommodationsByCategory(category: String): Flow<List<Accommodation>>

    @Query("UPDATE accommodations SET isSaved = :isSaved WHERE id = :id")
    suspend fun updateSavedStatus(id: Int, isSaved: Boolean)

    @Query("UPDATE accommodations SET isReserved = :isReserved WHERE id = :id")
    suspend fun updateReservationStatus(id: Int, isReserved: Boolean)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(accommodations: List<Accommodation>)
}
