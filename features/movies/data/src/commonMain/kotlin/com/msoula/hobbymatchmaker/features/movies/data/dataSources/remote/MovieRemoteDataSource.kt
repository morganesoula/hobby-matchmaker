package com.msoula.hobbymatchmaker.features.movies.data.dataSources.remote

import com.msoula.hobbymatchmaker.core.common.AppError
import com.msoula.hobbymatchmaker.core.common.AppResult
import com.msoula.hobbymatchmaker.features.movies.data.dataSources.remote.models.MovieRemoteDataModel
import com.msoula.hobbymatchmaker.features.movies.data.dataSources.remote.models.PaginatedMovieResult

interface MovieRemoteDataSource {
    suspend fun refreshMovies(language: String): AppResult<List<MovieRemoteDataModel>, AppError>
    suspend fun fetchMoviesPage(
        language: String,
        page: Int
    ): AppResult<PaginatedMovieResult, AppError>

    suspend fun updateUserFavoriteMovieList(uuidUser: String, movieId: Long, isFavorite: Boolean):
        AppResult<Unit, AppError>

    suspend fun setUserFavoriteMovies(uid: String, ids: List<Long>): AppResult<Unit, AppError>

    /** Adds [ids] to the user's favorites without touching the ones already there. */
    suspend fun addUserFavoriteMovies(uid: String, ids: List<Long>): AppResult<Unit, AppError>
}
