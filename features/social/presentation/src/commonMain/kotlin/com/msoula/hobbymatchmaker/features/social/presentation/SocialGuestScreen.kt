package com.msoula.hobbymatchmaker.features.social.presentation

import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import com.msoula.hobbymatchmaker.core.common.isIosPlatform
import com.msoula.hobbymatchmaker.core.design.molecules.BackNavigationTopBar
import com.msoula.hobbymatchmaker.core.design.organisms.GenericProfileBackground
import com.msoula.hobbymatchmaker.core.design.templates.GuestSignUpPrompt

/** Guests have no social circle: they get the same sign-up prompt as the Profile screen. */
@Composable
fun SocialGuestContent(
    onBack: () -> Unit,
    onSignUp: () -> Unit
) {
    Scaffold(
        topBar = { BackNavigationTopBar(showBackArrow = isIosPlatform(), onBack = onBack) }
    ) { padding ->
        GenericProfileBackground(padding = padding) {
            GuestSignUpPrompt(onSignUp = onSignUp)
        }
    }
}
