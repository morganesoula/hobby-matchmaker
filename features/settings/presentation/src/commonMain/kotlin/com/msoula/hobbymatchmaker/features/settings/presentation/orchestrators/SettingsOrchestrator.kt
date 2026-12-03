package com.msoula.hobbymatchmaker.features.settings.presentation.orchestrators

import com.msoula.hobbymatchmaker.core.authentication.domain.useCases.DeleteAccountSuccess
import com.msoula.hobbymatchmaker.core.authentication.domain.useCases.DeleteAccountUseCase
import com.msoula.hobbymatchmaker.core.authentication.domain.useCases.LogOutUseCase
import com.msoula.hobbymatchmaker.core.common.AppError
import com.msoula.hobbymatchmaker.core.common.AppInfo
import com.msoula.hobbymatchmaker.core.common.AppResult
import com.msoula.hobbymatchmaker.features.settings.presentation.models.AppVersionUiModel

class SettingsOrchestrator(
    private val logOutUseCase: LogOutUseCase,
    private val deleteAccountUseCase: DeleteAccountUseCase,
    private val appInfo: AppInfo
) {
    fun appVersion() = AppVersionUiModel(
        versionName = appInfo.versionName,
        buildNumber = appInfo.buildNumber
    )

    suspend fun logOut() = logOutUseCase()

    // The avatar lives in Firebase Storage (deleted with the account); no local copy is kept
    suspend fun deleteAccount(): AppResult<DeleteAccountSuccess, AppError> = deleteAccountUseCase()
}
