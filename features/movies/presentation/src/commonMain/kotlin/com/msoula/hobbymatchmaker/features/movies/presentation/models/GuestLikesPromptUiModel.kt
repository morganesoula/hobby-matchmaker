package com.msoula.hobbymatchmaker.features.movies.presentation.models

/** The "keep your guest favorites?" question shown once, right after a guest got an account. */
data class GuestLikesPromptUiModel(
    val count: Int,
    val isResolving: Boolean = false
)
