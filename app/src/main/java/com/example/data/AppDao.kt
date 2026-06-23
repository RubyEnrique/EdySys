package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // ---- Users ----
    @Query("SELECT * FROM users WHERE username = :username")
    suspend fun getUserByUsername(username: String): User?

    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getUserById(id: Int): User?
    
    @Query("SELECT * FROM users WHERE role = 'STUDENT'")
    fun getAllStudents(): Flow<List<User>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsersBatch(users: List<User>)

    @Query("DELETE FROM users WHERE id = :id AND role = 'STUDENT'")
    suspend fun deleteStudent(id: Int)
    
    @Query("DELETE FROM users WHERE id = :id AND role = 'TEACHER'")
    suspend fun deleteAdmin(id: Int)

    @Query("DELETE FROM users WHERE username = 'SupahAdmin'")
    suspend fun deleteSupahAdmin()

    @Query("UPDATE admin_logs SET adminusername = :newUsername WHERE adminusername = 'SupahAdmin'")
    suspend fun updateAdminLogsUsername(newUsername: String)

    @Query("SELECT * FROM users WHERE role = 'TEACHER'")
    fun getAllAdmins(): Flow<List<User>>

    @Query("SELECT * FROM subjects")
    fun getAllSubjects(): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM users")
    suspend fun getAllUsersForSync(): List<User>

    @Query("SELECT * FROM exams")
    suspend fun getAllExamsForSync(): List<Exam>

    @Query("SELECT * FROM questions")
    suspend fun getAllQuestionsForSync(): List<Question>

    @Query("SELECT * FROM results")
    suspend fun getAllResultsForSync(): List<Result>

    @Query("SELECT * FROM admin_logs")
    suspend fun getAllAdminLogsForSync(): List<AdminLog>

    @Query("SELECT * FROM subjects")
    suspend fun getAllSubjectsForSync(): List<SubjectEntity>

    @Query("SELECT * FROM comments")
    suspend fun getAllCommentsForSync(): List<Comment>

    @Query("SELECT * FROM approval_requests")
    suspend fun getAllApprovalRequestsForSync(): List<ApprovalRequest>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSubject(subject: SubjectEntity)

    // ---- Admin Logs ----
    @Query("SELECT * FROM admin_logs ORDER BY timestamp DESC")
    fun getAllAdminLogs(): Flow<List<AdminLog>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdminLog(log: AdminLog)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdminLogsBatch(logs: List<AdminLog>)

    // ---- Exams ----
    @Query("SELECT * FROM exams")
    fun getAllExams(): Flow<List<Exam>>

    @Query("SELECT * FROM exams WHERE targetGradeLevel = :gradeLevel OR targetGradeLevel = 0")
    fun getExamsForGradeSet(gradeLevel: Int): Flow<List<Exam>>

    @Query("SELECT * FROM exams WHERE id = :id")
    suspend fun getExamById(id: Int): Exam?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExam(exam: Exam): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExamsBatch(exams: List<Exam>)

    // ---- Questions ----
    @Query("SELECT * FROM questions")
    fun getAllQuestions(): Flow<List<Question>>
    
    @Query("SELECT * FROM questions WHERE testId = :testId")
    fun getQuestionsForExam(testId: Int): Flow<List<Question>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestion(question: Question): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestionsBatch(questions: List<Question>)

    @Query("DELETE FROM questions WHERE id = :id")
    suspend fun deleteQuestion(id: Int)

    // ---- Results ----
    @Query("SELECT * FROM results")
    fun getAllResults(): Flow<List<Result>>

    @Query("SELECT * FROM results WHERE studentId = :studentId")
    fun getResultsForStudent(studentId: Int): Flow<List<Result>>

    @Query("SELECT * FROM results WHERE examId = :examId")
    fun getResultsForExam(examId: Int): Flow<List<Result>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResult(result: Result): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResultsBatch(results: List<Result>)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubjectsBatch(subjects: List<SubjectEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommentsBatch(comments: List<Comment>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApprovalRequestsBatch(requests: List<ApprovalRequest>)

    @Query("SELECT * FROM comments WHERE examId = :examId")
    fun getCommentsForExam(examId: Int): Flow<List<Comment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: Comment): Long

    @Query("SELECT * FROM approval_requests WHERE status = 'PENDING'")
    fun getPendingApprovalRequests(): Flow<List<ApprovalRequest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApprovalRequest(request: ApprovalRequest): Long

    @Query("UPDATE approval_requests SET status = :status WHERE id = :requestId")
    suspend fun updateApprovalRequestStatus(requestId: Int, status: String)
}
