package com.msoula.hobbymatchmaker.features.movies.domain.useCases

import com.msoula.hobbymatchmaker.core.authentication.domain.models.AuthState
import com.msoula.hobbymatchmaker.core.authentication.domain.repositories.AuthenticationRepository
import com.msoula.hobbymatchmaker.core.common.AppError
import com.msoula.hobbymatchmaker.core.common.AppResult
import com.msoula.hobbymatchmaker.core.common.flatMap
import com.msoula.hobbymatchmaker.features.movies.domain.repositories.MovieRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

/**
 * Adds the favorites liked on this device as a guest to the account that was just created or signed in.
 * They are added to the account's favorites, never replacing the ones it already has.
 */
class KeepGuestLikesUseCase(
    private val movieRepository: MovieRepository,
    private val authenticationRepository: AuthenticationRepository,
    private val dispatcher: CoroutineDispatcher
) {
    suspend operator fun invoke(): AppResult<Unit, AppError> = withContext(dispatcher) {
        val uid = when (val auth = authenticationRepository.fetchUserInfo()) {
            is AppResult.Failure -> return@withContext AppResult.Failure(auth.error)
            is AppResult.Success -> (auth.data as? AuthState.Authenticated)?.user?.uid
                ?: return@withContext AppResult.Failure(AppError.Authentication.InvalidCredentials)
        }

        movieRepository.getFavoriteLocalMovieIds().flatMap { ids ->
            if (ids.isEmpty()) AppResult.Success(Unit) else movieRepository.addFavoritesRemote(uid, ids)
        }
    }
}
