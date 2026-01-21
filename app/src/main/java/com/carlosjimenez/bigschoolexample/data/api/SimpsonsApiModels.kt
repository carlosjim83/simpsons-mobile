package com.carlosjimenez.bigschoolexample.data.api

import com.google.gson.annotations.SerializedName

/**
 * DTO for paginated API response from thesimpsonsapi.com
 */
data class ApiPaginatedResponse<T>(
    @SerializedName("count")
    val count: Int,
    @SerializedName("next")
    val next: String?,
    @SerializedName("prev")
    val prev: String?,
    @SerializedName("pages")
    val pages: Int,
    @SerializedName("results")
    val results: List<T>,
)

/**
 * DTO for character from thesimpsonsapi.com API
 */
data class CharacterDto(
    @SerializedName("id")
    val id: Int,
    @SerializedName("name")
    val name: String,
    @SerializedName("age")
    val age: Int?,
    @SerializedName("birthdate")
    val birthdate: String?,
    @SerializedName("gender")
    val gender: String,
    @SerializedName("occupation")
    val occupation: String,
    @SerializedName("portrait_path")
    val portraitPath: String,
    @SerializedName("phrases")
    val phrases: List<String>,
    @SerializedName("status")
    val status: String,
)
