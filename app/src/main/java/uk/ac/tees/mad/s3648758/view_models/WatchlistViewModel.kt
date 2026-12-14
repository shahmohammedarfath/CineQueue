package uk.ac.tees.mad.s3648758.view_models

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import uk.ac.tees.mad.s3648758.data.local.CineQueueDatabase
import uk.ac.tees.mad.s3648758.data.local.UserProfileEntity
import uk.ac.tees.mad.s3648758.data.local.WatchedEntity
import uk.ac.tees.mad.s3648758.data.local.WatchlistEntity
import uk.ac.tees.mad.s3648758.models.TitleDetails
import kotlin.collections.emptyList

@OptIn(ExperimentalCoroutinesApi::class)
class WatchlistViewModel(application: Application) : AndroidViewModel(application) {

    private val db = CineQueueDatabase.getInstance(application)
    private val userProfileDao = db.userProfileDao()
    private val watchlistDao = db.watchlistDao()
    private val watchedDao = db.watchedDao()

    private val auth = FirebaseAuth.getInstance()
    private val _currentUserId = MutableStateFlow(auth.currentUser?.uid)

    val watchlistFlow: StateFlow<List<WatchlistEntity>> = _currentUserId
        .flatMapLatest { uid ->
            if (uid.isNullOrBlank()) flowOf(emptyList())
            else watchlistDao.observeWatchlist(uid)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList())

    val watchedFlow: StateFlow<List<WatchedEntity>> = _currentUserId
        .flatMapLatest { uid ->
            if (uid.isNullOrBlank()) flowOf(emptyList())
            else watchedDao.observeWatched(uid)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )
    fun syncCurrentUser() {
        val user = auth.currentUser
        _currentUserId.value = user?.uid
        if(user != null) {
            val cleanName = user.email?.substringBefore("@") ?: "User"
            viewModelScope.launch {
                userProfileDao.upsertProfile(
                    UserProfileEntity(
                        userId = user.uid,
                        email = user.email,
                        displayName = cleanName
                    )
                )
            }
        }
    }

    fun observeIsInWatchlist(tmdbId: Int, mediaType: String): Flow<Boolean> {
        return _currentUserId.flatMapLatest { uid ->
            if (uid.isNullOrBlank()) flowOf(false)
            else watchlistDao.observeIsInWatchlist(uid, tmdbId, mediaType)
        }
    }

    fun observeIsWatched(tmdbId: Int, mediaType: String): Flow<Boolean> {
        return _currentUserId.flatMapLatest { uid ->
            if (uid.isNullOrBlank()) flowOf(false)
            else watchedDao.observeIsWatched(uid, tmdbId, mediaType)
        }
    }

    fun toggleWatchlist(details: TitleDetails, mediaType: String, currentlySaved: Boolean) {
        val uid = auth.currentUser?.uid ?: return
        val normalizedType = if (mediaType == "tv") "tv" else "movie"

        viewModelScope.launch {
            if (currentlySaved) {
                watchlistDao.removeFromWatchlist(uid, details.id, normalizedType)
            } else {
                watchlistDao.upsertWatchlistItems(
                    WatchlistEntity(
                        userId = uid,
                        tmdbId = details.id,
                        mediaType = normalizedType,
                        title = details.displayTitle,
                        posterPath = details.posterPath,
                        releaseYear = details.year,
                        voteAverage = details.voteAverage,
                        overview = details.overview
                    )
                )
            }
        }
    }

    fun toggleWatched(details: TitleDetails, mediaType: String, currentlyWatched: Boolean) {
        val uid = auth.currentUser?.uid ?: return
        val normalizedType = if (mediaType == "tv") "tv" else "movie"

        viewModelScope.launch {
            if (currentlyWatched) {
                watchedDao.removeFromWatched(uid, details.id, normalizedType)
            } else {
                watchedDao.upsertWatchedItem(
                    WatchedEntity(
                        userId = uid,
                        tmdbId = details.id,
                        mediaType = normalizedType,
                        title = details.displayTitle,
                        posterPath = details.posterPath,
                        releaseYear = details.year,
                        voteAverage = details.voteAverage
                    )
                )
                // Automatically remove from Watchlist once marked as Watched
                watchlistDao.removeFromWatchlist(uid, details.id, normalizedType)
            }
        }
    }

    fun removeFromWatchlist(item: WatchlistEntity) {
        viewModelScope.launch {
            watchlistDao.removeFromWatchlist(item.userId, item.tmdbId, item.mediaType)
        }
    }

    fun markWatchlistItemAsWatched(item: WatchlistEntity) {
        viewModelScope.launch {
            watchedDao.upsertWatchedItem(
                WatchedEntity(
                    userId = item.userId,
                    tmdbId = item.tmdbId,
                    mediaType = item.mediaType,
                    title = item.title,
                    posterPath = item.posterPath,
                    releaseYear = item.releaseYear,
                    voteAverage = item.voteAverage
                )
            )
            watchlistDao.removeFromWatchlist(item.userId, item.tmdbId, item.mediaType)
        }
    }

    fun removeFromWatched(item: WatchedEntity) {
        viewModelScope.launch {
            watchedDao.removeFromWatched(item.userId, item.tmdbId, item.mediaType)
        }
    }
}