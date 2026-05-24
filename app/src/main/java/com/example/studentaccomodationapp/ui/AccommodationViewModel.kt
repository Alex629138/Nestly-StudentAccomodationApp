package com.example.studentaccomodationapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.studentaccomodationapp.data.Accommodation
import com.example.studentaccomodationapp.data.AccommodationRepository
import com.example.studentaccomodationapp.data.AuthRepository
import com.example.studentaccomodationapp.data.Message
import com.example.studentaccomodationapp.data.MessageRepository
import com.example.studentaccomodationapp.data.Reservation
import com.example.studentaccomodationapp.data.ReservationRepository
import com.example.studentaccomodationapp.data.User
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class AppNotification(
    val id: Long = System.currentTimeMillis(),
    val title: String,
    val message: String,
    val type: NotificationType,
    val timestamp: Long = System.currentTimeMillis()
)

enum class NotificationType {
    NEW_LISTING, RESERVATION
}

@OptIn(ExperimentalCoroutinesApi::class)
class AccommodationViewModel(
    private val repository: AccommodationRepository,
    private val authRepository: AuthRepository,
    private val messageRepository: MessageRepository,
    private val reservationRepository: ReservationRepository
) : ViewModel() {

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser

    private val _notifications = MutableStateFlow<List<AppNotification>>(emptyList())
    val notifications: StateFlow<List<AppNotification>> = _notifications

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory

    private val _accommodations = MutableStateFlow<List<Accommodation>>(emptyList())
    val accommodations: StateFlow<List<Accommodation>> = _accommodations

    private val _featuredAccommodations = MutableStateFlow<List<Accommodation>>(emptyList())
    val featuredAccommodations: StateFlow<List<Accommodation>> = _featuredAccommodations

    private val _savedAccommodations = MutableStateFlow<List<Accommodation>>(emptyList())
    val savedAccommodations: StateFlow<List<Accommodation>> = _savedAccommodations

    fun addNotification(title: String, message: String, type: NotificationType) {
        val notification = AppNotification(title = title, message = message, type = type)
        _notifications.value = listOf(notification) + _notifications.value.take(9)
    }

    fun clearNotifications() {
        _notifications.value = emptyList()
    }

    fun loadAccommodations() {
        viewModelScope.launch {
            try {
                val category = _selectedCategory.value
                val list = if (category == "All") {
                    repository.allAccommodations.first()
                } else {
                    repository.getAccommodationsByCategory(category).first()
                }
                _accommodations.value = list
            } catch (e: Exception) {
                _accommodations.value = emptyList()
            }
        }
    }

    fun loadFeatured() {
        viewModelScope.launch {
            try {
                _featuredAccommodations.value = repository.getFeaturedAccommodations().first()
            } catch (e: Exception) {
                _featuredAccommodations.value = emptyList()
            }
        }
    }

    fun loadSaved() {
        viewModelScope.launch {
            try {
                _savedAccommodations.value = repository.getSavedAccommodations().first()
            } catch (e: Exception) {
                _savedAccommodations.value = emptyList()
            }
        }
    }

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
        loadAccommodations()
    }

    fun updateSelectedCategory(category: String) {
        _selectedCategory.value = category
        loadAccommodations()
    }

    fun toggleSaved(accommodationId: Int) {
        viewModelScope.launch {
            val acc = repository.getAccommodationById(accommodationId)
            acc?.let {
                repository.updateSavedStatus(accommodationId, !it.isSaved)
            }
        }
    }

    fun getAccommodationFromCache(id: Int): Accommodation? {
        return accommodations.value.find { it.id == id } ?: landlordAccommodations.value.find { it.id == id }
    }

    suspend fun getAccommodationById(id: Int): Accommodation? {
        return repository.getAccommodationById(id)
    }

    suspend fun insertAccommodation(accommodation: Accommodation) {
        repository.insertAll(listOf(accommodation))
        addNotification(
            title = "New Listing Available!",
            message = "${accommodation.title} - P${accommodation.price.toInt()}/mo",
            type = NotificationType.NEW_LISTING
        )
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

    fun reserveAccommodation(accommodationId: Int, studentEmail: String) {
        viewModelScope.launch {
            val reservation = Reservation(
                accommodationId = accommodationId,
                studentEmail = studentEmail
            )
            reservationRepository.createReservation(reservation)
            val accommodation = repository.getAccommodationById(accommodationId)
            accommodation?.let {
                addNotification(
                    title = "Reservation Confirmed!",
                    message = "You reserved ${it.title}",
                    type = NotificationType.RESERVATION
                )
            }
        }
    }

    fun getStudentReservations(studentEmail: String) =
        reservationRepository.getReservationsByStudent(studentEmail)

    fun hasReservationForAccommodation(accommodationId: Int, studentEmail: String): Flow<Boolean> {
        return reservationRepository.getReservationsByStudent(studentEmail).map { reservations ->
            reservations.any { it.accommodationId == accommodationId }
        }
    }

    fun seedDatabase() {
        viewModelScope.launch {
            val sampleData = listOf(
                Accommodation(
                    id = 1,
                    title = "Modern Studio near University",
                    description = "A beautiful and modern studio apartment just 5 minutes walk from the main campus.",
                    price = 850.00,
                    location = "Downtown",
                    imageUrl = "https://images.pexels.com/photos/30762640/pexels-photo-30762640.jpeg",
                    contactInfo = "landlord@example.com",
                    category = "Apartment",
                    isFeatured = true,
                    isSaved = false
                ),
                Accommodation(
                    id = 2,
                    title = "Cozy Shared House",
                    description = "Single room in a 4-bedroom shared house.",
                    price = 500.00,
                    location = "Westside",
                    imageUrl = "https://images.pexels.com/photos/30762640/pexels-photo-30762640.jpeg",
                    contactInfo = "info@sharedhouse.com",
                    category = "House",
                    isFeatured = true,
                    isSaved = false
                ),
                Accommodation(
                    id = 3,
                    title = "Luxury Apartment with Gym",
                    description = "It is a long established fact that a reader will be distracted by the readable content of a page when looking at its layout. The point of using Lorem Ipsum is that it has a more-or-less normal distribution of letters, as opposed to using 'Content here, content here', making it look like readable English. Many desktop publishing packages and web page editors now use Lorem Ipsum as their default model text, and a search for 'lorem ipsum' will uncover many web sites still in their infancy. Various versions have evolved over the years, sometimes by accident, sometimes on purpose (injected humour and the like).",
                    price = 1200.00,
                    location = "Riverside",
                    imageUrl = "https://images.pexels.com/photos/30762640/pexels-photo-30762640.jpeg",
                    contactInfo = "management@luxuryapartments.com",
                    category = "Apartment",
                    isFeatured = false,
                    isSaved = false
                ),
                Accommodation(
                    id = 4,
                    title = "Private Room in Student House",
                    description = "Furnished private room in a shared student house.",
                    price = 450.00,
                    location = "University District",
                    imageUrl = "https://images.pexels.com/photos/30762640/pexels-photo-30762640.jpeg",
                    contactInfo = "studentliving@example.com",
                    category = "Room",
                    isFeatured = true,
                    isSaved = false
                ),
                Accommodation(
                    id = 5,
                    title = "Family House with Garden",
                    description = "3-bedroom house perfect for families.",
                    price = 1500.00,
                    location = "Suburbs",
                    imageUrl = "https://images.pexels.com/photos/30762640/pexels-photo-30762640.jpeg",
                    contactInfo = "familyhomes@example.com",
                    category = "House",
                    isFeatured = false,
                    isSaved = false
                )
            )
            repository.insertAll(sampleData)
            loadAccommodations()
            loadFeatured()
            loadSaved()
        }
    }
}

class AccommodationViewModelFactory(
    private val repository: AccommodationRepository,
    private val authRepository: AuthRepository,
    private val messageRepository: MessageRepository,
    private val reservationRepository: ReservationRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AccommodationViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AccommodationViewModel(repository, authRepository, messageRepository, reservationRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
