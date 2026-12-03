package com.msoula.hobbymatchmaker.core.design.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import com.msoula.hobbymatchmaker.core.design.theme.WindowWidth

/** Current window width, updated on rotation. */
@Composable
internal expect fun windowWidth(): Dp

/** True on a wide window (phone in landscape, unfolded foldable, tablet): layouts can use two panes. */
@Composable
fun isWideWindow(): Boolean = windowWidth() >= WindowWidth.Medium
