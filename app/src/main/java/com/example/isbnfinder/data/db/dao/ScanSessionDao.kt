package com.example.isbnfinder.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.isbnfinder.data.db.entity.ScanSession
import kotlinx.coroutines.flow.Flow

@Dao
interface ScanSessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: ScanSession): Long

    @Query("SELECT * FROM scan_sessions ORDER BY savedAt DESC")
    fun getAllSessions(): Flow<List<ScanSession>>

    @Delete
    suspend fun delete(session: ScanSession)

    @Query("DELETE FROM scan_sessions WHERE id = :sessionId")
    suspend fun deleteById(sessionId: Long)
}
