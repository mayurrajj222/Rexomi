package com.cinenova.tv.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.cinenova.tv.data.repository.ProfileRepository
import com.cinenova.tv.data.repository.TmdbRepository
import com.cinenova.tv.domain.model.Genre
import com.cinenova.tv.domain.model.MediaItem
import com.cinenova.tv.domain.model.WatchProgress
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val featuredBanner: List<MediaItem> = emptyList(),
    val trendingToday: List<MediaItem> = emptyList(),
    val trendingThisWeek: List<MediaItem> = emptyList(),
    val latestMovies: List<MediaItem> = emptyList(),
    val popularMovies: List<MediaItem> = emptyList(),
    val popularTvShows: List<MediaItem> = emptyList(),
    val ongoingShows: List<MediaItem> = emptyList(),
    val airingToday: List<MediaItem> = emptyList(),
    val upcomingMovies: List<MediaItem> = emptyList(),
    val topRated: List<MediaItem> = emptyList(),
    val genres: List<Genre> = emptyList(),
    val recommendations: List<MediaItem> = emptyList()
)

class HomeViewModel(
    private val profileId: Long,
    private val tmdbRepository: TmdbRepository,
    private val profileRepository: ProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    val continueWatching: StateFlow<List<WatchProgress>> =
        profileRepository.observeContinueWatching(profileId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val myList: StateFlow<List<MediaItem>> =
        profileRepository.observeWatchlist(profileId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        loadHomeContent()
    }

    fun loadHomeContent() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            val trendingDayDef = async { tmdbRepository.getTrending("day") }
            val trendingWeekDef = async { tmdbRepository.getTrending("week") }
            val latestMoviesDef = async { tmdbRepository.getLatestMovies() }
            val popularMoviesDef = async { tmdbRepository.getPopularMovies() }
            val popularTvDef = async { tmdbRepository.getPopularTvShows() }
            val ongoingTvDef = async { tmdbRepository.getOngoingTvShows() }
            val airingTodayDef = async { tmdbRepository.getAiringTodayTvShows() }
            val upcomingMoviesDef = async { tmdbRepository.getUpcomingMovies() }
            val topRatedDef = async { tmdbRepository.getTopRatedCombined() }
            val genresDef = async { tmdbRepository.getAllGenres() }

            val trendingDay = trendingDayDef.await()
            val trendingWeek = trendingWeekDef.await()
            val latestMovies = latestMoviesDef.await()
            val popularMovies = popularMoviesDef.await()
            val popularTv = popularTvDef.await()
            val ongoingTv = ongoingTvDef.await()
            val airingToday = airingTodayDef.await()
            val upcomingMovies = upcomingMoviesDef.await()
            val topRated = topRatedDef.await()
            val genres = genresDef.await()

            val allFailed = listOf(
                trendingDay, trendingWeek, latestMovies, popularMovies,
                popularTv, ongoingTv, airingToday, upcomingMovies, topRated
            ).all { it.isFailure }

            if (allFailed) {
                _uiState.value = HomeUiState(
                    isLoading = false,
                    errorMessage = trendingDay.exceptionOrNull()?.localizedMessage
                        ?: "Unable to reach TMDB. Please check your internet connection."
                )
                return@launch
            }

            val dayList = trendingDay.getOrDefault(emptyList())
            val seed = myList.value.firstOrNull() ?: dayList.firstOrNull()
            val recommendations = if (seed != null) {
                tmdbRepository.getRecommendationsForSeed(seed.id, seed.mediaType)
                    .getOrDefault(emptyList())
            } else {
                emptyList()
            }

            _uiState.value = HomeUiState(
                isLoading = false,
                errorMessage = null,
                featuredBanner = dayList.filter { !it.backdropPath.isNullOrBlank() }.take(5),
                trendingToday = dayList,
                trendingThisWeek = trendingWeek.getOrDefault(emptyList()),
                latestMovies = latestMovies.getOrDefault(emptyList()),
                popularMovies = popularMovies.getOrDefault(emptyList()),
                popularTvShows = popularTv.getOrDefault(emptyList()),
                ongoingShows = ongoingTv.getOrDefault(emptyList()),
                airingToday = airingToday.getOrDefault(emptyList()),
                upcomingMovies = upcomingMovies.getOrDefault(emptyList()),
                topRated = topRated.getOrDefault(emptyList()),
                genres = genres.getOrDefault(emptyList()),
                recommendations = recommendations
            )
        }
    }

    class Factory(
        private val profileId: Long,
        private val tmdbRepository: TmdbRepository,
        private val profileRepository: ProfileRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(profileId, tmdbRepository, profileRepository) as T
        }
    }
}
