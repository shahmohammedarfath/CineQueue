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
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil3.compose.AsyncImage
import uk.ac.tees.mad.s3648758.models.TmdbTitle
import uk.ac.tees.mad.s3648758.ui.theme.CineQueueTheme
import uk.ac.tees.mad.s3648758.view_models.MovieViewModel
import java.util.Locale

@Composable
fun MoviesScreen(
    navHostController: NavHostController,
    movieViewModel: MovieViewModel,
    modifier: Modifier = Modifier
) {
    val movies by movieViewModel.moviesFlow.collectAsState()
    val isLoading by movieViewModel.isMovieLoadingFlow.collectAsState()
    val errorMessage by movieViewModel.moviesErrorFlow.collectAsState()

//    MoviesContent(
//        movies = movies,
//        isLoading = isLoading,
//        errorMessage = errorMessage,
//        onRetryClick = { movieViewModel.fetchMovies(forceRefresh = true)},
//        onMovieClick = { movie ->
//            navHostController.navigate("details/${movie.id}/movie")
//        },
//        modifier = modifier
//    )

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Popular Movies",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(8.dp))

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when{
                isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                errorMessage != null -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = errorMessage ?: "",
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                movieViewModel.fetchMovies(forceRefresh = true)
                            }
                        ) {
                            Text(
                                text = "Try again"
                            )
                        }
                    }
                }

                else -> {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(
                            items = movies,
                            key = { movie -> "movie-${movie.id}" }
                        ) { movie ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        navHostController.navigate("details/${movie.id}/movie")
                                    }
                            ) {
                                AsyncImage(
                                    model = movie.posterUrl,
                                    contentDescription = movie.displayTitle,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.width(80.dp).height(120.dp)
                                )

                                Column(modifier = Modifier.padding(start = 12.dp)) {
                                    Text(
                                        text = movie.displayTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = listOfNotNull(
                                            "Movie",
                                            movie.year.ifBlank {null}
                                        ).joinToString(" . "),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    movie.voteAverage?.let {
                                        Text(
                                            text = "★ ${"%.1f".format(it)}",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Text(
            text = "This product uses the TMDB API but is not endorsed or certified by TMDB.",
            style = MaterialTheme.typography.labelSmall
        )
    }
}

@Composable
fun MoviesContent(
    movies: List<TmdbTitle>,
    isLoading: Boolean,
    errorMessage: String?,
    onRetryClick: () -> Unit,
    onMovieClick: (TmdbTitle) -> Unit,
    modifier: Modifier = Modifier
) {
//    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
//        Text(
//            text = "Popular Movies",
//            style = MaterialTheme.typography.headlineSmall
//        )
//
//        Spacer(modifier = Modifier.height(8.dp))
//
//        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
//            when{
//                isLoading -> {
//                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
//                }
//
//                errorMessage != null -> {
//                    Column(
//                        modifier = Modifier.align(Alignment.Center),
//                        horizontalAlignment = Alignment.CenterHorizontally
//                    ) {
//                        Text(
//                            text = errorMessage,
//                            color = MaterialTheme.colorScheme.error
//                        )
//                        Spacer(modifier = Modifier.height(8.dp))
//                        Button(onClick =  onRetryClick) {
//                            Text(
//                                text = "Try again"
//                            )
//                        }
//                    }
//                }
//
//                else -> {
//                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
//                        items(
//                            items = movies,
//                            key = { "movie-${it.id}" }
//                        ) { movie ->
//                            Row(
//                                modifier = Modifier
//                                    .fillMaxWidth()
//                                    .clickable {onMovieClick(movie)}
//                            ) {
//                                AsyncImage(
//                                    model = movie.posterUrl,
//                                    contentDescription = movie.displayTitle,
//                                    contentScale = ContentScale.Crop,
//                                    modifier = Modifier.width(80.dp).height(120.dp)
//                                )
//
//                                Column(modifier = Modifier.padding(start = 12.dp)) {
//                                    Text(
//                                        text = movie.displayTitle,
//                                        style = MaterialTheme.typography.titleMedium,
//                                        maxLines = 2,
//                                        overflow = TextOverflow.Ellipsis
//                                    )
//                                    Text(
//                                        text = listOfNotNull(
//                                            "Movie",
//                                            movie.year.ifBlank {null}
//                                        ).joinToString(" . "),
//                                        style = MaterialTheme.typography.bodySmall
//                                    )
//                                    movie.voteAverage?.let {
//                                        Text(
//                                            text = $$"★ ${\"%.1f\".format(it)}",
//                                            style = MaterialTheme.typography.bodyMedium
//                                        )
//                                    }
//                                }
//                            }
//                        }
//                    }
//                }
//            }
//        }
//
//        Text(
//            text = "This product uses the TMDB API but is not endorsed or certified by TMDB.",
//            style = MaterialTheme.typography.labelSmall
//        )
//    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun MoviesScreenPreview() {
    val sampleMovies = listOf(
        TmdbTitle(
            id = 101,
            mediaType = "movie",
            title = "The Odyssey",
            name = null,
            overview = "An epic journey home.",
            posterPath = null,
            releaseDate = "2026-07-17",
            firstAirDate = null,
            voteAverage = 8.0
        ),
        TmdbTitle(
            id = 102,
            mediaType = "movie",
            title = "The Hunger Games: Sunrise on the Reaping",
            name = null,
            overview = "Panem's fiftieth Hunger Games.",
            posterPath = null,
            releaseDate = "2026-11-20",
            firstAirDate = null,
            voteAverage = 7.8
        )
    )

    CineQueueTheme {
        MoviesContent(
            movies = sampleMovies,
            isLoading = false,
            errorMessage = null,
            onRetryClick = {},
            onMovieClick = {}
        )
    }
}