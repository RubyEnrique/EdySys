package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.Json

@Entity(tableName = "approval_requests")
data class ApprovalRequest(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @Json(name = "userid") val userId: Int,
    @Json(name = "requesttype") val requestType: String,
    @Json(name = "newvalue") val newValue: String,
    val status: String = "PENDING",
    @Json(name = "requesterrole") val requesterRole: String,
    val timestamp: Long = System.currentTimeMillis()
)
