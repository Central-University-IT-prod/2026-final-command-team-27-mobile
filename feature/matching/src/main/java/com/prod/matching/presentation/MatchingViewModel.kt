package com.prod.matching.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prod.data.remote.runSafeCatching
import com.prod.designkit.components.swipe.SwipeDirection
import com.prod.domain.interactions.model.Reaction
import com.prod.domain.interactions.model.ReactionAction
import com.prod.domain.interactions.usecase.ReactUseCase
import com.prod.domain.profile.model.Gender
import com.prod.domain.profile.repository.ProfileRepository
import com.prod.domain.recommendations.model.Recommendation
import com.prod.domain.recommendations.usecase.GetRecommendationsUseCase
import com.prod.domain.safety.model.Complaint
import com.prod.domain.safety.model.ComplaintReason
import com.prod.domain.safety.usecase.ReportUserUseCase
import com.prod.domain.streak.model.Streak
import com.prod.domain.streak.usecase.GetStreakUseCase
import com.prod.domain.streak.usecase.IncrementStreakUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class MatchingViewModel(
    private val getRecommendationsUseCase: GetRecommendationsUseCase,
    private val reactUseCase: ReactUseCase,
    private val reportUserUseCase: ReportUserUseCase,
    private val getStreakUseCase: GetStreakUseCase,
    private val incrementStreakUseCase: IncrementStreakUseCase,
    private val profileRepository: ProfileRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MatchingState())
    val state: StateFlow<MatchingState> = _state.asStateFlow()
    private val reactedCandidateIds = mutableSetOf<Uuid>()
    private var currentUserLookingFor: Set<Gender> = emptySet()

    init {
        loadReactionRules()
        loadStreak()
        loadCandidates()
    }

    fun onRetry() {
        loadCandidates()
    }

    fun onRefresh() {
        loadReactionRules()
        loadStreak()
        loadCandidates(isRefresh = true)
    }

    fun onSwiped(index: Int, direction: SwipeDirection) {
        val candidate = _state.value.candidates
            .getOrNull(index)
            ?: return

        if (direction == SwipeDirection.RIGHT &&
            !canLikeCandidate(candidate.profile.gender)
        ) {
            _state.update { it.copy(snackbar = SnackbarMessage.LikeRestricted) }
            return
        }

        submitReaction(
            targetUserId = candidate.profile.id,
            action = direction.toReactionAction()
        )
    }

    fun onAllSwiped() {
        if (_state.value.streak.completedToday) {
            loadCandidates()
        } else {
            incrementStreak()
        }
    }

    fun onStreakCelebrationDismissed() {
        _state.update {
            it.copy(
                streak = it.streak.copy(showCelebration = false)
            )
        }
        loadCandidates()
    }

    fun onStreakBadgeClick() {
        _state.update {
            it.copy(
                streak = it.streak.copy(showInfo = true)
            )
        }
    }

    fun onStreakInfoDismissed() {
        _state.update {
            it.copy(
                streak = it.streak.copy(showInfo = false)
            )
        }
    }

    fun onLearnMore(candidate: MatchCandidate) {
        _state.update {
            it.copy(
                profileDetail = ProfileDetailState(
                    isVisible = true,
                    candidate = candidate
                )
            )
        }
    }

    fun onDetailLike() {
        onDetailReaction(SwipeDirection.RIGHT)
    }

    fun onDetailDislike() {
        onDetailReaction(SwipeDirection.LEFT)
    }

    fun onDismissAnimationComplete() {
        _state.update { it.copy(pendingDismiss = null) }
    }

    fun onDetailReport() {
        val candidate = _state.value.profileDetail.candidate ?: return
        _state.update {
            it.copy(
                profileDetail = ProfileDetailState(),
                report = ReportState(
                    isVisible = true,
                    targetUserId = candidate.profile.id
                )
            )
        }
    }

    fun onDismissProfileDetail() {
        _state.update { it.copy(profileDetail = ProfileDetailState()) }
    }

    fun onReport(candidateId: Uuid) {
        _state.update {
            it.copy(
                report = ReportState(
                    isVisible = true,
                    targetUserId = candidateId
                ),
                snackbar = null
            )
        }
    }

    fun onReasonSelected(reason: ComplaintReason) {
        _state.update {
            it.copy(
                report = it.report.copy(
                    selectedReason = reason,
                    details = ""
                )
            )
        }
    }

    fun onDetailsChanged(details: String) {
        if (details.length > MAX_DETAILS_LENGTH) return
        _state.update {
            it.copy(report = it.report.copy(details = details))
        }
    }

    fun onSubmitReport() {
        val complaint = _state.value.report.toComplaintOrNull() ?: return

        _state.update {
            it.copy(
                report = it.report.copy(isSubmitting = true),
                snackbar = null
            )
        }

        val reportedUserId = complaint.targetUserId

        viewModelScope.launch {
            runSafeCatching {
                reportUserUseCase(complaint)
            }.onSuccess {
                submitReaction(reportedUserId, ReactionAction.SKIP)
                _state.update {
                    it.copy(
                        report = ReportState(),
                        pendingDismiss = SwipeDirection.LEFT,
                        snackbar = SnackbarMessage.ReportSuccess
                    )
                }
            }.onFailure {
                _state.update {
                    it.copy(
                        report = it.report.copy(isSubmitting = false),
                        snackbar = SnackbarMessage.ReportError
                    )
                }
            }
        }
    }

    fun onDismissReport() {
        _state.update { it.copy(report = ReportState()) }
    }

    fun onSnackbarDismissed() {
        _state.update { it.copy(snackbar = null) }
    }

    private fun loadStreak() {
        viewModelScope.launch {
            runSafeCatching { getStreakUseCase() }
                .onSuccess { streak ->
                    _state.update {
                        it.copy(streak = streak.toStreakState())
                    }
                }
                .onFailure { }
        }
    }

    private fun loadReactionRules() {
        viewModelScope.launch {
            runSafeCatching { profileRepository.getMyProfile() }
                .onSuccess { profile ->
                    currentUserLookingFor = profile.lookingFor.toSet()
                }
                .onFailure {
                    currentUserLookingFor = emptySet()
                }
        }
    }

    private fun incrementStreak() {
        viewModelScope.launch {
            runSafeCatching { incrementStreakUseCase() }
                .onSuccess { streak ->
                    _state.update {
                        it.copy(streak = streak.toStreakState(showCelebration = true))
                    }
                }
                .onFailure {
                    loadCandidates()
                }
        }
    }

    private fun Streak.toStreakState(showCelebration: Boolean = false) = StreakState(
        count = count,
        completedToday = completedToday,
        showCelebration = showCelebration
    )

    private fun loadCandidates(isRefresh: Boolean = false) {
        if (_state.value.isLoading || _state.value.isRefreshing) return
        _state.update {
            if (isRefresh) {
                it.copy(isRefreshing = true)
            } else {
                it.copy(isLoading = true, isError = false, isEmpty = false)
            }
        }

        viewModelScope.launch {
            runSafeCatching { getRecommendationsUseCase() }
                .onSuccess { feed ->
                    val candidates = feed.recommendations
                        .map { it.toMatchCandidate() }
                        .sortedByDescending { it.isInterestedInYou }
                    reactedCandidateIds.clear()
                    _state.update {
                        it.copy(
                            candidates = candidates,
                            isLoading = false,
                            isRefreshing = false,
                            isError = false,
                            isEmpty = candidates.isEmpty()
                        )
                    }
                }
                .onFailure {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            isError = if (isRefresh) it.isError else true
                        )
                    }
                }
        }
    }

    private fun onDetailReaction(direction: SwipeDirection) {
        val candidate = _state.value.profileDetail.candidate ?: run {
            onDismissProfileDetail()
            return
        }

        if (direction == SwipeDirection.RIGHT &&
            !canLikeCandidate(candidate.profile.gender)
        ) {
            _state.update { it.copy(snackbar = SnackbarMessage.LikeRestricted) }
            return
        }

        submitReaction(
            targetUserId = candidate.profile.id,
            action = direction.toReactionAction()
        )

        _state.update {
            it.copy(
                profileDetail = ProfileDetailState(),
                pendingDismiss = direction
            )
        }
    }

    private fun submitReaction(
        targetUserId: Uuid,
        action: ReactionAction
    ) {
        if (!reactedCandidateIds.add(targetUserId)) return

        viewModelScope.launch {
            runSafeCatching {
                reactUseCase(
                    Reaction(
                        targetUserId = targetUserId,
                        action = action
                    )
                )
            }.onSuccess { outcome ->
                val matchId = outcome.matchId
                if (outcome.status == com.prod.domain.interactions.model.ReactionOutcome.Status.MATCHED &&
                    matchId != null
                ) {
                    _state.update {
                        it.copy(
                            snackbar = SnackbarMessage.MatchSuccess(matchId)
                        )
                    }
                }
            }.onFailure {
                reactedCandidateIds.remove(targetUserId)
            }
        }
    }

    private fun canLikeCandidate(candidateGender: Gender): Boolean {
        if (currentUserLookingFor.isEmpty()) return true
        return candidateGender in currentUserLookingFor
    }

    private fun SwipeDirection.toReactionAction(): ReactionAction = when (this) {
        SwipeDirection.LEFT -> ReactionAction.SKIP
        SwipeDirection.RIGHT -> ReactionAction.LIKE
    }

    private fun Recommendation.toMatchCandidate() = MatchCandidate(
        profile = profile,
        matchReason = compatibility.sharedTags.joinToString(", ") {
            if (it.emoji.isNotBlank()) {
                "${it.emoji} ${it.label}"
            } else {
                it.label
            }
        },
        sharedTags = compatibility.sharedTags,
        isInterestedInYou = isInterestedInYou
    )

    private fun ReportState.toComplaintOrNull(): Complaint? {
        if (isSubmitting) return null

        val reportTargetUserId = targetUserId ?: return null
        val reportReason = selectedReason ?: return null
        val normalizedDetails = details.trim()

        if (reportReason.requiresDetails() &&
            normalizedDetails.isBlank()
        ) {
            return null
        }

        return Complaint(
            targetUserId = reportTargetUserId,
            reason = reportReason,
            details = normalizedDetails.takeIf { it.isNotEmpty() }
        )
    }

    private fun ComplaintReason.requiresDetails(): Boolean =
        this == ComplaintReason.OTHER

    private companion object {
        const val MAX_DETAILS_LENGTH = 300
    }
}
