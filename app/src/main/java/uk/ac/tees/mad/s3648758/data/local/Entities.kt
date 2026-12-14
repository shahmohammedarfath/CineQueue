package uk.ac.tees.mad.s3648758.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey
    val userId: String,
    val email: String?,
    val displayName: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "watchlist_items",
    indices = [
        Index(value = ["userId", "tmdbId", "mediaType"], unique = true),
        Index(value = ["userId"])
    ]
)
data class WatchlistEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val userId: String,
    val tmdbId: Int,
    val mediaType: String,
    val title: String,
    val posterPath: String?,
    val releaseYear: String,
    val voteAverage: Double?,
    val overview: String?,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "watched_items",
    indices = [
        Index(value = ["userId", "tmdbId", "mediaType"], unique = true),
        Index(value = ["userId"])
    ]
)
data class WatchedEntity(
    @PrimaryKey
    val id: Long = 0L,
    val userId: String,
    val tmdbId: Int,
    val mediaType: String,
    val title: String,
    val posterPath: String?,
    val releaseYear: String,
    val voteAverage: Double?,
    val watchedAt: Long = System.currentTimeMillis()
)