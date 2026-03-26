package com.prod.data.debug.switching

import com.prod.data.debug.DebugDataSourceResolver
import com.prod.data.debug.DebugLogger
import com.prod.data.debug.model.DebugDomain
import com.prod.data.debug.model.DebugLogLevel
import com.prod.data.debug.mock.MockInteractionsRepository
import com.prod.data.debug.mock.MockSafetyRepository
import com.prod.data.repository.interactions.InteractionsRepositoryImpl
import com.prod.data.repository.safety.SafetyRepositoryImpl
import com.prod.domain.interactions.model.Reaction
import com.prod.domain.interactions.model.ReactionOutcome
import com.prod.domain.interactions.repository.InteractionsRepository
import com.prod.domain.safety.model.BlockOutcome
import com.prod.domain.safety.model.Complaint
import com.prod.domain.safety.model.ComplaintReceipt
import com.prod.domain.safety.repository.SafetyRepository
import kotlin.uuid.Uuid

class SwitchingInteractionsRepository(
    private val liveRepository: InteractionsRepositoryImpl,
    private val mockRepository: MockInteractionsRepository,
    private val resolver: DebugDataSourceResolver,
    private val logger: DebugLogger
) : InteractionsRepository {
    override suspend fun react(reaction: Reaction): ReactionOutcome {
        return if (resolver.isMockEnabled(DebugDomain.MATCHING) ||
            resolver.isJsonPresetEnabled(DebugDomain.MATCHING)
        ) {
            logger.client(
                title = "Mock Matching",
                message = "Локально обработан swipe ${reaction.action.name.lowercase()}",
                source = "SwitchingInteractionsRepository",
                level = DebugLogLevel.SUCCESS,
                details = reaction.targetUserId.toString(),
                isMock = true
            )
            mockRepository.react(reaction)
        } else {
            liveRepository.react(reaction)
        }
    }
}

class SwitchingSafetyRepository(
    private val liveRepository: SafetyRepositoryImpl,
    private val mockRepository: MockSafetyRepository,
    private val resolver: DebugDataSourceResolver,
    private val logger: DebugLogger
) : SafetyRepository {
    override suspend fun blockUser(targetUserId: Uuid): BlockOutcome {
        return if (shouldUseMock()) {
            logger.client(
                title = "Mock Safety",
                message = "Блокировка пользователя выполнена локально",
                source = "SwitchingSafetyRepository",
                level = DebugLogLevel.WARNING,
                details = targetUserId.toString(),
                isMock = true
            )
            mockRepository.blockUser(targetUserId)
        } else {
            liveRepository.blockUser(targetUserId)
        }
    }

    override suspend fun reportUser(complaint: Complaint): ComplaintReceipt {
        return if (shouldUseMock()) {
            logger.client(
                title = "Mock Safety",
                message = "Репорт пользователя сохранён локально",
                source = "SwitchingSafetyRepository",
                level = DebugLogLevel.WARNING,
                details = complaint.targetUserId.toString(),
                isMock = true
            )
            mockRepository.reportUser(complaint)
        } else {
            liveRepository.reportUser(complaint)
        }
    }

    private fun shouldUseMock(): Boolean =
        resolver.isMockEnabled(DebugDomain.MATCHING) ||
            resolver.isMockEnabled(DebugDomain.CHATS) ||
            resolver.isJsonPresetEnabled(DebugDomain.MATCHING) ||
            resolver.isJsonPresetEnabled(DebugDomain.CHATS)
}
