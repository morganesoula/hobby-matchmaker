package com.msoula.hobbymatchmaker.core.design.templates

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import com.msoula.hobbymatchmaker.core.design.atoms.SpacerHeight16
import com.msoula.hobbymatchmaker.core.design.theme.CustomSize
import com.msoula.hobbymatchmaker.core.design.theme.WindowWidth

/**
 * Hub screen: recent matches take 1/3 of the space, favorite movies the remaining 2/3.
 * When there are no recent matches, both sections share the screen equally so the invitation
 * card has room to breathe.
 * On a wide window (landscape, unfolded foldable, tablet) the two sections sit side by side,
 * recent matches first; otherwise they are stacked.
 */
@Composable
fun HubLayout(
    modifier: Modifier = Modifier,
    isRecentMatchesEmpty: Boolean = false,
    hubRecentMatches: @Composable () -> Unit,
    hubFavoriteMovies: @Composable () -> Unit
) {
    val windowWidth = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() }
    val favoriteMoviesWeight = if (isRecentMatchesEmpty) 1f else 2f

    if (windowWidth >= WindowWidth.Medium) {
        Row(
            modifier = modifier
                .fillMaxSize()
                .padding(top = CustomSize.Sixteen)
        ) {
            Box(modifier = Modifier.fillMaxHeight().weight(1f)) {
                hubRecentMatches()
            }
            Spacer(modifier = Modifier.width(CustomSize.Sixteen))
            Box(modifier = Modifier.fillMaxHeight().weight(favoriteMoviesWeight)) {
                hubFavoriteMovies()
            }
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(top = CustomSize.Sixteen)
        ) {
            Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                hubRecentMatches()
            }
            SpacerHeight16()
            Box(modifier = Modifier.fillMaxWidth().weight(favoriteMoviesWeight)) {
                hubFavoriteMovies()
            }
        }
    }
}
