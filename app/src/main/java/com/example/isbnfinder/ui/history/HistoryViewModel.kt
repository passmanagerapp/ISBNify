package com.example.isbnfinder.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.isbnfinder.data.db.entity.BookEntry
import com.example.isbnfinder.data.db.entity.ScanSession
import com.example.isbnfinder.data.repository.BookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HistoryViewModel(private val repository: BookRepository) : ViewModel() {

    companion object {
        fun Factory(repository: BookRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { HistoryViewModel(repository) }
        }
    }

    val sessions: StateFlow<List<ScanSession>> = repository.allSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _booksForExport = MutableStateFlow<List<BookEntry>>(emptyList())
    val booksForExport: StateFlow<List<BookEntry>> = _booksForExport.asStateFlow()

    private val _exportReady = MutableStateFlow(false)
    val exportReady: StateFlow<Boolean> = _exportReady.asStateFlow()

    fun loadBooksForExport(sessionId: Long) {
        viewModelScope.launch {
            _booksForExport.value = repository.getBooksForSessionOnce(sessionId)
            _exportReady.value = true
        }
    }

    fun resetExportReady() {
        _exportReady.value = false
        _booksForExport.value = emptyList()
    }

    fun deleteSession(session: ScanSession) {
        viewModelScope.launch {
            repository.deleteSession(session)
        }
    }
}
