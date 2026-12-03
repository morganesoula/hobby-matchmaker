package com.msoula.hobbymatchmaker.core.design.templates

import androidx.compose.runtime.Composable
import com.msoula.hobbymatchmaker.core.design.Res
import com.msoula.hobbymatchmaker.core.design.guest_build_circle_feature_description
import com.msoula.hobbymatchmaker.core.design.guest_build_circle_feature_title
import com.msoula.hobbymatchmaker.core.design.guest_discover_feature_description
import com.msoula.hobbymatchmaker.core.design.guest_discover_feature_title
import com.msoula.hobbymatchmaker.core.design.guest_header_description
import com.msoula.hobbymatchmaker.core.design.guest_header_title
import com.msoula.hobbymatchmaker.core.design.guest_redirect_description
import com.msoula.hobbymatchmaker.core.design.guest_redirect_sign_up_button_text
import com.msoula.hobbymatchmaker.core.design.guest_redirect_title
import com.msoula.hobbymatchmaker.core.design.guest_share_interests_feature_description
import com.msoula.hobbymatchmaker.core.design.guest_share_interests_feature_title
import com.msoula.hobbymatchmaker.core.design.icons.BootstrapPerson
import com.msoula.hobbymatchmaker.core.design.icons.HeroiconsSparkles
import com.msoula.hobbymatchmaker.core.design.icons.LucideFilm
import com.msoula.hobbymatchmaker.core.design.molecules.FeatureProfileCard
import com.msoula.hobbymatchmaker.core.design.molecules.FeatureProfileCardWithButton
import com.msoula.hobbymatchmaker.core.design.organisms.GuestProfileHeader
import org.jetbrains.compose.resources.stringResource

/**
 * The "create an account" screen shown to guests wherever a feature needs an account
 * (Profile, Social). Place it inside [com.msoula.hobbymatchmaker.core.design.organisms.GenericProfileBackground].
 */
@Composable
fun GuestSignUpPrompt(onSignUp: () -> Unit) {
    GuestProfileLayout(
        guestHeader = {
            GuestProfileHeader(
                icon = LucideFilm,
                titleHeader = stringResource(Res.string.guest_header_title),
                descriptionHeader = stringResource(Res.string.guest_header_description)
            )
        },
        guestDiscoverFeature = {
            FeatureProfileCard(
                icon = LucideFilm,
                titleFeature = stringResource(Res.string.guest_discover_feature_title),
                descriptionFeature = stringResource(Res.string.guest_discover_feature_description)
            )
        },
        guestBuildCircleFeature = {
            FeatureProfileCard(
                icon = BootstrapPerson,
                titleFeature = stringResource(Res.string.guest_build_circle_feature_title),
                descriptionFeature = stringResource(Res.string.guest_build_circle_feature_description)
            )
        },
        guestSharedInterestsFeature = {
            FeatureProfileCard(
                icon = HeroiconsSparkles,
                titleFeature = stringResource(Res.string.guest_share_interests_feature_title),
                descriptionFeature = stringResource(Res.string.guest_share_interests_feature_description)
            )
        },
        guestRedirectFeature = {
            FeatureProfileCardWithButton(
                titleFeature = stringResource(Res.string.guest_redirect_title),
                descriptionFeature = stringResource(Res.string.guest_redirect_description),
                buttonText = stringResource(Res.string.guest_redirect_sign_up_button_text),
                onClick = onSignUp
            )
        }
    )
}
