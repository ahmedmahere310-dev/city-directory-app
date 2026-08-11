package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String = "current_user",
    val name: String = "أحمد محمود",
    val phone: String = "01012345678",
    val defaultCityId: String = "c1",
    val isAdmin: Boolean = false
)
