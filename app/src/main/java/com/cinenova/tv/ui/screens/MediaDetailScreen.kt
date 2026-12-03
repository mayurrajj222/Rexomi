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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Border
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.Card
import androidx.tv.material3.CardDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.Text
import coil.compose.AsyncImage
import com.cinenova.tv.data.remote.TmdbImageHelper
import com.cinenova.tv.data.repository.ProfileRepository
import com.cinenova.tv.data.repository.TmdbRepository
import com.cinenova.tv.domain.model.CastMember
import com.cinenova.tv.domain.model.EpisodeItem
import com.cinenova.tv.domain.model.MediaDetails
import com.cinenova.tv.domain.model.MediaItem
import com.cinenova.tv.domain.model.MediaType
import com.cinenova.tv.domain.model.WatchProgress
import com.cinenova.tv.ui.components.ErrorView
import com.cinenova.tv.ui.components.LoadingView
import com.cinenova.tv.ui.components.MediaPosterCard
import com.cinenova.tv.ui.theme.CineNovaColors
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun MediaDetailScreen(
    profileId: Long,
    mediaId: Int,
    mediaType: MediaType,
    tmdbRepository: TmdbRepository,
    profileRepository: ProfileRepository,
    onBack: () -> Unit,
    onPlay: (MediaDetails, EpisodeItem?, Long) -> Unit,
    onNavigateToMedia: (MediaItem) -> Unit
) {
    val scope = rememberCoroutineScope()
    var details by remember(mediaId, mediaType) { mutableStateOf<MediaDetails?>(null) }
    var isLoading by remember(mediaId, mediaType) { mutableStateOf(true) }
    var errorMsg by remember(mediaId, mediaType) { mutableStateOf<String?>(null) }

    var selectedSeasonNumber by remember(mediaId) { mutableIntStateOf(1) }
    var episodes by remember(mediaId) { mutableStateOf<List<EpisodeItem>>(emptyList()) }
    var episodesLoading by remember { mutableStateOf(false) }

    var savedProgress by remember(profileId, mediaId, mediaType) { mutableStateOf<WatchProgress?>(null) }
    val isInWatchlist by profileRepository.observeIsInWatchlist(profileId, mediaId, mediaType)
        .collectAsState(initial = false)

    suspend fun loadDetails() {
        isLoading = true
        errorMsg = null
        savedProgress = profileRepository.getWatchProgress(profileId, mediaId, mediaType)
        tmdbRepository.getMediaDetails(mediaId, mediaType)
            .onSuccess { loaded ->
                details = loaded
                isLoading = false
                if (loaded.mediaType == MediaType.TV && loaded.seasons.isNotEmpty()) {
                    val initialSeason = savedProgress?.seasonNumber
                        ?: loaded.seasons.first().seasonNumber
                    selectedSeasonNumber = initialSeason
                    episodesLoading = true
                    tmdbRepository.getSeasonEpisodes(loaded.id, initialSeason)
                        .onSuccess { episodes = it }
                    episodesLoading = false
                }
            }
            .onFailure {
                errorMsg = it.localizedMessage ?: "Failed to load media details"
                isLoading = false
            }
    }

    LaunchedEffect(mediaId, mediaType, profileId) {
        loadDetails()
    }

    when {
        isLoading -> LoadingView("Loading details...")
        errorMsg != null -> ErrorView(
            message = errorMsg ?: "Error",
            onRetry = { scope.launch { loadDetails() } }
        )
        details != null -> {
            val media = details!!
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CineNovaColors.ObsidianBg),
                contentPadding = PaddingValues(bottom = 56.dp)
            ) {
                item(key = "hero_detail") {
                    DetailHeroSection(
                        media = media,
                        savedProgress = savedProgress,
                        isInWatchlist = isInWatchlist,
                        onBack = onBack,
                        onPlayOrResume = {
                            val resumePos = savedProgress?.positionMs ?: 0L
                            val matchedEp = if (media.mediaType == MediaType.TV) {
                                episodes.find { it.episodeNumber == savedProgress?.episodeNumber }
                                    ?: episodes.firstOrNull()
                            } else null
                            onPlay(media, matchedEp, resumePos)
                        },
                        onToggleWatchlist = {
                            scope.launch {
                                val asItem = MediaItem(
                                    id = media.id,
                                    mediaType = media.mediaType,
                                    title = media.title,
                                    overview = media.overview,
                                    posterPath = media.posterPath,
                                    backdropPath = media.backdropPath,
                                    voteAverage = media.voteAverage,
                                    releaseDate = media.releaseDate
                                )
                                profileRepository.toggleWatchlist(profileId, asItem, isInWatchlist)
                            }
                        }
                    )
                }

                if (media.cast.isNotEmpty()) {
                    item(key = "cast_section") {
                        Spacer(modifier = Modifier.height(28.dp))
                        Text(
                            text = "Cast",
                            color = CineNovaColors.TextPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 48.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(media.cast, key = { it.id }) { member ->
                                CastMemberCard(member)
                            }
                        }
                    }
                }

                if (media.mediaType == MediaType.TV && media.seasons.isNotEmpty()) {
                    item(key = "seasons_header") {
                        Spacer(modifier = Modifier.height(28.dp))
                        Text(
                            text = "Seasons & Episodes",
                            color = CineNovaColors.TextPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 48.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(media.seasons, key = { it.seasonNumber }) { season ->
                                FilterChipButton(
                                    label = season.name.ifBlank { "Season ${season.seasonNumber}" },
                                    selected = selectedSeasonNumber == season.seasonNumber,
                                    onClick = {
                                        selectedSeasonNumber = season.seasonNumber
                                        scope.launch {
                                            episodesLoading = true
                                            tmdbRepository.getSeasonEpisodes(media.id, season.seasonNumber)
                                                .onSuccess { episodes = it }
                                            episodesLoading = false
                                        }
                                    }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                    }

                    if (episodesLoading) {
                        item(key = "episodes_loading") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Loading episodes...", color = CineNovaColors.TextSecondary)
                            }
                        }
                    } else {
                        items(episodes, key = { "ep_${it.seasonNumber}_${it.episodeNumber}" }) { ep ->
                            EpisodeRowCard(
                                episode = ep,
                                onClick = {
                                    val resumePos = if (
                                        savedProgress?.seasonNumber == ep.seasonNumber &&
                                        savedProgress?.episodeNumber == ep.episodeNumber
                                    ) {
                                        savedProgress?.positionMs ?: 0L
                                    } else 0L
                                    onPlay(media, ep, resumePos)
                                }
                            )
                        }
                    }
                }

                if (media.recommendations.isNotEmpty()) {
                    item(key = "detail_recommendations") {
                        Spacer(modifier = Modifier.height(28.dp))
                        Text(
                            text = "More Like This",
                            color = CineNovaColors.TextPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 48.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(media.recommendations, key = { "${it.mediaType}_${it.id}" }) { rec ->
                                MediaPosterCard(
                                    item = rec,
                                    onClick = { onNavigateToMedia(rec) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun DetailHeroSection(
    media: MediaDetails,
    savedProgress: WatchProgress?,
    isInWatchlist: Boolean,
    onBack: () -> Unit,
    onPlayOrResume: () -> Unit,
    onToggleWatchlist: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(440.dp)
    ) {
        val backdropUrl = TmdbImageHelper.backdropUrl(media.backdropPath, "w1280")
        if (backdropUrl != null) {
            AsyncImage(
                model = backdropUrl,
                contentDescription = media.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            CineNovaColors.ObsidianBg.copy(alpha = 0.96f),
                            CineNovaColors.ObsidianBg.copy(alpha = 0.78f),
                            CineNovaColors.ObsidianBg.copy(alpha = 0.25f)
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, CineNovaColors.ObsidianBg)
                    )
                )
        )

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 48.dp, top = 24.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Back")
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 48.dp, vertical = 20.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            val posterUrl = TmdbImageHelper.posterUrl(media.posterPath)
            if (posterUrl != null) {
                AsyncImage(
                    model = posterUrl,
                    contentDescription = media.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .width(175.dp)
                        .height(258.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Spacer(modifier = Modifier.width(28.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = media.title,
                    color = CineNovaColors.TextPrimary,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                media.tagline?.let { tagline ->
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "\"$tagline\"",
                        color = CineNovaColors.AmberGold,
                        fontSize = 15.sp,
                        fontStyle = FontStyle.Italic
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (media.voteAverage > 0.0) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = CineNovaColors.AmberGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = String.format(Locale.US, "%.1f (%d)", media.voteAverage, media.voteCount),
                                color = CineNovaColors.TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    media.releaseDate?.take(4)?.let { year ->
                        Text(text = year, color = CineNovaColors.TextSecondary, fontSize = 15.sp)
                    }
                    media.runtimeMinutes?.let { mins ->
                        Text(text = "${mins}m", color = CineNovaColors.TextSecondary, fontSize = 15.sp)
                    }
                    media.status?.let { status ->
                        Text(text = status, color = CineNovaColors.TextSecondary, fontSize = 14.sp)
                    }
                }

                if (media.genres.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = media.genres.joinToString(" • ") { it.name },
                        color = CineNovaColors.TextSecondary,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = media.overview.ifBlank { "No synopsis available." },
                    color = CineNovaColors.TextPrimary.copy(alpha = 0.9f),
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    val hasResume = savedProgress != null && savedProgress.positionMs > 1000L
                    Button(
                        onClick = onPlayOrResume,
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
                        Text(
                            text = if (hasResume) "Resume" else "Play",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(onClick = onToggleWatchlist) {
                        Icon(
                            imageVector = if (isInWatchlist) Icons.Default.Check else Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isInWatchlist) "In My List" else "My List",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CastMemberCard(member: CastMember) {
    Column(
        modifier = Modifier.width(110.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val photoUrl = TmdbImageHelper.profileUrl(member.profilePath)
        if (photoUrl != null) {
            AsyncImage(
                model = photoUrl,
                contentDescription = member.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(CineNovaColors.SurfaceElevated),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = CineNovaColors.TextMuted,
                    modifier = Modifier.size(36.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = member.name,
            color = CineNovaColors.TextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (member.character.isNotBlank()) {
            Text(
                text = member.character,
                color = CineNovaColors.TextSecondary,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun EpisodeRowCard(
    episode: EpisodeItem,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 48.dp, vertical = 6.dp),
        shape = CardDefaults.shape(RoundedCornerShape(14.dp)),
        scale = CardDefaults.scale(focusedScale = 1.02f),
        border = CardDefaults.border(
            focusedBorder = Border(
                border = BorderStroke(2.dp, CineNovaColors.FocusRing),
                shape = RoundedCornerShape(14.dp)
            )
        ),
        colors = CardDefaults.colors(
            containerColor = CineNovaColors.SurfaceDark,
            focusedContainerColor = CineNovaColors.SurfaceElevated
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(196.dp)
                    .height(110.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(CineNovaColors.SurfaceElevated),
                contentAlignment = Alignment.Center
            ) {
                val stillUrl = TmdbImageHelper.stillUrl(episode.stillPath)
                if (stillUrl != null) {
                    AsyncImage(
                        model = stillUrl,
                        contentDescription = episode.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.65f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Play Episode",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(18.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${episode.episodeNumber}. ${episode.name}",
                    color = CineNovaColors.TextPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    episode.runtimeMinutes?.let {
                        Text(text = "${it}m", color = CineNovaColors.TextSecondary, fontSize = 13.sp)
                    }
                    episode.airDate?.let {
                        Text(text = it, color = CineNovaColors.TextSecondary, fontSize = 13.sp)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = episode.overview.ifBlank { "No episode description available." },
                    color = CineNovaColors.TextSecondary,
                    fontSize = 14.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
