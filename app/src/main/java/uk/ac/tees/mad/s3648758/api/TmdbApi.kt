package uk.ac.tees.mad.s3648758.api

import android.util.Log
import com.google.android.gms.common.api.internal.ApiKey
import okhttp3.MediaType
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import uk.ac.tees.mad.s3648758.models.TitleDetails
import uk.ac.tees.mad.s3648758.models.TrendingResponse


private val BASE_URL = "https://api.themoviedb.org/3/"

interface TmdbApi {

    @GET("trending/all/week")

    fun getTrending(
        @Query("api_key") apiKey: String
    ) : Call<TrendingResponse>

    @GET("movie/{id}")
    fun getMovieDetails(
        @Path("id") id: Int,
        @Query("api_key") apiKey: String
    ): Call<TitleDetails>

    @GET("tv/{id}")
    fun getTvDetails(
        @Path("id") id: Int,
        @Query("api_key") apiKey: String
    ): Call<TitleDetails>

    @GET("movie/popular")
    fun getMovies(
        @Query("api_key") apiKey: String
    ): Call<TrendingResponse>

    @GET("tv/popular")
    fun getTvSeries(
        @Query("api_key") apiKey: String
    ): Call<TrendingResponse>
}

//class TmdbApiCall() {
//
//    suspend fun getTrending(
//        apiKey: String,
//        onSuccess: (TrendingResponse) -> Unit = {_ ->},
//        onError: (message: String) -> Unit = {}
//    ) {
//        val retrofit: Retrofit =
//            Retrofit
//                .Builder()
//                .baseUrl(BASE_URL)
//                .addConverterFactory(GsonConverterFactory.create())
//                .build()
//
//        val service: TmdbApi =
//            retrofit.create(TmdbApi::class.java)
//
//        val call: Call<TrendingResponse> = service.getTrending(apiKey)
//
//        call.enqueue(object : Callback<TrendingResponse> {
//
//            override fun onResponse(
//                call: Call<TrendingResponse>?,
//                response: retrofit2.Response<TrendingResponse>?
//            ) {
//                response?.let {
//                    if (response.isSuccessful) {
//                        Log.d(
//                            "package:mine",
//                            response.raw().message
//                        )
//
//                        response.body()?.let {
//                            onSuccess(it)
//                        }
//                    } else {
//                        Log.e(
//                            "Package:mine",
//                            "Something went wrong - ${response.message()}"
//                        )
//
//                        onError("Something went wrong - ${response.message()}")
//                    }
//                }
//            }
//
//            override fun onFailure(call: Call<TrendingResponse?>, t: Throwable?) {
//                Log.e(
//                    "Package:mine",
//                    "Failed to fetch data - ${t?.message ?: "Unknown error"}"
//                )
//
//                onError("Could not fetch data")
//            }
//        })
//    }
//}

class TmdbApiCall {

    private val service: TmdbApi = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(TmdbApi::class.java)

    fun getTrending(
        apiKey: String,
        onSuccess: (TrendingResponse) -> Unit = {_ ->},
        onError: (message: String) -> Unit = {}
    ) {
        val call: Call<TrendingResponse> = service.getTrending(apiKey)

        call.enqueue(object : Callback<TrendingResponse> {
            override fun onResponse(
                call: Call<TrendingResponse>?,
                response: Response<TrendingResponse>
            ) {
                response?.let {
                    if (response.isSuccessful) {
                        Log.d("package:mine", response.raw().message)
                        response.body()?.let {
                            body -> onSuccess(body)
                        }
                    } else {
                        Log.e("package:mine", "Something went wrong - ${response.message()}")
                        onError("Something went wrong - ${response.message()}")
                    }
                }
            }

            override fun onFailure(
                call: Call<TrendingResponse?>,
                t: Throwable
            ) {
                Log.e("package:mine", "Failed tp fetch data - ${t?.message ?: "Unknown error"}")
                onError("Could not fetch data")
            }
        })
    }

    fun getTitleDetails(
        id: Int,
        mediaType: String?,
        apiKey: String,
        onSuccess: (TitleDetails) -> Unit = { _ -> },
        onError: (message: String) -> Unit = {}
    ) {
        val call: Call<TitleDetails> = if (mediaType == "tv") {
            service.getTvDetails(id, apiKey)
        } else {
            service.getMovieDetails(id, apiKey)
        }

        call.enqueue(object : Callback<TitleDetails> {

            override fun onResponse(
                call: Call<TitleDetails>?,
                response: Response<TitleDetails>?
            ) {
                response?.let {
                    if (response.isSuccessful) {
                        Log.d("package:mine", response.raw().message)
                        response.body()?.let { body ->
                            onSuccess(body)
                        }
                    } else {
                        Log.e("package:mine", "Something went wrong - ${response.message()}")
                        onError("Something went wrong - ${response.message()}")
                    }
                }
            }

            override fun onFailure(
                call: Call<TitleDetails>?,
                t: Throwable?
            ) {
                Log.e("package:mine", "Failed to fetch details - ${t?.message ?: "Unknown error"}")
                onError("Could not fetch details")
            }
        })
    }

    fun getMovies(
        apiKey: String,
        onSuccess: (TrendingResponse) -> Unit = { _ ->},
        onError: (message: String) -> Unit = {}
    ) {
        enqueueListCall(
            call = service.getMovies(apiKey),
            label = "movies",
            onSuccess = onSuccess,
            onError = onError
        )
    }

    fun getTvSeries(
        apiKey: String,
        onSuccess: (TrendingResponse) -> Unit = { _ ->},
        onError: (message: String) -> Unit = {}
    ) {
        enqueueListCall(
            call = service.getTvSeries(apiKey),
            label = "TV Series",
            onSuccess = onSuccess,
            onError = onError
        )
    }

    private fun enqueueListCall(
        call: Call<TrendingResponse>,
        label: String,
        onSuccess: (TrendingResponse) -> Unit,
        onError: (message: String) -> Unit
    ) {
        call.enqueue(object: Callback<TrendingResponse> {
            override fun onResponse(
                call: Call<TrendingResponse>?,
                response: Response<TrendingResponse>?
            ) {
                response?.let {
                    if (response.isSuccessful) {
                        Log.d("package:mine", response.raw().message)
                        response.body()?.let { body -> onSuccess(body) }
                    } else {
                        Log.e("package:mine", "Something went wrong ($label) - ${response.message()}")
                        onError("Something went wrong - ${response.message()}")
                    }
                }
            }

            override fun onFailure(
                call: Call<TrendingResponse>?,
                t: Throwable?
            ) {
                Log.e("package:mine", "Failed to fetch $label - ${t?.message ?: "Unknown error"}")
                onError("Could not fetch $label")
            }
        })
    }
}