package com.edwinkapkei.formula1.views.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.edwinkapkei.formula1.data.model.constructor.ConstructorAndTeamCarImage
import com.edwinkapkei.formula1.domain.usecase.GetCachedConstructorsUseCase
import com.edwinkapkei.formula1.domain.usecase.GetCurrentConstructorsUseCase
import com.edwinkapkei.formula1.utilities.ErrorProcessing
import com.edwinkapkei.formula1.utilities.RequestState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

class TeamsViewModel(
    private val getCurrentConstructorsUseCase: GetCurrentConstructorsUseCase,
    private val getCachedConstructorsUseCase: GetCachedConstructorsUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    fun getCurrentTeams(year: String) =
        viewModelScope.launch(Dispatchers.Default) {
            val cachedTeams = getCachedConstructorsUseCase.execute(year)
            if (cachedTeams.isNotEmpty()) {
                _uiState.update { currentState ->
                    currentState.copy(teams = cachedTeams)
                }
            }
            _uiState.update { currentState ->
                currentState.copy(isLoading = true)
            }
            try {
                when (val apiResult = getCurrentConstructorsUseCase.execute(year)) {
                    is RequestState.Success -> {
                        _uiState.update { currentState ->
                            currentState.copy(
                                isLoading = false,
                                teams = apiResult.data,
                                isOffline = false,
                            )
                        }
                    }

                    is RequestState.Error -> {
                        if (apiResult.data != null) {
                            _uiState.update { currentState ->
                                currentState.copy(
                                    isLoading = false,
                                    teams = apiResult.data,
                                    isOffline = true,
                                )
                            }
                        } else {
                            _uiState.update { currentState ->
                                currentState.copy(
                                    isLoading = false,
                                    error =
                                        ErrorProcessing.getErrorMessage(
                                            apiResult.code,
                                            apiResult.message,
                                        ),
                                )
                            }
                        }
                    }

                    is RequestState.Exception -> {
                        _uiState.update { currentState ->
                            currentState.copy(
                                isLoading = false,
                                error = apiResult.e.message,
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                _uiState.update { currentState ->
                    currentState.copy(isLoading = false, error = e.message)
                }
            }
        }

    fun clearError() {
        _uiState.update { currentState ->
            currentState.copy(error = null)
        }
    }

    data class UiState(
        val isLoading: Boolean = false,
        val teams: List<ConstructorAndTeamCarImage> = emptyList(),
        val error: String? = null,
        val isOffline: Boolean = false,
    )
}

val teamsViewModelModule = module {
    viewModelOf(::TeamsViewModel)
}
