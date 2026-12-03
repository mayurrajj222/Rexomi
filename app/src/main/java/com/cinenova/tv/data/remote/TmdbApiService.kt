package com.cinenova.tv.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TmdbApiService {

    @GET("trending/{media_type}/{time_window}")
    suspend fun getTrending(
        @Path("media_type") mediaType: String = "all",
        @Path("time_window") timeWindow: String = "day",
        @Query("page") page: Int = 1
    ): TmdbPagedResponse<TmdbMediaDto>

    @GET("movie/now_playing")
    suspend fun getLatestMovies(@Query("page") page: Int = 1): TmdbPagedResponse<TmdbMediaDto>

    @GET("movie/popular")
    suspend fun getPopularMovies(@Query("page") page: Int = 1): TmdbPagedResponse<TmdbMediaDto>

    @GET("tv/popular")
    suspend fun getPopularTvShows(@Query("page") page: Int = 1): TmdbPagedResponse<TmdbMediaDto>

    @GET("tv/on_the_air")
    suspend fun getOngoingTvShows(@Query("page") page: Int = 1): TmdbPagedResponse<TmdbMediaDto>

    @GET("tv/airing_today")
    suspend fun getAiringTodayTvShows(@Query("page") page: Int = 1): TmdbPagedResponse<TmdbMediaDto>

    @GET("movie/upcoming")
    suspend fun getUpcomingMovies(@Query("page") page: Int = 1): TmdbPagedResponse<TmdbMediaDto>

    @GET("movie/top_rated")
    suspend fun getTopRatedMovies(@Query("page") page: Int = 1): TmdbPagedResponse<TmdbMediaDto>

    @GET("tv/top_rated")
    suspend fun getTopRatedTvShows(@Query("page") page: Int = 1): TmdbPagedResponse<TmdbMediaDto>

    @GET("genre/movie/list")
    suspend fun getMovieGenres(): TmdbGenreListResponse

    @GET("genre/tv/list")
    suspend fun getTvGenres(): TmdbGenreListResponse

    @GET("discover/movie")
    suspend fun discoverMovies(
        @Query("with_genres") genreId: Int? = null,
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("primary_release_year") year: Int? = null,
        @Query("page") page: Int = 1
    ): TmdbPagedResponse<TmdbMediaDto>

    @GET("discover/tv")
    suspend fun discoverTvShows(
        @Query("with_genres") genreId: Int? = null,
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("first_air_date_year") year: Int? = null,
        @Query("page") page: Int = 1
    ): TmdbPagedResponse<TmdbMediaDto>

    @GET("search/multi")
    suspend fun searchMulti(
        @Query("query") query: String,
        @Query("include_adult") includeAdult: Boolean = false,
        @Query("page") page: Int = 1
    ): TmdbPagedResponse<TmdbMediaDto>

    @GET("movie/{movie_id}")
    suspend fun getMovieDetails(
        @Path("movie_id") movieId: Int,
        @Query("append_to_response") appendToResponse: String = "credits,recommendations"
    ): TmdbMovieDetailDto

    @GET("tv/{series_id}")
    suspend fun getTvDetails(
        @Path("series_id") seriesId: Int,
        @Query("append_to_response") appendToResponse: String = "credits,recommendations"
    ): TmdbTvDetailDto

    @GET("tv/{series_id}/season/{season_number}")
    suspend fun getTvSeasonDetails(
        @Path("series_id") seriesId: Int,
        @Path("season_number") seasonNumber: Int
    ): TmdbSeasonDetailDto

    @GET("movie/{movie_id}/recommendations")
    suspend fun getMovieRecommendations(
        @Path("movie_id") movieId: Int,
        @Query("page") page: Int = 1
    ): TmdbPagedResponse<TmdbMediaDto>

    @GET("tv/{series_id}/recommendations")
    suspend fun getTvRecommendations(
        @Path("series_id") seriesId: Int,
        @Query("page") page: Int = 1
    ): TmdbPagedResponse<TmdbMediaDto>
}
