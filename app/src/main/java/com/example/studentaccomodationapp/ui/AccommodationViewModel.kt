package com.example.studentaccomodationapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.studentaccomodationapp.data.Accommodation
import com.example.studentaccomodationapp.data.AccommodationRepository
import com.example.studentaccomodationapp.data.AuthRepository
import com.example.studentaccomodationapp.data.Message
import com.example.studentaccomodationapp.data.MessageRepository
import com.example.studentaccomodationapp.data.User
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class AccommodationViewModel(
    private val repository: AccommodationRepository,
    private val authRepository: AuthRepository,
    private val messageRepository: MessageRepository
) : ViewModel() {

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser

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

    val landlordAccommodations: StateFlow<List<Accommodation>> = _currentUser
        .flatMapLatest { user ->
            if (user == null || user.role != "LANDLORD") {
                flowOf(emptyList())
            } else {
                repository.getAccommodationsByLandlord(user.email)
            }
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun getAccommodationFromCache(id: Int): Accommodation? {
        return accommodations.value.find { it.id == id } ?: landlordAccommodations.value.find { it.id == id }
    }

    suspend fun getAccommodationById(id: Int): Accommodation? {
        return repository.getAccommodationById(id)
    }

    suspend fun insertAccommodation(accommodation: Accommodation) {
        repository.insertAll(listOf(accommodation))
    }

    suspend fun signup(firstName: String, lastName: String, email: String, password: String, role: String): Result<Unit> {
        return authRepository.signup(firstName, lastName, email, password, role)
    }

    suspend fun login(email: String, password: String): Result<User> {
        val result = authRepository.login(email, password)
        result.onSuccess { _currentUser.value = it }
        return result
    }

    fun logout() {
        _currentUser.value = null
    }

    fun getMessagesForAccommodation(accommodationId: Int, userEmail: String) = messageRepository.getMessagesForAccommodation(accommodationId, userEmail)

    fun getAllMessagesForUser(email: String) = messageRepository.getMessagesForUser(email)

    fun getMessagesForAccommodationAll(accommodationId: Int) = messageRepository.getMessagesForAccommodationAll(accommodationId)

    fun sendMessage(message: Message) {
        viewModelScope.launch {
            messageRepository.sendMessage(message)
        }
    }

    fun seedDatabase() {
        viewModelScope.launch {
            val sampleData = listOf(
                Accommodation(
                    id = 1,
                    title = "Modern Studio near University",
                    description = "A beautiful and modern studio apartment just 5 minutes walk from the main campus. Includes high-speed internet and all utilities.",
                    price = 850.00,
                    location = "Downtown",
                    imageUrl = "https://images.pexels.com/photos/30762640/pexels-photo-30762640.jpeg",
                    contactInfo = "landlord@example.com"
                ),
                Accommodation(
                    id = 2,
                    title = "Cozy Shared House",
                    description = "Single room in a 4-bedroom shared house. Friendly student environment, large kitchen, and garden.",
                    price = 500.00,
                    location = "Westside",
                    imageUrl = "https://images.pexels.com/photos/30762640/pexels-photo-30762640.jpeg",
                    contactInfo = "info@sharedhouse.com"
                ),
                Accommodation(
                    id = 3,
                    title = "Luxury Apartment with Gym",
                    description = "Full 1-bedroom apartment in a luxury building. Residents have access to a private gym and rooftop terrace.",
                    price = 1200.00,
                    location = "Riverside",
                    imageUrl = "https://images.pexels.com/photos/30762640/pexels-photo-30762640.jpeg",
                    contactInfo = "management@luxuryapartments.com"
                )
            )
            repository.insertAll(sampleData)
        }
    }
}

class AccommodationViewModelFactory(
    private val repository: AccommodationRepository,
    private val authRepository: AuthRepository,
    private val messageRepository: MessageRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AccommodationViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AccommodationViewModel(repository, authRepository, messageRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
