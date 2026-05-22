package com.example.isbnfinder

import android.app.Application
import com.example.isbnfinder.data.api.ApiClient
import com.example.isbnfinder.data.db.AppDatabase
import com.example.isbnfinder.data.repository.BookRepository

class IsbnFinderApp : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy {
        BookRepository(
            scanSessionDao = database.scanSessionDao(),
            bookEntryDao = database.bookEntryDao(),
            api = ApiClient.api
        )
    }
}
