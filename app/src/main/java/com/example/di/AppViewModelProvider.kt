package com.example.di

import android.app.Application
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AppDatabase
import com.example.data.AppRepository
import com.example.ui.admin.AdminViewModel
import com.example.ui.auth.AuthViewModel
import com.example.ui.student.StudentViewModel

class AppViewModelProvider(private val repository: AppRepository) {

    val Factory = viewModelFactory {
        initializer {
            AuthViewModel(repository)
        }
        initializer {
            AdminViewModel(repository)
        }
        initializer {
            StudentViewModel(repository)
        }
    }
}
