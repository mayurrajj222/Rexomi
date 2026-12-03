package com.cinenova.tv.ui.navigation

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.cinenova.tv.AppContainer
import com.cinenova.tv.domain.model.MediaItem
import com.cinenova.tv.domain.model.MediaType
import com.cinenova.tv.domain.model.Profile
import com.cinenova.tv.ui.components.TopNavBar
import com.cinenova.tv.ui.components.TopNavTab
import com.cinenova.tv.ui.screens.DiscoveryScreen
import com.cinenova.tv.ui.screens.HomeScreen
import com.cinenova.tv.ui.screens.HomeViewModel
import com.cinenova.tv.ui.screens.MediaDetailScreen
import com.cinenova.tv.ui.screens.MyListScreen
import com.cinenova.tv.ui.screens.PlayerScreen
import com.cinenova.tv.ui.screens.ProfileSelectionScreen
import com.cinenova.tv.ui.screens.SplashScreen
import com.cinenova.tv.ui.theme.CineNovaColors

@Composable
fun CineNovaNavHost(container: AppContainer) {
    val navController = rememberNavController()
    var activeProfile by remember { mutableStateOf<Profile?>(null) }
    var selectedTab by remember { mutableStateOf(TopNavTab.HOME) }
    var selectedGenreFilter by remember { mutableStateOf<Int?>(null) }
    var genreScreenTitle by remember { mutableStateOf("Discover") }
    var homeReloadKey by remember { mutableIntStateOf(0) }

    fun openDetails(item: MediaItem) {
        navController.navigate("detail/${item.mediaType.apiValue}/${item.id}")
    }

    fun openPlayer(
        mediaId: Int,
        mediaType: MediaType,
        title: String,
        posterPath: String?,
        backdropPath: String?,
        seasonNumber: Int?,
        episodeNumber: Int?,
        episodeTitle: String?,
        positionMs: Long
    ) {
        val encTitle = Uri.encode(title)
        val encPoster = Uri.encode(posterPath.orEmpty())
        val encBackdrop = Uri.encode(backdropPath.orEmpty())
        val encEpTitle = Uri.encode(episodeTitle.orEmpty())
        val season = seasonNumber ?: -1
        val episode = episodeNumber ?: -1
        navController.navigate(
            "player/${mediaType.apiValue}/$mediaId/$positionMs/$season/$episode" +
                "?title=$encTitle&poster=$encPoster&backdrop=$encBackdrop&epTitle=$encEpTitle"
        )
    }

    NavHost(
        navController = navController,
        startDestination = "splash",
        modifier = Modifier
            .fillMaxSize()
            .background(CineNovaColors.ObsidianBg)
    ) {
        composable("splash") {
            SplashScreen(
                onSplashFinished = {
                    navController.navigate("profiles") {
                        popUpTo("splash") { inclusive = true }
                    }
                }
            )
        }

        composable("profiles") {
            ProfileSelectionScreen(
                profileRepository = container.profileRepository,
                onProfileSelected = { profile ->
                    activeProfile = profile
                    selectedTab = TopNavTab.HOME
                    homeReloadKey++
                    navController.navigate("main") {
                        popUpTo("profiles") { inclusive = true }
                    }
                }
            )
        }

        composable("main") {
            val profile = activeProfile
            if (profile == null) {
                navController.navigate("profiles") {
                    popUpTo("main") { inclusive = true }
                }
                return@composable
            }

            Column(modifier = Modifier.fillMaxSize()) {
                TopNavBar(
                    selectedTab = selectedTab,
                    activeProfile = profile,
                    onSelectTab = { tab ->
                        selectedTab = tab
                        if (tab != TopNavTab.SEARCH) {
                            selectedGenreFilter = null
                            genreScreenTitle = "Discover"
                        }
                    },
                    onSwitchProfile = {
                        navController.navigate("profiles") {
                            popUpTo("main") { inclusive = true }
                        }
                    }
                )

                Box(modifier = Modifier.weight(1f)) {
                    when (selectedTab) {
                        TopNavTab.HOME -> {
                            val homeVm: HomeViewModel = viewModel(
                                key = "home_${profile.id}_$homeReloadKey",
                                factory = HomeViewModel.Factory(
                                    profileId = profile.id,
                                    tmdbRepository = container.tmdbRepository,
                                    profileRepository = container.profileRepository
                                )
                            )
                            HomeScreen(
                                viewModel = homeVm,
                                onMediaClick = ::openDetails,
                                onPlayMedia = { item ->
                                    openPlayer(
                                        mediaId = item.id,
                                        mediaType = item.mediaType,
                                        title = item.title,
                                        posterPath = item.posterPath,
                                        backdropPath = item.backdropPath,
                                        seasonNumber = if (item.mediaType == MediaType.TV) 1 else null,
                                        episodeNumber = if (item.mediaType == MediaType.TV) 1 else null,
                                        episodeTitle = null,
                                        positionMs = 0L
                                    )
                                },
                                onResumeProgress = { progress ->
                                    openPlayer(
                                        mediaId = progress.mediaId,
                                        mediaType = progress.mediaType,
                                        title = progress.title,
                                        posterPath = progress.posterPath,
                                        backdropPath = progress.backdropPath,
                                        seasonNumber = progress.seasonNumber,
                                        episodeNumber = progress.episodeNumber,
                                        episodeTitle = progress.episodeTitle,
                                        positionMs = progress.positionMs
                                    )
                                },
                                onGenreClick = { genre ->
                                    selectedGenreFilter = genre.id
                                    genreScreenTitle = "${genre.name} Catalog"
                                    selectedTab = TopNavTab.SEARCH
                                }
                            )
                        }

                        TopNavTab.MOVIES -> {
                            DiscoveryScreen(
                                tmdbRepository = container.tmdbRepository,
                                initialMediaType = MediaType.MOVIE,
                                showSearchBar = false,
                                screenTitle = "Movies",
                                onMediaClick = ::openDetails
                            )
                        }

                        TopNavTab.TV_SHOWS -> {
                            DiscoveryScreen(
                                tmdbRepository = container.tmdbRepository,
                                initialMediaType = MediaType.TV,
                                showSearchBar = false,
                                screenTitle = "TV Shows",
                                onMediaClick = ::openDetails
                            )
                        }

                        TopNavTab.SEARCH -> {
                            DiscoveryScreen(
                                tmdbRepository = container.tmdbRepository,
                                initialMediaType = null,
                                initialGenreId = selectedGenreFilter,
                                showSearchBar = true,
                                screenTitle = genreScreenTitle,
                                onMediaClick = ::openDetails
                            )
                        }

                        TopNavTab.MY_LIST -> {
                            MyListScreen(
                                profileId = profile.id,
                                profileName = profile.name,
                                profileRepository = container.profileRepository,
                                onMediaClick = ::openDetails,
                                onResumeProgress = { progress ->
                                    openPlayer(
                                        mediaId = progress.mediaId,
                                        mediaType = progress.mediaType,
                                        title = progress.title,
                                        posterPath = progress.posterPath,
                                        backdropPath = progress.backdropPath,
                                        seasonNumber = progress.seasonNumber,
                                        episodeNumber = progress.episodeNumber,
                                        episodeTitle = progress.episodeTitle,
                                        positionMs = progress.positionMs
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }

        composable(
            route = "detail/{mediaType}/{mediaId}",
            arguments = listOf(
                navArgument("mediaType") { type = NavType.StringType },
                navArgument("mediaId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val profile = activeProfile ?: return@composable
            val mediaType = MediaType.fromString(backStackEntry.arguments?.getString("mediaType"))
            val mediaId = backStackEntry.arguments?.getInt("mediaId") ?: return@composable

            MediaDetailScreen(
                profileId = profile.id,
                mediaId = mediaId,
                mediaType = mediaType,
                tmdbRepository = container.tmdbRepository,
                profileRepository = container.profileRepository,
                onBack = { navController.popBackStack() },
                onPlay = { details, episode, resumePos ->
                    openPlayer(
                        mediaId = details.id,
                        mediaType = details.mediaType,
                        title = details.title,
                        posterPath = details.posterPath,
                        backdropPath = details.backdropPath,
                        seasonNumber = episode?.seasonNumber,
                        episodeNumber = episode?.episodeNumber,
                        episodeTitle = episode?.name,
                        positionMs = resumePos
                    )
                },
                onNavigateToMedia = ::openDetails
            )
        }

        composable(
            route = "player/{mediaType}/{mediaId}/{positionMs}/{season}/{episode}?title={title}&poster={poster}&backdrop={backdrop}&epTitle={epTitle}",
            arguments = listOf(
                navArgument("mediaType") { type = NavType.StringType },
                navArgument("mediaId") { type = NavType.IntType },
                navArgument("positionMs") { type = NavType.LongType },
                navArgument("season") { type = NavType.IntType },
                navArgument("episode") { type = NavType.IntType },
                navArgument("title") { type = NavType.StringType; defaultValue = "" },
                navArgument("poster") { type = NavType.StringType; defaultValue = "" },
                navArgument("backdrop") { type = NavType.StringType; defaultValue = "" },
                navArgument("epTitle") { type = NavType.StringType; defaultValue = "" }
            )
        ) { backStackEntry ->
            val profile = activeProfile ?: return@composable
            val args = backStackEntry.arguments ?: return@composable
            val mediaType = MediaType.fromString(args.getString("mediaType"))
            val mediaId = args.getInt("mediaId")
            val positionMs = args.getLong("positionMs")
            val season = args.getInt("season").takeIf { it > 0 }
            val episode = args.getInt("episode").takeIf { it > 0 }
            val title = args.getString("title").orEmpty().ifBlank { "CineNova Player" }
            val poster = args.getString("poster")?.takeIf { it.isNotBlank() }
            val backdrop = args.getString("backdrop")?.takeIf { it.isNotBlank() }
            val epTitle = args.getString("epTitle")?.takeIf { it.isNotBlank() }

            PlayerScreen(
                profileId = profile.id,
                mediaId = mediaId,
                mediaType = mediaType,
                title = title,
                posterPath = poster,
                backdropPath = backdrop,
                seasonNumber = season,
                episodeNumber = episode,
                episodeTitle = epTitle,
                initialPositionMs = positionMs,
                profileRepository = container.profileRepository,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
