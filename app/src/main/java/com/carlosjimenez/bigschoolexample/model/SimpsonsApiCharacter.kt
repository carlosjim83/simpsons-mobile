package com.carlosjimenez.bigschoolexample.model

import com.google.gson.annotations.SerializedName

data class SimpsonsApiCharacter(
    @SerializedName("id")
    val id: String,
    @SerializedName("name")
    val name: String,
    @SerializedName("avatar")
    val avatar: String,
    @SerializedName("job")
    val job: String,
    @SerializedName("description")
    val description: String,
)

fun SimpsonsApiCharacter.toCharacter(): Character {
    // Extract a quote from description (first sentence) or use job
    val quote = description.split(". ").firstOrNull()?.take(100) ?: job
    
    // Determine category based on job
    val category = when {
        job.contains("Student", ignoreCase = true) -> "School"
        job.contains("Nuclear", ignoreCase = true) -> "Nuclear Safety"
        job.contains("Baby", ignoreCase = true) || 
        job.contains("Housewife", ignoreCase = true) -> "Family"
        else -> "Neighbors"
    }
    
    return Character(
        id = id,
        name = name,
        imageUrl = avatar,
        role = job,
        category = category,
        quote = quote,
        isFavorite = false,
    )
}
