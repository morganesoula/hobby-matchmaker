package com.msoula.hobbymatchmaker.features.movies.domain.useCases

import com.msoula.hobbymatchmaker.features.movies.domain.repositories.MovieRepository

/** Forgets the favorites liked on this device as a guest (the account keeps its own). */
class DiscardGuestLikesUseCase(
    private val movieRepository: MovieRepository
) {
    suspend operator fun invoke() = movieRepository.clearLocalFavorites()
}
