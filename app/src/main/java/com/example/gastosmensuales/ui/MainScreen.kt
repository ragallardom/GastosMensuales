package com.example.gastosmensuales.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.launch

import androidx.compose.ui.platform.LocalSoftwareKeyboardController

import androidx.compose.ui.ExperimentalComposeUiApi

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun MainScreen(viewModel: ExpenseViewModel, navController: NavController) {
    var amount by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    val total by viewModel.currentMonthTotal.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current

    Scaffold(
        topBar = { TopAppBar(title = { Text("Control de Gastos") }) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(24.dp), // More padding
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Input Card
            ElevatedCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Nuevo Gasto", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 16.dp))
                    
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { amount = it },
                        label = { Text("Monto ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Descripción") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = {
                            keyboardController?.hide() // Hide keyboard
                            val amountDouble = amount.toDoubleOrNull()
                            if (amountDouble != null) {
                                val finalDescription = if (description.isBlank()) "Gasto" else description
                                viewModel.addExpense(amountDouble, finalDescription) { expense ->
                                    scope.launch {
                                        val result = snackbarHostState.showSnackbar(
                                            message = "Gasto agregado",
                                            actionLabel = "Deshacer",
                                            duration = SnackbarDuration.Short
                                        )
                                        if (result == SnackbarResult.ActionPerformed) {
                                            viewModel.deleteExpense(expense)
                                        }
                                    }
                                }
                                amount = ""
                                description = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Agregar Gasto")
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Total Card
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
               Column(
                   modifier = Modifier.padding(24.dp).fillMaxWidth(),
                   horizontalAlignment = Alignment.CenterHorizontally
               ) {
                   Text(
                       text = "Total del Mes",
                       style = MaterialTheme.typography.labelLarge,
                       color = MaterialTheme.colorScheme.onSecondaryContainer
                   )
                   Text(
                       text = "$${total.toInt()}",
                       style = MaterialTheme.typography.displayLarge,
                       color = MaterialTheme.colorScheme.onSecondaryContainer
                   )
               }
            }

            Spacer(modifier = Modifier.weight(1f))
            
            OutlinedButton(
                onClick = { navController.navigate("report") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Ver Reporte Mensual Completo")
            }
            
            Spacer(modifier = Modifier.height(48.dp)) // Lift button up
        }
    }
}
