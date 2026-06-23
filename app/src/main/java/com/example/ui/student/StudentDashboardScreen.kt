package com.example.ui.student

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay

import com.example.ui.components.bentoClickable
import com.example.workers.SyncWorker

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentDashboardScreen(
    viewModel: StudentViewModel,
    onLogout: () -> Unit,
    onStartTest: (Int) -> Unit
) {
    val exams by viewModel.exams.collectAsStateWithLifecycle()
    val results by viewModel.results.collectAsStateWithLifecycle()
    val context = LocalContext.current
    
    var previousExamCount by remember { mutableIntStateOf(-1) }
    
    val takePictureLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            val baos = java.io.ByteArrayOutputStream()
            bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 70, baos)
            val b64 = android.util.Base64.encodeToString(baos.toByteArray(), android.util.Base64.DEFAULT)
            viewModel.updatePhoto(b64)
        }
    }

    LaunchedEffect(viewModel.currentUser?.photoBase64) {
        if (viewModel.currentUser?.photoBase64 == "APPROVED_RETAKE") {
            delay(500)
            takePictureLauncher.launch(null)
        }
    }

    LaunchedEffect(exams.size) {
        if (previousExamCount != -1 && exams.size > previousExamCount) {
            android.widget.Toast.makeText(context, "A new test has been uploaded!", android.widget.Toast.LENGTH_LONG).show()
        }
        previousExamCount = exams.size
    }

    LaunchedEffect(Unit) {
        while (true) {
            try {
                val syncRequest = androidx.work.OneTimeWorkRequestBuilder<SyncWorker>()
                    .setConstraints(androidx.work.Constraints.Builder()
                        .setRequiredNetworkType(androidx.work.NetworkType.CONNECTED)
                        .build())
                    .build()
                androidx.work.WorkManager.getInstance(context).enqueueUniqueWork(
                    "student_dashboard_warm_sync",
                    androidx.work.ExistingWorkPolicy.REPLACE,
                    syncRequest
                )
            } catch (e: Exception) {}
            delay(10000L)
        }
    }

    Scaffold(
        topBar = {
            var showAccountSettings by remember { mutableStateOf(false) }
            val takePictureLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
                androidx.activity.result.contract.ActivityResultContracts.TakePicturePreview()
            ) { bitmap ->
                if (bitmap != null) {
                    val stream = java.io.ByteArrayOutputStream()
                    bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 70, stream)
                    viewModel.updatePhoto(android.util.Base64.encodeToString(stream.toByteArray(), android.util.Base64.DEFAULT))
                }
            }

            if (showAccountSettings && viewModel.currentUser != null) {
                com.example.ui.components.AccountSettingsDialog(
                    role = viewModel.currentUser!!.role,
                    currentName = viewModel.currentUser!!.name,
                    currentUsername = viewModel.currentUser!!.username,
                    onDismiss = { showAccountSettings = false },
                    onAvatarClick = { showAccountSettings = false; takePictureLauncher.launch(null) },
                    onSubmitChange = { type, newValue ->
                        viewModel.submitAccountChange(type, newValue)
                        showAccountSettings = false
                    }
                )
            }

            TopAppBar(
                title = { 
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.bentoClickable { showAccountSettings = true }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            val photo = viewModel.currentUser?.photoBase64
                            if (photo != null && photo != "REQUESTED" && photo != "APPROVED") {
                                val bitmap = try {
                                    val bytes = android.util.Base64.decode(photo, android.util.Base64.DEFAULT)
                                    android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                                } catch (e: Exception) { null }
                                if (bitmap != null) {
                                    androidx.compose.foundation.Image(
                                        bitmap = bitmap.asImageBitmap(),
                                        contentDescription = "Avatar",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                    )
                                } else {
                                    Icon(androidx.compose.material.icons.Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                                }
                            } else {
                                Icon(androidx.compose.material.icons.Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(viewModel.currentUser?.name ?: "Student Portal", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("@${viewModel.currentUser?.username ?: "student"}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Logout")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().bentoClickable { }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(56.dp).clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
                        val photo = viewModel.currentUser?.photoBase64
                        if (photo != null && photo != "REQUESTED") {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Saved", tint = Color(0xFF4CAF50), modifier = Modifier.size(32.dp))
                        } else {
                            Icon(Icons.Default.Person, contentDescription = "Camera", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(32.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        val photo = viewModel.currentUser?.photoBase64
                        if (photo == null || photo == "REQUESTED") {
                            Text("No Image Found", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                            Text("Click avatar to request selfie.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            Text("Image Saved", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                            Text("Selfie matches current session.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            Text("CURRENT ASSESSMENTS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Spacer(modifier = Modifier.height(8.dp))
            
            if (exams.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth().bentoClickable { }
                ) {
                    Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No tests assigned.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    items(exams) { exam ->
                        val isClosed = exam.isClosed || (exam.closeTimeMs != null && System.currentTimeMillis() > exam.closeTimeMs)
                        val hasTaken = viewModel.hasTakenExam(exam.id, results)
                        Surface(
                            shape = RoundedCornerShape(28.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.fillMaxWidth().bentoClickable {
                                if (!hasTaken && !isClosed) onStartTest(exam.id)
                            }
                        ) {
                            Column(modifier = Modifier.padding(24.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (hasTaken) MaterialTheme.colorScheme.secondary else if (isClosed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                ) {
                                    Text(if (hasTaken) "COMPLETED" else if (isClosed) "CLOSED" else "ASSIGNED", color = MaterialTheme.colorScheme.onPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(exam.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                Text("Ref ID: ${exam.referenceId} • ${if (exam.targetGradeLevel == 0) "All Grades" else "Grade ${exam.targetGradeLevel}"}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
                            }
                        }
                    }
                }
            }
        }
    }
}
