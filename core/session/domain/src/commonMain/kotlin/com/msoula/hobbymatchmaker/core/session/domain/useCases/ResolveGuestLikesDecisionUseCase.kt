package com.msoula.hobbymatchmaker.core.session.domain.useCases

import com.msoula.hobbymatchmaker.core.session.domain.repositories.SessionRepository

/** Marks the guest likes choice as made (kept, discarded, or nothing to decide). */
class ResolveGuestLikesDecisionUseCase(
    private val sessionRepository: SessionRepository
) {
    suspend operator fun invoke() = sessionRepository.setGuestLikesDecisionPending(false)
}
