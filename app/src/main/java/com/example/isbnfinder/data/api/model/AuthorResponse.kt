package com.example.isbnfinder.data.api.model

import com.google.gson.annotations.SerializedName

data class AuthorResponse(
    @SerializedName("name") val name: String?,
    @SerializedName("personal_name") val personalName: String?
)
