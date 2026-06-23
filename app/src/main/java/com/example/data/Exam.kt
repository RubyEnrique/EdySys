package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.Json

@Entity(tableName = "exams")
data class Exam(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    @Json(name = "targetgradelevel") val targetGradeLevel: Int,
    @Json(name = "isonequestionatatime") val isOneQuestionAtATime: Boolean = true,
    @Json(name = "ispublicdefault") val isPublicDefault: Boolean = false,
    @Json(name = "timelimitseconds") val timeLimitSeconds: Int = 0,
    val subject: String = "General",
    @Json(name = "referenceid") val referenceId: String = java.util.UUID.randomUUID().toString().take(10).uppercase(),
    @Json(name = "randomizequestions") val randomizeQuestions: Boolean = false,
    @Json(name = "isclosed") val isClosed: Boolean = false,
    @Json(name = "closetimems") val closeTimeMs: Long? = null
)
