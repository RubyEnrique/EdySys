package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.Json

@Entity(tableName = "results")
data class Result(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @Json(name = "studentid") val studentId: Int,
    @Json(name = "examid") val examId: Int,
    @Json(name = "questionid") val questionId: Int,
    @Json(name = "studentanswer") val studentAnswer: String,
    @Json(name = "iscorrect") val isCorrect: Boolean,
    @Json(name = "durationms") val durationMs: Long,
    @Json(name = "needsmanualgrading") val needsManualGrading: Boolean = false,
    @Json(name = "manualscore") val manualScore: Int? = null,
    @Json(name = "earnedpoints") val earnedPoints: Int = 0,
    @Json(name = "possiblepoints") val possiblePoints: Int = 1,
    @Json(name = "photobase64") val photoBase64: String? = null,
    val location: String? = null
)
