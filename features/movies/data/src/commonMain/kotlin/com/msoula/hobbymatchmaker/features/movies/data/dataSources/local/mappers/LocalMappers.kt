package com.msoula.hobbymatchmaker.features.movies.data.dataSources.local.mappers

import com.msoula.hobbymatchmaker.core.database.Movie
import com.msoula.hobbymatchmaker.core.database.models.FavoriteMovieDataEntity
import com.msoula.hobbymatchmaker.features.movies.data.dataSources.local.resolveLocalPosterPath
import com.msoula.hobbymatchmaker.features.movies.data.dataSources.local.models.FavoriteMovieLocalDataModel
import com.msoula.hobbymatchmaker.features.movies.data.dataSources.local.models.MovieLocalDataModel
import com.msoula.hobbymatchmaker.features.movies.domain.models.FavoriteMovieDomainModel
import com.msoula.hobbymatchmaker.features.movies.domain.models.MovieDomainModel

fun Movie.toMovieDataModel(): MovieLocalDataModel =
    MovieLocalDataModel(
        id = this.movieId,
        title = this.title ?: MovieLocalDataModel.Initial.title,
        overview = this.synopsis ?: "",
        localPoster = resolveLocalPosterPath(this.localCoverFilePath),
        remotePoster = this.posterFileName ?: MovieLocalDataModel.Initial.remotePoster,
        releaseDate = this.releaseDate ?: "",
        genres = this.genres?.split(",") ?: emptyList(),
        isFavorite = this.isFavorite == 1L,
        isSeen = this.isSeen == 1L,
        popularity = this.popularity,
        status = this.status,
        videoKey = this.videoKey,
        duration = this.duration,
        note = this.note
    )

fun MovieLocalDataModel.toMovie(): Movie =
    Movie(
        movieId = this.id,
        title = this.title,
        posterFileName = this.remotePoster,
        localCoverFilePath = this.localPoster,
        synopsis = this.overview,
        // Null when unknown: the upsert then keeps what the movie detail saved (COALESCE).
        // The movies list never sends them, so "" would wipe them on every list refresh.
        releaseDate = this.releaseDate.takeIf { it.isNotBlank() },
        genres = this.genres.takeIf { it.isNotEmpty() }?.joinToString(","),
        isFavorite = if (this.isFavorite) 1L else 0L,
        isSeen = if (this.isSeen) 1L else 0L,
        popularity = this.popularity,
        status = this.status,
        videoKey = this.videoKey,
        duration = this.duration,
        note = this.note,
        has_cast = 0L,
        favoritedAt = null
    )

fun MovieLocalDataModel.toMovieDomainModel(): MovieDomainModel =
    MovieDomainModel(
        id = this.id,
        title = this.title,
        coverFileName = this.remotePoster,
        localCoverFilePath = this.localPoster ?: MovieDomainModel.Initial.localCoverFilePath,
        isFavorite = this.isFavorite,
        isSeen = this.isSeen,
        overview = this.overview.orEmpty(),
        note = this.note ?: MovieDomainModel.Initial.note
    )

fun FavoriteMovieDataEntity.toFavoriteMovieDataModel(): FavoriteMovieLocalDataModel =
    FavoriteMovieLocalDataModel(
        id = this.id,
        title = this.title,
        posterPath = resolveLocalPosterPath(this.posterLocalPath)
            ?: remotePosterUrl(this.posterFileName),
        releaseDate = this.releaseDate
    )

private fun remotePosterUrl(posterFileName: String): String = when {
    posterFileName.startsWith("/") -> "https://image.tmdb.org/t/p/w500$posterFileName"
    posterFileName.startsWith("http") -> posterFileName
    else -> ""
}

fun FavoriteMovieLocalDataModel.toFavoriteMovieDomainModel(): FavoriteMovieDomainModel =
    FavoriteMovieDomainModel(
        id = this.id,
        title = this.title,
        releaseDate = this.releaseDate,
        posterPath = this.posterPath,
        isShared = false
    )
