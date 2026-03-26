package com.prod.domain.session.usecase

import com.prod.domain.session.repository.SessionRepository
import kotlin.uuid.Uuid

class GetCurrentUserIdUseCase(
    private val repository: SessionRepository
) {
    operator fun invoke(): Uuid? = repository.getCurrentUserId()
}
