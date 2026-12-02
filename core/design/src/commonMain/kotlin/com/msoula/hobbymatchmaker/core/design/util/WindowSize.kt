package com.msoula.hobbymatchmaker.core.design.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import com.msoula.hobbymatchmaker.core.design.theme.WindowWidth

/** True on a wide window (phone in landscape, unfolded foldable, tablet): layouts can use two panes. */
@Composable
fun isWideWindow(): Boolean {
    val windowWidth = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() }
    return windowWidth >= WindowWidth.Medium
}
