package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.Json

@Entity(tableName = "admin_logs")
data class AdminLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @Json(name = "adminusername") val adminUsername: String,
    val action: String,
    val target: String,
    val reason: String,
    val timestamp: Long = System.currentTimeMillis()
)
