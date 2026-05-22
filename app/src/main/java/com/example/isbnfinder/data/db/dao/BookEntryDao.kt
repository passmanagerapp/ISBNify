package com.example.isbnfinder.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.isbnfinder.data.db.entity.BookEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface BookEntryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(books: List<BookEntry>)

    @Query("SELECT * FROM book_entries WHERE sessionId = :sessionId")
    fun getBooksForSession(sessionId: Long): Flow<List<BookEntry>>

    @Query("SELECT * FROM book_entries WHERE sessionId = :sessionId")
    suspend fun getBooksForSessionOnce(sessionId: Long): List<BookEntry>

    @Query("DELETE FROM book_entries WHERE sessionId = :sessionId")
    suspend fun deleteAllForSession(sessionId: Long)
}
