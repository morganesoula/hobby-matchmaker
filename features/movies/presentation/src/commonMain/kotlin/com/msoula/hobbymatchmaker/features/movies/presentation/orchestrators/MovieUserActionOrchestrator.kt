package com.msoula.hobbymatchmaker.features.movies.presentation.orchestrators

import com.msoula.hobbymatchmaker.core.authentication.domain.models.AuthState
import com.msoula.hobbymatchmaker.core.authentication.domain.useCases.FetchFirebaseUserInfoUseCase
import com.msoula.hobbymatchmaker.core.common.AppError
import com.msoula.hobbymatchmaker.core.common.AppResult
import com.msoula.hobbymatchmaker.core.common.flatMap
import com.msoula.hobbymatchmaker.core.common.mapSuccess
import com.msoula.hobbymatchmaker.core.session.domain.useCases.ObserveGuestLikesDecisionPendingUseCase
import com.msoula.hobbymatchmaker.core.session.domain.useCases.ResolveGuestLikesDecisionUseCase
import com.msoula.hobbymatchmaker.features.movies.domain.useCases.CheckMovieSynopsisValueUseCase
import com.msoula.hobbymatchmaker.features.movies.domain.useCases.DiscardGuestLikesUseCase
import com.msoula.hobbymatchmaker.features.movies.domain.useCases.KeepGuestLikesUseCase
import com.msoula.hobbymatchmaker.features.movies.domain.useCases.ObserveLikedMoviesCountUseCase
import com.msoula.hobbymatchmaker.features.movies.domain.useCases.SetMovieFavoriteUseCase
import com.msoula.hobbymatchmaker.features.social.domain.models.MovieMatchResult
import com.msoula.hobbymatchmaker.features.social.domain.useCases.CheckMovieMatchUseCase
import com.msoula.hobbymatchmaker.features.social.domain.useCases.GetUserAvatarUrlUseCase
import com.msoula.hobbymatchmaker.features.social.domain.useCases.SyncFavoriteToCircleUseCase

class MovieUserActionOrchestrator(
    private val setMovieFavoriteUseCase: SetMovieFavoriteUseCase,
    private val fetchFirebaseUserInfo: FetchFirebaseUserInfoUseCase,
    private val checkMovieSynopsisValueUseCase: CheckMovieSynopsisValueUseCase,
    private val checkMovieMatchUseCase: CheckMovieMatchUseCase,
    private val getUserAvatarUrlUseCase: GetUserAvatarUrlUseCase,
    private val syncFavoriteToCircleUseCase: SyncFavoriteToCircleUseCase,
    private val observeGuestLikesDecisionPendingUseCase: ObserveGuestLikesDecisionPendingUseCase,
    private val resolveGuestLikesDecisionUseCase: ResolveGuestLikesDecisionUseCase,
    private val observeLikedMoviesCountUseCase: ObserveLikedMoviesCountUseCase,
    private val keepGuestLikesUseCase: KeepGuestLikesUseCase,
    private val discardGuestLikesUseCase: DiscardGuestLikesUseCase
) {
    fun observeGuestLikesDecisionPending() = observeGuestLikesDecisionPendingUseCase()

    fun observeLikedMoviesCount() = observeLikedMoviesCountUseCase()

    suspend fun resolveGuestLikesDecision() = resolveGuestLikesDecisionUseCase()

    suspend fun keepGuestLikes(): AppResult<Unit, AppError> =
        keepGuestLikesUseCase().flatMap { resolveGuestLikesDecisionUseCase() }

    suspend fun discardGuestLikes(): AppResult<Unit, AppError> =
        discardGuestLikesUseCase().flatMap { resolveGuestLikesDecisionUseCase() }

    /**
     * Returns the signed-in uid, or null for a guest: the like is then saved on the device only
     * (a blank uid skips the remote write), with no circle sync and no match check.
     */
    suspend fun toggleFavoriteAndGetUid(
        movieId: Long,
        isFavorite: Boolean
    ): AppResult<String?, AppError> {
        return when (val authResult = fetchFirebaseUserInfo()) {
            is AppResult.Failure -> AppResult.Failure(authResult.error)
            is AppResult.Success -> {
                val uid = (authResult.data as? AuthState.Authenticated)?.user?.uid
                setMovieFavoriteUseCase(uid.orEmpty(), movieId, isFavorite).mapSuccess { uid }
            }
        }
    }

    suspend fun syncFavoriteToCircle(ownerUid: String, movieId: Long, isFavorite: Boolean) =
        syncFavoriteToCircleUseCase(ownerUid, movieId, isFavorite)

    suspend fun canAccessMovieDetail(movieId: Long): Boolean =
        when (val localResult = checkMovieSynopsisValueUseCase(movieId)) {
            is AppResult.Success -> localResult.data
            is AppResult.Failure -> false
        }

    suspend fun checkForMovieMatch(
        uid: String,
        movieId: Long
    ): AppResult<MovieMatchResult, AppError> = checkMovieMatchUseCase(
        uid, movieId
    )

    suspend fun getOwnerAvatarUrl(uid: String): String? {
        return when (val result = getUserAvatarUrlUseCase(uid)) {
            is AppResult.Success -> result.data
            is AppResult.Failure -> null
        }
    }
}
