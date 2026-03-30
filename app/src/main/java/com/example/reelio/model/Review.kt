package com.example.reelio.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reviews")
data class Review(
    @PrimaryKey
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val userPhotoUrl: String = "",
    val movieId: Int = 0,
    val movieName: String = "",
    val movieYear: String = "",
    val reviewText: String = "",
    val rating: Float = 0f,
    val imageUrl: String = "",
    val localImagePath: String = "",
    val timestamp: Long = System.currentTimeMillis()
) {
    // No-arg constructor for Firestore
    constructor() : this(id = "")

    fun toMap(): Map<String, Any?> = mapOf(
        "id" to id,
        "userId" to userId,
        "userName" to userName,
        "userPhotoUrl" to userPhotoUrl,
        "movieId" to movieId,
        "movieName" to movieName,
        "movieYear" to movieYear,
        "reviewText" to reviewText,
        "rating" to rating,
        "imageUrl" to imageUrl,
        "timestamp" to timestamp
    )
}
