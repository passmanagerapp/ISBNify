package com.example.isbnfinder.model

data class ScannedBook(
    val isbn: String,
    val title: String,
    val author: String,
    val publisher: String,
    val publishDate: String,
    val coverUrl: String
)
