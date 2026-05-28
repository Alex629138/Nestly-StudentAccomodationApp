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
import com.example.studentaccomodationapp.notification.NotificationHelper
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
    private val reservationRepository: ReservationRepository,
    private val notificationHelper: NotificationHelper
) : ViewModel() {

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser

    private val _notifications = MutableStateFlow<List<AppNotification>>(emptyList())
    val notifications: StateFlow<List<AppNotification>> = _notifications

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory

    private val _minPrice = MutableStateFlow<Double?>(null)
    private val _maxPrice = MutableStateFlow<Double?>(null)
    private val _bedrooms = MutableStateFlow<Int?>(null)
    private val _bathrooms = MutableStateFlow<Int?>(null)

    private val _accommodations = MutableStateFlow<List<Accommodation>>(emptyList())
    val accommodations: StateFlow<List<Accommodation>> = _accommodations

    private val _featuredAccommodations = MutableStateFlow<List<Accommodation>>(emptyList())
    val featuredAccommodations: StateFlow<List<Accommodation>> = _featuredAccommodations

    private val _savedAccommodations = MutableStateFlow<List<Accommodation>>(emptyList())
    val savedAccommodations: StateFlow<List<Accommodation>> = _savedAccommodations

    fun addNotification(title: String, message: String, type: NotificationType) {
        val notification = AppNotification(title = title, message = message, type = type)
        _notifications.value = listOf(notification) + _notifications.value.take(9)
        notificationHelper.showNotification(title, message)
    }

    fun clearNotifications() {
        _notifications.value = emptyList()
    }

    fun loadAccommodations() {
        viewModelScope.launch {
            try {
                val category = _selectedCategory.value
                val query = _searchQuery.value
                val list = if (category == "All") {
                    repository.allAccommodations.first()
                } else {
                    repository.getAccommodationsByCategory(category).first()
                }

                // Apply search and filters
                val filteredList = list.filter { acc ->
                    val matchesQuery = if (query.isBlank()) true else {
                        acc.title.contains(query, ignoreCase = true) || acc.location.contains(query, ignoreCase = true)
                    }
                    val matchesMinPrice = _minPrice.value?.let { acc.price >= it } ?: true
                    val matchesMaxPrice = _maxPrice.value?.let { acc.price <= it } ?: true
                    val matchesBedrooms = _bedrooms.value?.let { acc.bedrooms >= it } ?: true
                    val matchesBathrooms = _bathrooms.value?.let { acc.bathrooms >= it } ?: true
                    
                    matchesQuery && matchesMinPrice && matchesMaxPrice && matchesBedrooms && matchesBathrooms
                }

                _accommodations.value = filteredList
            } catch (e: Exception) {
                _accommodations.value = emptyList()
            }
        }
    }

    fun updateFilters(minPrice: Double?, maxPrice: Double?, bedrooms: Int?, bathrooms: Int?) {
        _minPrice.value = minPrice
        _maxPrice.value = maxPrice
        _bedrooms.value = bedrooms
        _bathrooms.value = bathrooms
        loadAccommodations()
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
        loadAccommodations()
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
            repository.updateReservationStatus(accommodationId, true)
            val accommodation = repository.getAccommodationById(accommodationId)
            accommodation?.let {
                addNotification(
                    title = "Reservation Confirmed!",
                    message = "You reserved ${it.title}. Please pay the deposit.",
                    type = NotificationType.RESERVATION
                )
            }
            loadAccommodations()
        }
    }

    fun payDeposit(reservationId: Int) {
        viewModelScope.launch {
            reservationRepository.updateDepositStatus(reservationId, true)
            val reservations = reservationRepository.getAllReservations().first()
            val reservation = reservations.find { it.id == reservationId }
            reservation?.let {
                val accommodation = repository.getAccommodationById(it.accommodationId)
                accommodation?.let { acc ->
                    addNotification(
                        title = "Deposit Paid!",
                        message = "Deposit for ${acc.title} has been received.",
                        type = NotificationType.RESERVATION
                    )
                }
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
    private val reservationRepository: ReservationRepository,
    private val notificationHelper: NotificationHelper
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AccommodationViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AccommodationViewModel(repository, authRepository, messageRepository, reservationRepository, notificationHelper) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
