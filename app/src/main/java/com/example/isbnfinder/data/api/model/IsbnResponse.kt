package com.example.isbnfinder.data.api.model

import com.google.gson.annotations.SerializedName

data class IsbnResponse(
    @SerializedName("title") val title: String?,
    @SerializedName("authors") val authors: List<AuthorRef>?,
    @SerializedName("publishers") val publishers: List<String>?,
    @SerializedName("publish_date") val publishDate: String?,
    @SerializedName("covers") val covers: List<Int>?,
    @SerializedName("number_of_pages") val numberOfPages: Int?
)

data class AuthorRef(
    @SerializedName("key") val key: String?
)