package com.cinenova.tv.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.cinenova.tv.data.repository.ProfileRepository
import com.cinenova.tv.domain.model.MediaItem
import com.cinenova.tv.domain.model.WatchProgress
import com.cinenova.tv.ui.components.ContinueWatchingCard
import com.cinenova.tv.ui.components.EmptyStateView
import com.cinenova.tv.ui.components.MediaPosterCard
import com.cinenova.tv.ui.theme.CineNovaColors

@Composable
fun MyListScreen(
    profileId: Long,
    profileName: String,
    profileRepository: ProfileRepository,
    onMediaClick: (MediaItem) -> Unit,
    onResumeProgress: (WatchProgress) -> Unit
) {
    val watchlist by profileRepository.observeWatchlist(profileId).collectAsState(initial = emptyList())
    val continueWatching by profileRepository.observeContinueWatching(profileId).collectAsState(initial = emptyList())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CineNovaColors.ObsidianBg)
            .padding(top = 12.dp)
    ) {
        Text(
            text = "$profileName's List",
            color = CineNovaColors.TextPrimary,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 48.dp)
        )

        if (continueWatching.isNotEmpty()) {
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "Continue Watching",
                color = CineNovaColors.TextSecondary,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 48.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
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

        Spacer(modifier = Modifier.height(22.dp))
        Text(
            text = "Saved Watchlist",
            color = CineNovaColors.TextSecondary,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 48.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))

        if (watchlist.isEmpty()) {
            EmptyStateView(
                title = "Your watchlist is empty",
                subtitle = "Open any movie or TV show and select '+ My List' to save it here."
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 156.dp),
                contentPadding = PaddingValues(horizontal = 48.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(watchlist, key = { "${it.mediaType}_${it.id}" }) { item ->
                    MediaPosterCard(
                        item = item,
                        onClick = { onMediaClick(item) }
                    )
                }
            }
        }
    }
}
