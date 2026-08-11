package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.CategoryEntity
import com.example.data.local.CityEntity
import com.example.data.local.ReviewEntity
import com.example.data.local.ServiceEntity
import com.example.data.local.UserEntity
import com.example.data.repository.CityDirectoryRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

data class FilterOptions(
    val query: String,
    val sort: SortOption,
    val favOnly: Boolean,
    val verOnly: Boolean,
    val hoursOnly: Boolean
)

enum class SortOption(val titleAr: String) {
    RATING_DESC("الأعلى تقييماً"),
    REVIEWS_DESC("الأكثر تقييماً"),
    NEWEST("الأحدث أضيفت")
}

@OptIn(ExperimentalCoroutinesApi::class)
class DirectoryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CityDirectoryRepository

    val cities: StateFlow<List<CityEntity>>
    val categories: StateFlow<List<CategoryEntity>>
    val userProfile: StateFlow<UserEntity?>
    val pendingServices: StateFlow<List<ServiceEntity>>

    private val _selectedCity = MutableStateFlow<CityEntity?>(null)
    val selectedCity: StateFlow<CityEntity?> = _selectedCity.asStateFlow()

    private val _selectedCategoryId = MutableStateFlow<String?>(null)
    val selectedCategoryId: StateFlow<String?> = _selectedCategoryId.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _sortOption = MutableStateFlow(SortOption.RATING_DESC)
    val sortOption: StateFlow<SortOption> = _sortOption.asStateFlow()

    private val _selectedServiceId = MutableStateFlow<String?>(null)
    val selectedServiceId: StateFlow<String?> = _selectedServiceId.asStateFlow()

    private val _onlyFavorites = MutableStateFlow(false)
    val onlyFavorites: StateFlow<Boolean> = _onlyFavorites.asStateFlow()

    private val _onlyVerified = MutableStateFlow(false)
    val onlyVerified: StateFlow<Boolean> = _onlyVerified.asStateFlow()

    private val _only24Hours = MutableStateFlow(false)
    val only24Hours: StateFlow<Boolean> = _only24Hours.asStateFlow()

    val cityNotices: StateFlow<List<com.example.data.local.NoticeEntity>>

    // Flow of filtered & sorted services based on city, category, search query, and sort option
    val filteredServices: StateFlow<List<ServiceEntity>>

    // Selected service detail flow
    val currentServiceDetail: StateFlow<ServiceEntity?>

    // Reviews for currently selected service
    val currentServiceReviews: StateFlow<List<ReviewEntity>>

    init {
        val dao = AppDatabase.getDatabase(application).cityDirectoryDao()
        repository = CityDirectoryRepository(dao)

        viewModelScope.launch {
            repository.seedInitialDataIfEmpty()
        }

        cities = repository.cities.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        categories = repository.categories.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        userProfile = repository.userProfile.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

        pendingServices = repository.pendingServices.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        cityNotices = _selectedCity.flatMapLatest { city ->
            if (city == null) flowOf(emptyList()) else repository.getNoticesByCity(city.id)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Set default selected city when cities load
        viewModelScope.launch {
            cities.collect { cityList ->
                if (_selectedCity.value == null && cityList.isNotEmpty()) {
                    _selectedCity.value = cityList.first()
                }
            }
        }

        // Combine city and category to get base services
        val baseServicesFlow = combine(_selectedCity, _selectedCategoryId) { city, catId ->
            Pair(city, catId)
        }.flatMapLatest { (city, catId) ->
            if (city == null) {
                flowOf(emptyList())
            } else if (catId.isNullOrEmpty()) {
                repository.getApprovedServicesForCity(city.id)
            } else {
                repository.getApprovedServicesForCityAndCategory(city.id, catId)
            }
        }

        val filterOptionsFlow = combine(
            _searchQuery,
            _sortOption,
            _onlyFavorites,
            _onlyVerified,
            _only24Hours
        ) { query, sort, favOnly, verOnly, hoursOnly ->
            FilterOptions(query, sort, favOnly, verOnly, hoursOnly)
        }

        // Apply search query, filters, and sort
        filteredServices = combine(
            baseServicesFlow,
            filterOptionsFlow
        ) { list, opts ->
            var result = list

            if (opts.favOnly) {
                result = result.filter { it.isFavorite }
            }
            if (opts.verOnly) {
                result = result.filter { it.isVerified }
            }
            if (opts.hoursOnly) {
                result = result.filter { it.is24Hours }
            }

            if (opts.query.isNotBlank()) {
                val q = opts.query.trim().lowercase()
                result = result.filter {
                    it.name.lowercase().contains(q) ||
                    it.description.lowercase().contains(q) ||
                    it.address.lowercase().contains(q)
                }
            }
            when (opts.sort) {
                SortOption.RATING_DESC -> result.sortedByDescending { it.avgRating }
                SortOption.REVIEWS_DESC -> result.sortedByDescending { it.totalRatings }
                SortOption.NEWEST -> result.sortedByDescending { it.createdAt }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Service Detail Flow
        currentServiceDetail = _selectedServiceId.flatMapLatest { serviceId ->
            if (serviceId.isNullOrEmpty()) flowOf(null) else repository.getServiceById(serviceId)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

        // Reviews Flow
        currentServiceReviews = _selectedServiceId.flatMapLatest { serviceId ->
            if (serviceId.isNullOrEmpty()) flowOf(emptyList()) else repository.getReviewsForService(serviceId)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun selectCity(city: CityEntity) {
        _selectedCity.value = city
    }

    fun selectCategory(categoryId: String?) {
        _selectedCategoryId.value = categoryId
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSortOption(sort: SortOption) {
        _sortOption.value = sort
    }

    fun toggleFavoritesFilter() {
        _onlyFavorites.value = !_onlyFavorites.value
    }

    fun toggleVerifiedFilter() {
        _onlyVerified.value = !_onlyVerified.value
    }

    fun toggle24HoursFilter() {
        _only24Hours.value = !_only24Hours.value
    }

    fun toggleFavorite(service: ServiceEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(service.id, service.isFavorite)
        }
    }

    fun setSelectedServiceId(serviceId: String?) {
        _selectedServiceId.value = serviceId
    }

    fun addNewService(
        name: String,
        categoryId: String,
        cityId: String,
        phone: String,
        whatsapp: String,
        address: String,
        description: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val user = userProfile.value
            val newService = ServiceEntity(
                id = "s_" + UUID.randomUUID().toString().take(8),
                name = name,
                categoryId = categoryId,
                cityId = cityId,
                phone = phone,
                whatsapp = whatsapp,
                address = address,
                description = description,
                avgRating = 0f,
                totalRatings = 0,
                status = "pending", // Always pending for review!
                addedBy = user?.name ?: "مستخدم",
                createdAt = System.currentTimeMillis()
            )
            repository.addNewService(newService)
            onSuccess()
        }
    }

    fun addReview(
        serviceId: String,
        userName: String,
        rating: Int,
        comment: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val review = ReviewEntity(
                id = "r_" + UUID.randomUUID().toString().take(8),
                serviceId = serviceId,
                userName = userName,
                rating = rating,
                comment = comment,
                createdAt = System.currentTimeMillis()
            )
            repository.addReview(review)
            onSuccess()
        }
    }

    fun approveService(serviceId: String) {
        viewModelScope.launch {
            repository.approveService(serviceId)
        }
    }

    fun rejectService(serviceId: String) {
        viewModelScope.launch {
            repository.rejectService(serviceId)
        }
    }

    fun toggleAdminMode() {
        viewModelScope.launch {
            val current = userProfile.value ?: UserEntity()
            val updated = current.copy(isAdmin = !current.isAdmin)
            repository.updateUserProfile(updated)
        }
    }

    fun updateUserProfile(name: String, phone: String, defaultCityId: String) {
        viewModelScope.launch {
            val current = userProfile.value ?: UserEntity()
            val updated = current.copy(name = name, phone = phone, defaultCityId = defaultCityId)
            repository.updateUserProfile(updated)
        }
    }
}
