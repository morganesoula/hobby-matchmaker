package com.msoula.hobbymatchmaker.features.movies.data.dataSources.remote

import com.msoula.hobbymatchmaker.core.common.AppError
import com.msoula.hobbymatchmaker.core.common.AppResult
import com.msoula.hobbymatchmaker.core.common.data.FirestoreUsersCollection
import com.msoula.hobbymatchmaker.core.common.mapSuccess
import com.msoula.hobbymatchmaker.core.common.NetworkConnectivityChecker
import com.msoula.hobbymatchmaker.core.common.safeNetworkCall
import com.msoula.hobbymatchmaker.features.movies.data.dataSources.remote.models.MovieRemoteDataModel
import com.msoula.hobbymatchmaker.features.movies.data.dataSources.remote.models.PaginatedMovieResult
import com.msoula.hobbymatchmaker.features.movies.data.dataSources.remote.services.TMDBKtorService
import dev.gitlive.firebase.firestore.FieldValue
import dev.gitlive.firebase.firestore.FirebaseFirestore

class MovieRemoteDataSourceImpl(
    private val firestore: FirebaseFirestore,
    private val tmdbKtorService: TMDBKtorService,
    private val connectivityChecker: NetworkConnectivityChecker
) : MovieRemoteDataSource {

    override suspend fun refreshMovies(language: String): AppResult<List<MovieRemoteDataModel>, AppError> {
        val pages = listOf(1, 2, 3)
        val movies = mutableListOf<MovieRemoteDataModel>()

        for (page in pages) {
            when (val result = fetchMoviesByPage(language, page)) {
                is AppResult.Success -> movies.addAll(result.data)
                is AppResult.Failure -> return result
            }
        }

        return AppResult.Success(movies)
    }

    override suspend fun fetchMoviesPage(
        language: String,
        page: Int
    ): AppResult<PaginatedMovieResult, AppError> =
        tmdbKtorService.getMoviesByPopularityDesc(language, page)
            .mapSuccess { response ->
                PaginatedMovieResult(
                    movies = response.results ?: emptyList(),
                    currentPage = response.page ?: page,
                    totalPages = response.totalPages ?: 1,
                    hasMore = (response.page ?: page) < (response.totalPages ?: 1)
                )
            }

    override suspend fun updateUserFavoriteMovieList(
        uuidUser: String,
        movieId: Long,
        isFavorite: Boolean
    ): AppResult<Unit, AppError> = safeNetworkCall(connectivityChecker) {
        if (isFavorite) {
            firestore.collection(FirestoreUsersCollection).document(uuidUser)
                .set(mapOf("movies" to FieldValue.arrayUnion(movieId)), merge = true)
        } else {
            firestore.collection(FirestoreUsersCollection).document(uuidUser)
                .set(mapOf("movies" to FieldValue.arrayRemove(movieId)), merge = true)
        }
    }

    override suspend fun getUserFavoriteMovies(uid: String): AppResult<List<Long>, AppError> =
        safeNetworkCall(connectivityChecker) {
            val snapshot = firestore
                .collection(FirestoreUsersCollection)
                .document(uid)
                .get()

            if (snapshot.exists) snapshot.get<List<Long>?>("movies").orEmpty() else emptyList()
        }

    // arrayUnion only takes varargs
    @Suppress("SpreadOperator")
    override suspend fun addUserFavoriteMovies(
        uid: String,
        ids: List<Long>
    ): AppResult<Unit, AppError> =
        safeNetworkCall(connectivityChecker) {
            firestore
                .collection(FirestoreUsersCollection)
                .document(uid)
                .set(mapOf("movies" to FieldValue.arrayUnion(*ids.toTypedArray())), merge = true)
        }

    private suspend fun fetchMoviesByPage(
        language: String,
        page: Int
    ): AppResult<List<MovieRemoteDataModel>, AppError> =
        tmdbKtorService.getMoviesByPopularityDesc(language, page)
            .mapSuccess { response -> response.results ?: emptyList() }
}
