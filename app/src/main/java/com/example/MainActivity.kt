package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.data.AppDatabase
import com.example.data.AppRepository
import com.example.di.AppViewModelProvider
import com.example.ui.navigation.AppNavGraph
import com.example.ui.theme.MyApplicationTheme
import com.example.utils.GlobalExceptionHandler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.work.WorkManager
import androidx.work.OneTimeWorkRequestBuilder
import com.example.workers.SyncWorker

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        GlobalExceptionHandler.setup(applicationContext)
        enableEdgeToEdge()
        
        val database = AppDatabase.getDatabase(this)
        val repository = AppRepository(database.appDao(), applicationContext)
        val provider = AppViewModelProvider(repository)
        
        try {
            // Trigger an immediate sync to get cloud-backup accounts/exams on startup!
            val immediateSyncRequest = OneTimeWorkRequestBuilder<SyncWorker>().build()
            WorkManager.getInstance(applicationContext).enqueueUniqueWork(
                "app_startup_sync",
                androidx.work.ExistingWorkPolicy.REPLACE,
                immediateSyncRequest
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
        
        setContent {
            MyApplicationTheme {
                var crashMsg by remember { mutableStateOf(GlobalExceptionHandler.getLastCrashInfo(this)) }
                
                if (crashMsg != null) {
                    AlertDialog(
                        onDismissRequest = {},
                        title = { Text("App Recovered from Crash") },
                        text = { 
                            Text(crashMsg ?: "", modifier = Modifier.verticalScroll(rememberScrollState()))
                        },
                        confirmButton = {
                            Button(onClick = {
                                GlobalExceptionHandler.clearCrashInfo(this@MainActivity)
                                crashMsg = null
                            }) { Text("Dismiss") }
                        }
                    )
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavGraph(provider)
                }
            }
        }
    }
}
