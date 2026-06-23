package com.example.ui.admin

import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Exam
import com.example.ui.components.bentoClickable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    viewModel: AdminViewModel,
    onLogout: () -> Unit
) {
    val exams by viewModel.exams.collectAsStateWithLifecycle()
    val questionsList by viewModel.questions.collectAsStateWithLifecycle()
    val resultsList by viewModel.results.collectAsStateWithLifecycle()
    val subjectsList by viewModel.subjects.collectAsStateWithLifecycle()
    val hiddenSubjects by viewModel.hiddenSubjects.collectAsStateWithLifecycle()
    var showCreateDialog by remember { mutableStateOf(false) }
    var showAddQuestionDialog by remember { mutableStateOf<Int?>(null) }
    var showBatchImportDialog by remember { mutableStateOf<Int?>(null) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var showHelpDialog by remember { mutableStateOf(false) }
    
    var requiresSelfie by remember { mutableStateOf(false) }
    
    val isDefaultAdmin = viewModel.currentUser?.username == "SupahAdmin"
    var showDefaultAdminDialog by remember { mutableStateOf(isDefaultAdmin) }
    
    if (showDefaultAdminDialog) {
        var newUsername by remember { mutableStateOf("") }
        var newPassword by remember { mutableStateOf("") }
        var newName by remember { mutableStateOf("") }
        androidx.compose.ui.window.Dialog(onDismissRequest = { /* Must not be dismissed */ }, properties = androidx.compose.ui.window.DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)) {
            Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Welcome to Super Admin Configuration", style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("As the primary administrator, you have full access to manage exams, subjects, and users. Please set your permanent administrator credentials below to secure your system. This name and username will be visible to students and teachers.", style = MaterialTheme.typography.bodyMedium, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = newName, 
                        onValueChange = { newName = it }, 
                        label = { Text("New Name") }, 
                        singleLine = true, 
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = androidx.compose.ui.text.input.ImeAction.Next)
                    )
                    OutlinedTextField(
                        value = newUsername, 
                        onValueChange = { newUsername = it }, 
                        label = { Text("New Username") }, 
                        singleLine = true, 
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = androidx.compose.ui.text.input.ImeAction.Next)
                    )
                    OutlinedTextField(
                        value = newPassword, 
                        onValueChange = { newPassword = it }, 
                        label = { Text("New Password") }, 
                        singleLine = true, 
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = androidx.compose.ui.text.input.ImeAction.Done),
                        keyboardActions = androidx.compose.foundation.text.KeyboardActions(onDone = {
                            if (newUsername.isNotBlank() && newPassword.isNotBlank() && newName.isNotBlank()) {
                                viewModel.updateAdminCredentials(newName, newUsername, newPassword) {
                                    showDefaultAdminDialog = false
                                    onLogout()
                                }
                            }
                        })
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            modifier = Modifier.weight(1f),
                            onClick = { showDefaultAdminDialog = false }
                        ) {
                            Text("Do it later")
                        }
                        Button(
                            modifier = Modifier.weight(1f),
                            onClick = {
                                if (newUsername.isNotBlank() && newPassword.isNotBlank() && newName.isNotBlank()) {
                                    viewModel.updateAdminCredentials(newName, newUsername, newPassword) {
                                        showDefaultAdminDialog = false
                                        onLogout()
                                    }
                                }
                            }
                        ) { Text("Save & Logout") }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(onClick = onLogout) { Text("Logout Now") }
                }
            }
        }
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text("Need Help?") },
            text = { Text("Please contact Ruby Enrique or the owner of the GitHub repository from which this originated for support.") },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) {
                    Text("OK")
                }
            }
        )
    }

    var requiredAvatarLaunch by remember { mutableStateOf(false) }
    var showAccountSettings by remember { mutableStateOf(false) }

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

    if (showAccountSettings && viewModel.currentUser != null) {
        com.example.ui.components.AccountSettingsDialog(
            role = viewModel.currentUser!!.role,
            currentName = viewModel.currentUser!!.name,
            currentUsername = viewModel.currentUser!!.username,
            onDismiss = { showAccountSettings = false },
            onAvatarClick = { showAccountSettings = false; takePictureLauncher.launch(null) },
            onSubmitChange = { type, newValue ->
                viewModel.submitAccountChange(type, newValue)
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.bentoClickable { if (!viewModel.isSuperAdmin) { showAccountSettings = true } }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            if (viewModel.isSuperAdmin) {
                                Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                            } else {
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
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(viewModel.currentUser?.name ?: "Dashboard", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            val subtext = if (viewModel.isSuperAdmin) "Global Management" else "@${viewModel.currentUser?.username ?: "teacher"}"
                            Text(subtext, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                },
                actions = {
                    if (viewModel.isSuperAdmin) {
                        IconButton(onClick = { showHelpDialog = true }) {
                            Icon(Icons.Default.HelpOutline, contentDescription = "Help")
                        }
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Logout")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )
        },
        floatingActionButton = {
            val isSuper = viewModel.isSuperAdmin
            if (selectedTab != 1) {
                FloatingActionButton(
                    onClick = { showCreateDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    val desc = if (selectedTab == 2) {
                        "Add Subject"
                    } else if (isSuper) {
                        "Add Teacher"
                    } else {
                        "Add Exam"
                    }
                    Icon(Icons.Default.Add, contentDescription = desc)
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            
            val resultsList = viewModel.results.collectAsStateWithLifecycle().value
            val examsList = viewModel.exams.collectAsStateWithLifecycle().value

            if (!viewModel.isSuperAdmin) {
                if (examsList.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("PERFORMANCE ANALYTICS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("No exams yet. Create one to see analytics.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                } else {
                    val initialPage = (Int.MAX_VALUE / 2) - ((Int.MAX_VALUE / 2) % examsList.size)
                    androidx.compose.foundation.pager.HorizontalPager(
                        state = androidx.compose.foundation.pager.rememberPagerState(initialPage = initialPage) { Int.MAX_VALUE },
                        modifier = Modifier.fillMaxWidth()
                    ) { page ->
                        val examIndex = page % examsList.size
                        val exam = examsList[examIndex]
                        val examResults = resultsList.filter { it.examId == exam.id }
                        val avgResponseMs = if (examResults.isNotEmpty()) examResults.map { it.durationMs }.average() else 0.0
                        val totalStudentsScored = examResults.map { it.studentId }.distinct().size
                        val avgScore = if (totalStudentsScored > 0) {
                            val totalEarnedByExam = examResults.sumOf { it.earnedPoints }.toDouble()
                            totalEarnedByExam / totalStudentsScored
                        } else 0.0
                        
                        val missedCounts = examResults.filter { !it.isCorrect }.groupBy { it.questionId }.mapValues { it.value.size }
                        val hardestQId = missedCounts.maxByOrNull { it.value }?.key
                        val mostMissedQStr = hardestQId?.let { id -> "Q-$id" } ?: "None"

                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("PERFORMANCE ANALYTICS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("- ${exam.title}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Column(modifier = Modifier.weight(1f).aspectRatio(1f).background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(20.dp)).bentoClickable{}.padding(16.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("${String.format("%.1f", avgResponseMs / 1000)}s", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onSurface)
                                        Text("Avg Resp Time", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Column(modifier = Modifier.weight(1f).aspectRatio(1f).background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(20.dp)).bentoClickable{}.padding(16.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("${String.format("%.1f", avgScore)}", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                        Text("Avg Score", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Column(modifier = Modifier.weight(1f).aspectRatio(1f).background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(20.dp)).bentoClickable{}.padding(16.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("$totalStudentsScored", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                        Text("Total Students", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Column(modifier = Modifier.weight(1f).aspectRatio(1f).background(MaterialTheme.colorScheme.tertiaryContainer, RoundedCornerShape(20.dp)).bentoClickable{}.padding(16.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("$mostMissedQStr", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onTertiaryContainer)
                                        Text("Hardest Q Num", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
                Text("MANAGE ASSESSMENTS & STUDENTS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Spacer(modifier = Modifier.height(8.dp))
            } else {
                Text("ADMIN CENTER", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Spacer(modifier = Modifier.height(8.dp))

                if (viewModel.isSuperAdmin) {
                    var showSqlDialog by remember { mutableStateOf(false) }

                    if (showSqlDialog) {
                        val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current
                        val context = androidx.compose.ui.platform.LocalContext.current
                        AlertDialog(
                            onDismissRequest = { showSqlDialog = false },
                            title = { Text("Supabase Setup Guide") },
                            text = {
                                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                    Text("Step 1. Create a Supabase project at supabase.com.", fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Step 2. Go to the SQL Editor in your Supabase dashboard.", fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Step 3. Paste the following SQL into the editor and run it to create tables.", fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("If prompted, select 'Run without RLS' (we configure RLS below).", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    val sql = """
                                        CREATE TABLE IF NOT EXISTS users (id SERIAL PRIMARY KEY, name TEXT NOT NULL, username TEXT NOT NULL, passkey TEXT NOT NULL, photobase64 TEXT, role TEXT NOT NULL, gradelevel INTEGER NOT NULL);
                                        CREATE TABLE IF NOT EXISTS exams (id SERIAL PRIMARY KEY, title TEXT NOT NULL, description TEXT NOT NULL, targetgradelevel INTEGER NOT NULL, isonequestionatatime BOOLEAN NOT NULL, ispublicdefault BOOLEAN NOT NULL, timelimitseconds INTEGER NOT NULL, subject TEXT NOT NULL, referenceid TEXT NOT NULL, randomizequestions BOOLEAN NOT NULL, isclosed BOOLEAN NOT NULL, closetimems BIGINT);
                                        CREATE TABLE IF NOT EXISTS questions (id SERIAL PRIMARY KEY, testid INTEGER NOT NULL, text TEXT NOT NULL, type TEXT NOT NULL, targetgradelevel INTEGER NOT NULL, optiona TEXT NOT NULL, optionb TEXT NOT NULL, optionc TEXT NOT NULL, optiond TEXT NOT NULL, correctanswer TEXT NOT NULL, points INTEGER NOT NULL, ignorecase BOOLEAN NOT NULL, allowblankmanualcheck BOOLEAN NOT NULL);
                                        CREATE TABLE IF NOT EXISTS results (id SERIAL PRIMARY KEY, studentid INTEGER NOT NULL, examid INTEGER NOT NULL, questionid INTEGER NOT NULL, studentanswer TEXT NOT NULL, iscorrect BOOLEAN NOT NULL, durationms BIGINT NOT NULL, needsmanualgrading BOOLEAN NOT NULL, manualscore INTEGER, earnedpoints INTEGER NOT NULL, possiblepoints INTEGER NOT NULL, photobase64 TEXT, location TEXT);
                                        CREATE TABLE IF NOT EXISTS admin_logs (id SERIAL PRIMARY KEY, adminusername TEXT NOT NULL, action TEXT NOT NULL, target TEXT NOT NULL, reason TEXT NOT NULL, timestamp BIGINT NOT NULL);
                                        CREATE TABLE IF NOT EXISTS subjects (name TEXT PRIMARY KEY);
                                        CREATE TABLE IF NOT EXISTS app_config (name TEXT PRIMARY KEY, value TEXT NOT NULL);
                                        CREATE TABLE IF NOT EXISTS comments (id SERIAL PRIMARY KEY, examid INTEGER NOT NULL, questionid INTEGER, studentid INTEGER NOT NULL, text TEXT NOT NULL, timestamp BIGINT NOT NULL);
                                        CREATE TABLE IF NOT EXISTS approval_requests (id SERIAL PRIMARY KEY, userid INTEGER NOT NULL, requesttype TEXT NOT NULL, newvalue TEXT NOT NULL, status TEXT NOT NULL, requesterrole TEXT NOT NULL, timestamp BIGINT NOT NULL);
                                        
                                        ALTER TABLE users ENABLE ROW LEVEL SECURITY;
                                        CREATE POLICY "Allow all users" ON users FOR ALL TO anon USING (true) WITH CHECK (true);
                                        ALTER TABLE exams ENABLE ROW LEVEL SECURITY;
                                        CREATE POLICY "Allow all exams" ON exams FOR ALL TO anon USING (true) WITH CHECK (true);
                                        ALTER TABLE questions ENABLE ROW LEVEL SECURITY;
                                        CREATE POLICY "Allow all questions" ON questions FOR ALL TO anon USING (true) WITH CHECK (true);
                                        ALTER TABLE results ENABLE ROW LEVEL SECURITY;
                                        CREATE POLICY "Allow all results" ON results FOR ALL TO anon USING (true) WITH CHECK (true);
                                        ALTER TABLE admin_logs ENABLE ROW LEVEL SECURITY;
                                        CREATE POLICY "Allow all logs" ON admin_logs FOR ALL TO anon USING (true) WITH CHECK (true);
                                        ALTER TABLE subjects ENABLE ROW LEVEL SECURITY;
                                        CREATE POLICY "Allow all subjects" ON subjects FOR ALL TO anon USING (true) WITH CHECK (true);
                                        ALTER TABLE app_config ENABLE ROW LEVEL SECURITY;
                                        CREATE POLICY "Allow all config" ON app_config FOR ALL TO anon USING (true) WITH CHECK (true);
                                        ALTER TABLE comments ENABLE ROW LEVEL SECURITY;
                                        CREATE POLICY "Allow all comments" ON comments FOR ALL TO anon USING (true) WITH CHECK (true);
                                        ALTER TABLE approval_requests ENABLE ROW LEVEL SECURITY;
                                        CREATE POLICY "Allow all approvals" ON approval_requests FOR ALL TO anon USING (true) WITH CHECK (true);
                                        
                                        INSERT INTO app_config (name, value) VALUES ('min_version', '1') ON CONFLICT DO NOTHING;
                                    """.trimIndent()
                                    OutlinedTextField(
                                        value = sql,
                                        onValueChange = {},
                                        readOnly = true,
                                        modifier = Modifier.fillMaxWidth().height(150.dp),
                                        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 10.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Button(
                                        onClick = {
                                            clipboardManager.setText(androidx.compose.ui.text.AnnotatedString(sql))
                                            android.widget.Toast.makeText(context, "Copied to clipboard!", android.widget.Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Copy SQL")
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Step 4. Connect to your Supabase project in Secrets using the API URL and Anon Key.", fontWeight = FontWeight.Bold)
                                }
                            },
                            confirmButton = {
                                Button(onClick = { showSqlDialog = false }) { Text("Close") }
                            }
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val context = androidx.compose.ui.platform.LocalContext.current
                        Button(onClick = { 
                            val constraints = androidx.work.Constraints.Builder()
                                    .setRequiredNetworkType(androidx.work.NetworkType.CONNECTED)
                                    .build()
                                val syncRequest = androidx.work.OneTimeWorkRequestBuilder<com.example.workers.SyncWorker>()
                                    .setConstraints(constraints)
                                    .build()
                                androidx.work.WorkManager.getInstance(context).enqueue(syncRequest)
                         }, modifier = Modifier.weight(1f)) {
                            Text("Force Cloud Sync")
                        }
                        OutlinedButton(onClick = { showSqlDialog = true }, modifier = Modifier.weight(1f)) {
                            Text("DB Setup Guide")
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
            
            val isSuper = viewModel.isSuperAdmin
            TabRow(selectedTabIndex = selectedTab, containerColor = MaterialTheme.colorScheme.background) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text(if (isSuper) "Users" else "Exams") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text(if (isSuper) "Logs" else "Subjects") })
                if (isSuper) {
                    Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Subjects") })
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            if (selectedTab == 0) {
                if (isSuper) {
                    val adminsList = viewModel.admins.collectAsStateWithLifecycle().value
                    val studentsList = viewModel.students.collectAsStateWithLifecycle().value
                    val approvalsList = viewModel.pendingApprovals.collectAsStateWithLifecycle().value
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (approvalsList.isNotEmpty()) {
                            item { Text("Pending Change Approvals", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 8.dp), color = MaterialTheme.colorScheme.error) }
                            items(approvalsList) { req ->
                                Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.errorContainer, modifier = Modifier.fillMaxWidth()) {
                                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${req.requesterRole} request: ${req.requestType}", style = MaterialTheme.typography.titleSmall)
                                            Text("New Value: ${req.newValue}", style = MaterialTheme.typography.bodySmall)
                                        }
                                        Row {
                                            IconButton(onClick = { viewModel.resolveApproval(req, true) }) { Icon(Icons.Default.Check, contentDescription = "Approve", tint = androidx.compose.ui.graphics.Color(0xFF2E7D32)) }
                                            IconButton(onClick = { viewModel.resolveApproval(req, false) }) { Icon(Icons.Default.Delete, contentDescription = "Reject", tint = MaterialTheme.colorScheme.error) }
                                        }
                                    }
                                }
                            }
                            item { Spacer(modifier = Modifier.height(16.dp)) }
                        }
                        item { Text("Teachers & Admins", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 8.dp)) }
                        items(adminsList) { adm ->
                             Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                                 Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                     Column {
                                         Text(adm.name, style = MaterialTheme.typography.titleMedium)
                                         Text(adm.username, style = MaterialTheme.typography.bodySmall)
                                     }
                                     Button(onClick = { viewModel.deleteAdmin(adm.id) }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                                         Text("Delete")
                                     }
                                 }
                             }
                        }
                        item { Spacer(modifier = Modifier.height(16.dp)) }
                        item { Text("Students", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 8.dp)) }
                        items(studentsList) { stu ->
                             Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                                 Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                     Column {
                                         Text(stu.name, style = MaterialTheme.typography.titleMedium)
                                         Text(stu.username, style = MaterialTheme.typography.bodySmall)
                                     }
                                     Button(onClick = { viewModel.deleteStudent(stu.id, "Admin global deletion") }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                                         Text("Delete")
                                     }
                                 }
                             }
                        }
                    }
                } else {
                    if (exams.isEmpty()) {
                        Text("No exams created yet. Click + to add.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(exams) { exam ->
                                ExamItem(exam, questionsList, resultsList, viewModel.students.collectAsStateWithLifecycle().value, onAddQuestion = { showAddQuestionDialog = it }, onBatchImport = { showBatchImportDialog = it }, viewModel = viewModel)
                            }
                        }
                    }
                }
            } else if (selectedTab == 1) {
                if (isSuper) {
                    val logs = viewModel.adminLogs.collectAsStateWithLifecycle().value
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(logs) { log ->
                             Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                                 Column(modifier = Modifier.padding(16.dp)) {
                                     Text("[${log.adminUsername}] ${log.action}", style = MaterialTheme.typography.titleSmall)
                                     Text("Target: ${log.target}", style = MaterialTheme.typography.bodySmall)
                                     Text("Reason: ${log.reason}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                                 }
                             }
                        }
                    }
                } else {
                    val availableSubjects = subjectsList.filter { !hiddenSubjects.contains(it.name) }
                    if (availableSubjects.isEmpty()) {
                        Text("No subjects available.", modifier = Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(availableSubjects) { subj ->
                                Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(subj.name, style = MaterialTheme.typography.titleMedium)
                                        IconButton(onClick = { viewModel.toggleSubjectVisibility(subj.name) }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Remove Subject", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    
                }
            } else if (selectedTab == 2) {
                val availableSubjects = subjectsList.filter { !hiddenSubjects.contains(it.name) }
                if (availableSubjects.isEmpty()) {
                    Text("No subjects available.", modifier = Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(availableSubjects) { subj ->
                            Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(subj.name, style = MaterialTheme.typography.titleMedium)
                                    IconButton(onClick = { viewModel.toggleSubjectVisibility(subj.name) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Remove Subject", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showCreateDialog) {
            if (selectedTab == 2) {
                var subjectName by remember { mutableStateOf("") }
                AlertDialog(
                    onDismissRequest = { showCreateDialog = false },
                    title = { Text("Add Subject") },
                    text = {
                        OutlinedTextField(value = subjectName, onValueChange = { subjectName = it }, label = { Text("Subject Name") }, singleLine = true)
                    },
                    confirmButton = {
                        Button(onClick = { if(subjectName.isNotBlank()) viewModel.createSubject(subjectName); showCreateDialog = false }) { Text("Create") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
                    }
                )
            } else if (viewModel.isSuperAdmin) {
                if (selectedTab == 0) {
                    var adminName by remember { mutableStateOf("") }
                    var adminUser by remember { mutableStateOf("") }
                    var adminPass by remember { mutableStateOf("") }
                    
                    AlertDialog(
                        onDismissRequest = { showCreateDialog = false },
                        title = { Text("Add Teacher") },
                        text = {
                            Column {
                                OutlinedTextField(value = adminName, onValueChange = { adminName = it }, label = { Text("Name") }, singleLine = true)
                                OutlinedTextField(value = adminUser, onValueChange = { 
                                    if (it.all { char -> char.isLetterOrDigit() || char == '_' }) adminUser = it
                                }, label = { Text("Username") }, singleLine = true)
                                OutlinedTextField(value = adminPass, onValueChange = { adminPass = it }, label = { Text("Password") }, singleLine = true)
                            }
                        },
                        confirmButton = {
                            Button(onClick = { viewModel.createAdmin(adminName, adminUser, adminPass); showCreateDialog = false }) { Text("Create") }
                        },
                        dismissButton = {
                            TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
                        }
                    )
                }
            } else {
                var title by remember { mutableStateOf("") }
                var grade by remember { mutableStateOf("") }
                var subject by remember { mutableStateOf("General") }
                var timeLimit by remember { mutableStateOf("") }
                var timeLimitType by remember { mutableStateOf("Minutes") }
                var isOneQuestionAtATime by remember { mutableStateOf(true) }
                AlertDialog(
                    onDismissRequest = { showCreateDialog = false },
                    containerColor = MaterialTheme.colorScheme.surface,
                    title = { Text("New Exam", color = MaterialTheme.colorScheme.onSurface) },
                    text = {
                        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                            OutlinedTextField(
                                value = title, 
                                onValueChange = { title = it }, 
                                label = { Text("Title") },
                                shape = RoundedCornerShape(12.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = grade, 
                                onValueChange = { if(it.isEmpty() || it.all { char -> char.isDigit() }) grade = it }, 
                                label = { Text("Target Grade Level (0 for all)") },
                                shape = RoundedCornerShape(12.dp),
                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            var subjectExpanded by remember { mutableStateOf(false) }
                            
                            ExposedDropdownMenuBox(
                                expanded = subjectExpanded,
                                onExpandedChange = { subjectExpanded = it }
                            ) {
                                OutlinedTextField(
                                    value = subject,
                                    onValueChange = { if(viewModel.isSuperAdmin) subject = it },
                                    readOnly = !viewModel.isSuperAdmin,
                                    label = { Text(if(viewModel.isSuperAdmin) "Subject (Select or type new)" else "Subject (Select from list)") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = subjectExpanded) },
                                    modifier = Modifier.menuAnchor(
                                        if (viewModel.isSuperAdmin) androidx.compose.material3.MenuAnchorType.PrimaryEditable 
                                        else androidx.compose.material3.MenuAnchorType.PrimaryNotEditable, 
                                        true
                                    ).fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    singleLine = true
                                )
                                ExposedDropdownMenu(
                                    expanded = subjectExpanded,
                                    onDismissRequest = { subjectExpanded = false }
                                ) {
                                    val visibleSubjects = subjectsList.filter { !hiddenSubjects.contains(it.name) }.map { it.name }
                                    val allAvailableSubjects = (visibleSubjects + exams.map { it.subject }).distinct().filter { !hiddenSubjects.contains(it) }.sorted()
                                    val filtered = if(viewModel.isSuperAdmin) allAvailableSubjects.filter { it.contains(subject, true) } else allAvailableSubjects
                                    if(filtered.isEmpty()){
                                        DropdownMenuItem(text = { Text("General") }, onClick = { subject = "General"; subjectExpanded = false })
                                    } else {
                                        filtered.forEach { s ->
                                            DropdownMenuItem(text = { Text(s) }, onClick = { subject = s; subjectExpanded = false })
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = timeLimit, 
                                    onValueChange = { if(it.all { char -> char.isDigit() }) timeLimit = it }, 
                                    label = { Text("Duration") },
                                    shape = RoundedCornerShape(12.dp),
                                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                                    modifier = Modifier.weight(1f)
                                )
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        RadioButton(selected = timeLimitType == "Minutes", onClick = { timeLimitType = "Minutes" })
                                        Text("Min", style = MaterialTheme.typography.bodySmall)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        RadioButton(selected = timeLimitType == "Seconds", onClick = { timeLimitType = "Seconds" })
                                        Text("Sec", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Switch(
                                    checked = isOneQuestionAtATime,
                                    onCheckedChange = { isOneQuestionAtATime = it }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("One Question At A Time", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Switch(
                                    checked = requiresSelfie,
                                    onCheckedChange = { requiresSelfie = it }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Require Identity Selfie", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    },
                    confirmButton = {
                        Button(onClick = {
                            val limitInput = timeLimit.toIntOrNull() ?: 0
                            val finalLimit = if (timeLimitType == "Minutes") limitInput * 60 else limitInput
                            val desc = if (requiresSelfie) "[REQ_PHOTO]" else ""
                            viewModel.createExam(title, desc, grade.toIntOrNull() ?: 0, isOneQuestionAtATime, finalLimit, subject)
                            showCreateDialog = false
                        }) { Text("Create") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showCreateDialog = false }) { Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    }
                )
            }
        }

        if (showAddQuestionDialog != null) {
            val eid = showAddQuestionDialog!!
            var text by remember { mutableStateOf("") }
            var correct by remember { mutableStateOf("") }
            var type by remember { mutableStateOf("MULTIPLE_CHOICE") }
            var optA by remember { mutableStateOf("") }
            var optB by remember { mutableStateOf("") }
            var optC by remember { mutableStateOf("") }
            var optD by remember { mutableStateOf("") }
            var points by remember { mutableStateOf("1") }
            var ignoreCase by remember { mutableStateOf(true) }
            var allowBlank by remember { mutableStateOf(false) }
            
            androidx.compose.ui.window.Dialog(
                onDismissRequest = { showAddQuestionDialog = null },
                properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth().padding(16.dp).imePadding()
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text("Add Question", style = MaterialTheme.typography.titleLarge)
                        Spacer(modifier = Modifier.height(16.dp))
                        Column(modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
                            Text("Type:")
                            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                TextButton(onClick = { type = "MULTIPLE_CHOICE" }) { Text("MCQ", color = if(type=="MULTIPLE_CHOICE") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant) }
                                TextButton(onClick = { type = "TRUE_FALSE" }) { Text("T/F", color = if(type=="TRUE_FALSE") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant) }
                                TextButton(onClick = { type = "MODIFIED_TRUE_FALSE" }) { Text("Mod T/F", color = if(type=="MODIFIED_TRUE_FALSE") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant) }
                                TextButton(onClick = { type = "ESSAY" }) { Text("Essay", color = if(type=="ESSAY") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant) }
                                TextButton(onClick = { type = "IDENTIFICATION" }) { Text("Ident", color = if(type=="IDENTIFICATION") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant) }
                                TextButton(onClick = { type = "VERBAL" }) { Text("Verbal", color = if(type=="VERBAL") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant) }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text("Question Text") }, modifier = Modifier.fillMaxWidth())
                            
                            if (type == "IDENTIFICATION") {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Switch(checked = ignoreCase, onCheckedChange = { ignoreCase = it })
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Ignore Case Sensitivity")
                                }
                            }
                            
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Switch(checked = allowBlank, onCheckedChange = { allowBlank = it })
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Allow blank answering for manual check")
                            }

                            if (type == "TRUE_FALSE") {
                                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                    Text("Correct Answer:")
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        RadioButton(selected = correct == "True", onClick = { correct = "True" })
                                        Text("True")
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        RadioButton(selected = correct == "False", onClick = { correct = "False" })
                                        Text("False")
                                    }
                                }
                            } else if (type == "MODIFIED_TRUE_FALSE") {
                                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                    Text("Is Statement:")
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        RadioButton(selected = correct == "True", onClick = { correct = "True" })
                                        Text("True")
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        RadioButton(selected = correct != "True", onClick = { correct = "" })
                                        Text("False (Needs Correction)")
                                    }
                                }
                                if (correct != "True") {
                                    OutlinedTextField(value = correct, onValueChange = { correct = it }, label = { Text("Corrected Text") }, modifier = Modifier.fillMaxWidth())
                                }
                            } else if (type != "ESSAY" && type != "VERBAL") {
                                OutlinedTextField(value = correct, onValueChange = { correct = it }, label = { Text("Correct Answer") }, modifier = Modifier.fillMaxWidth())
                            }
                            
                            OutlinedTextField(value = points, onValueChange = { if(it.all{ c->c.isDigit() }) points = it }, label = { Text("Points") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number))
                            
                            if (type == "MULTIPLE_CHOICE") {
                                OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text("Option A") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text("Option B") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = optC, onValueChange = { optC = it }, label = { Text("Option C") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = optD, onValueChange = { optD = it }, label = { Text("Option D") }, modifier = Modifier.fillMaxWidth())
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { showAddQuestionDialog = null }) { Text("Cancel") }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(onClick = {
                                val cAns = correct
                                viewModel.addQuestionToExam(eid, text, type, cAns, listOf(optA, optB, optC, optD), points.toIntOrNull() ?: 1, ignoreCase, allowBlank)
                                showAddQuestionDialog = null
                            }) { Text("Add") }
                        }
                    }
                }
            }
        }
        
        if (showBatchImportDialog != null) {
            val eid = showBatchImportDialog!!
            var importText by remember { mutableStateOf("") }
            val context = androidx.compose.ui.platform.LocalContext.current
            
            val launcher = androidx.activity.compose.rememberLauncherForActivityResult(
                contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
            ) { uri: android.net.Uri? ->
                uri?.let {
                    try {
                        context.contentResolver.openInputStream(it)?.bufferedReader()?.use { reader ->
                            importText = reader.readText()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }

            androidx.compose.ui.window.Dialog(
                onDismissRequest = { showBatchImportDialog = null },
                properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth().padding(16.dp).imePadding()
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text("Batch Import Questions", style = MaterialTheme.typography.titleLarge)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("You can paste or upload your test content in the box below. It supports .txt, .pdf, and .docx formats via upload. The system expects questions separated by blank lines.\n\nFormat:\nQ: (The text of the question)\nA: (Option A if multiple choice)\nB: (Option B)\nANS: (Correct answer text or Option Letter)\nPT: (Number of points)\n\nNote: If options A/B are provided, it becomes Multiple Choice. If omitted, it's Identification.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row {
                            Button(onClick = { launcher.launch("*/*") }) {
                                Text("Upload TXT, PDF, DOCX")
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = importText,
                            onValueChange = { importText = it },
                            modifier = Modifier.weight(1f, fill = false).fillMaxWidth(),
                            label = { Text("Paste Raw Unstructured Content Here") }
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { showBatchImportDialog = null }) { Text("Cancel") }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(onClick = {
                                try {
                                    val seenQuestions = mutableSetOf<String>()
                                    val blocks = importText.split(Regex("\\n\\s*\\n")).map { it.trim() }.filter { it.isNotEmpty() }
                                    if (blocks.isEmpty()) error("No structured questions found.")
                                    for (block in blocks) {
                                        val lines = block.lines().map { it.trim() }.filter { it.isNotEmpty() }
                                        if (lines.isEmpty()) continue
                                        
                                        var qText = lines[0].removePrefix("Q:").removePrefix("Question:").trim()
                                        if (qText.isEmpty() || !seenQuestions.add(qText.lowercase())) continue
                                        
                                        var optA = ""; var optB = ""; var optC = ""; var optD = ""
                                        var ans = ""
                                        var pts = 1
                                        
                                        var isTrueFalse = false
                                        
                                        for (line in lines.drop(1)) {
                                            val lupper = line.uppercase()
                                            when {
                                                lupper.startsWith("A:") || lupper.startsWith("A)") -> optA = line.drop(2).trim()
                                                lupper.startsWith("B:") || lupper.startsWith("B)") -> optB = line.drop(2).trim()
                                                lupper.startsWith("C:") || lupper.startsWith("C)") -> optC = line.drop(2).trim()
                                                lupper.startsWith("D:") || lupper.startsWith("D)") -> optD = line.drop(2).trim()
                                                lupper.startsWith("ANS:") || lupper.startsWith("ANSWER:") -> ans = line.substringAfter(":").trim()
                                                lupper.startsWith("PT:") || lupper.startsWith("POINTS:") -> pts = line.substringAfter(":").trim().toIntOrNull() ?: 1
                                                lupper.startsWith("T/F") || lupper.startsWith("TRUE/FALSE") -> isTrueFalse = true
                                            }
                                        }
                                        
                                        if (ans.isEmpty()) error("Question '$qText' is missing an answer (ANS: <answer>).")
                                        
                                        if (isTrueFalse || (optA.isEmpty() && optB.isEmpty() && (ans.equals("True", true) || ans.equals("False", true)))) {
                                            optA = "True"
                                            optB = "False"
                                            if (ans.equals("T", true)) ans = "True"
                                            if (ans.equals("F", true)) ans = "False"
                                        }
                                        
                                        val type = if (optA.isNotEmpty() || optB.isNotEmpty()) "MULTIPLE_CHOICE" else "IDENTIFICATION"
                                        val correctAns = if (type == "MULTIPLE_CHOICE") {
                                            when (ans.uppercase()) {
                                                "A" -> optA
                                                "B" -> optB
                                                "C" -> optC
                                                "D" -> optD
                                                else -> ans
                                            }
                                        } else ans

                                        viewModel.addQuestionToExam(eid, qText, type, correctAns, listOf(optA, optB, optC, optD), pts)
                                    }
                                    showBatchImportDialog = null
                                    android.widget.Toast.makeText(context, "Successfully imported questions.", android.widget.Toast.LENGTH_SHORT).show()
                                } catch (e: Exception) {
                                    android.widget.Toast.makeText(context, "Import failed: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
                                }
                            }) { Text("Parse & Add") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExamItem(
    exam: Exam, 
    allQuestions: List<com.example.data.Question>,
    allResults: List<com.example.data.Result>,
    allStudents: List<com.example.data.User>,
    onAddQuestion: (Int) -> Unit, 
    onBatchImport: (Int) -> Unit,
    viewModel: AdminViewModel
) {
    var expanded by remember { mutableStateOf(false) }
    var expandedQuestion by remember { mutableStateOf<Int?>(null) }
    val context = androidx.compose.ui.platform.LocalContext.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth().bentoClickable { expanded = !expanded }
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(exam.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            Text("Ref ID: ${exam.referenceId}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(4.dp))
            val examQuestions = allQuestions.filter { it.testId == exam.id }
            val examResults = allResults.filter { it.examId == exam.id }
            Text("Target Grade: ${if (exam.targetGradeLevel == 0) "All" else exam.targetGradeLevel} | Questions: ${examQuestions.size}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(12.dp))
            
            if (expanded) {
                val commentsList = viewModel.getCommentsForExam(exam.id).collectAsStateWithLifecycle(initialValue = emptyList()).value
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    Button(onClick = { onAddQuestion(exam.id) }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer)) { Text("Add Question") }
                    Button(onClick = { onBatchImport(exam.id) }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)) { Text("Batch Import") }
                    Button(onClick = { viewModel.toggleRandomize(exam) }) { 
                        Text(if(exam.randomizeQuestions) "Randomize: ON" else "Randomize: OFF") 
                    }
                    Button(onClick = { viewModel.toggleExamClosed(exam) }, colors = ButtonDefaults.buttonColors(containerColor = if(exam.isClosed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)) {
                        Text(if (exam.isClosed) "Reopen Test" else "Close Test")
                    }
                    var showTimerDialog by remember { mutableStateOf(false) }
                    Button(onClick = { showTimerDialog = true }) { Text(if (exam.closeTimeMs != null) "Extend Auto-Close" else "Set Auto-Close") }
                    
                    if (showTimerDialog) {
                        var timerInput by remember { mutableStateOf("") }
                        AlertDialog(
                            onDismissRequest = { showTimerDialog = false },
                            title = { Text("Set Auto-Close Timer (Minutes)") },
                            text = { OutlinedTextField(value = timerInput, onValueChange = { if(it.all { c -> c.isDigit() }) timerInput = it }) },
                            confirmButton = {
                                Button(onClick = { 
                                    if(timerInput.isNotBlank()) viewModel.setExamAutoCloseTimer(exam, timerInput.toInt())
                                    showTimerDialog = false 
                                }) { Text("Set") }
                            },
                            dismissButton = {
                                TextButton(onClick = { 
                                    viewModel.setExamAutoCloseTimer(exam, 0)
                                    showTimerDialog = false 
                                }) { Text("Clear Timer") }
                            }
                        )
                    }

                    Button(onClick = {
                        val csvHeader = "Student Name,Score\n"
                        val csvData = examResults.groupBy { it.studentId }.map { (sid, res) -> 
                            val sname = allStudents.find { it.id == sid }?.name ?: "Unknown"
                            val score = res.sumOf { it.earnedPoints }
                            "\"$sname\",$score"
                        }.joinToString("\n")
                        val sendIntent = android.content.Intent().apply {
                            action = android.content.Intent.ACTION_SEND
                            putExtra(android.content.Intent.EXTRA_TEXT, csvHeader + csvData)
                            type = "text/csv"
                        }
                        context.startActivity(android.content.Intent.createChooser(sendIntent, "Export Scores"))
                    }) { Text("Export to CSV") }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                examQuestions.forEach { q ->
                    val correctCount = examResults.count { it.questionId == q.id && it.isCorrect }
                    val totalCount = examResults.count { it.questionId == q.id }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant, 
                        shape = RoundedCornerShape(8.dp), 
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp).bentoClickable { expandedQuestion = if (expandedQuestion == q.id) null else q.id }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(q.text, style = MaterialTheme.typography.bodyMedium)
                                    Text("Correct: $correctCount / $totalCount", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                                }
                                IconButton(onClick = { viewModel.deleteQuestion(q.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                            if (expandedQuestion == q.id) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Student Answers:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                val qResults = examResults.filter { it.questionId == q.id }
                                if (qResults.isEmpty()) {
                                    Text("No answers yet.", style = MaterialTheme.typography.bodySmall)
                                } else {
                                    qResults.forEach { res ->
                                        val studentName = allStudents.find { it.id == res.studentId }?.name ?: "Unknown"
                                        val statusLabel = if (res.isCorrect) "✓ Correct" else "✗ Incorrect (${res.studentAnswer})"
                                        val color = if (res.isCorrect) androidx.compose.ui.graphics.Color(0xFF2E7D32) else MaterialTheme.colorScheme.error
                                        Text("- $studentName: $statusLabel", style = MaterialTheme.typography.bodySmall, color = color)
                                    }
                                }
                                val qComments = commentsList.filter { it.questionId == q.id }
                                if (qComments.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Comments:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                    qComments.forEach { c ->
                                        val studentName = allStudents.find { it.id == c.studentId }?.name ?: "Unknown"
                                        Text("- $studentName: ${c.text}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

