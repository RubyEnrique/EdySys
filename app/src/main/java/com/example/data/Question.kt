package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.Json

@Entity(tableName = "questions")
data class Question(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @Json(name = "testid") val testId: Int = 1,
    val text: String,
    val type: String,
    @Json(name = "targetgradelevel") val targetGradeLevel: Int = 0,
    @Json(name = "optiona") val optionA: String = "",
    @Json(name = "optionb") val optionB: String = "",
    @Json(name = "optionc") val optionC: String = "",
    @Json(name = "optiond") val optionD: String = "",
    @Json(name = "correctanswer") val correctAnswer: String = "",
    val points: Int = 1,
    @Json(name = "ignorecase") val ignoreCase: Boolean = true,
    @Json(name = "allowblankmanualcheck") val allowBlankManualCheck: Boolean = false
)
