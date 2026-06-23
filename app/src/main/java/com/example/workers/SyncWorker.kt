package com.example.workers

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.BuildConfig
import com.example.data.AppDatabase
import com.example.data.remote.SupabaseApi
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

class SyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        try {
            val url = BuildConfig.NEXT_PUBLIC_SUPABASE_URL.trim()
            val key = BuildConfig.NEXT_PUBLIC_SUPABASE_ANON_KEY.trim()
            if (url.isEmpty() || key.isEmpty() || url == "YOUR_SUPABASE_URL") {
                return Result.success() // No-op if not configured
            }

            var validUrl = url
            if (!validUrl.startsWith("http://") && !validUrl.startsWith("https://")) {
                validUrl = "https://$validUrl"
            }
            if (!validUrl.endsWith("/")) validUrl = "$validUrl/"

            val moshi = Moshi.Builder()
                .add(KotlinJsonAdapterFactory())
                .build()

            val retrofit = Retrofit.Builder()
                .baseUrl(validUrl)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()

            val api = retrofit.create(SupabaseApi::class.java)
            val db = AppDatabase.getDatabase(applicationContext)
            
            val auth = "Bearer $key"

            // 1. Download constraints (Remote -> Local)
            val remoteUsers = api.getUsers(key, auth)
            db.appDao().insertUsersBatch(remoteUsers)

            val remoteExams = api.getExams(key, auth)
            db.appDao().insertExamsBatch(remoteExams)

            val remoteQuestions = api.getQuestions(key, auth)
            db.appDao().insertQuestionsBatch(remoteQuestions)

            val remoteResults = api.getResults(key, auth)
            db.appDao().insertResultsBatch(remoteResults)

            val remoteLogs = api.getAdminLogs(key, auth)
            db.appDao().insertAdminLogsBatch(remoteLogs)

            val remoteSubjects = api.getSubjects(key, auth)
            db.appDao().insertSubjectsBatch(remoteSubjects)

            val remoteComments = api.getComments(key, auth)
            db.appDao().insertCommentsBatch(remoteComments)

            val remoteApprovalRequests = api.getApprovalRequests(key, auth)
            db.appDao().insertApprovalRequestsBatch(remoteApprovalRequests)

            // 2. Upload constraints (Local -> Remote)
            val localUsers = db.appDao().getAllUsersForSync()
            if (localUsers.isNotEmpty()) api.upsertUsers(key, auth, items = localUsers)

            val localExams = db.appDao().getAllExamsForSync()
            if (localExams.isNotEmpty()) api.upsertExams(key, auth, items = localExams)

            val localQuestions = db.appDao().getAllQuestionsForSync()
            if (localQuestions.isNotEmpty()) api.upsertQuestions(key, auth, items = localQuestions)

            val localResults = db.appDao().getAllResultsForSync()
            if (localResults.isNotEmpty()) api.upsertResults(key, auth, items = localResults)

            val localLogs = db.appDao().getAllAdminLogsForSync()
            if (localLogs.isNotEmpty()) api.upsertAdminLogs(key, auth, items = localLogs)

            val localSubjects = db.appDao().getAllSubjectsForSync()
            if (localSubjects.isNotEmpty()) api.upsertSubjects(key, auth, items = localSubjects)

            val localComments = db.appDao().getAllCommentsForSync()
            if (localComments.isNotEmpty()) api.upsertComments(key, auth, items = localComments)

            val localApprovalRequests = db.appDao().getAllApprovalRequestsForSync()
            if (localApprovalRequests.isNotEmpty()) api.upsertApprovalRequests(key, auth, items = localApprovalRequests)

            Log.d("SyncWorker", "Cloud sync completed successfully.")

            return Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            return Result.retry()
        }
    }
}
