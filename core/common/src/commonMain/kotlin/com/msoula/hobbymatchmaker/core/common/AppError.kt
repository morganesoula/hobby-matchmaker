package com.msoula.hobbymatchmaker.core.common

sealed interface AppError {
    sealed interface Network : AppError {
        data object Timeout : Network
        data object Unreachable : Network
        data object Canceled : Network
        data object Serialization : Network
        data class Http(val code: Int, val body: String? = null) : Network
        data class Unknown(val cause: Throwable? = null) : Network
    }

    sealed interface Domain : AppError {
        data object Unauthorized : Domain
        data object Forbidden : Domain
        data object NotFound : Domain
        data class Validation(val reason: String) : Domain
    }

    sealed interface Storage : AppError {
        data object WriteFailed : Storage
        data object ReadFailed : Storage
        data object Corrupted : Storage
    }

    sealed interface Authentication : AppError {
        data object AlreadyExists : Authentication
        data object AccountExistsWithDifferentProvider : Authentication
        data object Unknown : Authentication
        data object InvalidCredentials : Authentication
        data object RecentLoginRequired : Authentication

        // The user closed the provider's sign-in sheet: their choice, not an error to show
        data object Canceled : Authentication
    }

    sealed interface Profile : AppError {
        data object PseudoTaken : Profile
        data object PseudoMissing : Profile
    }

    sealed interface Social : AppError {
        data object InviteAlreadyPending : Social
        data object InviteAlreadyAccepted : Social
        data object InviteCooldown : Social
    }

    sealed interface External : AppError {
        data class Service(val provider: String, val message: String? = null) : External
    }
}
