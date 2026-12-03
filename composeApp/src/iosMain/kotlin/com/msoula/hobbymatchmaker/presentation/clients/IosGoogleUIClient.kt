package com.msoula.hobbymatchmaker.presentation.clients

import com.msoula.hobbymatchmaker.core.common.AppError
import com.msoula.hobbymatchmaker.core.common.AppResult
import com.msoula.hobbymatchmaker.core.login.presentation.clients.GoogleUIClient
import dev.gitlive.firebase.auth.AuthCredential
import dev.gitlive.firebase.auth.GoogleAuthProvider
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.suspendCancellableCoroutine
import nativeIosShared.IosNativeSocialCredential
import platform.UIKit.UIApplication
import platform.UIKit.UIViewController
import platform.UIKit.UIWindow
import platform.UIKit.UIWindowScene
import kotlin.coroutines.resume

// GIDSignInErrorDomain and GIDSignInError.canceled from the GoogleSignIn SDK
private const val GOOGLE_SIGN_IN_ERROR_DOMAIN = "com.google.GIDSignIn"
private const val GOOGLE_SIGN_IN_CANCELED_CODE = -5L

class IosGoogleUIClient : GoogleUIClient {

    @OptIn(ExperimentalForeignApi::class)
    override suspend fun getGoogleCredentials(): AppResult<AuthCredential?, AppError> {
        return suspendCancellableCoroutine { continuation ->
            val viewController = getRootViewController()
                ?: run {
                    continuation.resume(AppResult.Failure(AppError.Authentication.Unknown))
                    return@suspendCancellableCoroutine
                }

                IosNativeSocialCredential.shared().getGoogleCredentialsFrom(viewController) { idToken, accessToken, error ->
                    if (error != null) {
                        val isCanceled = error.domain == GOOGLE_SIGN_IN_ERROR_DOMAIN &&
                            error.code == GOOGLE_SIGN_IN_CANCELED_CODE
                        continuation.resume(
                            AppResult.Failure(
                                if (isCanceled) AppError.Authentication.Canceled
                                else AppError.Authentication.InvalidCredentials
                            )
                        )
                    } else if (idToken != null && accessToken != null) {
                        val credential = GoogleAuthProvider.credential(idToken, accessToken)
                        continuation.resume(AppResult.Success(credential))
                    } else {
                        continuation.resume(AppResult.Failure(AppError.Authentication.Unknown))
                    }
                }
        }
    }

    fun getRootViewController(): UIViewController? = run {
        val scene = UIApplication.sharedApplication.connectedScenes.firstOrNull() as? UIWindowScene
            ?: return null

        for (window in scene.windows) {
            val uiWindow = window as UIWindow
            if (uiWindow.isKeyWindow()) {
                return@run uiWindow.rootViewController
            }
        }

        null
    }
}

