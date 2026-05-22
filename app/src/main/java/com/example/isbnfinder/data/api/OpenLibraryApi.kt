package com.example.isbnfinder.data.api

import com.example.isbnfinder.data.api.model.AuthorResponse
import com.example.isbnfinder.data.api.model.IsbnResponse
import retrofit2.http.GET
import retrofit2.http.Path

interface OpenLibraryApi {
    @GET("isbn/{isbn}.json")
    suspend fun getBookByIsbn(@Path("isbn") isbn: String): IsbnResponse

    @GET("authors/{id}.json")
    suspend fun getAuthor(@Path("id") id: String): AuthorResponse
}
