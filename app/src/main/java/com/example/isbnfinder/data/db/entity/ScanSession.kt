package com.example.isbnfinder.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_sessions")
data class ScanSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionName: String,
    val savedAt: Long = System.currentTimeMillis(),
    val bookCount: Int = 0
)
