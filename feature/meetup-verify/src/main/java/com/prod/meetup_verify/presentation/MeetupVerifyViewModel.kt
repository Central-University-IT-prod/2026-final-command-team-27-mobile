package com.prod.meetup_verify.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prod.domain.cashback.repository.CashbackRepository
import com.prod.meetup_verify.shake.HandshakeState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MeetupVerifyViewModel(
    private val matchId: String,
    private val cashbackRepository: CashbackRepository
) : ViewModel() {

    private val _state = MutableStateFlow(
        MeetupVerifyState(matchId = matchId)
    )
    val state: StateFlow<MeetupVerifyState> = _state.asStateFlow()

    private var cashbackClaimed = false

    fun onHandshakeStateChanged(handshakeState: HandshakeState) {
        val phase = when (handshakeState) {
            HandshakeState.IDLE -> VerifyPhase.WaitingToShake
            HandshakeState.SHAKING -> VerifyPhase.Shaking
            HandshakeState.SEARCHING -> VerifyPhase.Searching
            HandshakeState.CONFIRMED -> {
                if (!cashbackClaimed) {
                    cashbackClaimed = true
                    _state.update { it.copy(phase = VerifyPhase.Claiming) }
                    claimCashback()
                }
                return
            }
        }
        _state.update { it.copy(phase = phase) }
    }

    fun onRetry() {
        cashbackClaimed = false
        _state.update { it.copy(phase = VerifyPhase.WaitingToShake) }
    }

    private fun claimCashback() {
        viewModelScope.launch {
            try {
                val offer = cashbackRepository.getOffer(matchId)
                if (offer == null) {
                    _state.update { it.copy(phase = VerifyPhase.Failed) }
                    return@launch
                }

                cashbackRepository.claimCashback(
                    offerId = offer.id.toString(),
                    matchId = matchId
                ).fold(
                    onSuccess = {
                        _state.update { it.copy(phase = VerifyPhase.Success) }
                    },
                    onFailure = {
                        _state.update { it.copy(phase = VerifyPhase.Failed) }
                    }
                )
            } catch (_: Exception) {
                _state.update { it.copy(phase = VerifyPhase.Failed) }
            }
        }
    }
}
