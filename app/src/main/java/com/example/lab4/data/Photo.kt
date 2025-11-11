package com.example.lab4.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "photos")
data class Photo(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val filePath: String,
    val title: String = "",
    val description: String = "",
    val tags: String = "", // Теги будут храниться как строка, разделенная запятыми
    val createdAt: Long = System.currentTimeMillis()
)

