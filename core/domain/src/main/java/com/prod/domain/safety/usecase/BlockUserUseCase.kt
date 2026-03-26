package com.prod.domain.safety.usecase

import com.prod.domain.safety.model.BlockOutcome
import com.prod.domain.safety.repository.SafetyRepository
import kotlin.uuid.Uuid

class BlockUserUseCase(
    private val repository: SafetyRepository
) {
    suspend operator fun invoke(targetUserId: Uuid): BlockOutcome {
        return repository.blockUser(targetUserId)
    }
}