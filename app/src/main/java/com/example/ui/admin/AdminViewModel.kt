package com.example.ui.admin

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class AdminViewModel(private val repository: AppRepository) : ViewModel() {

    val isSuperAdmin = repository.currentUser?.role == "ADMIN"
    val currentUser = repository.currentUser
    
    private val ctx = repository.context
    private val prefs = ctx.getSharedPreferences("admin_prefs", Context.MODE_PRIVATE)
    
    private val _hiddenSubjects = MutableStateFlow(
        prefs.getStringSet("hidden_subjects_${currentUser?.id}", emptySet()) ?: emptySet()
    )
    val hiddenSubjects: StateFlow<Set<String>> = _hiddenSubjects

    fun toggleSubjectVisibility(subject: String) {
        val current = _hiddenSubjects.value.toMutableSet()
        if (current.contains(subject)) current.remove(subject) else current.add(subject)
        _hiddenSubjects.value = current
        prefs.edit().putStringSet("hidden_subjects_${currentUser?.id}", current).apply()
    }
    
    fun approvePhotoRequest(userId: Int) {
        viewModelScope.launch {
            val user = repository.getUserById(userId)
            if (user != null && user.photoBase64 == "REQUEST_RETAKE") {
                repository.insertUser(user.copy(photoBase64 = "APPROVED_RETAKE"))
            }
        }
    }
    
    fun submitAccountChange(type: String, newValue: String) {
        viewModelScope.launch {
            val me = repository.currentUser ?: return@launch
            if (me.role == "TEACHER") {
                when (type) {
                    "NAME" -> { repository.insertUser(me.copy(name = newValue)); repository.currentUser = me.copy(name = newValue) }
                    "USERNAME" -> { repository.insertUser(me.copy(username = newValue)); repository.currentUser = me.copy(username = newValue) }
                    "PASSWORD" -> { 
                        repository.dao.insertApprovalRequest(ApprovalRequest(userId = me.id, requestType = "PASSWORD_CHANGE", newValue = newValue, requesterRole = me.role))
                    }
                }
            }
        }
    }

    fun updateAdminCredentials(name: String, username: String, passkey: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            val hashedPasskey = com.example.utils.SecurityUtils.hashPassword(passkey)
            val supahAdmin = repository.dao.getUserByUsername("SupahAdmin")
            if (supahAdmin != null) {
                val updatedAdmin = supahAdmin.copy(
                    name = name,
                    username = username,
                    passkey = hashedPasskey
                )
                repository.insertUser(updatedAdmin)
                repository.dao.updateAdminLogsUsername(username)
            }
            
            repository.context.getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE)
                .edit().putBoolean("super_admin_configured", true).apply()
                
            // Update the current user in memory
            repository.currentUser = repository.dao.getUserByUsername(username)
            onComplete()
        }
    }

    fun updatePhoto(base64: String) {
        viewModelScope.launch {
            repository.currentUser?.let { user ->
                val updated = user.copy(photoBase64 = base64)
                repository.insertUser(updated)
                repository.currentUser = updated
            }
        }
    }

    fun logout() {
        repository.clearRememberedUser()
        repository.currentUser = null
    }

    val exams: StateFlow<List<Exam>> = repository.getAllExams()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val questions: StateFlow<List<Question>> = repository.getAllQuestions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val results: StateFlow<List<Result>> = repository.getAllResults()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val students: StateFlow<List<User>> = repository.getAllStudents()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pendingApprovals: StateFlow<List<ApprovalRequest>> = repository.dao.getPendingApprovalRequests()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun resolveApproval(request: ApprovalRequest, approve: Boolean) {
        viewModelScope.launch {
            repository.dao.updateApprovalRequestStatus(request.id, if (approve) "APPROVED" else "REJECTED")
            if (approve) {
                val user = repository.getUserById(request.userId) ?: return@launch
                val updatedVal = if (request.requestType == "PASSWORD_CHANGE") com.example.utils.SecurityUtils.hashPassword(request.newValue) else request.newValue
                val updatedUser = when (request.requestType) {
                    "NAME" -> user.copy(name = updatedVal)
                    "USERNAME" -> user.copy(username = updatedVal)
                    "PASSWORD_CHANGE" -> user.copy(passkey = updatedVal)
                    else -> user
                }
                repository.insertUser(updatedUser)
            }
        }
    }

    val admins: StateFlow<List<User>> = repository.getAllAdmins()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminLogs: StateFlow<List<AdminLog>> = repository.getAllAdminLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val subjects: StateFlow<List<SubjectEntity>> = repository.getAllSubjects()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            val currentSubjects = repository.getAllSubjects().firstOrNull() ?: emptyList()
            if (currentSubjects.isEmpty() && isSuperAdmin) {
                val defaults = listOf("Mathematics", "Science", "English", "History", "Geography", "Physical Education", "Art", "Music")
                defaults.forEach {
                    repository.insertSubject(it)
                }
            }
        }
    }

    fun createSubject(name: String) {
        viewModelScope.launch {
            repository.insertSubject(name)
            repository.insertAdminLog(AdminLog(
                adminUsername = currentUser?.username ?: "Unknown",
                action = "CREATE_SUBJECT",
                target = "Subject: $name",
                reason = "Admin created subject"
            ))
        }
    }

    fun createAdmin(name: String, username: String, passkey: String) {
        viewModelScope.launch {
            val hashedPasskey = com.example.utils.SecurityUtils.hashPassword(passkey)
            repository.insertUser(User(name = name, username = username, passkey = hashedPasskey, photoBase64 = null, role = "TEACHER", gradeLevel = 0))
            
            repository.insertAdminLog(AdminLog(
                adminUsername = currentUser?.username ?: "SYSTEM",
                action = "CREATE_TEACHER",
                target = "Teacher: $username",
                reason = "Superadmin created teacher account"
            ))
        }
    }

    fun deleteAdmin(id: Int) {
        viewModelScope.launch {
            val existing = repository.getAllAdmins().firstOrNull()?.find { it.id == id }
            repository.deleteAdmin(id)
            if (existing != null) {
                repository.insertAdminLog(AdminLog(
                    adminUsername = currentUser?.username ?: "SYSTEM",
                    action = "DELETE_TEACHER",
                    target = "Teacher ID: $id (${existing.username})",
                    reason = "Superadmin deleted teacher account"
                ))
            }
        }
    }

    fun deleteStudent(id: Int, reason: String) {
        viewModelScope.launch { repository.deleteStudent(id, currentUser?.username ?: "Unknown", reason) }
    }

    fun deleteQuestion(questionId: Int) {
        viewModelScope.launch {
            repository.deleteQuestion(questionId)
        }
    }
    
    fun toggleRandomize(exam: Exam) {
        viewModelScope.launch {
            repository.insertExam(exam.copy(randomizeQuestions = !exam.randomizeQuestions))
        }
    }

    fun toggleExamClosed(exam: Exam) {
        viewModelScope.launch {
            repository.insertExam(exam.copy(isClosed = !exam.isClosed))
        }
    }

    fun setExamAutoCloseTimer(exam: Exam, minutes: Int) {
        viewModelScope.launch {
            val closeMs = if (minutes == 0) null else System.currentTimeMillis() + (minutes * 60 * 1000L)
            repository.insertExam(exam.copy(closeTimeMs = closeMs, isClosed = false))
        }
    }

    fun getCommentsForExam(examId: Int) = repository.getCommentsForExam(examId)

    fun createExam(title: String, description: String, targetGrade: Int, isOneQuestionAtATime: Boolean, timeLimitSeconds: Int, subject: String) {
        viewModelScope.launch {
            if (isSuperAdmin && subject.isNotBlank() && subjects.value.none { it.name.equals(subject, ignoreCase = true) }) {
                repository.insertSubject(subject)
            }
            repository.insertExam(
                Exam(title = title, description = description, targetGradeLevel = targetGrade, isOneQuestionAtATime = isOneQuestionAtATime, timeLimitSeconds = timeLimitSeconds, subject = subject)
            )
        }
    }

    fun gradeResult(resultId: Int, score: Int) {
        viewModelScope.launch {
            val result = repository.getAllResults().firstOrNull()?.find { it.id == resultId }
            if (result != null) {
                repository.insertResult(result.copy(manualScore = score, isCorrect = score > 0, earnedPoints = score, needsManualGrading = false))
            }
        }
    }

    fun addQuestionToExam(examId: Int, text: String, type: String, correct: String, opts: List<String>, points: Int, ignoreCase: Boolean = true, allowBlank: Boolean = false) {
        viewModelScope.launch {
            val q = Question(
                testId = examId,
                text = text,
                type = type,
                optionA = opts.getOrNull(0) ?: "",
                optionB = opts.getOrNull(1) ?: "",
                optionC = opts.getOrNull(2) ?: "",
                optionD = opts.getOrNull(3) ?: "",
                correctAnswer = correct,
                points = points,
                ignoreCase = ignoreCase,
                allowBlankManualCheck = allowBlank
            )
            repository.insertQuestion(q)
        }
    }
}
