package com.edwinkapkei.formula1.views.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.edwinkapkei.formula1.data.model.schedule.Race
import com.edwinkapkei.formula1.domain.usecase.GetCachedScheduleUseCase
import com.edwinkapkei.formula1.domain.usecase.GetCurrentScheduleUseCase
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

class ScheduleViewModel(
    private val getCurrentScheduleUseCase: GetCurrentScheduleUseCase,
    private val getCachedScheduleUseCase: GetCachedScheduleUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    fun getCurrentSchedule(year: String) =
        viewModelScope.launch(Dispatchers.Default) {
            val cachedRaces = getCachedScheduleUseCase.execute(year)
            if (cachedRaces.isNotEmpty()) {
                _uiState.update { currentState ->
                    currentState.copy(races = cachedRaces)
                }
            }
            _uiState.update { currentState ->
                currentState.copy(isLoading = true)
            }
            try {
                when (val apiResult = getCurrentScheduleUseCase.execute(year)) {
                    is RequestState.Success -> {
                        _uiState.update { currentState ->
                            currentState.copy(
                                isLoading = false,
                                races = apiResult.data,
                                isOffline = false,
                            )
                        }
                    }

                    is RequestState.Error -> {
                        if (apiResult.data != null) {
                            _uiState.update { currentState ->
                                currentState.copy(
                                    isLoading = false,
                                    races = apiResult.data,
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
        val races: List<Race> = emptyList(),
        val error: String? = null,
        val isOffline: Boolean = false,
    )
}

val scheduleViewModelModule = module {
    viewModelOf(::ScheduleViewModel)
}
