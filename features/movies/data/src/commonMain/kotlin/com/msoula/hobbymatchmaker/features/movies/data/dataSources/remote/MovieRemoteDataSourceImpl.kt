package com.msoula.hobbymatchmaker.features.movies.data.dataSources.remote

import com.msoula.hobbymatchmaker.core.common.AppError
import com.msoula.hobbymatchmaker.core.common.AppResult
import com.msoula.hobbymatchmaker.core.common.DispatcherProvider
import com.msoula.hobbymatchmaker.core.common.Logger
import com.msoula.hobbymatchmaker.core.common.NetworkConnectivityChecker
import com.msoula.hobbymatchmaker.core.common.data.FIRESTORE_USERS_COLLECTION
import com.msoula.hobbymatchmaker.core.common.mapSuccess
import com.msoula.hobbymatchmaker.core.common.onFailure
import com.msoula.hobbymatchmaker.core.common.safeFirebaseCall
import com.msoula.hobbymatchmaker.core.common.safeNetworkCall
import com.msoula.hobbymatchmaker.features.movies.data.dataSources.remote.models.MovieRemoteDataModel
import com.msoula.hobbymatchmaker.features.movies.data.dataSources.remote.models.PaginatedMovieResult
import com.msoula.hobbymatchmaker.features.movies.data.dataSources.remote.services.TMDBKtorService
import dev.gitlive.firebase.firestore.FieldValue
import dev.gitlive.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MovieRemoteDataSourceImpl(
    private val firestore: FirebaseFirestore,
    private val tmdbKtorService: TMDBKtorService,
    private val connectivityChecker: NetworkConnectivityChecker,
    dispatcherProvider: DispatcherProvider
) : MovieRemoteDataSource {

    // Outlives the screen that liked the movie, so a write queued offline is not tied to it
    private val pendingWritesScope = dispatcherProvider.createScope()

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
    ): AppResult<Unit, AppError> {
        val userDocument = firestore.collection(FIRESTORE_USERS_COLLECTION).document(uuidUser)
        val favoriteUpdate = mapOf(
            "movies" to if (isFavorite) FieldValue.arrayUnion(movieId) else FieldValue.arrayRemove(movieId)
        )

        if (connectivityChecker.hasActiveConnection()) {
            return safeFirebaseCall { userDocument.set(favoriteUpdate, merge = true) }
        }

        // Offline: Firestore keeps the write on the device and sends it once the network is back, even after a
        // restart, so an offline unlike is not undone by the favorites reconcile. Its completion only comes from
        // the server, so the caller does not wait for it
        pendingWritesScope.launch {
            safeFirebaseCall { userDocument.set(favoriteUpdate, merge = true) }
                .onFailure { Logger.w("Queued favorite write failed: $it") }
        }
        return AppResult.Success(Unit)
    }

    override suspend fun getUserFavoriteMovies(uid: String): AppResult<List<Long>, AppError> =
        safeNetworkCall(connectivityChecker) {
            val snapshot = firestore
                .collection(FIRESTORE_USERS_COLLECTION)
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
                .collection(FIRESTORE_USERS_COLLECTION)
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
