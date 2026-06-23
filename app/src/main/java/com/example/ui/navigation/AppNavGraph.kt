package com.example.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.di.AppViewModelProvider
import com.example.ui.admin.AdminDashboardScreen
import com.example.ui.auth.LoginScreen
import com.example.ui.auth.RegisterScreen
import com.example.ui.student.StudentDashboardScreen

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally

@Composable
fun AppNavGraph(viewModelProvider: AppViewModelProvider) {
    val navController = rememberNavController()

    NavHost(
        navController = navController, 
        startDestination = "login",
        enterTransition = { slideInHorizontally(initialOffsetX = { 1000 }, animationSpec = tween(300)) + fadeIn(animationSpec = tween(300)) },
        exitTransition = { slideOutHorizontally(targetOffsetX = { -1000 }, animationSpec = tween(300)) + fadeOut(animationSpec = tween(300)) },
        popEnterTransition = { slideInHorizontally(initialOffsetX = { -1000 }, animationSpec = tween(300)) + fadeIn(animationSpec = tween(300)) },
        popExitTransition = { slideOutHorizontally(targetOffsetX = { 1000 }, animationSpec = tween(300)) + fadeOut(animationSpec = tween(300)) }
    ) {
        composable("login") {
            LoginScreen(
                viewModel = viewModel(factory = viewModelProvider.Factory),
                onNavigateToRegister = { navController.navigate("register") },
                onLoginSuccess = { role ->
                    val dest = if (role == "STUDENT") "student_dash" else "admin_dash"
                    navController.navigate(dest) {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }
        composable("register") {
            RegisterScreen(
                viewModel = viewModel(factory = viewModelProvider.Factory),
                onNavigateBack = { navController.popBackStack() },
                onRegisterSuccess = {
                    navController.navigate("student_dash") {
                        popUpTo("register") { inclusive = true }
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }
        composable("admin_dash") {
            val adminViewModel: com.example.ui.admin.AdminViewModel = viewModel(factory = viewModelProvider.Factory)
            AdminDashboardScreen(
                viewModel = adminViewModel,
                onLogout = {
                    adminViewModel.logout()
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        composable("student_dash") {
            val studentViewModel: com.example.ui.student.StudentViewModel = viewModel(factory = viewModelProvider.Factory)
            StudentDashboardScreen(
                viewModel = studentViewModel,
                onLogout = {
                    studentViewModel.logout()
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onStartTest = { examId ->
                    navController.navigate("student_test/$examId")
                }
            )
        }
        composable("student_test/{examId}") { backStackEntry ->
            val examId = backStackEntry.arguments?.getString("examId")?.toIntOrNull() ?: 0
            com.example.ui.student.StudentTestScreen(
                examId = examId,
                viewModel = viewModel(factory = viewModelProvider.Factory),
                onNavigateBack = { navController.popBackStack() },
                onFinish = {
                    navController.popBackStack()
                }
            )
        }
    }
}
