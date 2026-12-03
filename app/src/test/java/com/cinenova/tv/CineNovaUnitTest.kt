package com.cinenova.tv

import com.cinenova.tv.data.remote.TmdbImageHelper
import com.cinenova.tv.domain.model.MediaType
import com.cinenova.tv.domain.model.WatchProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CineNovaUnitTest {

    @Test
    fun mediaTypeFromString_parsesCorrectly() {
        assertEquals(MediaType.TV, MediaType.fromString("tv"))
        assertEquals(MediaType.TV, MediaType.fromString("TV"))
        assertEquals(MediaType.MOVIE, MediaType.fromString("movie"))
        assertEquals(MediaType.MOVIE, MediaType.fromString(null))
    }

    @Test
    fun tmdbImageHelper_buildsUrlsAndHandlesNullOrBlank() {
        assertNull(TmdbImageHelper.posterUrl(null))
        assertNull(TmdbImageHelper.posterUrl("  "))
        assertEquals(
            "https://image.tmdb.org/t/p/w500/abc.jpg",
            TmdbImageHelper.posterUrl("/abc.jpg")
        )
        assertEquals(
            "https://image.tmdb.org/t/p/w1280/bg.jpg",
            TmdbImageHelper.backdropUrl("/bg.jpg")
        )
    }

    @Test
    fun watchProgress_calculatesFractionSafely() {
        val progress = WatchProgress(
            profileId = 1L,
            mediaId = 100,
            mediaType = MediaType.MOVIE,
            title = "Test",
            posterPath = null,
            backdropPath = null,
            positionMs = 15_000L,
            durationMs = 30_000L,
            updatedAt = 0L
        )
        assertEquals(0.5f, progress.progressFraction, 0.001f)

        val zeroDuration = progress.copy(durationMs = 0L)
        assertEquals(0.0f, zeroDuration.progressFraction, 0.001f)
    }
}
