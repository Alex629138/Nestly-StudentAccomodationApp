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

    suspend fun insertAll(accommodations: List<Accommodation>) {
        accommodationDao.insertAll(accommodations)
    }
}
