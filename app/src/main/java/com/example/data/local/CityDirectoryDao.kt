package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

import kotlinx.coroutines.flow.Flow

@Dao
interface CityDirectoryDao {

    @Query("SELECT * FROM cities WHERE isActive = 1 ORDER BY name ASC")
    fun getAllCities(): Flow<List<CityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCities(cities: List<CityEntity>)

    @Query("SELECT * FROM categories ORDER BY name ASC")
    fun getAllCategories(): Flow<List<CategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(categories: List<CategoryEntity>)

    @Query("SELECT * FROM services WHERE status = 'approved' AND cityId = :cityId ORDER BY avgRating DESC")
    fun getApprovedServicesByCity(cityId: String): Flow<List<ServiceEntity>>

    @Query("SELECT * FROM services WHERE status = 'approved' AND cityId = :cityId AND categoryId = :categoryId ORDER BY avgRating DESC")
    fun getApprovedServicesByCityAndCategory(cityId: String, categoryId: String): Flow<List<ServiceEntity>>

    @Query("SELECT * FROM services WHERE id = :serviceId")
    fun getServiceById(serviceId: String): Flow<ServiceEntity?>

    @Query("SELECT * FROM services WHERE status = 'pending' ORDER BY createdAt DESC")
    fun getPendingServices(): Flow<List<ServiceEntity>>

    @Query("SELECT * FROM services ORDER BY createdAt DESC")
    fun getAllServices(): Flow<List<ServiceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertService(service: ServiceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServices(services: List<ServiceEntity>)

    @Query("UPDATE services SET status = :status WHERE id = :serviceId")
    suspend fun updateServiceStatus(serviceId: String, status: String)

    @Query("UPDATE services SET avgRating = :avgRating, totalRatings = :totalRatings WHERE id = :serviceId")
    suspend fun updateServiceRating(serviceId: String, avgRating: Float, totalRatings: Int)

    @Query("DELETE FROM services WHERE id = :serviceId")
    suspend fun deleteService(serviceId: String)

    @Query("UPDATE services SET isFavorite = :isFavorite WHERE id = :serviceId")
    suspend fun updateFavoriteStatus(serviceId: String, isFavorite: Boolean)

    @Query("SELECT * FROM services WHERE isFavorite = 1 ORDER BY name ASC")
    fun getFavoriteServices(): Flow<List<ServiceEntity>>

    @Query("SELECT * FROM notices WHERE cityId = :cityId ORDER BY id DESC")
    fun getNoticesByCity(cityId: String): Flow<List<NoticeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotices(notices: List<NoticeEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotice(notice: NoticeEntity)

    @Query("SELECT * FROM reviews WHERE serviceId = :serviceId ORDER BY createdAt DESC")
    fun getReviewsForService(serviceId: String): Flow<List<ReviewEntity>>

    @Query("SELECT * FROM reviews WHERE serviceId = :serviceId")
    suspend fun getReviewsListForService(serviceId: String): List<ReviewEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: ReviewEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReviews(reviews: List<ReviewEntity>)

    @Query("SELECT * FROM users WHERE id = 'current_user'")
    fun getUserProfile(): Flow<UserEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)
}
