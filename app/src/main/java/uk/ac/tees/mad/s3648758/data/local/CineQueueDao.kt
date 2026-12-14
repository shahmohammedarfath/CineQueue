package uk.ac.tees.mad.s3648758.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {

    @Query("SELECT * FROM user_profiles WHERE userId = :userId LIMIT 1")
    fun observeProfile(userId: String): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profiles WHERE userId = :userId LIMIT 1")
    suspend fun getProfileOnce(userId: String): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)
}

@Dao
interface WatchlistDao {

    @Query("SELECT * FROM watchlist_items WHERE userId = :userId ORDER BY addedAt DESC")
    fun observeWatchlist(userId: String): Flow<List<WatchlistEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM watchlist_items WHERE userId = :userId AND tmdbId = :tmdbId AND mediaType = :mediaType)")
    fun observeIsInWatchlist(userId: String, tmdbId: Int, mediaType: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWatchlistItems(item: WatchlistEntity)

    @Query("DELETE FROM watchlist_items WHERE userId = :userId AND tmdbId = :tmdbId AND mediaType = :mediaType")
    suspend fun removeFromWatchlist(userId: String, tmdbId: Int, mediaType: String)

    @Query("DELETE FROM watchlist_items WHERE userId = :userId")
    suspend fun clearWatchlistForUser(userId: String)
}

@Dao
interface WatchedDao {

    @Query("SELECT * FROM watched_items WHERE userId = :userId ORDER BY watchedAt DESC")
    fun observeWatched(userId: String): Flow<List<WatchedEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM watched_items WHERE userId = :userId AND tmdbId = :tmdbId AND mediaType = :mediaType)")
    fun observeIsWatched(userId: String, tmdbId: Int, mediaType: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWatchedItem(item: WatchedEntity)

    @Query("DELETE FROM watched_items WHERE userId = :userId AND tmdbId = :tmdbId AND mediaType = :mediaType")
    suspend fun removeFromWatched(userId: String, tmdbId: Int, mediaType: String)
}