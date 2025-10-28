package com.example.test4.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.test4.data.model.Book
import com.example.test4.data.repository.BookStoreRepository
import kotlinx.coroutines.launch

class BooksViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = BookStoreRepository(application)

    private val _books = MutableLiveData<List<Book>>()
    val books: LiveData<List<Book>> = _books

    init {
        loadAllBooks()
    }

    fun loadAllBooks() {
        viewModelScope.launch {
            val bookList = repository.getAllBooks()
            _books.postValue(bookList)
        }
    }

    fun searchBooks(query: String) {
        viewModelScope.launch {
            val bookList = repository.searchBooks(query)
            _books.postValue(bookList)
        }
    }

    fun filterByCategory(categories: List<String>) {
        viewModelScope.launch {
            val allBooks = repository.getAllBooks()
            val filtered = if (categories.isEmpty()) {
                allBooks
            } else {
                allBooks.filter { it.theLoai in categories }
            }
            _books.postValue(filtered)
        }
    }

    fun insertBook(book: Book) {
        viewModelScope.launch {
            repository.insertBook(book)
            loadAllBooks()
        }
    }
}
