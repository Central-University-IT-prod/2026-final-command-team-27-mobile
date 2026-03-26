package com.prod.meetup_verify.presentation

data class MeetupVerifyState(
    val phase: VerifyPhase = VerifyPhase.WaitingToShake,
    val matchId: String = "",
    val partnerName: String = ""
)

sealed interface VerifyPhase {
    data object WaitingToShake : VerifyPhase
    data object Shaking : VerifyPhase
    data object Searching : VerifyPhase
    data object Claiming : VerifyPhase
    data object Success : VerifyPhase
    data object Failed : VerifyPhase
}
