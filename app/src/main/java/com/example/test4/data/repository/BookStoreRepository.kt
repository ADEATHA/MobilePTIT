package com.example.test4.data.repository

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.test4.data.db.BookStoreDbHelper
import com.example.test4.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class BookStoreRepository(context: Context) {
    private val dbHelper = BookStoreDbHelper(context)

    // Books
    suspend fun getAllBooks(): List<Book> = withContext(Dispatchers.IO) {
        dbHelper.getAllBooks()
    }

    suspend fun searchBooks(query: String): List<Book> = withContext(Dispatchers.IO) {
        dbHelper.searchBooksByName(query)
    }

    suspend fun getBooksByCategory(category: String): List<Book> = withContext(Dispatchers.IO) {
        dbHelper.getBooksByCategory(category)
    }

    suspend fun insertBook(book: Book): Long = withContext(Dispatchers.IO) {
        dbHelper.insertBook(book = book)
    }

    // Customers
    suspend fun getAllCustomers(): List<Customer> = withContext(Dispatchers.IO) {
        dbHelper.getAllCustomers()
    }

    suspend fun insertCustomer(customer: Customer): Long = withContext(Dispatchers.IO) {
        dbHelper.insertCustomer(customer = customer)
    }

    // Orders
    suspend fun getAllOrders(): List<OrderItem> = withContext(Dispatchers.IO) {
        dbHelper.getAllOrders()
    }

    suspend fun getOrdersByCustomer(customerId: Int): List<OrderItem> = withContext(Dispatchers.IO) {
        dbHelper.getOrdersByCustomer(customerId)
    }

    suspend fun insertOrder(order: Order): Long = withContext(Dispatchers.IO) {
        dbHelper.insertOrder(order = order)
    }
}
