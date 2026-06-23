package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.Json

@Entity(tableName = "comments")
data class Comment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @Json(name = "examid") val examId: Int,
    @Json(name = "questionid") val questionId: Int?,
    @Json(name = "studentid") val studentId: Int,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)
