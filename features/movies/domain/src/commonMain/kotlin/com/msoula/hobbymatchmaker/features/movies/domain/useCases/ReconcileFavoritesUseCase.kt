package com.msoula.hobbymatchmaker.features.movies.domain.useCases

import com.msoula.hobbymatchmaker.core.authentication.domain.models.AuthState
import com.msoula.hobbymatchmaker.core.authentication.domain.repositories.AuthenticationRepository
import com.msoula.hobbymatchmaker.core.common.AppResult
import com.msoula.hobbymatchmaker.core.common.Logger
import com.msoula.hobbymatchmaker.features.movies.domain.repositories.MovieRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

/**
 * Brings the device and the account back in line without ever erasing the account's likes:
 * the remote likes are restored locally, and only the local likes missing remotely are pushed (arrayUnion).
 * A remote like whose movie is not cached on the device yet is restored on a later run, once the movie is loaded.
 */
class ReconcileFavoritesUseCase(
    private val movieRepository: MovieRepository,
    private val authenticationRepository: AuthenticationRepository,
    private val dispatcher: CoroutineDispatcher
) {
    suspend operator fun invoke() = withContext(dispatcher) {
        val uid = when (val auth = authenticationRepository.fetchUserInfo()) {
            is AppResult.Failure -> {
                Logger.w("Auth state fetch failed: ${auth.error}")
                return@withContext
            }

            is AppResult.Success -> when (val data = auth.data) {
                AuthState.SignedOut -> return@withContext
                is AuthState.Authenticated -> data.user.uid
            }
        }

        // Without the remote likes we cannot compare: do nothing rather than risk overwriting them
        val remoteIds = when (val remote = movieRepository.getFavoritesRemote(uid)) {
            is AppResult.Failure -> {
                Logger.w("Skip favorites reconcile, remote read failed: ${remote.error}")
                return@withContext
            }

            is AppResult.Success -> remote.data
        }

        val localIds = when (val local = movieRepository.getFavoriteLocalMovieIds()) {
            is AppResult.Failure -> {
                Logger.w("Skip favorites reconcile, local read failed: ${local.error}")
                return@withContext
            }

            is AppResult.Success -> local.data
        }

        (remoteIds - localIds.toSet()).forEach { id ->
            movieRepository.updateMovieFavoriteLocal(id, isFavorite = true)
        }

        val missingRemotely = localIds - remoteIds.toSet()
        if (missingRemotely.isNotEmpty()) {
            when (val push = movieRepository.addFavoritesRemote(uid, missingRemotely)) {
                is AppResult.Failure -> Logger.w("Favorites push failed, will retry later: ${push.error}")
                is AppResult.Success -> Unit
            }
        }
    }
}
