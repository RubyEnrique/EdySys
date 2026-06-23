package com.example.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AccountSettingsDialog(
    role: String, // "STUDENT", "TEACHER", "ADMIN"
    currentName: String,
    currentUsername: String,
    onDismiss: () -> Unit,
    onAvatarClick: () -> Unit,
    onSubmitChange: (type: String, newValue: String) -> Unit
) {
    var editType by remember { mutableStateOf<String?>(null) } // "NAME", "USERNAME", "PASSWORD"
    var inputValue by remember { mutableStateOf("") }
    
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Account Settings", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(16.dp))
                
                if (editType == null) {
                    Button(onClick = onAvatarClick, modifier = Modifier.fillMaxWidth()) { Text("Change Avatar") }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { editType = "NAME"; inputValue = currentName }, modifier = Modifier.fillMaxWidth()) { Text(if (role == "STUDENT") "Request Name Change" else "Change Name") }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { editType = "USERNAME"; inputValue = currentUsername }, modifier = Modifier.fillMaxWidth()) { Text(if (role == "STUDENT") "Request Username Change" else "Change Username") }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { editType = "PASSWORD"; inputValue = "" }, modifier = Modifier.fillMaxWidth()) { Text(if (role == "TEACHER") "Request Password Change" else "Change Password") }
                    Spacer(modifier = Modifier.height(16.dp))
                    TextButton(onClick = onDismiss) { Text("Close") }
                } else {
                    Text(when (editType) {
                        "NAME" -> if (role == "STUDENT") "Request Name Change" else "Change Name"
                        "USERNAME" -> if (role == "STUDENT") "Request Username Change" else "Change Username"
                        "PASSWORD" -> if (role == "TEACHER") "Request Password Change" else "Change Password"
                        else -> "Edit"
                    }, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = inputValue, 
                        onValueChange = { inputValue = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        TextButton(onClick = { editType = null }) { Text("Cancel") }
                        Button(onClick = {
                            if (inputValue.isNotBlank()) {
                                onSubmitChange(editType!!, inputValue)
                                editType = null
                            }
                        }) { Text("Submit") }
                    }
                }
            }
        }
    }
}
