package com.cinenova.tv.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Border
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import coil.compose.AsyncImage
import com.cinenova.tv.data.remote.TmdbImageHelper
import com.cinenova.tv.domain.model.Genre
import com.cinenova.tv.domain.model.MediaItem
import com.cinenova.tv.domain.model.MediaType
import com.cinenova.tv.domain.model.WatchProgress
import com.cinenova.tv.ui.components.ContinueWatchingCard
import com.cinenova.tv.ui.components.ErrorView
import com.cinenova.tv.ui.components.LoadingView
import com.cinenova.tv.ui.components.MediaPosterCard
import com.cinenova.tv.ui.theme.CineNovaColors
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onMediaClick: (MediaItem) -> Unit,
    onPlayMedia: (MediaItem) -> Unit,
    onResumeProgress: (WatchProgress) -> Unit,
    onGenreClick: (Genre) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val continueWatching by viewModel.continueWatching.collectAsState()
    val myList by viewModel.myList.collectAsState()

    when {
        uiState.isLoading -> LoadingView()
        uiState.errorMessage != null -> ErrorView(
            message = uiState.errorMessage ?: "Something went wrong",
            onRetry = { viewModel.loadHomeContent() }
        )
        else -> {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CineNovaColors.ObsidianBg),
                contentPadding = PaddingValues(bottom = 48.dp),
                verticalArrangement = Arrangement.spacedBy(28.dp)
            ) {
                if (uiState.featuredBanner.isNotEmpty()) {
                    item(key = "featured_banner") {
                        FeaturedHeroBanner(
                            items = uiState.featuredBanner,
                            onPlay = onPlayMedia,
                            onDetails = onMediaClick
                        )
                    }
                }

                if (continueWatching.isNotEmpty()) {
                    item(key = "continue_watching") {
                        Column {
                            SectionTitle("Continue Watching")
                            Spacer(modifier = Modifier.height(12.dp))
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 48.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                items(continueWatching, key = { "${it.mediaType}_${it.mediaId}" }) { progress ->
                                    ContinueWatchingCard(
                                        progress = progress,
                                        onClick = { onResumeProgress(progress) }
                                    )
                                }
                            }
                        }
                    }
                }

                if (myList.isNotEmpty()) {
                    item(key = "my_list") {
                        MediaShelfRow(
                            title = "My List",
                            items = myList,
                            onItemClick = onMediaClick
                        )
                    }
                }

                if (uiState.trendingToday.isNotEmpty()) {
                    item(key = "trending_today") {
                        MediaShelfRow(
                            title = "Trending Today",
                            items = uiState.trendingToday,
                            onItemClick = onMediaClick
                        )
                    }
                }

                if (uiState.trendingThisWeek.isNotEmpty()) {
                    item(key = "trending_week") {
                        MediaShelfRow(
                            title = "Trending This Week",
                            items = uiState.trendingThisWeek,
                            onItemClick = onMediaClick
                        )
                    }
                }

                if (uiState.latestMovies.isNotEmpty()) {
                    item(key = "latest_movies") {
                        MediaShelfRow(
                            title = "Latest Movies",
                            items = uiState.latestMovies,
                            onItemClick = onMediaClick
                        )
                    }
                }

                if (uiState.popularMovies.isNotEmpty()) {
                    item(key = "popular_movies") {
                        MediaShelfRow(
                            title = "Popular Movies",
                            items = uiState.popularMovies,
                            onItemClick = onMediaClick
                        )
                    }
                }

                if (uiState.popularTvShows.isNotEmpty()) {
                    item(key = "popular_tv") {
                        MediaShelfRow(
                            title = "Popular TV Shows",
                            items = uiState.popularTvShows,
                            onItemClick = onMediaClick
                        )
                    }
                }

                if (uiState.ongoingShows.isNotEmpty()) {
                    item(key = "ongoing_shows") {
                        MediaShelfRow(
                            title = "Ongoing Shows",
                            items = uiState.ongoingShows,
                            onItemClick = onMediaClick
                        )
                    }
                }

                if (uiState.airingToday.isNotEmpty()) {
                    item(key = "airing_today") {
                        MediaShelfRow(
                            title = "Airing Today",
                            items = uiState.airingToday,
                            onItemClick = onMediaClick
                        )
                    }
                }

                if (uiState.upcomingMovies.isNotEmpty()) {
                    item(key = "upcoming_movies") {
                        MediaShelfRow(
                            title = "Upcoming Movies",
                            items = uiState.upcomingMovies,
                            onItemClick = onMediaClick
                        )
                    }
                }

                if (uiState.topRated.isNotEmpty()) {
                    item(key = "top_rated") {
                        MediaShelfRow(
                            title = "Top Rated",
                            items = uiState.topRated,
                            onItemClick = onMediaClick
                        )
                    }
                }

                if (uiState.genres.isNotEmpty()) {
                    item(key = "genres") {
                        GenreShelfRow(
                            genres = uiState.genres,
                            onGenreClick = onGenreClick
                        )
                    }
                }

                if (uiState.recommendations.isNotEmpty()) {
                    item(key = "recommendations") {
                        MediaShelfRow(
                            title = "Recommendations For You",
                            items = uiState.recommendations,
                            onItemClick = onMediaClick
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun FeaturedHeroBanner(
    items: List<MediaItem>,
    onPlay: (MediaItem) -> Unit,
    onDetails: (MediaItem) -> Unit
) {
    var activeIndex by remember { mutableIntStateOf(0) }
    val current = items.getOrElse(activeIndex) { items.first() }

    LaunchedEffect(items) {
        while (true) {
            delay(7000)
            activeIndex = (activeIndex + 1) % items.size
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(380.dp)
            .padding(horizontal = 48.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(CineNovaColors.SurfaceDark)
    ) {
        val backdropUrl = TmdbImageHelper.backdropUrl(current.backdropPath, "w1280")
        if (backdropUrl != null) {
            AsyncImage(
                model = backdropUrl,
                contentDescription = current.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Cinematic left & bottom gradient scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            CineNovaColors.ObsidianBg.copy(alpha = 0.94f),
                            CineNovaColors.ObsidianBg.copy(alpha = 0.65f),
                            Color.Transparent
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Transparent,
                            CineNovaColors.ObsidianBg.copy(alpha = 0.85f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(0.58f)
                .padding(32.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(CineNovaColors.CrimsonPrimary)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = if (current.mediaType == MediaType.TV) "FEATURED SERIES" else "FEATURED MOVIE",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (current.voteAverage > 0.0) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = CineNovaColors.AmberGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = String.format(Locale.US, "%.1f", current.voteAverage),
                            color = CineNovaColors.TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                current.releaseDate?.take(4)?.let { year ->
                    Text(
                        text = "• $year",
                        color = CineNovaColors.TextSecondary,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = current.title,
                color = CineNovaColors.TextPrimary,
                fontSize = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = current.overview,
                color = CineNovaColors.TextSecondary,
                fontSize = 15.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(20.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Button(
                    onClick = { onPlay(current) },
                    colors = ButtonDefaults.colors(
                        containerColor = CineNovaColors.CrimsonPrimary,
                        contentColor = Color.White,
                        focusedContainerColor = Color.White,
                        focusedContentColor = CineNovaColors.ObsidianBg
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Watch Now", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = { onDetails(current) }
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Details", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Slide indicators
        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items.forEachIndexed { idx, _ ->
                Surface(
                    onClick = { activeIndex = idx },
                    modifier = Modifier
                        .width(if (idx == activeIndex) 26.dp else 10.dp)
                        .height(8.dp),
                    shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(4.dp)),
                    colors = ClickableSurfaceDefaults.colors(
                        containerColor = if (idx == activeIndex) {
                            CineNovaColors.CrimsonPrimary
                        } else {
                            Color.White.copy(alpha = 0.35f)
                        }
                    )
                ) {}
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        color = CineNovaColors.TextPrimary,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 48.dp)
    )
}

@Composable
private fun MediaShelfRow(
    title: String,
    items: List<MediaItem>,
    onItemClick: (MediaItem) -> Unit
) {
    Column {
        SectionTitle(title)
        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 48.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(items, key = { "${title}_${it.mediaType}_${it.id}" }) { item ->
                MediaPosterCard(
                    item = item,
                    onClick = { onItemClick(item) }
                )
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun GenreShelfRow(
    genres: List<Genre>,
    onGenreClick: (Genre) -> Unit
) {
    Column {
        SectionTitle("Browse by Genre")
        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 48.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(genres, key = { it.id }) { genre ->
                Surface(
                    onClick = { onGenreClick(genre) },
                    shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(14.dp)),
                    colors = ClickableSurfaceDefaults.colors(
                        containerColor = CineNovaColors.SurfaceElevated,
                        focusedContainerColor = CineNovaColors.CrimsonPrimary
                    ),
                    border = ClickableSurfaceDefaults.border(
                        border = Border(border = BorderStroke(1.dp, CineNovaColors.BorderSubtle), shape = RoundedCornerShape(14.dp)),
                        focusedBorder = Border(border = BorderStroke(2.dp, CineNovaColors.FocusRing), shape = RoundedCornerShape(14.dp))
                    ),
                    scale = ClickableSurfaceDefaults.scale(focusedScale = 1.06f)
                ) {
                    Text(
                        text = genre.name,
                        color = CineNovaColors.TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 14.dp)
                    )
                }
            }
        }
    }
}
