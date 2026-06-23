package com.example.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppRepository
import com.example.data.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: AppRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState
    
    private val _versionWarning = MutableStateFlow<String?>(null)
    val versionWarning: StateFlow<String?> = _versionWarning

    init {
        viewModelScope.launch {
            repository.initSuperAdmin()
        }
    }
    
    private suspend fun checkVersionAndWarmupDb() {
        try {
            val url = com.example.BuildConfig.NEXT_PUBLIC_SUPABASE_URL.trim()
            val key = com.example.BuildConfig.NEXT_PUBLIC_SUPABASE_ANON_KEY.trim()
            if (url.isEmpty() || key.isEmpty() || url == "YOUR_SUPABASE_URL") return
            
            var validUrl = url
            if (!validUrl.startsWith("http://") && !validUrl.startsWith("https://")) {
                validUrl = "https://$validUrl"
            }
            if (!validUrl.endsWith("/")) validUrl = "$validUrl/"
            
            val moshi = com.squareup.moshi.Moshi.Builder()
                .add(com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory())
                .build()
                
            val retrofit = retrofit2.Retrofit.Builder()
                .baseUrl(validUrl)
                .addConverterFactory(retrofit2.converter.moshi.MoshiConverterFactory.create(moshi))
                .build()
            
            val api = retrofit.create(com.example.data.remote.SupabaseApi::class.java)
            val auth = "Bearer $key"
            val config = api.getAppConfig(key, auth)
            val minVer = config.find { it.name == "min_version" }?.value?.toIntOrNull() ?: 1
            val CURRENT_CLIENT_VERSION = 1
            if (CURRENT_CLIENT_VERSION < minVer) {
                _versionWarning.value = "App version is outdated. Please update to version $minVer or higher to access new features securely."
            }
        } catch (e: Exception) {
            android.util.Log.e("AuthViewModel", "Handshake / Version Check Failed", e)
        }
    }

    fun checkRememberedSession(onSuccess: (String) -> Unit) {
        viewModelScope.launch {
            checkVersionAndWarmupDb()
            if (_versionWarning.value != null) return@launch
            
            val username = repository.getRememberedUser()
            if (username != null) {
                if (username == "SupahAdmin" && repository.context.getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE).getBoolean("super_admin_configured", false)) {
                    repository.dao.deleteSupahAdmin()
                    repository.clearRememberedUser()
                    return@launch
                }
                
                val user = repository.getUserByUsername(username)
                if (user != null) {
                    repository.currentUser = user
                    _uiState.value = _uiState.value.copy(currentUser = user)
                    onSuccess(user.role)
                }
            }
        }
    }

    fun login(username: String, passkey: String, rememberMe: Boolean, onSuccess: (String) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            if (username == "SupahAdmin" && repository.context.getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE).getBoolean("super_admin_configured", false)) {
                repository.dao.deleteSupahAdmin()
                onError("Invalid credentials")
                return@launch
            }
            
            val user = repository.getUserByUsername(username)
            val hashedPasskey = com.example.utils.SecurityUtils.hashPassword(passkey)
            if (user != null && user.passkey == hashedPasskey) {
                repository.currentUser = user
                _uiState.value = _uiState.value.copy(currentUser = user)
                if (rememberMe && username != "SupahAdmin") {
                    repository.saveRememberedUser(username)
                }
                onSuccess(user.role)
            } else {
                onError("Invalid credentials")
            }
        }
    }

    fun registerStudent(name: String, username: String, passkey: String, gradeLevel: Int, photoBase64: String?, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val existing = repository.getUserByUsername(username)
            if (existing != null) {
                onError("Username already exists")
                return@launch
            }
            val hashedPasskey = com.example.utils.SecurityUtils.hashPassword(passkey)
            val newUser = User(
                name = name,
                username = username,
                passkey = hashedPasskey,
                gradeLevel = gradeLevel,
                photoBase64 = photoBase64,
                role = "STUDENT"
            )
            repository.insertUser(newUser)
            
            repository.insertAdminLog(com.example.data.AdminLog(
                adminUsername = "SYSTEM",
                action = "REGISTER",
                target = "STUDENT:$username",
                reason = "Student self-registered"
            ))
            
            val savedUser = repository.getUserByUsername(username)
            repository.currentUser = savedUser
            _uiState.value = _uiState.value.copy(currentUser = savedUser)
            onSuccess()
        }
    }
}

data class AuthUiState(
    val currentUser: User? = null
)
