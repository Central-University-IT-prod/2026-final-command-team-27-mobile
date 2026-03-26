package com.prod.matching.presentation

import com.prod.designkit.components.swipe.SwipeDirection
import com.prod.domain.profile.model.LifestyleTag
import com.prod.domain.profile.model.PublicProfile
import com.prod.domain.safety.model.ComplaintReason
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

data class MatchCandidate(
    val profile: PublicProfile,
    val matchReason: String,
    val sharedTags: List<LifestyleTag> = emptyList(),
    val isInterestedInYou: Boolean = false
)

data class StreakState(
    val count: Int = 0,
    val completedToday: Boolean = false,
    val showCelebration: Boolean = false,
    val showInfo: Boolean = false
)

data class MatchingState @OptIn(ExperimentalUuidApi::class) constructor(
    val candidates: List<MatchCandidate> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isError: Boolean = false,
    val isEmpty: Boolean = false,
    val streak: StreakState = StreakState(),
    val report: ReportState = ReportState(),
    val profileDetail: ProfileDetailState = ProfileDetailState(),
    val pendingDismiss: SwipeDirection? = null,
    val snackbar: SnackbarMessage? = null
)

data class ProfileDetailState @OptIn(ExperimentalUuidApi::class) constructor(
    val isVisible: Boolean = false,
    val candidate: MatchCandidate? = null
)

data class ReportState @OptIn(ExperimentalUuidApi::class) constructor(
    val isVisible: Boolean = false,
    val targetUserId: Uuid? = null,
    val selectedReason: ComplaintReason? = null,
    val details: String = "",
    val isSubmitting: Boolean = false
)

sealed interface SnackbarMessage {
    data object LikeRestricted : SnackbarMessage
    data object ReportSuccess : SnackbarMessage
    data object ReportError : SnackbarMessage
    @OptIn(ExperimentalUuidApi::class)
    data class MatchSuccess(val matchId: Uuid) : SnackbarMessage
}
