package com.example.isbnfinder.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.isbnfinder.data.repository.BookRepository
import com.example.isbnfinder.model.ScannedBook
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HomeViewModel(private val repository: BookRepository) : ViewModel() {

    companion object {
        const val MAX_BOOKS = 50
        private const val SCAN_COOLDOWN_MS = 2000L

        fun Factory(repository: BookRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { HomeViewModel(repository) }
        }
    }

    private val _scannedBooks = MutableStateFlow<List<ScannedBook>>(emptyList())
    val scannedBooks: StateFlow<List<ScannedBook>> = _scannedBooks.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _sessionSaved = MutableStateFlow(false)
    val sessionSaved: StateFlow<Boolean> = _sessionSaved.asStateFlow()

    private var lastScannedIsbn = ""
    private var lastScanTime = 0L
    private val pendingIsbns = mutableSetOf<String>()

    // Require the same ISBN to appear this many consecutive frames before accepting.
    // Filters out partial/corrupted reads that occur during camera rotation.
    private val REQUIRED_CONFIRMATIONS = 3
    private var candidateIsbn = ""
    private var candidateCount = 0

    fun onBarcodeDetected(rawValue: String) {
        val isbn = rawValue.trim()
        if (!isbn.all { it.isDigit() } || isbn.length !in listOf(10, 13)) return

        if (isbn == candidateIsbn) {
            candidateCount++
        } else {
            candidateIsbn = isbn
            candidateCount = 1
        }
        if (candidateCount < REQUIRED_CONFIRMATIONS) return

        val now = System.currentTimeMillis()
        if (isbn == lastScannedIsbn && (now - lastScanTime) < SCAN_COOLDOWN_MS) return
        if (_scannedBooks.value.any { it.isbn == isbn }) {
            showMessage("Already scanned: $isbn")
            return
        }
        if (_scannedBooks.value.size >= MAX_BOOKS) {
            showMessage("Maximum $MAX_BOOKS books reached")
            return
        }
        if (pendingIsbns.contains(isbn)) return

        candidateCount = 0
        lastScannedIsbn = isbn
        lastScanTime = now
        pendingIsbns.add(isbn)
        fetchBook(isbn)
    }

    private fun fetchBook(isbn: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val book = repository.fetchBookByIsbn(isbn)
                _scannedBooks.value = _scannedBooks.value + book
                showMessage("Added: ${book.title}")
            } catch (e: Exception) {
                showMessage("Failed to fetch: $isbn")
            } finally {
                pendingIsbns.remove(isbn)
                _isLoading.value = _scannedBooks.value.isEmpty() && pendingIsbns.isNotEmpty()
            }
        }
    }

    fun removeBook(isbn: String) {
        _scannedBooks.value = _scannedBooks.value.filter { it.isbn != isbn }
    }

    fun saveSession() {
        val books = _scannedBooks.value
        if (books.isEmpty()) return
        viewModelScope.launch {
            val name = "Session ${SimpleDateFormat("MMM dd HH:mm", Locale.getDefault()).format(Date())}"
            repository.saveSession(name, books)
            _scannedBooks.value = emptyList()
            _sessionSaved.value = true
            showMessage("Session saved with ${books.size} books")
        }
    }

    fun resetSessionSaved() {
        _sessionSaved.value = false
    }

    fun clearSession() {
        _scannedBooks.value = emptyList()
        pendingIsbns.clear()
    }

    private fun showMessage(msg: String) {
        _message.value = msg
    }

    fun clearMessage() {
        _message.value = null
    }
}
