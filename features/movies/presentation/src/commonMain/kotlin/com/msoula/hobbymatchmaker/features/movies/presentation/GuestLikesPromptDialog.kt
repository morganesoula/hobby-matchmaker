package com.msoula.hobbymatchmaker.features.movies.presentation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.msoula.hobbymatchmaker.core.design.Res
import com.msoula.hobbymatchmaker.core.design.atoms.PrimaryAlertDialog
import com.msoula.hobbymatchmaker.core.design.guest_likes_prompt_discard
import com.msoula.hobbymatchmaker.core.design.guest_likes_prompt_keep
import com.msoula.hobbymatchmaker.core.design.guest_likes_prompt_message
import com.msoula.hobbymatchmaker.core.design.guest_likes_prompt_title
import com.msoula.hobbymatchmaker.features.movies.presentation.models.GuestLikesPromptUiModel
import com.msoula.hobbymatchmaker.features.movies.presentation.models.MovieEventModel
import org.jetbrains.compose.resources.stringResource

/** Asks a former guest whether the favorites liked on this device should join their new account. */
@Composable
fun GuestLikesPromptDialog(
    prompt: GuestLikesPromptUiModel,
    onEvent: (MovieEventModel) -> Unit
) {
    PrimaryAlertDialog(
        paddingValues = PaddingValues(),
        title = stringResource(Res.string.guest_likes_prompt_title),
        confirmButtonText = stringResource(Res.string.guest_likes_prompt_keep),
        cancelButtonText = stringResource(Res.string.guest_likes_prompt_discard),
        isEnabled = !prompt.isResolving,
        isLoading = prompt.isResolving,
        onCancel = { if (!prompt.isResolving) onEvent(MovieEventModel.OnDiscardGuestLikes) },
        // A choice is required: tapping outside must not skip it
        onDismiss = {},
        onConfirm = { onEvent(MovieEventModel.OnKeepGuestLikes) }
    ) {
        Text(text = stringResource(Res.string.guest_likes_prompt_message, prompt.count))
    }
}
