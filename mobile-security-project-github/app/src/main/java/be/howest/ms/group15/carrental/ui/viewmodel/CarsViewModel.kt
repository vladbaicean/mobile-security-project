package be.howest.ms.group15.carrental.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.update
import be.howest.ms.group15.carrental.ui.state.CarsUiState
import be.howest.ms.group15.carrental.data.CarsRepository

class CarsViewModel(
    private val carsRepository: CarsRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(CarsUiState())
    val uiState: StateFlow<CarsUiState> = _uiState.asStateFlow()

    init {
        loadCars()
    }

    fun loadCars(){
        viewModelScope.launch{
            _uiState.update{
                it.copy(
                    isLoading = true,
                    error = null
                )
            }
            try{
                val cars = carsRepository.getCars()
                _uiState.update{
                    it.copy(
                        cars = cars,
                        isLoading = false,
                        error = null
                    )
                }
            }
            catch(e: CancellationException){
                throw e
            }
            catch(e: Exception){
                _uiState.update{
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to load cars"
                    )
                }
            }
        }
    }

}


