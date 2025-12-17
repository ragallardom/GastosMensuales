package com.example.gastosmensuales.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(viewModel: ExpenseViewModel, onBack: () -> Unit) {
    val expenses by viewModel.reportExpenses.collectAsState()
    val total by viewModel.reportMonthTotal.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    
    val monthFormat = SimpleDateFormat("MMMM yyyy", Locale("es", "ES"))

    // State for Dialogs
    var expenseToEdit by remember { mutableStateOf<com.example.gastosmensuales.data.Expense?>(null) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var showSaveConfirmDialog by remember { mutableStateOf(false) }
    
    // Temporary state for editing within the dialog
    var editAmount by remember { mutableStateOf("") }
    var editDescription by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reporte Mensual") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            // Month Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.previousMonth() }) {
                    Icon(Icons.Filled.KeyboardArrowLeft, contentDescription = "Mes Anterior")
                }
                Text(
                    text = monthFormat.format(Date(selectedDate)).replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() },
                    style = MaterialTheme.typography.titleLarge
                )
                IconButton(onClick = { viewModel.nextMonth() }) {
                    Icon(Icons.Filled.KeyboardArrowRight, contentDescription = "Mes Siguiente")
                }
            }

            // Total summary logic
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Total del Mes", style = MaterialTheme.typography.labelLarge)
                    Text(
                        text = "$${total.toInt()}",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(expenses) { expense ->
                    ExpenseItem(expense = expense, onClick = {
                        expenseToEdit = expense
                        editAmount = expense.amount.toInt().toString() // Show as Int
                        editDescription = expense.description
                        showEditDialog = true
                    })
                }
                if (expenses.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            Text("No hay gastos registrados este mes.", style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        }
    }

    // Edit/Delete Dialog
    if (showEditDialog && expenseToEdit != null) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Editar Gasto") },
            text = {
                Column {
                    OutlinedTextField(
                        value = editAmount,
                        onValueChange = { editAmount = it },
                        label = { Text("Monto") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editDescription,
                        onValueChange = { editDescription = it },
                        label = { Text("Descripción") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showSaveConfirmDialog = true }) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { showDeleteConfirmDialog = true }, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                        Text("Eliminar")
                    }
                    TextButton(onClick = { showEditDialog = false }) {
                        Text("Cancelar")
                    }
                }
            }
        )
    }

    // Confirmation Dialog for Delete
    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = { Text("Confirmar Eliminación") },
            text = { Text("¿Estás seguro de que deseas eliminar este gasto?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        expenseToEdit?.let { viewModel.deleteExpense(it) }
                        showDeleteConfirmDialog = false
                        showEditDialog = false
                        expenseToEdit = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Confirmation Dialog for Create/Update (Save)
    if (showSaveConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showSaveConfirmDialog = false },
            title = { Text("Confirmar Cambios") },
            text = { Text("¿Estás seguro de que deseas guardar los cambios?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        val newAmount = editAmount.toDoubleOrNull()
                        if (newAmount != null && expenseToEdit != null) {
                            val updatedExpense = expenseToEdit!!.copy(
                                amount = newAmount,
                                description = editDescription.ifBlank { "Gasto" }
                            )
                            viewModel.updateExpense(updatedExpense)
                        }
                        showSaveConfirmDialog = false
                        showEditDialog = false
                        expenseToEdit = null
                    }
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveConfirmDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun ExpenseItem(expense: com.example.gastosmensuales.data.Expense, onClick: () -> Unit) {
    // Detailed Spanish Date Format: "Monday 16 of December - 23:30"
    val dateFormat = SimpleDateFormat("EEEE dd 'de' MMMM - HH:mm", Locale("es", "ES"))
    
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() } // Make clickable
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = expense.description,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = dateFormat.format(Date(expense.date)).replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "$${expense.amount.toInt()}",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
