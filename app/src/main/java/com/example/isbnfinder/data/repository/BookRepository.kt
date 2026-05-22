package com.example.isbnfinder.data.repository

import android.util.Log
import com.example.isbnfinder.data.api.OpenLibraryApi
import com.example.isbnfinder.data.db.dao.BookEntryDao
import com.example.isbnfinder.data.db.dao.ScanSessionDao
import com.example.isbnfinder.data.db.entity.BookEntry
import com.example.isbnfinder.data.db.entity.ScanSession
import com.example.isbnfinder.model.ScannedBook
import kotlinx.coroutines.flow.Flow

class BookRepository(
    private val scanSessionDao: ScanSessionDao,
    private val bookEntryDao: BookEntryDao,
    private val api: OpenLibraryApi
) {
    val allSessions: Flow<List<ScanSession>> = scanSessionDao.getAllSessions()

    suspend fun fetchBookByIsbn(isbn: String): ScannedBook {
        return try {
            val response = api.getBookByIsbn(isbn)
            val authorName = response.authors?.firstOrNull()?.key?.let { key ->
                val id = key.removePrefix("/authors/")
                try { api.getAuthor(id).name ?: "Unknown Author" } catch (e: Exception) { "Unknown Author" }
            } ?: "Unknown Author"
            val coverUrl = response.covers?.firstOrNull()?.let {
                "https://covers.openlibrary.org/b/id/$it-M.jpg"
            } ?: ""
            ScannedBook(
                isbn = isbn,
                title = response.title ?: "Unknown Title",
                author = authorName,
                publisher = response.publishers?.firstOrNull() ?: "Unknown Publisher",
                publishDate = response.publishDate ?: "",
                coverUrl = coverUrl
            )
        } catch (e: Exception) {
            Log.e("BookRepository","exception $e")
            ScannedBook(isbn = isbn, title = "Unknown Title", author = "Unknown Author",
                publisher = "", publishDate = "", coverUrl = "")
        }
    }

    suspend fun saveSession(sessionName: String, books: List<ScannedBook>): Long {
        val session = ScanSession(sessionName = sessionName, bookCount = books.size)
        val sessionId = scanSessionDao.insert(session)
        val entries = books.map { book ->
            BookEntry(
                sessionId = sessionId,
                isbn = book.isbn,
                title = book.title,
                author = book.author,
                publisher = book.publisher,
                publishDate = book.publishDate,
                coverUrl = book.coverUrl
            )
        }
        bookEntryDao.insertAll(entries)
        return sessionId
    }

    fun getBooksForSession(sessionId: Long): Flow<List<BookEntry>> =
        bookEntryDao.getBooksForSession(sessionId)

    suspend fun getBooksForSessionOnce(sessionId: Long): List<BookEntry> =
        bookEntryDao.getBooksForSessionOnce(sessionId)

    suspend fun deleteSession(session: ScanSession) {
        bookEntryDao.deleteAllForSession(session.id)
        scanSessionDao.delete(session)
    }
}
