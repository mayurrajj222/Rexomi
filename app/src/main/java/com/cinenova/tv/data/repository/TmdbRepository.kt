package com.cinenova.tv.data.repository

import com.cinenova.tv.data.remote.TmdbApiService
import com.cinenova.tv.data.remote.TmdbMediaDto
import com.cinenova.tv.domain.model.CastMember
import com.cinenova.tv.domain.model.EpisodeItem
import com.cinenova.tv.domain.model.Genre
import com.cinenova.tv.domain.model.MediaDetails
import com.cinenova.tv.domain.model.MediaItem
import com.cinenova.tv.domain.model.MediaType
import com.cinenova.tv.domain.model.SeasonSummary

class TmdbRepository(private val api: TmdbApiService) {

    suspend fun getTrending(timeWindow: String = "day", page: Int = 1): Result<List<MediaItem>> =
        runCatching {
            api.getTrending("all", timeWindow, page).results
                .filter { it.mediaType == "movie" || it.mediaType == "tv" || it.mediaType == null }
                .map { it.toDomain() }
        }

    suspend fun getLatestMovies(page: Int = 1): Result<List<MediaItem>> =
        runCatching { api.getLatestMovies(page).results.map { it.toDomain(MediaType.MOVIE) } }

    suspend fun getPopularMovies(page: Int = 1): Result<List<MediaItem>> =
        runCatching { api.getPopularMovies(page).results.map { it.toDomain(MediaType.MOVIE) } }

    suspend fun getPopularTvShows(page: Int = 1): Result<List<MediaItem>> =
        runCatching { api.getPopularTvShows(page).results.map { it.toDomain(MediaType.TV) } }

    suspend fun getOngoingTvShows(page: Int = 1): Result<List<MediaItem>> =
        runCatching { api.getOngoingTvShows(page).results.map { it.toDomain(MediaType.TV) } }

    suspend fun getAiringTodayTvShows(page: Int = 1): Result<List<MediaItem>> =
        runCatching { api.getAiringTodayTvShows(page).results.map { it.toDomain(MediaType.TV) } }

    suspend fun getUpcomingMovies(page: Int = 1): Result<List<MediaItem>> =
        runCatching { api.getUpcomingMovies(page).results.map { it.toDomain(MediaType.MOVIE) } }

    suspend fun getTopRatedCombined(page: Int = 1): Result<List<MediaItem>> =
        runCatching {
            val movies = api.getTopRatedMovies(page).results.map { it.toDomain(MediaType.MOVIE) }
            val shows = api.getTopRatedTvShows(page).results.map { it.toDomain(MediaType.TV) }
            movies.zip(shows).flatMap { listOf(it.first, it.second) } +
                if (movies.size > shows.size) movies.drop(shows.size) else shows.drop(movies.size)
        }

    suspend fun getAllGenres(): Result<List<Genre>> =
        runCatching {
            val movieGenres = api.getMovieGenres().genres
            val tvGenres = api.getTvGenres().genres
            (movieGenres + tvGenres)
                .distinctBy { it.id }
                .sortedBy { it.name }
                .map { Genre(it.id, it.name) }
        }

    suspend fun discover(
        mediaType: MediaType?,
        genreId: Int?,
        sortBy: String,
        year: Int?,
        page: Int = 1
    ): Result<List<MediaItem>> = runCatching {
        when (mediaType) {
            MediaType.MOVIE -> api.discoverMovies(genreId, sortBy, year, page)
                .results.map { it.toDomain(MediaType.MOVIE) }
            MediaType.TV -> api.discoverTvShows(genreId, sortBy, year, page)
                .results.map { it.toDomain(MediaType.TV) }
            null -> {
                val movies = api.discoverMovies(genreId, sortBy, year, page)
                    .results.map { it.toDomain(MediaType.MOVIE) }
                val shows = api.discoverTvShows(genreId, sortBy, year, page)
                    .results.map { it.toDomain(MediaType.TV) }
                (movies + shows).sortedByDescending { it.voteAverage }
            }
        }
    }

    suspend fun searchMulti(query: String, page: Int = 1): Result<List<MediaItem>> =
        runCatching {
            if (query.isBlank()) return@runCatching emptyList()
            api.searchMulti(query.trim(), page = page).results
                .filter { it.mediaType == "movie" || it.mediaType == "tv" }
                .map { it.toDomain() }
        }

