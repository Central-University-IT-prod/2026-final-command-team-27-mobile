package com.prod.domain.session.usecase

import com.prod.domain.session.repository.SessionRepository

class IsAuthenticatedUseCase(
    private val repository: SessionRepository
) {
    operator fun invoke(): Boolean = repository.isAuthenticated()
}
