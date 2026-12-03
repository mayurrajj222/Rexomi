package com.cinenova.tv.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import com.cinenova.tv.data.repository.TmdbRepository
import com.cinenova.tv.domain.model.Genre
import com.cinenova.tv.domain.model.MediaItem
import com.cinenova.tv.domain.model.MediaType
import com.cinenova.tv.ui.components.EmptyStateView
import com.cinenova.tv.ui.components.ErrorView
import com.cinenova.tv.ui.components.LoadingView
import com.cinenova.tv.ui.components.MediaPosterCard
import com.cinenova.tv.ui.theme.CineNovaColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class SortOption(val label: String, val apiValue: String) {
    POPULARITY("Most Popular", "popularity.desc"),
    RATING("Top Rated", "vote_average.desc"),
    NEWEST("Release Date", "primary_release_date.desc")
}

@Composable
fun DiscoveryScreen(
    tmdbRepository: TmdbRepository,
    initialMediaType: MediaType? = null,
    initialGenreId: Int? = null,
    showSearchBar: Boolean = true,
    screenTitle: String = "Discover",
    onMediaClick: (MediaItem) -> Unit
) {
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var selectedType by remember(initialMediaType) { mutableStateOf(initialMediaType) }
    var selectedGenreId by remember(initialGenreId) { mutableStateOf(initialGenreId) }
    var selectedSort by remember { mutableStateOf(SortOption.POPULARITY) }
    var selectedYear by remember { mutableStateOf<Int?>(null) }

    var genres by remember { mutableStateOf<List<Genre>>(emptyList()) }
    var results by remember { mutableStateOf<List<MediaItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        tmdbRepository.getAllGenres().onSuccess { genres = it }
    }

    suspend fun fetchResults() {
        isLoading = true
        errorMsg = null
        val res = if (query.isNotBlank()) {
            tmdbRepository.searchMulti(query).map { list ->
                list.filter { item ->
                    (selectedType == null || item.mediaType == selectedType) &&
                        (selectedGenreId == null || item.genreIds.contains(selectedGenreId)) &&
                        (selectedYear == null || item.releaseDate?.startsWith(selectedYear.toString()) == true)
                }
            }
        } else {
            tmdbRepository.discover(
                mediaType = selectedType,
                genreId = selectedGenreId,
                sortBy = selectedSort.apiValue,
                year = selectedYear
            )
        }
        res.onSuccess {
            results = it
            isLoading = false
        }.onFailure {
            errorMsg = it.localizedMessage ?: "Failed to load results"
            isLoading = false
        }
    }

    LaunchedEffect(query, selectedType, selectedGenreId, selectedSort, selectedYear) {
        if (query.isNotBlank()) delay(350)
        fetchResults()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CineNovaColors.ObsidianBg)
            .padding(top = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 48.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = screenTitle,
                color = CineNovaColors.TextPrimary,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            if (showSearchBar) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = {
                        Text("Search movies, shows...", color = CineNovaColors.TextMuted)
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = CineNovaColors.TextSecondary
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Clear",
                                    tint = CineNovaColors.TextSecondary
                                )
                            }
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { scope.launch { fetchResults() } }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = CineNovaColors.TextPrimary,
                        unfocusedTextColor = CineNovaColors.TextPrimary,
                        focusedBorderColor = CineNovaColors.CrimsonPrimary,
                        unfocusedBorderColor = CineNovaColors.BorderSubtle,
                        focusedContainerColor = CineNovaColors.SurfaceDark,
                        unfocusedContainerColor = CineNovaColors.SurfaceDark
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.width(420.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Filter row: Type + Sort + Year
        LazyRow(
            contentPadding = PaddingValues(horizontal = 48.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                FilterChipButton(
                    label = "All",
                    selected = selectedType == null,
                    onClick = { selectedType = null }
                )
            }
            item {
                FilterChipButton(
                    label = "Movies",
                    selected = selectedType == MediaType.MOVIE,
                    onClick = { selectedType = MediaType.MOVIE }
                )
            }
            item {
                FilterChipButton(
                    label = "TV Shows",
                    selected = selectedType == MediaType.TV,
                    onClick = { selectedType = MediaType.TV }
                )
            }

            item { Spacer(modifier = Modifier.width(8.dp)) }

            items(SortOption.entries) { sort ->
                FilterChipButton(
                    label = sort.label,
                    selected = selectedSort == sort,
                    onClick = { selectedSort = sort }
                )
            }

            item { Spacer(modifier = Modifier.width(8.dp)) }

            val years = listOf(null, 2026, 2025, 2024, 2023, 2022)
            items(years) { yr ->
                FilterChipButton(
                    label = yr?.toString() ?: "All Years",
                    selected = selectedYear == yr,
                    onClick = { selectedYear = yr }
                )
            }
        }

        if (genres.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 48.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChipButton(
                        label = "All Genres",
                        selected = selectedGenreId == null,
                        onClick = { selectedGenreId = null }
                    )
                }
                items(genres, key = { it.id }) { genre ->
                    FilterChipButton(
                        label = genre.name,
                        selected = selectedGenreId == genre.id,
                        onClick = {
                            selectedGenreId = if (selectedGenreId == genre.id) null else genre.id
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when {
            isLoading -> LoadingView("Searching catalog...")
            errorMsg != null -> ErrorView(
                message = errorMsg ?: "Error",
                onRetry = { scope.launch { fetchResults() } }
            )
            results.isEmpty() -> EmptyStateView(
                title = "No titles found",
                subtitle = "Try adjusting your search query or filters"
            )
            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 156.dp),
                    contentPadding = PaddingValues(horizontal = 48.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(results, key = { "${it.mediaType}_${it.id}" }) { item ->
                        MediaPosterCard(
                            item = item,
                            onClick = { onMediaClick(item) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun FilterChipButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(20.dp)),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = if (selected) CineNovaColors.CrimsonPrimary else CineNovaColors.SurfaceDark,
            focusedContainerColor = if (selected) CineNovaColors.CrimsonPrimary else CineNovaColors.SurfaceElevated
        ),
        border = ClickableSurfaceDefaults.border(
            border = Border(
                border = BorderStroke(1.dp, if (selected) CineNovaColors.CrimsonPrimary else CineNovaColors.BorderSubtle),
                shape = RoundedCornerShape(20.dp)
            ),
            focusedBorder = Border(
                border = BorderStroke(2.dp, CineNovaColors.FocusRing),
                shape = RoundedCornerShape(20.dp)
            )
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.05f)
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}
