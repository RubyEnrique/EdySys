package com.example.data.remote

import com.example.data.*
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

data class AppConfigRemote(
    val name: String,
    val value: String
)

interface SupabaseApi {
    @GET("rest/v1/app_config?select=*")
    suspend fun getAppConfig(
        @Header("apikey") apiKey: String,
        @Header("Authorization") auth: String
    ): List<AppConfigRemote>
    
    @GET("rest/v1/users?select=*")
    suspend fun getUsers(@Header("apikey") apiKey: String, @Header("Authorization") auth: String): List<User>
    
    @POST("rest/v1/users")
    suspend fun upsertUsers(@Header("apikey") apiKey: String, @Header("Authorization") auth: String, @Header("Prefer") prefer: String = "resolution=merge-duplicates", @Body items: List<User>)

    @GET("rest/v1/exams?select=*")
    suspend fun getExams(@Header("apikey") apiKey: String, @Header("Authorization") auth: String): List<Exam>
    
    @POST("rest/v1/exams")
    suspend fun upsertExams(@Header("apikey") apiKey: String, @Header("Authorization") auth: String, @Header("Prefer") prefer: String = "resolution=merge-duplicates", @Body items: List<Exam>)

    @GET("rest/v1/questions?select=*")
    suspend fun getQuestions(@Header("apikey") apiKey: String, @Header("Authorization") auth: String): List<Question>
    
    @POST("rest/v1/questions")
    suspend fun upsertQuestions(@Header("apikey") apiKey: String, @Header("Authorization") auth: String, @Header("Prefer") prefer: String = "resolution=merge-duplicates", @Body items: List<Question>)

    @GET("rest/v1/results?select=*")
    suspend fun getResults(@Header("apikey") apiKey: String, @Header("Authorization") auth: String): List<Result>
    
    @POST("rest/v1/results")
    suspend fun upsertResults(@Header("apikey") apiKey: String, @Header("Authorization") auth: String, @Header("Prefer") prefer: String = "resolution=merge-duplicates", @Body items: List<Result>)

    @GET("rest/v1/admin_logs?select=*")
    suspend fun getAdminLogs(@Header("apikey") apiKey: String, @Header("Authorization") auth: String): List<AdminLog>
    
    @POST("rest/v1/admin_logs")
    suspend fun upsertAdminLogs(@Header("apikey") apiKey: String, @Header("Authorization") auth: String, @Header("Prefer") prefer: String = "resolution=merge-duplicates", @Body items: List<AdminLog>)

    @GET("rest/v1/subjects?select=*")
    suspend fun getSubjects(@Header("apikey") apiKey: String, @Header("Authorization") auth: String): List<SubjectEntity>
    
    @POST("rest/v1/subjects")
    suspend fun upsertSubjects(@Header("apikey") apiKey: String, @Header("Authorization") auth: String, @Header("Prefer") prefer: String = "resolution=merge-duplicates", @Body items: List<SubjectEntity>)

    @GET("rest/v1/comments?select=*")
    suspend fun getComments(@Header("apikey") apiKey: String, @Header("Authorization") auth: String): List<Comment>
    
    @POST("rest/v1/comments")
    suspend fun upsertComments(@Header("apikey") apiKey: String, @Header("Authorization") auth: String, @Header("Prefer") prefer: String = "resolution=merge-duplicates", @Body items: List<Comment>)

    @GET("rest/v1/approval_requests?select=*")
    suspend fun getApprovalRequests(@Header("apikey") apiKey: String, @Header("Authorization") auth: String): List<ApprovalRequest>
    
    @POST("rest/v1/approval_requests")
    suspend fun upsertApprovalRequests(@Header("apikey") apiKey: String, @Header("Authorization") auth: String, @Header("Prefer") prefer: String = "resolution=merge-duplicates", @Body items: List<ApprovalRequest>)
}
