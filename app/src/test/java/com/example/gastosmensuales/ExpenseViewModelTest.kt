package com.example.gastosmensuales

import com.example.gastosmensuales.data.Expense
import com.example.gastosmensuales.data.ExpenseDao
import com.example.gastosmensuales.ui.ExpenseViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*

@OptIn(ExperimentalCoroutinesApi::class)
class ExpenseViewModelTest {

    private lateinit var viewModel: ExpenseViewModel
    private lateinit var fakeDao: FakeExpenseDao
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        fakeDao = FakeExpenseDao()
        viewModel = ExpenseViewModel(fakeDao)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `addExpense adds expense to dao`() = runTest {
        viewModel.addExpense(1000.0, "Test Expense") {}
        testDispatcher.scheduler.advanceUntilIdle()
        
        val expenses = fakeDao.getAllExpensesList()
        assertEquals(1, expenses.size)
        assertEquals(1000.0, expenses[0].amount, 0.01)
    }

    @Test
    fun `deleteExpense removes expense from dao`() = runTest {
        val expense = Expense(id = 1, amount = 500.0, description = "To Delete", date = System.currentTimeMillis())
        fakeDao.insertExpense(expense)
        viewModel.deleteExpense(expense)
        testDispatcher.scheduler.advanceUntilIdle()

        val expenses = fakeDao.getAllExpensesList()
        assertEquals(0, expenses.size)
    }
}

class FakeExpenseDao : ExpenseDao {
    private val expenses = mutableListOf<Expense>()

    override suspend fun insertExpense(expense: Expense): Long {
        expenses.add(expense)
        return expense.id.toLong()
    }

    override suspend fun updateExpense(expense: Expense) {
        val index = expenses.indexOfFirst { it.id == expense.id }
        if (index != -1) {
            expenses[index] = expense
        }
    }

    override suspend fun deleteExpense(expense: Expense) {
        expenses.removeIf { it.id == expense.id }
    }

    override fun getAllExpenses(): Flow<List<Expense>> {
        return flowOf(expenses)
    }

    override fun getExpensesByDateRange(startDate: Long, endDate: Long): Flow<List<Expense>> {
        return flowOf(expenses.filter { it.date in startDate..endDate })
    }

    override fun getMonthlyTotal(startDate: Long, endDate: Long): Flow<Double?> {
        val total = expenses.filter { it.date in startDate..endDate }.sumOf { it.amount }
        return flowOf(total)
    }
    
    // Helper for testing
    fun getAllExpensesList(): List<Expense> = expenses
}
