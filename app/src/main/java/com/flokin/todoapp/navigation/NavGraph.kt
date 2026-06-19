package com.flokin.todoapp.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.flokin.todoapp.ui.LoginScreen
import com.flokin.todoapp.ui.RegisterScreen
import com.flokin.todoapp.ui.TodoListScreen
import com.flokin.todoapp.viewmodel.AuthViewModel

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val TODOS = "todos"
}

@Composable
fun AppNavigation(authViewModel: AuthViewModel = viewModel()) {
    val navController = rememberNavController()
    val startDestination = if (authViewModel.isLoggedIn()) Routes.TODOS else Routes.LOGIN

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Routes.LOGIN) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = { navController.navigate(Routes.TODOS) { popUpTo(Routes.LOGIN) { inclusive = true } } },
                onNavigateRegister = { navController.navigate(Routes.REGISTER) }
            )
        }
        composable(Routes.REGISTER) {
            RegisterScreen(
                viewModel = authViewModel,
                onSuccess = { navController.navigate(Routes.TODOS) { popUpTo(Routes.LOGIN) { inclusive = true } } },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.TODOS) {
            TodoListScreen(
                authViewModel = authViewModel,
                onLogout = { navController.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } } }
            )
        }
    }
}