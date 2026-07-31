package com.edwinkapkei.formula1.views.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.edwinkapkei.formula1.data.model.driver.DriverAndImage
import com.edwinkapkei.formula1.domain.usecase.GetCachedDriversUseCase
import com.edwinkapkei.formula1.domain.usecase.GetCurrentDriversUseCase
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

class DriversViewModel(
    private val getCurrentDriversUseCase: GetCurrentDriversUseCase,
    private val getCachedDriversUseCase: GetCachedDriversUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    fun getCurrentDrivers(year: String) =
        viewModelScope.launch(Dispatchers.Default) {
            val cachedDrivers = getCachedDriversUseCase.execute(year)
            if (cachedDrivers.isNotEmpty()) {
                _uiState.update { currentState ->
                    currentState.copy(drivers = cachedDrivers)
                }
            }
            _uiState.update { currentState ->
                currentState.copy(isLoading = true)
            }
            try {
                when (val apiResult = getCurrentDriversUseCase.execute(year)) {
                    is RequestState.Success -> {
                        _uiState.update { currentState ->
                            currentState.copy(
                                isLoading = false,
                                drivers = apiResult.data,
                                isOffline = false,
                            )
                        }
                    }

                    is RequestState.Error -> {
                        if (apiResult.data != null) {
                            _uiState.update { currentState ->
                                currentState.copy(
                                    isLoading = false,
                                    drivers = apiResult.data,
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
        val drivers: List<DriverAndImage> = emptyList(),
        val error: String? = null,
        val isOffline: Boolean = false,
    )
}

val driversViewModelModule = module {
    viewModelOf(::DriversViewModel)
}
