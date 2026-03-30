package com.example.reelio.data.repository

import android.net.Uri
import com.example.reelio.ReelioApp
import com.example.reelio.data.firebase.FirebaseAuthManager
import com.example.reelio.data.firebase.FirestoreManager
import com.example.reelio.data.firebase.StorageManager
import com.example.reelio.data.remote.RetrofitClient
import com.example.reelio.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

// ==================== REVIEW REPOSITORY ====================
class ReviewRepository {

    private val reviewDao = ReelioApp.instance.database.reviewDao()

    // Get all reviews from local cache as Flow
    fun getAllReviewsFlow(): Flow<List<Review>> = reviewDao.getAllReviews()

    // Get current user's reviews from local cache as Flow
    fun getMyReviewsFlow(): Flow<List<Review>> =
        reviewDao.getReviewsByUser(FirebaseAuthManager.currentUid)

    // Refresh reviews from Firestore and update cache
    suspend fun refreshAllReviews() = withContext(Dispatchers.IO) {
        val remoteReviews = FirestoreManager.getAllReviews()
        // Upsert without clearing first — avoids the list flashing empty
        reviewDao.insertReviews(remoteReviews)
        val remoteIds = remoteReviews.map { it.id }.toSet()
        reviewDao.getAllReviewsOnce().filter { it.id !in remoteIds }
            .forEach { reviewDao.deleteReviewById(it.id) }
    }

    // Create a new review
    suspend fun createReview(
        movieId: Int,
        movieName: String,
        movieYear: String,
        reviewText: String,
        rating: Float,
        imageUri: Uri?
    ): Review = withContext(Dispatchers.IO) {
        val id = StorageManager.generateReviewId()
        val user = FirebaseAuthManager.currentUser!!
        val profile = FirestoreManager.getUserProfile(user.uid)

        var imageUrl = ""
        if (imageUri != null) {
            imageUrl = StorageManager.uploadReviewImage(imageUri, id)
        }

        val review = Review(
            id = id,
            userId = user.uid,
            userName = profile?.displayName ?: user.displayName ?: "Anonymous",
            userPhotoUrl = profile?.photoUrl ?: "",
            movieId = movieId,
            movieName = movieName,
            movieYear = movieYear,
            reviewText = reviewText,
            rating = rating,
            imageUrl = imageUrl,
            timestamp = System.currentTimeMillis()
        )

        FirestoreManager.addReview(review)
        reviewDao.insertReview(review)
        review
    }

    // Update an existing review
    suspend fun updateReview(
        existingReview: Review,
        reviewText: String,
        rating: Float,
        newImageUri: Uri?
    ): Review = withContext(Dispatchers.IO) {
        var imageUrl = existingReview.imageUrl
        if (newImageUri != null) {
            imageUrl = StorageManager.uploadReviewImage(newImageUri, existingReview.id)
        }

        val updated = existingReview.copy(
            reviewText = reviewText,
            rating = rating,
            imageUrl = imageUrl,
            timestamp = System.currentTimeMillis()
        )

        FirestoreManager.updateReview(updated)
        reviewDao.insertReview(updated)
        updated
    }

    // Delete a review
    suspend fun deleteReview(review: Review) = withContext(Dispatchers.IO) {
        FirestoreManager.deleteReview(review.id)
        StorageManager.deleteReviewImage(review.id)
        reviewDao.deleteReviewById(review.id)
    }

    // Get single review
    suspend fun getReviewById(reviewId: String): Review? = withContext(Dispatchers.IO) {
        reviewDao.getReviewById(reviewId)
    }
}

// ==================== MOVIE REPOSITORY ====================
class MovieRepository {

    private val tmdbApi = RetrofitClient.tmdbApi
    private val movieCacheDao = ReelioApp.instance.database.movieCacheDao()

    suspend fun searchMovies(query: String): List<TmdbMovie> = withContext(Dispatchers.IO) {
        val response = tmdbApi.searchMovies(query = query)
        // Cache results
        val cached = response.results.map {
            CachedMovie(
                id = it.id, title = it.title, overview = it.overview,
                posterUrl = it.fullPosterUrl, backdropUrl = it.fullBackdropUrl,
                year = it.year, voteAverage = it.voteAverage
            )
        }
        movieCacheDao.insertMovies(cached)
        response.results
    }

    suspend fun getMovieDetails(movieId: Int): TmdbMovieDetail = withContext(Dispatchers.IO) {
        tmdbApi.getMovieDetails(movieId = movieId)
    }

    suspend fun getPopularMovies(): List<TmdbMovie> = withContext(Dispatchers.IO) {
        val response = tmdbApi.getPopularMovies()
        response.results
    }

    suspend fun getCachedMovie(movieId: Int): CachedMovie? = withContext(Dispatchers.IO) {
        movieCacheDao.getMovie(movieId)
    }
}

// ==================== USER REPOSITORY ====================
class UserRepository {

    private val profileDao = ReelioApp.instance.database.userProfileDao()

    suspend fun register(name: String, email: String, password: String, photoUri: Uri?): UserProfile {
        val user = FirebaseAuthManager.register(email, password)
        var photoUrl = ""
        if (photoUri != null) {
            photoUrl = StorageManager.uploadProfileImage(photoUri, user.uid)
        }
        val profile = UserProfile(
            uid = user.uid,
            displayName = name,
            email = email,
            photoUrl = photoUrl
        )
        FirestoreManager.saveUserProfile(profile)
        profileDao.insertProfile(profile)
        return profile
    }

    suspend fun login(email: String, password: String): UserProfile {
        val user = FirebaseAuthManager.login(email, password)
        val profile = FirestoreManager.getUserProfile(user.uid)
            ?: UserProfile(uid = user.uid, email = email, displayName = user.displayName ?: "")
        profileDao.insertProfile(profile)
        return profile
    }

    fun logout() {
        FirebaseAuthManager.logout()
    }

    fun isLoggedIn(): Boolean = FirebaseAuthManager.isLoggedIn

    suspend fun getCurrentProfile(): UserProfile? {
        val uid = FirebaseAuthManager.currentUid
        if (uid.isEmpty()) return null
        // Try cache first
        var profile = profileDao.getProfile(uid)
        if (profile == null) {
            profile = FirestoreManager.getUserProfile(uid)
            profile?.let { profileDao.insertProfile(it) }
        }
        return profile
    }

    fun getCurrentProfileFlow(): Flow<UserProfile?> =
        profileDao.getProfileFlow(FirebaseAuthManager.currentUid)

    suspend fun updateProfile(name: String, photoUri: Uri?): UserProfile {
        val uid = FirebaseAuthManager.currentUid
        val updates = mutableMapOf<String, Any?>("displayName" to name)

        if (photoUri != null) {
            val photoUrl = StorageManager.uploadProfileImage(photoUri, uid)
            updates["photoUrl"] = photoUrl
        }

        FirestoreManager.updateUserProfile(uid, updates)
        val updated = FirestoreManager.getUserProfile(uid)!!
        profileDao.insertProfile(updated)
        return updated
    }
}
