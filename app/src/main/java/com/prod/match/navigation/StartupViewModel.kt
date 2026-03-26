package com.prod.match.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prod.data.remote.runSafeCatching
import com.prod.domain.onboarding.entity.OnboardingStep
import com.prod.domain.onboarding.usecase.GetOnboardingStepUseCase
import com.prod.domain.session.model.AuthState
import com.prod.domain.session.usecase.CheckAuthStateUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface StartupState {
    data object Loading : StartupState
    data class Ready(
        val authState: AuthState,
        val introCompleted: Boolean
    ) : StartupState
}

class StartupViewModel(
    private val checkAuthStateUseCase: CheckAuthStateUseCase,
    private val getOnboardingStepUseCase: GetOnboardingStepUseCase
) : ViewModel() {

    private val _state = MutableStateFlow<StartupState>(StartupState.Loading)
    val state: StateFlow<StartupState> = _state.asStateFlow()

    init {
        resolveAuthState()
    }

    private fun resolveAuthState() {
        viewModelScope.launch {
            runSafeCatching {
                val introCompleted = getOnboardingStepUseCase() == OnboardingStep.COMPLETED
                val authState = checkAuthStateUseCase()
                StartupState.Ready(authState, introCompleted)
            }.getOrElse {
                StartupState.Ready(AuthState.NotAuthenticated, introCompleted = false)
            }.also { _state.value = it }
        }
    }
}
