package com.msoula.hobbymatchmaker.features.moviedetail.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.msoula.hobbymatchmaker.core.common.isIosPlatform
import com.msoula.hobbymatchmaker.core.design.Res
import com.msoula.hobbymatchmaker.core.design.atoms.EmptyStateScreen
import com.msoula.hobbymatchmaker.core.design.atoms.ErrorStateScreen
import com.msoula.hobbymatchmaker.core.design.atoms.MovieDetailLoadingScreen
import com.msoula.hobbymatchmaker.core.design.atoms.StateContainer
import com.msoula.hobbymatchmaker.core.design.icons.MaterialIconsArrow_back
import com.msoula.hobbymatchmaker.core.design.icons.MaterialIconsMovie_filter
import com.msoula.hobbymatchmaker.core.design.models.Casting
import com.msoula.hobbymatchmaker.core.design.models.EmptyStateConfig
import com.msoula.hobbymatchmaker.core.design.no_data
import com.msoula.hobbymatchmaker.core.design.not_found
import com.msoula.hobbymatchmaker.core.design.organisms.ActorSection
import com.msoula.hobbymatchmaker.core.design.organisms.FriendSection
import com.msoula.hobbymatchmaker.core.design.organisms.MovieDetailInformation
import com.msoula.hobbymatchmaker.core.design.theme.IconSize
import com.msoula.hobbymatchmaker.core.design.util.NavigationDestination
import com.msoula.hobbymatchmaker.core.design.util.UIText
import com.msoula.hobbymatchmaker.core.design.util.UiState
import com.msoula.hobbymatchmaker.features.moviedetail.presentation.mappers.toProfileSocialMember
import com.msoula.hobbymatchmaker.features.moviedetail.presentation.models.MovieDetailUiEventModel
import com.msoula.hobbymatchmaker.features.moviedetail.presentation.models.MovieDetailUiModel
import com.msoula.hobbymatchmaker.features.moviedetail.presentation.models.VideoPlayerState
import kotlinx.collections.immutable.toImmutableList

@Composable
fun MovieDetailContent(
    movieDetailState: UiState<MovieDetailUiModel>,
    snackBarHostState: SnackbarHostState,
    videoPlayerState: VideoPlayerState,
    onVideoPlayerDismissed: () -> Unit,
    onNavigate: (NavigationDestination) -> Unit,
    retryObservation: () -> Unit,
    onEvent: (MovieDetailUiEventModel) -> Unit
) {
    Scaffold(
        snackbarHost = {
            SnackbarHost(
                hostState = snackBarHostState,
                snackbar = { data ->
                    Snackbar(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(text = data.visuals.message)
                    }
                }
            )
        },
    ) { padding ->
        // No top padding: the poster starts at the very top of the screen, under the status bar.
        Box(modifier = Modifier.fillMaxSize()) {
            StateContainer(
                state = movieDetailState,
                onLoading = {
                    Box(modifier = Modifier.padding(padding)) { MovieDetailLoadingScreen() }
                },
                onEmpty = {
                    Box(modifier = Modifier.padding(padding)) {
                        EmptyStateScreen(
                            config = EmptyStateConfig(
                                icon = MaterialIconsMovie_filter,
                                title = UIText.Resource(Res.string.no_data),
                                description = UIText.Resource(Res.string.not_found)
                            )
                        )
                    }
                },
                onError = { error, hint ->
                    Box(modifier = Modifier.padding(padding)) {
                        ErrorStateScreen(
                            error = error,
                            hint = hint,
                            onRetry = retryObservation
                        )
                    }
                },
                onSuccess = { movie ->
                    val movieWithCast = movie.takeIf { it.hasCast }

                    MovieDetailInformation(
                        padding = padding,
                        posterPath = movie.posterPath,
                        status = movie.status,
                        title = movie.title,
                        isFavorite = movie.isFavorite,
                        releaseDate = movie.releaseDate,
                        genres = movie.genre.toImmutableList(),
                        duration = movie.duration,
                        videoId = videoPlayerState.videoId,
                        movieId = movie.id,
                        isVideoUriKnown = videoPlayerState.videoId.isNotEmpty(),
                        overview = movie.synopsis,
                        filteredCast = Casting(movieWithCast?.cast?.associate { (name, role) -> name to role }
                            ?: emptyMap()),
                        isLoading = videoPlayerState.isLoading,
                        videoPlayerVisible = videoPlayerState.isVisible,
                        onVideoPlayerDismissed = onVideoPlayerDismissed,
                        onMovieDoubleTap = {
                            onEvent(
                                MovieDetailUiEventModel.OnMovieDoubleTap(it)
                            )
                        },
                        onPlayTrailerClicked = { localMovieId, localVideoUriKnown ->
                            onEvent(
                                MovieDetailUiEventModel.OnPlayMovieTrailerClicked(
                                    movieId = localMovieId,
                                    isVideoURIknown = localVideoUriKnown
                                )
                            )
                        },
                        actorSection = {
                            ActorSection(casting = Casting(movie.cast.associate { (name, role) -> name to role }))
                        },
                        friendSection = {
                            FriendSection(movie.sharedMembers.map { member -> member.toProfileSocialMember() }
                                .toImmutableList())
                        }
                    )
                }
            )

            // iOS has no system back gesture handler here: the arrow sits on top of the poster.
            if (isIosPlatform()) {
                MovieDetailBackButton(
                    onBack = { onNavigate(NavigationDestination.Movies) },
                    modifier = Modifier.align(Alignment.TopStart)
                )
            }
        }
    }
}

@Composable
internal fun MovieDetailBackButton(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onBack,
        modifier = modifier
            .statusBarsPadding()
            .padding(10.dp)
            .size(IconSize.FortyEight)
            .background(color = Color.Black.copy(alpha = 0.3f), shape = CircleShape)
    ) {
        Icon(
            imageVector = MaterialIconsArrow_back,
            contentDescription = "Back",
            tint = MaterialTheme.colorScheme.onSurface
        )
    }
}
