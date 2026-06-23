package com.example.ui.student

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.Exam
import com.example.data.Question
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentTestScreen(
    examId: Int,
    viewModel: StudentViewModel,
    onNavigateBack: () -> Unit,
    onFinish: () -> Unit
) {
    var exam by remember { mutableStateOf<Exam?>(null) }
    var questions by remember { mutableStateOf<List<Question>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    var currentQuestionIndex by remember { mutableIntStateOf(0) }
    var currentAnswer by remember { mutableStateOf("") }
    var questionStartTime by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var allAnswers by remember { mutableStateOf(mutableMapOf<Int, String>()) }

    var timeLeftSeconds by remember { mutableIntStateOf(0) }
    var timerRunning by remember { mutableStateOf(false) }
    
    var photoBase64 by remember { mutableStateOf<String?>(null) }
    var currentLocation by remember { mutableStateOf<String?>(null) }
    val context = androidx.compose.ui.platform.LocalContext.current
    
    val takePictureLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            val stream = java.io.ByteArrayOutputStream()
            val scaledBitmap = android.graphics.Bitmap.createScaledBitmap(bitmap, 256, 256, true)
            scaledBitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 60, stream)
            photoBase64 = android.util.Base64.encodeToString(stream.toByteArray(), android.util.Base64.DEFAULT)
        }
    }
    
    val permissionsLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        if (perms[android.Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            try {
                val locManager = context.getSystemService(android.content.Context.LOCATION_SERVICE) as? android.location.LocationManager
                val loc = locManager?.getLastKnownLocation(android.location.LocationManager.NETWORK_PROVIDER)
                if (loc != null) currentLocation = "${loc.latitude}, ${loc.longitude}"
            } catch (e: SecurityException) {}
        }
    }

    LaunchedEffect(examId) {
        permissionsLauncher.launch(arrayOf(
            android.Manifest.permission.CAMERA,
            android.Manifest.permission.RECORD_AUDIO,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        ))
        val loadedExam = viewModel.getExamDetails(examId)
        exam = loadedExam
        questions = viewModel.getQuestionsForExam(examId)
        timeLeftSeconds = loadedExam?.timeLimitSeconds ?: 0
        timerRunning = timeLeftSeconds > 0
        questionStartTime = System.currentTimeMillis()
        isLoading = false
    }

    LaunchedEffect(timerRunning, timeLeftSeconds) {
        if (timerRunning && timeLeftSeconds > 0) {
            delay(1000L)
            timeLeftSeconds--
            if (timeLeftSeconds == 0) {
                timerRunning = false
                currentQuestionIndex = questions.size
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(exam?.title ?: "Test")
                        if (timeLeftSeconds > 0) {
                            Spacer(modifier = Modifier.width(16.dp))
                            Text("Time: ${timeLeftSeconds / 60}:${String.format("%02d", timeLeftSeconds % 60)}", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    var showCommentDialog by remember { mutableStateOf(false) }
                    IconButton(onClick = { showCommentDialog = true }) {
                        Icon(
                            androidx.compose.material.icons.Icons.Default.Edit,
                            contentDescription = "Add Comment",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (showCommentDialog) {
                        var commentText by remember { mutableStateOf("") }
                        AlertDialog(
                            onDismissRequest = { showCommentDialog = false },
                            title = { Text("Add Comment") },
                            text = { 
                                OutlinedTextField(
                                    value = commentText, 
                                    onValueChange = { commentText = it }, 
                                    label = { Text("Comment on Question ${currentQuestionIndex + 1}") }
                                ) 
                            },
                            confirmButton = {
                                Button(onClick = { 
                                    viewModel.addComment(examId, questions.getOrNull(currentQuestionIndex)?.id, commentText)
                                    showCommentDialog = false 
                                }) { Text("Submit") }
                            },
                            dismissButton = {
                                TextButton(onClick = { showCommentDialog = false }) { Text("Cancel") }
                            }
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        val requiresSelfie = exam?.description?.contains("[REQ_PHOTO]") == true
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (requiresSelfie && photoBase64 == null) {
                Column(
                    modifier = Modifier.align(Alignment.Center).padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Identity Verification Required", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Your teacher has required an identity selfie for this exam to proceed. Please take a quick selfie to unlock the test.", textAlign = androidx.compose.ui.text.style.TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(onClick = { takePictureLauncher.launch(null) }) {
                        Text("Take Selfie")
                    }
                }
            } else if (questions.isEmpty()) {
                Text("No questions for this exam.", modifier = Modifier.align(Alignment.Center))
            } else if (currentQuestionIndex >= questions.size) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Test Completed!", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onFinish) {
                        Text("Return to Dashboard")
                    }
                }
            } else if (exam?.isOneQuestionAtATime != false) {
                val q = questions[currentQuestionIndex]
                
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text("Question ${currentQuestionIndex + 1} of ${questions.size}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(q.text, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(24.dp))
                            
                            when (q.type) {
                                "MULTIPLE_CHOICE" -> {
                                    val opts = listOf(q.optionA, q.optionB, q.optionC, q.optionD).filter { it.isNotBlank() }
                                    opts.forEach { opt ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                        ) {
                                            RadioButton(
                                                selected = currentAnswer == opt,
                                                onClick = { currentAnswer = opt }
                                            )
                                            Text(opt, modifier = Modifier.padding(start = 8.dp))
                                        }
                                    }
                                }
                                "TRUE_FALSE", "MODIFIED_TRUE_FALSE" -> {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                        ) {
                                            RadioButton(
                                                selected = currentAnswer.startsWith("True"),
                                                onClick = { currentAnswer = "True" }
                                            )
                                            Text("True", modifier = Modifier.padding(start = 8.dp))
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                        ) {
                                            RadioButton(
                                                selected = currentAnswer.startsWith("False"),
                                                onClick = { currentAnswer = "False" }
                                            )
                                            Text(if (q.type == "MODIFIED_TRUE_FALSE") "False (Provide correct statement)" else "False", modifier = Modifier.padding(start = 8.dp))
                                        }
                                        if (q.type == "MODIFIED_TRUE_FALSE" && currentAnswer.startsWith("False")) {
                                            OutlinedTextField(
                                                value = if (currentAnswer.startsWith("False: ")) currentAnswer.removePrefix("False: ") else "",
                                                onValueChange = { currentAnswer = "False: $it" },
                                                modifier = Modifier.fillMaxWidth().padding(start = 48.dp, top = 4.dp, bottom = 8.dp),
                                                label = { Text("Reason / Correct statement") },
                                                singleLine = true,
                                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = androidx.compose.ui.text.input.ImeAction.Done),
                                                keyboardActions = androidx.compose.foundation.text.KeyboardActions(onDone = {
                                                    val finalAns = currentAnswer
                                                    if (finalAns.isNotBlank()) {
                                                        val duration = System.currentTimeMillis() - questionStartTime
                                                        val needsManual = true
                                                        viewModel.submitAnswer(examId, q.id, finalAns, false, duration, needsManual, 0, 0, q.points, photoBase64, currentLocation)
                                                        currentAnswer = ""
                                                        currentQuestionIndex++
                                                        questionStartTime = System.currentTimeMillis()
                                                    }
                                                })
                                            )
                                        }
                                    }
                                }
                                "ESSAY", "IDENTIFICATION", "ENUMERATION" -> {
                                    val isEssay = q.type == "ESSAY"
                                    OutlinedTextField(
                                        value = currentAnswer,
                                        onValueChange = { currentAnswer = it },
                                        modifier = Modifier.fillMaxWidth().height(if (isEssay) 150.dp else 60.dp),
                                        label = { Text("Your Answer") },
                                        singleLine = !isEssay,
                                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = if (isEssay) androidx.compose.ui.text.input.ImeAction.Default else androidx.compose.ui.text.input.ImeAction.Done),
                                        keyboardActions = androidx.compose.foundation.text.KeyboardActions(onDone = {
                                            if (currentAnswer.isNotBlank()) {
                                                val duration = System.currentTimeMillis() - questionStartTime
                                                val needsManual = q.type == "ESSAY" || q.type == "VERBAL" || (q.type == "MODIFIED_TRUE_FALSE" && currentAnswer.startsWith("False: ")) || (q.allowBlankManualCheck && currentAnswer.isBlank())
                                                val isCorrect = if (needsManual) false else currentAnswer.trim().equals(q.correctAnswer.trim(), ignoreCase = q.ignoreCase)
                                                val earned = if (isCorrect) q.points else 0
                                                viewModel.submitAnswer(examId, q.id, currentAnswer, isCorrect, duration, needsManual, if (needsManual) 0 else null, earned, q.points, photoBase64, currentLocation)
                                                currentAnswer = ""
                                                currentQuestionIndex++
                                                questionStartTime = System.currentTimeMillis()
                                            }
                                        })
                                    )
                                }
                                "VERBAL" -> {
                                    Button(onClick = { currentAnswer = "[Audio Recorded: ${System.currentTimeMillis()}]" }) {
                                        Text(if (currentAnswer.isEmpty()) "Tap & Speak to Record Answer" else "Audio Recorded! Tap to re-record")
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            val duration = System.currentTimeMillis() - questionStartTime
                            val needsManual = q.type == "ESSAY" || q.type == "VERBAL" || (q.type == "MODIFIED_TRUE_FALSE" && currentAnswer.startsWith("False: ")) || (q.allowBlankManualCheck && currentAnswer.isBlank())
                            val isCorrect = if (needsManual) false else currentAnswer.trim().equals(q.correctAnswer.trim(), ignoreCase = q.ignoreCase)
                            val earned = if (isCorrect) q.points else 0
                            
                            viewModel.submitAnswer(examId, q.id, currentAnswer, isCorrect, duration, needsManual, if (needsManual) 0 else null, earned, q.points, photoBase64, currentLocation)
                            
                            val constraints = androidx.work.Constraints.Builder()
                                .setRequiredNetworkType(androidx.work.NetworkType.CONNECTED)
                                .build()
                            val syncRequest = androidx.work.OneTimeWorkRequestBuilder<com.example.workers.SyncWorker>()
                                .setConstraints(constraints)
                                .build()
                            androidx.work.WorkManager.getInstance(context).enqueue(syncRequest)

                            currentAnswer = ""
                            currentQuestionIndex++
                            questionStartTime = System.currentTimeMillis()
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(16.dp),
                        enabled = currentAnswer.isNotBlank()
                    ) {
                        Text("SUBMIT", fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text("All Questions", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    questions.forEachIndexed { index, q ->
                        val ans = allAnswers[q.id] ?: ""
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text("${index + 1}. ${q.text}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                Spacer(modifier = Modifier.height(16.dp))
                                
                                when (q.type) {
                                    "MULTIPLE_CHOICE" -> {
                                        val opts = listOf(q.optionA, q.optionB, q.optionC, q.optionD).filter { it.isNotBlank() }
                                        opts.forEach { opt ->
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                                            ) {
                                                RadioButton(
                                                    selected = ans == opt,
                                                    onClick = { 
                                                        val updated = allAnswers.toMutableMap()
                                                        updated[q.id] = opt
                                                        allAnswers = updated
                                                     }
                                                )
                                                Text(opt)
                                            }
                                        }
                                    }
                                    "TRUE_FALSE", "MODIFIED_TRUE_FALSE" -> {
                                        Column(modifier = Modifier.fillMaxWidth()) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                                            ) {
                                                RadioButton(
                                                    selected = ans.startsWith("True"),
                                                    onClick = { 
                                                        val updated = allAnswers.toMutableMap()
                                                        updated[q.id] = "True"
                                                        allAnswers = updated
                                                     }
                                                )
                                                Text("True", modifier = Modifier.padding(start = 8.dp))
                                            }
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                                            ) {
                                                RadioButton(
                                                    selected = ans.startsWith("False"),
                                                    onClick = { 
                                                        val updated = allAnswers.toMutableMap()
                                                        updated[q.id] = "False"
                                                        allAnswers = updated
                                                     }
                                                )
                                                Text(if (q.type == "MODIFIED_TRUE_FALSE") "False (Provide correct statement)" else "False", modifier = Modifier.padding(start = 8.dp))
                                            }
                                            if (q.type == "MODIFIED_TRUE_FALSE" && ans.startsWith("False")) {
                                                OutlinedTextField(
                                                    value = if (ans.startsWith("False: ")) ans.removePrefix("False: ") else "",
                                                    onValueChange = {
                                                        val updated = allAnswers.toMutableMap()
                                                        updated[q.id] = "False: $it"
                                                        allAnswers = updated
                                                    },
                                                    modifier = Modifier.fillMaxWidth().padding(start = 48.dp, top = 4.dp, bottom = 8.dp),
                                                    label = { Text("Reason / Correct statement") },
                                                    singleLine = true,
                                                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = androidx.compose.ui.text.input.ImeAction.Done)
                                                )
                                            }
                                        }
                                    }
                                    "ESSAY", "IDENTIFICATION", "ENUMERATION" -> {
                                        val isEssay = q.type == "ESSAY"
                                        OutlinedTextField(
                                            value = ans,
                                            onValueChange = {
                                                val updated = allAnswers.toMutableMap()
                                                updated[q.id] = it
                                                allAnswers = updated
                                            },
                                            modifier = Modifier.fillMaxWidth().height(if (isEssay) 150.dp else 60.dp),
                                            label = { Text("Your Answer") },
                                            singleLine = !isEssay,
                                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = if (isEssay) androidx.compose.ui.text.input.ImeAction.Default else androidx.compose.ui.text.input.ImeAction.Done)
                                        )
                                    }
                                    "VERBAL" -> {
                                        Button(onClick = {
                                            val updated = allAnswers.toMutableMap()
                                            updated[q.id] = "[Audio Recorded: ${System.currentTimeMillis()}]"
                                            allAnswers = updated
                                        }) {
                                            Text(if (ans.isEmpty()) "Tap & Speak to Record Answer" else "Audio Recorded! Tap to re-record")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            val duration = (System.currentTimeMillis() - questionStartTime) / questions.size
                            questions.forEach { q ->
                                val finalAns = allAnswers[q.id] ?: ""
                                val needsManual = q.type == "ESSAY" || q.type == "VERBAL" || (q.type == "MODIFIED_TRUE_FALSE" && finalAns.startsWith("False: ")) || (q.allowBlankManualCheck && finalAns.isBlank())
                                val isCorrect = if (needsManual) false else finalAns.trim().equals(q.correctAnswer.trim(), ignoreCase = q.ignoreCase)
                                val earned = if (isCorrect) q.points else 0
                                
                                viewModel.submitAnswer(examId, q.id, finalAns, isCorrect, duration, needsManual, if (needsManual) 0 else null, earned, q.points, photoBase64, currentLocation)
                            }
                            
                            val constraints = androidx.work.Constraints.Builder()
                                .setRequiredNetworkType(androidx.work.NetworkType.CONNECTED)
                                .build()
                            val syncRequest = androidx.work.OneTimeWorkRequestBuilder<com.example.workers.SyncWorker>()
                                .setConstraints(constraints)
                                .build()
                            androidx.work.WorkManager.getInstance(context).enqueue(syncRequest)

                            currentQuestionIndex = questions.size
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(16.dp),
                        enabled = allAnswers.size == questions.size
                    ) {
                        Text("SUBMIT ALL", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
