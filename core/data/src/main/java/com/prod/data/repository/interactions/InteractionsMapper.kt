package com.prod.data.repository.interactions

import com.prod.data.remote.generated.models.CreateInteractionDto
import com.prod.data.remote.generated.models.InteractionResult
import com.prod.domain.interactions.model.ReactionAction
import com.prod.domain.interactions.model.ReactionOutcome

internal object InteractionsMapper {

    fun reactionActionToApi(domain: ReactionAction): CreateInteractionDto.Action = when (domain) {
        ReactionAction.LIKE -> CreateInteractionDto.Action.LIKE
        ReactionAction.SKIP -> CreateInteractionDto.Action.SKIP
    }

    fun interactionResultToDomain(api: InteractionResult): ReactionOutcome = ReactionOutcome(
        status = when (api.result) {
            InteractionResult.Result.NOTED -> ReactionOutcome.Status.RECORDED
            InteractionResult.Result.MATCH_CREATED -> ReactionOutcome.Status.MATCHED
        },
        matchId = api.matchId
    )
}
