package com.bookdiscovery.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bookdiscovery.data.UserProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OnboardingUiState(
    val name: String = "",
    /** true depois de salvar: a tela navega para a Home. */
    val isFinished: Boolean = false,
)

sealed interface OnboardingAction {
    data class NameChanged(val name: String) : OnboardingAction
    /** "Começar" (com o nome digitado) ou "Pular" (sem nome). */
    data class Finish(val saveName: Boolean) : OnboardingAction
}

class OnboardingViewModel(
    private val userProfile: UserProfileRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingUiState())
    val state: StateFlow<OnboardingUiState> = _state.asStateFlow()

    fun onAction(action: OnboardingAction) {
        when (action) {
            is OnboardingAction.NameChanged -> _state.update { it.copy(name = action.name.take(MAX_NAME_LENGTH)) }
            is OnboardingAction.Finish -> finish(if (action.saveName) _state.value.name else "")
        }
    }

    private fun finish(name: String) {
        if (_state.value.isFinished) return
        viewModelScope.launch {
            userProfile.completeOnboarding(name)
            _state.update { it.copy(isFinished = true) }
        }
    }

    private companion object {
        const val MAX_NAME_LENGTH = 30
    }
}
