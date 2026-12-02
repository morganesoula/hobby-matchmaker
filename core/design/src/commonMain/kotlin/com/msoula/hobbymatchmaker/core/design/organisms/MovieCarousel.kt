package com.msoula.hobbymatchmaker.core.design.organisms

import com.msoula.hobbymatchmaker.core.design.theme.CardSize
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.msoula.hobbymatchmaker.core.common.isIosPlatform
import com.msoula.hobbymatchmaker.core.design.atoms.LoadMoreDataIndicator
import com.msoula.hobbymatchmaker.core.design.models.MovieCarouselItem
import com.msoula.hobbymatchmaker.core.design.molecules.MovieCard
import com.msoula.hobbymatchmaker.core.design.theme.CustomSize
import kotlinx.collections.immutable.ImmutableList

// Width / height of a movie poster card
private const val MoviePosterAspectRatio = 2f / 3f

@Composable
fun MovieCarousel(
    modifier: Modifier = Modifier,
    padding: PaddingValues,
    movies: ImmutableList<MovieCarouselItem>,
    isLoadingMore: Boolean = false,
    hasMorePages: Boolean = true,
    onLoadMore: () -> Unit = {},
    onMovieSingleTap: (movieId: Long, overview: String) -> Unit,
    onMovieDoubleTap: (id: Long) -> Unit
) {
    val listState = rememberLazyListState()
    val topPadding = if (isIosPlatform()) CustomSize.Eight else padding.calculateTopPadding()

    val shouldLoadMore by remember(hasMorePages, isLoadingMore) {
        derivedStateOf {
            val lastVisibleIndex = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
            val totalItems = listState.layoutInfo.totalItemsCount
            lastVisibleIndex?.let {
                it >= totalItems - 3 && hasMorePages && !isLoadingMore && totalItems > 0
            }
        }
    }

    val currentOnLoadMore by rememberUpdatedState(onLoadMore)
    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore == true) currentOnLoadMore()
    }

    // Measured once above the list: a short carousel (phone in landscape) makes narrow cards
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            // The screen already pads its content with the scaffold padding: only the top is adjusted here
            .padding(top = topPadding),
        contentAlignment = Alignment.Center
    ) {
        val isCompactCard = maxHeight * MoviePosterAspectRatio < CardSize.Width200

        LazyRow(
            contentPadding = PaddingValues(start = CustomSize.Eight),
            verticalAlignment = Alignment.CenterVertically,
            state = listState
        ) {
            itemsIndexed(movies, key = { _, movie -> movie.id }) { index, currentMovie ->
                MovieCard(
                    movieId = currentMovie.id,
                    title = currentMovie.title,
                    overview = currentMovie.overview,
                    posterFilePath = currentMovie.coverFilePath,
                    voteAverage = currentMovie.note,
                    isFavorite = currentMovie.isFavorite,
                    onDoubleTap = onMovieDoubleTap,
                    onSingleTap = onMovieSingleTap,
                    state = listState,
                    index = index,
                    isCompact = isCompactCard
                )
            }

            if (hasMorePages) {
                item(key = "load_more_indicator") {
                    LoadMoreDataIndicator(
                        isLoading = isLoadingMore,
                        onLoadMore = onLoadMore
                    )
                }
            }
        }
    }
}
