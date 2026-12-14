package uk.ac.tees.mad.s3648758.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil3.compose.AsyncImage
import uk.ac.tees.mad.s3648758.view_models.UserViewModel
import uk.ac.tees.mad.s3648758.view_models.WatchlistViewModel
import java.util.Locale

@Composable
fun ProfileScreen(
    navHostController: NavHostController,
    userViewModel: UserViewModel,
    watchlistViewModel: WatchlistViewModel,
    modifier: Modifier = Modifier,

    ) {
    val watchlist by watchlistViewModel.watchlistFlow.collectAsState()
    val watched by watchlistViewModel.watchedFlow.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(userViewModel.username) {
        watchlistViewModel.syncCurrentUser()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Account header & Log out
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = userViewModel.username.ifBlank { "CineQueue User" },
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "${watchlist.size} in Watchlist • ${watched.size} Watched",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            OutlinedButton(
                onClick = {
                    userViewModel.signOut()
                    watchlistViewModel.syncCurrentUser()
                    navHostController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            ) {
                Text(text = "Log out")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Watchlist / Watched Tabs
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Watchlist (${watchlist.size})") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Watched (${watched.size})") }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (selectedTab == 0) {
                if (watchlist.isEmpty()) {
                    Text(
                        text = "Your watchlist is empty. Tap any movie or series and add it to your queue.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(
                            items = watchlist,
                            key = { "wl-${it.userId}-${it.tmdbId}-${it.mediaType}" }
                        ) { item ->
                            val posterUrl = item.posterPath?.let { "https://image.tmdb.org/t/p/w342$it" }
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        navHostController.navigate("details/${item.tmdbId}/${item.mediaType}")
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AsyncImage(
                                        model = posterUrl,
                                        contentDescription = item.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.width(64.dp).height(96.dp)
                                    )

                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(start = 12.dp)
                                    ) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = listOfNotNull(
                                                if (item.mediaType == "tv") "TV" else "Movie",
                                                item.releaseYear.ifBlank { null }
                                            ).joinToString(" • "),
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        item.voteAverage?.let { rating ->
                                            Text(
                                                text = "★ ${String.format(Locale.US, "%.1f", rating)}",
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                        Row {
                                            TextButton(
                                                onClick = { watchlistViewModel.markWatchlistItemAsWatched(item) }
                                            ) {
                                                Text("Watched")
                                            }
                                            TextButton(
                                                onClick = { watchlistViewModel.removeFromWatchlist(item) }
                                            ) {
                                                Text("Remove")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                if (watched.isEmpty()) {
                    Text(
                        text = "No watched titles logged yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(
                            items = watched,
                            key = { "wd-${it.userId}-${it.tmdbId}-${it.mediaType}" }
                        ) { item ->
                            val posterUrl = item.posterPath?.let { "https://image.tmdb.org/t/p/w342$it" }
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        navHostController.navigate("details/${item.tmdbId}/${item.mediaType}")
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AsyncImage(
                                        model = posterUrl,
                                        contentDescription = item.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.width(64.dp).height(96.dp)
                                    )

                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(start = 12.dp)
                                    ) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = listOfNotNull(
                                                if (item.mediaType == "tv") "TV" else "Movie",
                                                item.releaseYear.ifBlank { null }
                                            ).joinToString(" • "),
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        TextButton(
                                            onClick = { watchlistViewModel.removeFromWatched(item) }
                                        ) {
                                            Text("Remove")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}