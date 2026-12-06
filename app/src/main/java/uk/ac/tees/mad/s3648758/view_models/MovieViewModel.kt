package uk.ac.tees.mad.s3648758.view_models


import androidx.lifecycle.ViewModel
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.viewModelScope
import com.google.android.gms.common.api.internal.ApiKey
import uk.ac.tees.mad.s3648758.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import uk.ac.tees.mad.s3648758.api.TmdbApiCall
import uk.ac.tees.mad.s3648758.models.TmdbTitle
import kotlin.collections.isNotEmpty

class MovieViewModel : ViewModel(){

//    var titles by mutableStateOf<List<TmdbTitle>>(emptyList())
//        private set
//
//    var isLoading by mutableStateOf(false)
//        private set
//
//    var errorMessage by mutableStateOf<String?>(null)
//        private set
//
//    suspend fun loadTrending() {
//
//        if (titles.isNotEmpty()) return
//
//        isLoading = true
//        errorMessage = null
//
//        try {
//
//            val response = Retro
//        }
//    }

    // Trending
    private val _titlesDataFlow = MutableStateFlow<List<TmdbTitle>>(emptyList())
    val titlesDataFlow: StateFlow<List<TmdbTitle>>
        get() = _titlesDataFlow

    private val _isLoadingFlow = MutableStateFlow(false)
    val isLoadingFlow: StateFlow<Boolean>
        get() = _isLoadingFlow

    private val _errorMessageFlow = MutableStateFlow<String?>(null)
    val errorMessageFlow: StateFlow<String?>
        get() = _errorMessageFlow

    // Movies
    private val _moviesFlow = MutableStateFlow<List<TmdbTitle>>(emptyList())
    val moviesFlow: StateFlow<List<TmdbTitle>>
        get() = _moviesFlow

    private val _isMoviesLoadingFlow = MutableStateFlow(false)
    val isMovieLoadingFlow: StateFlow<Boolean>
        get() = _isMoviesLoadingFlow

    private val _moviesErrorFlow = MutableStateFlow<String?>(null)
    val moviesErrorFlow: StateFlow<String?>
        get() = _moviesErrorFlow

    // TV Series
    private val _seriesFlow = MutableStateFlow<List<TmdbTitle>>(emptyList())
    val seriesFlow: StateFlow<List<TmdbTitle>>
        get() = _seriesFlow

    private val _isSeriesLoadingFlow = MutableStateFlow(false)
    val isSeriesLoadingFlow: StateFlow<Boolean>
        get() = _isSeriesLoadingFlow

    private val _seriesErrorFlow = MutableStateFlow<String?>(null)
    val seriesErrorFlow: StateFlow<String?>
        get() = _seriesErrorFlow


    init {
        fetchTrending()
        fetchMovies()
        fetchTvSeries()
    }

    fun fetchTrending(apiKey: String = BuildConfig.TMDB_API_KEY) {

        if (_titlesDataFlow.value.isNotEmpty()) return

        _isLoadingFlow.value = true
        _errorMessageFlow.value = null

        viewModelScope.launch(Dispatchers.IO) {
            TmdbApiCall().getTrending(
                apiKey = apiKey,
                onSuccess = {trendingResponse ->
                    _titlesDataFlow.value = trendingResponse.results.orEmpty()
                    _isLoadingFlow.value = false
                },

                onError = { message ->
                    _errorMessageFlow.value = message
                    _isLoadingFlow.value = false
                }
            )
        }
    }

    fun fetchMovies(
        apiKey: String = BuildConfig.TMDB_API_KEY,
        forceRefresh: Boolean = false
    ) {
        if (!forceRefresh && _moviesFlow.value.isNotEmpty()) return

        _isMoviesLoadingFlow.value = true
        _moviesErrorFlow.value = null

        viewModelScope.launch(Dispatchers.IO) {
            TmdbApiCall().getMovies(
                apiKey = apiKey,
                onSuccess = { response ->
                    _moviesFlow.value = response.results.orEmpty().map { item ->
                        if (item.mediaType.isNullOrBlank()) item.copy(mediaType = "movie") else item
                    }
                    _isMoviesLoadingFlow.value = false
                },
                onError = { message ->
                    _moviesErrorFlow.value = message
                    _isMoviesLoadingFlow.value = false
                }
            )
        }
    }

    fun fetchTvSeries(
        apiKey: String = BuildConfig.TMDB_API_KEY,
        forceRefresh: Boolean = false
    ) {
        if (!forceRefresh && _seriesFlow.value.isNotEmpty()) return

        _isSeriesLoadingFlow.value = true
        _seriesErrorFlow.value = null

        viewModelScope.launch(Dispatchers.IO) {
            TmdbApiCall().getTvSeries(
                apiKey = apiKey,
                onSuccess = {response ->
                    _seriesFlow.value = response.results.orEmpty().map { item ->
                        if (item.mediaType.isNullOrBlank()) item.copy(mediaType = "tv") else item
                    }
                },
                onError = { message ->
                    _seriesErrorFlow.value = message
                    _isSeriesLoadingFlow.value = false
                }
            )
        }
    }

}