package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "services")
data class ServiceEntity(
    @PrimaryKey val id: String,
    val name: String,
    val categoryId: String,
    val cityId: String,
    val phone: String,
    val whatsapp: String = "",
    val address: String,
    val description: String = "",
    val imageUrl: String = "",
    val avgRating: Float = 0f,
    val totalRatings: Int = 0,
    val status: String = "approved", // "approved", "pending", "rejected"
    val addedBy: String = "النظام",
    val createdAt: Long = System.currentTimeMillis(),
    val isVerified: Boolean = true,
    val is24Hours: Boolean = false,
    val isOpenNow: Boolean = true,
    val isFavorite: Boolean = false,
    val priceTier: String = "متوسط", // "اقتصادي", "متوسط", "مميز"
    val workingHours: String = "8:00 ص - 10:00 م"
)

