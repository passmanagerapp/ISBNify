package com.example.isbnfinder.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.isbnfinder.data.db.dao.BookEntryDao
import com.example.isbnfinder.data.db.dao.ScanSessionDao
import com.example.isbnfinder.data.db.entity.BookEntry
import com.example.isbnfinder.data.db.entity.ScanSession

@Database(
    entities = [ScanSession::class, BookEntry::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun scanSessionDao(): ScanSessionDao
    abstract fun bookEntryDao(): BookEntryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "isbn_finder_database"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
