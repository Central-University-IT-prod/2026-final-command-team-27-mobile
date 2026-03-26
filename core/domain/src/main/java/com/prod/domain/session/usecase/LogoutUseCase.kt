package com.prod.domain.session.usecase

import com.prod.domain.chat.repository.ChatSocketRepository
import com.prod.domain.push.repository.PushTokenRepository
import com.prod.domain.session.repository.SessionRepository

class LogoutUseCase(
    private val sessionRepository: SessionRepository,
    private val pushTokenRepository: PushTokenRepository,
    private val chatSocketRepository: ChatSocketRepository,
) {
    operator fun invoke() {
        chatSocketRepository.disconnect()
        pushTokenRepository.clearLocalState()
        sessionRepository.clearSession()
    }
}
