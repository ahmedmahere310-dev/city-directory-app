package com.example.data.repository

import com.example.data.local.CategoryEntity
import com.example.data.local.CityDirectoryDao
import com.example.data.local.CityEntity
import com.example.data.local.NoticeEntity
import com.example.data.local.ReviewEntity
import com.example.data.local.ServiceEntity
import com.example.data.local.UserEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class CityDirectoryRepository(private val dao: CityDirectoryDao) {

    val cities: Flow<List<CityEntity>> = dao.getAllCities()
    val categories: Flow<List<CategoryEntity>> = dao.getAllCategories()
    val pendingServices: Flow<List<ServiceEntity>> = dao.getPendingServices()
    val userProfile: Flow<UserEntity?> = dao.getUserProfile()

    suspend fun seedInitialDataIfEmpty() = withContext(Dispatchers.IO) {
        val existingCities = dao.getAllCities().first()
        if (existingCities.isEmpty()) {
            dao.insertCities(SampleData.CITIES)
            dao.insertCategories(SampleData.CATEGORIES)
            dao.insertServices(SampleData.INITIAL_SERVICES)
            dao.insertReviews(SampleData.INITIAL_REVIEWS)
            dao.insertNotices(SampleData.INITIAL_NOTICES)
            dao.insertUser(SampleData.DEFAULT_USER)
        }
    }

    fun getNoticesByCity(cityId: String): Flow<List<NoticeEntity>> {
        return dao.getNoticesByCity(cityId)
    }

    suspend fun toggleFavorite(serviceId: String, currentFavoriteState: Boolean) = withContext(Dispatchers.IO) {
        dao.updateFavoriteStatus(serviceId, !currentFavoriteState)
    }

    fun getFavoriteServices(): Flow<List<ServiceEntity>> {
        return dao.getFavoriteServices()
    }

    fun getApprovedServicesForCity(cityId: String): Flow<List<ServiceEntity>> {
        return dao.getApprovedServicesByCity(cityId)
    }

    fun getApprovedServicesForCityAndCategory(cityId: String, categoryId: String): Flow<List<ServiceEntity>> {
        return dao.getApprovedServicesByCityAndCategory(cityId, categoryId)
    }

    fun getServiceById(serviceId: String): Flow<ServiceEntity?> {
        return dao.getServiceById(serviceId)
    }

    fun getReviewsForService(serviceId: String): Flow<List<ReviewEntity>> {
        return dao.getReviewsForService(serviceId)
    }

    suspend fun addNewService(service: ServiceEntity) = withContext(Dispatchers.IO) {
        dao.insertService(service)
    }

    suspend fun approveService(serviceId: String) = withContext(Dispatchers.IO) {
        dao.updateServiceStatus(serviceId, "approved")
    }

    suspend fun rejectService(serviceId: String) = withContext(Dispatchers.IO) {
        dao.updateServiceStatus(serviceId, "rejected")
    }

    suspend fun deleteService(serviceId: String) = withContext(Dispatchers.IO) {
        dao.deleteService(serviceId)
    }

    suspend fun addReview(review: ReviewEntity) = withContext(Dispatchers.IO) {
        dao.insertReview(review)
        // Recalculate average rating and total ratings for service
        val reviews = dao.getReviewsListForService(review.serviceId)
        if (reviews.isNotEmpty()) {
            val total = reviews.size
            val avg = reviews.map { it.rating }.average().toFloat()
            dao.updateServiceRating(review.serviceId, avg, total)
        }
    }

    suspend fun updateUserProfile(user: UserEntity) = withContext(Dispatchers.IO) {
        dao.insertUser(user)
    }
}
