package com.example.test4.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.test4.data.model.*
import com.example.test4.data.repository.BookStoreRepository
import kotlinx.coroutines.launch

class OrdersViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = BookStoreRepository(application)

    private val _orders = MutableLiveData<List<OrderItem>>()
    val orders: LiveData<List<OrderItem>> = _orders

    private val _customers = MutableLiveData<List<Customer>>()
    val customers: LiveData<List<Customer>> = _customers

    private val _books = MutableLiveData<List<Book>>()
    val books: LiveData<List<Book>> = _books

    init {
        loadAllOrders()
        loadCustomers()
        loadBooks()
    }

    fun loadAllOrders() {
        viewModelScope.launch {
            val orderList = repository.getAllOrders()
            _orders.postValue(orderList)
        }
    }

    fun loadOrdersByCustomer(customerId: Int) {
        viewModelScope.launch {
            val orderList = repository.getOrdersByCustomer(customerId)
            _orders.postValue(orderList)
        }
    }

    private fun loadCustomers() {
        viewModelScope.launch {
            val customerList = repository.getAllCustomers()
            _customers.postValue(customerList)
        }
    }

    private fun loadBooks() {
        viewModelScope.launch {
            val bookList = repository.getAllBooks()
            _books.postValue(bookList)
        }
    }

    fun insertOrder(sachId: Int, khachHangId: Int, ngayDatHang: String, soLuong: Int, donGia: Double) {
        viewModelScope.launch {
            val thanhTien = soLuong * donGia
            val order = Order(
                sachId = sachId,
                khachHangId = khachHangId,
                ngayDatHang = ngayDatHang,
                soLuong = soLuong,
                thanhTien = thanhTien
            )
            repository.insertOrder(order)
            loadAllOrders()
        }
    }
}
