package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.Json

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val username: String,
    val passkey: String,
    @Json(name = "photobase64") val photoBase64: String?,
    val role: String,
    @Json(name = "gradelevel") val gradeLevel: Int
)
