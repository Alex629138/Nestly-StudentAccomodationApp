package com.example.studentaccomodationapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.studentaccomodationapp.data.Accommodation
import com.example.studentaccomodationapp.data.AccommodationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AccommodationViewModel(private val repository: AccommodationRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    val accommodations: StateFlow<List<Accommodation>> = _searchQuery
        .flatMapLatest { query ->
            if (query.isEmpty()) {
                repository.allAccommodations
            } else {
                repository.searchAccommodations(query)
            }
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    suspend fun getAccommodationById(id: Int): Accommodation? {
        return repository.getAccommodationById(id)
    }

    fun seedDatabase() {
        viewModelScope.launch {
            val sampleData = listOf(
                Accommodation(
                    title = "Modern Studio near University",
                    description = "A beautiful and modern studio apartment just 5 minutes walk from the main campus. Includes high-speed internet and all utilities.",
                    price = 850.0,
                    location = "Downtown",
                    imageUrl = "https://example.com/image1.jpg",
                    contactInfo = "landlord@example.com"
                ),
                Accommodation(
                    title = "Cozy Shared House",
                    description = "Single room in a 4-bedroom shared house. Friendly student environment, large kitchen, and garden.",
                    price = 500.0,
                    location = "Westside",
                    imageUrl = "https://example.com/image2.jpg",
                    contactInfo = "info@sharedhouse.com"
                ),
                Accommodation(
                    title = "Luxury Apartment with Gym",
                    description = "Full 1-bedroom apartment in a luxury building. Residents have access to a private gym and rooftop terrace.",
                    price = 1200.0,
                    location = "Riverside",
                    imageUrl = "https://example.com/image3.jpg",
                    contactInfo = "management@luxuryapartments.com"
                )
            )
            repository.insertAll(sampleData)
        }
    }
}

class AccommodationViewModelFactory(private val repository: AccommodationRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AccommodationViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AccommodationViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
