package com.msoula.hobbymatchmaker.core.design.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The activity handles rotation itself (configChanges in the manifest), so it isn't recreated:
 * the configuration is the value Android updates on each rotation.
 */
@Composable
internal actual fun windowWidth(): Dp = LocalConfiguration.current.screenWidthDp.dp
