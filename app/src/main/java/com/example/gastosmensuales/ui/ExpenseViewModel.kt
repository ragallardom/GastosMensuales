package com.example.gastosmensuales.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.gastosmensuales.data.Expense
import com.example.gastosmensuales.data.ExpenseDao
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

class ExpenseViewModel(private val dao: ExpenseDao) : ViewModel() {

    private val _selectedDate = MutableStateFlow(System.currentTimeMillis())

    private fun getMonthRange(dateInMillis: Long): Pair<Long, Long> {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = dateInMillis
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val start = calendar.timeInMillis

        calendar.add(Calendar.MONTH, 1)
        calendar.add(Calendar.MILLISECOND, -1)
        val end = calendar.timeInMillis
        return Pair(start, end)
    }

    // Main Screen always shows current month total
    val currentMonthTotal: StateFlow<Double> = dao.getMonthlyTotal(
        getMonthRange(System.currentTimeMillis()).first,
        getMonthRange(System.currentTimeMillis()).second
    )
        .map { it ?: 0.0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Report Screen depends on selected date
    @OptIn(ExperimentalCoroutinesApi::class)
    val reportExpenses: StateFlow<List<Expense>> = _selectedDate.flatMapLatest { date ->
        val range = getMonthRange(date)
        dao.getExpensesByDateRange(range.first, range.second)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val reportMonthTotal: StateFlow<Double> = _selectedDate.flatMapLatest { date ->
        val range = getMonthRange(date)
        dao.getMonthlyTotal(range.first, range.second)
    }.map { it ?: 0.0 }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)
    
    val selectedDate: StateFlow<Long> = _selectedDate.asStateFlow()

    fun addExpense(amount: Double, description: String, onSuccess: (Expense) -> Unit) {
        viewModelScope.launch {
            val expense = Expense(amount = amount, description = description, date = System.currentTimeMillis())
            val id = dao.insertExpense(expense)
            // Create a copy with the correct ID so it can be deleted properly if undone
            val expenseWithId = expense.copy(id = id.toInt())
            onSuccess(expenseWithId)
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            dao.deleteExpense(expense)
        }
    }

    fun updateExpense(expense: Expense) {
        viewModelScope.launch {
            dao.updateExpense(expense)
        }
    }

    fun nextMonth() {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = _selectedDate.value
        calendar.add(Calendar.MONTH, 1)
        _selectedDate.value = calendar.timeInMillis
    }

    fun previousMonth() {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = _selectedDate.value
        calendar.add(Calendar.MONTH, -1)
        _selectedDate.value = calendar.timeInMillis
    }
}

class ExpenseViewModelFactory(private val dao: ExpenseDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ExpenseViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ExpenseViewModel(dao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
