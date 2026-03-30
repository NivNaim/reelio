package com.example.reelio.data.firebase

import android.net.Uri
import com.example.reelio.model.Review
import com.example.reelio.model.UserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import java.util.UUID

// ==================== AUTH ====================
object FirebaseAuthManager {

    private val auth = FirebaseAuth.getInstance()

    val currentUser: FirebaseUser? get() = auth.currentUser
    val isLoggedIn: Boolean get() = currentUser != null
    val currentUid: String get() = currentUser?.uid ?: ""

    suspend fun register(email: String, password: String): FirebaseUser {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        return result.user ?: throw Exception("Registration failed")
    }

    suspend fun login(email: String, password: String): FirebaseUser {
        val result = auth.signInWithEmailAndPassword(email, password).await()
        return result.user ?: throw Exception("Login failed")
    }

    fun logout() {
        auth.signOut()
    }
}

// ==================== FIRESTORE ====================
object FirestoreManager {

    private val db = FirebaseFirestore.getInstance()
    private val reviewsCollection = db.collection("reviews")
    private val usersCollection = db.collection("users")

    // --- Reviews ---
    suspend fun addReview(review: Review) {
        reviewsCollection.document(review.id).set(review.toMap()).await()
    }

    suspend fun updateReview(review: Review) {
        reviewsCollection.document(review.id).set(review.toMap()).await()
    }

    suspend fun deleteReview(reviewId: String) {
        reviewsCollection.document(reviewId).delete().await()
    }

    suspend fun getAllReviews(): List<Review> {
        val snapshot = reviewsCollection
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get().await()
        return snapshot.toObjects(Review::class.java)
    }

    suspend fun getUserReviews(userId: String): List<Review> {
        val snapshot = reviewsCollection
            .whereEqualTo("userId", userId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get().await()
        return snapshot.toObjects(Review::class.java)
    }

    // --- User Profiles ---
    suspend fun saveUserProfile(profile: UserProfile) {
        usersCollection.document(profile.uid).set(profile.toMap()).await()
    }

    suspend fun getUserProfile(uid: String): UserProfile? {
        val doc = usersCollection.document(uid).get().await()
        return if (doc.exists()) doc.toObject(UserProfile::class.java) else null
    }

    suspend fun updateUserProfile(uid: String, updates: Map<String, Any?>) {
        usersCollection.document(uid).update(updates).await()
    }
}

// ==================== STORAGE ====================
object StorageManager {

    private val storage = FirebaseStorage.getInstance()

    suspend fun uploadReviewImage(uri: Uri, reviewId: String): String {
        val ref = storage.reference.child("review_images/$reviewId.jpg")
        val metadata = com.google.firebase.storage.StorageMetadata.Builder()
            .setContentType("image/jpeg")
            .build()
        ref.putFile(uri, metadata).await()
        return ref.downloadUrl.await().toString()
    }

    suspend fun uploadProfileImage(uri: Uri, uid: String): String {
        val ref = storage.reference.child("profile_images/$uid.jpg")
        val metadata = com.google.firebase.storage.StorageMetadata.Builder()
            .setContentType("image/jpeg")
            .build()
        ref.putFile(uri, metadata).await()
        return ref.downloadUrl.await().toString()
    }

    suspend fun deleteReviewImage(reviewId: String) {
        try {
            storage.reference.child("review_images/$reviewId.jpg").delete().await()
        } catch (_: Exception) { /* Image might not exist */ }
    }

    fun generateReviewId(): String = UUID.randomUUID().toString()
}
