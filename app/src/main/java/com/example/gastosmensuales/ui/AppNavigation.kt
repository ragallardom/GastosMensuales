package com.example.gastosmensuales.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.gastosmensuales.data.ExpenseDao

@Composable
fun AppNavigation(dao: ExpenseDao) {
    val navController = rememberNavController()
    val viewModel: ExpenseViewModel = viewModel(factory = ExpenseViewModelFactory(dao))

    NavHost(navController = navController, startDestination = "main") {
        composable("main") {
            MainScreen(viewModel, navController)
        }
        composable("report") {
            ReportScreen(viewModel, onBack = { navController.popBackStack() })
        }
    }
}
