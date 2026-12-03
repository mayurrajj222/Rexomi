package com.cinenova.tv.data.repository

import com.cinenova.tv.data.local.ProfileDao
import com.cinenova.tv.data.local.ProfileEntity
import com.cinenova.tv.data.local.WatchProgressDao
import com.cinenova.tv.data.local.WatchProgressEntity
import com.cinenova.tv.data.local.WatchlistDao
import com.cinenova.tv.data.local.WatchlistEntity
import com.cinenova.tv.domain.model.MediaItem
import com.cinenova.tv.domain.model.MediaType
import com.cinenova.tv.domain.model.Profile
import com.cinenova.tv.domain.model.WatchProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProfileRepository(
    private val profileDao: ProfileDao,
    private val watchlistDao: WatchlistDao,
    private val watchProgressDao: WatchProgressDao
) {
    fun observeProfiles(): Flow<List<Profile>> =
        profileDao.observeProfiles().map { list -> list.map { it.toDomain() } }

    suspend fun ensureDefaultProfileIfEmpty() {
        if (profileDao.getAllProfiles().isEmpty()) {
            profileDao.insertProfile(
                ProfileEntity(
                    name = "Cinephile",
                    avatarColorHex = 0xFFFF3D57,
                    avatarIconIndex = 0,
                    isKidsProfile = false
                )
            )
        }
    }

    suspend fun getProfileById(profileId: Long): Profile? =
        profileDao.getProfileById(profileId)?.toDomain()

    suspend fun createProfile(
        name: String,
        avatarColorHex: Long,
        avatarIconIndex: Int,
        isKidsProfile: Boolean = false
    ): Long {
        return profileDao.insertProfile(
            ProfileEntity(
                name = name.trim(),
                avatarColorHex = avatarColorHex,
                avatarIconIndex = avatarIconIndex,
                isKidsProfile = isKidsProfile
            )
        )
    }

    suspend fun deleteProfile(profileId: Long) {
        profileDao.deleteProfile(profileId)
    }

    fun observeWatchlist(profileId: Long): Flow<List<MediaItem>> =
        watchlistDao.observeWatchlist(profileId).map { list -> list.map { it.toMediaItem() } }

    fun observeIsInWatchlist(profileId: Long, mediaId: Int, mediaType: MediaType): Flow<Boolean> =
        watchlistDao.observeIsInWatchlist(profileId, mediaId, mediaType.apiValue)

    suspend fun toggleWatchlist(profileId: Long, item: MediaItem, currentlyInList: Boolean) {
        if (currentlyInList) {
            watchlistDao.removeFromWatchlist(profileId, item.id, item.mediaType.apiValue)
        } else {
            watchlistDao.addToWatchlist(
                WatchlistEntity(
                    profileId = profileId,
                    mediaId = item.id,
                    mediaType = item.mediaType.apiValue,
                    title = item.title,
                    overview = item.overview,
                    posterPath = item.posterPath,
                    backdropPath = item.backdropPath,
                    voteAverage = item.voteAverage,
                    releaseDate = item.releaseDate
                )
            )
        }
    }

    fun observeContinueWatching(profileId: Long): Flow<List<WatchProgress>> =
        watchProgressDao.observeContinueWatching(profileId).map { list ->
            list.map { it.toDomain() }
        }

    suspend fun getWatchProgress(profileId: Long, mediaId: Int, mediaType: MediaType): WatchProgress? =
        watchProgressDao.getProgress(profileId, mediaId, mediaType.apiValue)?.toDomain()

    suspend fun saveWatchProgress(progress: WatchProgress) {
        watchProgressDao.upsertProgress(
            WatchProgressEntity(
                profileId = progress.profileId,
                mediaId = progress.mediaId,
                mediaType = progress.mediaType.apiValue,
                title = progress.title,
                posterPath = progress.posterPath,
                backdropPath = progress.backdropPath,
                seasonNumber = progress.seasonNumber,
                episodeNumber = progress.episodeNumber,
                episodeTitle = progress.episodeTitle,
                positionMs = progress.positionMs,
                durationMs = progress.durationMs,
                updatedAt = progress.updatedAt
            )
        )
    }

    suspend fun removeWatchProgress(profileId: Long, mediaId: Int, mediaType: MediaType) {
        watchProgressDao.removeProgress(profileId, mediaId, mediaType.apiValue)
    }
}

private fun ProfileEntity.toDomain() = Profile(
    id = id,
    name = name,
    avatarColorHex = avatarColorHex,
    avatarIconIndex = avatarIconIndex,
    isKidsProfile = isKidsProfile
)

private fun WatchlistEntity.toMediaItem() = MediaItem(
    id = mediaId,
    mediaType = MediaType.fromString(mediaType),
    title = title,
    overview = overview,
    posterPath = posterPath,
    backdropPath = backdropPath,
    voteAverage = voteAverage,
    releaseDate = releaseDate
)

private fun WatchProgressEntity.toDomain() = WatchProgress(
    profileId = profileId,
    mediaId = mediaId,
    mediaType = MediaType.fromString(mediaType),
    title = title,
    posterPath = posterPath,
    backdropPath = backdropPath,
    seasonNumber = seasonNumber,
    episodeNumber = episodeNumber,
    episodeTitle = episodeTitle,
    positionMs = positionMs,
    durationMs = durationMs,
    updatedAt = updatedAt
)
