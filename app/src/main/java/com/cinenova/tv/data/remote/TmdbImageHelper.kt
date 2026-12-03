package com.cinenova.tv.data.remote

import com.cinenova.tv.BuildConfig

object TmdbImageHelper {
    fun posterUrl(path: String?, size: String = "w500"): String? =
        path?.takeIf { it.isNotBlank() }?.let { "${BuildConfig.TMDB_IMAGE_BASE_URL}$size$it" }

    fun backdropUrl(path: String?, size: String = "w1280"): String? =
        path?.takeIf { it.isNotBlank() }?.let { "${BuildConfig.TMDB_IMAGE_BASE_URL}$size$it" }

    fun profileUrl(path: String?, size: String = "w185"): String? =
        path?.takeIf { it.isNotBlank() }?.let { "${BuildConfig.TMDB_IMAGE_BASE_URL}$size$it" }

    fun stillUrl(path: String?, size: String = "w500"): String? =
        path?.takeIf { it.isNotBlank() }?.let { "${BuildConfig.TMDB_IMAGE_BASE_URL}$size$it" }
}
