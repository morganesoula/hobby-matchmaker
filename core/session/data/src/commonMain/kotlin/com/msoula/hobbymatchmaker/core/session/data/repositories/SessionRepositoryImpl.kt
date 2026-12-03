package com.msoula.hobbymatchmaker.core.session.data.repositories

import com.msoula.hobbymatchmaker.core.common.AppError
import com.msoula.hobbymatchmaker.core.common.AppResult
import com.msoula.hobbymatchmaker.core.session.data.dataSources.local.SessionLocalDataSource
import com.msoula.hobbymatchmaker.core.session.data.dataSources.remote.SessionRemoteDataSource
import com.msoula.hobbymatchmaker.core.session.data.dataSources.remote.mappers.toUserFireStoreModel
import com.msoula.hobbymatchmaker.core.session.domain.models.SessionUserDomainModel
import com.msoula.hobbymatchmaker.core.session.domain.repositories.SessionRepository
import kotlinx.coroutines.flow.Flow

class SessionRepositoryImpl(
    private val sessionLocalDataSource: SessionLocalDataSource,
    private val sessionRemoteDataSource: SessionRemoteDataSource
) : SessionRepository {

    override suspend fun setIsConnected(isConnected: Boolean) =
        sessionLocalDataSource.setIsConnected(isConnected)

    override fun observeIsConnected(): Flow<Boolean> =
        sessionLocalDataSource.observeIsConnected()

    override suspend fun createUser(user: SessionUserDomainModel) =
        sessionRemoteDataSource.createUser(user.toUserFireStoreModel())

    override suspend fun removeLegacyEmail(uid: String) =
        sessionRemoteDataSource.removeLegacyEmail(uid)

    override suspend fun setDontAskGuestDialogValue(dontAsk: Boolean) =
        sessionLocalDataSource.setDontAskGuestValue(dontAsk)

    override fun observeDontAskCheckboxValue(): Flow<Boolean> =
        sessionLocalDataSource.observeDontAskCheckboxValue()

    override suspend fun setCurrentUserUid(uid: String) =
        sessionLocalDataSource.setCurrentUid(uid)

    override fun observeCurrentUserUid(): Flow<String> =
        sessionLocalDataSource.observeCurrentUid()

    override suspend fun getCurrentUserUid() =
        sessionLocalDataSource.getCurrentUserUid()

    override suspend fun setGuestLikesDecisionPending(pending: Boolean) =
        sessionLocalDataSource.setGuestLikesDecisionPending(pending)

    override fun observeGuestLikesDecisionPending(): Flow<Boolean> =
        sessionLocalDataSource.observeGuestLikesDecisionPending()

    override suspend fun clearCurrentUserUid(): AppResult<Unit, AppError> =
        sessionLocalDataSource.clearCurrentUserUid()
}
