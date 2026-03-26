package com.prod.data.repository.interactions

import com.prod.data.remote.TokenStorage
import com.prod.data.remote.applyToken
import com.prod.data.remote.bodyOrThrow
import com.prod.data.remote.generated.apis.InteractionsApi
import com.prod.data.remote.generated.models.CreateInteractionDto
import com.prod.domain.interactions.model.Reaction
import com.prod.domain.interactions.model.ReactionOutcome
import com.prod.domain.interactions.repository.InteractionsRepository
import kotlin.uuid.Uuid

class InteractionsRepositoryImpl(
    private val interactionsApi: InteractionsApi,
    private val tokenStorage: TokenStorage
) : InteractionsRepository {

    override suspend fun react(reaction: Reaction): ReactionOutcome {
        interactionsApi.applyToken(tokenStorage)

        val response = interactionsApi.createInteraction(
            CreateInteractionDto(
                targetUserId = reaction.targetUserId,
                action = InteractionsMapper.reactionActionToApi(reaction.action),
                idempotencyKey = Uuid.random().toString()
            )
        ).bodyOrThrow()

        return InteractionsMapper.interactionResultToDomain(response.data)
    }
}
