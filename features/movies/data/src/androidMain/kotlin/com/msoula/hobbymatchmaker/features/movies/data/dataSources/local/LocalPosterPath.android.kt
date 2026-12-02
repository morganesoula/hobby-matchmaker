package com.msoula.hobbymatchmaker.features.movies.data.dataSources.local

internal actual fun resolveLocalPosterPath(storedPath: String?): String? =
    storedPath?.takeIf { it.isNotBlank() }
