package com.example.ui.student

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

import kotlinx.coroutines.flow.firstOrNull

import kotlinx.coroutines.flow.map

class StudentViewModel(private val repository: AppRepository) : ViewModel() {

    // Filter exams by grade level
    val exams: StateFlow<List<Exam>> = repository.getAllExams()
        .map { list -> list.filter { it.targetGradeLevel == 0 || it.targetGradeLevel == (repository.currentUser?.gradeLevel ?: 0) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val results: StateFlow<List<Result>> = repository.getAllResults()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentUser get() = repository.currentUser

    fun hasTakenExam(examId: Int, completedResults: List<Result>): Boolean {
        return completedResults.any { it.examId == examId && it.studentId == repository.currentUser?.id }
    }

    fun logout() {
        repository.clearRememberedUser()
        repository.currentUser = null
    }

    fun requestPhotoRetake() {
        viewModelScope.launch {
            repository.currentUser?.let { user ->
                val updated = user.copy(photoBase64 = "REQUEST_RETAKE")
                repository.insertUser(updated)
                repository.currentUser = updated
            }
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

    fun addComment(examId: Int, questionId: Int?, text: String) {
        viewModelScope.launch {
            if (text.isNotBlank()) {
                val studentId = currentUser?.id ?: return@launch
                repository.dao.insertComment(Comment(examId = examId, questionId = questionId, studentId = studentId, text = text))
            }
        }
    }

    fun submitAccountChange(type: String, newValue: String) {
        viewModelScope.launch {
            val me = repository.currentUser ?: return@launch
            if (me.role == "STUDENT") {
                when (type) {
                    "PASSWORD" -> { 
                        val hashed = com.example.utils.SecurityUtils.hashPassword(newValue)
                        repository.insertUser(me.copy(passkey = hashed)); repository.currentUser = me.copy(passkey = hashed) 
                    }
                    "NAME", "USERNAME" -> { 
                        repository.dao.insertApprovalRequest(ApprovalRequest(userId = me.id, requestType = type, newValue = newValue, requesterRole = me.role))
                    }
                }
            }
        }
    }

    suspend fun getExamDetails(examId: Int): Exam? {
        return repository.getExamById(examId)
    }

    suspend fun getQuestionsForExam(examId: Int): List<Question> {
        val exam = getExamDetails(examId)
        val allQuestions = repository.getQuestionsForExam(examId).firstOrNull() ?: emptyList()
        val studentGrade = repository.currentUser?.gradeLevel ?: 100
        
        val filtered = allQuestions.filter { q ->
            q.targetGradeLevel == 0 || q.targetGradeLevel <= studentGrade
        }
        
        return if (exam?.randomizeQuestions == true) filtered.shuffled() else filtered
    }
    
    fun submitAnswer(examId: Int, qId: Int, ans: String, isCorrect: Boolean, dur: Long, needsManual: Boolean, manualScore: Int?, earnedPoints: Int, possiblePoints: Int, photo: String? = null, location: String? = null) {
        val studentId = repository.currentUser?.id ?: return
        viewModelScope.launch {
            repository.insertResult(Result(
                studentId = studentId, examId = examId, questionId = qId,
                studentAnswer = ans, isCorrect = isCorrect, durationMs = dur,
                needsManualGrading = needsManual, manualScore = manualScore,
                earnedPoints = earnedPoints, possiblePoints = possiblePoints,
                photoBase64 = photo, location = location
            ))
        }
    }
}
