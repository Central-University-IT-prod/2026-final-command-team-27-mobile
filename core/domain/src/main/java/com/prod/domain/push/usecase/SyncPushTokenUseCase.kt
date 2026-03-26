package com.prod.domain.push.usecase

import com.prod.domain.push.repository.PushTokenRepository

class SyncPushTokenUseCase(
    private val repository: PushTokenRepository
) {
    suspend operator fun invoke(token: String) {
        repository.syncToken(token)
    }
}
