package com.example.reelio.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

// TMDB API response models
data class TmdbSearchResponse(
    val results: List<TmdbMovie>,
    val page: Int,
    @SerializedName("total_results") val totalResults: Int
)

data class TmdbMovie(
    val id: Int,
    val title: String,
    val overview: String,
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("backdrop_path") val backdropPath: String?,
    @SerializedName("release_date") val releaseDate: String?,
    @SerializedName("vote_average") val voteAverage: Double,
    @SerializedName("genre_ids") val genreIds: List<Int>?
) {
    val fullPosterUrl: String
        get() = posterPath?.let { "https://image.tmdb.org/t/p/w500$it" } ?: ""

    val fullBackdropUrl: String
        get() = backdropPath?.let { "https://image.tmdb.org/t/p/w780$it" } ?: ""

    val year: String
        get() = releaseDate?.take(4) ?: ""
}

data class TmdbMovieDetail(
    val id: Int,
    val title: String,
    val overview: String,
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("backdrop_path") val backdropPath: String?,
    @SerializedName("release_date") val releaseDate: String?,
    @SerializedName("vote_average") val voteAverage: Double,
    val runtime: Int?,
    val genres: List<TmdbGenre>?
) {
    val fullPosterUrl: String
        get() = posterPath?.let { "https://image.tmdb.org/t/p/w500$it" } ?: ""
    val fullBackdropUrl: String
        get() = backdropPath?.let { "https://image.tmdb.org/t/p/w780$it" } ?: ""
    val year: String
        get() = releaseDate?.take(4) ?: ""
    val runtimeFormatted: String
        get() = runtime?.let { "${it / 60}h ${it % 60}m" } ?: ""
}

data class TmdbGenre(
    val id: Int,
    val name: String
)

// Room cache entity
@Entity(tableName = "movie_cache")
data class CachedMovie(
    @PrimaryKey val id: Int,
    val title: String,
    val overview: String,
    val posterUrl: String,
    val backdropUrl: String,
    val year: String,
    val voteAverage: Double,
    val cachedAt: Long = System.currentTimeMillis()
)
