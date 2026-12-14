package uk.ac.tees.mad.s3648758.screens

import android.widget.Space
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil3.compose.AsyncImage
import uk.ac.tees.mad.s3648758.models.TmdbTitle
import uk.ac.tees.mad.s3648758.view_models.TitleDetailsViewModel
import uk.ac.tees.mad.s3648758.view_models.WatchlistViewModel
import java.util.Locale

@Composable
fun TitleDetailsScreen(
    navHostController: NavHostController,
    detailsViewModel: TitleDetailsViewModel,
    titleId: Int,
    mediaType: String?,
    fallbackTitle: TmdbTitle? = null,
    watchlistViewModel: WatchlistViewModel,
    modifier: Modifier = Modifier
) {
    val details by detailsViewModel.detailsFlow.collectAsState()
    val isLoading by detailsViewModel.isLoadingFlow.collectAsState()
    val errorMessage by detailsViewModel.errorMessageFlow.collectAsState()

    val normalizedMediaType = if (mediaType == "tv") "tv" else "movie"
    val isInWatchlist by watchlistViewModel
        .observeIsInWatchlist(titleId, normalizedMediaType)
        .collectAsState(initial = false)
    val isWatched by watchlistViewModel
        .observeIsWatched(titleId, normalizedMediaType)
        .collectAsState(initial = false)

    LaunchedEffect(titleId, mediaType) {
        detailsViewModel.loadDetails(
            fallbackTitle = fallbackTitle,
            id = titleId,
            mediaType = mediaType
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ){
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = { navHostController.popBackStack() }) {
                Text(text = "Back")
            }
            if(isLoading) {
                CircularProgressIndicator(modifier.width(24.dp).height(24.dp))
            }
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            val current = details
            if (current != null) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    AsyncImage(
                        model = current.posterUrl,
                        contentDescription = current.displayTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.width(120.dp).height(100.dp)
                    )

                    Column(modifier = Modifier.padding(start = 16.dp)) {
                        Text(
                            text = current.displayTitle,
                            style = MaterialTheme.typography.headlineSmall
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        val meta = listOfNotNull(
                            mediaType?.replaceFirstChar { it.uppercase() },
                            current.year.ifBlank { null },
                            current.runtime?.let { "${it} min" }
                        ).joinToString(" • ")

                        if (meta.isNotBlank()) {
                            Text(
                                text = meta,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        current.voteAverage?.let { rating ->
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "★ ${String.format(Locale.US, "%.1f", rating)}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        val genresText = current.genres?.joinToString(", ") { it.name }.orEmpty()
                        if (genresText.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = genresText,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    watchlistViewModel.toggleWatchlist(
                                        details = current,
                                        mediaType = normalizedMediaType,
                                        currentlySaved = isInWatchlist
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(text = if (isInWatchlist) "In Watchlist" else "+ Watchlist")
                            }

                            OutlinedButton(
                                onClick = {
                                    watchlistViewModel.toggleWatched(
                                        details = current,
                                        mediaType = normalizedMediaType,
                                        currentlyWatched = isWatched
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(text = if (isWatched) "Watched" else "Mark Watched")
                            }
                        }
                    }

//                    Spacer(modifier = Modifier.height(14.dp))

//                    Row(
//                        modifier = Modifier.fillMaxWidth(),
//                        horizontalArrangement = Arrangement.spacedBy(10.dp)
//                    ) {
//                        Button(
//                            onClick = {
//                                watchlistViewModel.toggleWatchlist(
//                                    details = current,
//                                    mediaType = normalizedMediaType,
//                                    currentlySaved = isInWatchlist
//                                )
//                            },
//                            modifier = Modifier.weight(1f)
//                        ) {
//                            Text(text = if (isInWatchlist) "In Watchlist" else "+ Watchlist")
//                        }
//
//                        OutlinedButton(
//                            onClick = {
//                                watchlistViewModel.toggleWatched(
//                                    details = current,
//                                    mediaType = normalizedMediaType,
//                                    currentlyWatched = isWatched
//                                )
//                            },
//                            modifier = Modifier.weight(1f)
//                        ) {
//                            Text(text = if (isWatched) "Watched" else "Mark Watched")
//                        }
//                    }
                }

                if (!current.tagline.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "\"${current.tagline}\"",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Overview",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = current.overview?.ifBlank { "No overview available." }
                        ?: "No overview available.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = errorMessage ?: "",
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        detailsViewModel.loadDetails(
                            fallbackTitle = fallbackTitle,
                            id = titleId,
                            mediaType = mediaType
                        )
                    }
                ) { Text(text = "Try again") }
            }
        }

        Text(
            text = "This product uses the TMDB API but is not endorsed and certified by TMDB.",
            style = MaterialTheme.typography.labelSmall
        )
    }
}