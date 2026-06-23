package com.example.data

import kotlinx.coroutines.flow.Flow
import android.content.Context
import androidx.work.WorkManager
import androidx.work.OneTimeWorkRequestBuilder
import com.example.workers.SyncWorker

class AppRepository(val dao: AppDao, val context: Context) {
    var currentUser: User? = null

    private fun triggerSync() {
        try {
            val syncRequest = OneTimeWorkRequestBuilder<SyncWorker>().build()
            WorkManager.getInstance(context).enqueueUniqueWork("sync", androidx.work.ExistingWorkPolicy.REPLACE, syncRequest)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun saveRememberedUser(username: String) {
        context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE).edit().putString("remembered_user", username).apply()
    }
    fun getRememberedUser(): String? {
        return context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE).getString("remembered_user", null)
    }
    fun clearRememberedUser() {
        context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE).edit().remove("remembered_user").apply()
    }

    suspend fun getUserByUsername(username: String) = dao.getUserByUsername(username)
    suspend fun getUserById(id: Int) = dao.getUserById(id)
    
    suspend fun insertUser(user: User) {
        dao.insertUser(user)
        triggerSync()
    }
    
    fun getAllStudents() = dao.getAllStudents()
    fun getAllAdmins() = dao.getAllAdmins()
    
    suspend fun deleteStudent(id: Int, adminUsername: String, reason: String) {
        dao.deleteStudent(id)
        dao.insertAdminLog(AdminLog(adminUsername = adminUsername, action = "DELETE_STUDENT", target = "Student ID: $id", reason = reason))
        triggerSync()
    }
    
    suspend fun deleteAdmin(id: Int) {
        dao.deleteAdmin(id)
        triggerSync()
    }

    fun getAllAdminLogs() = dao.getAllAdminLogs()
    
    suspend fun insertAdminLog(log: AdminLog) {
        dao.insertAdminLog(log)
        triggerSync()
    }

    fun getAllSubjects() = dao.getAllSubjects()
    
    suspend fun insertSubject(name: String) {
        dao.insertSubject(SubjectEntity(name))
        triggerSync()
    }

    fun getAllExams() = dao.getAllExams()
    fun getExamsForGradeSet(gradeLevel: Int) = dao.getExamsForGradeSet(gradeLevel)
    suspend fun getExamById(id: Int) = dao.getExamById(id)
    
    suspend fun insertExam(exam: Exam) {
        dao.insertExam(exam)
        triggerSync()
    }

    fun getAllQuestions() = dao.getAllQuestions()
    fun getQuestionsForExam(testId: Int) = dao.getQuestionsForExam(testId)
    
    suspend fun deleteQuestion(id: Int) {
        dao.deleteQuestion(id)
        triggerSync()
    }
    
    suspend fun insertQuestion(question: Question) {
        dao.insertQuestion(question)
        triggerSync()
    }

    fun getAllResults() = dao.getAllResults()
    fun getResultsForStudent(studentId: Int) = dao.getResultsForStudent(studentId)
    fun getResultsForExam(examId: Int) = dao.getResultsForExam(examId)
    
    suspend fun insertResult(result: Result) {
        dao.insertResult(result)
        triggerSync()
    }

    fun getCommentsForExam(examId: Int): Flow<List<Comment>> = dao.getCommentsForExam(examId)

    suspend fun initSuperAdmin() {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        if (prefs.getBoolean("super_admin_configured", false)) {
            return
        }
        val admin = dao.getUserByUsername("SupahAdmin")
        if (admin == null) {
            dao.insertUser(
                User(
                    name = "SupahAdmin",
                    username = "SupahAdmin",
                    passkey = com.example.utils.SecurityUtils.hashPassword("SupahAdmin"),
                    photoBase64 = null,
                    role = "ADMIN",
                    gradeLevel = 0
                )
            )
            triggerSync()
        }
    }
}
