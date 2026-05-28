package com.example.studentaccomodationapp.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ReservationDao {

    @Query("SELECT * FROM reservations WHERE studentEmail = :studentEmail")
    fun getReservationsByStudent(studentEmail: String): Flow<List<Reservation>>

    @Query("SELECT * FROM reservations")
    fun getAllReservations(): Flow<List<Reservation>>

    @Query("UPDATE reservations SET isDepositPaid = :isPaid WHERE id = :id")
    suspend fun updateDepositStatus(id: Int, isPaid: Boolean)

    @Query("SELECT * FROM reservations WHERE accommodationId = :accommodationId")
    fun getReservationsForAccommodation(accommodationId: Int): Flow<List<Reservation>>

    @Query("SELECT * FROM reservations WHERE id = :id")
    suspend fun getReservationById(id: Int): Reservation?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReservation(reservation: Reservation)

    @Query("UPDATE reservations SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Int, status: String)

    @Delete
    suspend fun deleteReservation(reservation: Reservation)
}
