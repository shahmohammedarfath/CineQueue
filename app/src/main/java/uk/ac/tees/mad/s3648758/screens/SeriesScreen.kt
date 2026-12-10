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
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import uk.ac.tees.mad.s3648758.view_models.MovieViewModel

@Composable
fun SeriesScreen(
    navHostController: NavHostController,
    movieViewModel: MovieViewModel,
    modifier: Modifier = Modifier
) {
    val series by movieViewModel.moviesFlow.collectAsState()
    val isLoading by movieViewModel.isMovieLoadingFlow.collectAsState()
    val errorMessage by movieViewModel.moviesErrorFlow.collectAsState()

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Popular TV Series",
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
                                movieViewModel.fetchTvSeries(forceRefresh = true)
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
                            items = series,
                            key = { show -> "tv-${show.id}" }
                        ) { show ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        navHostController.navigate("details/${show.id}/tv")
                                    }
                            ) {
                                AsyncImage(
                                    model = show.posterUrl,
                                    contentDescription = show.displayTitle,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.width(80.dp).height(120.dp)
                                )

                                Column(modifier = Modifier.padding(start = 12.dp)) {
                                    Text(
                                        text = show.displayTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = listOfNotNull(
                                            "Movie",
                                            show.year.ifBlank {null}
                                        ).joinToString(" . "),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    show.voteAverage?.let {
                                        Text(
                                            text = $$"★ ${\"%.1f\".format(it)}",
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