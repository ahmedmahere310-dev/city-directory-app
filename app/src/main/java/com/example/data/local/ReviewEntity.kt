package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reviews")
data class ReviewEntity(
    @PrimaryKey val id: String,
    val serviceId: String,
    val userName: String,
    val userPhone: String = "",
    val rating: Int,
    val comment: String,
    val createdAt: Long = System.currentTimeMillis()
)
