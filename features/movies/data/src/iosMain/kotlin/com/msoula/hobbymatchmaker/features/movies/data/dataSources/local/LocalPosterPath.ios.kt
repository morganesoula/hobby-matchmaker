package com.msoula.hobbymatchmaker.features.movies.data.dataSources.local

import platform.Foundation.NSCachesDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Foundation.NSUserDomainMask

internal const val POSTERS_DIRECTORY = "Images"

// The app container path changes on reinstall or update, and iOS can purge Caches:
// only the file name of a stored path can be trusted.
internal actual fun resolveLocalPosterPath(storedPath: String?): String? {
    val fileName = storedPath?.substringAfterLast('/')?.takeIf { it.isNotBlank() } ?: return null
    val fileManager = NSFileManager.defaultManager
    val cachesUrl = fileManager.URLsForDirectory(NSCachesDirectory, NSUserDomainMask)
        .firstOrNull() as? NSURL ?: return null
    val fileUrl = cachesUrl
        .URLByAppendingPathComponent(POSTERS_DIRECTORY, isDirectory = true)
        ?.URLByAppendingPathComponent(fileName, isDirectory = false)
        ?: return null
    val path = fileUrl.path ?: return null

    return if (fileManager.fileExistsAtPath(path)) fileUrl.absoluteString else null
}
