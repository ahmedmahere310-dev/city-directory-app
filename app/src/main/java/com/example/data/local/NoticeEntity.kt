package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notices")
data class NoticeEntity(
    @PrimaryKey val id: String,
    val cityId: String,
    val title: String,
    val content: String,
    val dateText: String,
    val tag: String = "تنويه هام",
    val author: String = "مجلس المدينة"
)
