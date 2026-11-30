package uk.ac.tees.mad.s3648758.view_models

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import uk.ac.tees.mad.s3648758.BuildConfig
import uk.ac.tees.mad.s3648758.api.TmdbApiCall
import uk.ac.tees.mad.s3648758.models.TitleDetails
import uk.ac.tees.mad.s3648758.models.TmdbTitle

class TitleDetailsViewModel: ViewModel(){

    private val _detailsFlow = MutableStateFlow<TitleDetails?>(null)
    val detailsFlow: StateFlow<TitleDetails?>
        get() = _detailsFlow

    private val _isLoadingFlow = MutableStateFlow(false)
    val isLoadingFlow: StateFlow<Boolean>
        get() = _isLoadingFlow

    private val _errorMessageFlow = MutableStateFlow<String?>(null)
    val errorMessageFlow: StateFlow<String?>
        get() = _errorMessageFlow

    fun loadDetails(
        fallbackTitle: TmdbTitle? = null,
        id: Int,
        mediaType: String?,
        apiKey: String = BuildConfig.TMDB_API_KEY
    ) {
        if(_detailsFlow.value == null && fallbackTitle != null) {
            _detailsFlow.value = TitleDetails(
                id = fallbackTitle.id,
                title = fallbackTitle.title,
                name = fallbackTitle.name,
                overview = fallbackTitle.overview,
                tagline = null,
                posterPath = fallbackTitle.posterPath,
                backdropPath = null,
                releaseDate = fallbackTitle.releaseDate,
                firstAirDate = fallbackTitle.firstAirDate,
                voteAverage = fallbackTitle.voteAverage,
                runtime = null,
                genres = null
            )
        }

        _isLoadingFlow.value = true
        _errorMessageFlow.value = null
        viewModelScope.launch (Dispatchers.IO){
            TmdbApiCall().getTitleDetails(
                id = id,
                mediaType = mediaType,
                apiKey = apiKey,
                onSuccess = { response ->
                    _detailsFlow.value = response
                    _isLoadingFlow.value = false
                },
                onError = { message ->
                    _errorMessageFlow.value = message
                    _isLoadingFlow.value = false
                }
            )
        }
    }
}