    suspend fun getMediaDetails(mediaId: Int, mediaType: MediaType): Result<MediaDetails> =
        runCatching {
            when (mediaType) {
                MediaType.MOVIE -> {
                    val dto = api.getMovieDetails(mediaId)
                    MediaDetails(
                        id = dto.id,
                        mediaType = MediaType.MOVIE,
                        title = dto.title,
                        tagline = dto.tagline?.takeIf { it.isNotBlank() },
                        overview = dto.overview,
                        posterPath = dto.posterPath,
                        backdropPath = dto.backdropPath,
                        voteAverage = dto.voteAverage,
                        voteCount = dto.voteCount,
                        releaseDate = dto.releaseDate,
                        runtimeMinutes = dto.runtime,
                        status = dto.status,
                        genres = dto.genres.map { Genre(it.id, it.name) },
                        cast = dto.credits?.cast?.take(20)?.map {
                            CastMember(it.id, it.name, it.character, it.profilePath)
                        }.orEmpty(),
                        seasons = emptyList(),
                        recommendations = dto.recommendations?.results?.map {
                            it.toDomain(MediaType.MOVIE)
                        }.orEmpty()
                    )
                }
                MediaType.TV -> {
                    val dto = api.getTvDetails(mediaId)
                    MediaDetails(
                        id = dto.id,
                        mediaType = MediaType.TV,
                        title = dto.name,
                        tagline = dto.tagline?.takeIf { it.isNotBlank() },
                        overview = dto.overview,
                        posterPath = dto.posterPath,
                        backdropPath = dto.backdropPath,
                        voteAverage = dto.voteAverage,
                        voteCount = dto.voteCount,
                        releaseDate = dto.firstAirDate,
                        runtimeMinutes = dto.episodeRunTime.firstOrNull(),
                        status = dto.status,
                        genres = dto.genres.map { Genre(it.id, it.name) },
                        cast = dto.credits?.cast?.take(20)?.map {
                            CastMember(it.id, it.name, it.character, it.profilePath)
                        }.orEmpty(),
                        seasons = dto.seasons
                            .filter { it.seasonNumber > 0 }
                            .map {
                                SeasonSummary(
                                    id = it.id,
                                    seasonNumber = it.seasonNumber,
                                    name = it.name,
                                    episodeCount = it.episodeCount,
                                    posterPath = it.posterPath,
                                    airDate = it.airDate
                                )
                            },
                        recommendations = dto.recommendations?.results?.map {
                            it.toDomain(MediaType.TV)
                        }.orEmpty()
                    )
                }
            }
        }

    suspend fun getSeasonEpisodes(seriesId: Int, seasonNumber: Int): Result<List<EpisodeItem>> =
        runCatching {
            api.getTvSeasonDetails(seriesId, seasonNumber).episodes.map {
                EpisodeItem(
                    id = it.id,
                    episodeNumber = it.episodeNumber,
                    seasonNumber = it.seasonNumber,
                    name = it.name,
                    overview = it.overview,
                    stillPath = it.stillPath,
                    runtimeMinutes = it.runtime,
                    airDate = it.airDate,
                    voteAverage = it.voteAverage
                )
            }
        }

    suspend fun getRecommendationsForSeed(
        mediaId: Int,
        mediaType: MediaType
    ): Result<List<MediaItem>> = runCatching {
        when (mediaType) {
            MediaType.MOVIE -> api.getMovieRecommendations(mediaId).results.map {
                it.toDomain(MediaType.MOVIE)
            }
            MediaType.TV -> api.getTvRecommendations(mediaId).results.map {
                it.toDomain(MediaType.TV)
            }
        }
    }
}

private fun TmdbMediaDto.toDomain(forcedType: MediaType? = null): MediaItem {
    val resolvedType = forcedType ?: MediaType.fromString(mediaType ?: if (title != null) "movie" else "tv")
    return MediaItem(
        id = id,
        mediaType = resolvedType,
        title = title ?: name ?: "Untitled",
        overview = overview.orEmpty(),
        posterPath = posterPath,
        backdropPath = backdropPath,
        voteAverage = voteAverage,
        releaseDate = releaseDate ?: firstAirDate,
        genreIds = genreIds
    )
}
