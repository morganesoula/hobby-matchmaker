package com.msoula.hobbymatchmaker.features.movies.data.dataSources.local

/** Returns a usable path for a poster saved on the device, or null when there is none. */
internal expect fun resolveLocalPosterPath(storedPath: String?): String?
