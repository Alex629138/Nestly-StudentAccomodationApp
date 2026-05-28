package com.example.studentaccomodationapp.data

import kotlinx.coroutines.flow.Flow

class AccommodationRepository(private val accommodationDao: AccommodationDao) {

    val allAccommodations: Flow<List<Accommodation>> = accommodationDao.getAllAccommodations()

    suspend fun getAccommodationById(id: Int): Accommodation? {
        return accommodationDao.getAccommodationById(id)
    }

    fun searchAccommodations(query: String): Flow<List<Accommodation>> {
        return accommodationDao.searchAccommodations(query)
    }

    fun getAccommodationsByLandlord(email: String): Flow<List<Accommodation>> {
        return accommodationDao.getAccommodationsByLandlord(email)
    }

    fun getFeaturedAccommodations(): Flow<List<Accommodation>> {
        return accommodationDao.getFeaturedAccommodations()
    }

    fun getSavedAccommodations(): Flow<List<Accommodation>> {
        return accommodationDao.getSavedAccommodations()
    }

    fun getAccommodationsByCategory(category: String): Flow<List<Accommodation>> {
        return accommodationDao.getAccommodationsByCategory(category)
    }

    suspend fun updateSavedStatus(id: Int, isSaved: Boolean) {
        accommodationDao.updateSavedStatus(id, isSaved)
    }

    suspend fun updateReservationStatus(id: Int, isReserved: Boolean) {
        accommodationDao.updateReservationStatus(id, isReserved)
    }

    suspend fun insertAll(accommodations: List<Accommodation>) {
        accommodationDao.insertAll(accommodations)
    }
}
