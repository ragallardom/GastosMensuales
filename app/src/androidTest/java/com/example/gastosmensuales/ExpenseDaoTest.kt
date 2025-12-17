package com.example.gastosmensuales

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.gastosmensuales.data.AppDatabase
import com.example.gastosmensuales.data.Expense
import com.example.gastosmensuales.data.ExpenseDao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class ExpenseDaoTest {
    private lateinit var expenseDao: ExpenseDao
    private lateinit var db: AppDatabase

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(
            context, AppDatabase::class.java
        ).build()
        expenseDao = db.expenseDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        db.close()
    }

    @Test
    @Throws(Exception::class)
    fun insertAndGetExpense() = runBlocking {
        val expense = Expense(amount = 100.0, description = "Test", date = System.currentTimeMillis())
        expenseDao.insertExpense(expense)
        val allExpenses = expenseDao.getAllExpenses().first()
        assertEquals(allExpenses[0].amount, 100.0, 0.0)
    }

    @Test
    @Throws(Exception::class)
    fun deleteExpense() = runBlocking {
        val expense = Expense(amount = 200.0, description = "Delete Me", date = System.currentTimeMillis())
        expenseDao.insertExpense(expense)
        expenseDao.deleteExpense(expense)
        val allExpenses = expenseDao.getAllExpenses().first()
        assertTrue(allExpenses.isEmpty())
    }
}
