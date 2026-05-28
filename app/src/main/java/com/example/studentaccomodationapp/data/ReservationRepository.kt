package com.example.studentaccomodationapp.data

import kotlinx.coroutines.flow.Flow

class ReservationRepository(private val reservationDao: ReservationDao) {

    fun getReservationsByStudent(studentEmail: String): Flow<List<Reservation>> {
        return reservationDao.getReservationsByStudent(studentEmail)
    }

    fun getAllReservations(): Flow<List<Reservation>> {
        return reservationDao.getAllReservations()
    }

    suspend fun updateDepositStatus(id: Int, isPaid: Boolean) {
        reservationDao.updateDepositStatus(id, isPaid)
    }

    fun getReservationsForAccommodation(accommodationId: Int): Flow<List<Reservation>> {
        return reservationDao.getReservationsForAccommodation(accommodationId)
    }

    suspend fun createReservation(reservation: Reservation) {
        reservationDao.insertReservation(reservation)
    }

    suspend fun updateReservationStatus(id: Int, status: String) {
        reservationDao.updateStatus(id, status)
    }

    suspend fun cancelReservation(reservation: Reservation) {
        reservationDao.deleteReservation(reservation)
    }
}
